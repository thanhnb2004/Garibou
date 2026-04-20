package com.ptit.clone.service;

import com.ptit.clone.entity.Wallet;
import com.ptit.clone.entity.WalletTransaction;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.repository.WalletRepository;
import com.ptit.clone.repository.WalletTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);

    private static final BigDecimal USER_SEED_BALANCE = new BigDecimal("1000000.00");
    private static final BigDecimal DRIVER_SEED_BALANCE = BigDecimal.ZERO;

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository txRepository;

    public WalletService(WalletRepository walletRepository,
                         WalletTransactionRepository txRepository) {
        this.walletRepository = walletRepository;
        this.txRepository = txRepository;
    }

    @Transactional
    public void seedUserWallet(Long userId) {
        seed(userId, Wallet.OwnerType.USER, USER_SEED_BALANCE);
    }

    @Transactional
    public void seedDriverWallet(Long driverId) {
        seed(driverId, Wallet.OwnerType.DRIVER, DRIVER_SEED_BALANCE);
    }

    private void seed(Long ownerId, Wallet.OwnerType type, BigDecimal initialBalance) {
        if (walletRepository.existsByOwnerIdAndOwnerType(ownerId, type)) {
            log.info("Wallet already exists for {} [{}], skipping seed", type, ownerId);
            return;
        }
        Wallet wallet = new Wallet();
        wallet.setOwnerId(ownerId);
        wallet.setOwnerType(type);
        wallet.setBalance(initialBalance);
        wallet = walletRepository.save(wallet);
        if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {
            txRepository.save(WalletTransaction.of(
                    wallet.getId(), null, initialBalance, WalletTransaction.Type.SEED));
        }
        log.info("Seeded {} wallet [{}] with balance {}", type, ownerId, initialBalance);
    }

    /**
     * Debit user's wallet. Returns true if successful, false if insufficient funds.
     */
    @Transactional
    public DebitResult debit(Long userId, BigDecimal amount, Long bookingId) {
        Wallet wallet = walletRepository.lockByOwner(userId, Wallet.OwnerType.USER)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND,
                        "User wallet not found: " + userId));

        if (wallet.getBalance().compareTo(amount) < 0) {
            log.warn("Insufficient funds for user [{}]: balance={}, required={}",
                    userId, wallet.getBalance(), amount);
            return new DebitResult(false, "INSUFFICIENT_FUNDS");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);
        txRepository.save(WalletTransaction.of(
                wallet.getId(), bookingId, amount, WalletTransaction.Type.DEBIT));
        log.info("Debited {} from user [{}] for booking [{}]", amount, userId, bookingId);
        return new DebitResult(true, null);
    }

    @Transactional
    public void credit(Long driverId, BigDecimal amount, Long bookingId) {
        Wallet wallet = walletRepository.lockByOwner(driverId, Wallet.OwnerType.DRIVER)
                .orElseGet(() -> {
                    Wallet w = new Wallet();
                    w.setOwnerId(driverId);
                    w.setOwnerType(Wallet.OwnerType.DRIVER);
                    w.setBalance(BigDecimal.ZERO);
                    return walletRepository.save(w);
                });

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);
        txRepository.save(WalletTransaction.of(
                wallet.getId(), bookingId, amount, WalletTransaction.Type.CREDIT));
        log.info("Credited {} to driver [{}] for booking [{}]", amount, driverId, bookingId);
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(Long ownerId, Wallet.OwnerType type) {
        return walletRepository.findByOwnerIdAndOwnerType(ownerId, type)
                .orElseThrow(() -> new AppException(HttpStatus.NOT_FOUND,
                        "Wallet not found for " + type + " " + ownerId));
    }

    public record DebitResult(boolean success, String failReason) {}
}
