package org.bisag.JKRevenue.models;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "land_parcel_detail")
@Data
public class LandParcelDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_mapping_id")
    private Long ownerMappingId;

    @Column(name = "cultivator_mapping_id")
    private Long cultivatorMappingId;

    private BigDecimal areaKanal;
    private BigDecimal areaMarla;
    private BigDecimal marabbaFoot;

    private String share;

    @Column(name = "land_type")
    private Long landType;

    @Column(name = "land_subtype")
    private Long landSubType;
}