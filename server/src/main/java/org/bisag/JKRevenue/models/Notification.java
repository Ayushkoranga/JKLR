package org.bisag.JKRevenue.models;

import java.time.LocalDateTime;
import java.util.List;

import org.bisag.JKRevenue.models.enums.Notification.*;
import org.hibernate.annotations.Where;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Message is required")
    @Column(columnDefinition = "TEXT")
    private String message;

    private Long creatorId;
    private Long recipientId;

    @NotNull(message = "Audience is required")
    @Enumerated(EnumType.STRING)
    private AudienceType audience;

    @NotNull(message = "Type is required")
    @Enumerated(EnumType.STRING)
    private NotificationType notificationType;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    private NotificationCategory category;

    @NotNull(message = "Channel is required")
    @Enumerated(EnumType.STRING)
    private NotificationChannel channel;

    private boolean read = false;
    private boolean pinned = false;
    private boolean dismissed = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime readAt;

    @Future(message = "Expiry date must be in the future")
    private LocalDateTime expiryAt;

    private LocalDateTime scheduledAt;

    // Attachments linked to this notification
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "referenceId", referencedColumnName = "id", insertable = false, updatable = false)
    @Where(clause = "reference_type = 'NOTIFICATION'")
    private List<Attachment> attachments;
}
