package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "jm_irrigation_detail")
public class JmIrrigationDetail {

    @Id
    @Column(name = "irri_id", length = 15, nullable = false)
    private String irriId;

    @Column(name = "khasra_id", length = 15)
    private String khasraId;

    @Column(name = "irr_typ_id", length = 15)
    private String irrTypId;

    @Column(name = "area_kanal")
    private BigDecimal areaKanal;

    @Column(name = "area_marla")
    private BigDecimal areaMarla;
 
}
