package org.bisag.JKRevenue.DTO;

import lombok.Data;

@Data
public class OwnerDetailsDto {

    private Long id;
    private String khewatId;
    private Long districtId;
    private Long tehsilId;
    private Long villageId;

    private String ownerName;
    private String relation;
    private String otherRelation;
    private String parentage;
    private Long casteId;
    private String address;

    private Integer areaKanal;
    private Integer areaMarla;
    private Integer marabbaFoot;
    private Long landType;
    private Long landSubType;
}
