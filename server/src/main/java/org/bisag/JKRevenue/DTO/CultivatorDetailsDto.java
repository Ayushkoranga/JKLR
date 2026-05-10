package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CultivatorDetailsDto extends PersonDetailsDto {

    // khata_quantum.id
    private Long quantumId;

    private Long districtId;

    private Long tehsilId;

    private Long villageId;

    private String khewatId;

    private String khataId;

    private String share;

    private BigDecimal areaKanal;

    private BigDecimal areaMarla;

    private BigDecimal marabbaFoot;

    private Long landType;

    private Long landSubType;
}