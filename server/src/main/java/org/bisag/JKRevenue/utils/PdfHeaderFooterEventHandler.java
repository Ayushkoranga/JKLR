package org.bisag.JKRevenue.utils;

import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PdfHeaderFooterEventHandler implements IEventHandler {

    private final PdfFont headerFont;
    private final PdfFont footerFont;

    public PdfHeaderFooterEventHandler(PdfFont headerFont, PdfFont footerFont) {
        this.headerFont = headerFont;
        this.footerFont = footerFont;
    }

    @Override
    public void handleEvent(Event event) {
        PdfDocumentEvent docEvent = (PdfDocumentEvent) event;
        PdfDocument pdfDoc = docEvent.getDocument();
        PdfPage page = docEvent.getPage();

        Rectangle pageSize = page.getPageSize();
        PdfCanvas canvas = new PdfCanvas(
                page.newContentStreamBefore(),
                page.getResources(),
                pdfDoc
        );

        int pageNumber = pdfDoc.getPageNumber(page);
        int totalPages = pdfDoc.getNumberOfPages();

        // HEADER
        canvas.beginText()
              .setFontAndSize(headerFont, 10)
              .moveText(pageSize.getWidth() / 2 - 60, pageSize.getTop() - 15)
              .showText("Jamabandi Report")
              .endText();

        canvas.moveTo(pageSize.getLeft() + 20, pageSize.getTop() - 22)
              .lineTo(pageSize.getRight() - 20, pageSize.getTop() - 22)
              .stroke();

        // FOOTER
        String date = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

        canvas.beginText()
              .setFontAndSize(footerFont, 8)
              .moveText(pageSize.getLeft() + 20, pageSize.getBottom() + 15)
              .showText("Generated on: " + date)
              .endText();

        canvas.beginText()
              .setFontAndSize(footerFont, 8)
              .moveText(pageSize.getRight() - 100, pageSize.getBottom() + 15)
              .showText("Page " + pageNumber + " of " + totalPages)
              .endText();

        canvas.release();
    }
}
