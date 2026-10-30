package com.example.hotelreservation.repository;

import com.example.hotelreservation.model.DeliveryStatus;
import com.example.hotelreservation.model.Notification;
import com.example.hotelreservation.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByIdempotencyKey(String idempotencyKey);

    List<Notification> findByReservationIdOrderByCreatedAtDesc(Long reservationId);

    List<Notification> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String recipientEmail);

    List<Notification> findByTypeOrderByCreatedAtDesc(NotificationType type);

    List<Notification> findByStatusOrderByCreatedAtDesc(DeliveryStatus status);

    List<Notification> findAllByOrderByCreatedAtDesc();
}
