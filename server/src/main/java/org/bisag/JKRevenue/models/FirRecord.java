package org.bisag.JKRevenue.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fir_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FirRecord {

    @Id
    private Long id;

    @Column(name = "state")
    private String state;

    @Column(name = "district")
    private String district;

    @Column(name = "ps")
    private String ps;

    @Column(name = "fir_srno")
    private String firSrno;

    @Column(name = "reg_year")
    private String regYear;

    @Column(name = "reg_dt")
    private String regDt;

    @Column(name = "crime_act_section")
    private String crimeActSection;

    @Column(name = "crime_head")
    private String crimeHead;

    @Column(name = "fir_reg_num")
    private String firRegNum;

    @Column(name = "latitude")
    private String latitude;

    @Column(name = "longitude")
    private String longitude;

    @Column(name = "crime_act_section_eng")
    private String crimeActSectionEng;

    @Column(name = "crime_head_eng")
    private String crimeHeadEng;

    @Column(name = "is_english")
    private int isEnglish;
}
