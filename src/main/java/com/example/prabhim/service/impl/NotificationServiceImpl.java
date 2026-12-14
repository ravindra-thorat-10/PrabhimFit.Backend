package com.example.prabhim.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.prabhim.dto.notification.NotificationCreateRequest;
import com.example.prabhim.dto.notification.NotificationResponse;
import com.example.prabhim.entity.Notification;
import com.example.prabhim.entity.User;
import com.example.prabhim.exception.NotificationNotFoundException;
import com.example.prabhim.exception.UserNotFoundException;
import com.example.prabhim.repository.NotificationRepository;
import com.example.prabhim.repository.UserRepository;
import com.example.prabhim.service.NotificationService;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    private User validateAndGetActorUser(UUID actorUserId) {
        if (actorUserId == null) {
            throw new UserNotFoundException("Authenticated user ID cannot be null.");
        }
        return userRepository.findById(actorUserId)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + actorUserId));
    }

    private UUID parseUuid(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new NotificationNotFoundException("Notification ID cannot be empty.");
        }
        try {
            return UUID.fromString(id.trim());
        } catch (IllegalArgumentException e) {
            throw new NotificationNotFoundException("Notification not found with ID: " + id);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(UUID actorUserId) {
        User user = validateAndGetActorUser(actorUserId);
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(n -> mapToResponse(n, user))
                .toList();
    }

    @Override
    public NotificationResponse createNotification(NotificationCreateRequest request, UUID actorUserId) {
        User user = validateAndGetActorUser(actorUserId);
        String ownerEmail = user.getEmail() != null ? user.getEmail().trim().toLowerCase() : null;

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTenantId(ownerEmail);
        notification.setCreatorEmail(ownerEmail);
        notification.setTitle(request.getTitle().trim());
        notification.setMessage(request.getMessage().trim());

        String resolvedType = (request.getType() != null && !request.getType().isBlank())
                ? request.getType().trim().toUpperCase()
                : "SYSTEM";
        notification.setType(resolvedType);
        notification.setCategory(request.getCategory() != null && !request.getCategory().isBlank()
                ? request.getCategory().trim().toUpperCase()
                : resolvedType);
        notification.setPriority(request.getPriority() != null && !request.getPriority().isBlank()
                ? request.getPriority().trim()
                : "info");
        notification.setRead(Boolean.TRUE.equals(request.getIsRead()));
        notification.setActionUrl(request.getActionUrl());
        notification.setActionLabel(request.getActionLabel());
        notification.setMemberId(request.getMemberId());
        notification.setPhone(request.getPhone());

        Notification saved = notificationRepository.save(notification);
        return mapToResponse(saved, user);
    }

    @Override
    public NotificationResponse markAsRead(String id, UUID actorUserId) {
        User user = validateAndGetActorUser(actorUserId);
        UUID uuid = parseUuid(id);

        Notification notification = notificationRepository.findByIdAndUserId(uuid, user.getId())
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found with ID: " + id));

        notification.setRead(true);
        notification.setUpdatedAt(LocalDateTime.now());
        Notification updated = notificationRepository.save(notification);
        return mapToResponse(updated, user);
    }

    @Override
    public List<NotificationResponse> markAllAsRead(UUID actorUserId) {
        User user = validateAndGetActorUser(actorUserId);
        notificationRepository.markAllAsReadByUserId(user.getId(), LocalDateTime.now());
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(n -> mapToResponse(n, user))
                .toList();
    }

    @Override
    public void deleteNotification(String id, UUID actorUserId) {
        User user = validateAndGetActorUser(actorUserId);
        UUID uuid = parseUuid(id);

        Notification notification = notificationRepository.findByIdAndUserId(uuid, user.getId())
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found with ID: " + id));

        notificationRepository.delete(notification);
    }

    @Override
    public void clearAllNotifications(UUID actorUserId) {
        User user = validateAndGetActorUser(actorUserId);
        notificationRepository.deleteByUserId(user.getId());
    }

    private NotificationResponse mapToResponse(Notification notification, User user) {
        String ownerEmail = notification.getTenantId();
        if (ownerEmail == null || ownerEmail.isBlank()) {
            ownerEmail = notification.getCreatorEmail();
        }
        if ((ownerEmail == null || ownerEmail.isBlank()) && user != null && user.getEmail() != null) {
            ownerEmail = user.getEmail().trim().toLowerCase();
        }

        NotificationResponse dto = new NotificationResponse();
        dto.setId(notification.getId());
        dto.setTitle(notification.getTitle());
        dto.setMessage(notification.getMessage());
        dto.setType(notification.getType());
        dto.setCategory(notification.getCategory());
        dto.setPriority(notification.getPriority());
        dto.setIsRead(notification.isRead());
        dto.setActionUrl(notification.getActionUrl());
        dto.setActionLabel(notification.getActionLabel());
        dto.setMemberId(notification.getMemberId());
        dto.setPhone(notification.getPhone());
        dto.setTenantId(ownerEmail);
        dto.setCreatorEmail(ownerEmail);
        dto.setUserEmail(ownerEmail);
        dto.setCreatedAt(notification.getCreatedAt());
        dto.setUpdatedAt(notification.getUpdatedAt());
        return dto;
    }
}
