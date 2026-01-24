package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class CreateKhasraRequest {
    
    private String khataId;           
    private String khewatId;          
    private BigDecimal villageId;     
    private String khasraNo;         
    private String khasraRemark;
    private BigDecimal areaSqft;     

    private List<SoilAreaDto> selectedSoilType;
    private List<MutationDto> selectedMutationType;

    @Data
    public static class SoilAreaDto {
        private String soil_id;
        private BigDecimal area_kanal;
        private BigDecimal area_marla;
        private BigDecimal marabbaFoot;
    }

    @Data
    public static class MutationDto {
        private String mut_type;
        private String mut_no;
    }
    
     
}