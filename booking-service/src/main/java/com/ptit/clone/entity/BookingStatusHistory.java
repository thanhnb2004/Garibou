package com.ptit.clone.entity;

import com.ptit.clone.enums.BookingEvent;
import com.ptit.clone.enums.BookingState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking_status_history")
@Getter
@Setter
@NoArgsConstructor
public class BookingStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_state", length = 30)
    private BookingState fromState;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_state", nullable = false, length = 30)
    private BookingState toState;

    @Enumerated(EnumType.STRING)
    @Column(name = "triggered_by", length = 30)
    private BookingEvent triggeredBy;

    @Column(name = "note", length = 255)
    private String note;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    public static BookingStatusHistory of(Long bookingId, BookingState from, BookingState to,
                                          BookingEvent event, String note) {
        BookingStatusHistory h = new BookingStatusHistory();
        h.bookingId = bookingId;
        h.fromState = from;
        h.toState = to;
        h.triggeredBy = event;
        h.note = note;
        return h;
    }
}
