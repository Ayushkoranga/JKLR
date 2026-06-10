package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.*;

@Getter
@Setter
public class UserFilterDTO {
    private String district;
    private String tehsil;
    private String village;
    private List<String> role;
    private List<Boolean> isactive;
}
