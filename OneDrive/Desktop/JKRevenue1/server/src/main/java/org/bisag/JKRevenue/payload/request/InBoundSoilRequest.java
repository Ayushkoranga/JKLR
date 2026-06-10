package org.bisag.JKRevenue.payload.request;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InBoundSoilRequest {

    @NotBlank(message = "soilTypId is required")
    @Size(max = 100, message = "soilTypId can have maximum 100 characters")
    private String soilTypId;

    @NotNull(message = "areaKanal is required")
    @Digits(integer = 36, fraction = 2, message = "areaKanal can have maximum 2 decimal places")
    private BigDecimal areaKanal;

    @NotNull(message = "areaMarla is required")
    @Digits(integer = 34, fraction = 4, message = "areaMarla can have maximum 4 decimal places")
    private BigDecimal areaMarla;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Digits(integer = 38, fraction = 0)
    private BigDecimal areaSqft;

    public BigDecimal getAreaSqft() {
        BigDecimal kanal = areaKanal != null ? areaKanal : BigDecimal.ZERO;
        BigDecimal marla = areaMarla != null ? areaMarla : BigDecimal.ZERO;
        BigDecimal kanalSqft = kanal
                .multiply(BigDecimal.valueOf(20))
                .multiply(BigDecimal.valueOf(272));
        BigDecimal marlaSqft = marla
                .multiply(BigDecimal.valueOf(272));
        return kanalSqft.add(marlaSqft);
    }
}