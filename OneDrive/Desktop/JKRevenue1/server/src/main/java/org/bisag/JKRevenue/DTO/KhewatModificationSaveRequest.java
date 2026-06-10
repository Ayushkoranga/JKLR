package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class KhewatModificationSaveRequest {

    private List<OwnerDetailsDto> owners;
    private List<CultivatorDetailsDto> cultivators;
    private List<SoilMutationTypeDto> landTypes;
    private String status;
    
}
