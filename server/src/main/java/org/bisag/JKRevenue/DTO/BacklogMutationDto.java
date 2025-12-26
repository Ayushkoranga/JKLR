package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;
import java.sql.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BacklogMutationDto {

    private Long id;
    private Long districtID;
    private String districtName;
    private Long tehsilID;
    private String tehsilName;
    private Long villageID;
    private String villageName;
    private String oldKhewatNo;
    private String oldKhataNo;
    private String newKhataNo;
    private String oldKhasraNo;
    private String newKhasraNo;
    private String mutationNo;
    private String mutationType;
    // private String mutTypeId;
    // private String soilTypeId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    private Date mutationDate;
    private String remarks;
    private String ownerName;
    private String patwariName;
    private String soilType;
    private String areaKanal;
    private String areaMarla;
    private String areaSqftMarabba;
    private String status;
    private String officerRemark;
    private String mutationNature;
    private String updateString;
    private String kastSelectedStr;
    private String ownerSelectedStr;
    private String oldKhewatId;
    private String newKhewatNo;
    private String newKhewatId;
    private String oldKhataId;
    private String newKhataId;
    private String oldKhasraId;
    private String newKhasraId;
    private BigDecimal oldKhasraAreaKanal;
    private BigDecimal oldKhasraAreaMarla;
    private BigDecimal sumAreaMarla;
    private BigDecimal sumAreaKanal;
    private boolean isAreaExceed;

}
