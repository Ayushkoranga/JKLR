package org.bisag.JKRevenue.services;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFRichTextString;
import org.bisag.JKRevenue.DTO.ExportColumn;
import org.bisag.JKRevenue.DTO.ExportRequest;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.reports.JamabandiDashboardSchema;
import org.bisag.JKRevenue.repository.KhasraDetailDashboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class ExportService {

    @Autowired
    KhasraDetailDashboardRepository khasraDetailDashboardRepository;

    @Autowired
    ExportPdfService exportPdfService;

    public void export(JsonNode json, List<Map<String, Object>> data, HttpServletResponse response) throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();

        ExportRequest exportRequest = objectMapper.treeToValue(json, ExportRequest.class);
        if ("EXCEL".equals(exportRequest.getFormat())) {
            response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );
            response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"" + exportRequest.getReportKey() + ".xlsx\""
            );

            if ("JAMABANDI".equals(exportRequest.getReportKey())) {
                exportExcelJamabandi(exportRequest, data, response.getOutputStream());
            } else {
                exportExcel(exportRequest, data, response.getOutputStream());
            }
            return;
        } else {
            response.setContentType("application/pdf");
            response.setHeader(
                "Content-Disposition",
                "attachment; filename=" + exportRequest.getReportKey() + ".pdf"
            );
            if ("JAMABANDI".equals(exportRequest.getReportKey())) {
                exportPdfService.exportPdfWithGroupedHeaders(exportRequest, data, response.getOutputStream());
            } else {
                exportPdf(exportRequest, data, response.getOutputStream());
            }
        }
    }

    public void exportExcel(ExportRequest req,
            List<Map<String, Object>> data,
            OutputStream os) throws Exception {

        List<ExportColumn> columns;
        if ("JAMABANDI".equals(req.getReportKey())) {
            columns = JamabandiDashboardSchema.columns(); // backend schema
        } else {
            columns = req.getColumns();
        }
        List<ExportColumn> flatColumns = flattenColumns(columns);

        SXSSFWorkbook wb = new SXSSFWorkbook(100);
        Sheet sheet = wb.createSheet("Report");

        // Header rows
        Row parentRow = sheet.createRow(0);
        Row childRow = sheet.createRow(1);

        int colIndex = 0;

        for (ExportColumn col : columns) {
            int span = countLeafColumns(col);
            // Parent header
            parentRow.createCell(colIndex).setCellValue(col.getHeader());

            if (span > 1) {
                sheet.addMergedRegion(
                        new CellRangeAddress(0, 0, colIndex, colIndex + span - 1));
            }

            // Child headers
            if (col.getColumns() != null && !col.getColumns().isEmpty()) {
                for (ExportColumn child : col.getColumns()) {
                    childRow.createCell(colIndex++)
                            .setCellValue(child.getHeader());
                }
            } else {
                // Single column → merge vertically
                sheet.addMergedRegion(
                        new CellRangeAddress(0, 1, colIndex, colIndex));
                colIndex++;
            }
        }

        // Data rows start after headers
        int rowIdx = 2;
        for (Map<String, Object> rowData : data) {
            Row row = sheet.createRow(rowIdx++);
            int cellIdx = 0;
            for (ExportColumn col : flatColumns) {
                Object val = rowData.get(col.getAccessorKey());
                row.createCell(cellIdx++)
                        .setCellValue(val == null ? "" : val.toString());
            }
        }

        wb.write(os);
        os.flush();
        wb.dispose();
        wb.close();
    }

    public void exportPdf(ExportRequest req,
            List<Map<String, Object>> data,
            OutputStream os) throws Exception {

        List<ExportColumn> columns = req.getColumns();
        List<ExportColumn> flatColumns = flattenColumns(columns);

        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, os);
        doc.open();

        PdfPTable table = new PdfPTable(flatColumns.size());
        table.setWidthPercentage(100);

      
        for (ExportColumn col : columns) {
            int span = countLeafColumns(col);

            PdfPCell cell = new PdfPCell(new Phrase(col.getHeader()));
            cell.setColspan(span);
            cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
            cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);

            table.addCell(cell);
        }

        for (ExportColumn col : columns) {
            if (col.getColumns() != null && !col.getColumns().isEmpty()) {
                for (ExportColumn child : col.getColumns()) {
                    PdfPCell cell = new PdfPCell(new Phrase(child.getHeader()));
                    cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
                    table.addCell(cell);
                }
            } else {
                // single column → empty child cell (already spanned)
                PdfPCell empty = new PdfPCell(new Phrase(""));
                table.addCell(empty);
            }
        }

        for (Map<String, Object> row : data) {
            for (ExportColumn col : flatColumns) {
                Object val = row.get(col.getAccessorKey());
                table.addCell(val == null ? "" : val.toString());
            }
        }

        doc.add(table);
        doc.close();
    }

    public List<ExportColumn> flattenColumns(List<ExportColumn> columns) {
        List<ExportColumn> flat = new ArrayList<>();
        for (ExportColumn col : columns) {
            if (col.getColumns() != null && !col.getColumns().isEmpty()) {
                flat.addAll(flattenColumns(col.getColumns()));
            } else {
                flat.add(col);
            }
        }
        return flat;
    }

    public int countLeafColumns(ExportColumn col) {
        if (col.getColumns() == null || col.getColumns().isEmpty()) {
            return 1;
        }
        int count = 0;
        for (ExportColumn c : col.getColumns()) {
            count += countLeafColumns(c);
        }
        return count;
    }

    public List<ExportColumn> flattenColumnsSafe(List<ExportColumn> columns) {
        List<ExportColumn> flat = new ArrayList<>();
        if (columns == null) return flat;

        for (ExportColumn col : columns) {
            if (col.getColumns() != null && !col.getColumns().isEmpty()) {
                flat.addAll(flattenColumnsSafe(col.getColumns()));
            } else {
                flat.add(col);
            }
        }
        return flat;
    }
 
    // public void exportExcelJamabandi(ExportRequest req, List<Map<String, Object>> data, OutputStream os ) throws Exception {
    //     List<ExportColumn> columns = JamabandiDashboardSchema.columns();
    //     List<ExportColumn> flatColumns = flattenColumnsSafe(columns);
    //     SXSSFWorkbook wb = new SXSSFWorkbook(100);
    //     Sheet sheet = wb.createSheet("Jamabandi");
    //     ((SXSSFSheet) sheet).trackAllColumnsForAutoSizing();

    //     sheet.setDisplayGridlines(false);
    //     sheet.setPrintGridlines(false);

    //     CellStyle headerStyle = wb.createCellStyle();
    //     Font headerFont = wb.createFont();
    //     headerFont.setBold(true);
    //     headerFont.setFontHeightInPoints((short) 11);
    //     headerStyle.setFont(headerFont);
    //     headerStyle.setAlignment(HorizontalAlignment.CENTER);
    //     headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
    //     headerStyle.setBorderTop(BorderStyle.THIN);
    //     headerStyle.setBorderBottom(BorderStyle.THIN);
    //     headerStyle.setBorderLeft(BorderStyle.THIN);
    //     headerStyle.setBorderRight(BorderStyle.THIN);
    //     headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
    //     headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

    //     // Slightly darker for top rows
    //     CellStyle headerTopStyle = wb.createCellStyle();
    //     headerTopStyle.cloneStyleFrom(headerStyle);
    //     headerTopStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());

    //     renderArabicHeaderRow(sheet, columns, headerTopStyle);
    //     renderExcelGroupTitleRow(sheet, columns, headerTopStyle);
    //     renderExcelLeafHeaderRow(sheet, columns, headerStyle);
    //     CellStyle normalStyle = wb.createCellStyle();
    //     normalStyle.setAlignment(HorizontalAlignment.LEFT);
    //     normalStyle.setVerticalAlignment(VerticalAlignment.CENTER);

    //     // KEEP vertical (column) borders
    //     normalStyle.setBorderLeft(BorderStyle.THIN);
    //     normalStyle.setBorderRight(BorderStyle.THIN);

    //     // REMOVE horizontal (row) borders
    //     normalStyle.setBorderTop(BorderStyle.NONE);
    //     normalStyle.setBorderBottom(BorderStyle.NONE);
    //     CellStyle totalStyle = wb.createCellStyle();
    //     totalStyle.setBorderTop(BorderStyle.THIN);
    //     totalStyle.setAlignment(HorizontalAlignment.RIGHT);
    //     int rowNum = 3;

    //     // Khasra total – Light Blue
    //     CellStyle khasraTotalStyle = wb.createCellStyle();
    //     khasraTotalStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
    //     khasraTotalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    //     khasraTotalStyle.setBorderTop(BorderStyle.THIN);
    //     khasraTotalStyle.setBorderBottom(BorderStyle.THIN);
    //     khasraTotalStyle.setAlignment(HorizontalAlignment.RIGHT);
    //     Font khasraFont = wb.createFont();
    //     khasraFont.setBold(true);
    //     khasraTotalStyle.setFont(khasraFont);

    //     // Khata total – Light Green
    //     CellStyle khataTotalStyle = wb.createCellStyle();
    //     khataTotalStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
    //     khataTotalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    //     khataTotalStyle.setBorderTop(BorderStyle.THIN);
    //     khataTotalStyle.setBorderBottom(BorderStyle.THIN);
    //     khataTotalStyle.setAlignment(HorizontalAlignment.RIGHT);
    //     Font khataFont = wb.createFont();
    //     khataFont.setBold(true);
    //     khataTotalStyle.setFont(khataFont);

    //     // Khewat total – Light Orange
    //     CellStyle khewatTotalStyle = wb.createCellStyle();
    //     khewatTotalStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
    //     khewatTotalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    //     khewatTotalStyle.setBorderTop(BorderStyle.MEDIUM);
    //     khewatTotalStyle.setBorderBottom(BorderStyle.MEDIUM);
    //     khewatTotalStyle.setAlignment(HorizontalAlignment.RIGHT);
    //     Font khewatFont = wb.createFont();
    //     khewatFont.setBold(true);
    //     khewatTotalStyle.setFont(khewatFont);

    //     for (Map<String, Object> row : data) {
    //         Row excelRow = sheet.createRow(rowNum++);
    //         int colIdx = 0;
    //         boolean isKhasraTotal = Boolean.TRUE.equals(row.get("isKhasraTotalRow"));
    //         boolean isKhataTotal = Boolean.TRUE.equals(row.get("isKhataTotalRow"));
    //         boolean isKhewatTotal = Boolean.TRUE.equals(row.get("isKhewatTotalRow"));
    //         for (ExportColumn col : flatColumns) {
    //             Cell cell = excelRow.createCell(colIdx++);
    //             Object value = row.get(col.getAccessorKey());
    //             cell.setCellValue(value == null ? "" : value.toString());
    //             if (isKhewatTotal) {
    //                 cell.setCellStyle(khewatTotalStyle);
    //             } else if (isKhataTotal) {
    //                 cell.setCellStyle(khataTotalStyle);
    //             } else if (isKhasraTotal) {
    //                 cell.setCellStyle(khasraTotalStyle);
    //             } else {
    //                 cell.setCellStyle(normalStyle);
    //             }
    //         }
    //     }
    //     for (int i = 0; i < flatColumns.size(); i++) {
    //         sheet.autoSizeColumn(i);
    //     }
    //     wb.write(os);
    //     os.flush();
    //     wb.dispose();
    //     wb.close();
    // }
 
    public void exportExcelJamabandi(ExportRequest req, List<Map<String, Object>> data, OutputStream os) throws Exception {
        List<ExportColumn> columns = JamabandiDashboardSchema.columns();
        List<ExportColumn> flatColumns = flattenColumnsSafe(columns);

        SXSSFWorkbook wb = new SXSSFWorkbook(100);
        Sheet sheet = wb.createSheet("Jamabandi");
        ((SXSSFSheet) sheet).trackAllColumnsForAutoSizing();

        sheet.setDisplayGridlines(false);
        sheet.setPrintGridlines(false);

        // Header styles (unchanged)
        CellStyle headerStyle = wb.createCellStyle();
        Font headerFont = wb.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 11);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        CellStyle headerTopStyle = wb.createCellStyle();
        headerTopStyle.cloneStyleFrom(headerStyle);
        headerTopStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());

        renderArabicHeaderRow(sheet, columns, headerTopStyle);
        renderExcelGroupTitleRow(sheet, columns, headerTopStyle);
        renderExcelLeafHeaderRow(sheet, columns, headerStyle);

        CellStyle normalStyle = wb.createCellStyle();
        normalStyle.setAlignment(HorizontalAlignment.LEFT);
        normalStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        normalStyle.setWrapText(true);
        normalStyle.setBorderLeft(BorderStyle.THIN);
        normalStyle.setBorderRight(BorderStyle.THIN);
        normalStyle.setBorderTop(BorderStyle.NONE);
        normalStyle.setBorderBottom(BorderStyle.NONE);

        CellStyle khasraTotalStyle = createTotalStyle(wb, IndexedColors.LIGHT_CORNFLOWER_BLUE, BorderStyle.THIN);
        CellStyle khataTotalStyle = createTotalStyle(wb, IndexedColors.LIGHT_GREEN, BorderStyle.THIN);
        CellStyle khewatTotalStyle = createTotalStyle(wb, IndexedColors.LIGHT_ORANGE, BorderStyle.MEDIUM);

        // Red font for OLD value (denominator)
        XSSFFont redFont = (XSSFFont) wb.createFont();
        redFont.setColor(IndexedColors.RED.getIndex());

        int rowNum = 3;

        for (Map<String, Object> row : data) {
            Row excelRow = sheet.createRow(rowNum++);
            int colIdx = 0;

            boolean isKhasraTotal = Boolean.TRUE.equals(row.get("isKhasraTotalRow"));
            boolean isKhataTotal = Boolean.TRUE.equals(row.get("isKhataTotalRow"));
            boolean isKhewatTotal = Boolean.TRUE.equals(row.get("isKhewatTotalRow"));

            for (ExportColumn col : flatColumns) {
                Cell cell = excelRow.createCell(colIdx++);
                String accessorKey = col.getAccessorKey();
                Object rawValue = row.get(accessorKey);
                String value = (rawValue == null) ? "" : rawValue.toString();

                CellStyle cellStyle = isKhewatTotal ? khewatTotalStyle :
                                    isKhataTotal ? khataTotalStyle :
                                    isKhasraTotal ? khasraTotalStyle : normalStyle;

                // Special handling for khewat_no / khata_no with old value
                if (("khewat_no".equals(accessorKey) || "khata_no".equals(accessorKey))
                        && value.contains("\n-")) {

                    // CORRECT SPLIT: real newline + - + real newline
                    String[] parts = value.split("\\r?\\n-\\r?\\n", 2);

                    XSSFRichTextString richText = new XSSFRichTextString();

                    // Default font
                    XSSFFont defaultXFont = (XSSFFont) wb.getFontAt((short) 0);

                    // New value (normal)
                    richText.append(parts[0], defaultXFont);

                    // Separator (normal)
                    richText.append("\n-\n", defaultXFont);

                    // Old value / denominator → RED
                    if (parts.length > 1) {
                        richText.append(parts[1], redFont);
                    }

                    cell.setCellValue(richText);
                } else {
                    cell.setCellValue(value);
                }

                cell.setCellStyle(cellStyle);
            }
        }

        for (int i = 0; i < flatColumns.size(); i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(os);
        os.flush();
        wb.dispose();
        wb.close();
    }
    
    /**
     * Helper to create total cell styles (extracted for cleanliness)
     */
    private CellStyle createTotalStyle(SXSSFWorkbook wb, IndexedColors color, BorderStyle border) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderTop(border);
        style.setBorderBottom(border);
        style.setAlignment(HorizontalAlignment.RIGHT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);

        Font boldFont = wb.createFont();
        boldFont.setBold(true);
        style.setFont(boldFont);

        return style;
    }
     
    private void renderArabicHeaderRow(
            Sheet sheet,
            List<ExportColumn> columns,
            CellStyle style
    ) {
        Row row = sheet.createRow(0);
        row.setHeightInPoints(24);

        int colIdx = 0;
        for (ExportColumn col : columns) {
            int span = countLeafColumns(col);
            Cell cell = row.createCell(colIdx);
            cell.setCellValue(col.getHeader());
            cell.setCellStyle(style);
            if (span > 1) {
                sheet.addMergedRegion(
                    new CellRangeAddress(0, 0, colIdx, colIdx + span - 1)
                );
            }
            colIdx += span;
        }
    }

    private void renderExcelGroupTitleRow(
            Sheet sheet,
            List<ExportColumn> columns,
            CellStyle style
    ) {
        Row row = sheet.createRow(1);
        row.setHeightInPoints(22);
        int colIdx = 0;
        for (ExportColumn group : columns) {
            int span = countLeafColumns(group);
            String title = "";
            if (group.getColumns() != null && !group.getColumns().isEmpty()) {
                title = group.getColumns().get(0).getHeader();
            }
            Cell cell = row.createCell(colIdx);
            cell.setCellValue(title);
            cell.setCellStyle(style);
            if (span > 1) {
                sheet.addMergedRegion(
                    new CellRangeAddress(1, 1, colIdx, colIdx + span - 1)
                );
            }
            colIdx += span;
        }
    }

    private void renderExcelLeafHeaderRow(
            Sheet sheet,
            List<ExportColumn> columns,
            CellStyle style
    ) {
        Row row = sheet.createRow(2);
        row.setHeightInPoints(20);

        int colIdx = 0;
        for (ExportColumn group : columns) {
            if (group.getColumns() != null) {
                for (ExportColumn mid : group.getColumns()) {
                    if (mid.getColumns() != null) {
                        for (ExportColumn leaf : mid.getColumns()) {
                            Cell cell = row.createCell(colIdx++);
                            cell.setCellValue(leaf.getHeader());
                            cell.setCellStyle(style);
                        }
                    } else {
                        Cell cell = row.createCell(colIdx++);
                        cell.setCellValue(mid.getHeader());
                        cell.setCellStyle(style);
                    }
                }
            } else {
                Cell cell = row.createCell(colIdx++);
                cell.setCellValue("");
                cell.setCellStyle(style);
            }
        }
    }

    private BigDecimal decimalSafe(Object val) {
        if (val == null) return BigDecimal.ZERO;

        String s = val.toString().trim();
        if (s.isEmpty()) return BigDecimal.ZERO;

        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public List<Map<String, Object>> buildJamabandiExportMaps(List<JamabandiSummaryDto> rawRows) {
        List<Map<String, Object>> rows = new ArrayList<>();
        if (rawRows == null || rawRows.isEmpty()) {
            return rows;
        }
        Set<String> printedKhasraNo = new HashSet<>();
        Set<String> printedKhewatOwner = new HashSet<>();
        Set<String> printedKhataCultivator = new HashSet<>();

        Map<String, Map<String, Map<String, List<JamabandiSummaryDto>>>> grouped =
            rawRows.stream().collect(
                Collectors.groupingBy(
                    JamabandiSummaryDto::getKhewatId,
                    LinkedHashMap::new,
                    Collectors.groupingBy(
                        JamabandiSummaryDto::getKhataId,
                        LinkedHashMap::new,
                        Collectors.groupingBy(
                            JamabandiSummaryDto::getId,
                            LinkedHashMap::new,
                            Collectors.toList()
                        )
                    )
                )
            );

        for (var khewat : grouped.values()) {
            BigDecimal khewatKanalBD = BigDecimal.ZERO;
            BigDecimal khewatMarlaBD = BigDecimal.ZERO;
            for (var khata : khewat.values()) {
                BigDecimal khataKanalBD = BigDecimal.ZERO;
                BigDecimal khataMarlaBD = BigDecimal.ZERO;
                for (var khasra : khata.values()) {
                    
                    BigDecimal khasraKanalBD = BigDecimal.ZERO;
                    BigDecimal khasraMarlaBD = BigDecimal.ZERO;
                    JamabandiSummaryDto base = khasra.get(0);
                    String khasraKey = base.getKhasra_no();
                    String khewatKey = base.getKhewat_no();
                    String khataKey  = base.getKhewat_no() + "_" + base.getKhata_no();

                    for (JamabandiSummaryDto s : khasra) {
                        
                        BigDecimal kanal = decimalSafe(s.getArea_kanal());
                        BigDecimal marla = decimalSafe(s.getArea_marla());
                        BigDecimal[] norm = normalizeArea(kanal, marla);
                        kanal = norm[0];
                        marla = norm[1];
                        khasraKanalBD = khasraKanalBD.add(kanal);
                        khasraMarlaBD = khasraMarlaBD.add(marla);
                        Map<String, Object> row = new LinkedHashMap<>();
                        
                        if (printedKhasraNo.add(khasraKey)) {
                            row.put("khasra_no", base.getKhasra_no());
                            row.put("old_khasra_no", base.getOld_khasra_no());
                            row.put("status", resolveStatusLabel(base.getStatus()));
                            String newKhewat = base.getKhewat_no();
                            String oldKhewat = base.getOld_khewat_no();
                            
                            String displayKhewat = (oldKhewat != null && !oldKhewat.isBlank())
                                                        ? newKhewat + "\n" + "-" + "\n" + oldKhewat
                                                        : newKhewat;
                            row.put("khewat_no", displayKhewat);

                            String newKhata = base.getKhata_no();
                            String oldKhata = base.getOld_khata_no(); 
                            String displayKhata = (oldKhata != null && !oldKhata.isBlank())
                                                    ? newKhata + "\n" + "-" + "\n" + oldKhata
                                                    : newKhata;
                            row.put("khata_no", displayKhata); 
                            row.put("mutation_type_list", base.getMutation_type_list());
                            row.put("mutation_no_list", base.getMutation_no_list());

                            row.put("old_khewat_no", oldKhewat); 
                            row.put("old_khata_no", oldKhata);         

                        } else {
                            row.put("khewat_no", "");
                            row.put("khata_no", "");
                            row.put("status", "");
                            row.put("khasra_no", "");
                            row.put("old_khasra_no", "");
                            row.put("mutation_type_list", "");
                            row.put("mutation_no_list", "");
                            row.put("old_khewat_no", ""); 
                            row.put("old_khata_no", "");   
                        }
                        
                        if (printedKhewatOwner.add(khewatKey)) {
                            row.put("owner_str", base.getOwner_str());
                            row.put("taraf_patti_nm", base.getTaraf_patti_nm());
                        } else {
                            row.put("owner_str", "");
                            row.put("taraf_patti_nm", "");
                        }
                        if (printedKhataCultivator.add(khataKey)) {
                            row.put("kast_str", base.getKast_str());
                        } else {
                            row.put("kast_str", "");
                        }

                        row.put("qism_zameen", s.getQism_zameen());
                        row.put("area_kanal", kanal.stripTrailingZeros().toPlainString());
                        row.put("area_marla", marla.stripTrailingZeros().toPlainString());
                        row.put("irrigation_source", base.getIrrigation_source());
                        row.put("remarks", base.getKhasra_remark());
                        row.put("isKhataTotalRow", false);
                        row.put("isKhewatTotalRow", false);
                        row.put("isKhasraTotalRow", false);
                        row.put("totalKanal", "");
                        row.put("totalMarla", "");
                        rows.add(row);
                    }
                    BigDecimal[] khasraNorm = normalizeArea(khasraKanalBD, khasraMarlaBD);
                    Map<String, Object> khasraTotal = new LinkedHashMap<>();
                    khasraTotal.put("qism_zameen", "Total Area For Khasra");
                     
                    khasraTotal.put("area_kanal", khasraNorm[0].stripTrailingZeros().toPlainString());
                    khasraTotal.put("area_marla", khasraNorm[1].stripTrailingZeros().toPlainString()); 
                    khasraTotal.put("totalKanal", khasraNorm[0].stripTrailingZeros().toPlainString());
                    khasraTotal.put("totalMarla", khasraNorm[1].stripTrailingZeros().toPlainString());                 

                    khasraTotal.put("isKhasraTotalRow", true);
                    khasraTotal.put("isKhataTotalRow", false);
                    khasraTotal.put("isKhewatTotalRow", false);
                    rows.add(khasraTotal);
                    khataKanalBD = khataKanalBD.add(khasraNorm[0]);
                    khataMarlaBD = khataMarlaBD.add(khasraNorm[1]);
                }
               
                BigDecimal[] khataNorm = normalizeArea(khataKanalBD, khataMarlaBD);
                Map<String, Object> khataTotal = new LinkedHashMap<>();
                khataTotal.put("qism_zameen", "Total Area For Khata");
                khataTotal.put("area_kanal", khataNorm[0].stripTrailingZeros().toPlainString());
                khataTotal.put("area_marla", khataNorm[1].stripTrailingZeros().toPlainString());
                khataTotal.put("totalKanal", khataNorm[0].stripTrailingZeros().toPlainString());
                khataTotal.put("totalMarla", khataNorm[1].stripTrailingZeros().toPlainString());
                khataTotal.put("isKhataTotalRow", true);
                khataTotal.put("isKhasraTotalRow", false);
                khataTotal.put("isKhewatTotalRow", false);
                rows.add(khataTotal);
                khewatKanalBD = khewatKanalBD.add(khataNorm[0]);
                khewatMarlaBD = khewatMarlaBD.add(khataNorm[1]);
            }
            
            BigDecimal[] khewatNorm = normalizeArea(khewatKanalBD, khewatMarlaBD);
            Map<String, Object> khewatTotal = new LinkedHashMap<>();
            khewatTotal.put("qism_zameen", "Total Area For Khewat");
            khewatTotal.put("area_kanal", khewatNorm[0].stripTrailingZeros().toPlainString());
            khewatTotal.put("area_marla", khewatNorm[1].stripTrailingZeros().toPlainString());
            khewatTotal.put("totalKanal", khewatNorm[0].stripTrailingZeros().toPlainString());
            khewatTotal.put("totalMarla", khewatNorm[1].stripTrailingZeros().toPlainString());

            khewatTotal.put("isKhewatTotalRow", true);
            khewatTotal.put("isKhataTotalRow", false);
            khewatTotal.put("isKhasraTotalRow", false);
            rows.add(khewatTotal);
        }
        return rows;
    }

    private String resolveStatusLabel(String status) {
        if (status == null) return "";
        return switch (status) {
            case "JAMABANDI_APPROVED" -> "Approved";
            case "JAMABANDI_REJECTED" -> "Rejected";
            case "JAMABANDI_SUBMITTED" -> "Pending";
            case "JAMABANDI_VERIFIED" -> "Verified";
            case "JAMABANDI_RESUBMITTED" -> "Resubmitted";
            case "JAMABANDI_CLARIFICATION_REQUIRED" -> "Clarification Required";
            case "JAMABANDI_EDITED", "JAMABANDI_UNDER_VERIFICATION" -> "Edited";
            default -> status;
        };
    }

    private static final BigDecimal TWENTY = new BigDecimal("20");

    private BigDecimal[] normalizeArea(BigDecimal kanal, BigDecimal marla) {
        if (kanal == null) kanal = BigDecimal.ZERO;
        if (marla == null) marla = BigDecimal.ZERO;

        if (marla.compareTo(TWENTY) >= 0) {
            BigDecimal extraKanal = marla.divideToIntegralValue(TWENTY);
            marla = marla.remainder(TWENTY);
            kanal = kanal.add(extraKanal);
        }
        return new BigDecimal[]{kanal, marla};
    }


}
