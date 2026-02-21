package org.bisag.JKRevenue.payload.request;

import java.util.Set;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class SignupRequest {

    private String email;

    private String maskedEmail;

    private String password;

    @NotBlank
    @Size(min = 6, max = 120)
    private String confirmpassword;

    private String mobile;

    private String username;

    private String firstname;

    private String middlename;

    private String lastname;

    private String gender;

    private String state;

    private String nationality;

    private Set<String> role;

    private Long district;

    private Long tehsil;

    private Set<Long> village;

    @JsonProperty("isEdit")
    private boolean isEdit;

    private boolean isactive;

}
