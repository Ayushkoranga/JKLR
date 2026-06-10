package org.bisag.JKRevenue.models.jamabandi;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import org.bisag.JKRevenue.models.User;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.JsonNode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JamabandiHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String khasraId;
    private String khewat_no;
    private String old_khewat_no;
    private String taraf_patti_nm;
    @Column(columnDefinition = "text")
    private String owner_str;

    @Column(length = 3000)
    private String khata_no;

    @Column(columnDefinition = "text")
    private String kast_str;

    @Column(length = 3000)
    private String khasra_no;
    @Column(length = 3000)
    private String old_khasra_no;
    private String khet_name;
    private BigDecimal area_kanal;
    private BigDecimal area_marla;

    @Column(length = 3000)
    private String qism_zameen;

    @Column(length = 3000)
    private String soil_typ_id_list;

    private String irrigation_source;

    @Column(length = 3000)
    private String irr_typ_id_list;

    @Column(length = 3000)
    private String mutation_no_list;

    @Column(length = 3000)
    private String mutation_type_list;
    private String khewatId;
    private String khataId;
    private String status;

    private String mutdtl_id;

    @Column(columnDefinition = "text")
    private String remark;
    private Long updatedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss", timezone = "Asia/Kolkata")
    private Date updatedDate;

    @Column(length = 3000)
    private String old_khata_no;

    @Column(columnDefinition = "text")
    private String soilJson;

    @Column(columnDefinition = "text")
    private String mutJson;

    @Column(length = 500)
    private String updatedByName;

    private Long masterErrorId;
    private Long subErrorId;

    @Column(length = 200)
    private String errorDescription;

    @Size(max = 50)
    private String updatedByEmail;

    @Size(max = 10)
    @Column(length = 10)
    private String updatedByMobile;

    @Column(name = "khasra_remark", columnDefinition = "text")
    private String khasraRemark;

    @Column(name = "khata_remarks", columnDefinition = "text")
    private String khataRemarks;

    @Column(name = "khewat_remark", columnDefinition = "text")
    private String khewatRemark;

    private BigDecimal lagganMall;
    private BigDecimal lagganSiva;

    @Column(name = "area_sqft_marabba")
    private BigDecimal areaSqftMarabba;

    private Long mutationId;
    private String submissionType;


     public void fromJson(JsonNode data,String status,String remark,User userData,String submissionType) {
        //  System.out.println("HISTORY fromJson INPUT: " + data);

        this.khasraId = getString(data, "id");
        this.khewat_no = getString(data, "khewat_no");
        this.old_khewat_no = getString(data, "old_khewat_no");
        this.taraf_patti_nm = getString(data, "taraf_patti_nm");
        this.owner_str = getString(data, "owner_str");
        this.khata_no = getString(data, "khata_no");
        this.kast_str = getString(data, "kast_str");
        this.khasra_no = getString(data, "khasra_no");
        this.old_khasra_no = getString(data, "old_khasra_no");
        this.khet_name = getString(data, "khet_name");
        this.area_kanal = getBigDecimal(data, "area_kanal");
        this.area_marla = getBigDecimal(data, "area_marla");
        this.qism_zameen = getString(data, "qism_zameen");
        this.soil_typ_id_list = getString(data, "soil_typ_id_list");
        this.irrigation_source = getString(data, "irrigation_source");
        this.irr_typ_id_list = getString(data, "irr_typ_id_list");
        this.mutation_no_list = getString(data, "mutation_no_list");
        this.mutation_type_list = getString(data, "mutation_type_list");
        this.khewatId = getString(data, "khewatId");
        this.khataId = getString(data, "khataId");
        this.status = status;
        this.remark = remark;
        this.mutdtl_id = getString(data, "mutdtl_id");
        this.old_khata_no = getString(data, "old_khata_no");
        this.soilJson = getString(data, "soilJson");
        this.mutJson = getString(data, "mutJson");
        this.updatedBy = userData.getId();
        this.updatedByName = userData.getName();
        this.updatedByEmail = userData.getEmail();
        this.updatedByMobile = userData.getMobile();
        this.masterErrorId = getLong(data, "master_error_id");
        this.subErrorId = getLong(data, "sub_error_id");
        this.errorDescription = getString(data, "error_description");
        this.khewatRemark = getString(data, "khewat_remark");
        this.khataRemarks = getString(data, "khata_remark");
        this.khasraRemark = getString(data, "khasra_remark");
        this.lagganMall = getBigDecimal(data, "laggan_mall");
        this.lagganSiva = getBigDecimal(data, "laggan_siva");
        this.areaSqftMarabba = getBigDecimal(data, "marabbaFoot");
        this.mutationId = getLong(data, "mutationId");
        this.submissionType = submissionType;

        String statusValue = status;
        if (statusValue != null && !statusValue.equalsIgnoreCase("JAMABANDI_SUBMITTED")) {
            this.updatedDate = Calendar.getInstance().getTime();
        }
    }

    private String getString(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asText() : null;
    }

    private Long getLong(JsonNode node, String field) {
        return node.hasNonNull(field) ? node.get(field).asLong() : 0L;
    }

    private BigDecimal getBigDecimal(JsonNode node, String field) {
        if (!node.hasNonNull(field)) {
            return BigDecimal.ZERO;
        }
        return node.get(field).decimalValue();
    }

    // private Long getLong(JsonNode node, String field) {
    // return node.hasNonNull(field) ? node.get(field).asLong() : null;
    // }
}
