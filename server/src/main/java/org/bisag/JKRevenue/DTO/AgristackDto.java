package org.bisag.JKRevenue.DTO;

import lombok.Data;

@Data
public class AgristackDto {

    private String khasraNo;
    private String surveyNo;
    private String farmPlotId;
    private Long landVillageCode;
    private String villNameE;
    private Integer acquisitionType;
    private String acquisitionTypeName;
    private Integer ownershipType;
    private String ownershipTypeName;
    private String khataNo;
    private Long mainOwnerNumber;
    private Long ownerNumber;
    private String ownerName;
    private String identifierNameRawII;
    private String ownerExtent;
    private String totalPlotArea;
}