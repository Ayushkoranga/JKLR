package org.bisag.JKRevenue.services;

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
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.BaseDirection;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.io.font.PdfEncodings;
import com.itextpdf.layout.element.Text;
 

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.ExportColumn;
import org.bisag.JKRevenue.DTO.ExportRequest;
import org.bisag.JKRevenue.reports.JamabandiDashboardSchema;
import org.bisag.JKRevenue.utils.PdfHeaderFooterEventHandler;
import org.springframework.stereotype.Service;

import com.itextpdf.io.font.constants.StandardFonts;

@Service
public class ExportPdfService {

    public void exportPdfWithGroupedHeaders(
            ExportRequest req,
            List<Map<String, Object>> data,
            OutputStream os
    ) throws Exception {

        PdfWriter writer = new PdfWriter(os);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.LEGAL.rotate());
        document.setMargins(40, 20, 35, 20);

        PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

        // ✅ Arabic-supporting font
        PdfFont arabicFont = PdfFontFactory.createFont(
                "fonts/NotoNaskhArabic-Regular.ttf",
                PdfEncodings.IDENTITY_H
        );

        // Header + Footer
        pdf.addEventHandler(
                PdfDocumentEvent.END_PAGE,
                new PdfHeaderFooterEventHandler(boldFont, regularFont)
        );

        Color headerDark = new DeviceRgb(200, 200, 200);
        Color headerLight = new DeviceRgb(220, 220, 220);
        Color khasraBlue = new DeviceRgb(220, 230, 250);
        Color khataGreen = new DeviceRgb(220, 245, 220);
        Color khewatOrange = new DeviceRgb(255, 235, 205);

        List<ExportColumn> columns = JamabandiDashboardSchema.columns();
        List<ExportColumn> flatColumns = flattenColumnsSafe(columns);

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

                // ONLY for khewat_no & khata_no
                if (
                    ("khewat_no".equals(col.getAccessorKey()) ||
                    "khata_no".equals(col.getAccessorKey()))
                    && value.contains("\n-\n")
                ) {

                    String[] parts = value.split("\n-\n", 2);

                    // NEW value (normal)
                    p.add(new Text(parts[0]).setFont(font));

                    // separator
                    p.add(new Text("\n-\n").setFont(font));

                    // OLD value (RED)
                    p.add(
                        new Text(parts[1])
                            .setFont(font)
                            .setFontColor(new DeviceRgb(200, 0, 0))
                    );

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
        document.close();
    }

    /* ================= HELPERS ================= */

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
}
