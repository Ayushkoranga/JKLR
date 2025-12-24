package org.bisag.JKRevenue.payload.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateProfileRequest {

    @NotNull
    private Long id;
    private String firstname;
    private String middlename;
    private String lastname;
    private String email;
    private String mobile;
    private String password;
    private String confirmpassword;
}
