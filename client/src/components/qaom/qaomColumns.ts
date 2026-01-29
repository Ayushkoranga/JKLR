import type { ColumnDef } from "@tanstack/react-table"

export interface Qaom {
  qaomId: string
  qaomNameE: string
}

export const qaomColumns: ColumnDef<Qaom>[] = [
  {
    accessorKey: "qaomId",
    header: "S.No",
    enableSorting: false,
    cell: ({ row, table }) => {
      const pageIndex = table.getState().pagination.pageIndex
      const pageSize = table.getState().pagination.pageSize
      return pageIndex * pageSize + row.index + 1
    }
  },
  {
    accessorKey: "qaomNameE",
    header: "Qaom Name (English)"
  }
]
