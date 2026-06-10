package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;


public interface JamabandiHistoryDto {
    String getKhasraId();

    String getKhewat_no();

    String getOwner_str();

    String getKhata_no();

    String getKast_str();

    String getKhasra_no();

    BigDecimal getArea_kanal();

    BigDecimal getArea_marla();

    String getQism_zameen();

    String getMutation_no_list();

    String getMutation_type_list();

    String getStatus();

    String getRemark();

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")

    Date getUpdatedDate();

    String getName();

    String getPatti();

    String getvillage_status();
}
