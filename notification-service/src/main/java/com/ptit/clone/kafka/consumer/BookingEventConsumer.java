package com.ptit.clone.kafka.consumer;

import com.ptit.clone.dto.kafka.BookingCompletedEvent;
import com.ptit.clone.dto.kafka.MatchingResultEvent;
import com.ptit.clone.dto.kafka.PaymentResultEvent;
import com.ptit.clone.entity.Notification;
import com.ptit.clone.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BookingEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(BookingEventConsumer.class);

    private final NotificationService notificationService;

    public BookingEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "booking.matched", groupId = "notification-service")
    public void onMatched(MatchingResultEvent event) {
        if (!event.isMatched()) return;
        notificationService.create(event.getDriverId(), Notification.RecipientType.DRIVER,
                Notification.Type.BOOKING_MATCHED, "Chuyến mới",
                "Bạn đã nhận chuyến #" + event.getBookingId(), event.getBookingId());
    }

    @KafkaListener(topics = "booking.driver-arrived", groupId = "notification-service")
    public void onDriverArrived(Long bookingId) {
        log.info("[NOTIFY-SKIP] booking.driver-arrived bookingId={} (payload thiếu userId)", bookingId);
    }

    @KafkaListener(topics = "booking.ongoing", groupId = "notification-service")
    public void onOngoing(Long bookingId) {
        log.info("[NOTIFY-SKIP] booking.ongoing bookingId={} (payload thiếu userId)", bookingId);
    }

    @KafkaListener(topics = "booking.pickup", groupId = "notification-service")
    public void onPickup(Long bookingId) {
        log.info("[NOTIFY-SKIP] booking.pickup bookingId={} (payload thiếu userId)", bookingId);
    }

    @KafkaListener(topics = "booking.completed", groupId = "notification-service")
    public void onCompleted(BookingCompletedEvent event) {
        notificationService.create(event.getUserId(), Notification.RecipientType.USER,
                Notification.Type.TRIP_COMPLETED, "Hoàn tất chuyến đi",
                "Chuyến #" + event.getBookingId() + " đã hoàn tất. Cước: " + event.getFare(),
                event.getBookingId());
        notificationService.create(event.getDriverId(), Notification.RecipientType.DRIVER,
                Notification.Type.TRIP_COMPLETED, "Hoàn tất chuyến đi",
                "Chuyến #" + event.getBookingId() + " đã hoàn tất. Thu: " + event.getFare(),
                event.getBookingId());
    }

    @KafkaListener(topics = "booking.cancelled", groupId = "notification-service")
    public void onCancelled(MatchingResultEvent event) {
        if (event.getDriverId() != null) {
            notificationService.create(event.getDriverId(), Notification.RecipientType.DRIVER,
                    Notification.Type.TRIP_CANCELLED, "Chuyến đã hủy",
                    "Chuyến #" + event.getBookingId() + " bị hủy: " + event.getFailReason(),
                    event.getBookingId());
        } else {
            log.info("[NOTIFY-SKIP] booking.cancelled bookingId={} (không có driverId)",
                    event.getBookingId());
        }
    }

    @KafkaListener(topics = {"payment.debit-result", "payment.credit-result"}, groupId = "notification-service")
    public void onPaymentResult(PaymentResultEvent event) {
        Notification.Type type = event.isSuccess()
                ? Notification.Type.PAYMENT_SUCCESS : Notification.Type.PAYMENT_FAILED;
        String title = event.isSuccess() ? "Thanh toán thành công" : "Thanh toán thất bại";
        if (event.getType() == PaymentResultEvent.Type.DEBIT_RESULT && event.getUserId() != null) {
            notificationService.create(event.getUserId(), Notification.RecipientType.USER,
                    type, title, "Chuyến #" + event.getBookingId() + " số tiền " + event.getAmount(),
                    event.getBookingId());
        }
        if (event.getType() == PaymentResultEvent.Type.CREDIT_RESULT && event.getDriverId() != null) {
            notificationService.create(event.getDriverId(), Notification.RecipientType.DRIVER,
                    type, title, "Chuyến #" + event.getBookingId() + " số tiền " + event.getAmount(),
                    event.getBookingId());
        }
    }
}
