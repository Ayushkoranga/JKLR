package org.bisag.JKRevenue.reports;

import java.util.List;
import org.bisag.JKRevenue.DTO.ExportColumn;

public class JamabandiDashboardSchema {

    public static List<ExportColumn> columns() {

        return List.of(

            // =========================
            // ١٢ Remarks
            // =========================
            new ExportColumn(null, "١٢", List.of(
                new ExportColumn(null, "Remarks", List.of(
                    new ExportColumn("remarks", "Remarks", null)
                ))
            )),

            // =========================
            // ١١ Reference Mutation Type
            // =========================
            new ExportColumn(null, "١١", List.of(
                new ExportColumn(null, "Reference Mutation Type", List.of(
                    new ExportColumn("mutation_type_list", "Type", null),
                    new ExportColumn("mutation_no_list", "Number", null)
                ))
            )),

            // =========================
            // ١٠ Demand & Assets
            // =========================
            new ExportColumn(null, "١٠", List.of(
                new ExportColumn(null, "Demand & Assets", List.of(
                    new ExportColumn("demand_assets", "", null)
                ))
            )),

            // =========================
            // ٩ Rent Paid By Tenant
            // =========================
            new ExportColumn(null, "٩", List.of(
                new ExportColumn(null, "Rent Paid By Tenant", List.of(
                    new ExportColumn("rent_paid", "", null)
                ))
            )),

            // =========================
            // ٨ Area With Type
            // =========================
            new ExportColumn(null, "٨", List.of(
                new ExportColumn(null, "Area With Type", List.of(
                    new ExportColumn("qism_zameen", "Qism Zameen", null),
                    new ExportColumn("area_marla", "Marla", null),
                    new ExportColumn("area_kanal", "Kanal", null)
                ))
            )),

            // =========================
            // ٧ Khasra No. & Field Name
            // =========================
            new ExportColumn(null, "٧", List.of(
                new ExportColumn(null, "Khasra No. & Field Name", List.of(
                    new ExportColumn("khasra_no", "New", null),
                    new ExportColumn("old_khasra_no", "Old", null)
                ))
            )),

            // =========================
            // ٦ Irrigation Source
            // =========================
            new ExportColumn(null, "٦", List.of(
                new ExportColumn(null, "Irrigation Source", List.of(
                    new ExportColumn("irrigation_source", "", null)
                ))
            )),

            // =========================
            // ٥ Cultivator Name
            // =========================
            new ExportColumn(null, "٥", List.of(
                new ExportColumn(null, "Cultivator Name", List.of(
                    new ExportColumn("kast_str", "", null)
                ))
            )),

            // =========================
            // ٤ Owner Name
            // =========================
            new ExportColumn(null, "٤", List.of(
                new ExportColumn(null, "Owner Name", List.of(
                    new ExportColumn("owner_str", "", null)
                ))
            )),

            // =========================
            // ٣ Patti / Numberdar
            // =========================
            new ExportColumn(null, "٣", List.of(
                new ExportColumn(null, "Name Of Patti With Name Numberdar", List.of(
                    new ExportColumn("taraf_patti_nm", "", null)
                ))
            )),

            // =========================
            // ٢ Khata No
            // =========================
            new ExportColumn(null, "٢", List.of(
                new ExportColumn(null, "Khata No", List.of(
                    new ExportColumn("khata_no", "", null),
                    new ExportColumn("old_khata_no", "Old", null)
                ))
            )),

            // =========================
            // ١ Khewat No
            // =========================
            new ExportColumn(null, "١", List.of(
                new ExportColumn(null, "Khewat No", List.of(
                    new ExportColumn("khewat_no", "", null),
                    new ExportColumn("old_khewat_no", "Old", null)
                ))
            )),

            // =========================
            // Action Taken By
            // =========================
            new ExportColumn(null, " ", List.of(
                new ExportColumn(null, "Action Taken By", List.of(
                    new ExportColumn("maker", "Maker", null),
                    new ExportColumn("checker", "Checker", null),
                    new ExportColumn("approver", "Approver", null)
                ))
            ))
        );
    }
}
