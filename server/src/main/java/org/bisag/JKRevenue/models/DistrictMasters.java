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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long distId;

    @Column(name = "dist_name_e", columnDefinition = "character varying(50)")
    private String distNameE;

    @Column(name = "dist_name_u", columnDefinition = "character varying(50)")
    private String distNameU;

    @Column(name = "dist_name_h", columnDefinition = "character varying(50)")
    private String distNameH;

    @Column(columnDefinition = "character varying(50)")
    private String divisionName;

    private String distCode;

    private Long divisionId;
    @Column(name="is_locked")
    private boolean isLocked;

     @Column(name="locked_status")
    private Integer lockedStatus;
}
