package org.bisag.JKRevenue.models;


import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.Data;


@Entity
@Table(
    name = "khewat_quantum",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "ux_khewat_quantum",
            columnNames = {
                "owner_cultivator_id",
                "village_id",
                "khewat_id"
            }
        )
    }
)
@Data
public class KhewatQuantum {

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

    private BigDecimal areaKanal;

    private BigDecimal areaMarla;

    private BigDecimal marabbaFoot;

    @Column(name = "land_type")
    private Long landType;

    @Column(name = "land_subtype")
    private Long landSubType;
}
