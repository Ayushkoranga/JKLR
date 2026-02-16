package org.bisag.JKRevenue.DTO;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {

    // id, name, username, email, mobile, createdon, updatedon

    private Long id;
    private String name;
    private String firstname;
    private String middlename;
    private String lastname;
    private String username;
    private String email;
    private String mobile;
    private String role;
    private String district;
    private Long districtid;
    private String tehsil;
    private Long tehsilid;
    private String village;
    private String villageid;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    private Date createdon;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    private Date updatedon;
    private boolean isactive;

}
