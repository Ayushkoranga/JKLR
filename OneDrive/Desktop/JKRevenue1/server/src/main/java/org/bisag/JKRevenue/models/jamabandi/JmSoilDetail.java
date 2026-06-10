package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

import org.bisag.JKRevenue.common.GenerateId;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@GenerateId(prefix = "DI000000", idField = "soilId", idDb = "soil_id", table = "jm_soil_detail" , sequence = "jm_soil_detail_seq")
@EntityListeners(org.bisag.JKRevenue.common.EntityIdListener.class)
@Table(name = "jm_soil_detail")
public class JmSoilDetail {

    @Id
    @Column(name = "soil_id", length = 15, nullable = false)
    private String soilId;

    @Column(name = "soil_typ_id", length = 100)
    private String soilTypId;

    @Column(name = "area_kanal", precision = 38, scale = 2)
    private BigDecimal areaKanal;

    @Column(name = "area_marla", precision = 38, scale = 4)
    private BigDecimal areaMarla;

    @Column(name = "vill_id")
    private BigDecimal villId;

    @Column(name = "khasra_id", length = 15)
    private String khasraId;

    @Column(name = "area_sqft", precision = 38, scale = 0)
    private BigDecimal areaSqft = BigDecimal.ZERO;

    @Column(name = "area_sqft_marabba", precision = 38, scale = 0, columnDefinition = "NUMERIC(38,0) DEFAULT 0")
    private BigDecimal areaSqftMarabba = BigDecimal.ZERO;

}
