package com.example.hotelreservation.controller;

import com.example.hotelreservation.dto.UserSummaryResponse;
import com.example.hotelreservation.service.HotelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Controller providing secure customer-facing self-service account and reservation endpoints.
 * All operations enforce strict customer ownership and session authentication.
 */
@RestController
@RequestMapping("/api/me")
public class CustomerAccountController {

    private final HotelService hotelService;

    public CustomerAccountController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping
    public UserSummaryResponse getProfile() {
        return hotelService.getMyProfile();
    }

    @GetMapping("/reservations")
    public List<Map<String, Object>> getMyReservations() {
        return hotelService.getMyReservations();
    }

    @GetMapping("/reservations/{id}")
    public Map<String, Object> getMyReservation(@PathVariable Long id) {
        return hotelService.getMyReservation(id);
    }

    @GetMapping("/reservations/{id}/bill")
    public Map<String, Object> getMyBill(@PathVariable Long id) {
        return hotelService.getMyBill(id);
    }

    @PatchMapping("/reservations/{id}/cancel")
    public Map<String, Object> cancelMyReservation(@PathVariable Long id) {
        return hotelService.cancelMyReservation(id);
    }

    @PostMapping("/reservations/{id}/pay")
    public Map<String, Object> payMyReservation(@PathVariable Long id,
                                                @RequestBody(required = false) Map<String, Object> body) {
        BigDecimal amount = null;
        String method = "ONLINE_CARD";
        if (body != null) {
            if (body.get("amount") != null) {
                try {
                    amount = new BigDecimal(body.get("amount").toString());
                } catch (Exception ignored) {
                }
            }
            if (body.get("paymentMethod") != null) {
                method = body.get("paymentMethod").toString();
            }
        }
        return hotelService.payMyReservation(id, amount, method);
    }
}
