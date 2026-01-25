package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

public interface JamabandiSummaryDto {

   String getId();
    String getKhewat_no();
    String getOld_khewat_no();
    String getTaraf_patti_nm();
    String getOwner_str();
    String getKhata_no();
    String getOld_khata_no();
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
    String getHistory_khasra_no();
    String getHistory_khata_no();
    String getHistory_khewat_no();
    String getHistory_area_kanal();
    String getHistory_area_marla();
    String getHistory_mutation_type_list();
    String getHistory_mutation_no_list();
    String getSoilJson();
    String getMutJson();
    String getKhewat_remark();
    String getKhata_remark();
    String getKhasra_remark();
    String getKhewat_status();
    String getAction_list();
    Long getMaster_error_id();
    Long getSub_error_id();
    String getError_description();

    BigDecimal getLaggan_mall();
    BigDecimal getLaggan_siva();
    BigDecimal getArea_sqft_marabba();
    BigDecimal getMarabbaFoot();



   // private String soil_typ_id;

}
