package com.example.hotelreservation.controller;

import com.example.hotelreservation.dto.ApiErrorResponse;
import com.example.hotelreservation.dto.LoginRequest;
import com.example.hotelreservation.dto.RegisterRequest;
import com.example.hotelreservation.dto.UserSummaryResponse;
import com.example.hotelreservation.model.Customer;
import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.CustomerRepository;
import com.example.hotelreservation.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserAccountRepository userAccountRepository;
    private final SecurityContextRepository securityContextRepository;
    private final com.example.hotelreservation.service.AuditService auditService;
    private final PasswordEncoder passwordEncoder;
    private final CustomerRepository customerRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          UserAccountRepository userAccountRepository,
                          SecurityContextRepository securityContextRepository,
                          com.example.hotelreservation.service.AuditService auditService,
                          PasswordEncoder passwordEncoder,
                          CustomerRepository customerRepository) {
        this.authenticationManager = authenticationManager;
        this.userAccountRepository = userAccountRepository;
        this.securityContextRepository = securityContextRepository;
        this.auditService = auditService;
        this.passwordEncoder = passwordEncoder;
        this.customerRepository = customerRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request,
                                     HttpServletRequest httpRequest,
                                     HttpServletResponse httpResponse) {
        String email = request.email() != null ? request.email().trim().toLowerCase() : "";
        if (email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ApiErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Bad Request", "Email address is required.", httpRequest.getRequestURI()));
        }

        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.badRequest()
                    .body(ApiErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Bad Request", "An account with this email address already exists.", httpRequest.getRequestURI()));
        }

        // Determine username
        String username;
        if (request.username() != null && !request.username().trim().isBlank()) {
            username = request.username().trim();
            if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
                return ResponseEntity.badRequest()
                        .body(ApiErrorResponse.of(HttpStatus.BAD_REQUEST.value(), "Bad Request", "Username '" + username + "' is already taken. Please choose another username.", httpRequest.getRequestURI()));
            }
        } else {
            String base = email.contains("@") ? email.substring(0, email.indexOf('@')).replaceAll("[^a-zA-Z0-9_.-]", "") : "guest";
            if (base.length() < 3) {
                base = base + "user";
            }
            if (base.length() > 40) {
                base = base.substring(0, 40);
            }
            username = base;
            int counter = 1;
            while (userAccountRepository.existsByUsernameIgnoreCase(username)) {
                username = base + counter;
                counter++;
            }
        }

        // Create and save UserAccount
        UserAccount user = new UserAccount(
                username,
                email,
                passwordEncoder.encode(request.password()),
                Role.CUSTOMER,
                true
        );
        user = userAccountRepository.save(user);

        // Ensure customer profile is recorded
        String phone = (request.phone() != null && !request.phone().trim().isBlank()) ? request.phone().trim() : "N/A";
        String fullName = request.fullName().trim();
        Customer customer = customerRepository.findFirstByEmailIgnoreCase(email)
                .orElseGet(() -> new Customer(fullName, phone, email));
        customer.setName(fullName);
        if (!"N/A".equals(phone)) {
            customer.setPhone(phone);
        }
        customerRepository.save(customer);

        // Auto authenticate newly registered user
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getUsername(), request.password())
            );
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            user.setLastLoginAt(LocalDateTime.now());
            userAccountRepository.save(user);

            auditService.logAuthAction(
                    com.example.hotelreservation.model.AuditActionType.LOGIN_SUCCESS,
                    user.getUsername(),
                    user.getRole().name(),
                    user.getId(),
                    httpRequest.getRemoteAddr(),
                    true,
                    "Guest user " + user.getUsername() + " successfully registered and logged in"
            );
        } catch (Exception ex) {
            // Log fallback if auto-authentication encounters an issue
        }

        UserSummaryResponse response = new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request,
                                   HttpServletRequest httpRequest,
                                   HttpServletResponse httpResponse) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username().trim(), request.password())
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            UserAccount user = userAccountRepository.findByUsernameIgnoreCase(authentication.getName())
                    .or(() -> userAccountRepository.findByEmailIgnoreCase(authentication.getName()))
                    .orElseThrow(() -> new IllegalStateException("User account not found after authentication."));

            user.setLastLoginAt(LocalDateTime.now());
            userAccountRepository.save(user);

            UserSummaryResponse response = new UserSummaryResponse(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getRole().name()
            );

            auditService.logAuthAction(
                    com.example.hotelreservation.model.AuditActionType.LOGIN_SUCCESS,
                    user.getUsername(),
                    user.getRole().name(),
                    user.getId(),
                    httpRequest.getRemoteAddr(),
                    true,
                    "User " + user.getUsername() + " successfully logged in"
            );

            return ResponseEntity.ok(response);
        } catch (DisabledException ex) {
            auditService.logAuthAction(
                    com.example.hotelreservation.model.AuditActionType.LOGIN_FAILURE,
                    request.username(),
                    "UNKNOWN",
                    null,
                    httpRequest.getRemoteAddr(),
                    false,
                    "Login rejected: account is disabled for username " + request.username()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Account is disabled.", httpRequest.getRequestURI()));
        } catch (BadCredentialsException ex) {
            auditService.logAuthAction(
                    com.example.hotelreservation.model.AuditActionType.LOGIN_FAILURE,
                    request.username(),
                    "UNKNOWN",
                    null,
                    httpRequest.getRemoteAddr(),
                    false,
                    "Login failed: invalid credentials for username " + request.username()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Invalid username or password.", httpRequest.getRequestURI()));
        } catch (Exception ex) {
            auditService.logAuthAction(
                    com.example.hotelreservation.model.AuditActionType.LOGIN_FAILURE,
                    request.username(),
                    "UNKNOWN",
                    null,
                    httpRequest.getRemoteAddr(),
                    false,
                    "Login failed for username " + request.username()
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Invalid username or password.", httpRequest.getRequestURI()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication, HttpServletRequest httpRequest) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Authentication is required.", httpRequest.getRequestURI()));
        }

        UserAccount user = userAccountRepository.findByUsernameIgnoreCase(authentication.getName())
                .or(() -> userAccountRepository.findByEmailIgnoreCase(authentication.getName()))
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiErrorResponse.of(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Authentication is required.", httpRequest.getRequestURI()));
        }

        return ResponseEntity.ok(new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null ? auth.getName() : "ANONYMOUS";
        auditService.logAuthAction(
                com.example.hotelreservation.model.AuditActionType.LOGOUT,
                username,
                "USER",
                null,
                request.getRemoteAddr(),
                true,
                "User " + username + " logged out"
        );

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }
}
