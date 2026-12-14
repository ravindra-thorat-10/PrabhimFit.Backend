package com.example.prabhim.service;

import java.util.List;
import java.util.UUID;

import com.example.prabhim.dto.notification.NotificationCreateRequest;
import com.example.prabhim.dto.notification.NotificationResponse;

public interface NotificationService {

    List<NotificationResponse> getNotifications(UUID actorUserId);

    NotificationResponse createNotification(NotificationCreateRequest request, UUID actorUserId);

    NotificationResponse markAsRead(String id, UUID actorUserId);

    List<NotificationResponse> markAllAsRead(UUID actorUserId);

    void deleteNotification(String id, UUID actorUserId);

    void clearAllNotifications(UUID actorUserId);
}
