package com.example.hotelreservation.service;

import com.example.hotelreservation.dto.BookingRequest;
import com.example.hotelreservation.dto.UserSummaryResponse;
import com.example.hotelreservation.model.AuditActionType;
import com.example.hotelreservation.model.AuditEntityType;
import com.example.hotelreservation.model.Bill;
import com.example.hotelreservation.model.Customer;
import com.example.hotelreservation.model.PaymentStatus;
import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.ReservationStatus;
import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.RoomStatus;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.BillRepository;
import com.example.hotelreservation.repository.CustomerRepository;
import com.example.hotelreservation.repository.ReservationRepository;
import com.example.hotelreservation.repository.RoomRepository;
import com.example.hotelreservation.repository.UserAccountRepository;
import com.example.hotelreservation.exception.ReservationConflictException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class HotelService {

    private final RoomRepository rooms;
    private final CustomerRepository customers;
    private final ReservationRepository reservations;
    private final BillRepository bills;
    private final UserAccountRepository userAccountRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public HotelService(RoomRepository rooms,
                        CustomerRepository customers,
                        ReservationRepository reservations,
                        BillRepository bills,
                        UserAccountRepository userAccountRepository,
                        AuditService auditService,
                        NotificationService notificationService) {
        this.rooms = rooms;
        this.customers = customers;
        this.reservations = reservations;
        this.bills = bills;
        this.userAccountRepository = userAccountRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    public List<Room> getRooms() {
        return rooms.findAll();
    }

    public List<Room> getRooms(RoomStatus status) {
        if (status == null) {
            return rooms.findAll();
        }
        return rooms.findByStatus(status);
    }

    public List<Room> availableRooms(LocalDate in, LocalDate out, Integer guests) {
        validateDates(in, out);
        if (guests == null || guests < 1) {
            throw new IllegalArgumentException("Guest count must be at least 1.");
        }
        return rooms.findAll().stream()
                .filter(r -> r.getStatus() != RoomStatus.MAINTENANCE && r.getStatus() != RoomStatus.OUT_OF_ORDER)
                .filter(r -> r.getCapacity() >= guests)
                .filter(r -> !reservations.hasOverlap(r.getRoomNumber(), in, out, ReservationStatus.CANCELLED))
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Map<String, Object> book(BookingRequest req) {
        if (req == null) {
            throw new IllegalArgumentException("Booking request cannot be null.");
        }
        if (req.roomNumber() == null || req.roomNumber() <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        validateDates(req.checkIn(), req.checkOut());
        if (req.guests() == null || req.guests() < 1) {
            throw new IllegalArgumentException("Guest count must be at least 1.");
        }

        // Ownership enforcement for CUSTOMER role
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            if (!req.email().trim().equalsIgnoreCase(current.getEmail())) {
                throw new AccessDeniedException("Customers may only make reservations using their own email address.");
            }
        }

        // Concurrency control: Acquire pessimistic write lock (SELECT FOR UPDATE) on the room record
        // to serialize overlapping booking attempts for the same room.
        Room room = rooms.findByIdWithLock(req.roomNumber())
                .orElseThrow(() -> new IllegalArgumentException("Room not found."));

        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new IllegalArgumentException("This room is under maintenance.");
        }
        if (room.getStatus() == RoomStatus.OUT_OF_ORDER) {
            throw new IllegalArgumentException("This room is out of order.");
        }
        if (req.guests() > room.getCapacity()) {
            throw new IllegalArgumentException("This room's capacity is " + room.getCapacity() + " guest(s).");
        }
        if (reservations.hasOverlap(room.getRoomNumber(), req.checkIn(), req.checkOut(), ReservationStatus.CANCELLED)) {
            throw new ReservationConflictException("This room is not available for those dates.");
        }

        Customer customer = customers.save(new Customer(req.name(), req.phone(), req.email()));

        Reservation reservation = new Reservation(
                customer,
                room,
                req.checkIn(),
                req.checkOut(),
                req.guests(),
                ReservationStatus.CONFIRMED
        );
        reservation = reservations.save(reservation);

        long nights = ChronoUnit.DAYS.between(req.checkIn(), req.checkOut());
        BigDecimal amount = room.getPricePerNight()
                .multiply(BigDecimal.valueOf(nights))
                .setScale(2, RoundingMode.HALF_UP);

        Bill bill = bills.save(new Bill(reservation, amount));

        auditService.logAction(
                AuditActionType.RESERVATION_CREATED,
                AuditEntityType.RESERVATION,
                String.valueOf(reservation.getReservationId()),
                null,
                ReservationStatus.CONFIRMED.name(),
                "Reservation #" + reservation.getReservationId() + " created for Room " + room.getRoomNumber() + " by " + customer.getEmail(),
                true
        );

        notificationService.sendBookingCreated(reservation, bill);

        return reservationView(reservation, bill);
    }

    public List<Map<String, Object>> getReservations() {
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to list all reservations.");
        }
        return reservations.findAll().stream()
                .sorted(Comparator.comparing(Reservation::getCreatedAt).reversed())
                .map(r -> reservationView(r, bills.findByReservation_ReservationId(r.getReservationId()).orElse(null)))
                .toList();
    }

    public Map<String, Object> getReservation(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        // Ownership enforcement for CUSTOMER role
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
                throw new AccessDeniedException("You do not have permission to view this reservation.");
            }
        }

        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    public List<Map<String, Object>> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return List.of();
        }
        String normalizedEmail = email.trim().toLowerCase();

        // Ownership enforcement for CUSTOMER role
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            if (!normalizedEmail.equalsIgnoreCase(current.getEmail())) {
                throw new AccessDeniedException("You may only search for your own reservations.");
            }
        }

        return reservations.findByCustomer_EmailIgnoreCaseOrderByCreatedAtDesc(normalizedEmail).stream()
                .map(r -> reservationView(r, bills.findByReservation_ReservationId(r.getReservationId()).orElse(null)))
                .toList();
    }

    @Transactional
    public Map<String, Object> cancel(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        // Ownership enforcement for CUSTOMER role
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
                throw new AccessDeniedException("You do not have permission to cancel this reservation.");
            }
        }

        if (r.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalArgumentException("Reservation is already cancelled.");
        }

        if (!r.getStatus().canTransitionTo(ReservationStatus.CANCELLED)) {
            throw new IllegalStateException("Cannot cancel reservation with status " + r.getStatus()
                    + ". Only CONFIRMED or PENDING reservations can be cancelled.");
        }

        ReservationStatus prevResStatus = r.getStatus();
        r.setStatus(ReservationStatus.CANCELLED);
        reservations.save(r);

        Room room = r.getRoom();
        if (room.getStatus() == RoomStatus.RESERVED || room.getStatus() == RoomStatus.OCCUPIED) {
            room.setStatus(RoomStatus.AVAILABLE);
            rooms.save(room);
        }

        auditService.logAction(
                AuditActionType.RESERVATION_CANCELLED,
                AuditEntityType.RESERVATION,
                String.valueOf(id),
                prevResStatus.name(),
                ReservationStatus.CANCELLED.name(),
                "Reservation #" + id + " cancelled",
                true
        );

        notificationService.sendBookingCancelled(r);

        Bill b = bills.findByReservation_ReservationId(id).orElse(null);
        if (b != null && (b.getPaymentStatus() == PaymentStatus.PAID || b.getPaymentStatus() == PaymentStatus.PARTIALLY_PAID)) {
            b.setRefundAmount(b.getPaidAmount());
            b.setPaymentStatus(PaymentStatus.REFUNDED);
            b.setRefundedAt(LocalDateTime.now());
            bills.save(b);

            auditService.logAction(
                    AuditActionType.REFUND_RECORDED,
                    AuditEntityType.BILL,
                    String.valueOf(b.getBillId()),
                    PaymentStatus.PAID.name(),
                    PaymentStatus.REFUNDED.name(),
                    "Refund of " + b.getRefundAmount() + " recorded for Reservation #" + id,
                    true
            );

            notificationService.sendRefundRecorded(r, b);
        }
        return reservationView(r, b);
    }

    @Transactional
    public Map<String, Object> checkIn(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to perform check-in operations.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        if (!r.getStatus().canTransitionTo(ReservationStatus.CHECKED_IN)) {
            throw new IllegalStateException("Cannot check in reservation with status " + r.getStatus()
                    + ". Only CONFIRMED reservations can be checked in.");
        }

        Room room = r.getRoom();
        if (room.getStatus() == RoomStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot check in: room " + room.getRoomNumber() + " is currently OCCUPIED.");
        }
        if (room.getStatus() == RoomStatus.DIRTY) {
            throw new IllegalStateException("Cannot check in: room " + room.getRoomNumber() + " is DIRTY and requires housekeeping.");
        }
        if (room.getStatus() == RoomStatus.CLEANING) {
            throw new IllegalStateException("Cannot check in: room " + room.getRoomNumber() + " is currently being CLEANED.");
        }
        if (room.getStatus() == RoomStatus.MAINTENANCE || room.getStatus() == RoomStatus.OUT_OF_ORDER) {
            throw new IllegalStateException("Cannot check in: room " + room.getRoomNumber() + " is currently under " + room.getStatus() + ".");
        }

        ReservationStatus prevStatus = r.getStatus();
        r.setStatus(ReservationStatus.CHECKED_IN);
        reservations.save(r);

        room.setStatus(RoomStatus.OCCUPIED);
        rooms.save(room);

        auditService.logAction(
                AuditActionType.RESERVATION_CHECKED_IN,
                AuditEntityType.RESERVATION,
                String.valueOf(id),
                prevStatus.name(),
                ReservationStatus.CHECKED_IN.name(),
                "Guest checked in to Room " + room.getRoomNumber() + " (Reservation #" + id + ")",
                true
        );

        notificationService.sendCheckInCompleted(r);

        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    @Transactional
    public Map<String, Object> checkOut(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to perform check-out operations.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        if (!r.getStatus().canTransitionTo(ReservationStatus.CHECKED_OUT)) {
            throw new IllegalStateException("Cannot check out reservation with status " + r.getStatus()
                    + ". Only CHECKED_IN reservations can be checked out.");
        }

        ReservationStatus prevStatus = r.getStatus();
        r.setStatus(ReservationStatus.CHECKED_OUT);
        reservations.save(r);

        Room room = r.getRoom();
        room.setStatus(RoomStatus.DIRTY);
        rooms.save(room);

        auditService.logAction(
                AuditActionType.RESERVATION_CHECKED_OUT,
                AuditEntityType.RESERVATION,
                String.valueOf(id),
                prevStatus.name(),
                ReservationStatus.CHECKED_OUT.name(),
                "Guest checked out from Room " + room.getRoomNumber() + " (Reservation #" + id + ")",
                true
        );

        notificationService.sendCheckOutCompleted(r, bills.findByReservation_ReservationId(id).orElse(null));

        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    @Transactional
    public Map<String, Object> complete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to complete reservations.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        if (!r.getStatus().canTransitionTo(ReservationStatus.COMPLETED)) {
            throw new IllegalStateException("Cannot complete reservation with status " + r.getStatus()
                    + ". Only CHECKED_OUT reservations can be completed.");
        }

        ReservationStatus prevStatus = r.getStatus();
        r.setStatus(ReservationStatus.COMPLETED);
        reservations.save(r);

        Room room = r.getRoom();
        if (room.getStatus() == RoomStatus.OCCUPIED) {
            room.setStatus(RoomStatus.DIRTY);
            rooms.save(room);
        }

        auditService.logAction(
                AuditActionType.RESERVATION_COMPLETED,
                AuditEntityType.RESERVATION,
                String.valueOf(id),
                prevStatus.name(),
                ReservationStatus.COMPLETED.name(),
                "Reservation #" + id + " completed",
                true
        );

        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    @Transactional
    public Map<String, Object> noShow(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to mark reservations as no-show.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        if (!r.getStatus().canTransitionTo(ReservationStatus.NO_SHOW)) {
            throw new IllegalStateException("Cannot mark reservation as NO_SHOW with status " + r.getStatus()
                    + ". Only CONFIRMED reservations can be marked as NO_SHOW.");
        }

        ReservationStatus prevStatus = r.getStatus();
        r.setStatus(ReservationStatus.NO_SHOW);
        reservations.save(r);

        Room room = r.getRoom();
        if (room.getStatus() == RoomStatus.RESERVED || room.getStatus() == RoomStatus.OCCUPIED) {
            room.setStatus(RoomStatus.AVAILABLE);
            rooms.save(room);
        }

        auditService.logAction(
                AuditActionType.RESERVATION_MARKED_NO_SHOW,
                AuditEntityType.RESERVATION,
                String.valueOf(id),
                prevStatus.name(),
                ReservationStatus.NO_SHOW.name(),
                "Reservation #" + id + " marked as NO_SHOW",
                true
        );

        notificationService.sendNoShowRecorded(r);

        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    @Transactional
    public Map<String, Object> updateStatus(Long id, ReservationStatus target) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        if (target == null) {
            throw new IllegalArgumentException("Target reservation status is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER && target != ReservationStatus.CANCELLED) {
            throw new AccessDeniedException("Customers are not permitted to update reservation status.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        if (target == ReservationStatus.CANCELLED) {
            return cancel(id);
        }

        if (!r.getStatus().canTransitionTo(target)) {
            throw new IllegalStateException("Invalid reservation status transition from " + r.getStatus()
                    + " to " + target + ".");
        }

        r.setStatus(target);
        reservations.save(r);
        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    @Transactional
    public Room saveRoom(Room room) {
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to manage rooms.");
        }
        if (room == null) {
            throw new IllegalArgumentException("Room data is required.");
        }
        if (room.getRoomNumber() == null || room.getRoomNumber() <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        if (rooms.existsById(room.getRoomNumber())) {
            throw new IllegalArgumentException("Room " + room.getRoomNumber() + " already exists.");
        }
        if (room.getType() == null) {
            throw new IllegalArgumentException("Room type is required.");
        }
        if (room.getPricePerNight() == null || room.getPricePerNight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Room price must be greater than zero.");
        }
        if (room.getCapacity() == null || room.getCapacity() < 1) {
            throw new IllegalArgumentException("Room capacity must be at least 1.");
        }
        if (room.getStatus() == null) {
            room.setStatus(RoomStatus.AVAILABLE);
        }
        Room saved = rooms.save(room);
        auditService.logAction(
                AuditActionType.ROOM_CREATED,
                AuditEntityType.ROOM,
                String.valueOf(saved.getRoomNumber()),
                null,
                saved.getStatus().name(),
                "Room " + saved.getRoomNumber() + " created (" + saved.getType() + ")",
                true
        );
        return saved;
    }

    @Transactional
    public Room updateRoom(Integer number, Room incoming) {
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to manage rooms.");
        }
        if (number == null || number <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        Room room = rooms.findById(number)
                .orElseThrow(() -> new IllegalArgumentException("Room not found."));

        if (incoming == null) {
            throw new IllegalArgumentException("Room data is required.");
        }
        if (incoming.getType() == null) {
            throw new IllegalArgumentException("Room type is required.");
        }
        if (incoming.getPricePerNight() == null || incoming.getPricePerNight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Room price must be greater than zero.");
        }
        if (incoming.getCapacity() == null || incoming.getCapacity() < 1) {
            throw new IllegalArgumentException("Room capacity must be at least 1.");
        }
        if (incoming.getStatus() == null) {
            throw new IllegalArgumentException("Room status is required.");
        }

        RoomStatus prevRoomStatus = room.getStatus();
        room.setType(incoming.getType());
        room.setPricePerNight(incoming.getPricePerNight());
        room.setCapacity(incoming.getCapacity());
        room.setDescription(incoming.getDescription());
        room.setStatus(incoming.getStatus());
        Room saved = rooms.save(room);

        auditService.logAction(
                AuditActionType.ROOM_UPDATED,
                AuditEntityType.ROOM,
                String.valueOf(number),
                prevRoomStatus.name(),
                saved.getStatus().name(),
                "Room " + number + " updated",
                true
        );
        return saved;
    }

    @Transactional
    public void deleteRoom(Integer number) {
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to manage rooms.");
        }
        if (number == null || !rooms.existsById(number)) {
            throw new IllegalArgumentException("Room not found.");
        }
        if (reservations.existsByRoom_RoomNumberAndStatusNot(number, ReservationStatus.CANCELLED)) {
            throw new IllegalArgumentException("Cannot delete a room with active reservations.");
        }
        rooms.deleteById(number);
        auditService.logAction(
                AuditActionType.ROOM_DELETED,
                AuditEntityType.ROOM,
                String.valueOf(number),
                "EXISTING",
                "DELETED",
                "Room " + number + " deleted",
                true
        );
    }

    @Transactional
    public Room updateRoomStatus(Integer roomNumber, RoomStatus newStatus) {
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to update room status.");
        }
        if (roomNumber == null || roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Target room status is required.");
        }
        Room room = rooms.findById(roomNumber)
                .orElseThrow(() -> new IllegalArgumentException("Room not found."));

        if (room.getStatus() == newStatus) {
            return room;
        }

        if (!room.getStatus().canTransitionTo(newStatus)) {
            throw new IllegalStateException("Invalid room status transition from " + room.getStatus() + " to " + newStatus + ".");
        }

        RoomStatus prev = room.getStatus();
        room.setStatus(newStatus);
        Room saved = rooms.save(room);

        AuditActionType action = switch (newStatus) {
            case CLEANING -> AuditActionType.ROOM_CLEANING_STARTED;
            case INSPECTION -> AuditActionType.ROOM_INSPECTED;
            case AVAILABLE -> AuditActionType.ROOM_MARKED_AVAILABLE;
            case MAINTENANCE -> AuditActionType.ROOM_SENT_TO_MAINTENANCE;
            default -> AuditActionType.ROOM_STATUS_CHANGED;
        };

        auditService.logAction(
                action,
                AuditEntityType.ROOM,
                String.valueOf(roomNumber),
                prev.name(),
                newStatus.name(),
                "Room " + roomNumber + " status transitioned from " + prev + " to " + newStatus,
                true
        );

        if (newStatus == RoomStatus.AVAILABLE) {
            notificationService.sendRoomReady(saved);
        }

        return saved;
    }

    @Transactional
    public Room markRoomCleaning(Integer roomNumber) {
        return updateRoomStatus(roomNumber, RoomStatus.CLEANING);
    }

    @Transactional
    public Room markRoomInspected(Integer roomNumber) {
        return updateRoomStatus(roomNumber, RoomStatus.INSPECTION);
    }

    @Transactional
    public Room markRoomAvailable(Integer roomNumber) {
        return updateRoomStatus(roomNumber, RoomStatus.AVAILABLE);
    }

    @Transactional
    public Room markRoomMaintenance(Integer roomNumber) {
        return updateRoomStatus(roomNumber, RoomStatus.MAINTENANCE);
    }

    @Transactional
    public Room markRoomOutOfOrder(Integer roomNumber) {
        return updateRoomStatus(roomNumber, RoomStatus.OUT_OF_ORDER);
    }

    @Transactional
    public Map<String, Object> setPaid(Long id) {
        return processPayment(id, null, "FRONT_DESK_SIMULATION");
    }

    @Transactional
    public Map<String, Object> processPayment(Long id, BigDecimal paymentAmount, String paymentMethod) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to record payments.");
        }
        Bill b = bills.findByReservation_ReservationId(id)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found."));

        if (b.getReservation().getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled reservation cannot be marked paid.");
        }
        if (b.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Bill is already fully paid.");
        }

        PaymentStatus prevPayStatus = b.getPaymentStatus();
        BigDecimal payVal = paymentAmount != null ? paymentAmount.setScale(2, RoundingMode.HALF_UP) : b.getBalanceDue();
        if (payVal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        BigDecimal newPaid = b.getPaidAmount().add(payVal).setScale(2, RoundingMode.HALF_UP);
        b.setPaidAmount(newPaid);
        b.setPaymentMethod(paymentMethod != null && !paymentMethod.isBlank() ? paymentMethod : "FRONT_DESK_SIMULATION");
        b.setPaidAt(LocalDateTime.now());

        if (newPaid.compareTo(b.getAmount()) >= 0) {
            b.setPaymentStatus(PaymentStatus.PAID);
        } else {
            b.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }

        bills.save(b);

        auditService.logAction(
                AuditActionType.PAYMENT_RECORDED,
                AuditEntityType.BILL,
                String.valueOf(b.getBillId()),
                prevPayStatus.name(),
                b.getPaymentStatus().name(),
                "Payment of " + payVal + " recorded via " + b.getPaymentMethod() + " for Reservation #" + id,
                true
        );

        notificationService.sendPaymentReceived(b.getReservation(), b, payVal);

        return reservationView(b.getReservation(), b);
    }

    @Transactional
    public Map<String, Object> addCharge(Long id, BigDecimal chargeAmount, String description) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to add charges.");
        }
        if (chargeAmount == null || chargeAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Charge amount must be greater than zero.");
        }
        Bill b = bills.findByReservation_ReservationId(id)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found."));

        if (b.getReservation().getStatus() == ReservationStatus.CANCELLED
                || b.getReservation().getStatus() == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot add charges to a cancelled or completed reservation.");
        }

        BigDecimal prevTotal = b.getAmount();
        b.setAdditionalCharges(b.getAdditionalCharges().add(chargeAmount).setScale(2, RoundingMode.HALF_UP));
        b.recalculateTotal();
        if (b.getPaidAmount().compareTo(b.getAmount()) < 0 && b.getPaymentStatus() == PaymentStatus.PAID) {
            b.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }
        bills.save(b);

        auditService.logAction(
                AuditActionType.PAYMENT_UPDATED,
                AuditEntityType.BILL,
                String.valueOf(b.getBillId()),
                prevTotal.toString(),
                b.getAmount().toString(),
                "Additional charge of " + chargeAmount + " added to Reservation #" + id,
                true
        );

        return reservationView(b.getReservation(), b);
    }

    @Transactional
    public Map<String, Object> applyDiscount(Long id, BigDecimal discountAmount, String reason) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to apply discounts.");
        }
        if (discountAmount == null || discountAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Discount amount must be greater than zero.");
        }
        Bill b = bills.findByReservation_ReservationId(id)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found."));

        if (b.getReservation().getStatus() == ReservationStatus.CANCELLED
                || b.getReservation().getStatus() == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot apply discount to a cancelled or completed reservation.");
        }

        BigDecimal prevTotal = b.getAmount();
        b.setDiscountAmount(b.getDiscountAmount().add(discountAmount).setScale(2, RoundingMode.HALF_UP));
        b.recalculateTotal();
        bills.save(b);

        auditService.logAction(
                AuditActionType.PAYMENT_UPDATED,
                AuditEntityType.BILL,
                String.valueOf(b.getBillId()),
                prevTotal.toString(),
                b.getAmount().toString(),
                "Discount of " + discountAmount + " applied to Reservation #" + id,
                true
        );
        return reservationView(b.getReservation(), b);
    }

    @Transactional
    public Map<String, Object> setTax(Long id, BigDecimal taxAmount) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Customers are not permitted to modify tax.");
        }
        if (taxAmount == null || taxAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tax amount cannot be negative.");
        }
        Bill b = bills.findByReservation_ReservationId(id)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found."));

        b.setTaxAmount(taxAmount.setScale(2, RoundingMode.HALF_UP));
        b.recalculateTotal();
        bills.save(b);
        return reservationView(b.getReservation(), b);
    }

    public Map<String, Object> getBill(Long reservationId) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        Reservation r = reservations.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found."));

        // Ownership enforcement for CUSTOMER role
        UserAccount current = getCurrentUser();
        if (current != null && current.getRole() == Role.CUSTOMER) {
            if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
                throw new AccessDeniedException("You do not have permission to view this bill.");
            }
        }

        Bill b = bills.findByReservation_ReservationId(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found for this reservation."));
        return billView(b);
    }

    public UserSummaryResponse getMyProfile() {
        UserAccount current = getCurrentUser();
        if (current == null) {
            throw new AccessDeniedException("Authentication is required.");
        }
        return new UserSummaryResponse(
                current.getId(),
                current.getUsername(),
                current.getEmail(),
                current.getRole().name()
        );
    }

    public List<Map<String, Object>> getMyReservations() {
        UserAccount current = getCurrentUser();
        if (current == null) {
            throw new AccessDeniedException("Authentication is required.");
        }
        return reservations.findByCustomer_EmailIgnoreCaseOrderByCreatedAtDesc(current.getEmail()).stream()
                .map(r -> reservationView(r, bills.findByReservation_ReservationId(r.getReservationId()).orElse(null)))
                .toList();
    }

    public Map<String, Object> getMyReservation(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current == null) {
            throw new AccessDeniedException("Authentication is required.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Reservation not found with ID " + id));

        if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new AccessDeniedException("You do not have permission to view this reservation.");
        }

        return reservationView(r, bills.findByReservation_ReservationId(id).orElse(null));
    }

    public Map<String, Object> getMyBill(Long reservationId) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current == null) {
            throw new AccessDeniedException("Authentication is required.");
        }
        Reservation r = reservations.findById(reservationId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Reservation not found with ID " + reservationId));

        if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new AccessDeniedException("You do not have permission to view this bill.");
        }

        Bill b = bills.findByReservation_ReservationId(reservationId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Bill not found for reservation ID " + reservationId));
        return billView(b);
    }

    @Transactional
    public Map<String, Object> cancelMyReservation(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current == null) {
            throw new AccessDeniedException("Authentication is required.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Reservation not found with ID " + id));

        if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new AccessDeniedException("You do not have permission to cancel this reservation.");
        }

        return cancel(id);
    }

    @Transactional
    public Map<String, Object> payMyReservation(Long id, BigDecimal paymentAmount, String paymentMethod) {
        if (id == null) {
            throw new IllegalArgumentException("Reservation ID is required.");
        }
        UserAccount current = getCurrentUser();
        if (current == null) {
            throw new AccessDeniedException("Authentication is required.");
        }
        Reservation r = reservations.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Reservation not found with ID " + id));

        if (!r.getCustomer().getEmail().equalsIgnoreCase(current.getEmail())) {
            throw new AccessDeniedException("You do not have permission to pay for this reservation.");
        }

        Bill b = bills.findByReservation_ReservationId(id)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found."));

        if (r.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalArgumentException("Cancelled reservation cannot be marked paid.");
        }
        if (b.getPaymentStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Bill is already fully paid.");
        }

        PaymentStatus prevPayStatus = b.getPaymentStatus();
        BigDecimal payVal = paymentAmount != null ? paymentAmount.setScale(2, RoundingMode.HALF_UP) : b.getBalanceDue();
        if (payVal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }

        BigDecimal newPaid = b.getPaidAmount().add(payVal).setScale(2, RoundingMode.HALF_UP);
        b.setPaidAmount(newPaid);
        b.setPaymentMethod(paymentMethod != null && !paymentMethod.isBlank() ? paymentMethod : "ONLINE_CARD");
        b.setPaidAt(LocalDateTime.now());

        if (newPaid.compareTo(b.getAmount()) >= 0) {
            b.setPaymentStatus(PaymentStatus.PAID);
        } else {
            b.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }

        bills.save(b);

        auditService.logAction(
                AuditActionType.PAYMENT_RECORDED,
                AuditEntityType.BILL,
                String.valueOf(b.getBillId()),
                prevPayStatus.name(),
                b.getPaymentStatus().name(),
                "Customer online payment of " + payVal + " recorded via " + b.getPaymentMethod() + " for Reservation #" + id,
                true
        );

        notificationService.sendPaymentReceived(b.getReservation(), b, payVal);

        return reservationView(b.getReservation(), b);
    }

    private void validateDates(LocalDate in, LocalDate out) {
        if (in == null || out == null) {
            throw new IllegalArgumentException("Check-in and check-out dates are required.");
        }
        if (!out.isAfter(in)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        if (in.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in cannot be in the past.");
        }
    }

    private UserAccount getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return userAccountRepository.findByUsernameIgnoreCase(auth.getName())
                .or(() -> userAccountRepository.findByEmailIgnoreCase(auth.getName()))
                .orElse(null);
    }

    private Map<String, Object> reservationView(Reservation r, Bill b) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("reservationId", r.getReservationId());
        m.put("customerId", r.getCustomer().getCustomerId());
        m.put("customerName", r.getCustomer().getName());
        m.put("phone", r.getCustomer().getPhone());
        m.put("email", r.getCustomer().getEmail());
        m.put("roomNumber", r.getRoom().getRoomNumber());
        m.put("roomType", r.getRoom().getType());
        m.put("pricePerNight", r.getRoom().getPricePerNight());
        m.put("checkIn", r.getCheckIn());
        m.put("checkOut", r.getCheckOut());
        m.put("nights", ChronoUnit.DAYS.between(r.getCheckIn(), r.getCheckOut()));
        m.put("guests", r.getGuests());
        m.put("status", r.getStatus());
        m.put("billId", b == null ? null : b.getBillId());
        m.put("invoiceNumber", b == null ? null : b.getInvoiceNumber());
        m.put("subtotal", b == null ? null : b.getSubtotal());
        m.put("taxAmount", b == null ? null : b.getTaxAmount());
        m.put("discountAmount", b == null ? null : b.getDiscountAmount());
        m.put("additionalCharges", b == null ? null : b.getAdditionalCharges());
        m.put("amount", b == null ? null : b.getAmount());
        m.put("totalAmount", b == null ? null : b.getAmount());
        m.put("paidAmount", b == null ? null : b.getPaidAmount());
        m.put("refundAmount", b == null ? null : b.getRefundAmount());
        m.put("balanceDue", b == null ? null : b.getBalanceDue());
        m.put("paymentStatus", b == null ? null : b.getPaymentStatus());
        m.put("paymentMethod", b == null ? null : b.getPaymentMethod());
        m.put("paidAt", b == null ? null : b.getPaidAt());
        m.put("refundedAt", b == null ? null : b.getRefundedAt());
        m.put("createdAt", r.getCreatedAt());
        return m;
    }

    private Map<String, Object> billView(Bill b) {
        return reservationView(b.getReservation(), b);
    }
}
