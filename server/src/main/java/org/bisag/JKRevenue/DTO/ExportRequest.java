package org.bisag.JKRevenue.DTO;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class ExportRequest {
    private String reportKey;
    private List<ExportColumn> columns;
    private Map<String, Object> filters;
    private String format; // EXCEL | PDF
}
