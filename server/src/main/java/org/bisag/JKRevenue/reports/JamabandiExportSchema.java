package org.bisag.JKRevenue.reports;

import java.util.List;
import java.util.Map;

public final class JamabandiExportSchema {

    public static final List<ExportColumn<Map<String, Object>>> COLUMNS = List.of(

        // ١٢ → Remarks
        new ExportColumn<>(
            "١٢", "Remarks", "",
            d -> str(d.get("khewat_remark"))
        ),

        // ١١ → Reference Mutation Type
        new ExportColumn<>(
            "١١", "Reference Mutation Type", "Type",
            d -> str(d.get("mutation_type_list"))
        ),
        new ExportColumn<>(
            "١١", "Reference Mutation Type", "Number",
            d -> str(d.get("mutation_no_list"))
        ),

        // ١٠ → Demand & Assets
        new ExportColumn<>(
            "١٠", "Demand & Assets", "",
            d -> ""
        ),

        // ٩ → Rent Paid By Tenant
        new ExportColumn<>(
            "٩", "Rent Paid By Tenant", "",
            d -> ""
        ),

        // ٨ → Area With Type
        new ExportColumn<>(
            "٨", "Area With Type", "Qism Zameen",
            d -> str(d.get("qism_zameen"))
        ),
        new ExportColumn<>(
            "٨", "Area With Type", "Marla",
            d -> str(d.get("area_marla"))
        ),
        new ExportColumn<>(
            "٨", "Area With Type", "Kanal",
            d -> str(d.get("area_kanal"))
        ),

        // ٧ → Khasra
        new ExportColumn<>(
            "٧", "Khasra No & Field Name", "New",
            d -> str(d.get("khasra_no"))
        ),
        new ExportColumn<>(
            "٧", "Khasra No & Field Name", "Old",
            d -> str(d.get("old_khasra_no"))
        ),

        // ٦ → Irrigation
        new ExportColumn<>(
            "٦", "Irrigation Source", "",
            d -> str(d.get("irrigation_source"))
        ),

        // ٥ → Cultivator
        new ExportColumn<>(
            "٥", "Cultivator Name", "",
            d -> str(d.get("kast_str"))
        ),

        // ٤ → Owner
        new ExportColumn<>(
            "٤", "Owner Name", "",
            d -> str(d.get("owner_str"))
        ),

        // ٣ → Patti
        new ExportColumn<>(
            "٣", "Name Of Patti With Name Numberdar", "",
            d -> str(d.get("taraf_patti_nm"))
        ),

        // ٢ → Khata
        new ExportColumn<>(
            "٢", "Khata No", "",
            d -> str(d.get("khata_no"))
        ),

        // ١ → Khewat
        new ExportColumn<>(
            "١", "Khewat No", "New",
            d -> str(d.get("khewat_no"))
        ),
        new ExportColumn<>(
            "١", "Khewat No", "Old",
            d -> str(d.get("old_khewat_no"))
        ),

        // Status
        new ExportColumn<>(
            "", "Status", "",
            d -> str(d.get("status"))
        )
    );

    private static String str(Object o) {
    
        return o == null ? "" : o.toString();
    }

    private JamabandiExportSchema() {}
}
