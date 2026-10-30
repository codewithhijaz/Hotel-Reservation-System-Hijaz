package com.example.hotelreservation.repository;

import com.example.hotelreservation.model.Bill;
import com.example.hotelreservation.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {

    Optional<Bill> findByReservation_ReservationId(Long reservationId);

    Optional<Bill> findByInvoiceNumber(String invoiceNumber);

    List<Bill> findByPaymentStatus(PaymentStatus status);
}
