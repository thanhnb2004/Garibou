package com.ptit.clone.enums;

public enum SagaState {
    STARTED,
    CALCULATING_FARE,
    DEBITING_PASSENGER,
    CREDITING_DRIVER,
    COMPLETED,
    FAILED,
    COMPENSATING,
    COMPENSATED
}
