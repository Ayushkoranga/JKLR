package org.bisag.JKRevenue.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "jk_district")
public class DistrictMasters {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequence")
    @SequenceGenerator(name = "sequence", sequenceName = "jk_district_id_seq", allocationSize = 1)
    @Column(name = "dist_id", columnDefinition = "numeric")
    private Long distId;

    @Column(name = "dist_name_e", columnDefinition = "character varying(50)")
    private String distNameE;

    @Column(name = "dist_name_u", columnDefinition = "character varying(50)")
    private String distNameU;

    @Column(name = "dist_name_h", columnDefinition = "character varying(50)")
    private String distNameH;

    @Column(name = "division_name", columnDefinition = "character varying(50)")
    private String divisionName;

    @Column(name = "dist_code", columnDefinition = "character varying(255)")
    private String distCode;

    @Column(name = "division_id", columnDefinition = "numeric")
    private Long divisionId;
}
