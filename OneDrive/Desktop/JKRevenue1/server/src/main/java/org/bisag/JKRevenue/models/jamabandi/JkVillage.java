package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "jk_village")
public class JkVillage {

    @Id
    @Column(name = "vill_id", nullable = false)
    private Long villId;

    @Column(name = "hal_id")
    private BigDecimal halId;

    @Column(name = "gq_id")
    private BigDecimal gqId;

    @Column(name = "nib_id")
    private BigDecimal nibId;

    @Column(name = "teh_id")
    private BigDecimal tehId;

    @Column(name = "dist_id")
    private BigDecimal distId;

    @Column(name = "nv_code", length = 5)
    private String nvCode;

    @Column(name = "hadbast_no")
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

    private String status; 

}
