package com.example.hotelreservation.service;

import com.example.hotelreservation.model.Bill;
import com.example.hotelreservation.model.DeliveryChannel;
import com.example.hotelreservation.model.DeliveryStatus;
import com.example.hotelreservation.model.Notification;
import com.example.hotelreservation.model.NotificationType;
import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.NotificationRepository;
import com.example.hotelreservation.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for creating, dispatching (simulated), and managing notification events
 * across hotel reservation and operational lifecycles.
 */
@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserAccountRepository userAccountRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserAccountRepository userAccountRepository) {
        this.notificationRepository = notificationRepository;
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Records and dispatches a notification event with idempotency protection.
     */
    public Notification sendNotification(Notification notification) {
        if (notification == null) {
            throw new IllegalArgumentException("Notification cannot be null.");
        }

        // Idempotency check: if notification with same key exists, return existing
        if (notification.getIdempotencyKey() != null && !notification.getIdempotencyKey().isBlank()) {
            Optional<Notification> existing = notificationRepository.findByIdempotencyKey(notification.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }

        if (notification.getStatus() == null) {
            notification.setStatus(DeliveryStatus.SENT);
        }
        if (notification.getChannel() == null) {
            notification.setChannel(DeliveryChannel.EMAIL);
        }
        if (notification.getAttemptCount() == null || notification.getAttemptCount() < 1) {
            notification.setAttemptCount(1);
        }
        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(LocalDateTime.now());
        }

        // Simulated delivery execution
        if (notification.getStatus() == DeliveryStatus.SENT && notification.getSentAt() == null) {
            notification.setSentAt(LocalDateTime.now());
        } else if (notification.getStatus() == DeliveryStatus.FAILED && notification.getFailedAt() == null) {
            notification.setFailedAt(LocalDateTime.now());
        }

        return notificationRepository.save(notification);
    }

    public Notification sendBookingCreated(Reservation reservation, Bill bill) {
        if (reservation == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "BOOKING_CREATED-" + reservation.getReservationId();

        Notification notif = new Notification(
                NotificationType.BOOKING_CREATED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                bill != null ? bill.getBillId() : null,
                "Haven House: Reservation Confirmed #" + reservation.getReservationId(),
                "Dear " + reservation.getCustomer().getName() + ", your booking for Room " + reservation.getRoom().getRoomNumber()
                        + " (" + reservation.getRoom().getType() + ") is confirmed from " + reservation.getCheckIn()
                        + " to " + reservation.getCheckOut() + ". Invoice: " + (bill != null ? bill.getInvoiceNumber() : "N/A") + ".",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendBookingCancelled(Reservation reservation) {
        if (reservation == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "BOOKING_CANCELLED-" + reservation.getReservationId();

        Notification notif = new Notification(
                NotificationType.BOOKING_CANCELLED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                null,
                "Haven House: Reservation Cancelled #" + reservation.getReservationId(),
                "Dear " + reservation.getCustomer().getName() + ", your reservation #" + reservation.getReservationId()
                        + " for Room " + reservation.getRoom().getRoomNumber() + " has been successfully cancelled.",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendRefundRecorded(Reservation reservation, Bill bill) {
        if (reservation == null || bill == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "REFUND_RECORDED-" + reservation.getReservationId();

        Notification notif = new Notification(
                NotificationType.REFUND_RECORDED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                bill.getBillId(),
                "Haven House: Refund Recorded for Reservation #" + reservation.getReservationId(),
                "Dear " + reservation.getCustomer().getName() + ", a refund of ₹" + bill.getRefundAmount()
                        + " has been recorded for your cancelled reservation #" + reservation.getReservationId() + ".",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendCheckInCompleted(Reservation reservation) {
        if (reservation == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "CHECK_IN-" + reservation.getReservationId();

        Notification notif = new Notification(
                NotificationType.CHECK_IN_COMPLETED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                null,
                "Haven House: Welcome - Check-In Completed for Room " + reservation.getRoom().getRoomNumber(),
                "Welcome to Haven House, " + reservation.getCustomer().getName() + "! You have checked in to Room "
                        + reservation.getRoom().getRoomNumber() + ". Check-out date: " + reservation.getCheckOut() + ".",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendCheckOutCompleted(Reservation reservation, Bill bill) {
        if (reservation == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "CHECK_OUT-" + reservation.getReservationId();

        Notification notif = new Notification(
                NotificationType.CHECK_OUT_COMPLETED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                bill != null ? bill.getBillId() : null,
                "Haven House: Check-Out Completed for Reservation #" + reservation.getReservationId(),
                "Thank you for staying with us, " + reservation.getCustomer().getName() + "! Check-out is complete for Room "
                        + reservation.getRoom().getRoomNumber() + ". Invoice #" + (bill != null ? bill.getInvoiceNumber() : "N/A") + ".",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendNoShowRecorded(Reservation reservation) {
        if (reservation == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "NO_SHOW-" + reservation.getReservationId();

        Notification notif = new Notification(
                NotificationType.NO_SHOW_RECORDED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                null,
                "Haven House: No-Show Notice for Reservation #" + reservation.getReservationId(),
                "Dear " + reservation.getCustomer().getName() + ", your reservation #" + reservation.getReservationId()
                        + " was marked as no-show and room inventory has been released.",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendPaymentReceived(Reservation reservation, Bill bill, BigDecimal amountPaid) {
        if (reservation == null || bill == null) return null;
        Long userId = resolveUserId(reservation.getCustomer().getEmail());
        String idempotencyKey = "PAYMENT-" + bill.getBillId() + "-" + System.currentTimeMillis();

        Notification notif = new Notification(
                NotificationType.PAYMENT_RECEIVED,
                userId,
                reservation.getCustomer().getEmail(),
                reservation.getCustomer().getPhone(),
                reservation.getReservationId(),
                bill.getBillId(),
                "Haven House: Payment Received for Invoice #" + bill.getInvoiceNumber(),
                "Payment of ₹" + amountPaid + " received for Reservation #" + reservation.getReservationId()
                        + ". Balance due: ₹" + bill.getBalanceDue() + ".",
                DeliveryChannel.EMAIL,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    public Notification sendRoomReady(Room room) {
        if (room == null) return null;
        String idempotencyKey = "ROOM_READY-" + room.getRoomNumber() + "-" + System.currentTimeMillis();

        Notification notif = new Notification(
                NotificationType.ROOM_READY,
                null,
                null,
                null,
                null,
                null,
                "Haven House Operations: Room " + room.getRoomNumber() + " is Ready",
                "Room " + room.getRoomNumber() + " (" + room.getType() + ") has been cleaned, inspected, and is now AVAILABLE.",
                DeliveryChannel.SYSTEM,
                DeliveryStatus.SENT,
                idempotencyKey
        );
        return sendNotification(notif);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotifications(NotificationType type,
                                              DeliveryStatus status,
                                              Long reservationId,
                                              String email) {
        if (reservationId != null) {
            return notificationRepository.findByReservationIdOrderByCreatedAtDesc(reservationId);
        }
        if (email != null && !email.isBlank()) {
            return notificationRepository.findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(email);
        }
        if (type != null) {
            return notificationRepository.findByTypeOrderByCreatedAtDesc(type);
        }
        if (status != null) {
            return notificationRepository.findByStatusOrderByCreatedAtDesc(status);
        }
        return notificationRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }

    private Long resolveUserId(String email) {
        if (email == null) return null;
        return userAccountRepository.findByEmailIgnoreCase(email)
                .map(UserAccount::getId)
                .orElse(null);
    }
}
