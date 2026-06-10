package org.bisag.JKRevenue.models.jamabandi;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.bisag.JKRevenue.common.GenerateId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@GenerateId(prefix = "DI0000000", idField = "khewatId", idDb = "khewat_id", table = "jm_khewat_detail", sequence = "jm_khewat_detail_seq")
@EntityListeners(org.bisag.JKRevenue.common.EntityIdListener.class)
@Table(name = "jm_khewat_detail")
public class JmKhewatDetail {

    @Id
    @Column(name = "khewat_id", length = 15, nullable = false)
    private String khewatId;

    @Column(name = "khewat_no", length = 50)
    private String khewatNo;

    @Column(name = "old_khewat_no", length = 50)
    private String oldKhewatNo;

    @Column(name = "khewat_period", length = 9)
    private String khewatPeriod;

    @Column(name = "taraf_patti_nm", length = 100)
    private String tarafPattiNm;

    @Column(name = "village_id")
    private BigDecimal villageId;

    @Column(name = "rev_cess_mall")
    private BigDecimal revCessMall;

    @Column(name = "rev_cess_siva")
    private BigDecimal revCessSiva;

    @Column(name = "surcharge")
    private BigDecimal surcharge;

    @Column(name = "arazi")
    private BigDecimal arazi;

    @Column(name = "telsia")
    private BigDecimal telsia;

    @Column(name = "owner_str", columnDefinition = "text")
    private String ownerStr;

    @Column(name = "laggan_remark", length = 1000)
    private String lagganRemark;

    @Column(name = "khewat_remark", columnDefinition = "text")
    private String khewatRemark;

    @Column(name = "create_date")
    private LocalDateTime createDate;

    @Column(name = "create_by", length = 10)
    private String createBy;

    @Column(name = "update_date")
    private LocalDateTime updateDate;

    @Column(name = "update_by", length = 10)
    private String updateBy;

    @Column(name = "owenr_extra_info", length = 2000)
    private String owenrExtraInfo;

    @Column(name = "area_kanal", precision = 38, scale = 0)
    private BigDecimal areaKanal;

    @Column(name = "area_marla", precision = 38, scale = 0)
    private BigDecimal areaMarla;

    @Column(name = "area_sqft", precision = 38, scale = 0)
    private BigDecimal areaSqft;

    @Column(name = "isshamlat", precision = 38, scale = 0)
    private BigDecimal isshamlat;

    private String status;

    @Column(name = "sft_delete")
    private Short sftDelete = 1;

}
