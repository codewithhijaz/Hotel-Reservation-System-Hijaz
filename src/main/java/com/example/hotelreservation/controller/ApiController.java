package com.example.hotelreservation.controller;

import com.example.hotelreservation.dto.BookingRequest;
import com.example.hotelreservation.model.ReservationStatus;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.RoomStatus;
import com.example.hotelreservation.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final HotelService service;

    public ApiController(HotelService service) {
        this.service = service;
    }

    @GetMapping("/rooms")
    public List<Room> rooms(@RequestParam(required = false) RoomStatus status) {
        return service.getRooms(status);
    }

    @GetMapping("/rooms/available")
    public List<Room> available(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(defaultValue = "1") Integer guests
    ) {
        return service.availableRooms(checkIn, checkOut, guests);
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> book(@Valid @RequestBody BookingRequest request) {
        return service.book(request);
    }

    @GetMapping("/reservations")
    public List<Map<String, Object>> reservations() {
        return service.getReservations();
    }

    @GetMapping("/reservations/{id}")
    public Map<String, Object> reservation(@PathVariable Long id) {
        return service.getReservation(id);
    }

    @GetMapping("/reservations/by-email")
    public List<Map<String, Object>> byEmail(@RequestParam String email) {
        return service.findByEmail(email);
    }

    @PatchMapping("/reservations/{id}/cancel")
    public Map<String, Object> cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @GetMapping("/reservations/{id}/bill")
    public Map<String, Object> bill(@PathVariable Long id) {
        return service.getBill(id);
    }

    @PatchMapping("/reservations/{id}/paid")
    public Map<String, Object> paid(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        if (body != null && body.containsKey("amount") && body.get("amount") != null) {
            BigDecimal amt = new BigDecimal(body.get("amount").toString());
            String method = body.containsKey("paymentMethod") && body.get("paymentMethod") != null
                    ? body.get("paymentMethod").toString()
                    : "FRONT_DESK_SIMULATION";
            return service.processPayment(id, amt, method);
        }
        return service.setPaid(id);
    }

    @PostMapping("/reservations/{id}/charges")
    public Map<String, Object> addCharge(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        if (body == null || !body.containsKey("amount") || body.get("amount") == null) {
            throw new IllegalArgumentException("Charge amount is required.");
        }
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String description = body.containsKey("description") && body.get("description") != null
                ? body.get("description").toString()
                : "Additional charge";
        return service.addCharge(id, amount, description);
    }

    @PostMapping("/reservations/{id}/discounts")
    public Map<String, Object> applyDiscount(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        if (body == null || !body.containsKey("amount") || body.get("amount") == null) {
            throw new IllegalArgumentException("Discount amount is required.");
        }
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String reason = body.containsKey("reason") && body.get("reason") != null
                ? body.get("reason").toString()
                : "Promotional discount";
        return service.applyDiscount(id, amount, reason);
    }

    @PatchMapping("/reservations/{id}/check-in")
    public Map<String, Object> checkIn(@PathVariable Long id) {
        return service.checkIn(id);
    }

    @PatchMapping("/reservations/{id}/check-out")
    public Map<String, Object> checkOut(@PathVariable Long id) {
        return service.checkOut(id);
    }

    @PatchMapping("/reservations/{id}/complete")
    public Map<String, Object> complete(@PathVariable Long id) {
        return service.complete(id);
    }

    @PatchMapping("/reservations/{id}/no-show")
    public Map<String, Object> noShow(@PathVariable Long id) {
        return service.noShow(id);
    }

    @PatchMapping("/reservations/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        if (body == null || !body.containsKey("status") || body.get("status") == null || body.get("status").isBlank()) {
            throw new IllegalArgumentException("Target status is required.");
        }
        String statusStr = body.get("status").trim().toUpperCase();
        ReservationStatus target;
        try {
            target = ReservationStatus.valueOf(statusStr);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown reservation status: " + body.get("status"));
        }
        return service.updateStatus(id, target);
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public Room addRoom(@Valid @RequestBody Room room) {
        return service.saveRoom(room);
    }

    @PutMapping("/rooms/{number}")
    public Room updateRoom(@PathVariable Integer number, @Valid @RequestBody Room room) {
        return service.updateRoom(number, room);
    }

    @DeleteMapping("/rooms/{number}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable Integer number) {
        service.deleteRoom(number);
    }

    @PatchMapping("/rooms/{number}/status")
    public Room updateRoomStatus(@PathVariable Integer number, @RequestBody Map<String, String> body) {
        if (body == null || !body.containsKey("status") || body.get("status") == null || body.get("status").isBlank()) {
            throw new IllegalArgumentException("Target room status is required.");
        }
        String statusStr = body.get("status").trim().toUpperCase();
        RoomStatus target;
        try {
            target = RoomStatus.valueOf(statusStr);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown room status: " + body.get("status"));
        }
        return service.updateRoomStatus(number, target);
    }

    @PatchMapping("/rooms/{number}/clean")
    public Room cleanRoom(@PathVariable Integer number) {
        return service.markRoomCleaning(number);
    }

    @PatchMapping("/rooms/{number}/inspect")
    public Room inspectRoom(@PathVariable Integer number) {
        return service.markRoomInspected(number);
    }

    @PatchMapping("/rooms/{number}/ready")
    public Room readyRoom(@PathVariable Integer number) {
        return service.markRoomAvailable(number);
    }

    @PatchMapping("/rooms/{number}/maintenance")
    public Room maintenanceRoom(@PathVariable Integer number) {
        return service.markRoomMaintenance(number);
    }
}
