package org.bisag.JKRevenue.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;

public class PdfHeaderFooterEventHandler implements IEventHandler {

    private final PdfFont headerFont;
    private final PdfFont footerFont;
    private final String locationLine;


      public PdfHeaderFooterEventHandler(PdfFont headerFont, PdfFont footerFont,String locationLine) {
            this.headerFont = headerFont;
            this.footerFont = footerFont;
            this.locationLine = locationLine;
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

            float pageCenterX = pageSize.getWidth() / 2;

            // ================= HEADER =================

            String title = "Jamabandi Report";
            float titleFontSize = 11;

            float titleWidth =
                        headerFont.getWidth(title, titleFontSize);

            canvas.beginText()
                  .setFontAndSize(headerFont, titleFontSize)
                  .moveText(pageCenterX - titleWidth / 2, pageSize.getTop() - 18)
                  .showText(title)
                  .endText();

            // ---- LOCATION LINE ----
            if (locationLine != null && !locationLine.isBlank()) {

                  float locFontSize = 9;
                  float locWidth =
                        footerFont.getWidth(locationLine, locFontSize);

                  canvas.beginText()
                        .setFontAndSize(footerFont, locFontSize)
                        .moveText(pageCenterX - locWidth / 2, pageSize.getTop() - 32)
                        .showText(locationLine)
                        .endText();
            }

            // ---- HEADER SEPARATOR LINE ----
            // canvas.moveTo(pageSize.getLeft() + 30, pageSize.getTop() - 38)
            //       .lineTo(pageSize.getRight() - 30, pageSize.getTop() - 38)
            //       .stroke();

            // ================= FOOTER =================

            String date = LocalDate.now()
                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

            canvas.beginText()
                  .setFontAndSize(footerFont, 8)
                  .moveText(pageSize.getLeft() + 20, pageSize.getBottom() + 15)
                  .showText("Generated on: " + date)
                  .endText();

            canvas.beginText()
                  .setFontAndSize(footerFont, 8)
                  .moveText(pageSize.getRight() - 110, pageSize.getBottom() + 15)
                  .showText("Page " + pageNumber + " of " + totalPages)
                  .endText();

            canvas.release();
      }

 
}
