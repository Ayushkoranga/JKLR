package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class CultivatorDetailDto {

    private Long id;
    private String khewatId;
    private String khataId;
    private Long districtId;
    private Long tehsilId;
    private Long villageId;

    private String name;
    private String relation;
    private String otherRelation;
    private String parentage;
    private String address;
    private String share;
    private Long casteId;

    private Double areaKanal;
    private Double areaMarla;
    private Double marabbaFoot;

    
    private Long landType;
    private Long landSubType;

    
}
