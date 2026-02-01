package org.bisag.JKRevenue.services;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.ExportColumn;
import org.bisag.JKRevenue.DTO.ExportRequest;
import org.bisag.JKRevenue.reports.JamabandiDashboardSchema;
import org.bisag.JKRevenue.repository.JkVillageRepository;
import org.bisag.JKRevenue.utils.PdfHeaderFooterEventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.AreaBreakType;
import com.itextpdf.layout.properties.BaseDirection;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

@Service
public class ExportPdfService {
    
    @Autowired
    private JkVillageRepository jkVillageRepository;


    private Cell labelCell(String text, PdfFont font, Color color) {
        return new Cell()
            .add(new Paragraph(text)
                .setFont(font)
                .setFontSize(10)
                .setFontColor(color))
            .setPadding(6)
            .setBorder(Border.NO_BORDER);
    }

    private Cell valueCell(String text, Color color) {
        return new Cell()
            .add(new Paragraph(text)
                .setFontSize(10)
                .setFontColor(color))
            .setPadding(6)
            .setBorder(Border.NO_BORDER);
    }

     

    public void exportPdfWithGroupedHeaders(ExportRequest req, List<Map<String, Object>> data, OutputStream os,Map<String, Object> context) throws Exception {
        Long villageId = (Long) context.get("villageId");

        String villageName = "";
        String tehsilName = "";
        String districtName = "";

        if (villageId != null) {
            Object result = jkVillageRepository.getVillageSummary(villageId);

            Object[] row = null;
            if (result instanceof Object[]) {
                Object[] temp = (Object[]) result;

                // Hibernate wrapped row case
                if (temp.length == 1 && temp[0] instanceof Object[]) {
                    row = (Object[]) temp[0];
                } else {
                    row = temp;
                }
            }

            if (row != null) {
                villageName  = row.length > 0 && row[0] != null ? row[0].toString() : "";
                tehsilName   = row.length > 1 && row[1] != null ? row[1].toString() : "";
                districtName = row.length > 2 && row[2] != null ? row[2].toString() : "";
            }
        }

        PdfWriter writer = new PdfWriter(os);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.LEGAL.rotate());
        document.setMargins(40, 20, 35, 20);

        PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

        // Arabic-supporting font
        PdfFont arabicFont = PdfFontFactory.createFont(
                "fonts/NotoNaskhArabic-Regular.ttf",
                PdfEncodings.IDENTITY_H
        );

      // Header + Footer
        String locationLine =
        districtName + "  •  " + tehsilName + "  •  " + villageName;

        pdf.addEventHandler(
            PdfDocumentEvent.END_PAGE,
            new PdfHeaderFooterEventHandler(
                boldFont,
                regularFont,
                locationLine
            )
        );

        Color headerDark = new DeviceRgb(200, 200, 200);
        Color headerLight = new DeviceRgb(220, 220, 220);
        Color khasraBlue = new DeviceRgb(220, 230, 250);
        Color khataGreen = new DeviceRgb(220, 245, 220);
        Color khewatOrange = new DeviceRgb(255, 235, 205);

        List<ExportColumn> columns = JamabandiDashboardSchema.columns();
        List<ExportColumn> flatColumns = flattenColumnsSafe(columns);
        BigDecimal totalKanal = BigDecimal.ZERO;
        BigDecimal totalMarla = BigDecimal.ZERO;

        for (Map<String, Object> row : data) {
            if (Boolean.TRUE.equals(row.get("isKhewatTotalRow"))) {
                totalKanal = totalKanal.add(new BigDecimal(row.get("totalKanal").toString()));
                totalMarla = totalMarla.add(new BigDecimal(row.get("totalMarla").toString()));
            }
        }

        BigDecimal[] villageTotal = normalizeArea(totalKanal, totalMarla);

        Color headerBlue  = new DeviceRgb(33, 78, 130);
        Color cardBg      = new DeviceRgb(248, 249, 251);
        Color labelGrey   = new DeviceRgb(120, 120, 120);
        Color valueBlack  = new DeviceRgb(30, 30, 30);
        Color areaGreen   = new DeviceRgb(220, 240, 225);
        Color cultivableBg   = new DeviceRgb(220, 245, 220);  
        Color nonCultBg      = new DeviceRgb(245, 230, 230);  

        
        float[] columnWidths = {
                4, 10, 6, 6, 6, 5, 6, 4, 4,
                5, 5, 6, 8, 9, 8, 4, 4, 5
        };

