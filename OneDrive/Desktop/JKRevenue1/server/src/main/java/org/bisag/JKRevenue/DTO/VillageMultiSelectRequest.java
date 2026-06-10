package org.bisag.JKRevenue.DTO;

import lombok.*;

@Getter
@Setter
@ToString
public class VillageMultiSelectRequest {

    private Long district;
    private Long tehsil;
    private boolean edit;
    private Long userId; 
}
