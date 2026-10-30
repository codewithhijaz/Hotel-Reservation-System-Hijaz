package com.example.hotelreservation.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @Column(name = "room_number", nullable = false, unique = true)
    @NotNull(message = "Room number is required.")
    @Positive(message = "Room number must be positive.")
    private Integer roomNumber;

    @NotNull(message = "Room type is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomType type;

    @NotNull(message = "Room price is required.")
    @DecimalMin(value = "0.01", message = "Room price must be greater than zero.")
    @Digits(integer = 10, fraction = 2, message = "Price format must have at most 10 integer digits and 2 decimal places.")
    @Column(name = "price_per_night", precision = 12, scale = 2, nullable = false)
    private BigDecimal pricePerNight;

    @NotNull(message = "Room status is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoomStatus status = RoomStatus.AVAILABLE;

    @NotNull(message = "Room capacity is required.")
    @Min(value = 1, message = "Room capacity must be at least 1.")
    @Max(value = 20, message = "Room capacity cannot exceed 20.")
    @Column(nullable = false)
    private Integer capacity = 2;

    @Size(max = 500, message = "Description cannot exceed 500 characters.")
    @Column(length = 500)
    private String description;

    public Room() {
    }

    public Room(Integer roomNumber, RoomType type, BigDecimal pricePerNight, Integer capacity, String description) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight != null ? pricePerNight.setScale(2, RoundingMode.HALF_UP) : null;
        this.capacity = capacity;
        this.description = description;
        this.status = RoomStatus.AVAILABLE;
    }

    public Room(Integer roomNumber, RoomType type, Double pricePerNight, Integer capacity, String description) {
        this(roomNumber, type, pricePerNight != null ? BigDecimal.valueOf(pricePerNight) : null, capacity, description);
    }

    public Integer getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(Integer roomNumber) {
        this.roomNumber = roomNumber;
    }

    public RoomType getType() {
        return type;
    }

    public void setType(RoomType type) {
        this.type = type;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight != null ? pricePerNight.setScale(2, RoundingMode.HALF_UP) : null;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status != null ? status : RoomStatus.AVAILABLE;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
