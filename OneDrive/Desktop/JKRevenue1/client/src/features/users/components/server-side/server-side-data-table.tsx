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

/* ─────────────────────────────────────────────────────────────────────────────
   ROLE CONFIG
   Maps every role code → display label + colours (light & dark safe via
   Tailwind's bg/text utilities so they adapt to the app's colour scheme).
───────────────────────────────────────────────────────────────────────────── */

const ROLE_CONFIG: Record<
  string,
  { label: string; dot: string; bg: string; text: string }
> = {
  "MASTER ADMIN": {
    label: "MASTER ADMIN",
    dot: "bg-orange-500",
    bg: "bg-orange-50   dark:bg-orange-950/40",
    text: "text-orange-700 dark:text-orange-400",
  },
  "SUPER ADMIN": {
    label: "SUPER ADMIN",
    dot: "bg-amber-500",
    bg: "bg-amber-50    dark:bg-amber-950/40",
    text: "text-amber-700  dark:text-amber-400",
  },
  "DISTRICT ADMIN": {
    label: "DISTRICT ADMIN",
    dot: "bg-blue-500",
    bg: "bg-blue-50     dark:bg-blue-950/40",
    text: "text-blue-700   dark:text-blue-400",
  },
  "TEHSILDAR": {
    label: "TEHSILDAR",
    dot: "bg-violet-500",
    bg: "bg-violet-50   dark:bg-violet-950/40",
    text: "text-violet-700 dark:text-violet-400",
  },
  "NAIB TEHSILDAR": {
    label: "NAIB TEHSILDAR",
    dot: "bg-pink-500",
    bg: "bg-pink-50     dark:bg-pink-950/40",
    text: "text-pink-700   dark:text-pink-400",
  },
  "GIRDAWAR": {
    label: "GIRDAWAR",
    dot: "bg-pink-500",
    bg: "bg-pink-50     dark:bg-pink-950/40",
    text: "text-pink-700   dark:text-pink-400",
  },
  "PATWARI": {
    label: "PATWARI",
    dot: "bg-teal-500",
    bg: "bg-teal-50     dark:bg-teal-950/40",
    text: "text-teal-700   dark:text-teal-400",
  },
  "SDM": {
    label: "SDM",
    dot: "bg-indigo-500",
    bg: "bg-indigo-50   dark:bg-indigo-950/40",
    text: "text-indigo-700 dark:text-indigo-400",
  },
}

/* ─────────────────────────────────────────────────────────────────────────────
   AVATAR PALETTES  – deterministic colour from name chars
───────────────────────────────────────────────────────────────────────────── */

const AVATAR_PALETTES = [
  "bg-blue-100   text-blue-700   dark:bg-blue-900/50   dark:text-blue-300",
  "bg-emerald-100 text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-300",
  "bg-orange-100 text-orange-700 dark:bg-orange-900/50 dark:text-orange-300",
  "bg-violet-100 text-violet-700 dark:bg-violet-900/50 dark:text-violet-300",
  "bg-rose-100   text-rose-700   dark:bg-rose-900/50   dark:text-rose-300",
  "bg-teal-100   text-teal-700   dark:bg-teal-900/50   dark:text-teal-300",
  "bg-amber-100  text-amber-700  dark:bg-amber-900/50  dark:text-amber-300",
  "bg-sky-100    text-sky-700    dark:bg-sky-900/50    dark:text-sky-300",
]

function avatarPalette(name: string) {
  const code =
    (name?.charCodeAt(0) ?? 0) + (name?.charCodeAt(name.length - 1) ?? 0)
  return AVATAR_PALETTES[code % AVATAR_PALETTES.length]
}

function getInitials(row: Record<string, any>) {
  const f = (row.firstname ?? row.name ?? "?")[0] ?? "?"
  const l = (row.lastname ?? "")[0] ?? ""
  return (f + l).toUpperCase()
}

/* ─────────────────────────────────────────────────────────────────────────────
   SMALL UI COMPONENTS
───────────────────────────────────────────────────────────────────────────── */

/** Circular avatar with initials */
function Avatar({ row }: { row: Record<string, any> }) {
  const name = `${row.firstname ?? ""}${row.lastname ?? ""}`
  const palette = avatarPalette(name)
  return (
    <span
      className={`
        inline-flex h-7 w-7 shrink-0 items-center justify-content
        items-center justify-center rounded-full text-[11px] font-bold
        select-none ${palette}
      `}
      aria-hidden
    >
      {getInitials(row)}
    </span>
  )
}

