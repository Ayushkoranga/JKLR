package org.bisag.JKRevenue.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class JsonToExcelService {

    @Value("${mediaPath}")
    private String mediaPath;

    public String convertAndSave(String json) {

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonArray = mapper.readTree(json);

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Users");

            // Collect headers dynamically
            Set<String> headers = new LinkedHashSet<>();
            for (JsonNode node : jsonArray) {
                node.fieldNames().forEachRemaining(headers::add);
            }

            // Header row
            Row headerRow = sheet.createRow(0);
            int col = 0;
            for (String header : headers) {
                headerRow.createCell(col++).setCellValue(header);
            }

            // Data rows
            int rowIdx = 1;
            for (JsonNode node : jsonArray) {
                Row row = sheet.createRow(rowIdx++);
                col = 0;

                for (String header : headers) {
                    Cell cell = row.createCell(col++);
                    JsonNode value = node.get(header);

                    if (value == null || value.isNull()) {
                        cell.setCellValue("");
                    } else if (value.isArray()) {
                        List<String> values = new ArrayList<>();
                        value.forEach(v -> values.add(v.asText()));
                        cell.setCellValue(String.join(", ", values));
                    } else {
                        cell.setCellValue(value.asText());
                    }
                }
            }

            // Auto-size columns
            for (int i = 0; i < headers.size(); i++) {
                sheet.autoSizeColumn(i);
            }

            // Ensure directory exists
            Path dirPath = Paths.get(mediaPath + File.separator + "jsonToExcel");
            Files.createDirectories(dirPath);

            // Create file name
            String fileName = "users_" + System.currentTimeMillis() + ".xlsx";
            Path filePath = dirPath.resolve(fileName);

            // Write file
            try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                workbook.write(fos);
            }

            workbook.close();

            return filePath.toString();

        } catch (Exception e) {
            throw new RuntimeException("Failed to save Excel file", e);
        }
    }
}
