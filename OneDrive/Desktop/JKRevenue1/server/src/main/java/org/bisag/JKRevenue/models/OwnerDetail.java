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

@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@AllArgsConstructor
@NoArgsConstructor
@Table(name="owner_detail")
public class OwnerDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "khewat_id", nullable = false)
    private String khewatId;

    @Column(name = "district_id")
    private Long districtId;

    @Column(name = "tehsil_id")
    private Long tehsilId;

    @Column(name = "village_id")
    private Long villageId;

    @Column(name = "owner_name")
    private String ownerName;

    @Column(name = "relation")
    private String relation;

    @Column(name = "other_relation")
    private String otherRelation;

    @Column(name = "parentage")
    private String parentage;

    @Column(name = "caste_id")
    private Long casteId;

    @Column(name = "address")
    private String address;

    @Column(name = "area_kanal", precision = 10, scale = 0)
    private BigDecimal areaKanal;

    @Column(name = "area_marla", precision = 2, scale = 0)
    private BigDecimal areaMarla;

    @Column(name = "marabba_foot", precision = 3, scale = 0)
    private BigDecimal marabbaFoot;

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
