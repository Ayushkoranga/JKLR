package org.bisag.JKRevenue.payload.request;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {

    @NotBlank
    @Size(max = 50)
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank
    @Size(min = 6, max = 120) // align max password size with User entity's password max size
    private String password;

    @NotBlank
    @Size(min = 6, max = 120)
    private String confirmpassword;

    @NotBlank(message = "Mobile number cannot be blank")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Mobile number must be exactly 10 digits and start with 6, 7, 8, or 9")
    private String mobile;

    // Consider changing from String to java.time.LocalDate for DOB, if possible.
    @NotBlank(message = "Date of birth cannot be blank")
    private String dob;

    @NotBlank
    @Size(max = 50)
    @Column(unique = true, nullable = false)
    private String username;

    @NotBlank
    @Size(max = 20)
    private String firstname;

    @Size(max = 20)
    private String middlename; // optional, added to align with User entity

    @NotBlank
    @Size(max = 20)
    private String lastname;

    private String gender;

    private String state;

    private String nationality;

    private Set<String> role;

    private Long district;

    private Long tehsil;

    @JsonProperty("isEdit")
    private boolean isEdit;

    // Optional: Add locale here to allow user to specify language preference on
    // signup
    // If you want default in the backend, you can skip this
    // @Pattern(regexp = "en|ur|hi", message = "Locale must be one of: en, ur, hi")
    // private String locale;
}