        Table table = new Table(UnitValue.createPercentArray(columnWidths))
                .useAllAvailableWidth();
        table.setFixedLayout();
        table.setSkipFirstHeader(false);

        /* ================= ROW 1: Arabic Numbers (١٢, ١١, …) ================= */
        for (ExportColumn col : columns) {
            int span = countLeafColumns(col);
            String header = col.getHeader();

            boolean isArabic = header != null && header.matches(".*[٠-٩١٢٣٤٥٦٧٨٩].*");

            Cell cell = new Cell(1, span)
                    .add(new Paragraph(header)
                            .setFont(isArabic ? arabicFont : boldFont)
                            .setFontSize(9)
                            .setTextAlignment(TextAlignment.CENTER)
                            .setBaseDirection(BaseDirection.RIGHT_TO_LEFT))
                    .setBackgroundColor(headerDark)
                    .setBorder(new SolidBorder(1));
            table.addHeaderCell(cell);
        }

        /* ================= ROW 2: Group Titles ================= */
        for (ExportColumn group : columns) {
            int span = countLeafColumns(group);
            String title = "";

            if (group.getColumns() != null && !group.getColumns().isEmpty()) {
                title = group.getColumns().get(0).getHeader();
            }

            boolean isArabic = title != null && title.matches(".*[٠-٩١٢٣٤٥٦٧٨٩].*");

            Cell cell = new Cell(1, span)
                    .add(new Paragraph(title)
                            .setFont(isArabic ? arabicFont : boldFont)
                            .setFontSize(9)
                            .setTextAlignment(TextAlignment.CENTER)
                            .setBaseDirection(BaseDirection.RIGHT_TO_LEFT))
                    .setBackgroundColor(headerDark)
                    .setBorder(new SolidBorder(1));

            table.addHeaderCell(cell);
        }

