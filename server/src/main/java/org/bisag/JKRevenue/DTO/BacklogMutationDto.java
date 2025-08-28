package org.bisag.JKRevenue.DTO;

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
    private String khataNo;
    private String khewatNo;
    private String khasraNo;
    private String mutationNo;
    private String mutationType;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    private Date mutationDate;
    private String remarks;
    private String ownerName;
    private Long areaKanal;
    private Long areaMarla;
    private String newKhasraNo;
    private String oldKhasraNo;
    private String patwariName;
    private String soilType;
}
