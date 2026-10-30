package com.example.hotelreservation.repository;

import com.example.hotelreservation.model.AuditActionType;
import com.example.hotelreservation.model.AuditEntityType;
import com.example.hotelreservation.model.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByEntityType(AuditEntityType entityType);

    List<AuditLog> findByActionType(AuditActionType actionType);

    List<AuditLog> findByEntityId(String entityId);

    List<AuditLog> findByPerformedByUsernameIgnoreCase(String username);

    List<AuditLog> findAllByOrderByTimestampDesc();
}
