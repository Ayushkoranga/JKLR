package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

import org.bisag.JKRevenue.models.enums.Env;

@Entity
@Table(name = "sso_clients")
@Getter
@Setter
public class SsoClient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String clientId;

    @Column(nullable = false)
    private String clientSecret; // Will store BCrypt hashed secret

    private String clientName;

    @Column(nullable = false, updatable = true)
    private String redirectUri; // Allowed redirect URI

    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(length = 4, nullable = false)
    private Env env;

    private LocalDateTime createdAt = LocalDateTime.now();
}