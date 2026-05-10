package org.bisag.JKRevenue.models;


import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
    name = "khata_quantum",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "ux_khata_quantum",
            columnNames = {
                "owner_cultivator_id",
                "village_id",
                "khewat_id",
                "khata_id"
            }
        )
    }
)
@Data
public class KhataQuantum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_cultivator_id", nullable = false)
    private Long ownerCultivatorId;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "tehsil_id")
    private Long tehsilId;

    @Column(name = "village_id", nullable = false)
    private Long villageId;

    @Column(name = "khewat_id", nullable = false)
    private String khewatId;

    @Column(name = "khata_id", nullable = false)
    private String khataId;

    private String share;

    private BigDecimal areaKanal;

    private BigDecimal areaMarla;

    private BigDecimal marabbaFoot;

    @Column(name = "land_type")
    private Long landType;

    @Column(name = "land_subtype")
    private Long landSubType;
}