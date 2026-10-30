package com.example.hotelreservation.repository;

import com.example.hotelreservation.model.Reservation;
import com.example.hotelreservation.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("select count(r) > 0 from Reservation r where r.room.roomNumber = :roomNumber and r.status in (com.example.hotelreservation.model.ReservationStatus.CONFIRMED, com.example.hotelreservation.model.ReservationStatus.CHECKED_IN, com.example.hotelreservation.model.ReservationStatus.PENDING) and r.checkIn < :checkOut and r.checkOut > :checkIn")
    boolean hasOverlap(
            @Param("roomNumber") Integer roomNumber,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("cancelled") ReservationStatus cancelled
    );

    List<Reservation> findByCustomer_EmailIgnoreCaseOrderByCreatedAtDesc(String email);

    boolean existsByRoom_RoomNumberAndStatusNot(Integer roomNumber, ReservationStatus status);
}
