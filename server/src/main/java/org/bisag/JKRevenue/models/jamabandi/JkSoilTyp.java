package org.bisag.JKRevenue.models.jamabandi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "jk_soil_typ")
public class JkSoilTyp {

    @Id
    @Column(name = "soil_id", length = 15, nullable = false)
    private String soilId;

    @Column(name = "soil_name_e", length = 100)
    private String soilNameE;

    @Column(name = "soil_name_u", length = 100)
    private String soilNameU;

    @Column(name = "soil_name_h", length = 100)
    private String soilNameH;

    @Column(name = "is_cultivable", length = 1)
    private String isCultivable = "F";

    @Column(name = "irrigable")
    private Short irrigable;

  
}
