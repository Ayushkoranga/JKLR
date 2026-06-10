package org.bisag.JKRevenue.payload.request;

import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ToString
public class UpdateProfileRequest {

    @NotNull
    private Long id;
    private String firstname;
    private String middlename;
    private String lastname;
    private Set<Long> village;
    private String email;
    private String mobile;
    private String password;
    private String confirmpassword;
    private Boolean isactive;
}
