package org.bisag.JKRevenue.services;

import org.springframework.stereotype.Service;
import lombok.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.bisag.JKRevenue.models.TempUser;
import org.bisag.JKRevenue.repository.TempUserRepository;

import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Service
@RequiredArgsConstructor
public class UploadExcelService {

    private final TempUserRepository repository;
    private final DataFormatter formatter = new DataFormatter();

    @SuppressWarnings("null")
    @Transactional
    public void processExcel(MultipartFile file) {
        List<TempUser> users = parseExcel(file);
        repository.saveAll(users);
        repository.updateFromMaster();
    }

    private List<TempUser> parseExcel(MultipartFile file) {
        List<TempUser> list = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                TempUser u = new TempUser();
                u.setFirstname(get(row, 0));
                u.setMiddlename(get(row, 1));
                u.setLastname(get(row, 2));
                u.setPassword(get(row, 3));
                u.setMobile(get(row, 4));
                u.setEmail(get(row, 5));
                u.setUsername(get(row, 6));
                u.setDistrict(get(row, 7));
                u.setTehsil(get(row, 8));
                u.setVillage(get(row, 9));
                u.setRole(get(row, 10));

                list.add(u);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Excel", e);
        }
        return list;
    }

    private String get(Row row, int i) {
        Cell cell = row.getCell(i);
        return cell == null ? null : formatter.formatCellValue(cell).trim();
    }

}
