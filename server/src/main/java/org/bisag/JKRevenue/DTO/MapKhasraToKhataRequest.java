package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class MapKhasraToKhataRequest {
    private Long villageId;
    private String khewatId;
    private String khataId;
    private List<String> khasraIds;

}
