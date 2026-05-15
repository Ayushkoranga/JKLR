package org.bisag.JKRevenue.audit;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.bisag.JKRevenue.models.enums.AuditAction;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    // WHO
    private Long userId;
    private String username;
    private String name;
    private String role;

    // WHERE (geo / org hierarchy)
    private String district;
    private Long districtId;
    private String tehsil;
    private Long tehsilId;
    private String village;
    private Long villageId;

    // WHAT
    private AuditAction action;
    private String entityType;
    private String entityId;

    // HOW
    private String httpMethod;
    private String endpoint;

    // DETAILS
    private String description;
    private String metadata;

    // CONTEXT
    private String ipAddress;
    private String userAgent;
    private String browser;
    private String os;
    private String device;

    // TIME
    // @Builder.Default
    private Instant timestamp;

    private boolean isAuthenticated;
    private boolean isSso;

    // Add methods to easily set metadata
    public void setBeforeAndAfterState(Map<String, Object> beforeState, Map<String, Object> afterState) {
        Map<String, Object> combinedMetadata = new HashMap<>();
        combinedMetadata.put("beforeState", beforeState);
        combinedMetadata.put("afterState", afterState);
        this.metadata = combinedMetadata.toString();
    }
}
