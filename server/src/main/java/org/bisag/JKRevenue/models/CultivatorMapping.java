package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
    name = "cultivator_mapping",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "ux_cultivator_mapping",
            columnNames = {"cultivator_id", "village_id", "khewat_id", "khata_id"}
        )
    }
)
@Data
public class CultivatorMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cultivator_id", nullable = false)
    private Long cultivatorId;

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
}