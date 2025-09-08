package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

public interface JamabandiSummaryDto {

   String getId();
    String getKhewat_no();
    String getOld_khewat_no();
    String getTaraf_patti_nm();
    String getOwner_str();
    String getKhata_no();
    String getKast_str();
    String getKhasra_no();
    String getOld_khasra_no();
    String getKhet_name();
    BigDecimal getArea_kanal();
    BigDecimal getArea_marla();
    String getQism_zameen();
    String getSoil_typ_id_list();
    String getIrrigation_source();
    String getIrr_typ_id_list();
    String getMutation_no_list();
    String getMutation_type_list();
    String getKhewatId();
    String getKhataId();
    String getStatus();
    String getHistory_owner_str();
    String getHistory_kast_str();

   // private String soil_typ_id;

}
