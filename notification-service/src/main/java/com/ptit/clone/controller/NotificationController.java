package com.ptit.clone.controller;

import com.ptit.clone.dto.ApiResponse;
import com.ptit.clone.entity.Notification;
import com.ptit.clone.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/me")
    public ApiResponse<List<Notification>> listMine(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader(value = "X-User-Role", required = false) String role) {
        Notification.RecipientType type = resolveType(role);
        return ApiResponse.ok(notificationService.listForRecipient(userId, type));
    }

    @PatchMapping("/{id}/read")
    public ApiResponse<Notification> markRead(@PathVariable Long id) {
        return ApiResponse.ok(notificationService.markRead(id));
    }

    private Notification.RecipientType resolveType(String role) {
        if (role == null) return Notification.RecipientType.USER;
        String r = role.toUpperCase();
        if (r.contains("DRIVER")) return Notification.RecipientType.DRIVER;
        return Notification.RecipientType.USER;
    }
}
