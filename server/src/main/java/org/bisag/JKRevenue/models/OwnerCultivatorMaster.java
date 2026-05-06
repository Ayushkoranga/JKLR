package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
    name = "owner_cultivator_master",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "ux_owner_cultivator",
            columnNames = {
                "name",
                "relation",
                "other_relation",
                "parentage",
                "caste_id",
                "address"
            }
        )
    }
)
@Data
public class OwnerCultivatorMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String relation;

    @Column(name = "other_relation")
    private String otherRelation;

    @Column(nullable = false)
    private String parentage;

    @Column(name = "caste_id", nullable = false)
    private Long casteId;

    @Column(nullable = false)
    private String address;
}