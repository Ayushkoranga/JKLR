package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KhasraDto {

    private String khasraNo;
    private String oldKhasraNo;
    private String khetName;
    private BigDecimal areaKanal;
    private BigDecimal areaMarla;
    private String qismZameen;
    private String irrigationSource;
    private String mutationNoList;
    private String mutationTypeList;
}
