package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "jk_village")
public class VillageMaster{

    @Id
    @Column(name = "vill_id", nullable = false)
    private Long villId;

    @Column(name = "hal_id", precision = 38, scale = 2)
    private BigDecimal halId;

    @Column(name = "gq_id", precision = 38, scale = 2)
    private BigDecimal gqId;

    @Column(name = "nib_id", precision = 38, scale = 2)
    private BigDecimal nibId;

    @Column(name = "teh_id", precision = 38, scale = 2)
    private BigDecimal tehId;

    @Column(name = "dist_id", precision = 38, scale = 2)
    private BigDecimal distId;

    @Column(name = "nv_code", length = 5)
    private String nvCode;

    @Column(name = "hadbast_no", precision = 38, scale = 2)
    private BigDecimal hadbastNo;

    @Column(name = "vill_name_e", length = 100)
    private String villNameE;

    @Column(name = "vill_name_u", length = 100)
    private String villNameU;

    @Column(name = "vill_name_h", length = 100)
    private String villNameH;

    @Column(name = "vill_nm_hist", length = 1000)
    private String villNmHist;

    @Column(name = "vill_year", length = 9)
    private String villYear;

    @Column(name="status")
    private String status;
}