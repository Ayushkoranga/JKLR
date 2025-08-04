package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import java.util.Date;

@Entity
@Table(name = "user_audit_trail")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequence")
    @SequenceGenerator(name = "sequence", sequenceName = "uat_seq", allocationSize = 1)
    private Long id;

    private String username;

    private Boolean authenticated;

    private String role;

    @CreatedDate
    @Temporal(TemporalType.TIMESTAMP)
    @Column(updatable = false)
    private Date created_at;

    @Column(unique = true)
    private String sessionID;

    @Column(columnDefinition = "TEXT")
    private String logs;
}
