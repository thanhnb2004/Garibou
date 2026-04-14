package com.ptit.clone.service;

import com.ptit.clone.entity.Booking;
import com.ptit.clone.entity.RideSagaState;
import com.ptit.clone.enums.BookingState;
import com.ptit.clone.enums.SagaState;
import com.ptit.clone.kafka.producer.BookingEventProducer;
import com.ptit.clone.repository.BookingRepository;
import com.ptit.clone.repository.RideSagaStateRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Saga Orchestration for post-COMPLETED payment flow:
 *
 *  COMPLETED
 *    → [1] CALCULATING_FARE  : send CalculateFareCommand to Pricing Service
 *    → [2] DEBITING_PASSENGER: on fare received, send DebitPassengerCommand to Payment Service
 *    → [3] CREDITING_DRIVER  : on debit success, send CreditDriverCommand to Payment Service
 *    → [4] COMPLETED (Saga)  : on credit success, update booking to PAID
 *
 *  Compensation path (debit failed):
 *    → COMPENSATING: record cash payment note, notify driver
 *    → COMPENSATED
 */
@Service
public class SagaOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestrationService.class);

    private final RideSagaStateRepository sagaStateRepository;
    private final BookingRepository bookingRepository;
    private final BookingEventProducer producer;

    public SagaOrchestrationService(RideSagaStateRepository sagaStateRepository,
                                    BookingRepository bookingRepository,
                                    BookingEventProducer producer) {
        this.sagaStateRepository = sagaStateRepository;
        this.bookingRepository = bookingRepository;
        this.producer = producer;
    }

    /**
     * Step 1 — Called right after booking reaches COMPLETED state.
     * Creates saga record and sends CalculateFare command.
     */
    @Transactional
    public void startSaga(Long bookingId) {
        // Idempotency: don't start if already exists
        if (sagaStateRepository.findByBookingId(bookingId).isPresent()) {
            log.warn("Saga already started for booking [{}], skipping", bookingId);
            return;
        }

        RideSagaState saga = RideSagaState.init(bookingId);
        saga.setSagaState(SagaState.CALCULATING_FARE);
        sagaStateRepository.save(saga);

        Booking booking = loadBooking(bookingId);
        producer.sendCalculateFare(booking);
        log.info("Saga started for booking [{}], waiting for fare", bookingId);
    }

    /**
     * Step 2 — Pricing Service replies with fare.
     * Persist fare, then send DebitPassenger command.
     */
    @Transactional
    public void onFareCalculated(Long bookingId, BigDecimal fare) {
        RideSagaState saga = loadSaga(bookingId);
        if (saga.getSagaState() != SagaState.CALCULATING_FARE) {
            log.warn("Unexpected saga state [{}] for booking [{}] on onFareCalculated, skipping",
                    saga.getSagaState(), bookingId);
            return;
        }

        Booking booking = loadBooking(bookingId);
        booking.setFare(fare);
        bookingRepository.save(booking);

        saga.setFareAmount(fare);
        saga.setSagaState(SagaState.DEBITING_PASSENGER);
        sagaStateRepository.save(saga);

        producer.sendDebitPassenger(booking);
        log.info("Fare [{}] set for booking [{}], sending debit command", fare, bookingId);
    }

    /**
     * Step 3 — Payment Service confirms debit.
     * Send CreditDriver command.
     */
    @Transactional
    public void onDebitSuccess(Long bookingId) {
        RideSagaState saga = loadSaga(bookingId);
        if (saga.getSagaState() != SagaState.DEBITING_PASSENGER) {
            log.warn("Unexpected saga state [{}] for booking [{}] on onDebitSuccess, skipping",
                    saga.getSagaState(), bookingId);
            return;
        }

        saga.setSagaState(SagaState.CREDITING_DRIVER);
        sagaStateRepository.save(saga);

        Booking booking = loadBooking(bookingId);
        producer.sendCreditDriver(booking);
        log.info("Passenger debited for booking [{}], sending credit command to driver", bookingId);
    }

    /**
     * Compensation path — Debit failed (e.g. insufficient balance).
     * Record cash payment method, notify driver via event.
     */
    @Transactional
    public void onDebitFailed(Long bookingId, String reason) {
        RideSagaState saga = loadSaga(bookingId);
        if (saga.getSagaState() != SagaState.DEBITING_PASSENGER) {
            log.warn("Unexpected saga state [{}] for booking [{}] on onDebitFailed, skipping",
                    saga.getSagaState(), bookingId);
            return;
        }

        saga.setSagaState(SagaState.COMPENSATING);
        saga.setErrorMessage("Debit failed: " + reason + ". Fallback to cash payment.");
        sagaStateRepository.save(saga);

        // Notify driver to collect cash — publish event consumed by notification-service
        producer.publishCancelled(bookingId,
                "Payment failed (" + reason + "). Please collect cash from passenger.");

        saga.setSagaState(SagaState.COMPENSATED);
        sagaStateRepository.save(saga);
        log.warn("Saga compensated for booking [{}]: {}", bookingId, reason);
    }

    /**
     * Step 4 — Driver credited successfully.
     * Mark booking as PAID, saga COMPLETED.
     */
    @Transactional
    public void onCreditSuccess(Long bookingId) {
        RideSagaState saga = loadSaga(bookingId);
        if (saga.getSagaState() != SagaState.CREDITING_DRIVER) {
            log.warn("Unexpected saga state [{}] for booking [{}] on onCreditSuccess, skipping",
                    saga.getSagaState(), bookingId);
            return;
        }

        Booking booking = loadBooking(bookingId);
        booking.setStatus(BookingState.PAID);
        bookingRepository.save(booking);

        saga.setSagaState(SagaState.COMPLETED);
        sagaStateRepository.save(saga);
        log.info("Saga completed for booking [{}], status → PAID", bookingId);
    }

    /**
     * Credit driver failed — rare case, log for manual resolution.
     */
    @Transactional
    public void onCreditFailed(Long bookingId, String reason) {
        RideSagaState saga = loadSaga(bookingId);
        saga.setSagaState(SagaState.FAILED);
        saga.setErrorMessage("Credit driver failed: " + reason);
        saga.setRetryCount(saga.getRetryCount() + 1);
        sagaStateRepository.save(saga);
        log.error("Credit driver FAILED for booking [{}]: {} — manual intervention required", bookingId, reason);
    }

    // --- helpers ---

    private RideSagaState loadSaga(Long bookingId) {
        return sagaStateRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalStateException("No saga state found for booking: " + bookingId));
    }

    private Booking loadBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalStateException("Booking not found: " + bookingId));
    }
}
