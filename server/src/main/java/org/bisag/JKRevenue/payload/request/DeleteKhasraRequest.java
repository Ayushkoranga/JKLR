package org.bisag.JKRevenue.payload.request;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class DeleteKhasraRequest {
    private BigDecimal villageId;
    private String khewatId;
    private String khataId;
    private String khasraId;
}