/** Role badge pill */
function RoleBadge({ role }: { role: string }) {
  const cfg = ROLE_CONFIG[role] ?? {
    label: role ?? "—",
    dot: "bg-slate-400",
    bg: "bg-slate-100 dark:bg-slate-800",
    text: "text-slate-600 dark:text-slate-400",
  }
  return (
    <span
      className={`
        inline-flex items-center gap-1.5 whitespace-nowrap
        rounded-full px-2.5 py-0.5 text-[11px] font-semibold
        tracking-wide ${cfg.bg} ${cfg.text}
      `}
    >
      <span className={`h-1.5 w-1.5 rounded-full ${cfg.dot}`} aria-hidden />
      {cfg.label}
    </span>
  )
}

/** Active / Inactive status pill */
function StatusPill({ active }: { active: boolean }) {
  return active ? (
    <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[11px] font-semibold text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-400">
      <span className="h-1.5 w-1.5 rounded-full bg-emerald-500" aria-hidden />
      Active
    </span>
  ) : (
    <span className="inline-flex items-center gap-1.5 rounded-full bg-red-50 px-2.5 py-0.5 text-[11px] font-semibold text-red-700 dark:bg-red-950/40 dark:text-red-400">
      <span className="h-1.5 w-1.5 rounded-full bg-red-500" aria-hidden />
      Inactive
    </span>
  )
}

/* ─────────────────────────────────────────────────────────────────────────────
   TYPES
───────────────────────────────────────────────────────────────────────────── */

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

/* ─────────────────────────────────────────────────────────────────────────────
   COLUMN CELL RENDERERS
   Centralised map: column key → custom cell renderer.
   Falls through to the default plain-text renderer if not listed here.
───────────────────────────────────────────────────────────────────────────── */

type CellRenderer = (value: any, row: DataRow) => React.ReactNode

const CUSTOM_CELLS: Record<string, CellRenderer> = {
  /* Name column – avatar + full name stacked with username */
  name: (value, row) => (
    <div className="flex items-center gap-2.5 min-w-0">
      <Avatar row={row} />
      <div className="min-w-0">
        <p className="truncate text-sm font-medium leading-none text-foreground">
          {value}
        </p>
        {row.username && (
          <p className="mt-0.5 truncate text-[11px] text-muted-foreground">
            @{row.username}
          </p>
        )}
      </div>
    </div>
  ),

  /* Role column */
  role: (value) => <RoleBadge role={value} />,

  /* isactive column */
  isactive: (value) => <StatusPill active={Boolean(value)} />,

  /* Mobile */
  mobile: (value) => (
    <span className="font-mono text-[13px] tracking-wide">{value}</span>
  ),
}

/* ─────────────────────────────────────────────────────────────────────────────
   MAIN COMPONENT
───────────────────────────────────────────────────────────────────────────── */

