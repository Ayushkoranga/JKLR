package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;

import org.bisag.JKRevenue.common.GenerateId;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@GenerateId(prefix = "SR0000000", idField = "khKhataId", idDb = "kh_khata_id", table = "jm_khewat_khata", sequence = "jm_khewat_khata_seq")
@EntityListeners(org.bisag.JKRevenue.common.EntityIdListener.class)
@Table(name = "jm_khewat_khata")
@Builder
public class JmKhewatKhata {

    @Id
    @Column(name = "kh_khata_id", length = 15, nullable = false, unique = true)
    private String khKhataId;

    @Column(name = "khewat_id", length = 15)
    private String khewatId;

    @Column(name = "khata_no", length = 3000)
    private String khataNo;

    @Column(name = "old_khata_no", length = 3000)
    private String oldKhataNo;

    @Column(name = "min_khata", length = 1)
    private String minKhata;

    @Column(name = "laggan_mall")
    private BigDecimal lagganMall;

    @Column(name = "laggan_siva")
    private BigDecimal lagganSiva;

    @Column(name = "laggan_remarks", length = 1000)
    private String lagganRemarks;

    @Column(name = "khata_remarks", columnDefinition = "text")
    private String khataRemarks;

    @Column(name = "kast_str", columnDefinition = "text")
    private String kastStr;

    @Column(name = "create_by", length = 10)
    private String createBy;

    @CreationTimestamp
    @Column(name = "create_date")
    private Timestamp createDate;

    @Column(name = "update_by", length = 10)
    private String updateBy;

    @UpdateTimestamp
    @Column(name = "update_date")
    private Timestamp updateDate;

    @Column(name = "khewat_period", length = 9)
    private String khewatPeriod;

    @Column(name = "village_id")
    private BigDecimal villageId;

    @Column(name = "sft_delete")
    private Short sftDelete = 1;

}
