package com.ptit.clone.dto;

import com.ptit.clone.entity.Wallet;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WalletResponse {
    private Long id;
    private Long ownerId;
    private Wallet.OwnerType ownerType;
    private BigDecimal balance;

    public static WalletResponse from(Wallet w) {
        return new WalletResponse(w.getId(), w.getOwnerId(), w.getOwnerType(), w.getBalance());
    }
}
