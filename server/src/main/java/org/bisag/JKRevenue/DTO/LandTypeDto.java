package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class LandTypeDto {

    private Long districtId;
    private Long tehsilId;
    private Long villageId;

    private String khewatId;
    private String khataId;
    private String khasraId;

    private List<Long> landTypes;
    private Long landSubType;

}
