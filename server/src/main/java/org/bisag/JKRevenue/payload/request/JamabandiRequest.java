package org.bisag.JKRevenue.payload.request;

import lombok.Data;

@Data
public class JamabandiRequest {
    // private String khewatId;
    // private String khataId;
    private String khasraId;

    private Long districtId;
    private Long tehsilId;
    private Long villageId;
    private String khasraNo;
}
