package org.bisag.JKRevenue.payload.request;

import java.util.Date;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {
    
    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Size(max = 16, min = 6)
    private String password;

    @NotBlank
    @Size(max = 16, min = 6)
    private String confirmpassword;

    @NotBlank(message = "Mobile number cannot be blank")
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits")
    private String mobile;

    @NotBlank
    private String dob;

    @NotBlank
    @Size(max = 20)
    private String firstname;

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

}
