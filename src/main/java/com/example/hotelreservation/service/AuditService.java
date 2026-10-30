package com.example.hotelreservation.service;

import com.example.hotelreservation.model.AuditActionType;
import com.example.hotelreservation.model.AuditEntityType;
import com.example.hotelreservation.model.AuditLog;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.AuditLogRepository;
import com.example.hotelreservation.repository.UserAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserAccountRepository userAccountRepository;

    public AuditService(AuditLogRepository auditLogRepository,
                        UserAccountRepository userAccountRepository) {
        this.auditLogRepository = auditLogRepository;
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Record a system action using the currently authenticated user session.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logAction(AuditActionType actionType,
                              AuditEntityType entityType,
                              String entityId,
                              String previousState,
                              String newState,
                              String description,
                              boolean success) {
        String username = "ANONYMOUS";
        String role = "ANONYMOUS";
        Long userId = null;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            username = auth.getName();
            role = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                    .findFirst()
                    .orElse("AUTHENTICATED");

            final String searchName = username;
            UserAccount user = userAccountRepository.findByUsernameIgnoreCase(searchName)
                    .or(() -> userAccountRepository.findByEmailIgnoreCase(searchName))
                    .orElse(null);
            if (user != null) {
                userId = user.getId();
            }
        }

        String ipAddress = resolveClientIp();

        AuditLog log = new AuditLog(
                actionType,
                entityType,
                entityId,
                userId,
                username,
                role,
                success,
                previousState,
                newState,
                description,
                ipAddress
        );

        return auditLogRepository.save(log);
    }

    /**
     * Explicit logging method for authentication events where credentials/user details are supplied.
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public AuditLog logAuthAction(AuditActionType actionType,
                                  String username,
                                  String role,
                                  Long userId,
                                  String ipAddress,
                                  boolean success,
                                  String description) {
        AuditLog log = new AuditLog(
                actionType,
                AuditEntityType.AUTH,
                username,
                userId,
                username != null ? username : "ANONYMOUS",
                role != null ? role : "ANONYMOUS",
                success,
                null,
                null,
                description,
                ipAddress != null ? ipAddress : resolveClientIp()
        );

        return auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getLogs(AuditEntityType entityType,
                                  AuditActionType actionType,
                                  String entityId,
                                  String username) {
        if (entityType != null) {
            return auditLogRepository.findByEntityType(entityType);
        }
        if (actionType != null) {
            return auditLogRepository.findByActionType(actionType);
        }
        if (entityId != null && !entityId.isBlank()) {
            return auditLogRepository.findByEntityId(entityId);
        }
        if (username != null && !username.isBlank()) {
            return auditLogRepository.findByPerformedByUsernameIgnoreCase(username);
        }
        return auditLogRepository.findAllByOrderByTimestampDesc();
    }

    private String resolveClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isBlank()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception ignored) {
        }
        return "127.0.0.1";
    }
}
