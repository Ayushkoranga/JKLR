package org.bisag.JKRevenue.DTO;
import java.util.List;

public class JamabandiExportRow {
    // private String rowType;
    // private String khewatNo;
    // private String khataNo;
    // private String khasraNo;
    // private String label;
    // private List<SoilAreaDto> soilDetails;
    // private int totalKanal;
    // private int totalMarla;
    // private String ownerStr;
    // private String kastStr;
    // private String tarafPattiNm;

    public static List<ExportColumn> excelColumns() {
        return List.of(
            new ExportColumn("khewat_no", "Khewat No"),
            new ExportColumn("old_khewat_no", "Old Khewat No"),
            new ExportColumn("khata_no", "Khata No"),
            new ExportColumn("old_khata_no", "Old Khata No"),
            new ExportColumn("khasra_no", "Khasra No"),
            new ExportColumn("old_khasra_no", "Old Khasra No"),

            new ExportColumn("status", "Status"),

            new ExportColumn("owner_str", "Owner Name"),
            new ExportColumn("kast_str", "Cultivator Name"),
            new ExportColumn("taraf_patti_nm", "Taraf / Patti"),

            new ExportColumn("irrigation_source", "Irrigation Source"),
            new ExportColumn("mutation_type_list", "Mutation Type"),
            new ExportColumn("mutation_no_list", "Mutation No"),

            new ExportColumn("qism_zameen", "Qism Zameen"),
            new ExportColumn("area_kanal", "Kanal"),
            new ExportColumn("area_marla", "Marla"),

            new ExportColumn("khasra_remark", "Khasra Remark"),
            new ExportColumn("khata_remark", "Khata Remark"),
            new ExportColumn("khewat_remark", "Khewat Remark")

            // new ExportColumn("maker", "Data Entered By"),
            // new ExportColumn("checker", "Data Verified By"),
            // new ExportColumn("approver", "Data Approved By")

           // new ExportColumn("row_type", "Row Type")
        );
    }
}