        /* ================= ROW 3: Leaf Headers (English only) ================= */
        for (ExportColumn col : flatColumns) {
            Cell cell = new Cell()
                    .add(new Paragraph(col.getHeader())
                            .setFont(boldFont)
                            .setFontSize(9)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBackgroundColor(headerLight)
                    .setBorder(new SolidBorder(1));
            table.addHeaderCell(cell);
        }

        /* ================= DATA ROWS ================= */
        for (Map<String, Object> row : data) {
            boolean isKhasraTotal = Boolean.TRUE.equals(row.get("isKhasraTotalRow"));
            boolean isKhataTotal = Boolean.TRUE.equals(row.get("isKhataTotalRow"));
            boolean isKhewatTotal = Boolean.TRUE.equals(row.get("isKhewatTotalRow"));

            Color bgColor = null;
            float borderWidth = 0.5f;
            PdfFont font = regularFont;

            if (isKhewatTotal) {
                bgColor = khewatOrange;
                borderWidth = 2f;
                font = boldFont;
            } else if (isKhataTotal) {
                bgColor = khataGreen;
                borderWidth = 1.5f;
                font = boldFont;
            } else if (isKhasraTotal) {
                bgColor = khasraBlue;
                borderWidth = 1f;
                font = boldFont;
            }

            for (ExportColumn col : flatColumns) {
                Object rawVal = row.get(col.getAccessorKey());
                String value = rawVal == null ? "" : rawVal.toString();
                Paragraph p = new Paragraph()
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFontSize(8.5f);
                if (
                    ("khewat_no".equals(col.getAccessorKey()) ||
                    "khata_no".equals(col.getAccessorKey()))
                    && value.contains("\n-\n")
                ) {
                    String[] parts = value.split("\n-\n", 2);

                    // NEW value (normal)
                    p.add(new Text(parts[0]).setFont(font));
                    if (parts.length > 1) {
                        p.add(new Text("\n-\n").setFont(font));
                        p.add(
                            new Text(parts[1])
                                .setFont(font)
                                .setFontColor(new DeviceRgb(200, 0, 0))
                        );
                    }
                } else {
                    // Normal rendering for all other columns
                    p.add(new Text(value).setFont(font));
                }

                Cell cell = new Cell()
                        .add(p)
                        .setVerticalAlignment(VerticalAlignment.MIDDLE)
                        .setTextAlignment(TextAlignment.CENTER);

                if (bgColor != null) {
                    cell.setBackgroundColor(bgColor);
                    cell.setBorderTop(new SolidBorder(borderWidth));
                    cell.setBorderBottom(new SolidBorder(borderWidth));
                } else {
                    cell.setBorderTop(Border.NO_BORDER);
                    cell.setBorderBottom(Border.NO_BORDER);
                }
                cell.setBorderLeft(new SolidBorder(0.5f));
                cell.setBorderRight(new SolidBorder(0.5f));
                table.addCell(cell);
            }
        }

        document.add(table);
        document.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

         // ================= LAST PAGE SUMMARY =================
        Long totalKhewat = context.get("totalKhewat") != null
                ? ((Number) context.get("totalKhewat")).longValue()
                : 0L;

        Long totalKhata = context.get("totalKhata") != null
                ? ((Number) context.get("totalKhata")).longValue()
                : 0L;

        Long totalKhasra = context.get("totalKhasra") != null
                ? ((Number) context.get("totalKhasra")).longValue()
                : 0L;

        List<Map<String, Object>> soilSummary = (List<Map<String, Object>>) context.get("soilSummary");

        // ---------- HEADER BAND ----------
        Table headerSummary = new Table(1);
        headerSummary.setWidth(UnitValue.createPercentValue(100));

        Cell headerCell = new Cell()
            .add(new Paragraph("JAMABANDI SUMMARY")
                .setFont(boldFont)
                .setFontSize(18)
                .setFontColor(new DeviceRgb(255, 255, 255))
                .setTextAlignment(TextAlignment.LEFT))
            .add(new Paragraph(
                districtName + "  •  " + tehsilName + "  •  " + villageName)
                .setFont(regularFont)
                .setFontSize(10)
                .setFontColor(new DeviceRgb(230, 230, 230)))
            .setBackgroundColor(headerBlue)
            .setPadding(15)
            .setBorder(Border.NO_BORDER);

        headerSummary.addCell(headerCell);
        document.add(headerSummary);
        document.add(new Paragraph("\n"));

        Table mainLayout = new Table(new float[]{1, 1});
        mainLayout.setWidth(UnitValue.createPercentValue(100));

        Table areaCard = new Table(new float[]{5, 5});
        areaCard.setWidth(UnitValue.createPercentValue(100));

        Cell areaTitle = new Cell(1, 2)
            .add(new Paragraph("AREA SUMMARY")
                .setFont(boldFont)
                .setFontSize(12))
            .setBackgroundColor(areaGreen)
            .setPadding(8)
            .setBorder(Border.NO_BORDER);

        areaCard.addCell(areaTitle);

        areaCard.addCell(labelCell("Total Area (Kanal)", boldFont, labelGrey));
        areaCard.addCell(valueCell(villageTotal[0].toPlainString(), valueBlack));

        areaCard.addCell(labelCell("Total Area (Marla)", boldFont, labelGrey));
        areaCard.addCell(valueCell(villageTotal[1].toPlainString(), valueBlack));

        areaCard.addCell(labelCell("Total Khewat", boldFont, labelGrey));
        areaCard.addCell(valueCell(String.valueOf(totalKhewat), valueBlack));

        areaCard.addCell(labelCell("Total Khata", boldFont, labelGrey));
        areaCard.addCell(valueCell(String.valueOf(totalKhata), valueBlack));

        areaCard.addCell(labelCell("Total Khasra", boldFont, labelGrey));
        areaCard.addCell(valueCell(String.valueOf(totalKhasra), valueBlack));

        Cell areaWrapper = new Cell()
            .add(areaCard)
            .setPadding(10)
            .setBorder(Border.NO_BORDER)
            .setBackgroundColor(cardBg);

        mainLayout.addCell(areaWrapper);
        document.add(mainLayout);

        // ================= SOIL SUMMARY =================

        if (soilSummary != null && !soilSummary.isEmpty()) {
            document.add(new Paragraph("\n"));

            // Section title
            document.add(
                new Paragraph("SOIL AREA SUMMARY")
                    .setFont(boldFont)
                    .setFontSize(14)
                    .setFontColor(headerBlue)
            );

            // -------- CULTIVABLE SOIL --------
            addSoilSection(
                document,
                soilSummary,
                "Cultivable",
                "Cultivable Soil",
                cultivableBg,
                boldFont,
                regularFont
            );

            addSoilSection(
                document,
                soilSummary,
                "Non-Cultivable",
                "Non-Cultivable Soil",
                nonCultBg,
                boldFont,
                regularFont
            );
        }
        // ================= END SOIL SUMMARY =================
        document.close();
    }

 
    private void addSoilSection(
        Document document,
        List<Map<String, Object>> soilSummary,
        String cultivableValue,
        String sectionTitle,
        Color rowBg,
        PdfFont boldFont,
        PdfFont regularFont
    ) {

        document.add(
            new Paragraph(sectionTitle)
                .setFont(boldFont)
                .setFontSize(12)
                .setMarginTop(14)
        );

        //Table table = new Table(new float[]{6, 2, 2});
        Table table = new Table(new float[]{5, 3, 2, 2});
        table.setWidth(UnitValue.createPercentValue(65));

        // ===== HEADER =====
        table.addHeaderCell(
            new Cell().add(new Paragraph("Soil Type").setFont(boldFont))
                .setBackgroundColor(new DeviceRgb(235, 242, 250))
        );

        table.addHeaderCell(
            new Cell().add(new Paragraph("Irrigable").setFont(boldFont))
                .setBackgroundColor(new DeviceRgb(235, 242, 250))
                .setTextAlignment(TextAlignment.CENTER)
        );

        table.addHeaderCell(
            new Cell().add(new Paragraph("Kanal").setFont(boldFont))
                .setBackgroundColor(new DeviceRgb(235, 242, 250))
                .setTextAlignment(TextAlignment.CENTER)
        );
        table.addHeaderCell(
            new Cell().add(new Paragraph("Marla").setFont(boldFont))
                .setBackgroundColor(new DeviceRgb(235, 242, 250))
                .setTextAlignment(TextAlignment.CENTER)
        );

        boolean hasData = false;

        BigDecimal totalKanal = BigDecimal.ZERO;
        BigDecimal totalMarla = BigDecimal.ZERO;

        for (Map<String, Object> row : soilSummary) {
            String type = String.valueOf(row.get("cultivableType"));
            if (!cultivableValue.equalsIgnoreCase(type)) {
                continue;
            }

            hasData = true;

            BigDecimal kanal = new BigDecimal(String.valueOf(row.get("totalKanal")));
            BigDecimal marla = new BigDecimal(String.valueOf(row.get("totalMarla")));
            String irrigableType = String.valueOf(row.get("irrigableType"));

            totalKanal = totalKanal.add(kanal);
            totalMarla = totalMarla.add(marla);

            table.addCell(
                new Cell()
                    .add(new Paragraph(String.valueOf(row.get("soilName")))
                    .setFont(regularFont))
                    .setBackgroundColor(rowBg)
            );

            table.addCell(
                new Cell()
                    .add(new Paragraph(irrigableType))
                    .setBackgroundColor(rowBg)
                    .setTextAlignment(TextAlignment.CENTER)
            );

            table.addCell(
                new Cell()
                    .add(new Paragraph(kanal.toPlainString()))
                    .setBackgroundColor(rowBg)
                    .setTextAlignment(TextAlignment.CENTER)
            );

            table.addCell(
                new Cell()
                    .add(new Paragraph(marla.toPlainString()))
                    .setBackgroundColor(rowBg)
                    .setTextAlignment(TextAlignment.CENTER)
            );
        }

        // ===== NORMALIZE TOTAL =====
        if (totalMarla.compareTo(new BigDecimal("20")) >= 0) {
            BigDecimal extraKanal = totalMarla.divideToIntegralValue(new BigDecimal("20"));
            totalMarla = totalMarla.remainder(new BigDecimal("20"));
            totalKanal = totalKanal.add(extraKanal);
        }

        // ===== TOTAL ROW =====
        if (hasData) {

            table.addCell(
                new Cell()
                    .add(new Paragraph("TOTAL").setFont(boldFont))
                    .setBackgroundColor(rowBg)
            );
            table.addCell(
                new Cell()
                    .add(new Paragraph("-"))
                    .setBackgroundColor(rowBg)
                    .setTextAlignment(TextAlignment.CENTER)
            );
            table.addCell(
                new Cell()
                    .add(new Paragraph(totalKanal.toPlainString()).setFont(boldFont))
                    .setBackgroundColor(rowBg)
                    .setTextAlignment(TextAlignment.CENTER)
            );
            table.addCell(
                new Cell()
                    .add(new Paragraph(totalMarla.toPlainString()).setFont(boldFont))
                    .setBackgroundColor(rowBg)
                    .setTextAlignment(TextAlignment.CENTER)
            );
            document.add(table);
        }
    }

    public static List<ExportColumn> flattenColumnsSafe(List<ExportColumn> columns) {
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

    public static int countLeafColumns(ExportColumn col) {
        if (col.getColumns() == null || col.getColumns().isEmpty()) {
            return 1;
        }
        int count = 0;
        for (ExportColumn c : col.getColumns()) {
            count += countLeafColumns(c);
        }
        return count;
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
