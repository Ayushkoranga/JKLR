package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Custom query to find AuditLog by sessionID
    Optional<AuditLog> findBySessionID(String sessionid);
}
