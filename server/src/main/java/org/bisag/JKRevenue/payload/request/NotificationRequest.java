package org.bisag.JKRevenue.payload.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.bisag.JKRevenue.models.enums.Notification.*;

import java.time.LocalDateTime;

@Data
public class NotificationRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String message;

    private Long recipientId;

    @NotNull
    private AudienceType audienceType;

    @NotNull
    private NotificationType notificationType;

    @NotNull
    private NotificationCategory category;

    @NotNull
    private NotificationChannel channel;

    private LocalDateTime expiryAt;
    private LocalDateTime scheduledAt;
}