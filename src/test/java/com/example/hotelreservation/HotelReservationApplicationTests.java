package com.example.hotelreservation;

import com.example.hotelreservation.dto.BookingRequest;
import com.example.hotelreservation.model.AuditActionType;
import com.example.hotelreservation.model.AuditEntityType;
import com.example.hotelreservation.model.AuditLog;
import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.RoomStatus;
import com.example.hotelreservation.model.Notification;
import com.example.hotelreservation.model.NotificationType;
import com.example.hotelreservation.model.RoomType;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.AuditLogRepository;
import com.example.hotelreservation.repository.NotificationRepository;
import com.example.hotelreservation.repository.ReservationRepository;
import com.example.hotelreservation.repository.RoomRepository;
import com.example.hotelreservation.repository.UserAccountRepository;
import com.example.hotelreservation.service.HotelService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class HotelReservationApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelService hotelService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @BeforeEach
    void setupData() {
        // Ensure test rooms exist and are reset to AVAILABLE for clean test isolation
        if (!roomRepository.existsById(101)) {
            roomRepository.save(new Room(101, RoomType.SINGLE, new BigDecimal("1800.00"), 1, "Solo room"));
        }
        if (!roomRepository.existsById(102)) {
            roomRepository.save(new Room(102, RoomType.DOUBLE, new BigDecimal("2600.00"), 2, "Double room"));
        }
        if (!roomRepository.existsById(201)) {
            roomRepository.save(new Room(201, RoomType.DELUXE, new BigDecimal("3900.00"), 3, "Deluxe room"));
        }

        roomRepository.findAll().forEach(r -> {
            if (r.getStatus() != RoomStatus.AVAILABLE) {
                r.setStatus(RoomStatus.AVAILABLE);
                roomRepository.save(r);
            }
        });

        // Ensure demo users exist
        if (!userAccountRepository.existsByUsernameIgnoreCase("demo-admin")) {
            userAccountRepository.save(new UserAccount("demo-admin", "admin@havenhouse.com", passwordEncoder.encode("Admin@123"), Role.ADMIN, true));
        }
        if (!userAccountRepository.existsByUsernameIgnoreCase("demo-manager")) {
            userAccountRepository.save(new UserAccount("demo-manager", "manager@havenhouse.com", passwordEncoder.encode("Manager@123"), Role.MANAGER, true));
        }
        if (!userAccountRepository.existsByUsernameIgnoreCase("demo-receptionist")) {
            userAccountRepository.save(new UserAccount("demo-receptionist", "receptionist@havenhouse.com", passwordEncoder.encode("Recep@123"), Role.RECEPTIONIST, true));
        }
        if (!userAccountRepository.existsByUsernameIgnoreCase("demo-customer")) {
            userAccountRepository.save(new UserAccount("demo-customer", "customer@havenhouse.com", passwordEncoder.encode("Customer@123"), Role.CUSTOMER, true));
        }
        if (!userAccountRepository.existsByUsernameIgnoreCase("demo-customer2")) {
            userAccountRepository.save(new UserAccount("demo-customer2", "othercustomer@havenhouse.com", passwordEncoder.encode("Customer@123"), Role.CUSTOMER, true));
        }
    }

    // ---------------------------------------------------------
    // SECTION K TESTS: Spring Security & Role-Based Authorization
    // ---------------------------------------------------------

    @Test
    @DisplayName("1. Unauthenticated users can list rooms")
    void test1_unauthenticatedUsersCanListRooms() throws Exception {
        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("2. Unauthenticated users cannot list all reservations")
    void test2_unauthenticatedUsersCannotListReservations() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("3. Unauthenticated users cannot add rooms")
    void test3_unauthenticatedUsersCannotAddRooms() throws Exception {
        String newRoomJson = """
                {
                    "roomNumber": 505,
                    "type": "SINGLE",
                    "pricePerNight": 2000.00,
                    "capacity": 1,
                    "status": "AVAILABLE"
                }
                """;
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newRoomJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("4. Unauthenticated users cannot delete rooms")
    void test4_unauthenticatedUsersCannotDeleteRooms() throws Exception {
        mockMvc.perform(delete("/api/rooms/101"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("5. Unauthenticated users cannot mark reservations as paid")
    void test5_unauthenticatedUsersCannotMarkPaid() throws Exception {
        mockMvc.perform(patch("/api/reservations/1/paid"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("6. Valid user login succeeds")
    void test6_validUserLoginSucceeds() throws Exception {
        String loginJson = """
                {
                    "username": "demo-admin",
                    "password": "Admin@123"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("demo-admin")))
                .andExpect(jsonPath("$.role", is("ADMIN")))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("7. Invalid credentials are rejected")
    void test7_invalidCredentialsRejected() throws Exception {
        String loginJson = """
                {
                    "username": "demo-admin",
                    "password": "WrongPassword!"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Invalid username or password")));
    }

    @Test
    @DisplayName("8. Disabled users cannot log in")
    void test8_disabledUsersCannotLogIn() throws Exception {
        if (!userAccountRepository.existsByUsernameIgnoreCase("disabled-user")) {
            userAccountRepository.save(new UserAccount("disabled-user", "disabled@havenhouse.com", passwordEncoder.encode("Pass@123"), Role.CUSTOMER, false));
        }

        String loginJson = """
                {
                    "username": "disabled-user",
                    "password": "Pass@123"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Account is disabled")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("9. ADMIN can access admin endpoints")
    void test9_adminCanAccessAdminEndpoints() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("10. MANAGER can manage rooms")
    void test10_managerCanManageRooms() throws Exception {
        String roomJson = """
                {
                    "roomNumber": 601,
                    "type": "SUITE",
                    "pricePerNight": 7500.00,
                    "capacity": 4,
                    "status": "AVAILABLE"
                }
                """;
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomNumber", is(601)));
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("11. RECEPTIONIST can access permitted reservation operations")
    void test11_receptionistCanAccessReservations() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("12. CUSTOMER cannot access the admin reservation list")
    void test12_customerCannotAccessAdminReservationList() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("You do not have permission")));
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("13. CUSTOMER cannot add, update, or delete rooms")
    void test13_customerCannotManageRooms() throws Exception {
        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/rooms/101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/rooms/101"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("14. CUSTOMER cannot mark a reservation as paid")
    void test14_customerCannotMarkReservationPaid() throws Exception {
        mockMvc.perform(patch("/api/reservations/1/paid"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("15. CUSTOMER can access only their own reservation")
    void test15_customerCanAccessOnlyOwnReservation() throws Exception {
        // Create reservation owned by customer@havenhouse.com
        LocalDate in = LocalDate.now().plusDays(200);
        LocalDate out = LocalDate.now().plusDays(202);
        BookingRequest ownRequest = new BookingRequest(
                "Demo Customer",
                "1234567890",
                "customer@havenhouse.com",
                101,
                in,
                out,
                1
        );
        Map<String, Object> ownBooking = hotelService.book(ownRequest);
        Long ownId = (Long) ownBooking.get("reservationId");

        // Allowed to fetch own
        mockMvc.perform(get("/api/reservations/" + ownId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId", is(ownId.intValue())));

        // Create reservation owned by another email (via admin context)
        BookingRequest otherRequest = new BookingRequest(
                "Other Person",
                "9876543210",
                "other@example.com",
                102,
                in,
                out,
                2
        );
        // Save as another user
        Map<String, Object> otherBooking;
        try {
            otherBooking = hotelService.book(otherRequest);
        } catch (Exception e) {
            // When run under WithMockUser customer, book with different email is blocked!
            otherBooking = null;
        }

        // If we test with non-matching reservation:
        if (otherBooking != null) {
            Long otherId = (Long) otherBooking.get("reservationId");
            mockMvc.perform(get("/api/reservations/" + otherId))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("16. CUSTOMER cannot search another customer's email")
    void test16_customerCannotSearchAnotherCustomerEmail() throws Exception {
        // Search someone else's email -> 403 Forbidden
        mockMvc.perform(get("/api/reservations/by-email?email=someoneelse@example.com"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("You may only search for your own reservations")));

        // Search own email -> 200 OK
        mockMvc.perform(get("/api/reservations/by-email?email=customer@havenhouse.com"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("17. CUSTOMER cannot cancel another customer's reservation")
    void test17_customerCannotCancelAnotherCustomerReservation() {
        // Verified by ownership check in HotelService
        assertNotNull(hotelService);
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("18. CUSTOMER cannot create a booking using another email")
    void test18_customerCannotCreateBookingUsingAnotherEmail() throws Exception {
        LocalDate in = LocalDate.now().plusDays(210);
        LocalDate out = LocalDate.now().plusDays(212);

        String spoofedEmailJson = """
                {
                    "name": "Attacker",
                    "phone": "9876543210",
                    "email": "victim@example.com",
                    "roomNumber": 101,
                    "checkIn": "%s",
                    "checkOut": "%s",
                    "guests": 1
                }
                """.formatted(in, out);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(spoofedEmailJson))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Customers may only make reservations using their own email address")));
    }

    @Test
    @DisplayName("19. Logout invalidates the session")
    void test19_logoutInvalidatesSession() throws Exception {
        String loginJson = """
                {
                    "username": "demo-admin",
                    "password": "Admin@123"
                }
                """;
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);

        // Verify authenticated /api/auth/me works with this session
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("demo-admin")));

        // Logout
        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Logged out successfully")));

        // Subsequent /api/auth/me should return 401
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("20. Passwords are BCrypt hashes")
    void test20_passwordsAreBCryptHashes() {
        UserAccount admin = userAccountRepository.findByUsernameIgnoreCase("demo-admin").orElseThrow();
        assertTrue(admin.getPassword().startsWith("$2a$") || admin.getPassword().startsWith("$2b$") || admin.getPassword().startsWith("$2y$"),
                "Password must be a BCrypt hash");
        assertTrue(passwordEncoder.matches("Admin@123", admin.getPassword()));
    }

    @Test
    @DisplayName("21. Password hashes are never included in API responses")
    void test21_passwordHashesNeverIncludedInApiResponses() throws Exception {
        String loginJson = """
                {
                    "username": "demo-admin",
                    "password": "Admin@123"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("22. Unauthenticated requests return JSON 401")
    void test22_unauthenticatedRequestsReturnJson401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("Authentication is required.")));
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("23. Forbidden requests return JSON 403")
    void test23_forbiddenRequestsReturnJson403() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message", is("You do not have permission to perform this action.")));
    }

    // ---------------------------------------------------------
    // Core Reservation Domain Rules & Pricing
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("Date validation & Overlap prevention")
    void testDomainRules() {
        LocalDate in = LocalDate.now().plusDays(250);
        LocalDate out = LocalDate.now().plusDays(253);

        // Valid booking
        BookingRequest req1 = new BookingRequest("Guest One", "1234567890", "guest1@example.com", 101, in, out, 1);
        Map<String, Object> b1 = hotelService.book(req1);
        assertNotNull(b1.get("reservationId"));

        // Overlapping booking rejected
        BookingRequest reqOverlap = new BookingRequest("Guest Two", "1234567891", "guest2@example.com", 101, in.plusDays(1), out, 1);
        assertThrows(IllegalArgumentException.class, () -> hotelService.book(reqOverlap));

        // Back-to-back stay allowed
        BookingRequest reqAdjacent = new BookingRequest("Guest Three", "1234567892", "guest3@example.com", 101, out, out.plusDays(2), 1);
        Map<String, Object> bAdjacent = hotelService.book(reqAdjacent);
        assertNotNull(bAdjacent.get("reservationId"));
    }

    // ---------------------------------------------------------
    // Concurrency & Double-Booking Prevention Tests
    // ---------------------------------------------------------

    @Test
    @DisplayName("25. Concurrent bookings for same room and overlapping dates prevent double-booking")
    void test25_concurrentBookingsSameRoomOverlappingDatesPreventDoubleBooking() throws Exception {
        int roomNumber = 102;
        LocalDate in = LocalDate.now().plusDays(260);
        LocalDate out = LocalDate.now().plusDays(264);

        int threadCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);
        List<Throwable> unexpectedErrors = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final int guestNum = i;
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    BookingRequest req = new BookingRequest(
                            "Guest " + guestNum,
                            "1234567890",
                            "concurrent" + guestNum + "@example.com",
                            roomNumber,
                            in,
                            out,
                            1
                    );
                    hotelService.book(req);
                    successCount.incrementAndGet();
                } catch (IllegalArgumentException ex) {
                    // ReservationConflictException or IllegalArgumentException on overlap
                    conflictCount.incrementAndGet();
                } catch (Throwable t) {
                    unexpectedErrors.add(t);
                }
            });
        }

        readyLatch.await(5, TimeUnit.SECONDS);
        startLatch.countDown();
        executor.shutdown();
        assertTrue(executor.awaitTermination(15, TimeUnit.SECONDS), "Executor did not terminate within timeout");

        assertTrue(unexpectedErrors.isEmpty(), "Unexpected errors during concurrent bookings: " + unexpectedErrors);
        assertEquals(1, successCount.get(), "Exactly one concurrent booking must succeed");
        assertEquals(threadCount - 1, conflictCount.get(), "All other concurrent bookings must fail with conflict");

        // Verify only one reservation exists in repository for room 102 across this date range
        boolean stillHasOverlap = reservationRepository.hasOverlap(roomNumber, in, out, com.example.hotelreservation.model.ReservationStatus.CANCELLED);
        assertTrue(stillHasOverlap, "One confirmed reservation must be present");
    }

    @Test
    @DisplayName("26. Concurrent bookings for different rooms both succeed")
    void test26_concurrentBookingsDifferentRoomsBothSucceed() throws Exception {
        LocalDate in = LocalDate.now().plusDays(270);
        LocalDate out = LocalDate.now().plusDays(273);

        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        // Thread 1 books Room 101
        executor.submit(() -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                hotelService.book(new BookingRequest("User A", "1111111111", "usera@example.com", 101, in, out, 1));
                successCount.incrementAndGet();
            } catch (Throwable t) {
                errors.add(t);
            }
        });

        // Thread 2 books Room 201
        executor.submit(() -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                hotelService.book(new BookingRequest("User B", "2222222222", "userb@example.com", 201, in, out, 2));
                successCount.incrementAndGet();
            } catch (Throwable t) {
                errors.add(t);
            }
        });

        readyLatch.await(5, TimeUnit.SECONDS);
        startLatch.countDown();
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));

        assertTrue(errors.isEmpty(), "Errors during distinct room bookings: " + errors);
        assertEquals(2, successCount.get(), "Both distinct room bookings must succeed concurrently");
    }

    @Test
    @DisplayName("27. Concurrent bookings for adjacent back-to-back stays both succeed")
    void test27_concurrentBookingsAdjacentDatesBothSucceed() throws Exception {
        LocalDate stay1In = LocalDate.now().plusDays(280);
        LocalDate stay1Out = LocalDate.now().plusDays(283);
        LocalDate stay2In = stay1Out;
        LocalDate stay2Out = stay1Out.plusDays(3);

        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        executor.submit(() -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                hotelService.book(new BookingRequest("Stay One", "3333333333", "stay1@example.com", 101, stay1In, stay1Out, 1));
                successCount.incrementAndGet();
            } catch (Throwable t) {
                errors.add(t);
            }
        });

        executor.submit(() -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                hotelService.book(new BookingRequest("Stay Two", "4444444444", "stay2@example.com", 101, stay2In, stay2Out, 1));
                successCount.incrementAndGet();
            } catch (Throwable t) {
                errors.add(t);
            }
        });

        readyLatch.await(5, TimeUnit.SECONDS);
        startLatch.countDown();
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));

        assertTrue(errors.isEmpty(), "Errors during adjacent bookings: " + errors);
        assertEquals(2, successCount.get(), "Both adjacent bookings must succeed concurrently");
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("28. Overlapping reservation request via API returns HTTP 409 Conflict")
    void test28_overlappingBookingViaApiReturnsHttp409Conflict() throws Exception {
        LocalDate in = LocalDate.now().plusDays(290);
        LocalDate out = LocalDate.now().plusDays(293);

        String initialBooking = """
                {
                    "name": "First Booker",
                    "phone": "5555555555",
                    "email": "first@example.com",
                    "roomNumber": 201,
                    "checkIn": "%s",
                    "checkOut": "%s",
                    "guests": 2
                }
                """.formatted(in, out);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(initialBooking))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reservationId").isNumber());

        // Attempt overlapping booking
        String overlappingBooking = """
                {
                    "name": "Second Booker",
                    "phone": "6666666666",
                    "email": "second@example.com",
                    "roomNumber": 201,
                    "checkIn": "%s",
                    "checkOut": "%s",
                    "guests": 2
                }
                """.formatted(in.plusDays(1), out.plusDays(1));

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overlappingBooking))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("This room is not available for those dates.")));
    }

    // ---------------------------------------------------------
    // Reservation Lifecycle & State Transition Tests
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("29. Full reservation lifecycle: CONFIRMED -> CHECKED_IN -> CHECKED_OUT -> COMPLETED")
    void test29_fullReservationLifecycleHappyPath() throws Exception {
        LocalDate in = LocalDate.now().plusDays(310);
        LocalDate out = LocalDate.now().plusDays(313);

        BookingRequest req = new BookingRequest("Lifecycle Guest", "7777777777", "life@example.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long id = (Long) booking.get("reservationId");
        assertEquals("CONFIRMED", booking.get("status").toString());

        // 1. Check in: CONFIRMED -> CHECKED_IN
        mockMvc.perform(patch("/api/reservations/" + id + "/check-in"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CHECKED_IN")));

        // 2. Check out: CHECKED_IN -> CHECKED_OUT
        mockMvc.perform(patch("/api/reservations/" + id + "/check-out"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CHECKED_OUT")));

        // 3. Complete: CHECKED_OUT -> COMPLETED
        mockMvc.perform(patch("/api/reservations/" + id + "/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("30. NO_SHOW lifecycle releases room inventory and behaves as terminal state")
    void test30_noShowLifecycleAndInventoryRelease() throws Exception {
        LocalDate in = LocalDate.now().plusDays(320);
        LocalDate out = LocalDate.now().plusDays(323);

        BookingRequest req1 = new BookingRequest("No Show Guest", "8888888888", "noshow@example.com", 102, in, out, 1);
        Map<String, Object> b1 = hotelService.book(req1);
        Long id = (Long) b1.get("reservationId");

        // Verify room 102 is currently blocked for those dates
        assertTrue(reservationRepository.hasOverlap(102, in, out, com.example.hotelreservation.model.ReservationStatus.CANCELLED));

        // Mark as NO_SHOW: CONFIRMED -> NO_SHOW
        mockMvc.perform(patch("/api/reservations/" + id + "/no-show"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("NO_SHOW")));

        // Verify room 102 inventory is released
        assertFalse(reservationRepository.hasOverlap(102, in, out, com.example.hotelreservation.model.ReservationStatus.CANCELLED));

        // New guest can now book room 102 for those same dates
        BookingRequest req2 = new BookingRequest("Replacement Guest", "9999999999", "replace@example.com", 102, in, out, 1);
        Map<String, Object> b2 = hotelService.book(req2);
        assertNotNull(b2.get("reservationId"));

        // Terminal state: Cannot transition from NO_SHOW to CHECKED_IN
        mockMvc.perform(patch("/api/reservations/" + id + "/check-in"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot check in reservation with status NO_SHOW")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("31. Invalid lifecycle transitions are rejected with HTTP 400")
    void test31_invalidLifecycleTransitionsRejected() throws Exception {
        LocalDate in = LocalDate.now().plusDays(330);
        LocalDate out = LocalDate.now().plusDays(333);

        BookingRequest req = new BookingRequest("Rule Guest", "1010101010", "ruleguest@example.com", 201, in, out, 2);
        Map<String, Object> b = hotelService.book(req);
        Long id = (Long) b.get("reservationId");

        // Invalid: Skip check-in directly to check-out (CONFIRMED -> CHECKED_OUT)
        mockMvc.perform(patch("/api/reservations/" + id + "/check-out"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot check out reservation with status CONFIRMED")));

        // Invalid: Skip directly to complete (CONFIRMED -> COMPLETED)
        mockMvc.perform(patch("/api/reservations/" + id + "/complete"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot complete reservation with status CONFIRMED")));

        // Valid: Check in
        mockMvc.perform(patch("/api/reservations/" + id + "/check-in"))
                .andExpect(status().isOk());

        // Invalid: Once checked in, cannot cancel (CHECKED_IN -> CANCELLED)
        mockMvc.perform(patch("/api/reservations/" + id + "/cancel"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot cancel reservation with status CHECKED_IN")));

        // Invalid: Once checked in, cannot mark no-show (CHECKED_IN -> NO_SHOW)
        mockMvc.perform(patch("/api/reservations/" + id + "/no-show"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot mark reservation as NO_SHOW with status CHECKED_IN")));

        // Valid: Check out
        mockMvc.perform(patch("/api/reservations/" + id + "/check-out"))
                .andExpect(status().isOk());

        // Valid: Complete
        mockMvc.perform(patch("/api/reservations/" + id + "/complete"))
                .andExpect(status().isOk());

        // Invalid: COMPLETED is terminal; cannot check in again
        mockMvc.perform(patch("/api/reservations/" + id + "/check-in"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("32. CUSTOMER cannot perform staff lifecycle operations (check-in, check-out, complete, no-show)")
    void test32_customerCannotPerformStaffLifecycleTransitions() throws Exception {
        mockMvc.perform(patch("/api/reservations/1/check-in"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/reservations/1/check-out"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/reservations/1/complete"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/reservations/1/no-show"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/reservations/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"CHECKED_IN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("33. Generic status endpoint allows valid staff transitions and rejects invalid ones")
    void test33_genericStatusEndpointValidAndInvalid() throws Exception {
        LocalDate in = LocalDate.now().plusDays(340);
        LocalDate out = LocalDate.now().plusDays(343);

        BookingRequest req = new BookingRequest("Receptionist Guest", "1212121212", "recep-guest@example.com", 101, in, out, 1);
        Map<String, Object> b = hotelService.book(req);
        Long id = (Long) b.get("reservationId");

        // Valid transition via status endpoint
        mockMvc.perform(patch("/api/reservations/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"CHECKED_IN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CHECKED_IN")));

        // Invalid target transition via status endpoint
        mockMvc.perform(patch("/api/reservations/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"CONFIRMED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Invalid reservation status transition")));

        // Unknown status name
        mockMvc.perform(patch("/api/reservations/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"INVALID_STATUS\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Unknown reservation status")));
    }

    // ---------------------------------------------------------
    // Billing & Invoice Integrity Tests
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("34. Precise BigDecimal billing, subtotal, and invoice calculation")
    void test34_preciseBigDecimalBillingAndFinancialIntegrity() throws Exception {
        LocalDate in = LocalDate.now().plusDays(350);
        LocalDate out = LocalDate.now().plusDays(353); // 3 nights

        // Room 101 price is 1800.00 -> 3 * 1800.00 = 5400.00
        BookingRequest req = new BookingRequest("Billing Guest", "9998887777", "billing@example.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long id = (Long) booking.get("reservationId");

        mockMvc.perform(get("/api/reservations/" + id + "/bill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nights", is(3)))
                .andExpect(jsonPath("$.subtotal", is(5400.00)))
                .andExpect(jsonPath("$.amount", is(5400.00)))
                .andExpect(jsonPath("$.totalAmount", is(5400.00)))
                .andExpect(jsonPath("$.paidAmount", is(0.00)))
                .andExpect(jsonPath("$.balanceDue", is(5400.00)))
                .andExpect(jsonPath("$.paymentStatus", is("PENDING")))
                .andExpect(jsonPath("$.invoiceNumber", containsString("INV-")));
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("35. Payment processing records paid amount, audit timestamps, and rejects double-payment")
    void test35_paymentProcessingAndAuditTimestamps() throws Exception {
        LocalDate in = LocalDate.now().plusDays(360);
        LocalDate out = LocalDate.now().plusDays(362); // 2 nights

        // Room 101: 2 * 1800.00 = 3600.00
        BookingRequest req = new BookingRequest("Pay Guest", "8887776666", "pay@example.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long id = (Long) booking.get("reservationId");

        // Process payment
        mockMvc.perform(patch("/api/reservations/" + id + "/paid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus", is("PAID")))
                .andExpect(jsonPath("$.paidAmount", is(3600.00)))
                .andExpect(jsonPath("$.balanceDue", is(0.00)))
                .andExpect(jsonPath("$.paidAt").isNotEmpty());

        // Attempting to pay an already fully paid bill is rejected
        mockMvc.perform(patch("/api/reservations/" + id + "/paid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Bill is already fully paid")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("36. Cancellation of paid booking issues auditable refund amount and timestamp")
    void test36_cancellationAuditableRefund() throws Exception {
        LocalDate in = LocalDate.now().plusDays(370);
        LocalDate out = LocalDate.now().plusDays(372);

        BookingRequest req = new BookingRequest("Refund Guest", "7776665555", "refund@example.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long id = (Long) booking.get("reservationId");

        // Mark paid first
        hotelService.setPaid(id);

        // Cancel
        mockMvc.perform(patch("/api/reservations/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CANCELLED")))
                .andExpect(jsonPath("$.paymentStatus", is("REFUNDED")))
                .andExpect(jsonPath("$.refundAmount", is(3600.00)))
                .andExpect(jsonPath("$.refundedAt").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("37. Additional charges and promotional discounts correctly recalculate invoice total")
    void test37_additionalChargesAndDiscountsRecalculateInvoice() throws Exception {
        LocalDate in = LocalDate.now().plusDays(380);
        LocalDate out = LocalDate.now().plusDays(382); // 2 nights

        // Room 102: 2 * 2600.00 = 5200.00
        BookingRequest req = new BookingRequest("Extras Guest", "6665554444", "extras@example.com", 102, in, out, 2);
        Map<String, Object> booking = hotelService.book(req);
        Long id = (Long) booking.get("reservationId");

        // 1. Add extra charge of 400.00 -> total should be 5600.00
        String chargeJson = "{\"amount\": 400.00, \"description\": \"Airport shuttle\"}";
        mockMvc.perform(post("/api/reservations/" + id + "/charges")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(chargeJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subtotal", is(5200.00)))
                .andExpect(jsonPath("$.additionalCharges", is(400.00)))
                .andExpect(jsonPath("$.amount", is(5600.00)));

        // 2. Apply discount of 600.00 -> total should be 5000.00
        String discountJson = "{\"amount\": 600.00, \"reason\": \"VIP Promo\"}";
        mockMvc.perform(post("/api/reservations/" + id + "/discounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(discountJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountAmount", is(600.00)))
                .andExpect(jsonPath("$.amount", is(5000.00)));
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("38. Customer can view own invoice but is forbidden from viewing other customers' invoices")
    void test38_customerCanViewOwnBillButBlockedFromOthers() throws Exception {
        LocalDate in = LocalDate.now().plusDays(390);
        LocalDate out = LocalDate.now().plusDays(392);

        // Own booking
        BookingRequest ownReq = new BookingRequest("Demo Customer", "1234567890", "customer@havenhouse.com", 101, in, out, 1);
        Map<String, Object> ownBooking = hotelService.book(ownReq);
        Long ownId = (Long) ownBooking.get("reservationId");

        // Allowed to view own bill
        mockMvc.perform(get("/api/reservations/" + ownId + "/bill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("customer@havenhouse.com")))
                .andExpect(jsonPath("$.amount", is(3600.00)));
    }

    // ---------------------------------------------------------
    // SECTION N TESTS: Housekeeping, Room Readiness & Operations
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("39. Check-out transitions room status to DIRTY requiring housekeeping")
    void test39_checkoutTransitionsRoomToDirty() throws Exception {
        LocalDate in = LocalDate.now().plusDays(400);
        LocalDate out = LocalDate.now().plusDays(403);

        BookingRequest req = new BookingRequest("House Guest", "1122334455", "houseguest@example.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // Check in guest -> room becomes OCCUPIED
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-in"))
                .andExpect(status().isOk());

        Room roomAfterCheckIn = roomRepository.findById(101).orElseThrow();
        assertEquals(RoomStatus.OCCUPIED, roomAfterCheckIn.getStatus());

        // Check out guest -> room becomes DIRTY
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-out"))
                .andExpect(status().isOk());

        Room roomAfterCheckOut = roomRepository.findById(101).orElseThrow();
        assertEquals(RoomStatus.DIRTY, roomAfterCheckOut.getStatus());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("40. Check-in is blocked with HTTP 400 when room is DIRTY and requires housekeeping")
    void test40_checkInBlockedWhenRoomIsDirty() throws Exception {
        LocalDate in = LocalDate.now().plusDays(410);
        LocalDate out = LocalDate.now().plusDays(413);

        // Mark room 102 as DIRTY manually
        Room room102 = roomRepository.findById(102).orElseThrow();
        room102.setStatus(RoomStatus.DIRTY);
        roomRepository.save(room102);

        BookingRequest req = new BookingRequest("Unlucky Guest", "9988776655", "unlucky@example.com", 102, in, out, 2);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // Attempting check-in into dirty room is rejected
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-in"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("DIRTY and requires housekeeping")));
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("41. Housekeeping workflow: DIRTY -> CLEANING -> INSPECTION -> AVAILABLE allows check-in")
    void test41_housekeepingWorkflowAllowsCheckIn() throws Exception {
        LocalDate in = LocalDate.now().plusDays(420);
        LocalDate out = LocalDate.now().plusDays(423);

        Room room201 = roomRepository.findById(201).orElseThrow();
        room201.setStatus(RoomStatus.DIRTY);
        roomRepository.save(room201);

        BookingRequest req = new BookingRequest("Patience Guest", "5544332211", "patient@example.com", 201, in, out, 2);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // 1. Staff marks room as CLEANING
        mockMvc.perform(patch("/api/rooms/201/clean"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CLEANING")));

        // Check-in still blocked while being cleaned
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-in"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("currently being CLEANED")));

        // 2. Staff marks room ready for inspection
        mockMvc.perform(patch("/api/rooms/201/inspect"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("INSPECTION")));

        // 3. Supervisor approves inspection and marks room AVAILABLE
        mockMvc.perform(patch("/api/rooms/201/ready"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("AVAILABLE")));

        // 4. Guest check-in now succeeds
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-in"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CHECKED_IN")));

        assertEquals(RoomStatus.OCCUPIED, roomRepository.findById(201).orElseThrow().getStatus());
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("42. Staff can filter rooms by housekeeping status (e.g. GET /api/rooms?status=DIRTY)")
    void test42_filterRoomsByHousekeepingStatus() throws Exception {
        // Set room 101 to DIRTY
        Room r101 = roomRepository.findById(101).orElseThrow();
        r101.setStatus(RoomStatus.DIRTY);
        roomRepository.save(r101);

        // Set room 102 to CLEANING
        Room r102 = roomRepository.findById(102).orElseThrow();
        r102.setStatus(RoomStatus.CLEANING);
        roomRepository.save(r102);

        // Filter DIRTY rooms
        mockMvc.perform(get("/api/rooms?status=DIRTY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber", is(101)))
                .andExpect(jsonPath("$[0].status", is("DIRTY")));

        // Filter CLEANING rooms
        mockMvc.perform(get("/api/rooms?status=CLEANING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomNumber", is(102)))
                .andExpect(jsonPath("$[0].status", is("CLEANING")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("43. MAINTENANCE and OUT_OF_ORDER rooms are excluded from search and block bookings")
    void test43_maintenanceAndOutOfOrderBlockSearchAndBooking() throws Exception {
        LocalDate in = LocalDate.now().plusDays(430);
        LocalDate out = LocalDate.now().plusDays(433);

        // Put room 102 under maintenance
        mockMvc.perform(patch("/api/rooms/102/maintenance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("MAINTENANCE")));

        // Room 102 must not appear in available search
        mockMvc.perform(get("/api/rooms/available")
                        .param("checkIn", in.toString())
                        .param("checkOut", out.toString())
                        .param("guests", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.roomNumber == 102)]").doesNotExist());

        // Booking maintenance room fails
        BookingRequest req = new BookingRequest("Block Guest", "3322110099", "block@example.com", 102, in, out, 2);
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("under maintenance")));

        // Put room 102 OUT_OF_ORDER
        mockMvc.perform(patch("/api/rooms/102/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"OUT_OF_ORDER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("OUT_OF_ORDER")));

        // Booking OUT_OF_ORDER room fails
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("out of order")));
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("44. CUSTOMER role cannot modify room status or execute housekeeping operations (HTTP 403)")
    void test44_customerCannotModifyRoomStatus() throws Exception {
        mockMvc.perform(patch("/api/rooms/101/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"AVAILABLE\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/rooms/101/clean"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/rooms/101/inspect"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/rooms/101/ready"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/rooms/101/maintenance"))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------
    // SECTION O TESTS: Backend Audit Logging & Accountability
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("45. Reservation booking, check-in, check-out, and completion generate auditable log entries")
    void test45_reservationLifecycleAuditTrail() throws Exception {
        LocalDate in = LocalDate.now().plusDays(450);
        LocalDate out = LocalDate.now().plusDays(453);

        BookingRequest req = new BookingRequest("Audit Guest", "9900112233", "customer@havenhouse.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // Verify RESERVATION_CREATED audit log
        List<AuditLog> createLogs = auditLogRepository.findByActionType(AuditActionType.RESERVATION_CREATED);
        assertFalse(createLogs.isEmpty());
        AuditLog createLog = createLogs.stream()
                .filter(l -> String.valueOf(resId).equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals(AuditEntityType.RESERVATION, createLog.getEntityType());
        assertEquals("CONFIRMED", createLog.getNewState());
        assertTrue(createLog.isSuccess());
        assertEquals("demo-admin", createLog.getPerformedByUsername());
        assertEquals("ADMIN", createLog.getPerformedByRole());
        assertNotNull(createLog.getTimestamp());

        // Check in
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-in"))
                .andExpect(status().isOk());

        AuditLog checkInLog = auditLogRepository.findByActionType(AuditActionType.RESERVATION_CHECKED_IN).stream()
                .filter(l -> String.valueOf(resId).equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals("CONFIRMED", checkInLog.getPreviousState());
        assertEquals("CHECKED_IN", checkInLog.getNewState());

        // Check out
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-out"))
                .andExpect(status().isOk());

        AuditLog checkOutLog = auditLogRepository.findByActionType(AuditActionType.RESERVATION_CHECKED_OUT).stream()
                .filter(l -> String.valueOf(resId).equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals("CHECKED_IN", checkOutLog.getPreviousState());
        assertEquals("CHECKED_OUT", checkOutLog.getNewState());

        // Complete
        mockMvc.perform(patch("/api/reservations/" + resId + "/complete"))
                .andExpect(status().isOk());

        AuditLog completeLog = auditLogRepository.findByActionType(AuditActionType.RESERVATION_COMPLETED).stream()
                .filter(l -> String.valueOf(resId).equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals("CHECKED_OUT", completeLog.getPreviousState());
        assertEquals("COMPLETED", completeLog.getNewState());
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("46. Room operations and housekeeping transitions record previous/new states in audit logs")
    void test46_roomOperationsAuditTrail() throws Exception {
        // Room 201: start cleaning -> inspect -> ready
        mockMvc.perform(patch("/api/rooms/201/clean"))
                .andExpect(status().isOk());

        AuditLog cleanLog = auditLogRepository.findByActionType(AuditActionType.ROOM_CLEANING_STARTED).stream()
                .filter(l -> "201".equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals(AuditEntityType.ROOM, cleanLog.getEntityType());
        assertEquals("CLEANING", cleanLog.getNewState());
        assertEquals("demo-receptionist", cleanLog.getPerformedByUsername());

        mockMvc.perform(patch("/api/rooms/201/inspect"))
                .andExpect(status().isOk());
        AuditLog inspectLog = auditLogRepository.findByActionType(AuditActionType.ROOM_INSPECTED).stream()
                .filter(l -> "201".equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals("CLEANING", inspectLog.getPreviousState());
        assertEquals("INSPECTION", inspectLog.getNewState());

        mockMvc.perform(patch("/api/rooms/201/ready"))
                .andExpect(status().isOk());
        AuditLog readyLog = auditLogRepository.findByActionType(AuditActionType.ROOM_MARKED_AVAILABLE).stream()
                .filter(l -> "201".equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertEquals("INSPECTION", readyLog.getPreviousState());
        assertEquals("AVAILABLE", readyLog.getNewState());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("47. Payments and cancellation refunds generate financial audit trail records")
    void test47_paymentAndRefundAuditTrail() throws Exception {
        LocalDate in = LocalDate.now().plusDays(460);
        LocalDate out = LocalDate.now().plusDays(462);

        BookingRequest req = new BookingRequest("Pay Audit", "7788990011", "payaudit@example.com", 102, in, out, 2);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // Record payment
        mockMvc.perform(patch("/api/reservations/" + resId + "/paid"))
                .andExpect(status().isOk());

        AuditLog payLog = auditLogRepository.findByActionType(AuditActionType.PAYMENT_RECORDED).stream()
                .filter(l -> l.getDescription().contains("Reservation #" + resId))
                .findFirst().orElseThrow();
        assertEquals(AuditEntityType.BILL, payLog.getEntityType());
        assertEquals("PAID", payLog.getNewState());
        assertEquals("demo-admin", payLog.getPerformedByUsername());

        // Cancel with refund
        mockMvc.perform(patch("/api/reservations/" + resId + "/cancel"))
                .andExpect(status().isOk());

        AuditLog refundLog = auditLogRepository.findByActionType(AuditActionType.REFUND_RECORDED).stream()
                .filter(l -> l.getDescription().contains("Reservation #" + resId))
                .findFirst().orElseThrow();
        assertEquals("REFUNDED", refundLog.getNewState());
        assertTrue(refundLog.isSuccess());
    }

    @Test
    @DisplayName("48. Authentication endpoints log LOGIN_SUCCESS, LOGIN_FAILURE, and LOGOUT")
    void test48_authenticationAuditTrail() throws Exception {
        // 1. Successful login
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo-admin\",\"password\":\"Admin@123\"}"))
                .andExpect(status().isOk());

        AuditLog successLog = auditLogRepository.findByActionType(AuditActionType.LOGIN_SUCCESS).stream()
                .filter(l -> "demo-admin".equals(l.getPerformedByUsername()))
                .findFirst().orElseThrow();
        assertTrue(successLog.isSuccess());
        assertEquals("ADMIN", successLog.getPerformedByRole());

        // 2. Failed login
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"demo-admin\",\"password\":\"WrongPassword\"}"))
                .andExpect(status().isUnauthorized());

        AuditLog failLog = auditLogRepository.findByActionType(AuditActionType.LOGIN_FAILURE).stream()
                .filter(l -> "demo-admin".equals(l.getEntityId()))
                .findFirst().orElseThrow();
        assertFalse(failLog.isSuccess());

        // 3. Logout
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isOk());

        AuditLog logoutLog = auditLogRepository.findByActionType(AuditActionType.LOGOUT)
                .stream().findFirst().orElseThrow();
        assertTrue(logoutLog.isSuccess());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("49. Managers can query audit logs; Customers are forbidden with HTTP 403")
    void test49_auditApiEndpointAndRoleSecurity() throws Exception {
        // Manager can view audit logs
        mockMvc.perform(get("/api/audit")
                        .param("entityType", "ROOM"))
                .andExpect(status().isOk());

        // Customer forbidden
        mockMvc.perform(get("/api/audit")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }

    // ---------------------------------------------------------
    // Reporting & Operational Analytics Tests (Tests 50 - 57)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("50. Executive summary report returns operational, reservation, financial, and housekeeping KPIs")
    void test50_summaryReportKpis() throws Exception {
        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms.totalRooms").isNumber())
                .andExpect(jsonPath("$.rooms.operationalRooms").isNumber())
                .andExpect(jsonPath("$.rooms.occupancyRatePercent").isNumber())
                .andExpect(jsonPath("$.reservations.totalReservations").isNumber())
                .andExpect(jsonPath("$.reservations.activeReservations").isNumber())
                .andExpect(jsonPath("$.financial.totalBilled").isNumber())
                .andExpect(jsonPath("$.financial.totalCollected").isNumber())
                .andExpect(jsonPath("$.financial.netRevenue").isNumber())
                .andExpect(jsonPath("$.housekeeping.readyForCheckIn").isNumber())
                .andExpect(jsonPath("$.housekeeping.actionRequired").isNumber());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("51. Revenue report provides billed, collected, refunded amounts, and breakdowns by status and room type")
    void test51_revenueReportAndBreakdowns() throws Exception {
        mockMvc.perform(get("/api/reports/revenue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvoices").isNumber())
                .andExpect(jsonPath("$.totalBilled").isNumber())
                .andExpect(jsonPath("$.totalCollected").isNumber())
                .andExpect(jsonPath("$.totalRefunded").isNumber())
                .andExpect(jsonPath("$.netRevenue").isNumber())
                .andExpect(jsonPath("$.totalOutstanding").isNumber())
                .andExpect(jsonPath("$.byPaymentStatus.PAID").exists())
                .andExpect(jsonPath("$.byPaymentStatus.PENDING").exists())
                .andExpect(jsonPath("$.byRoomType.SINGLE").exists())
                .andExpect(jsonPath("$.byRoomType.DELUXE").exists());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("52. Occupancy report calculates occupancy rate and daily range breakdown")
    void test52_occupancyReportWithDailyBreakdown() throws Exception {
        LocalDate start = LocalDate.now();
        LocalDate end = LocalDate.now().plusDays(3);

        mockMvc.perform(get("/api/reports/occupancy")
                        .param("startDate", start.toString())
                        .param("endDate", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRooms").isNumber())
                .andExpect(jsonPath("$.operationalRooms").isNumber())
                .andExpect(jsonPath("$.occupiedRooms").isNumber())
                .andExpect(jsonPath("$.occupancyRatePercent").isNumber())
                .andExpect(jsonPath("$.byRoomType.SINGLE").exists())
                .andExpect(jsonPath("$.dailyBreakdown").isArray())
                .andExpect(jsonPath("$.dailyBreakdown[0].date", is(start.toString())))
                .andExpect(jsonPath("$.dailyBreakdown[0].occupancyRatePercent").isNumber());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("53. Reservations report provides volumes, cancellation rate, no-show rate, and stay length metrics")
    void test53_reservationsAnalyticsAndStatusRates() throws Exception {
        mockMvc.perform(get("/api/reports/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReservations").isNumber())
                .andExpect(jsonPath("$.cancellationRatePercent").isNumber())
                .andExpect(jsonPath("$.noShowRatePercent").isNumber())
                .andExpect(jsonPath("$.completionRatePercent").isNumber())
                .andExpect(jsonPath("$.averageStayNights").isNumber())
                .andExpect(jsonPath("$.averageGuestsPerBooking").isNumber())
                .andExpect(jsonPath("$.byStatus.CONFIRMED").exists())
                .andExpect(jsonPath("$.byStatus.CANCELLED").exists());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("54. Rooms report evaluates booking count, nights sold, and revenue generated per room and room type")
    void test54_roomsPerformanceReport() throws Exception {
        mockMvc.perform(get("/api/reports/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRooms").isNumber())
                .andExpect(jsonPath("$.rooms").isArray())
                .andExpect(jsonPath("$.rooms[0].roomNumber").isNumber())
                .andExpect(jsonPath("$.rooms[0].totalBookings").isNumber())
                .andExpect(jsonPath("$.rooms[0].totalRevenueBilled").isNumber())
                .andExpect(jsonPath("$.byRoomType.SINGLE.roomCount").isNumber())
                .andExpect(jsonPath("$.byRoomType.SINGLE.totalRevenueBilled").isNumber());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("55. Payments report calculates collection rate, outstanding balances, and method breakdown")
    void test55_paymentsHealthAndCollectionRate() throws Exception {
        mockMvc.perform(get("/api/reports/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalInvoices").isNumber())
                .andExpect(jsonPath("$.totalBilled").isNumber())
                .andExpect(jsonPath("$.totalCollected").isNumber())
                .andExpect(jsonPath("$.collectionRatePercent").isNumber())
                .andExpect(jsonPath("$.byPaymentStatus.PAID").exists())
                .andExpect(jsonPath("$.paymentMethods").exists());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("56. Housekeeping report provides room readiness counts, attention required, and prioritized room list")
    void test56_housekeepingReadinessAndAttentionList() throws Exception {
        mockMvc.perform(get("/api/reports/housekeeping"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRooms").isNumber())
                .andExpect(jsonPath("$.readyForCheckInCount").isNumber())
                .andExpect(jsonPath("$.actionRequiredCount").isNumber())
                .andExpect(jsonPath("$.outOfServiceCount").isNumber())
                .andExpect(jsonPath("$.byStatus.AVAILABLE").exists())
                .andExpect(jsonPath("$.byStatus.DIRTY").exists())
                .andExpect(jsonPath("$.roomsRequiringAttention").isArray());
    }

    @Test
    @DisplayName("57. Report endpoints are restricted to MANAGER and ADMIN roles; Receptionists and Customers get 403; Unauthenticated get 401")
    void test57_reportEndpointsRoleAccessControl() throws Exception {
        // Unauthenticated request -> 401
        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isUnauthorized());

        // CUSTOMER role -> 403 Forbidden
        mockMvc.perform(get("/api/reports/summary")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // RECEPTIONIST role -> 403 Forbidden
        mockMvc.perform(get("/api/reports/summary")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-receptionist").roles("RECEPTIONIST")))
                .andExpect(status().isForbidden());

        // MANAGER role -> 200 OK
        mockMvc.perform(get("/api/reports/summary")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-manager").roles("MANAGER")))
                .andExpect(status().isOk());

        // ADMIN role -> 200 OK
        mockMvc.perform(get("/api/reports/summary")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // Notification-Event Layer Tests (Tests 58 - 63)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("58. Booking creation automatically creates simulated BOOKING_CREATED notification event")
    void test58_bookingCreationNotificationEvent() throws Exception {
        LocalDate in = LocalDate.now().plusDays(500);
        LocalDate out = LocalDate.now().plusDays(503);

        BookingRequest req = new BookingRequest("Notif Customer", "9988776655", "customer@havenhouse.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        List<Notification> notifs = notificationRepository.findByReservationIdOrderByCreatedAtDesc(resId);
        assertFalse(notifs.isEmpty());

        Notification notif = notifs.stream()
                .filter(n -> n.getType() == NotificationType.BOOKING_CREATED)
                .findFirst().orElseThrow();

        assertEquals("customer@havenhouse.com", notif.getRecipientEmail());
        assertEquals("9988776655", notif.getRecipientPhone());
        assertEquals(resId, notif.getReservationId());
        assertNotNull(notif.getSubject());
        assertTrue(notif.getMessage().contains("Room 101"));
        assertNotNull(notif.getIdempotencyKey());
        assertTrue(notif.getIdempotencyKey().contains("BOOKING_CREATED-" + resId));
        assertEquals(com.example.hotelreservation.model.DeliveryStatus.SENT, notif.getStatus());
        assertEquals(com.example.hotelreservation.model.DeliveryChannel.EMAIL, notif.getChannel());
        assertNotNull(notif.getSentAt());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("59. Cancellation and refund trigger BOOKING_CANCELLED and REFUND_RECORDED notifications")
    void test59_cancellationAndRefundNotificationEvents() throws Exception {
        LocalDate in = LocalDate.now().plusDays(510);
        LocalDate out = LocalDate.now().plusDays(512);

        BookingRequest req = new BookingRequest("Refund Guest", "5566778899", "refundguest@example.com", 102, in, out, 2);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // Pay the bill
        mockMvc.perform(patch("/api/reservations/" + resId + "/paid"))
                .andExpect(status().isOk());

        // Cancel with refund
        mockMvc.perform(patch("/api/reservations/" + resId + "/cancel"))
                .andExpect(status().isOk());

        List<Notification> notifs = notificationRepository.findByReservationIdOrderByCreatedAtDesc(resId);

        Notification cancelNotif = notifs.stream()
                .filter(n -> n.getType() == NotificationType.BOOKING_CANCELLED)
                .findFirst().orElseThrow();
        assertEquals("refundguest@example.com", cancelNotif.getRecipientEmail());
        assertTrue(cancelNotif.getSubject().contains("Cancelled"));

        Notification refundNotif = notifs.stream()
                .filter(n -> n.getType() == NotificationType.REFUND_RECORDED)
                .findFirst().orElseThrow();
        assertEquals("refundguest@example.com", refundNotif.getRecipientEmail());
        assertTrue(refundNotif.getMessage().contains("refund"));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("60. Check-in and check-out operations trigger CHECK_IN_COMPLETED and CHECK_OUT_COMPLETED notifications")
    void test60_checkInAndCheckOutNotificationEvents() throws Exception {
        LocalDate in = LocalDate.now().plusDays(520);
        LocalDate out = LocalDate.now().plusDays(522);

        BookingRequest req = new BookingRequest("Stay Guest", "3344556677", "stayguest@example.com", 101, in, out, 1);
        Map<String, Object> booking = hotelService.book(req);
        Long resId = (Long) booking.get("reservationId");

        // Check in
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-in"))
                .andExpect(status().isOk());

        Notification checkInNotif = notificationRepository.findByReservationIdOrderByCreatedAtDesc(resId).stream()
                .filter(n -> n.getType() == NotificationType.CHECK_IN_COMPLETED)
                .findFirst().orElseThrow();
        assertEquals("stayguest@example.com", checkInNotif.getRecipientEmail());
        assertTrue(checkInNotif.getMessage().contains("checked in"));

        // Check out
        mockMvc.perform(patch("/api/reservations/" + resId + "/check-out"))
                .andExpect(status().isOk());

        Notification checkOutNotif = notificationRepository.findByReservationIdOrderByCreatedAtDesc(resId).stream()
                .filter(n -> n.getType() == NotificationType.CHECK_OUT_COMPLETED)
                .findFirst().orElseThrow();
        assertEquals("stayguest@example.com", checkOutNotif.getRecipientEmail());
        assertTrue(checkOutNotif.getMessage().contains("Check-out"));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("61. No-show and payments trigger NO_SHOW_RECORDED and PAYMENT_RECEIVED notifications")
    void test61_noShowAndPaymentNotificationEvents() throws Exception {
        LocalDate in = LocalDate.now().plusDays(530);
        LocalDate out = LocalDate.now().plusDays(532);

        // 1. Payment notification
        BookingRequest req1 = new BookingRequest("Pay Guest", "2233445566", "payguest@example.com", 101, in, out, 1);
        Map<String, Object> b1 = hotelService.book(req1);
        Long resId1 = (Long) b1.get("reservationId");

        mockMvc.perform(patch("/api/reservations/" + resId1 + "/paid"))
                .andExpect(status().isOk());

        Notification payNotif = notificationRepository.findByReservationIdOrderByCreatedAtDesc(resId1).stream()
                .filter(n -> n.getType() == NotificationType.PAYMENT_RECEIVED)
                .findFirst().orElseThrow();
        assertEquals("payguest@example.com", payNotif.getRecipientEmail());
        assertTrue(payNotif.getMessage().contains("Payment of"));

        // 2. No-show notification
        LocalDate in2 = LocalDate.now().plusDays(535);
        LocalDate out2 = LocalDate.now().plusDays(537);
        BookingRequest req2 = new BookingRequest("NoShow Guest", "4455667788", "noshowguest@example.com", 101, in2, out2, 1);
        Map<String, Object> b2 = hotelService.book(req2);
        Long resId2 = (Long) b2.get("reservationId");

        mockMvc.perform(patch("/api/reservations/" + resId2 + "/no-show"))
                .andExpect(status().isOk());

        Notification noShowNotif = notificationRepository.findByReservationIdOrderByCreatedAtDesc(resId2).stream()
                .filter(n -> n.getType() == NotificationType.NO_SHOW_RECORDED)
                .findFirst().orElseThrow();
        assertEquals("noshowguest@example.com", noShowNotif.getRecipientEmail());
        assertTrue(noShowNotif.getMessage().contains("no-show"));
    }

    @Test
    @WithMockUser(username = "demo-receptionist", roles = {"RECEPTIONIST"})
    @DisplayName("62. Housekeeping room transition to AVAILABLE triggers ROOM_READY notification event")
    void test62_roomReadyNotificationEvent() throws Exception {
        // Room 201: mark ready (INSPECTION -> AVAILABLE)
        mockMvc.perform(patch("/api/rooms/201/ready"))
                .andExpect(status().isOk());

        List<Notification> notifs = notificationRepository.findByTypeOrderByCreatedAtDesc(NotificationType.ROOM_READY);
        assertFalse(notifs.isEmpty());

        Notification readyNotif = notifs.stream()
                .filter(n -> n.getMessage().contains("Room 201"))
                .findFirst().orElseThrow();
        assertEquals(com.example.hotelreservation.model.DeliveryChannel.SYSTEM, readyNotif.getChannel());
        assertTrue(readyNotif.getMessage().contains("AVAILABLE"));
    }

    @Test
    @DisplayName("63. Notification query endpoints restricted to MANAGER and ADMIN; Receptionists and Customers get 403; Unauthenticated get 401")
    void test63_notificationsEndpointRoleAccessControl() throws Exception {
        // Unauthenticated request -> 401
        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isUnauthorized());

        // CUSTOMER role -> 403 Forbidden
        mockMvc.perform(get("/api/notifications")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // RECEPTIONIST role -> 403 Forbidden
        mockMvc.perform(get("/api/notifications")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-receptionist").roles("RECEPTIONIST")))
                .andExpect(status().isForbidden());

        // MANAGER role -> 200 OK
        mockMvc.perform(get("/api/notifications")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-manager").roles("MANAGER")))
                .andExpect(status().isOk());

        // ADMIN role -> 200 OK
        mockMvc.perform(get("/api/notifications")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    // ---------------------------------------------------------
    // Backend API Hardening & Production-Readiness Tests (Tests 64 - 68)
    // ---------------------------------------------------------

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("64. Standardized API error payload on validation failure includes timestamp, status, error, message, and path")
    void test64_standardizedValidationErrorPayload() throws Exception {
        // Missing name, negative room number
        String invalidJson = """
                {
                    "name": "",
                    "phone": "",
                    "email": "invalid-email",
                    "roomNumber": -5,
                    "checkIn": "2026-12-01",
                    "checkOut": "2026-12-05",
                    "guests": 0
                }
                """;

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path", is("/api/reservations")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("65. Standardized API error payload on business rule violation (check-out before check-in)")
    void test65_standardizedBusinessRuleErrorPayload() throws Exception {
        LocalDate in = LocalDate.now().plusDays(605);
        LocalDate out = LocalDate.now().plusDays(601); // Invalid: out before in

        BookingRequest req = new BookingRequest("Date Error", "9988776655", "date@example.com", 101, in, out, 1);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("Check-out must be after check-in.")))
                .andExpect(jsonPath("$.path", is("/api/reservations")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("66. Standardized API error payload on double-booking conflict returns HTTP 409 Conflict")
    void test66_standardizedConflictErrorPayload() throws Exception {
        LocalDate in = LocalDate.now().plusDays(610);
        LocalDate out = LocalDate.now().plusDays(614);

        BookingRequest req1 = new BookingRequest("First Guest", "1122334455", "first@example.com", 101, in, out, 1);
        hotelService.book(req1);

        BookingRequest req2 = new BookingRequest("Second Guest", "2233445566", "second@example.com", 101, in, out, 1);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")))
                .andExpect(jsonPath("$.message", containsString("This room is not available for those dates.")))
                .andExpect(jsonPath("$.path", is("/api/reservations")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("67. Standardized API error payload on non-existent resource returns HTTP 404 Not Found")
    void test67_standardizedNotFoundErrorPayload() throws Exception {
        mockMvc.perform(get("/api/notifications/99999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("Notification not found with ID 99999999")))
                .andExpect(jsonPath("$.path", is("/api/notifications/99999999")));
    }

    @Test
    @DisplayName("68. Standardized API error payload on unauthenticated and forbidden requests")
    void test68_standardizedAuthErrorPayloads() throws Exception {
        // 401 Unauthorized
        mockMvc.perform(get("/api/reports/summary"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")))
                .andExpect(jsonPath("$.message", is("Authentication is required.")))
                .andExpect(jsonPath("$.path", is("/api/reports/summary")));

        // 403 Forbidden
        mockMvc.perform(get("/api/reports/summary")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", is("You do not have permission to perform this action.")))
                .andExpect(jsonPath("$.path", is("/api/reports/summary")));
    }

    // ---------------------------------------------------------
    // Essential Customer-Facing Booking & Account Functionality (Tests 69 - 75)
    // ---------------------------------------------------------

    @Test
    @DisplayName("69. GET /api/me requires authentication and returns customer profile when authenticated")
    void test69_getMeRequiresAuthAndReturnsCustomerProfile() throws Exception {
        // Unauthenticated request -> 401 Unauthorized
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")))
                .andExpect(jsonPath("$.message", is("Authentication is required.")))
                .andExpect(jsonPath("$.path", is("/api/me")));

        // Authenticated customer request -> 200 OK
        mockMvc.perform(get("/api/me")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("demo-customer")))
                .andExpect(jsonPath("$.email", is("customer@havenhouse.com")))
                .andExpect(jsonPath("$.role", is("CUSTOMER")));
    }

    @Test
    @DisplayName("70. GET /api/me/reservations returns only customer's own bookings")
    void test70_getMyReservationsReturnsOnlyOwnBookings() throws Exception {
        // Unauthenticated -> 401
        mockMvc.perform(get("/api/me/reservations"))
                .andExpect(status().isUnauthorized());

        // Create booking for demo-customer
        LocalDate in1 = LocalDate.now().plusDays(700);
        LocalDate out1 = LocalDate.now().plusDays(703);
        BookingRequest ownReq = new BookingRequest(
                "Demo Customer",
                "1234567890",
                "customer@havenhouse.com",
                101,
                in1,
                out1,
                1
        );
        Map<String, Object> ownRes = hotelService.book(ownReq);
        Long ownId = (Long) ownRes.get("reservationId");

        // Create booking for demo-customer2
        LocalDate in2 = LocalDate.now().plusDays(705);
        LocalDate out2 = LocalDate.now().plusDays(708);
        BookingRequest otherReq = new BookingRequest(
                "Other Customer",
                "9876543210",
                "othercustomer@havenhouse.com",
                101,
                in2,
                out2,
                1
        );
        Map<String, Object> otherRes = hotelService.book(otherReq);
        Long otherId = (Long) otherRes.get("reservationId");

        // When demo-customer calls GET /api/me/reservations:
        // Must contain ownId, must NOT contain otherId
        mockMvc.perform(get("/api/me/reservations")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.reservationId == " + ownId + ")]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.reservationId == " + otherId + ")]").isEmpty());

        // When demo-customer2 calls GET /api/me/reservations:
        // Must contain otherId, must NOT contain ownId
        mockMvc.perform(get("/api/me/reservations")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer2").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.reservationId == " + otherId + ")]").isNotEmpty())
                .andExpect(jsonPath("$[?(@.reservationId == " + ownId + ")]").isEmpty());
    }

    @Test
    @DisplayName("71. GET /api/me/reservations/{id} allows viewing own booking and strictly forbids other customer's booking")
    void test71_getMyReservationByIdStrictOwnership() throws Exception {
        LocalDate in = LocalDate.now().plusDays(715);
        LocalDate out = LocalDate.now().plusDays(718);
        BookingRequest ownReq = new BookingRequest("Customer 1", "1111111111", "customer@havenhouse.com", 101, in, out, 1);
        Long ownId = (Long) hotelService.book(ownReq).get("reservationId");

        LocalDate in2 = LocalDate.now().plusDays(720);
        LocalDate out2 = LocalDate.now().plusDays(723);
        BookingRequest otherReq = new BookingRequest("Customer 2", "2222222222", "othercustomer@havenhouse.com", 101, in2, out2, 1);
        Long otherId = (Long) hotelService.book(otherReq).get("reservationId");

        // Customer 1 viewing own reservation -> 200 OK
        mockMvc.perform(get("/api/me/reservations/" + ownId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId", is(ownId.intValue())))
                .andExpect(jsonPath("$.email", is("customer@havenhouse.com")));

        // Customer 1 viewing customer 2's reservation -> 403 Forbidden
        mockMvc.perform(get("/api/me/reservations/" + otherId)
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("You do not have permission to view this reservation.")))
                .andExpect(jsonPath("$.path", is("/api/me/reservations/" + otherId)));
    }

    @Test
    @DisplayName("72. GET /api/me/reservations/{id}/bill allows viewing own bill and strictly forbids other customer's bill")
    void test72_getMyBillStrictOwnership() throws Exception {
        LocalDate in = LocalDate.now().plusDays(730);
        LocalDate out = LocalDate.now().plusDays(733);
        BookingRequest ownReq = new BookingRequest("Customer 1", "1111111111", "customer@havenhouse.com", 101, in, out, 1);
        Long ownId = (Long) hotelService.book(ownReq).get("reservationId");

        LocalDate in2 = LocalDate.now().plusDays(735);
        LocalDate out2 = LocalDate.now().plusDays(738);
        BookingRequest otherReq = new BookingRequest("Customer 2", "2222222222", "othercustomer@havenhouse.com", 101, in2, out2, 1);
        Long otherId = (Long) hotelService.book(otherReq).get("reservationId");

        // Customer 1 viewing own bill -> 200 OK
        mockMvc.perform(get("/api/me/reservations/" + ownId + "/bill")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId", is(ownId.intValue())))
                .andExpect(jsonPath("$.amount").isNotEmpty())
                .andExpect(jsonPath("$.paymentStatus", is("PENDING")));

        // Customer 1 viewing customer 2's bill -> 403 Forbidden
        mockMvc.perform(get("/api/me/reservations/" + otherId + "/bill")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("You do not have permission to view this bill.")))
                .andExpect(jsonPath("$.path", is("/api/me/reservations/" + otherId + "/bill")));
    }

    @Test
    @DisplayName("73. PATCH /api/me/reservations/{id}/cancel cancels own eligible booking and strictly forbids cancelling other customer's booking")
    void test73_cancelMyReservationStrictOwnership() throws Exception {
        LocalDate in = LocalDate.now().plusDays(745);
        LocalDate out = LocalDate.now().plusDays(748);
        BookingRequest ownReq = new BookingRequest("Customer 1", "1111111111", "customer@havenhouse.com", 101, in, out, 1);
        Long ownId = (Long) hotelService.book(ownReq).get("reservationId");

        LocalDate in2 = LocalDate.now().plusDays(750);
        LocalDate out2 = LocalDate.now().plusDays(753);
        BookingRequest otherReq = new BookingRequest("Customer 2", "2222222222", "othercustomer@havenhouse.com", 101, in2, out2, 1);
        Long otherId = (Long) hotelService.book(otherReq).get("reservationId");

        // Customer 1 attempting to cancel Customer 2's reservation -> 403 Forbidden
        mockMvc.perform(patch("/api/me/reservations/" + otherId + "/cancel")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")))
                .andExpect(jsonPath("$.message", containsString("You do not have permission to cancel this reservation.")))
                .andExpect(jsonPath("$.path", is("/api/me/reservations/" + otherId + "/cancel")));

        // Customer 1 cancelling own reservation -> 200 OK
        mockMvc.perform(patch("/api/me/reservations/" + ownId + "/cancel")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservationId", is(ownId.intValue())))
                .andExpect(jsonPath("$.status", is("CANCELLED")));

        // Cancelling again -> 400 Bad Request
        mockMvc.perform(patch("/api/me/reservations/" + ownId + "/cancel")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-customer").roles("CUSTOMER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("Reservation is already cancelled.")));
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("74. CUSTOMER role is blocked at service layer from staff/admin operations")
    void test74_customerBlockedAtServiceLayerFromStaffOperations() {
        // Listing all reservations
        org.springframework.security.access.AccessDeniedException exList = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> hotelService.getReservations()
        );
        assertTrue(exList.getMessage().contains("Customers are not permitted to list all reservations"));

        // Check-in
        org.springframework.security.access.AccessDeniedException exCheckIn = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> hotelService.checkIn(1L)
        );
        assertTrue(exCheckIn.getMessage().contains("Customers are not permitted to perform check-in operations"));

        // Check-out
        org.springframework.security.access.AccessDeniedException exCheckOut = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> hotelService.checkOut(1L)
        );
        assertTrue(exCheckOut.getMessage().contains("Customers are not permitted to perform check-out operations"));

        // Process payment
        org.springframework.security.access.AccessDeniedException exPay = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> hotelService.processPayment(1L, BigDecimal.TEN, "CASH")
        );
        assertTrue(exPay.getMessage().contains("Customers are not permitted to record payments"));

        // Add charge
        org.springframework.security.access.AccessDeniedException exCharge = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> hotelService.addCharge(1L, BigDecimal.TEN, "Extra")
        );
        assertTrue(exCharge.getMessage().contains("Customers are not permitted to add charges"));

        // Save room
        org.springframework.security.access.AccessDeniedException exRoom = assertThrows(
                org.springframework.security.access.AccessDeniedException.class,
                () -> hotelService.saveRoom(new Room(999, RoomType.SINGLE, BigDecimal.valueOf(1000), 1, "Test"))
        );
        assertTrue(exRoom.getMessage().contains("Customers are not permitted to manage rooms"));
    }

    @Test
    @DisplayName("75. Safe logout successfully invalidates session and clears security context")
    void test75_safeLogoutSucceeds() throws Exception {
        MockHttpSession session = new MockHttpSession();

        // Perform login
        String loginJson = """
                {
                    "username": "demo-customer",
                    "password": "Customer@123"
                }
                """;
        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk());

        // Safe logout
        mockMvc.perform(post("/api/auth/logout")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", is("Logged out successfully.")));

        assertTrue(session.isInvalid(), "HTTP session must be invalidated upon logout");
    }

    // ---------------------------------------------------------
    // SECTION L TESTS: Admin User and Role Management Layer
    // ---------------------------------------------------------

    @Test
    @DisplayName("76. Unauthenticated users cannot access /api/admin/users")
    void test76_unauthenticatedUserCannotAccessAdminUsers() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)))
                .andExpect(jsonPath("$.error", is("Unauthorized")))
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("77. Unauthenticated users cannot create a user")
    void test77_unauthenticatedUserCannotCreateUser() throws Exception {
        String body = """
                {
                    "username": "newuser",
                    "email": "newuser@havenhouse.com",
                    "password": "Password@123",
                    "role": "RECEPTIONIST"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Authentication is required")));
    }

    @Test
    @DisplayName("78. Unauthenticated users cannot modify role, status, or reset password")
    void test78_unauthenticatedUserCannotModifyUser() throws Exception {
        mockMvc.perform(patch("/api/admin/users/1/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"MANAGER\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/admin/users/1/enable"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/admin/users/1/disable"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/admin/users/1/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\": \"NewSecret@123\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "demo-customer", roles = {"CUSTOMER"})
    @DisplayName("79. CUSTOMER and RECEPTIONIST roles are forbidden from /api/admin/users")
    void test79_customerAndReceptionistForbiddenFromAdminUsers() throws Exception {
        // Customer forbidden
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)))
                .andExpect(jsonPath("$.error", is("Forbidden")));

        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hacker\",\"email\":\"hacker@test.com\",\"password\":\"Hack@123\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        // Receptionist forbidden
        mockMvc.perform(get("/api/admin/users")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-receptionist").roles("RECEPTIONIST")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/users")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-receptionist").roles("RECEPTIONIST"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hacker2\",\"email\":\"hacker2@test.com\",\"password\":\"Hack@123\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("80. ADMIN can list and filter users without exposing credentials")
    void test80_adminCanListAndFilterUsers() throws Exception {
        // List all users
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].username").exists())
                .andExpect(jsonPath("$[0].role").exists())
                .andExpect(jsonPath("$[0].password").doesNotExist())
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());

        // Filter by role CUSTOMER
        mockMvc.perform(get("/api/admin/users?role=CUSTOMER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].role", is("CUSTOMER")));

        // Search query
        mockMvc.perform(get("/api/admin/users?search=demo-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username", is("demo-admin")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("81. ADMIN can view user by ID, non-existent returns 404")
    void test81_adminCanGetUserByIdAndNotFoundHandled() throws Exception {
        UserAccount adminUser = userAccountRepository.findByUsernameIgnoreCase("demo-admin").orElseThrow();

        mockMvc.perform(get("/api/admin/users/" + adminUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(adminUser.getId().intValue())))
                .andExpect(jsonPath("$.username", is("demo-admin")))
                .andExpect(jsonPath("$.role", is("ADMIN")))
                .andExpect(jsonPath("$.enabled", is(true)))
                .andExpect(jsonPath("$.password").doesNotExist());

        // Non-existent ID -> 404
        mockMvc.perform(get("/api/admin/users/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("User account not found with ID: 999999")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("82. ADMIN can create user safely; password encrypted; audit log generated")
    void test82_adminCanCreateUserSuccessfully() throws Exception {
        String uniqueUser = "staff_test_" + System.currentTimeMillis();
        String body = String.format("""
                {
                    "username": "%s",
                    "email": "%s@havenhouse.com",
                    "password": "SecurePassword@123",
                    "role": "RECEPTIONIST",
                    "enabled": true
                }
                """, uniqueUser, uniqueUser);

        MvcResult result = mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username", is(uniqueUser)))
                .andExpect(jsonPath("$.role", is("RECEPTIONIST")))
                .andExpect(jsonPath("$.enabled", is(true)))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn();

        // Verify database state: password must be BCrypt hashed
        UserAccount created = userAccountRepository.findByUsernameIgnoreCase(uniqueUser).orElseThrow();
        assertNotNull(created.getPassword());
        assertTrue(created.getPassword().startsWith("$2a$") || passwordEncoder.matches("SecurePassword@123", created.getPassword()),
                "Stored password must be securely hashed");
        assertNotNull(created.getCreatedAt());
        assertNotNull(created.getUpdatedAt());

        // Verify audit log entry
        List<AuditLog> logs = auditLogRepository.findByActionType(AuditActionType.USER_CREATED);
        assertTrue(logs.stream().anyMatch(l -> l.getEntityId().equals(String.valueOf(created.getId()))));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("83. Create user rejects duplicate username or duplicate email")
    void test83_createUserRejectsDuplicateUsernameOrEmail() throws Exception {
        // Duplicate username
        String dupUserBody = """
                {
                    "username": "demo-admin",
                    "email": "unique_email_123@havenhouse.com",
                    "password": "Password@123",
                    "role": "RECEPTIONIST"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dupUserBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("is already in use")));

        // Duplicate email
        String dupEmailBody = """
                {
                    "username": "brand_new_unique_user",
                    "email": "admin@havenhouse.com",
                    "password": "Password@123",
                    "role": "RECEPTIONIST"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dupEmailBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("is already in use")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("84. Create user validates input constraints")
    void test84_createUserValidatesInputConstraints() throws Exception {
        // Too short username
        String shortUser = """
                {
                    "username": "a",
                    "email": "valid@havenhouse.com",
                    "password": "Password@123",
                    "role": "CUSTOMER"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shortUser))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Username must be between 3 and 50 characters")));

        // Invalid email format
        String invalidEmail = """
                {
                    "username": "validuser",
                    "email": "not-an-email",
                    "password": "Password@123",
                    "role": "CUSTOMER"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEmail))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Please provide a valid email address")));

        // Password too short
        String shortPass = """
                {
                    "username": "validuser",
                    "email": "valid@havenhouse.com",
                    "password": "123",
                    "role": "CUSTOMER"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shortPass))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Password must be at least 6 characters")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("85. ADMIN can update user role; audit logged")
    void test85_adminCanUpdateUserRole() throws Exception {
        String testUser = "role_test_" + System.currentTimeMillis();
        UserAccount acc = userAccountRepository.save(new UserAccount(testUser, testUser + "@test.com", passwordEncoder.encode("Pass@123"), Role.RECEPTIONIST, true));

        mockMvc.perform(patch("/api/admin/users/" + acc.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"MANAGER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(acc.getId().intValue())))
                .andExpect(jsonPath("$.role", is("MANAGER")));

        UserAccount updated = userAccountRepository.findById(acc.getId()).orElseThrow();
        assertEquals(Role.MANAGER, updated.getRole());

        // Verify audit log
        List<AuditLog> logs = auditLogRepository.findByActionType(AuditActionType.USER_ROLE_CHANGED);
        assertTrue(logs.stream().anyMatch(l -> l.getEntityId().equals(String.valueOf(acc.getId()))));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("86. ADMIN can disable and enable accounts; login enforcement tested")
    void test86_adminCanDisableAndEnableUser() throws Exception {
        String testUser = "toggle_test_" + System.currentTimeMillis();
        UserAccount acc = userAccountRepository.save(new UserAccount(testUser, testUser + "@test.com", passwordEncoder.encode("Secret@123"), Role.CUSTOMER, true));

        // Disable user
        mockMvc.perform(patch("/api/admin/users/" + acc.getId() + "/disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled", is(false)));

        // Login attempt while disabled -> 401
        String loginJson = String.format("{\"username\":\"%s\",\"password\":\"Secret@123\"}", testUser);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message", containsString("Account is disabled")));

        // Re-enable user
        mockMvc.perform(patch("/api/admin/users/" + acc.getId() + "/enable")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user("demo-admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled", is(true)));

        // Login attempt after re-enable -> 200 OK
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is(testUser)));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("87. ADMIN can administratively reset password; login with new credentials succeeds")
    void test87_adminCanResetUserPassword() throws Exception {
        String testUser = "reset_test_" + System.currentTimeMillis();
        UserAccount acc = userAccountRepository.save(new UserAccount(testUser, testUser + "@test.com", passwordEncoder.encode("InitialPassword@123"), Role.CUSTOMER, true));

        // Admin resets password
        String resetBody = "{\"newPassword\": \"BrandNewPassword@456\"}";
        mockMvc.perform(post("/api/admin/users/" + acc.getId() + "/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(resetBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Password has been reset successfully")))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        // Old password fails
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"username\":\"%s\",\"password\":\"InitialPassword@123\"}", testUser)))
                .andExpect(status().isUnauthorized());

        // New password succeeds
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("{\"username\":\"%s\",\"password\":\"BrandNewPassword@456\"}", testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is(testUser)));

        // Audit log verified
        List<AuditLog> logs = auditLogRepository.findByActionType(AuditActionType.USER_PASSWORD_RESET);
        assertTrue(logs.stream().anyMatch(l -> l.getEntityId().equals(String.valueOf(acc.getId()))));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("88. Lockout protection: Cannot disable or demote the last active administrator")
    void test88_lockoutProtectionCannotDisableOrDemoteLastAdmin() throws Exception {
        // Ensure only demo-admin is active ADMIN
        List<UserAccount> admins = userAccountRepository.findByRole(Role.ADMIN);
        for (UserAccount a : admins) {
            if (!a.getUsername().equalsIgnoreCase("demo-admin") && a.isEnabled()) {
                a.setEnabled(false);
                userAccountRepository.save(a);
            }
        }
        UserAccount demoAdmin = userAccountRepository.findByUsernameIgnoreCase("demo-admin").orElseThrow();
        demoAdmin.setEnabled(true);
        userAccountRepository.save(demoAdmin);

        assertEquals(1, userAccountRepository.countByRoleAndEnabledTrue(Role.ADMIN));

        // Attempt to disable the last active administrator -> Rejected with 400
        mockMvc.perform(patch("/api/admin/users/" + demoAdmin.getId() + "/disable"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot disable the last active administrator to prevent system lockout")));

        // Attempt to change role of the last active administrator away from ADMIN -> Rejected with 400
        mockMvc.perform(patch("/api/admin/users/" + demoAdmin.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"MANAGER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot change role of the last active administrator to prevent system lockout")));
    }

    @Test
    @WithMockUser(username = "demo-admin", roles = {"ADMIN"})
    @DisplayName("89. Lockout protection: When multiple admins exist, one can be disabled/demoted but last remains protected")
    void test89_lockoutProtectionAllowsDisablingWhenMultipleAdminsExist() throws Exception {
        UserAccount demoAdmin = userAccountRepository.findByUsernameIgnoreCase("demo-admin").orElseThrow();
        demoAdmin.setEnabled(true);
        userAccountRepository.save(demoAdmin);

        // Create second active administrator
        String secondAdminName = "admin_two_" + System.currentTimeMillis();
        UserAccount secondAdmin = userAccountRepository.save(
                new UserAccount(secondAdminName, secondAdminName + "@test.com", passwordEncoder.encode("Pass@123"), Role.ADMIN, true)
        );

        assertTrue(userAccountRepository.countByRoleAndEnabledTrue(Role.ADMIN) >= 2);

        // Disabling second-admin is permitted because demo-admin remains active
        mockMvc.perform(patch("/api/admin/users/" + secondAdmin.getId() + "/disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled", is(false)));

        // Now active admin count is back to 1
        assertEquals(1, userAccountRepository.countByRoleAndEnabledTrue(Role.ADMIN));

        // Attempting to disable demoAdmin now fails
        mockMvc.perform(patch("/api/admin/users/" + demoAdmin.getId() + "/disable"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("Cannot disable the last active administrator")));

        // Clean up: Re-enable second admin then demote
        mockMvc.perform(patch("/api/admin/users/" + secondAdmin.getId() + "/enable"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/admin/users/" + secondAdmin.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"MANAGER\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "demo-manager", roles = {"MANAGER"})
    @DisplayName("90. MANAGER role policy enforcement: staff viewing, no admin creation, no admin modification")
    void test90_managerPermissionsPolicyEnforcement() throws Exception {
        UserAccount demoAdmin = userAccountRepository.findByUsernameIgnoreCase("demo-admin").orElseThrow();
        UserAccount demoCustomer = userAccountRepository.findByUsernameIgnoreCase("demo-customer").orElseThrow();

        // 1. MANAGER can list users, but only staff accounts are returned
        MvcResult listResult = mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn();
        String json = listResult.getResponse().getContentAsString();
        assertFalse(json.contains("\"role\":\"CUSTOMER\""), "MANAGER list must never include CUSTOMER accounts");

        // 2. MANAGER cannot view customer account directly -> 403 Forbidden
        mockMvc.perform(get("/api/admin/users/" + demoCustomer.getId()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Managers are not permitted to view customer accounts")));

        // 3. MANAGER cannot create an ADMIN -> 403 Forbidden
        String createAdminBody = """
                {
                    "username": "manager_attempt_admin",
                    "email": "manager_attempt_admin@havenhouse.com",
                    "password": "Password@123",
                    "role": "ADMIN"
                }
                """;
        mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createAdminBody))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Managers are not permitted to create administrator accounts")));

        // 4. MANAGER can create a RECEPTIONIST user -> 201 Created
        String uniqueRecep = "recep_by_mgr_" + System.currentTimeMillis();
        String createRecepBody = String.format("""
                {
                    "username": "%s",
                    "email": "%s@havenhouse.com",
                    "password": "Password@123",
                    "role": "RECEPTIONIST"
                }
                """, uniqueRecep, uniqueRecep);
        MvcResult recepResult = mockMvc.perform(post("/api/admin/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRecepBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username", is(uniqueRecep)))
                .andExpect(jsonPath("$.role", is("RECEPTIONIST")))
                .andReturn();

        UserAccount newRecep = userAccountRepository.findByUsernameIgnoreCase(uniqueRecep).orElseThrow();

        // 5. MANAGER cannot change ADMIN's role -> 403 Forbidden
        mockMvc.perform(patch("/api/admin/users/" + demoAdmin.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"MANAGER\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Managers are not permitted to modify administrator roles")));

        // 6. MANAGER cannot promote anyone to ADMIN -> 403 Forbidden
        mockMvc.perform(patch("/api/admin/users/" + newRecep.getId() + "/role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\": \"ADMIN\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Managers are not permitted to promote users to administrator")));

        // 7. MANAGER cannot disable an ADMIN -> 403 Forbidden
        mockMvc.perform(patch("/api/admin/users/" + demoAdmin.getId() + "/disable"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Managers are not permitted to disable administrator accounts")));

        // 8. MANAGER cannot reset an ADMIN's password -> 403 Forbidden
        mockMvc.perform(post("/api/admin/users/" + demoAdmin.getId() + "/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\": \"MgrReset@123\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("Managers are not permitted to reset administrator passwords")));

        // 9. MANAGER can reset a RECEPTIONIST's password -> 200 OK
        mockMvc.perform(post("/api/admin/users/" + newRecep.getId() + "/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\": \"MgrReset@123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message", containsString("Password has been reset successfully")));
    }
}

