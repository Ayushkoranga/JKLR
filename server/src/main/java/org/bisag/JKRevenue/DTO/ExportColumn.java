package org.bisag.JKRevenue.DTO;

import java.util.List;

import lombok.Data;

@Data
public class ExportColumn {
    private String accessorKey;
    private String header;

    private List<ExportColumn> columns;

}