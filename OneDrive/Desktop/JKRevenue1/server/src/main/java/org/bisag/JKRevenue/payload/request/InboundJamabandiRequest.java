package org.bisag.JKRevenue.payload.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class InboundJamabandiRequest {

    private String kastStr;

    private String khewatRemark;

    private BigDecimal lagganMall;

    private BigDecimal lagganSiva;

    @NotBlank
    @Size(max = 15)
    private String khasraId;

    private String khataRemarks;

    @Size(max = 3000)
    private String khasraNo;

    @Size(max = 3000)
    private String oldKhasraNo;

    @Valid
    @NotEmpty
    private List<InBoundSoilRequest> soilObj;

    @Size(max = 15)
    private String irrTypId;

    @Size(max = 100)
    private String irrNameE;

    @Size(max = 100)
    private String soilNameE;

    private String ownerStr;

    @Size(max = 50)
    private String khewatNo;

    @Size(max = 50)
    private String oldKhewatNo;

    @Size(max = 3000)
    private String khataNo;

    @Size(max = 3000)
    private String oldKhataNo;

    @Size(max = 100)
    private String tarafPattiNm;

    @Size(max = 200)
    private String mutNo;

    private String khasraRemark;

    @Size(max = 100)
    private String mutTypeE;
}