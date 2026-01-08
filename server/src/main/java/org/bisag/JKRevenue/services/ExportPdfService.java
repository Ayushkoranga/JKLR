package org.bisag.JKRevenue.services;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;

import lombok.AllArgsConstructor;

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

    public void exportPdfWithGroupedHeaders(ExportRequest req, List<Map<String, Object>> data, OutputStream os ) throws Exception {
         
        PdfWriter writer = new PdfWriter(os);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.LEGAL.rotate());
        document.setMargins(40, 20, 35, 20); // extra space for header & footer

        PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

        // REGISTER HEADER + FOOTER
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

        
        float[] columnWidths = new float[] {
            4, 10, 6, 6, 6, 5, 6, 4, 4,
            5, 5, 6, 8, 9, 8, 4, 4, 5
        };

        Table table = new Table(UnitValue.createPercentArray(columnWidths)).useAllAvailableWidth();
        table.setFixedLayout();
        table.setSkipFirstHeader(false); 
        //table.setKeepTogether(true);

        for (ExportColumn col : columns) {
            int span = countLeafColumns(col);

            Cell cell = new Cell(1, span)
                    .add(new Paragraph(col.getHeader())
                            .setFont(boldFont)
                            .setFontSize(9)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBackgroundColor(headerDark)
                    .setBorder(new SolidBorder(1));

            table.addHeaderCell(cell);
        }

        for (ExportColumn group : columns) {
            int span = countLeafColumns(group);
            String title = "";

            if (group.getColumns() != null && !group.getColumns().isEmpty()) {
                title = group.getColumns().get(0).getHeader();
            }

            Cell cell = new Cell(1, span)
                    .add(new Paragraph(title)
                            .setFont(boldFont)
                            .setFontSize(9)
                            .setTextAlignment(TextAlignment.CENTER))
                    .setBackgroundColor(headerDark)
                    .setBorder(new SolidBorder(1));

            table.addHeaderCell(cell);
        }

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
                Object val = row.get(col.getAccessorKey());
                String text = val == null ? "" : val.toString();
                Cell cell = new Cell()
                        .add(new Paragraph(text)
                                .setFont(font)
                                .setFontSize(8.5f))
                        .setVerticalAlignment(VerticalAlignment.MIDDLE)
                        .setTextAlignment(TextAlignment.LEFT);

                // Background
                if (bgColor != null) {
                    cell.setBackgroundColor(bgColor);
                }

                // Vertical borders always
                cell.setBorderLeft(new SolidBorder(0.5f));
                cell.setBorderRight(new SolidBorder(0.5f));

                // Horizontal borders only for totals
                if (bgColor != null) {
                    cell.setBorderTop(new SolidBorder(borderWidth));
                    cell.setBorderBottom(new SolidBorder(borderWidth));
                } else {
                    cell.setBorderTop(Border.NO_BORDER);
                    cell.setBorderBottom(Border.NO_BORDER);
                }

                table.addCell(cell);
            }
        }
        document.add(table);
        document.close();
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
    
}
