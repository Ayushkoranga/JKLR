package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

import org.bisag.JKRevenue.models.enums.Attachment.AttachmentReferenceType;

@Entity
@Table(name = "attachments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Attachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String fileUrl;

    private String fileType; // e.g., "pdf", "jpg", "docx", etc.

    private Long fileSize; // in bytes

    private LocalDateTime uploadedAt = LocalDateTime.now();

    // Polymorphic fields
    private Long referenceId; // ID of the associated entity (e.g., notification id)

    @NotNull(message = "Attachement Reference Type is required")
    @Enumerated(EnumType.STRING)
    private AttachmentReferenceType referenceType; // e.g., "NOTIFICATION", "USER_UPLOAD", "REPORT"

    private Long creatorId;

    // You can also add createdBy, checksum, or other metadata if needed
}
