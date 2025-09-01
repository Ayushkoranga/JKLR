package org.bisag.JKRevenue.DTO;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JamabandiSummaryDto {

    private String id;
    // Khewat Details
    private String khewat_no;
    private String old_khewat_no;
    private String taraf_patti_nm;
    private String owner_str;

    // Khata Details
    private String khata_no;
    private String kast_str;

    // Khasra Details
    private String khasra_no;
    private String old_khasra_no;
    private String khet_name;
    private BigDecimal area_kanal;
    private BigDecimal area_marla;

    // Soil Aggregation
    private String qism_zameen; // e.g., "Sandy, Clay"
    private String soil_typ_id_list; // e.g., "1,2,3"

    // Irrigation Aggregation
    private String irrigation_source; // e.g., "TubeWell, Canal"
    private String irr_typ_id_list; // e.g., "4,5"

    // Mutation Aggregation
    private String mutation_no_list; // e.g., "101,102"
    private String mutation_type_list; // e.g., "Sale, Gift"
    
    private String khewatId;
    private String khataId;
    private String status;

   // private String soil_typ_id;

}
