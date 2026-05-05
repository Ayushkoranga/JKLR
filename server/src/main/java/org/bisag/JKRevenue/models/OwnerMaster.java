package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "owner_master")
@Data
public class OwnerMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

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