package org.bisag.JKRevenue.services;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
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

    // @Autowired
    // KhasraDetailDashboardService khasraDetailDashboardService;

    public void export(JsonNode json,List<Map<String,Object>> data, HttpServletResponse response) throws Exception {
	ObjectMapper objectMapper = new ObjectMapper();

	ExportRequest exportRequest =objectMapper.treeToValue(json, ExportRequest.class);

	//System.out.println("exportttttt "+exportRequest);
    if ("EXCEL".equals(exportRequest.getFormat())) {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition","attachment; filename=" + exportRequest.getReportKey() + ".xlsx");
        exportExcel(exportRequest,data, response.getOutputStream());
    } else {
        response.setContentType("application/pdf");
        response.setHeader( "Content-Disposition","attachment; filename=" + exportRequest.getReportKey() + ".pdf" );
        exportPdf(exportRequest,data, response.getOutputStream());
    }
}

    public void exportExcel(ExportRequest req,List<Map<String,Object>> data, OutputStream os) throws Exception {

		//List<Map<String, Object>> data = fetchData(req);
		Workbook wb = new SXSSFWorkbook(100);
		Sheet sheet = wb.createSheet("Report");
	
		// Header
		Row header = sheet.createRow(0);
		for (int i = 0; i < req.getColumns().size(); i++) {
			header.createCell(i).setCellValue(req.getColumns().get(i).getHeader());
		}
	
		// Rows
		int rowIdx = 1;
		for (Map<String, Object> rowData : data) {
			Row row = sheet.createRow(rowIdx++);
			for (int i = 0; i < req.getColumns().size(); i++) {
				Object val = rowData.get(req.getColumns().get(i).getAccessorKey());
				row.createCell(i).setCellValue(val == null ? "" : val.toString());
			}
		}
	
		wb.write(os);
		wb.close();
	}

    public void exportPdf(ExportRequest req,List<Map<String,Object>> data, OutputStream os) throws Exception {

   // List<Map<String, Object>> data = fetchData(req);

    Document doc = new Document(PageSize.A4.rotate());
    PdfWriter.getInstance(doc, os);
    doc.open();

    PdfPTable table = new PdfPTable(req.getColumns().size());

    // Header
    for (ExportColumn col : req.getColumns()) {
        table.addCell(new PdfPCell(new Phrase(col.getHeader())));
    }

    // Rows
    for (Map<String, Object> row : data) {
        for (ExportColumn col : req.getColumns()) {
            Object val = row.get(col.getAccessorKey());
            table.addCell(val == null ? "" : val.toString());
        }
    }

    doc.add(table);
    doc.close();
}



public List<Map<String, Object>> fetchData(ExportRequest req) {
    return switch (req.getReportKey()) {

        //JsonNode json=new JsonNode();

        case "MIS" -> khasraDetailDashboardRepository.getDistrictAnalyticReport("",null).getContent();
       // case "USER_LIST" -> userRepo.fetchUsers(req.getFilters());
        default -> throw new IllegalArgumentException("Invalid reportKey");
    };

	
}

}
