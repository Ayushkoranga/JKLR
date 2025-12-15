package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "temp_users")
@Getter
@Setter
public class TempUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String firstname;
    private String middlename;
    private String lastname;
    private String password;
    private String mobile;
    private String email;
    private String username;
    private String district;
    private String tehsil;
    private String village;
    private String role;

    @Column(name = "dist_id")
    private Long distId;

    @Column(name = "teh_id")
    private Long tehId;

    @Column(name = "vill_id")
    private Long villId;

    @Column(name = "role_id")
    private Long roleId = 0L;

    private Boolean validated = false;
}
