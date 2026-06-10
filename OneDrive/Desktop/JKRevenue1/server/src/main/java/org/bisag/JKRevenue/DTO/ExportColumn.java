package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExportColumn {
    private String accessorKey;
    private String header;

    public ExportColumn(String accessorKey, String header) {
        this.accessorKey = accessorKey;
        this.header = header;
        this.columns = null;
    }

    private List<ExportColumn> columns;

}