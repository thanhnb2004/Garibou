package com.ptit.clone.statemachine;

import com.ptit.clone.enums.BookingEvent;
import com.ptit.clone.enums.BookingState;
import com.ptit.clone.exception.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * Finite State Machine for booking lifecycle.
 *
 * Transitions:
 *   REQUESTED  + MATCH_FOUND         → MATCHED
 *   REQUESTED  + CANCEL              → CANCELLED
 *   MATCHED    + DRIVER_ARRIVED      → DRIVER_ARRIVED
 *   MATCHED    + CANCEL              → CANCELLED
 *   DRIVER_ARRIVED + PASSENGER_PICKED_UP → PICKUP
 *   DRIVER_ARRIVED + CANCEL          → CANCELLED
 *   PICKUP     + TRIP_STARTED        → ONGOING
 *   ONGOING    + TRIP_COMPLETED      → COMPLETED
 */
@Component
public class BookingStateMachine {

    // Map<currentState, Set<allowedEvents>>
    private static final Map<BookingState, Set<BookingEvent>> ALLOWED_EVENTS = Map.of(
            BookingState.REQUESTED,     Set.of(BookingEvent.MATCH_FOUND, BookingEvent.CANCEL),
            BookingState.MATCHED,       Set.of(BookingEvent.DRIVER_ARRIVED, BookingEvent.CANCEL),
            BookingState.DRIVER_ARRIVED,Set.of(BookingEvent.PASSENGER_PICKED_UP, BookingEvent.CANCEL),
            BookingState.PICKUP,        Set.of(BookingEvent.TRIP_STARTED),
            BookingState.ONGOING,       Set.of(BookingEvent.TRIP_COMPLETED)
    );

    // Map<currentState, Map<event, nextState>>
    private static final Map<BookingState, Map<BookingEvent, BookingState>> TRANSITIONS = Map.of(
            BookingState.REQUESTED, Map.of(
                    BookingEvent.MATCH_FOUND, BookingState.MATCHED,
                    BookingEvent.CANCEL,      BookingState.CANCELLED
            ),
            BookingState.MATCHED, Map.of(
                    BookingEvent.DRIVER_ARRIVED, BookingState.DRIVER_ARRIVED,
                    BookingEvent.CANCEL,         BookingState.CANCELLED
            ),
            BookingState.DRIVER_ARRIVED, Map.of(
                    BookingEvent.PASSENGER_PICKED_UP, BookingState.PICKUP,
                    BookingEvent.CANCEL,              BookingState.CANCELLED
            ),
            BookingState.PICKUP, Map.of(
                    BookingEvent.TRIP_STARTED, BookingState.ONGOING
            ),
            BookingState.ONGOING, Map.of(
                    BookingEvent.TRIP_COMPLETED, BookingState.COMPLETED
            )
    );

    /**
     * Validates and returns the next state.
     * Throws AppException if the transition is illegal (idempotency guard).
     */
    public BookingState transition(BookingState current, BookingEvent event) {
        Set<BookingEvent> allowed = ALLOWED_EVENTS.get(current);
        if (allowed == null || !allowed.contains(event)) {
            throw new AppException(HttpStatus.CONFLICT,
                    "Cannot apply event [" + event + "] in state [" + current + "]");
        }
        return TRANSITIONS.get(current).get(event);
    }

    public boolean isTerminal(BookingState state) {
        return state == BookingState.COMPLETED
                || state == BookingState.CANCELLED
                || state == BookingState.PAID;
    }
}
