package org.bisag.JKRevenue.models.jamabandi;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class KhasraDetailDashboard {

    @Id
    private String khasraId;

    private String khewatId;

    private String khKhataId;

    private String status;

    private LocalDateTime updateDate;

    private BigDecimal distId;

    private String distNameE;

    private BigDecimal tehId;

    private String tehNameE;

    private BigDecimal villId;

    private String villNameE;

    private BigDecimal masterErrorId;

    private BigDecimal subErrorId;
}