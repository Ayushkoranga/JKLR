package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class MapKhataToKhewatRequest {

    private Long villageId;
    private String khewatId;
    private List<String> khataIds;

}
