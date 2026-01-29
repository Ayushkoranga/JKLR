package org.bisag.JKRevenue.models.mutation;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewOwners {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String relation;
    private String parentAge;
    private String address;
    private String share;
    private String otherRelation;
    private Long mutationId;
    private String qaomId;
    @Column(name = "area_kanal", precision = 38, scale = 2)
    private BigDecimal areaKanal;
    @Column(name = "area_marla", precision = 38, scale = 4)
    private BigDecimal areaMarla;
    @Column(name = "area_sqft_marabba", precision = 38, scale = 0, columnDefinition = "NUMERIC(38,0) DEFAULT 0")
    private BigDecimal areaSqftMarabba = BigDecimal.ZERO;
}
