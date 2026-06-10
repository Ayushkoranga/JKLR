package org.bisag.JKRevenue.models.jamabandi;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "jk_qaom")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JKQaom {

    @Id
    private String qaomId;
    @Column(name = "qaom_name_e")
    private String qaomNameE;
    @Column(name = "qaom_name_u")
    private String qaomNameU;
    @Column(name = "qaom_name_h")
    private String qaomNameH;
    @Column(name = "mut_online")
    private Short mutOnline;
    @Column(name = "show_in_report")
    private Short showInReport;
    private Short qaomSeq;
    
}
