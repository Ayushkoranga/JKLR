package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.AuditLogs;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLogs, Long> {
    
}
