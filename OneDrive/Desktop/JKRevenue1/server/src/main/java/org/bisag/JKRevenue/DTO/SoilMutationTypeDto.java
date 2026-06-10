package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class SoilMutationTypeDto {

    private Long districtId;
    private Long tehsilId;
    private Long villageId;

    private String khewatId;
    private String khataId;
    private String khasraId;

    private Integer ownershipType;
    private Integer acquisitionType;

    private List<SoilDto> soilDetails;
    private List<MutationDto> mutationDetails;

    private String status;

}
