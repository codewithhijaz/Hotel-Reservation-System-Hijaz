package com.example.hotelreservation.service;

import com.example.hotelreservation.dto.CreateUserRequest;
import com.example.hotelreservation.dto.UserResponse;
import com.example.hotelreservation.model.AuditActionType;
import com.example.hotelreservation.model.AuditEntityType;
import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.UserAccountRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class AdminUserService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public AdminUserService(UserAccountRepository userAccountRepository,
                            PasswordEncoder passwordEncoder,
                            AuditService auditService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    private void checkManagementAccess() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("Authentication is required.");
        }
        boolean isStaff = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_MANAGER")
                        || a.getAuthority().equals("ADMIN") || a.getAuthority().equals("MANAGER"));
        if (!isStaff) {
            throw new AccessDeniedException("You do not have permission to manage users.");
        }
    }

    private boolean isCallerAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ADMIN"));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers(Role roleFilter, String search) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        List<UserAccount> users = userAccountRepository.findAllByOrderByCreatedAtDesc();

        // Managers may only view staff accounts (RECEPTIONIST, MANAGER, ADMIN)
        if (!admin) {
            users = users.stream()
                    .filter(u -> u.getRole() != Role.CUSTOMER)
                    .toList();
        }

        if (roleFilter != null) {
            if (!admin && roleFilter == Role.CUSTOMER) {
                throw new AccessDeniedException("Managers are not permitted to view customer accounts.");
            }
            users = users.stream().filter(u -> u.getRole() == roleFilter).toList();
        }

        if (search != null && !search.isBlank()) {
            String query = search.trim().toLowerCase();
            users = users.stream()
                    .filter(u -> (u.getUsername() != null && u.getUsername().toLowerCase().contains(query))
                            || (u.getEmail() != null && u.getEmail().toLowerCase().contains(query)))
                    .toList();
        }

        return users.stream().map(UserResponse::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User account not found with ID: " + id));

        if (!admin && user.getRole() == Role.CUSTOMER) {
            throw new AccessDeniedException("Managers are not permitted to view customer accounts.");
        }

        return UserResponse.fromEntity(user);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        if (request == null) {
            throw new IllegalArgumentException("User creation request cannot be null.");
        }

        if (!admin && request.role() == Role.ADMIN) {
            throw new AccessDeniedException("Managers are not permitted to create administrator accounts.");
        }

        String username = request.username() != null ? request.username().trim() : "";
        if (username.length() < 3 || username.length() > 50) {
            throw new IllegalArgumentException("Username must be between 3 and 50 characters.");
        }

        String email = request.email() != null ? request.email().trim().toLowerCase() : "";
        if (email.isBlank() || !email.contains("@")) {
            throw new IllegalArgumentException("Please provide a valid email address.");
        }

        if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already in use.");
        }

        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email '" + email + "' is already in use.");
        }

        if (request.password() == null || request.password().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }

        boolean enabled = request.enabled() == null || request.enabled();
        UserAccount newUser = new UserAccount(
                username,
                email,
                passwordEncoder.encode(request.password()),
                request.role(),
                enabled
        );

        UserAccount saved = userAccountRepository.save(newUser);

        auditService.logAction(
                AuditActionType.USER_CREATED,
                AuditEntityType.USER,
                String.valueOf(saved.getId()),
                null,
                saved.getRole().name(),
                "Created user account " + saved.getUsername() + " with role " + saved.getRole(),
                true
        );

        return UserResponse.fromEntity(saved);
    }

    @Transactional
    public UserResponse updateRole(Long id, Role newRole) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        if (newRole == null) {
            throw new IllegalArgumentException("Role is required.");
        }

        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User account not found with ID: " + id));

        if (!admin) {
            if (user.getRole() == Role.ADMIN) {
                throw new AccessDeniedException("Managers are not permitted to modify administrator roles.");
            }
            if (newRole == Role.ADMIN) {
                throw new AccessDeniedException("Managers are not permitted to promote users to administrator.");
            }
        }

        // Accidental lockout protection:
        // Prevent changing the role of the last active administrator away from ADMIN
        if (user.getRole() == Role.ADMIN && newRole != Role.ADMIN && user.isEnabled()) {
            long activeAdmins = userAccountRepository.countByRoleAndEnabledTrue(Role.ADMIN);
            if (activeAdmins <= 1) {
                throw new IllegalStateException("Cannot change role of the last active administrator to prevent system lockout.");
            }
        }

        Role previousRole = user.getRole();
        user.setRole(newRole);
        UserAccount saved = userAccountRepository.save(user);

        auditService.logAction(
                AuditActionType.USER_ROLE_CHANGED,
                AuditEntityType.USER,
                String.valueOf(saved.getId()),
                previousRole.name(),
                newRole.name(),
                "Changed role for user " + saved.getUsername() + " from " + previousRole + " to " + newRole,
                true
        );

        return UserResponse.fromEntity(saved);
    }

    @Transactional
    public UserResponse enableUser(Long id) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User account not found with ID: " + id));

        if (!admin && user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Managers are not permitted to manage administrator accounts.");
        }

        boolean wasEnabled = user.isEnabled();
        user.setEnabled(true);
        UserAccount saved = userAccountRepository.save(user);

        auditService.logAction(
                AuditActionType.USER_ENABLED,
                AuditEntityType.USER,
                String.valueOf(saved.getId()),
                String.valueOf(wasEnabled),
                "true",
                "Enabled user account: " + saved.getUsername(),
                true
        );

        return UserResponse.fromEntity(saved);
    }

    @Transactional
    public UserResponse disableUser(Long id) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User account not found with ID: " + id));

        if (!admin && user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Managers are not permitted to disable administrator accounts.");
        }

        // Accidental lockout protection:
        // Prevent disabling the last active administrator
        if (user.getRole() == Role.ADMIN && user.isEnabled()) {
            long activeAdmins = userAccountRepository.countByRoleAndEnabledTrue(Role.ADMIN);
            if (activeAdmins <= 1) {
                throw new IllegalStateException("Cannot disable the last active administrator to prevent system lockout.");
            }
        }

        boolean wasEnabled = user.isEnabled();
        user.setEnabled(false);
        UserAccount saved = userAccountRepository.save(user);

        auditService.logAction(
                AuditActionType.USER_DISABLED,
                AuditEntityType.USER,
                String.valueOf(saved.getId()),
                String.valueOf(wasEnabled),
                "false",
                "Disabled user account: " + saved.getUsername(),
                true
        );

        return UserResponse.fromEntity(saved);
    }

    @Transactional
    public Map<String, Object> resetPassword(Long id, String rawNewPassword) {
        checkManagementAccess();
        boolean admin = isCallerAdmin();

        if (rawNewPassword == null || rawNewPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }

        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User account not found with ID: " + id));

        if (!admin && user.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Managers are not permitted to reset administrator passwords.");
        }

        user.setPassword(passwordEncoder.encode(rawNewPassword.trim()));
        UserAccount saved = userAccountRepository.save(user);

        auditService.logAction(
                AuditActionType.USER_PASSWORD_RESET,
                AuditEntityType.USER,
                String.valueOf(saved.getId()),
                null,
                null,
                "Administratively reset password for user: " + saved.getUsername(),
                true
        );

        return Map.of(
                "message", "Password has been reset successfully.",
                "userId", saved.getId(),
                "username", saved.getUsername(),
                "role", saved.getRole().name(),
                "enabled", saved.isEnabled()
        );
    }
}
