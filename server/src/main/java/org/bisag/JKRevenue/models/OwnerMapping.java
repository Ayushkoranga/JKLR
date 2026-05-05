package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
    name = "owner_mapping",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "ux_owner_mapping",
            columnNames = {"owner_id", "village_id", "khewat_id"}
        )
    }
)
@Data
public class OwnerMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "tehsil_id")
    private Long tehsilId;

    @Column(name = "village_id", nullable = false)
    private Long villageId;

    @Column(name = "khewat_id", nullable = false)
    private String khewatId;
}