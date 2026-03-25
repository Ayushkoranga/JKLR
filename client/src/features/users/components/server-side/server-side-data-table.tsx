"use client"

import { useEffect, useState } from "react"
import {
  type ColumnDef,
  type ColumnFiltersState,
  type SortingState,
  type VisibilityState,
  flexRender,
  getCoreRowModel,
  useReactTable,
} from "@tanstack/react-table"

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table"

import { exportToExcel, exportToPDF } from "@/utils/export"
import { useGenericDialog } from "./GenericDialogProvider"
import { GenerticDataTableToolbar } from "./GenerticDataTableToolbar"
import { DataTableColumnHeader } from "../data-table-column-header"
import { DataTablePagination } from "../data-table-pagination"

import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuShortcut,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"

import { Button } from "@/components/ui/button"
import { DotsHorizontalIcon } from "@radix-ui/react-icons"
import { IconEdit, IconTrash } from "@tabler/icons-react"

/* ---------------- TYPES ---------------- */

type DataRow = Record<string, any>

interface ServerData {
  data: DataRow[]
  total: number
  columns: string[]
}

export type Filter = {
  role: string[]
  isactive: boolean[]
}

interface DataTableProps {
  fetchData: (params: {
    pageIndex: number
    pageSize: number
    sorting: SortingState
    filters: Filter
    globalFilter: string
  }) => Promise<ServerData>
  showActions?: boolean  
}

/* ---------------- COMPONENT ---------------- */

