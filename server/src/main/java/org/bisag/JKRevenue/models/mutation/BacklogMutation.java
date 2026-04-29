package org.bisag.JKRevenue.models.mutation;

import jakarta.persistence.*;
import lombok.*;

import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jm_backlog_mutation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacklogMutation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    // @Column(name = "mutation_id", nullable = false, length = 15, unique = true)
    // private Long mutationId;

    @Column(name = "old_khewat_no", nullable = false)
    private String oldKhewatNo;

    @Column(name = "old_khewat_id", nullable = false)
    private String oldKhewatId;

    @Column(name = "new_khewat_no")
    private String newKhewatNo;

    @Column(name = "new_khewat_id")
    private String newKhewatId;

    @Column(name = "old_khata_no", nullable = false,length = 3000)
    private String oldKhataNo;

    @Column(name = "old_khata_id", nullable = false)
    private String oldKhataId;

    @Column(name = "new_khata_no",length = 3000)
    private String newKhataNo;

    @Column(name = "new_khata_id")
    private String newKhataId;

    @Column(name = "old_khasra_no", nullable = false,length = 3000)
    private String oldKhasraNo;

    @Column(name = "old_khasra_id", nullable = false)
    private String oldKhasraId;

    @Column(name = "new_khasra_no",length = 3000)
    private String newKhasraNo;

    @Column(name = "new_khasra_id")
    private String newKhasraId;

    @Column(name = "mutation_number", nullable = false)
    private String mutationNumber;

    @Column(name = "mutation_type", nullable = false)
    private String mutationType;

    @Column(name = "mutation_type_id", length = 10)
    private String mutationTypeId;

    @Column(name = "mutdtl_id", nullable = false, length = 20)
    private String mutDtlId;

    @Column(name = "mutation_date", nullable = false)
    private LocalDate mutationDate;

    @Column(name = "remarks",columnDefinition = "text")
    private String remarks;

    @Column(name = "officer_remark",columnDefinition = "text")
    private String officerRemarks;

    @Column(name = "updated_owner_str", nullable = false,columnDefinition = "text")
    private String updatedOwnerStr;

    @Column(name = "old_khasra_area_kanal", precision = 38, scale = 0)
    private BigDecimal oldKhasraAreaKanal;

    @Column(name = "old_khasra_area_marla", precision = 38, scale = 2)
    private BigDecimal oldKhasraAareaMarla;

    @Column(name = "old_khasra_area_sqft", precision = 38, scale = 0)
    private BigDecimal oldKhasraAareaSqft;

    @Column(name = "area_sqft_marabba", precision = 38, scale = 0, columnDefinition = "NUMERIC(38,0) DEFAULT 0")
    private BigDecimal areaSqftMarabba = BigDecimal.ZERO;

    @Column(name = "patwari_name")
    private String patwariName;

    @Column(name = "soil_type")
    private String soilType;

    @Column(name = "soil_id", nullable = false, length = 20)
    private String soilId;

    @Column(name = "district_id", nullable = false)
    private Long districtId;

    @Column(name = "tehsil_id", nullable = false)
    private Long tehsilId;

    @Column(name = "village_id", nullable = false)
    private Long villageId;

    @CreationTimestamp
    @Column(name = "entry_datetime", nullable = false, updatable = false)
    private LocalDateTime entryDatetime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MutationStatus status;

    @Column(name = "created_by_id")
    private Long createdById;

    @Column(name = "updated_by_id")
    private Long updatedById;

    @CreationTimestamp
    @Column(name = "created_on", nullable = false, updatable = false)
    private LocalDateTime createdOn;

    @UpdateTimestamp
    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    // @CreationTimestamp
    // @Column(name = "date_of_mutation", nullable = false, updatable = false)
    // private LocalDateTime dateOfMutation;

    @Column(name = "owner_selected_str", nullable = false,length = 3000)
    private String ownerSelectedStr;

     @Column(name = "kast_selected_str", nullable = false,length = 3000)
    private String kastSelectedStr;

    @Column(name = "updated_kast_str", nullable = false ,columnDefinition = "text")
    private String updatedKastStr;

    @Column(name = "mutation_nature",length = 100)
    private String mutationNature;

    @Column(name = "new_owners",columnDefinition = "text")
    private String newOwners;

    @Column(name = "update_string",length = 100)
    private String updateString;

    @Column(name = "is_area_exceed")
    private boolean isAreaExceed;


    @PrePersist
    @PreUpdate
    public void setDefaultValues() {
        if (oldKhewatNo == null || oldKhewatNo.trim().isEmpty()) oldKhewatNo = "NA";
        if (oldKhewatId == null || oldKhewatId.trim().isEmpty()) oldKhewatId = "NA";
        if (newKhewatNo == null || newKhewatNo.trim().isEmpty()) newKhewatNo = "NA";
        if (newKhewatId == null || newKhewatId.trim().isEmpty()) newKhewatId = "NA";
        if (oldKhataNo == null || oldKhataNo.trim().isEmpty()) oldKhataNo = "NA";
        if (oldKhataId == null || oldKhataId.trim().isEmpty()) oldKhataId = "NA";
        if (newKhataNo == null || newKhataNo.trim().isEmpty()) newKhataNo = "NA";
        if (newKhataId == null || newKhataId.trim().isEmpty()) newKhataId = "NA";
        if (oldKhasraNo == null || oldKhasraNo.trim().isEmpty()) oldKhasraNo = "NA";
        if (oldKhasraId == null || oldKhasraId.trim().isEmpty()) oldKhasraId = "NA";
        if (newKhasraNo == null || newKhasraNo.trim().isEmpty()) newKhasraNo = "NA";
        if (newKhasraId == null || newKhasraId.trim().isEmpty()) newKhasraId = "NA";
        if (mutationNumber == null || mutationNumber.trim().isEmpty()) mutationNumber = "NA";
        if (mutationType == null || mutationType.trim().isEmpty()) mutationType = "NA";
        if (mutDtlId == null || mutDtlId.trim().isEmpty()) mutDtlId = "NA";
        if (remarks == null || remarks.trim().isEmpty()) remarks = "NA";
        if (updatedOwnerStr == null || updatedOwnerStr.trim().isEmpty()) updatedOwnerStr = "NA";
        if (updatedKastStr == null || updatedKastStr.trim().isEmpty()) updatedKastStr = "NA";
        if (patwariName == null || patwariName.trim().isEmpty()) patwariName = "NA";
        if (soilType == null || soilType.trim().isEmpty()) soilType = "NA";
        if (soilId == null || soilId.trim().isEmpty()) soilId = "NA"; // ✅ Add this line
        if (ownerSelectedStr == null || ownerSelectedStr.trim().isEmpty()) ownerSelectedStr = "NA";
        if (kastSelectedStr == null || kastSelectedStr.trim().isEmpty()) kastSelectedStr = "NA";
        if (mutationNature == null || mutationNature.trim().isEmpty()) mutationNature = "NA";
        if (newOwners == null || newOwners.trim().isEmpty()) newOwners = "NA";
    }
    

}
