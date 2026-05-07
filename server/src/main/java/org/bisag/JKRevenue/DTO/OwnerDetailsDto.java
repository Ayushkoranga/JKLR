package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OwnerDetailsDto extends PersonDetailsDto {
    // khewat_quantum.id
    private Long quantumId;
    private Long districtId;
    private Long tehsilId;
    private Long villageId;
    private String khewatId;
    private BigDecimal areaKanal;
    private BigDecimal areaMarla;
    private BigDecimal marabbaFoot;
    private Long landType;
    private Long landSubType;
    private String casteName;
    private String khewatNo;
    private String landTypeName;
    private String landSubTypeName;
}