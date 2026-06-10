package org.bisag.JKRevenue.models.mutation;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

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
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MutationCultivators {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "text")
    private String name;
    private String originalShare;
    private String editedShare;
    private boolean isEdited;
    private Long mutationId;
    @Column(name = "area_kanal", precision = 38, scale = 2)
    private BigDecimal areaKanal;
    @Column(name = "area_marla", precision = 38, scale = 4)
    private BigDecimal areaMarla;
    @Column(name = "area_sqft_marabba", precision = 38, scale = 0, columnDefinition = "NUMERIC(38,0) DEFAULT 0")
    private BigDecimal areaSqftMarabba = BigDecimal.ZERO;
    @Column(name = "suffix", columnDefinition = "text")
    private String suffix;

    @Column(name = "exclude_cultivator", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean excludeCultivator;
}
