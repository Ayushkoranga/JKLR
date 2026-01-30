package org.bisag.JKRevenue.models.mutation;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeductedSoilArea {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long soilId;

    @Column(length = 100)
    private String jmSoilDetailId;
    private String soilTypeId;
    private String soilTypeName;
    private BigDecimal areaKanal;
    @Column(name = "area_marla", precision = 38, scale = 4)
    private BigDecimal areaMarla;
    private BigDecimal villId;
    private Long mutationId;
    @Column(columnDefinition = "text")
    private String deductionFromOwner;

    @Column(columnDefinition = "text")
    private String afterDeductionFromOwner;

    @Column(precision = 38, scale = 0)
    private BigDecimal areaSqft = BigDecimal.ZERO;

    @Column(precision = 38, scale = 0, columnDefinition = "NUMERIC(38,0) DEFAULT 0")
    private BigDecimal areaSqftMarabba = BigDecimal.ZERO;
}