export function ServerSideDataTable({
  fetchData,
  showActions = true,
}: DataTableProps) {
  const { setOpen, setCurrentRow } = useGenericDialog<DataRow>()

  const [data, setData] = useState<DataRow[]>([])
  const [total, setTotal] = useState(0)
  const [columns, setColumns] = useState<ColumnDef<DataRow>[]>([])

  const [rowSelection, setRowSelection] = useState({})
  const [columnVisibility, setColumnVisibility] = useState<VisibilityState>({
    id: false,
    districtid: false,
    tehsilid: false,
    villageid: false,
    username: false,
    firstname: false,
    middlename: false,
    lastname: false,
    createdon: false,
    updatedon: false,
  })

  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([])
  const [globalFilter, setGlobalFilter] = useState("")
  const [debouncedGlobalFilter, setDebouncedGlobalFilter] = useState("")
  const [sorting, setSorting] = useState<SortingState>([])
  const [pageIndex, setPageIndex] = useState(0)
  const [pageSize, setPageSize] = useState(10)

  /* debounce search */
  useEffect(() => {
    const t = setTimeout(() => setDebouncedGlobalFilter(globalFilter), 500)
    return () => clearTimeout(t)
  }, [globalFilter])

  /* fetch */
  useEffect(() => {
    const roleFilter = columnFilters.find((f) => f.id === "role")
      ?.value as string[] | undefined
    const isActiveFilter = columnFilters.find((f) => f.id === "isactive")
      ?.value as boolean[] | undefined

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

      /* ── Actions column ── */
      if (showActions) {
        generatedColumns.push({
          id: "actions",
          size: 65,
          meta: { sticky: "left" },
          header: "Action",
          cell: ({ row }) => (
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button variant="ghost" className="flex h-8 w-8 p-0">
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

      /* ── S.No column ── */
      generatedColumns.push({
        accessorKey: "sno",
        size: 50,
        minSize: 50,
        maxSize: 60,
        header: "S.No.",
        cell: ({ row, table }) => {
          const { pageIndex, pageSize } = table.getState().pagination
          return row.index + 1 + pageIndex * pageSize
        },
      })

      /* ── Dynamic columns ── */
      generatedColumns.push(
        ...res.columns
          // Skip columns that are absorbed into composite cells or already added
          .filter((col) => col !== "isactive")
          .map((col): ColumnDef<DataRow> => {
            const isVillage = col === "village"
            const isEmail = col === "email"
            const isMobile = col === "mobile"
            const isName = col === "name" || col === "firstname"
            const isDistrict = col === "district"
            const isRole = col === "role"

            const customRenderer = CUSTOM_CELLS[col]

            return {
              accessorKey: col,

              size: isName
                ? 220
                : isDistrict
                  ? 200
                  : isRole
                    ? 150
                    : isVillage
                      ? 280
                      : isEmail
                        ? 250
                        : isMobile
                          ? 130
                          : 160,

              minSize: isName
                ? 180
                : isDistrict
                  ? 160
                  : isRole
                    ? 130
                    : isVillage
                      ? 240
                      : isEmail
                        ? 200
                        : isMobile
                          ? 110
                          : 120,

              maxSize: isName
                ? 280
                : isDistrict
                  ? 260
                  : isRole
                    ? 180
                    : isVillage
                      ? 320
                      : isEmail
                        ? 280
                        : isMobile
                          ? 140
                          : 300,

              header: ({ column }) => (
                <DataTableColumnHeader
                  column={column}
                  title={col.charAt(0).toUpperCase() + col.slice(1)}
                />
              ),

              cell: ({ getValue, row }) => {
                const value = getValue()
                if (customRenderer) {
                  return (
                    <div className="w-full">
                      {customRenderer(value, row.original)}
                    </div>
                  )
                }
                // default plain text
                return (
                  <div className="w-full break-words whitespace-normal text-[13px]">
                    {String(value ?? "")}
                  </div>
                )
              },
            }
          })
      )

      /* ── isactive status column ── */
      generatedColumns.push({
        accessorKey: "isactive",
        size: 110,
        minSize: 100,
        maxSize: 120,
        header: ({ column }) => (
          <DataTableColumnHeader column={column} title="Status" />
        ),
        cell: ({ getValue }) => <StatusPill active={Boolean(getValue())} />,
      })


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
    showActions,
  ])

  /* table instance */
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

  /* render */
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
            filters: { role: [], isactive: [] },
          })
          exportToExcel(res.data, "users.xlsx")
        }}
        onExportPDF={async () => {
          const res = await fetchData({
            pageIndex: 0,
            pageSize: total,
            sorting,
            globalFilter,
            filters: { role: [], isactive: [] },
          })
          exportToPDF(res.columns, res.data, "users.pdf")
        }}
      />

      <div className="overflow-x-auto rounded-md border border-gray-300 dark:border-zinc-700">
        <Table
          className="
            w-full table-fixed border-collapse
            [&_th]:border-b [&_th]:border-r [&_th:last-child]:border-r-0
            [&_th]:border-gray-300 dark:[&_th]:border-zinc-700
            [&_td]:border-b [&_td]:border-r [&_td:last-child]:border-r-0
            [&_td]:border-gray-200 dark:[&_td]:border-zinc-700
            [&_thead]:bg-gray-100 dark:[&_thead]:bg-zinc-800
            [&_tbody_tr:nth-child(even)]:bg-gray-50
            dark:[&_tbody_tr:nth-child(even)]:bg-zinc-900
            [&_tbody_tr:hover]:bg-gray-100
            dark:[&_tbody_tr:hover]:bg-zinc-800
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
                      left:
                        header.column.columnDef.meta?.sticky === "left"
                          ? 0
                          : undefined,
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
                        left:
                          cell.column.columnDef.meta?.sticky === "left"
                            ? 0
                            : undefined,
                      }}
                      className={`
                        px-3 py-2 align-middle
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