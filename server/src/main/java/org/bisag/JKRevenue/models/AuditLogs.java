package org.bisag.JKRevenue.models;

import java.time.LocalDateTime;
import org.bisag.JKRevenue.models.enums.AuditAction;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_audit_trail", indexes = {
        @Index(name = "idx_audit_user_time", columnList = "user_id, timestamp"),
        @Index(name = "idx_audit_geo_time", columnList = "district, tehsil, village, timestamp"),
        @Index(name = "idx_audit_action", columnList = "action")
})
@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // WHO
    @Column(name = "user_id")
    private Long userId;
    // WHAT
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private AuditAction action;
    @Column(name = "entity_type", length = 100)
    private String entityType;
    @Column(name = "entity_id", length = 100)
    private String entityId;
    // HOW
    @Column(name = "http_method", length = 10)
    private String httpMethod;
    @Column(columnDefinition = "TEXT")
    private String endpoint;
    // DETAILS
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "is_authenticated")
    private boolean isAuthenticated;

    // CONTEXT
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;
    @Column(name = "browser", length = 50)
    private String browser;
    @Column(name = "os", length = 50)
    private String os;
    @Column(name = "device", length = 50)
    private String device;
    // TIME
    @Column(nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
