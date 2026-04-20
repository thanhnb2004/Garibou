package com.ptit.clone.repository;

import com.ptit.clone.entity.Wallet;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByOwnerIdAndOwnerType(Long ownerId, Wallet.OwnerType ownerType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from Wallet w where w.ownerId = :ownerId and w.ownerType = :ownerType")
    Optional<Wallet> lockByOwner(Long ownerId, Wallet.OwnerType ownerType);

    boolean existsByOwnerIdAndOwnerType(Long ownerId, Wallet.OwnerType ownerType);
}
