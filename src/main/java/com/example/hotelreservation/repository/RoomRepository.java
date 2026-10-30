package com.example.hotelreservation.repository;

import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.RoomStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r where r.roomNumber = :roomNumber")
    Optional<Room> findByIdWithLock(@Param("roomNumber") Integer roomNumber);

    List<Room> findByStatus(RoomStatus status);
}
