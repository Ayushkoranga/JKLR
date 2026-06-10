package org.bisag.JKRevenue.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@EntityListeners(AuditingEntityListener.class)
@Table(name ="cultivator_detail")
@AllArgsConstructor
@NoArgsConstructor
public class CultivatorDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "tehsil_id")
    private Long tehsilId;

    @Column(name = "village_id")
    private Long villageId;

    @Column(name = "khewat_id")
    private String khewatId;

    @Column(name = "khata_id")
    private String khataId;

    @Column(name = "name")
    private String name;

    @Column(name = "relation")
    private String relation;

    @Column(name = "other_relation")
    private String otherRelation;

    @Column(name = "parentage")
    private String parentage;

    @Column(name = "address")
    private String address;

    @Column(name = "area_kanal")
    private BigDecimal areaKanal;

    @Column(name = "area_marla")
    private BigDecimal areaMarla;

    @Column(name = "marabba_foot")
    private BigDecimal marabbaFoot;

    @Column(name = "share")
    private String share;

    @Column(name = "caste_id")
    private Long casteId;

    @Column(name = "land_type")
    private Long landType;

    @Column(name = "land_subtype")
    private Long landSubType;


    @CreatedDate
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedDate
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;

    @LastModifiedBy
    @Column(name = "updated_by")
    private String updatedBy;

}
