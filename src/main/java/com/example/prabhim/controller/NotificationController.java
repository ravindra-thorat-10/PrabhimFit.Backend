package com.example.prabhim.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.prabhim.dto.ApiResponse;
import com.example.prabhim.dto.notification.NotificationCreateRequest;
import com.example.prabhim.dto.notification.NotificationResponse;
import com.example.prabhim.service.NotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping({"/api/v1/notifications", "/api/notifications"})
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotifications(
            @AuthenticationPrincipal UUID actorUserId) {
        List<NotificationResponse> notifications = notificationService.getNotifications(actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Notifications retrieved successfully.", notifications));
    }

    @PostMapping({"", "/"})
    public ResponseEntity<ApiResponse<NotificationResponse>> createNotification(
            @Valid @RequestBody NotificationCreateRequest request,
            @AuthenticationPrincipal UUID actorUserId) {
        NotificationResponse created = notificationService.createNotification(request, actorUserId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Notification created successfully.", created));
    }

    @PutMapping({"/{id}/read", "/{id}/read/"})
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @PathVariable String id,
            @AuthenticationPrincipal UUID actorUserId) {
        NotificationResponse updated = notificationService.markAsRead(id, actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read.", updated));
    }

    @PatchMapping({"/{id}/read", "/{id}/read/"})
    public ResponseEntity<ApiResponse<NotificationResponse>> patchMarkAsRead(
            @PathVariable String id,
            @AuthenticationPrincipal UUID actorUserId) {
        NotificationResponse updated = notificationService.markAsRead(id, actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Notification marked as read.", updated));
    }

    @PutMapping({"/read-all", "/read-all/"})
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> markAllAsRead(
            @AuthenticationPrincipal UUID actorUserId) {
        List<NotificationResponse> updated = notificationService.markAllAsRead(actorUserId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read.", updated));
    }

    @PatchMapping({"/read-all", "/read-all/"})
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> patchMarkAllAsRead(
            @AuthenticationPrincipal UUID actorUserId) {
        List<NotificationResponse> updated = notificationService.markAllAsRead(actorUserId);
        return ResponseEntity.ok(ApiResponse.success("All notifications marked as read.", updated));
    }

    @DeleteMapping({"/{id}", "/{id}/"})
    public ResponseEntity<ApiResponse<Void>> deleteNotification(
            @PathVariable String id,
            @AuthenticationPrincipal UUID actorUserId) {
        notificationService.deleteNotification(id, actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Notification deleted successfully."));
    }

    @DeleteMapping({"", "/", "/clear", "/clear/"})
    public ResponseEntity<ApiResponse<Void>> clearAllNotifications(
            @AuthenticationPrincipal UUID actorUserId) {
        notificationService.clearAllNotifications(actorUserId);
        return ResponseEntity.ok(ApiResponse.success("All notifications cleared successfully."));
    }
}
