package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class CreateKhasraRequest {
    
    private String khataId;          // Required - parent khata reference
    private String khewatId;         // Required - parent khewat reference (sometimes stored for faster queries)
    private BigDecimal villageId;    // Required
    
    private String khasraNo;         // Required - khasra number (can contain / like 123/4)
    private String khasraRemark;     // Optional
    
    // Area fields - adjust types if your entity uses different precision
    private BigDecimal areaKanal;    // Optional
    private BigDecimal areaMarla;    // Optional
    private BigDecimal areaSqft;     // Optional
    
     
}