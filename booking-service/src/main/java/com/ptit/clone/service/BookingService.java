package com.ptit.clone.service;

import com.ptit.clone.dto.BookingResponse;
import com.ptit.clone.dto.CreateBookingRequest;
import com.ptit.clone.entity.Booking;
import com.ptit.clone.entity.BookingStatusHistory;
import com.ptit.clone.enums.BookingEvent;
import com.ptit.clone.enums.BookingState;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.kafka.producer.BookingEventProducer;
import com.ptit.clone.repository.BookingRepository;
import com.ptit.clone.repository.BookingStatusHistoryRepository;
import com.ptit.clone.statemachine.BookingStateMachine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final BookingStatusHistoryRepository historyRepository;
    private final BookingStateMachine fsm;
    private final BookingEventProducer producer;
    private final SagaOrchestrationService sagaService;

    public BookingService(BookingRepository bookingRepository,
                          BookingStatusHistoryRepository historyRepository,
                          BookingStateMachine fsm,
                          BookingEventProducer producer,
                          SagaOrchestrationService sagaService) {
        this.bookingRepository = bookingRepository;
        this.historyRepository = historyRepository;
        this.fsm = fsm;
        this.producer = producer;
        this.sagaService = sagaService;
    }

    // ── Create ──────────────────────────────────────────────────────────────

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        Booking booking = new Booking();
        booking.setUserId(request.getUserId());
        booking.setPickupLat(request.getPickupLat());
        booking.setPickupLng(request.getPickupLng());
        booking.setPickupAddress(request.getPickupAddress());
        booking.setDropoffLat(request.getDropoffLat());
        booking.setDropoffLng(request.getDropoffLng());
        booking.setDropoffAddress(request.getDropoffAddress());
        booking.setStatus(BookingState.REQUESTED);

        booking = bookingRepository.save(booking);

        saveHistory(booking.getId(), null, BookingState.REQUESTED, BookingEvent.MATCH_FOUND, "Booking created");
        producer.publishBookingRequested(booking);

        log.info("Booking [{}] created for user [{}]", booking.getId(), booking.getUserId());
        return BookingResponse.from(booking);
    }

    // ── FSM transitions triggered by API ────────────────────────────────────

    @Transactional
    public BookingResponse markDriverArrived(Long bookingId) {
        return applyEvent(bookingId, BookingEvent.DRIVER_ARRIVED, null);
    }

    @Transactional
    public BookingResponse markPassengerPickedUp(Long bookingId) {
        return applyEvent(bookingId, BookingEvent.PASSENGER_PICKED_UP, null);
    }

    @Transactional
    public BookingResponse startTrip(Long bookingId) {
        return applyEvent(bookingId, BookingEvent.TRIP_STARTED, null);
    }

    @Transactional
    public BookingResponse completeTrip(Long bookingId) {
        BookingResponse response = applyEvent(bookingId, BookingEvent.TRIP_COMPLETED, null);
        // Trigger Saga after COMPLETED
        sagaService.startSaga(bookingId);
        return response;
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId, String reason) {
        Booking booking = loadBooking(bookingId);
        BookingState prev = booking.getStatus();
        BookingState next = fsm.transition(prev, BookingEvent.CANCEL);

        booking.setStatus(next);
        booking.setCancelReason(reason);
        bookingRepository.save(booking);

        saveHistory(bookingId, prev, next, BookingEvent.CANCEL, reason);
        producer.publishCancelled(bookingId, reason);

        log.info("Booking [{}] cancelled: {}", bookingId, reason);
        return BookingResponse.from(booking);
    }

    // ── FSM transitions triggered by Kafka ──────────────────────────────────

    @Transactional
    public void applyMatchFound(Long bookingId, Long driverId) {
        Booking booking = loadBooking(bookingId);

        // Idempotency: already matched
        if (booking.getStatus() != BookingState.REQUESTED) {
            log.warn("Booking [{}] is already in state [{}], skipping MATCH_FOUND", bookingId, booking.getStatus());
            return;
        }

        BookingState next = fsm.transition(booking.getStatus(), BookingEvent.MATCH_FOUND);
        BookingState prev = booking.getStatus();

        booking.setDriverId(driverId);
        booking.setStatus(next);
        bookingRepository.save(booking);

        saveHistory(bookingId, prev, next, BookingEvent.MATCH_FOUND, "Driver " + driverId + " matched");
        producer.publishBookingMatched(bookingId, driverId);

        log.info("Booking [{}] matched with driver [{}]", bookingId, driverId);
    }

    // ── Query ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long bookingId) {
        return BookingResponse.from(loadBooking(bookingId));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByUser(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByDriver(Long driverId) {
        return bookingRepository.findByDriverIdOrderByCreatedAtDesc(driverId)
                .stream().map(BookingResponse::from).toList();
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    /**
     * Generic apply-event method: validate FSM → persist state → publish event.
     */
    private BookingResponse applyEvent(Long bookingId, BookingEvent event, String note) {
        Booking booking = loadBooking(bookingId);
        BookingState prev = booking.getStatus();
        BookingState next = fsm.transition(prev, event); // throws if illegal

        booking.setStatus(next);
        bookingRepository.save(booking);
        saveHistory(bookingId, prev, next, event, note);
        publishEvent(booking, next);

        log.info("Booking [{}] transitioned [{}] → [{}] via [{}]", bookingId, prev, next, event);
        return BookingResponse.from(booking);
    }

    private void publishEvent(Booking booking, BookingState newState) {
        switch (newState) {
            case DRIVER_ARRIVED -> producer.publishDriverArrived(booking.getId());
            case PICKUP         -> producer.publishPickup(booking.getId());
            case ONGOING        -> producer.publishOngoing(booking.getId());
            case COMPLETED      -> producer.publishCompleted(booking.getId());
            default -> { /* no-op */ }
        }
    }

    private Booking loadBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND, "Booking not found: " + bookingId));
    }

    private void saveHistory(Long bookingId, BookingState from, BookingState to,
                             BookingEvent event, String note) {
        historyRepository.save(BookingStatusHistory.of(bookingId, from, to, event, note));
    }
}
