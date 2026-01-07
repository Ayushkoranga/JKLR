package org.bisag.JKRevenue.services;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.bisag.JKRevenue.DTO.ExportColumn;
import org.bisag.JKRevenue.DTO.ExportRequest;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.reports.JamabandiDashboardSchema;
import org.bisag.JKRevenue.reports.JamabandiExportSchema;
import org.bisag.JKRevenue.repository.KhasraDetailDashboardRepository;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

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
                exportPdfWithGroupedHeaders(exportRequest, data, response.getOutputStream());
            } else {
                exportPdf(exportRequest, data, response.getOutputStream());
            }
        }

        // } else {
        //     response.setContentType("application/pdf");
        //     response.setHeader("Content-Disposition", "attachment; filename=" + exportRequest.getReportKey() + ".pdf");
        //     exportPdf(exportRequest, data, response.getOutputStream());
        // }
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

        // =========================
        // MAIN HEADER ROW
        // =========================
        for (ExportColumn col : columns) {
            int span = countLeafColumns(col);

            PdfPCell cell = new PdfPCell(new Phrase(col.getHeader()));
            cell.setColspan(span);
            cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
            cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);

            table.addCell(cell);
        }

        // =========================
        // CHILD HEADER ROW
        // =========================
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

        // =========================
        // DATA ROWS
        // =========================
        for (Map<String, Object> row : data) {
            for (ExportColumn col : flatColumns) {
                Object val = row.get(col.getAccessorKey());
                table.addCell(val == null ? "" : val.toString());
            }
        }

        doc.add(table);
        doc.close();
    }

    private List<ExportColumn> flattenColumns(List<ExportColumn> columns) {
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

    private int countLeafColumns(ExportColumn col) {
        if (col.getColumns() == null || col.getColumns().isEmpty()) {
            return 1;
        }
        int count = 0;
        for (ExportColumn c : col.getColumns()) {
            count += countLeafColumns(c);
        }
        return count;
    }

    private void renderExcelHeaderRow(
        Sheet sheet,
        List<ExportColumn> cols,
        int level,
        int startCol,
        int maxLevel
    ) {
        Row row = sheet.getRow(level);
        if (row == null) {
            row = sheet.createRow(level);
        }

        int colIdx = startCol;

        for (ExportColumn col : cols) {
            int span = countLeafColumns(col);

            row.createCell(colIdx).setCellValue(col.getHeader());

            if (col.getColumns() != null && !col.getColumns().isEmpty()) {

                if (span > 1) {
                    sheet.addMergedRegion(
                        new CellRangeAddress(
                            level,
                            level,
                            colIdx,
                            colIdx + span - 1
                        )
                    );
                }

                renderExcelHeaderRow(
                    sheet,
                    col.getColumns(),
                    level + 1,
                    colIdx,
                    maxLevel
                );

            } else {
                // 🔑 vertical merge ONLY ONCE
                if (level < maxLevel - 1) {
                    sheet.addMergedRegion(
                        new CellRangeAddress(
                            level,
                            maxLevel - 1,
                            colIdx,
                            colIdx
                        )
                    );
                }
            }

            colIdx += span;
        }
    }



    private List<ExportColumn> flattenColumnsSafe(List<ExportColumn> columns) {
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

    // public void exportExcelJamabandi(
    //         ExportRequest req,
    //         List<Map<String, Object>> data,
    //         OutputStream os
    // ) throws Exception {

    //     List<ExportColumn> columns = JamabandiDashboardSchema.columns();
    //     List<ExportColumn> flatColumns = flattenColumnsSafe(columns);

    //     SXSSFWorkbook wb = new SXSSFWorkbook(100);
    //     Sheet sheet = wb.createSheet("Jamabandi");

    //     // 1️⃣ Arabic numbers row
    //     renderArabicHeaderRow(sheet, columns);
    //     renderExcelGroupTitleRow(sheet, columns);

    //     renderExcelLeafHeaderRow(sheet, columns);

    //     // 2️⃣ Group + leaf headers
    //    // renderExcelGroupedHeaders(sheet, columns);

    //     // 3️⃣ Styles
    //     CellStyle normalStyle = wb.createCellStyle();
    //     CellStyle totalStyle = wb.createCellStyle();
    //     totalStyle.setAlignment(HorizontalAlignment.RIGHT);
    //     totalStyle.setBorderTop(BorderStyle.THIN);

    //     // 4️⃣ BODY (already built)
    //     int startRow = 3;
    //     writeJamabandiExcelBody(
    //         sheet,
    //         startRow,
    //         data,
    //         flatColumns,
    //         normalStyle,
    //         totalStyle
    //     );

    //     wb.write(os);
    //     os.flush();
    //     wb.dispose();
    //     wb.close();
    // }


    public void exportExcelJamabandi(
        ExportRequest req,
        List<Map<String, Object>> data,
        OutputStream os
    ) throws Exception {

         
        List<ExportColumn> columns = JamabandiDashboardSchema.columns();
        List<ExportColumn> flatColumns = flattenColumnsSafe(columns);
        SXSSFWorkbook wb = new SXSSFWorkbook(100);
        Sheet sheet = wb.createSheet("Jamabandi");
        ((SXSSFSheet) sheet).trackAllColumnsForAutoSizing();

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

        // Slightly darker for top rows
        CellStyle headerTopStyle = wb.createCellStyle();
        headerTopStyle.cloneStyleFrom(headerStyle);
        headerTopStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());

 
        // renderArabicHeaderRow(sheet, columns);      // Row 0
        // renderExcelGroupTitleRow(sheet, columns);   // Row 1
        // renderExcelLeafHeaderRow(sheet, columns);   // Row 2

        renderArabicHeaderRow(sheet, columns, headerTopStyle);
        renderExcelGroupTitleRow(sheet, columns, headerTopStyle);
        renderExcelLeafHeaderRow(sheet, columns, headerStyle);



        CellStyle normalStyle = wb.createCellStyle();

        CellStyle totalStyle = wb.createCellStyle();
        totalStyle.setBorderTop(BorderStyle.THIN);
        totalStyle.setAlignment(HorizontalAlignment.RIGHT);
        int rowNum = 3;

        for (Map<String, Object> row : data) {
            Row excelRow = sheet.createRow(rowNum++);
            int colIdx = 0;

            boolean isTotalRow =
                Boolean.TRUE.equals(row.get("isKhataTotalRow")) ||
                Boolean.TRUE.equals(row.get("isKhewatTotalRow"));

            for (ExportColumn col : flatColumns) {
                Cell cell = excelRow.createCell(colIdx++);
                Object value = row.get(col.getAccessorKey());

                cell.setCellValue(value == null ? "" : value.toString());
                cell.setCellStyle(isTotalRow ? totalStyle : normalStyle);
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



    // public List<Map<String, Object>> fetchData(ExportRequest req) {
    // return switch (req.getReportKey()) {

    // //JsonNode json=new JsonNode();

    // case "MIS" ->
    // khasraDetailDashboardRepository.getDistrictAnalyticReport("",null).getContent();
    // // case "USER_LIST" -> userRepo.fetchUsers(req.getFilters());
    // default -> throw new IllegalArgumentException("Invalid reportKey");
    // };

    // }

     

    private int maxDepth(List<ExportColumn> cols) {
        int max = 1;
        for (ExportColumn c : cols) {
            if (c.getColumns() != null) {
                max = Math.max(max, 1 + maxDepth(c.getColumns()));
            }
        }
        return max;
    }

    private int renderPdfHeaderRow(
        PdfPTable table,
        List<ExportColumn> cols,
        int level,
        int maxLevel
    ) {
        for (ExportColumn col : cols) {
            int span = countLeafColumns(col);

            PdfPCell cell = new PdfPCell(new Phrase(col.getHeader()));
            cell.setHorizontalAlignment(PdfPCell.ALIGN_CENTER);
            cell.setVerticalAlignment(PdfPCell.ALIGN_MIDDLE);

            if (col.getColumns() != null && !col.getColumns().isEmpty()) {
                cell.setColspan(span);
            } else {
                cell.setRowspan(maxLevel - level + 1);
            }

            table.addCell(cell);
        }
        return 0;
    }


    public void exportPdfWithGroupedHeaders(
    ExportRequest req,
    List<Map<String, Object>> data,
    OutputStream os
    ) throws Exception {

        List<ExportColumn> columns = req.getColumns();
        List<ExportColumn> flatColumns = flattenColumns(columns);

        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, os);
        doc.open();

        PdfPTable table = new PdfPTable(flatColumns.size());
        table.setWidthPercentage(100);

        int depth = maxDepth(columns);

        for (int level = 0; level < depth; level++) {
            renderPdfHeaderRow(table, columns, level, depth);
        }

        // DATA ROWS
        for (Map<String, Object> row : data) {
            for (ExportColumn col : flatColumns) {
                Object val = row.get(col.getAccessorKey());
                table.addCell(val == null ? "" : val.toString());
            }
        }

        doc.add(table);
        doc.close();
    }


    // private void renderArabicHeaderRow(Sheet sheet, List<ExportColumn> columns) {
    //     Row row = sheet.createRow(0);
    //     int colIdx = 0;
    //     int groupNo = columns.size();
    //     for (ExportColumn col : columns) {
    //         int span = countLeafColumns(col);
    //         row.createCell(colIdx).setCellValue(col.getHeader());
    //         //row.createCell(colIdx).setCellValue(toArabic(groupNo--));
    //         if (span > 1) {
    //             sheet.addMergedRegion(
    //                 new CellRangeAddress(0, 0, colIdx, colIdx + span - 1)
    //             );
    //         }
    //         colIdx += span;
    //     }
    // }

    // private void renderExcelGroupTitleRow(
    //     Sheet sheet,
    //     List<ExportColumn> columns
    // ) {
    //     Row row = sheet.createRow(1);
    //     int colIdx = 0;

    //     for (ExportColumn group : columns) {
    //         int span = countLeafColumns(group);

    //         String title = "";
    //         if (group.getColumns() != null && !group.getColumns().isEmpty()) {
    //             title = group.getColumns().get(0).getHeader(); // MID header
    //         }

    //         row.createCell(colIdx).setCellValue(title);

    //         if (span > 1) {
    //             sheet.addMergedRegion(
    //                 new CellRangeAddress(1, 1, colIdx, colIdx + span - 1)
    //             );
    //         }

    //         colIdx += span;
    //     }
    // }


    // private void renderExcelLeafHeaderRow(
    //     Sheet sheet,
    //     List<ExportColumn> columns
    // ) {
    //     Row row = sheet.createRow(2);
    //     int colIdx = 0;

    //     for (ExportColumn group : columns) {
    //         if (group.getColumns() != null) {
    //             for (ExportColumn mid : group.getColumns()) {
    //                 if (mid.getColumns() != null) {
    //                     for (ExportColumn leaf : mid.getColumns()) {
    //                         row.createCell(colIdx++)
    //                             .setCellValue(leaf.getHeader());
    //                     }
    //                 } else {
    //                     row.createCell(colIdx++)
    //                         .setCellValue(mid.getHeader());
    //                 }
    //             }
    //         } else {
    //             row.createCell(colIdx++).setCellValue("");
    //         }
    //     }
    // }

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




    private int intSafe(BigDecimal val) {
        return val == null ? 0 : val.intValue();
    }


    public List<Map<String, Object>> buildJamabandiExportMaps(
            List<JamabandiSummaryDto> rawRows
    ) {

        List<Map<String, Object>> rows = new ArrayList<>();

        if (rawRows == null || rawRows.isEmpty()) {
            return rows;
        }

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
            int khewatKanal = 0;
            int khewatMarla = 0;

            for (var khata : khewat.values()) {

                int khataKanal = 0;
                int khataMarla = 0;

                for (var khasra : khata.values()) {

                    int khasraKanal = 0;
                    int khasraMarla = 0;

                    JamabandiSummaryDto base = khasra.get(0);
                    for (JamabandiSummaryDto s : khasra) {

                        int kanal = intSafe(s.getArea_kanal());
                        int marla = intSafe(s.getArea_marla());

                        khasraKanal += kanal;
                        khasraMarla += marla;

                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("khewat_no", base.getKhewat_no());
                        row.put("khata_no", base.getKhata_no());
                        row.put("khasra_no", base.getKhasra_no());
                        row.put("qism_zameen", s.getQism_zameen());
                        row.put("area_kanal", kanal);
                        row.put("area_marla", marla);

                        row.put("isKhataTotalRow", false);
                        row.put("isKhewatTotalRow", false);
                        row.put("totalKanal", "");
                        row.put("totalMarla", "");

                        rows.add(row);
                    }

                    Map<String, Object> khasraTotal = new LinkedHashMap<>();
                    khasraTotal.put("khewat_no", base.getKhewat_no());
                    khasraTotal.put("khata_no", base.getKhata_no());
                    khasraTotal.put("khasra_no", "TOTAL");
                    khasraTotal.put("qism_zameen", "Total Area For Khasra");
                    khasraTotal.put("area_kanal", khasraKanal);
                    khasraTotal.put("area_marla", khasraMarla);
                    khasraTotal.put("totalKanal", khasraKanal);
                    khasraTotal.put("totalMarla", khasraMarla);
                    khasraTotal.put("isKhataTotalRow", false);
                    khasraTotal.put("isKhewatTotalRow", false);

                    rows.add(khasraTotal);

                    khataKanal += khasraKanal;
                    khataMarla += khasraMarla;
                }

                Map<String, Object> khataTotal = new LinkedHashMap<>();
                khataTotal.put("khewat_no", "");
                khataTotal.put("khata_no", "TOTAL");
                khataTotal.put("khasra_no", "");
                khataTotal.put("qism_zameen", "Total Area For Khata");
                khataTotal.put("area_kanal", khataKanal);
                khataTotal.put("area_marla", khataMarla);
                khataTotal.put("totalKanal", khataKanal);
                khataTotal.put("totalMarla", khataMarla);
                khataTotal.put("isKhataTotalRow", true);
                khataTotal.put("isKhewatTotalRow", false);

                rows.add(khataTotal);

                khewatKanal += khataKanal;
                khewatMarla += khataMarla;
            }

            Map<String, Object> khewatTotal = new LinkedHashMap<>();
            khewatTotal.put("khewat_no", "TOTAL");
            khewatTotal.put("khata_no", "");
            khewatTotal.put("khasra_no", "");
            khewatTotal.put("qism_zameen", "Total Area For Khewat");
            khewatTotal.put("area_kanal", khewatKanal);
            khewatTotal.put("area_marla", khewatMarla);
            khewatTotal.put("totalKanal", khewatKanal);
            khewatTotal.put("totalMarla", khewatMarla);
            khewatTotal.put("isKhataTotalRow", false);
            khewatTotal.put("isKhewatTotalRow", true);

            rows.add(khewatTotal);
        }
        return rows;
    }


    // private int writeJamabandiExcelBody(
    //     Sheet sheet,
    //     int startRow,
    //     List<Map<String, Object>> exportRows,
    //     List<ExportColumn> flatColumns,
    //     CellStyle normalStyle,
    //     CellStyle totalStyle
    // ) {
    //     int rowNum = startRow;

    //     for (Map<String, Object> row : exportRows) {

    //         String rowType = (String) row.get("rowType");

    //         // =========================
    //         // DATA ROW (with soils)
    //         // =========================
    //         if ("DATA".equals(rowType)) {

    //             List<Map<String, Object>> soils =
    //                 (List<Map<String, Object>>) row.getOrDefault("soil_details", List.of());

    //             // 1️⃣ Soil rows
    //             for (Map<String, Object> soil : soils) {
    //                 Row excelRow = sheet.createRow(rowNum++);
    //                 int colIdx = 0;

    //                 for (ExportColumn col : flatColumns) {
    //                     Cell cell = excelRow.createCell(colIdx++);

    //                     Object value;
    //                     switch (col.getAccessorKey()) {
    //                         case "qism_zameen" -> value = soil.get("qism_zameen");
    //                         case "area_kanal" -> value = soil.get("area_kanal");
    //                         case "area_marla" -> value = soil.get("area_marla");
    //                         default -> value = row.get(col.getAccessorKey());
    //                     }

    //                     cell.setCellValue(value == null ? "" : value.toString());
    //                     cell.setCellStyle(normalStyle);
    //                 }
    //             }

    //             // 2️⃣ Total area for Khasra
    //             Row totalRow = sheet.createRow(rowNum++);
    //             int colIdx = 0;

    //             for (ExportColumn col : flatColumns) {
    //                 Cell cell = totalRow.createCell(colIdx++);

    //                 Object value;
    //                 switch (col.getAccessorKey()) {
    //                     case "qism_zameen" -> value = "Total Area For Khasra";
    //                     case "area_kanal" -> value = row.get("total_kanal");
    //                     case "area_marla" -> value = row.get("total_marla");
    //                     default -> value = "";
    //                 }

    //                 cell.setCellValue(value == null ? "" : value.toString());
    //                 cell.setCellStyle(totalStyle);
    //             }
    //         }

    //         // =========================
    //         // KHATA TOTAL ROW
    //         // =========================
    //         else if ("KHATA_TOTAL".equals(rowType)) {
    //             Row excelRow = sheet.createRow(rowNum++);
    //             int colIdx = 0;

    //             for (ExportColumn col : flatColumns) {
    //                 Cell cell = excelRow.createCell(colIdx++);

    //                 Object value;
    //                 switch (col.getAccessorKey()) {
    //                     case "qism_zameen" -> value = "Total Area For Khata";
    //                     case "area_kanal" -> value = row.get("total_kanal");
    //                     case "area_marla" -> value = row.get("total_marla");
    //                     default -> value = "";
    //                 }

    //                 cell.setCellValue(value == null ? "" : value.toString());
    //                 cell.setCellStyle(totalStyle);
    //             }
    //         }

    //         // =========================
    //         // KHEWAT TOTAL ROW
    //         // =========================
    //         else if ("KHEWAT_TOTAL".equals(rowType)) {
    //             Row excelRow = sheet.createRow(rowNum++);
    //             int colIdx = 0;

    //             for (ExportColumn col : flatColumns) {
    //                 Cell cell = excelRow.createCell(colIdx++);

    //                 Object value;
    //                 switch (col.getAccessorKey()) {
    //                     case "qism_zameen" -> value = "Total Area For Khewat";
    //                     case "area_kanal" -> value = row.get("total_kanal");
    //                     case "area_marla" -> value = row.get("total_marla");
    //                     default -> value = "";
    //                 }

    //                 cell.setCellValue(value == null ? "" : value.toString());
    //                 cell.setCellStyle(totalStyle);
    //             }
    //         }
    //     }

    //     return rowNum;
    // }


    private void renderExcelGroupedHeaders(
            Sheet sheet,
            List<ExportColumn> columns
    ) {
        Row groupRow = sheet.createRow(1);
        Row leafRow  = sheet.createRow(2);

        int colIdx = 0;

        for (ExportColumn group : columns) {
            int span = countLeafColumns(group);

            // GROUP HEADER
            groupRow.createCell(colIdx).setCellValue(group.getHeader());

            if (span > 1) {
                sheet.addMergedRegion(
                    new CellRangeAddress(1, 1, colIdx, colIdx + span - 1)
                );
            }

            // CHILD HEADERS
            if (group.getColumns() != null) {
                for (ExportColumn mid : group.getColumns()) {

                    if (mid.getColumns() != null) {
                        for (ExportColumn leaf : mid.getColumns()) {
                            leafRow.createCell(colIdx++)
                                .setCellValue(leaf.getHeader());
                        }
                    } else {
                        leafRow.createCell(colIdx++)
                            .setCellValue(mid.getHeader());
                    }
                }
            } else {
                // vertical merge
                sheet.addMergedRegion(
                    new CellRangeAddress(1, 2, colIdx, colIdx)
                );
                colIdx++;
            }
        }
    }







}
