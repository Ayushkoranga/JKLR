package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class CreateKhewatRequest {

    private String khewatNo; 
    private String oldKhewatNo;                 
    private String khewatPeriod;      
    private String tarafPattiNm;      
    private BigDecimal villageId;  
    private String ownerStr; 
    private String createBy;       
    private String khewatRemark;  

    //private BigDecimal revCessMall;   
   // private BigDecimal revCessSiva;    
   // private BigDecimal surcharge;     
   // private BigDecimal arazi;        
   // private BigDecimal telsia;         
    //private String lagganRemark;
   // private String owenrExtraInfo;   
   // private BigDecimal areaKanal;      
    //private BigDecimal areaMarla;     
   // private BigDecimal areaSqft;    
   // private BigDecimal isshamlat;    
   // private String status;           
}