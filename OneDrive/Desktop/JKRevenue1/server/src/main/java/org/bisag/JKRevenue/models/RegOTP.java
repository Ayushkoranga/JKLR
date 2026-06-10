package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.Date;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RegOTP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int attempt = 0;

    @NotBlank(message = "Mode should not be empty.")
    private String mode; // "email" or "phone"

    @NotBlank(message = "Contact should not be empty.")
    @Column(unique = true)
    private String contact;

    @CreationTimestamp
    @Column(updatable = false)
    private Date createdOn;

    private Boolean expired = false;

    private Integer otp; // Store the generated OTP

    private Date otpGeneratedOn; // Time when OTP was generated

    private Date lastAttemptTime;

    private Boolean blocked = false;

    private Date blockedUntil;

    @Transient
    private static final long OTP_EXPIRATION_TIME = 5 * 60 * 1000L; // OTP expiration time (5 minutes)
    @Transient
    private static final int MAX_ATTEMPTS = 3;

    // Check if the user is currently blocked
    public boolean isCurrentlyBlocked() {
        if (blocked == null || !blocked)
            return false;
        return blockedUntil != null && blockedUntil.after(new Date());
    }

    // Check if the OTP is expired (5 minutes validity window)
    public boolean isOtpExpired() {
        return otpGeneratedOn != null && new Date().getTime() - otpGeneratedOn.getTime() > OTP_EXPIRATION_TIME;
    }

    // Check if the user has reached the max OTP attempts
    public boolean isMaxAttemptsReached() {
        return attempt >= MAX_ATTEMPTS;
    }

    // Register a failed attempt and apply the block after 3 failed attempts
    public void registerFailedAttempt() {
        Date now = new Date();

        // If user is blocked and block time is over, reset attempts and unblock user
        if (isCurrentlyBlocked()) {
            if (blockedUntil.before(now)) {
                blocked = false;
                attempt = 0; // Reset attempts
                blockedUntil = null;
            } else {
                throw new RuntimeException("Too many attempts. Try again after 15 minutes.");
            }
        }

        // Increment the attempt count
        attempt++;

        // Check if the user has reached the maximum attempts
        if (attempt >= MAX_ATTEMPTS) {
            blocked = true;
            blockedUntil = Date.from(Instant.now().plusSeconds(15 * 60)); // Block for 15 minutes
        }

        lastAttemptTime = now;
    }

    // Reset the OTP attempts
    public void resetAttempts() {
        attempt = 0;
        blocked = false;
        blockedUntil = null;
        lastAttemptTime = null;
        otp = null;
        otpGeneratedOn = null;
        expired = true;
    }

    // Generate OTP and store it with a timestamp
    public void generateOtp(Integer otpValue) {
        this.otp = otpValue;
        this.otpGeneratedOn = new Date();
        this.expired = false;
    }
}
