package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

import org.bisag.JKRevenue.common.GenerateId;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Builder
@GenerateId(prefix = "DI000000", idField = "khasraId", idDb = "khasra_id", table = "jm_khasra_detail" , sequence = "jm_khasra_detail_seq")
@EntityListeners(org.bisag.JKRevenue.common.EntityIdListener.class)
@Table(name = "jm_khasra_detail")
public class JmKhasraDetail {

    @Id
    @Column(name = "khasra_id", nullable = false, length = 15, unique = true)
    private String khasraId;

    @Column(name = "khewat_id", length = 15)
    private String khewatId;

    @Column(name = "kh_khata_id", length = 15)
    private String khKhataId;

    @Column(name = "khasra_no", length = 3000)
    private String khasraNo;

    @Column(name = "old_khasra_no", length = 3000)
    private String oldKhasraNo;

    @Column(name = "khet_name", length = 100)
    private String khetName;

    @Column(name = "area_kanal", precision = 38, scale = 0)
    private BigDecimal areaKanal;

    @Column(name = "area_marla", precision = 38, scale = 4)
    private BigDecimal areaMarla;

    // Stored as char(1) in Postgres, mapped to String in Java
    @Column(name = "min_khasra", length = 1)
    private String minKhasra;

    @CreationTimestamp
    @Column(name = "create_date", columnDefinition = "TIMESTAMP WITHOUT TIME ZONE")
    private Date createDate;

    @Column(name = "create_by", length = 10)
    private String createBy;

    @UpdateTimestamp
    @Column(name = "update_date", columnDefinition = "TIMESTAMP WITHOUT TIME ZONE")
    private Date updateDate;

    @Column(name = "update_by", length = 10)
    private String updateBy;

    @Column(name = "khewat_period", length = 9)
    private String khewatPeriod;

    @Column(name = "village_id", precision = 38, scale = 0)
    private BigDecimal villageId;

    private String status;

    @Column(name = "khasra_remark", columnDefinition = "text")
    private String khasraRemark;

    @Column(name = "area_sqft_marabba", precision = 38, scale = 0, columnDefinition = "NUMERIC(38,0) DEFAULT 0")
    private BigDecimal areaSqftMarabba = BigDecimal.ZERO;

    @Column(nullable = true)
    private boolean isAreaExceed;

    private Long masterErrorId;
    private Long subErrorId;
    
    @Column(length = 200)
    private String errorDescription; 

    @Column(name = "sft_delete")
    private Short sftDelete = 1;

    @Column(name = "farm_id", length = 14)
    private String farmId;

    @Column(name = "land_type")
    private String landType;

    @Column(name = "ownership_type")
    private Integer ownershipType;

    @Column(name = "acquisition_type")
    private Integer acquisitionType;

    @Column(name = "modification_status", length = 20)
    private String modificationStatus;

    @Column(name = "modification_created_by")
    private String modificationCreatedBy;
}
