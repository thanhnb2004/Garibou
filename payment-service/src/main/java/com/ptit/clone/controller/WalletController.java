package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.dto.WalletResponse;
import com.ptit.clone.entity.Wallet;
import com.ptit.clone.exception.AppException;
import com.ptit.clone.service.WalletService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<WalletResponse>> getMyWallet(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "RIDER") String role
    ) {
        Wallet.OwnerType type = resolveType(role);
        Wallet wallet = walletService.getWallet(userId, type);
        return ResponseEntity.ok(ApiResponse.ok(WalletResponse.from(wallet)));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<ApiResponse<WalletResponse>> getByOwner(
            @PathVariable Long ownerId,
            @RequestParam("type") Wallet.OwnerType type
    ) {
        Wallet wallet = walletService.getWallet(ownerId, type);
        return ResponseEntity.ok(ApiResponse.ok(WalletResponse.from(wallet)));
    }

    private Wallet.OwnerType resolveType(String role) {
        return switch (role.toUpperCase()) {
            case "DRIVER" -> Wallet.OwnerType.DRIVER;
            case "RIDER", "USER", "PASSENGER" -> Wallet.OwnerType.USER;
            default -> throw new AppException(HttpStatus.BAD_REQUEST, "Unknown role: " + role);
        };
    }
}
