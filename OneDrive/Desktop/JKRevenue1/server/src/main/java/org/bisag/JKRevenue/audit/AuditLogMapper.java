package org.bisag.JKRevenue.audit;

import org.bisag.JKRevenue.models.AuditLogs;

public final class AuditLogMapper {

    private AuditLogMapper() {
    }

    public static AuditLogs fromEvent(AuditEvent e) {
        return AuditLogs.builder()
                .userId(e.getUserId())
                .action(e.getAction())
                .entityType(e.getEntityType())
                .entityId(e.getEntityId())
                .httpMethod(e.getHttpMethod())
                .endpoint(e.getEndpoint())
                .description(e.getDescription())
                .isSso(e.isSso())
                .metadata(e.getMetadata())
                .browser(e.getBrowser())
                .os(e.getOs())
                .device(e.getDevice())
                .ipAddress(e.getIpAddress())
                .userAgent(e.getUserAgent())
                .isAuthenticated(e.isAuthenticated())
                .timestamp(e.getTimestamp().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                .build();
    }
}
