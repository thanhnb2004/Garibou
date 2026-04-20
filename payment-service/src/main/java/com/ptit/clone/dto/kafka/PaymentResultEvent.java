package com.ptit.clone.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResultEvent {

    public enum Type { DEBIT_RESULT, CREDIT_RESULT }

    private Long bookingId;
    private Long userId;
    private Long driverId;
    private BigDecimal amount;
    private boolean success;
    private String failReason;
    private Type type;
}
