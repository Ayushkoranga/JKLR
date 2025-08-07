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
@Table(name = "jk_irrigation_typ")
public class JKIrrigationTyp {

    @Id
    @Column(name = "irr_id", length = 15, nullable = false)
    private String irrId;

    @Column(name = "irr_name_e", length = 100)
    private String irrNameE;

    @Column(name = "irr_name_u", length = 100)
    private String irrNameU;

    @Column(name = "irr_name_h", length = 100)
    private String irrNameH;

}