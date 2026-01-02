package org.bisag.JKRevenue.services;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.bisag.JKRevenue.DTO.ExportColumn;
import org.bisag.JKRevenue.DTO.ExportRequest;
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

        // System.out.println("exportttttt "+exportRequest);
        if ("EXCEL".equals(exportRequest.getFormat())) {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader(
                    "Content-Disposition",
                    "attachment; filename=\"" + exportRequest.getReportKey() + ".xlsx\"");

            exportExcel(exportRequest, data, response.getOutputStream());
        } else {
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=" + exportRequest.getReportKey() + ".pdf");
            exportPdf(exportRequest, data, response.getOutputStream());
        }
    }

    public void exportExcel(ExportRequest req,
            List<Map<String, Object>> data,
            OutputStream os) throws Exception {

        List<ExportColumn> columns = req.getColumns();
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

    // public List<Map<String, Object>> fetchData(ExportRequest req) {
    // return switch (req.getReportKey()) {

    // //JsonNode json=new JsonNode();

    // case "MIS" ->
    // khasraDetailDashboardRepository.getDistrictAnalyticReport("",null).getContent();
    // // case "USER_LIST" -> userRepo.fetchUsers(req.getFilters());
    // default -> throw new IllegalArgumentException("Invalid reportKey");
    // };

    // }

}
