package com.ptit.clone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallet_transactions")
@Getter
@Setter
@NoArgsConstructor
public class WalletTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "wallet_id", nullable = false)
    private Long walletId;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Type type;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public static WalletTransaction of(Long walletId, Long bookingId, BigDecimal amount, Type type) {
        WalletTransaction tx = new WalletTransaction();
        tx.setWalletId(walletId);
        tx.setBookingId(bookingId);
        tx.setAmount(amount);
        tx.setType(type);
        return tx;
    }

    public enum Type {
        DEBIT, CREDIT, SEED
    }
}
