package com.example.hotelreservation.service;

import com.example.hotelreservation.model.Bill;
import com.example.hotelreservation.model.PaymentStatus;
import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.ReservationStatus;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.RoomStatus;
import com.example.hotelreservation.model.RoomType;
import com.example.hotelreservation.repository.BillRepository;
import com.example.hotelreservation.repository.CustomerRepository;
import com.example.hotelreservation.repository.ReservationRepository;
import com.example.hotelreservation.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for calculating operational analytics, business intelligence metrics,
 * and executive reports across rooms, reservations, billing, and housekeeping.
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;
    private final BillRepository billRepository;
    private final CustomerRepository customerRepository;

    public ReportService(RoomRepository roomRepository,
                         ReservationRepository reservationRepository,
                         BillRepository billRepository,
                         CustomerRepository customerRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
        this.billRepository = billRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Executive overview summary aggregating operational, reservation, revenue, and housekeeping KPIs.
     */
    public Map<String, Object> getSummaryReport(LocalDate queryDate) {
        LocalDate targetDate = queryDate != null ? queryDate : LocalDate.now();

        List<Room> allRooms = roomRepository.findAll();
        List<Reservation> allReservations = reservationRepository.findAll();
        List<Bill> allBills = billRepository.findAll();

        // 1. Rooms & Occupancy KPIs
        long totalRooms = allRooms.size();
        long availableRooms = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.AVAILABLE).count();
        long occupiedRooms = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.OCCUPIED).count();
        long reservedRooms = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.RESERVED).count();
        long maintenanceRooms = allRooms.stream()
                .filter(r -> r.getStatus() == RoomStatus.MAINTENANCE || r.getStatus() == RoomStatus.OUT_OF_ORDER)
                .count();
        long operationalRooms = totalRooms - maintenanceRooms;
        double occupancyRate = operationalRooms > 0
                ? roundRate(((double) occupiedRooms / operationalRooms) * 100.0)
                : 0.0;

        Map<String, Object> roomSummary = new LinkedHashMap<>();
        roomSummary.put("totalRooms", totalRooms);
        roomSummary.put("operationalRooms", operationalRooms);
        roomSummary.put("availableRooms", availableRooms);
        roomSummary.put("occupiedRooms", occupiedRooms);
        roomSummary.put("reservedRooms", reservedRooms);
        roomSummary.put("maintenanceRooms", maintenanceRooms);
        roomSummary.put("occupancyRatePercent", occupancyRate);

        // 2. Reservation Lifecycle KPIs
        long totalReservations = allReservations.size();
        long pendingReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.PENDING).count();
        long confirmedReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.CONFIRMED).count();
        long checkedInReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.CHECKED_IN).count();
        long checkedOutReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.CHECKED_OUT).count();
        long completedReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.COMPLETED).count();
        long cancelledReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.CANCELLED).count();
        long noShowReservations = allReservations.stream().filter(r -> r.getStatus() == ReservationStatus.NO_SHOW).count();

        long todayArrivals = allReservations.stream()
                .filter(r -> targetDate.equals(r.getCheckIn()) && (r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.PENDING))
                .count();
        long todayDepartures = allReservations.stream()
                .filter(r -> targetDate.equals(r.getCheckOut()) && r.getStatus() == ReservationStatus.CHECKED_IN)
                .count();

        Map<String, Object> reservationSummary = new LinkedHashMap<>();
        reservationSummary.put("totalReservations", totalReservations);
        reservationSummary.put("activeReservations", confirmedReservations + checkedInReservations);
        reservationSummary.put("pendingReservations", pendingReservations);
        reservationSummary.put("confirmedReservations", confirmedReservations);
        reservationSummary.put("checkedInReservations", checkedInReservations);
        reservationSummary.put("checkedOutReservations", checkedOutReservations);
        reservationSummary.put("completedReservations", completedReservations);
        reservationSummary.put("cancelledReservations", cancelledReservations);
        reservationSummary.put("noShowReservations", noShowReservations);
        reservationSummary.put("todayExpectedArrivals", todayArrivals);
        reservationSummary.put("todayExpectedDepartures", todayDepartures);

        // 3. Financial KPIs
        BigDecimal totalBilled = allBills.stream()
                .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPaid = allBills.stream()
                .map(b -> b.getPaidAmount() != null ? b.getPaidAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalRefunded = allBills.stream()
                .map(b -> b.getRefundAmount() != null ? b.getRefundAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
        BigDecimal netRevenue = totalPaid.subtract(totalRefunded).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalOutstanding = allBills.stream()
                .map(Bill::getBalanceDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> financialSummary = new LinkedHashMap<>();
        financialSummary.put("totalInvoices", allBills.size());
        financialSummary.put("totalBilled", totalBilled);
        financialSummary.put("totalCollected", totalPaid);
        financialSummary.put("totalRefunded", totalRefunded);
        financialSummary.put("netRevenue", netRevenue);
        financialSummary.put("totalOutstanding", totalOutstanding);

        // 4. Housekeeping KPIs
        long readyRooms = allRooms.stream().filter(r -> r.getStatus().isReadyForCheckIn()).count();
        long dirtyRooms = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.DIRTY).count();
        long cleaningRooms = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.CLEANING).count();
        long inspectionRooms = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.INSPECTION).count();

        Map<String, Object> housekeepingSummary = new LinkedHashMap<>();
        housekeepingSummary.put("readyForCheckIn", readyRooms);
        housekeepingSummary.put("dirtyRooms", dirtyRooms);
        housekeepingSummary.put("cleaningRooms", cleaningRooms);
        housekeepingSummary.put("inspectionRooms", inspectionRooms);
        housekeepingSummary.put("actionRequired", dirtyRooms + cleaningRooms + inspectionRooms);

        // Assemble Summary
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("reportDate", targetDate.toString());
        summary.put("generatedAt", LocalDateTime.now().toString());
        summary.put("rooms", roomSummary);
        summary.put("reservations", reservationSummary);
        summary.put("financial", financialSummary);
        summary.put("housekeeping", housekeepingSummary);
        return summary;
    }

    /**
     * Financial report detailing billed totals, collections, refunds, net revenue,
     * outstanding balances, and breakdowns by payment status and room type.
     */
    public Map<String, Object> getRevenueReport(LocalDate startDate, LocalDate endDate) {
        List<Bill> bills = billRepository.findAll().stream()
                .filter(b -> isWithinDateRange(b.getGeneratedAt().toLocalDate(), startDate, endDate))
                .toList();

        BigDecimal totalBilled = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalRefunded = BigDecimal.ZERO;
        BigDecimal totalOutstanding = BigDecimal.ZERO;

        for (Bill b : bills) {
            if (b.getAmount() != null) totalBilled = totalBilled.add(b.getAmount());
            if (b.getPaidAmount() != null) totalPaid = totalPaid.add(b.getPaidAmount());
            if (b.getRefundAmount() != null) totalRefunded = totalRefunded.add(b.getRefundAmount());
            totalOutstanding = totalOutstanding.add(b.getBalanceDue());
        }

        totalBilled = totalBilled.setScale(2, RoundingMode.HALF_UP);
        totalPaid = totalPaid.setScale(2, RoundingMode.HALF_UP);
        totalRefunded = totalRefunded.setScale(2, RoundingMode.HALF_UP);
        totalOutstanding = totalOutstanding.setScale(2, RoundingMode.HALF_UP);
        BigDecimal netRevenue = totalPaid.subtract(totalRefunded).setScale(2, RoundingMode.HALF_UP);

        // Breakdown by Payment Status
        Map<PaymentStatus, List<Bill>> byStatus = bills.stream()
                .collect(Collectors.groupingBy(Bill::getPaymentStatus));

        Map<String, Object> paymentStatusBreakdown = new LinkedHashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            List<Bill> statusBills = byStatus.getOrDefault(status, List.of());
            BigDecimal statusBilled = statusBills.stream()
                    .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
            BigDecimal statusPaid = statusBills.stream()
                    .map(b -> b.getPaidAmount() != null ? b.getPaidAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("count", statusBills.size());
            detail.put("totalBilled", statusBilled);
            detail.put("totalCollected", statusPaid);
            paymentStatusBreakdown.put(status.name(), detail);
        }

        // Breakdown by Room Type
        Map<RoomType, List<Bill>> byRoomType = bills.stream()
                .filter(b -> b.getReservation() != null && b.getReservation().getRoom() != null)
                .collect(Collectors.groupingBy(b -> b.getReservation().getRoom().getType()));

        Map<String, Object> roomTypeBreakdown = new LinkedHashMap<>();
        for (RoomType type : RoomType.values()) {
            List<Bill> typeBills = byRoomType.getOrDefault(type, List.of());
            BigDecimal typeBilled = typeBills.stream()
                    .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
            BigDecimal typePaid = typeBills.stream()
                    .map(b -> b.getPaidAmount() != null ? b.getPaidAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("invoiceCount", typeBills.size());
            detail.put("revenueBilled", typeBilled);
            detail.put("revenueCollected", typePaid);
            roomTypeBreakdown.put(type.name(), detail);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("startDate", startDate != null ? startDate.toString() : null);
        report.put("endDate", endDate != null ? endDate.toString() : null);
        report.put("totalInvoices", bills.size());
        report.put("totalBilled", totalBilled);
        report.put("totalCollected", totalPaid);
        report.put("totalRefunded", totalRefunded);
        report.put("netRevenue", netRevenue);
        report.put("totalOutstanding", totalOutstanding);
        report.put("byPaymentStatus", paymentStatusBreakdown);
        report.put("byRoomType", roomTypeBreakdown);
        return report;
    }

    /**
     * Occupancy report measuring physical and reserved room occupancy rates,
     * breakdown by room type, and optional daily breakdown for a date range.
     */
    public Map<String, Object> getOccupancyReport(LocalDate queryDate, LocalDate startDate, LocalDate endDate) {
        LocalDate targetDate = queryDate != null ? queryDate : LocalDate.now();
        List<Room> allRooms = roomRepository.findAll();
        List<Reservation> allReservations = reservationRepository.findAll();

        long totalRooms = allRooms.size();
        long maintenanceRooms = allRooms.stream()
                .filter(r -> r.getStatus() == RoomStatus.MAINTENANCE || r.getStatus() == RoomStatus.OUT_OF_ORDER)
                .count();
        long operationalRooms = totalRooms - maintenanceRooms;

        // Occupied count on target date: active reservations covering target date
        List<Reservation> activeOnTarget = allReservations.stream()
                .filter(r -> r.getStatus().blocksInventory())
                .filter(r -> !targetDate.isBefore(r.getCheckIn()) && targetDate.isBefore(r.getCheckOut()))
                .toList();

        long occupiedOnTarget = activeOnTarget.size();
        if (targetDate.equals(LocalDate.now())) {
            // Include physical room status if today
            long physicallyOccupied = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.OCCUPIED).count();
            if (physicallyOccupied > occupiedOnTarget) {
                occupiedOnTarget = physicallyOccupied;
            }
        }

        double occupancyRate = operationalRooms > 0
                ? roundRate(((double) occupiedOnTarget / operationalRooms) * 100.0)
                : 0.0;

        // Breakdown by Room Type
        Map<RoomType, List<Room>> roomsByType = allRooms.stream().collect(Collectors.groupingBy(Room::getType));
        Map<String, Object> byRoomType = new LinkedHashMap<>();

        for (RoomType type : RoomType.values()) {
            List<Room> typeRooms = roomsByType.getOrDefault(type, List.of());
            long typeTotal = typeRooms.size();
            long typeOperational = typeRooms.stream()
                    .filter(r -> r.getStatus() != RoomStatus.MAINTENANCE && r.getStatus() != RoomStatus.OUT_OF_ORDER)
                    .count();
            long typeOccupied = activeOnTarget.stream()
                    .filter(r -> r.getRoom() != null && r.getRoom().getType() == type)
                    .count();
            double typeRate = typeOperational > 0
                    ? roundRate(((double) typeOccupied / typeOperational) * 100.0)
                    : 0.0;

            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("totalRooms", typeTotal);
            detail.put("operationalRooms", typeOperational);
            detail.put("occupiedRooms", typeOccupied);
            detail.put("occupancyRatePercent", typeRate);
            byRoomType.put(type.name(), detail);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("queryDate", targetDate.toString());
        report.put("totalRooms", totalRooms);
        report.put("operationalRooms", operationalRooms);
        report.put("maintenanceRooms", maintenanceRooms);
        report.put("occupiedRooms", occupiedOnTarget);
        report.put("availableRooms", Math.max(0, operationalRooms - occupiedOnTarget));
        report.put("occupancyRatePercent", occupancyRate);
        report.put("byRoomType", byRoomType);

        // Daily breakdown if date range provided (capped at 90 days)
        if (startDate != null && endDate != null && !startDate.isAfter(endDate)) {
            long days = ChronoUnit.DAYS.between(startDate, endDate) + 1;
            if (days > 90) {
                days = 90;
            }
            List<Map<String, Object>> dailyBreakdown = new ArrayList<>();
            for (int i = 0; i < days; i++) {
                LocalDate d = startDate.plusDays(i);
                long dailyOccupied = allReservations.stream()
                        .filter(r -> r.getStatus().blocksInventory())
                        .filter(r -> !d.isBefore(r.getCheckIn()) && d.isBefore(r.getCheckOut()))
                        .count();
                double dailyRate = operationalRooms > 0
                        ? roundRate(((double) dailyOccupied / operationalRooms) * 100.0)
                        : 0.0;

                Map<String, Object> dayMap = new LinkedHashMap<>();
                dayMap.put("date", d.toString());
                dayMap.put("totalRooms", totalRooms);
                dayMap.put("operationalRooms", operationalRooms);
                dayMap.put("occupiedRooms", dailyOccupied);
                dayMap.put("occupancyRatePercent", dailyRate);
                dailyBreakdown.add(dayMap);
            }
            report.put("dailyBreakdown", dailyBreakdown);
        }

        return report;
    }

    /**
     * Reservation analytics detailing volumes, status distributions, cancellation rates,
     * no-show rates, stay length averages, and arrival/departure operations.
     */
    public Map<String, Object> getReservationsReport(LocalDate startDate, LocalDate endDate) {
        List<Reservation> reservations = reservationRepository.findAll().stream()
                .filter(r -> isWithinDateRange(r.getCheckIn(), startDate, endDate))
                .toList();

        long total = reservations.size();
        Map<ReservationStatus, Long> countsByStatus = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getStatus, Collectors.counting()));

        long confirmed = countsByStatus.getOrDefault(ReservationStatus.CONFIRMED, 0L);
        long checkedIn = countsByStatus.getOrDefault(ReservationStatus.CHECKED_IN, 0L);
        long checkedOut = countsByStatus.getOrDefault(ReservationStatus.CHECKED_OUT, 0L);
        long completed = countsByStatus.getOrDefault(ReservationStatus.COMPLETED, 0L);
        long cancelled = countsByStatus.getOrDefault(ReservationStatus.CANCELLED, 0L);
        long noShow = countsByStatus.getOrDefault(ReservationStatus.NO_SHOW, 0L);
        long pending = countsByStatus.getOrDefault(ReservationStatus.PENDING, 0L);

        double cancellationRate = total > 0 ? roundRate(((double) cancelled / total) * 100.0) : 0.0;
        double noShowRate = total > 0 ? roundRate(((double) noShow / total) * 100.0) : 0.0;
        double completionRate = total > 0 ? roundRate(((double) (completed + checkedOut) / total) * 100.0) : 0.0;

        LocalDate today = LocalDate.now();
        long todayArrivals = reservations.stream()
                .filter(r -> today.equals(r.getCheckIn()) && (r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.PENDING))
                .count();
        long todayDepartures = reservations.stream()
                .filter(r -> today.equals(r.getCheckOut()) && r.getStatus() == ReservationStatus.CHECKED_IN)
                .count();

        // Calculate average length of stay and guest statistics
        long totalNights = 0;
        long totalGuests = 0;
        for (Reservation r : reservations) {
            long nights = ChronoUnit.DAYS.between(r.getCheckIn(), r.getCheckOut());
            totalNights += Math.max(1, nights);
            totalGuests += r.getGuests() != null ? r.getGuests() : 1;
        }

        double averageStayNights = total > 0 ? roundRate((double) totalNights / total) : 0.0;
        double averageGuestsPerBooking = total > 0 ? roundRate((double) totalGuests / total) : 0.0;

        Map<String, Object> byStatusMap = new LinkedHashMap<>();
        for (ReservationStatus status : ReservationStatus.values()) {
            byStatusMap.put(status.name(), countsByStatus.getOrDefault(status, 0L));
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("startDate", startDate != null ? startDate.toString() : null);
        report.put("endDate", endDate != null ? endDate.toString() : null);
        report.put("totalReservations", total);
        report.put("cancellationRatePercent", cancellationRate);
        report.put("noShowRatePercent", noShowRate);
        report.put("completionRatePercent", completionRate);
        report.put("todayExpectedArrivals", todayArrivals);
        report.put("todayExpectedDepartures", todayDepartures);
        report.put("averageStayNights", averageStayNights);
        report.put("averageGuestsPerBooking", averageGuestsPerBooking);
        report.put("totalNightsBooked", totalNights);
        report.put("byStatus", byStatusMap);
        return report;
    }

    /**
     * Room performance report tracking bookings, nights sold, and revenue generated per room and room type.
     */
    public Map<String, Object> getRoomsReport() {
        List<Room> rooms = roomRepository.findAll();
        List<Reservation> reservations = reservationRepository.findAll();
        List<Bill> bills = billRepository.findAll();

        // Map bills by reservation ID
        Map<Long, Bill> billByResId = bills.stream()
                .filter(b -> b.getReservation() != null && b.getReservation().getReservationId() != null)
                .collect(Collectors.toMap(b -> b.getReservation().getReservationId(), b -> b, (b1, b2) -> b1));

        // Group non-cancelled reservations by room number
        Map<Integer, List<Reservation>> resByRoom = reservations.stream()
                .filter(r -> r.getRoom() != null && r.getStatus() != ReservationStatus.CANCELLED)
                .collect(Collectors.groupingBy(r -> r.getRoom().getRoomNumber()));

        List<Map<String, Object>> roomDetails = new ArrayList<>();

        for (Room room : rooms) {
            List<Reservation> roomRes = resByRoom.getOrDefault(room.getRoomNumber(), List.of());
            long totalBookings = roomRes.size();
            long totalNights = 0;
            BigDecimal roomRevenue = BigDecimal.ZERO;
            BigDecimal roomPaid = BigDecimal.ZERO;

            for (Reservation r : roomRes) {
                long nights = ChronoUnit.DAYS.between(r.getCheckIn(), r.getCheckOut());
                totalNights += Math.max(1, nights);

                Bill bill = billByResId.get(r.getReservationId());
                if (bill != null) {
                    if (bill.getAmount() != null) roomRevenue = roomRevenue.add(bill.getAmount());
                    if (bill.getPaidAmount() != null) roomPaid = roomPaid.add(bill.getPaidAmount());
                }
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("roomNumber", room.getRoomNumber());
            item.put("type", room.getType().name());
            item.put("pricePerNight", room.getPricePerNight());
            item.put("capacity", room.getCapacity());
            item.put("status", room.getStatus().name());
            item.put("totalBookings", totalBookings);
            item.put("totalNightsBooked", totalNights);
            item.put("totalRevenueBilled", roomRevenue.setScale(2, RoundingMode.HALF_UP));
            item.put("totalRevenueCollected", roomPaid.setScale(2, RoundingMode.HALF_UP));
            roomDetails.add(item);
        }

        // Aggregate by room type
        Map<RoomType, List<Room>> roomsByType = rooms.stream().collect(Collectors.groupingBy(Room::getType));
        Map<String, Object> byRoomType = new LinkedHashMap<>();

        for (RoomType type : RoomType.values()) {
            List<Room> typeRooms = roomsByType.getOrDefault(type, List.of());
            long typeCount = typeRooms.size();
            long typeBookings = 0;
            long typeNights = 0;
            BigDecimal typeRevenue = BigDecimal.ZERO;

            for (Room r : typeRooms) {
                List<Reservation> rRes = resByRoom.getOrDefault(r.getRoomNumber(), List.of());
                typeBookings += rRes.size();
                for (Reservation res : rRes) {
                    typeNights += Math.max(1, ChronoUnit.DAYS.between(res.getCheckIn(), res.getCheckOut()));
                    Bill bill = billByResId.get(res.getReservationId());
                    if (bill != null && bill.getAmount() != null) {
                        typeRevenue = typeRevenue.add(bill.getAmount());
                    }
                }
            }

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("roomCount", typeCount);
            summary.put("totalBookings", typeBookings);
            summary.put("totalNightsBooked", typeNights);
            summary.put("totalRevenueBilled", typeRevenue.setScale(2, RoundingMode.HALF_UP));
            byRoomType.put(type.name(), summary);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalRooms", rooms.size());
        report.put("byRoomType", byRoomType);
        report.put("rooms", roomDetails);
        return report;
    }

    /**
     * Payments and invoice health report tracking balances, collection rates, and payment methods.
     */
    public Map<String, Object> getPaymentsReport(LocalDate startDate, LocalDate endDate) {
        List<Bill> bills = billRepository.findAll().stream()
                .filter(b -> isWithinDateRange(b.getGeneratedAt().toLocalDate(), startDate, endDate))
                .toList();

        BigDecimal totalBilled = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalRefunded = BigDecimal.ZERO;
        BigDecimal totalOutstanding = BigDecimal.ZERO;

        for (Bill b : bills) {
            if (b.getAmount() != null) totalBilled = totalBilled.add(b.getAmount());
            if (b.getPaidAmount() != null) totalPaid = totalPaid.add(b.getPaidAmount());
            if (b.getRefundAmount() != null) totalRefunded = totalRefunded.add(b.getRefundAmount());
            totalOutstanding = totalOutstanding.add(b.getBalanceDue());
        }

        totalBilled = totalBilled.setScale(2, RoundingMode.HALF_UP);
        totalPaid = totalPaid.setScale(2, RoundingMode.HALF_UP);
        totalRefunded = totalRefunded.setScale(2, RoundingMode.HALF_UP);
        totalOutstanding = totalOutstanding.setScale(2, RoundingMode.HALF_UP);

        double collectionRate = totalBilled.compareTo(BigDecimal.ZERO) > 0
                ? roundRate((totalPaid.doubleValue() / totalBilled.doubleValue()) * 100.0)
                : 0.0;

        // Group by status
        Map<PaymentStatus, List<Bill>> byStatus = bills.stream().collect(Collectors.groupingBy(Bill::getPaymentStatus));
        Map<String, Object> statusMap = new LinkedHashMap<>();
        for (PaymentStatus status : PaymentStatus.values()) {
            List<Bill> sBills = byStatus.getOrDefault(status, List.of());
            BigDecimal sBilled = sBills.stream()
                    .map(b -> b.getAmount() != null ? b.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
            BigDecimal sPaid = sBills.stream()
                    .map(b -> b.getPaidAmount() != null ? b.getPaidAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
            BigDecimal sDue = sBills.stream()
                    .map(Bill::getBalanceDue)
                    .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);

            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("count", sBills.size());
            detail.put("totalBilled", sBilled);
            detail.put("totalCollected", sPaid);
            detail.put("totalOutstanding", sDue);
            statusMap.put(status.name(), detail);
        }

        // Group by payment method
        Map<String, Long> methodCounts = bills.stream()
                .filter(b -> b.getPaymentMethod() != null && !b.getPaymentMethod().isBlank())
                .collect(Collectors.groupingBy(Bill::getPaymentMethod, Collectors.counting()));

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("startDate", startDate != null ? startDate.toString() : null);
        report.put("endDate", endDate != null ? endDate.toString() : null);
        report.put("totalInvoices", bills.size());
        report.put("totalBilled", totalBilled);
        report.put("totalCollected", totalPaid);
        report.put("totalRefunded", totalRefunded);
        report.put("totalOutstanding", totalOutstanding);
        report.put("collectionRatePercent", collectionRate);
        report.put("byPaymentStatus", statusMap);
        report.put("paymentMethods", methodCounts);
        return report;
    }

    /**
     * Housekeeping and room readiness operational report detailing readiness counts,
     * rooms requiring attention, and turnaround priorities.
     */
    public Map<String, Object> getHousekeepingReport() {
        List<Room> allRooms = roomRepository.findAll();

        long totalRooms = allRooms.size();
        Map<RoomStatus, Long> countsByStatus = allRooms.stream()
                .collect(Collectors.groupingBy(Room::getStatus, Collectors.counting()));

        long readyCount = allRooms.stream().filter(r -> r.getStatus().isReadyForCheckIn()).count();
        long dirtyCount = countsByStatus.getOrDefault(RoomStatus.DIRTY, 0L);
        long cleaningCount = countsByStatus.getOrDefault(RoomStatus.CLEANING, 0L);
        long inspectionCount = countsByStatus.getOrDefault(RoomStatus.INSPECTION, 0L);
        long maintenanceCount = countsByStatus.getOrDefault(RoomStatus.MAINTENANCE, 0L);
        long outOfOrderCount = countsByStatus.getOrDefault(RoomStatus.OUT_OF_ORDER, 0L);
        long actionRequired = dirtyCount + cleaningCount + inspectionCount;
        long outOfService = maintenanceCount + outOfOrderCount;

        Map<String, Object> byStatusMap = new LinkedHashMap<>();
        for (RoomStatus status : RoomStatus.values()) {
            byStatusMap.put(status.name(), countsByStatus.getOrDefault(status, 0L));
        }

        // Rooms requiring housekeeping or maintenance attention
        List<Map<String, Object>> attentionList = allRooms.stream()
                .filter(r -> r.getStatus() != RoomStatus.AVAILABLE && r.getStatus() != RoomStatus.RESERVED && r.getStatus() != RoomStatus.OCCUPIED)
                .sorted(Comparator.comparingInt(this::getHousekeepingPriority))
                .map(r -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("roomNumber", r.getRoomNumber());
                    item.put("type", r.getType().name());
                    item.put("status", r.getStatus().name());
                    item.put("actionNeeded", getActionNeededText(r.getStatus()));
                    item.put("description", r.getDescription());
                    return item;
                })
                .toList();

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("totalRooms", totalRooms);
        report.put("readyForCheckInCount", readyCount);
        report.put("actionRequiredCount", actionRequired);
        report.put("outOfServiceCount", outOfService);
        report.put("byStatus", byStatusMap);
        report.put("roomsRequiringAttention", attentionList);
        return report;
    }

    private int getHousekeepingPriority(Room r) {
        return switch (r.getStatus()) {
            case DIRTY -> 1;
            case CLEANING -> 2;
            case INSPECTION -> 3;
            case MAINTENANCE -> 4;
            case OUT_OF_ORDER -> 5;
            default -> 10;
        };
    }

    private String getActionNeededText(RoomStatus status) {
        return switch (status) {
            case DIRTY -> "Needs room turnover and cleaning";
            case CLEANING -> "Cleaning in progress";
            case INSPECTION -> "Cleaned, awaiting supervisor inspection";
            case MAINTENANCE -> "Under maintenance inspection or repair";
            case OUT_OF_ORDER -> "Out of order - unserviceable";
            default -> "None";
        };
    }

    private boolean isWithinDateRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (date == null) return false;
        if (startDate != null && date.isBefore(startDate)) return false;
        if (endDate != null && date.isAfter(endDate)) return false;
        return true;
    }

    private double roundRate(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
