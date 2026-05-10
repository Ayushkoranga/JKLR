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
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "jk_mutation")
public class JkMutation {

    @Id
    @Column(name = "mut_id", length = 10, nullable = false)
    private String mutId;

    @Column(name = "mut_type_e", length = 100)
    private String mutTypeE;

    @Column(name = "mut_type_u", length = 100)
    private String mutTypeU;

    @Column(name = "mut_type_h", length = 100)
    private String mutTypeH;

    @Column(name = "mut_sub_cat_code", length = 3)
    private String mutSubCatCode;

    @Column(name = "mut_desc", length = 200)
    private String mutDesc;

    @Column(name = "mut_online", nullable = false)
    private Short mutOnline = 0;

    @Column(name = "mut_cat_code", length = 3)
    private String mutCatCode;

    @Column(name = "mut_type_format", nullable = false, precision = 38, scale = 0)
    private BigDecimal mutTypeFormat = BigDecimal.ZERO;

    @Column(name = "mut_entry", nullable = false, precision = 38, scale = 0)
    private BigDecimal mutEntry = BigDecimal.ZERO;

    @Column(name = "mut_grp_name_e", length = 50)
    private String mutGrpNameE;

    @Column(name = "mut_grp_name_u", length = 50)
    private String mutGrpNameU;

    @Column(name = "mut_grp_name_h", length = 50)
    private String mutGrpNameH;

    @Column(name = "mut_seq")
    private Short mutSeq;

    @Column(name = "mut_type_code", precision = 38, scale = 0)
    private BigDecimal mutTypeCode;

    @Column(name = "seller")
    private String seller;

    @Column(name = "sellers")
    private String sellers;

    @Column(name = "buyer")
    private String buyer;

    @Column(name = "buyers")
    private String buyers;

    @Column(name = "acquisition_type", length = 50)
    private String acquisitionType;

}
