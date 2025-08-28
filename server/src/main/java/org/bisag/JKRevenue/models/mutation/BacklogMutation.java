package org.bisag.JKRevenue.models.mutation;

import jakarta.persistence.*;
import lombok.*;

import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jk_backlog_mutation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BacklogMutation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "khata_no", nullable = false)
    private String khataNo;

    @Column(name = "khewat_no", nullable = false)
    private String khewatNo;

    @Column(name = "khasra_no", nullable = false)
    private String khasraNo;

    @Column(name = "mutation_number", nullable = false)
    private String mutationNumber;

    @Column(name = "mutation_type", nullable = false)
    private String mutationType;

    @Column(name = "mutation_date", nullable = false)
    private LocalDate mutationDate;

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "area_kanal")
    private Long areaKanal;

    @Column(name = "area_marla")
    private Long areaMarla;

    @Column(name = "new_khasra_no")
    private String newKhasraNo;

    @Column(name = "old_khasra_no")
    private String oldKhasraNo;

    @Column(name = "patwari_name")
    private String patwariName;

    @Column(name = "soil_type")
    private String soilType;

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

    @Column(name = "updated_by_id")
    private Long updatedById;

    @UpdateTimestamp
    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;
}