export function ServerSideDataTable({
  fetchData,
  showActions = true,
}: DataTableProps) {
  const { setOpen, setCurrentRow } = useGenericDialog<DataRow>()

  const [data, setData] = useState<DataRow[]>([])
  const [total, setTotal] = useState(0)
  const [columns, setColumns] = useState<ColumnDef<DataRow>[]>([])

  const [rowSelection, setRowSelection] = useState({})
  const [columnVisibility, setColumnVisibility] =
    useState<VisibilityState>({
      id: false,
      districtid: false,
      tehsilid: false,
      villageid: false,
      isactive: false
    })

  const [columnFilters, setColumnFilters] =
    useState<ColumnFiltersState>([])
  const [globalFilter, setGlobalFilter] = useState("")
  const [debouncedGlobalFilter, setDebouncedGlobalFilter] =
    useState("")
  const [sorting, setSorting] = useState<SortingState>([])
  const [pageIndex, setPageIndex] = useState(0)
  const [pageSize, setPageSize] = useState(10)

  /* ---------------- debounce search ---------------- */

  useEffect(() => {
    const t = setTimeout(
      () => setDebouncedGlobalFilter(globalFilter),
      500
    )
    return () => clearTimeout(t)
  }, [globalFilter])

  /* ---------------- fetch data ---------------- */

  useEffect(() => {
    const roleFilter = columnFilters.find(
      (f) => f.id === "role"
    )?.value as string[] | undefined

    // console.log('roleFilter', roleFilter)

    const isActiveFilter = columnFilters.find(
      (f) => f.id === "isactive"
    )?.value as boolean[] | undefined

    // console.log('isActiveFilter', isActiveFilter)

    fetchData({
      pageIndex,
      pageSize,
      sorting,
      filters: {
        role: roleFilter ?? [],
        isactive: isActiveFilter ?? [],
      },
      globalFilter: debouncedGlobalFilter,
    }).then((res) => {
      setData(res.data)
      setTotal(res.total)

      if (!res.columns?.length) return

      const generatedColumns: ColumnDef<DataRow>[] = []

      /* -------- Actions column -------- */
      if (showActions) {
        generatedColumns.push({
          id: "actions",
          size: 65,
          meta: { sticky: "left" },
          header: "Action",
          cell: ({ row }) => (
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button
                  variant="ghost"
                  className="flex h-8 w-8 p-0"
                >
                  <DotsHorizontalIcon className="h-4 w-4" />
                </Button>
              </DropdownMenuTrigger>

              <DropdownMenuContent align="end">
                <DropdownMenuItem
                  onClick={() => {
                    setCurrentRow(row.original)
                    setOpen("edit")
                  }}
                >
                  Edit
                  <DropdownMenuShortcut>
                    <IconEdit size={16} />
                  </DropdownMenuShortcut>
                </DropdownMenuItem>

                <DropdownMenuSeparator />

                <DropdownMenuItem
                  onClick={(e) => {
                    e.stopPropagation()
                    setCurrentRow(row.original)
                    setOpen("delete")
                  }}
                  className="text-red-500 focus:text-red-500"
                >
                  Delete
                  <DropdownMenuShortcut>
                    <IconTrash size={16} />
                  </DropdownMenuShortcut>
                </DropdownMenuItem>

              </DropdownMenuContent>
            </DropdownMenu>
          ),
        })
      }

      /* -------- S.No column -------- */
      generatedColumns.push({
        accessorKey: "sno",
        size: 50,
        minSize: 50,
        maxSize: 60,
        header: "S.No.",
        cell: ({ row, table }) => {
          const { pageIndex, pageSize } =
            table.getState().pagination
          return row.index + 1 + pageIndex * pageSize
        },
      })

      /* -------- Dynamic columns -------- */
      generatedColumns.push(
        ...res.columns.map(
          (col): ColumnDef<DataRow> => {
            const isVillage = col === "village"
            const isEmail = col === "email"
            const isMobile = col === "mobile"

            return {
              accessorKey: col,

              size: isVillage ? 280 : isEmail ? 250 : isMobile ? 120 : 160,
              minSize: isVillage ? 240 : isEmail ? 250 : isMobile ? 120 : 120,
              maxSize: isVillage ? 320 : isEmail ? 250 : isMobile ? 130 : 300,

              header: ({ column }) => (
                <DataTableColumnHeader
                  column={column}
                  title={col.charAt(0).toUpperCase() + col.slice(1)}
                />
              ),

              cell: ({ getValue }) => (
                <div className="w-full break-words whitespace-normal">
                  {String(getValue() ?? "")}
                </div>
              ),
            }
          }
        )
      )


      setColumns(generatedColumns)
    })
  }, [
    pageIndex,
    pageSize,
    sorting,
    columnFilters,
    debouncedGlobalFilter,
    fetchData,
    setCurrentRow,
    setOpen,
  ])

  /* ---------------- table ---------------- */

  const table = useReactTable<DataRow>({
    data,
    columns,
    getCoreRowModel: getCoreRowModel(),
    columnResizeMode: "onChange",
    pageCount: Math.ceil(total / pageSize),
    manualPagination: true,
    manualSorting: true,
    manualFiltering: true,
    manualGlobalFilter: true,
    state: {
      sorting,
      columnVisibility,
      rowSelection,
      columnFilters,
      globalFilter,
      pagination: { pageIndex, pageSize },
    },
    onPaginationChange: (updater) => {
      const next =
        typeof updater === "function"
          ? updater({ pageIndex, pageSize })
          : updater
      setPageIndex(next.pageIndex ?? 0)
      setPageSize(next.pageSize ?? 10)
    },
    onRowSelectionChange: setRowSelection,
    onSortingChange: setSorting,
    onColumnFiltersChange: setColumnFilters,
    onGlobalFilterChange: setGlobalFilter,
    onColumnVisibilityChange: setColumnVisibility,
  })

  /* ---------------- render ---------------- */

  return (
    <div className="space-y-4">
      <GenerticDataTableToolbar
        table={table}
        onExportExcel={async () => {
          const res = await fetchData({
            pageIndex: 0,
            pageSize: total,
            sorting,
            globalFilter,
            filters: {
              role: [],
              isactive: []
            }
          })
          exportToExcel(res.data, "users.xlsx")
        }}
        onExportPDF={async () => {
          const res = await fetchData({
            pageIndex: 0,
            pageSize: total,
            sorting,
            globalFilter,
            filters: {
              role: [],
              isactive: []
            }
          })
          exportToPDF(res.columns, res.data, "users.pdf")
        }}
      />

      <div className="overflow-x-auto rounded-md border border-gray-300 dark:border-zinc-700">
        <Table
          className="
    w-full table-fixed border-collapse

    /* header vertical lines */
    [&_th]:border-b
    [&_th]:border-r
    [&_th:last-child]:border-r-0
    [&_th]:border-gray-300
    dark:[&_th]:border-zinc-700

    /* body vertical lines */
    [&_td]:border-b
    [&_td]:border-r
    [&_td:last-child]:border-r-0
    [&_td]:border-gray-200
    dark:[&_td]:border-zinc-700

    /* header background */
    [&_thead]:bg-gray-100
    dark:[&_thead]:bg-zinc-800

    /* zebra rows */
    [&_tbody_tr:nth-child(even)]:bg-gray-50
    dark:[&_tbody_tr:nth-child(even)]:bg-zinc-900

    /* hover */
    [&_tbody_tr:hover]:bg-gray-100
    dark:[&_tbody_tr:hover]:bg-zinc-800

    /* wrapping */
    [&_td]:break-words [&_td]:whitespace-normal
  "
        >

          <TableHeader>
            {table.getHeaderGroups().map((group) => (
              <TableRow key={group.id}>
                {group.headers.map((header) => (
                  <TableHead
                    key={header.id}
                    style={{
                      width: header.getSize(),
                      left: header.column.columnDef.meta?.sticky === "left" ? 0 : undefined,
                    }}
                    className={`
    px-3 py-2 text-left
    ${header.column.columnDef.meta?.sticky === "left"
                        ? "sticky left-0 z-20 bg-gray-100 dark:bg-zinc-800"
                        : ""
                      }
  `}
                  >

                    {flexRender(
                      header.column.columnDef.header,
                      header.getContext()
                    )}
                  </TableHead>
                ))}
              </TableRow>
            ))}
          </TableHeader>

          <TableBody>
            {table.getRowModel().rows.length ? (
              table.getRowModel().rows.map((row) => (
                <TableRow key={row.id}>
                  {row.getVisibleCells().map((cell) => (
                    <TableCell
                      key={cell.id}
                      style={{
                        width: cell.column.getSize(),
                        left: cell.column.columnDef.meta?.sticky === "left" ? 0 : undefined,
                      }}
                      className={`
    px-3 py-2 align-top
    ${cell.column.columnDef.meta?.sticky === "left"
                          ? "sticky left-0 z-10 bg-white dark:bg-zinc-900"
                          : ""
                        }
  `}
                    >

                      {flexRender(
                        cell.column.columnDef.cell,
                        cell.getContext()
                      )}
                    </TableCell>
                  ))}
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell
                  colSpan={columns.length}
                  className="h-24 text-center"
                >
                  No results.
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </div>

      <DataTablePagination table={table} totalRows={total} />
    </div>
  )
}
