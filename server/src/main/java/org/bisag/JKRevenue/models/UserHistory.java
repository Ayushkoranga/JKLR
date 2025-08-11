package org.bisag.JKRevenue.models;

import java.util.Date;
import java.util.UUID;

import org.bisag.JKRevenue.models.enums.ActionType;
import org.bisag.JKRevenue.models.enums.Locale;
import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "userhistory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The user this history record is about
    @Column(nullable = false)
    private Long userId;

    @Column(length = 60)
    private String name;

    @Column(length = 50)
    private String email;

    @NotBlank(message = "Mobile number cannot be blank")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Mobile number must be exactly 10 digits and start with 6, 7, 8, or 9")
    @Size(max = 10)
    @Column(length = 10, nullable = false)
    private String mobile;

    @Column(length = 50)
    private String username;

    @Column
    private UUID uuid;

    // Action that was performed: CREATED, TRANSFERRED, INACTIVE, DELETED,
    // PASSWORD_CHANGED, FORGOT_PASSWORD
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ActionType action;

    // Who performed this action (could be system or another user)
    @Column(nullable = false)
    private Long performedByUserId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Date actionTimestamp;

}
