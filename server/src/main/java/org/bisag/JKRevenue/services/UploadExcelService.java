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

            System.out.println("Upload Excel Processing started :: Sheet name: " + sheet.getSheetName());
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                try {
                    TempUser u = new TempUser();
                    u.setFirstname(get(row, 0));
                    u.setMiddlename(get(row, 1));
                    u.setLastname(get(row, 2));
                    u.setPassword("Revenue@123");
                    u.setMobile(get(row, 4));
                    u.setEmail(get(row, 5));
                    u.setUsername(get(row, 6));
                    u.setDistrict(get(row, 7));
                    u.setDistId(parseLongOrZero(get(row, 8)));
                    u.setTehsil(get(row, 9));
                    u.setTehId(parseLongOrZero(get(row, 10)));
                    u.setVillage(get(row, 11));
                    u.setVillId(parseLongOrZero(get(row, 12)));
                    u.setRole(get(row, 13));
                    list.add(u);

                } catch (NumberFormatException e) {
                    System.out.println("Number format error at Excel row: " + (i + 1));
                    System.out.println("username: " + get(row, 6));
                    System.out.println("DistId: " + get(row, 8));
                    System.out.println("TehId: " + get(row, 10));
                    System.out.println("VillId: " + get(row, 12));
                    throw e;
                }
            }
            System.out.println("Upload Excel Processing completed :: Sheet name: " + sheet.getSheetName());
        } catch (Exception e) {
            System.out.println("Upload Excel Processing failed: " + e.getMessage());
            throw new RuntimeException("Failed to parse Excel", e);
        }
        return list;
    }

    private String get(Row row, int i) {
        Cell cell = row.getCell(i);
        return cell == null ? null : formatter.formatCellValue(cell).trim();
    }

    private Long parseLongOrZero(String value) {
        return (value == null || value.trim().isEmpty() || value.trim().equals("#N/A")) ? 0L : Long.parseLong(value);
    }

}
