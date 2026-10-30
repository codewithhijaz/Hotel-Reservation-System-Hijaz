package com.example.hotelreservation.controller;

import com.example.hotelreservation.model.DeliveryStatus;
import com.example.hotelreservation.model.Notification;
import com.example.hotelreservation.model.NotificationType;
import com.example.hotelreservation.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller exposing notification query endpoints for authorized managers and administrators.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<Notification> getNotifications(
            @RequestParam(required = false) NotificationType type,
            @RequestParam(required = false) DeliveryStatus status,
            @RequestParam(required = false) Long reservationId,
            @RequestParam(required = false) String email
    ) {
        return notificationService.getNotifications(type, status, reservationId, email);
    }

    @GetMapping("/{id}")
    public Notification getNotificationById(@PathVariable Long id) {
        return notificationService.getNotificationById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Notification not found with ID " + id));
    }
}
