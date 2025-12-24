import * as XLSX from "xlsx"
import jsPDF from "jspdf"
import autoTable from "jspdf-autotable"

/* ================= EXCEL ================= */
export function exportToExcel<T>(
    data: T[],
    fileName = "export.xlsx"
) {
    const worksheet = XLSX.utils.json_to_sheet(data)
    const workbook = XLSX.utils.book_new()

    XLSX.utils.book_append_sheet(workbook, worksheet, "Sheet1")
    XLSX.writeFile(workbook, fileName)
}

/* ================= PDF ================= */
export function exportToPDF<T>(
  columns: string[],
  data: T[],
  fileName = "export.pdf"
) {
  const doc = new jsPDF({
    orientation: "landscape",
    unit: "mm",
    format: "a4",
  })

  const pageWidth = doc.internal.pageSize.getWidth()
  const marginX = 10
  const tableWidth = pageWidth - marginX * 2

  const body = data.map((row: any) =>
    columns.map((col) => String(row[col] ?? ""))
  )

  autoTable(doc, {
    head: [columns],
    body,

    startY: 20,
    margin: { left: marginX, right: marginX },
    tableWidth,

    styles: {
      fontSize: 9,
      cellPadding: 3,
      overflow: "linebreak",
      valign: "middle",
    },

    headStyles: {
      fillColor: [240, 240, 240],
      textColor: 20,
      fontStyle: "bold",
      halign: "center",
    },

    bodyStyles: {
      halign: "left",
    },

    // ✅ FIXED COLUMN WIDTH CALCULATION
    columnStyles: columns.reduce((acc: any, _, index) => {
      acc[index] = {
        cellWidth: tableWidth / columns.length,
      }
      return acc
    }, {}),

    pageBreak: "auto",
    rowPageBreak: "avoid",
  })

  doc.save(fileName)
}
