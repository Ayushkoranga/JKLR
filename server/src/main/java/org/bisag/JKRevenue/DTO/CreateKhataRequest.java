package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class CreateKhataRequest {
    private String khewatId;          
    private BigDecimal villageId;     
    private String khataNo;           
    private String khataRemarks;     
    private String kastStr;         
    private String oldKhataNo;   
    private BigDecimal lagganMall;
    private BigDecimal lagganSiva;  
}
