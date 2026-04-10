"use client"

/**
 * DataTable — A self-contained, reusable server-side data table.
 *
 * Drop-in usage:
 *
 *   <DataTable
 *     fetchData={fetchUsersFromServer}
 *     title="Users List"
 *     description="Manage your users and their roles here."
 *     filters={[
 *       { columnId: "role",     title: "Role",   options: roleOptions   },
 *       { columnId: "isactive", title: "Status", options: statusOptions },
 *     ]}
 *     hiddenColumns={["id", "districtid", "tehsilid", "villageid", "isactive"]}
 *     columnSizes={{ village: 280, email: 250, mobile: 120 }}
 *     onAdd={() => <YourAddDialog />}         // optional — renders Add button + dialog
 *     onEdit={(row, close) => <YourEditDialog />}   // optional
 *     onDelete={(row, close) => <YourDeleteDialog />} // optional
 *     hideAddButton={isDistrictAdmin}
 *     exportFileName="users"
 *   />
 *
 * Everything — state, dialogs, toolbar, pagination — lives here.
 * No provider, no context, no separate files needed.
 */

import {
    useEffect,
    useState,
    useCallback,
    useRef,
    type ReactNode,
} from "react"
import {
    type ColumnDef,
    type ColumnFiltersState,
    type SortingState,
    type VisibilityState,
    type ColumnOrderState,
    flexRender,
    getCoreRowModel,
    useReactTable,
} from "@tanstack/react-table"

// ─── shadcn/ui ───────────────────────────────────────────────────────────────
import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/components/ui/table"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import {
    DropdownMenu,
    DropdownMenuCheckboxItem,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuLabel,
    DropdownMenuSeparator,
    DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { Badge } from "@/components/ui/badge"
import {
    Select,
    SelectContent,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/components/ui/select"
import {
    Popover,
    PopoverContent,
    PopoverTrigger,
} from "@/components/ui/popover"
import {
    Command,
    CommandEmpty,
    CommandGroup,
    CommandInput,
    CommandItem,
    CommandList,
    CommandSeparator,
} from "@/components/ui/command"

// ─── icons ────────────────────────────────────────────────────────────────────
import { DotsHorizontalIcon, MixerHorizontalIcon } from "@radix-ui/react-icons"
import {
    ArrowUpDown,
    ArrowUp,
    ArrowDown,
    ChevronLeft,
    ChevronRight,
    ChevronsLeft,
    ChevronsRight,
    X,
    Check,
    PlusCircle,
    UserPlus,
    FileSpreadsheet,
    FileText,
    Edit,
    Trash2,
    EyeOff,
    Search,
    RefreshCw,
    Clock,
    GripVertical,
    Loader2,
    FilterX,
} from "lucide-react"

// ─── utils ────────────────────────────────────────────────────────────────────
import { cn } from "@/lib/utils"
import { exportToExcel, exportToPDF } from "@/utils/export"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/components/ui/tooltip"

/* ══════════════════════════════════════════════════════════════════════════════
   TYPES
══════════════════════════════════════════════════════════════════════════════ */

export type DataRow = Record<string, any>

export type FetchFilter = Record<string, any[]>

export interface FetchParams {
    pageIndex: number
    pageSize: number
    sorting: SortingState
    filters: FetchFilter
    globalFilter: string
}

export interface FetchResult {
    data: DataRow[]
    total: number
    columns: string[]
}

export interface FilterConfig {
    columnId: string
    title: string
    options: { value: string; label: string; icon?: ReactNode }[]
}

export interface DataTableProps {
    /** Async function that returns paginated data from your API */
    fetchData: (params: FetchParams) => Promise<FetchResult>

    /** Page header */
    title?: string
    description?: string

    /** Faceted filter configs (role, status, etc.) */
    filters?: FilterConfig[]

    /** Column IDs to hide by default */
    hiddenColumns?: string[]

    /** Per-column width overrides: { village: 280, email: 250 } */
    columnSizes?: Record<string, number>

    /**
     * Render prop for the Add dialog.
     * Receives `close` callback — call it to close the dialog.
     * Returning `undefined` hides the Add button entirely.
     */
    onAdd?: (close: () => void) => ReactNode

    /**
     * Render prop for the Edit dialog.
     * Receives the row data and a `close` callback.
     */
    onEdit?: (row: DataRow, close: () => void) => ReactNode

    /**
     * Render prop for the Delete dialog.
     * Receives the row data and a `close` callback.
     */
    onDelete?: (row: DataRow, close: () => void) => ReactNode

    /** Hides the Add button (e.g. for restricted roles) */
    hideAddButton?: boolean

    /** Base filename for Excel/PDF exports (no extension) */
    exportFileName?: string

    /** Extra class on the root wrapper */
    className?: string
}

/* ══════════════════════════════════════════════════════════════════════════════
   DESIGN TOKENS  (single source of truth — change here, reflects everywhere)
══════════════════════════════════════════════════════════════════════════════ */

const T = {
    // Surface
    surface: "bg-white dark:bg-zinc-950",
    surfaceRaised: "bg-slate-50/80 dark:bg-zinc-900/80",
    border: "border-slate-200 dark:border-zinc-800",

    // Header row
    theadBg: "bg-slate-50 dark:bg-zinc-900",
    theadText: "text-slate-500 dark:text-zinc-400 text-xs font-semibold uppercase tracking-wider",

    // Body rows
    rowBase: "bg-white dark:bg-zinc-950",
    rowEven: "bg-slate-50/60 dark:bg-zinc-900/60",
    rowHover: "hover:bg-blue-50/60 dark:hover:bg-blue-950/20",

    // Sticky column
    stickyHeader: "bg-slate-50 dark:bg-zinc-900",
    stickyOdd: "bg-white dark:bg-zinc-950",
    stickyEven: "bg-slate-50/60 dark:bg-zinc-900/60",
    stickyHover: "bg-blue-50/60 dark:bg-blue-950/20",

    // Text
    textPrimary: "text-slate-800 dark:text-zinc-100",
    textMuted: "text-slate-400 dark:text-zinc-500",

    // Accent
    accent: "text-blue-600 dark:text-blue-400",
    accentBg: "bg-blue-600 hover:bg-blue-700 dark:bg-blue-500",

    // Shadow
    stickyShadow: "shadow-[1px_0_0_0_rgba(0,0,0,0.06),4px_0_12px_-2px_rgba(0,0,0,0.04)]",
} as const

/* ══════════════════════════════════════════════════════════════════════════════
   STALE TIMER HOOK  [NEW]
   Ticks every 10 s and returns a human-readable "X ago" label.
══════════════════════════════════════════════════════════════════════════════ */

function useStaleTimer(lastFetchedAt: Date | null): string | null {
    const [, setTick] = useState(0)
    useEffect(() => {
        if (!lastFetchedAt) return
        const id = setInterval(() => setTick(t => t + 1), 10_000)
        return () => clearInterval(id)
    }, [lastFetchedAt])

    if (!lastFetchedAt) return null
    const s = Math.floor((Date.now() - lastFetchedAt.getTime()) / 1000)
    if (s < 10) return "just now"
    if (s < 60) return `${Math.floor(s / 10) * 10}s ago`
    if (s < 3600) return `${Math.floor(s / 60)}m ago`
    return `${Math.floor(s / 3600)}h ago`
}

/* ══════════════════════════════════════════════════════════════════════════════
   MAIN COMPONENT
══════════════════════════════════════════════════════════════════════════════ */

export function DataTable({
    fetchData,
    title,
    description,
    filters = [],
    hiddenColumns = [],
    columnSizes = {},
    onAdd,
    onEdit,
    onDelete,
    hideAddButton = false,
    exportFileName = "export",
    className,
}: DataTableProps) {

    /* ── data ─────────────────────────────────────────────────── */
    const [data, setData] = useState<DataRow[]>([])
    const [total, setTotal] = useState(0)
    const [columns, setColumns] = useState<ColumnDef<DataRow>[]>([])

    // isLoading  → true only on the very first fetch (no columns yet) → shows skeleton
    // isFetching → true on every subsequent fetch (page/sort/filter) → tbody fades softly
    const [isLoading, setIsLoading] = useState(false)
    const [isFetching, setIsFetching] = useState(false)

    // [NEW] Export progress state
    const [isExporting, setIsExporting] = useState(false)
    const [exportProgress, setExportProgress] = useState(0)

    // [NEW] Stale data tracking
    const [lastFetchedAt, setLastFetchedAt] = useState<Date | null>(null)
    const [autoRefresh, setAutoRefresh] = useState(false)

    // Guard so columns are built exactly once — rebuilding columns on every fetch
    // causes TanStack to remount all column instances, which is what creates the jerk.
    const columnsBuiltRef = useRef(false)

    /* ── table state ──────────────────────────────────────────── */
    const defaultVisibility = hiddenColumns.reduce<VisibilityState>(
        (acc, col) => ({ ...acc, [col]: false }),
        {}
    )
    const [columnVisibility, setColumnVisibility] = useState<VisibilityState>(defaultVisibility)
    const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([])
    const [columnOrder, setColumnOrder] = useState<ColumnOrderState>([])   // [NEW] column drag order
    const [sorting, setSorting] = useState<SortingState>([])
    const [globalFilter, setGlobalFilter] = useState("")
    const [debouncedSearch, setDebouncedSearch] = useState("")
    const [pageIndex, setPageIndex] = useState(0)
    const [pageSize, setPageSize] = useState(10)
    const [rowSelection, setRowSelection] = useState({})

    // [NEW] drag refs for column reorder — no re-render needed
    const dragColRef = useRef<string | null>(null)
    const dragOverColRef = useRef<string | null>(null)

    /* ── dialog state ─────────────────────────────────────────── */
    type DialogMode = "add" | "edit" | "delete" | null
    const [dialogMode, setDialogMode] = useState<DialogMode>(null)
    const [activeRow, setActiveRow] = useState<DataRow | null>(null)

    const openDialog = (mode: DialogMode, row?: DataRow) => {
        setActiveRow(row ?? null)
        setDialogMode(mode)
    }
    const closeDialog = useCallback(() => {
        setDialogMode(null)
        // slight delay so dialog can animate out before row is cleared
        setTimeout(() => setActiveRow(null), 300)
    }, [])

    // [NEW] stale label from hook
    const staleLabel = useStaleTimer(lastFetchedAt)

    /* ── debounce search ──────────────────────────────────────── */
    useEffect(() => {
        const t = setTimeout(() => {
            setDebouncedSearch(globalFilter)
            setPageIndex(0)   // reset to page 1 on new search
        }, 400)
        return () => clearTimeout(t)
    }, [globalFilter])

    // [NEW] refetchKey — bump to force a re-fetch without changing other state
    const [refetchKey, setRefetchKey] = useState(0)
    const triggerRefetch = useCallback(() => setRefetchKey(k => k + 1), [])

    // [NEW] auto-refresh every 60 s when enabled
    useEffect(() => {
        if (!autoRefresh) return
        const id = setInterval(triggerRefetch, 60_000)
        return () => clearInterval(id)
    }, [autoRefresh, triggerRefetch])

    /* ── fetch ────────────────────────────────────────────────── */
    useEffect(() => {
        const builtFilters: FetchFilter = {}
        for (const f of filters) {
            const match = columnFilters.find((cf) => cf.id === f.columnId)
            builtFilters[f.columnId] = (match?.value as any[]) ?? []
        }

        // First load: hard skeleton. Subsequent loads: soft tbody fade only.
        const isFirstLoad = !columnsBuiltRef.current
        if (isFirstLoad) setIsLoading(true)
        else setIsFetching(true)

        fetchData({ pageIndex, pageSize, sorting, filters: builtFilters, globalFilter: debouncedSearch })
            .then((res) => {
                setData(res.data)
                setTotal(res.total)
                setLastFetchedAt(new Date())   // [NEW] record fetch time for stale indicator
                // Build columns only once — never rebuild on pagination/sort/filter
                if (res.columns?.length && !columnsBuiltRef.current) {
                    const built = buildColumns(res.columns, openDialog)
                    setColumns(built)
                    // [NEW] seed columnOrder so drag-reorder has a starting order
                    setColumnOrder(built.map(c => (c as any).id ?? (c as any).accessorKey ?? ""))
                    columnsBuiltRef.current = true
                }
            })
            .finally(() => {
                setIsLoading(false)
                setIsFetching(false)
            })
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [pageIndex, pageSize, sorting, columnFilters, debouncedSearch, refetchKey])   // [NEW] refetchKey dep

    /* ── column builder — called exactly once ─────────────────── */
    function buildColumns(
        serverCols: string[],
        open: typeof openDialog
    ): ColumnDef<DataRow>[] {
        const cols: ColumnDef<DataRow>[] = []

        // Actions
        if (onEdit || onDelete) {
            cols.push({
                id: "actions",
                size: 65,
                minSize: 60,
                maxSize: 65,
                meta: { sticky: "left", noReorder: true },   // [NEW] noReorder locks this column
                header: () => <span className="text-sm">Actions</span>,
                cell: ({ row }) => (
                    <DropdownMenu>
                        <TooltipProvider delayDuration={300}>
                            <Tooltip>
                                <TooltipTrigger asChild>
                                    <DropdownMenuTrigger asChild>
                                        <Button variant="ghost" className="h-8 w-8 p-0">
                                            <span className="sr-only">Open menu</span>
                                            <DotsHorizontalIcon className="h-4 w-4" />
                                        </Button>
                                    </DropdownMenuTrigger>
                                </TooltipTrigger>
                                <TooltipContent side="left">
                                    <p>Actions</p>
                                </TooltipContent>
                            </Tooltip>
                        </TooltipProvider>
                        <DropdownMenuContent align="end">
                            {onEdit && (
                                <DropdownMenuItem onClick={() => open("edit", row.original)}>
                                    <Edit className="mr-2 h-3.5 w-3.5" />
                                    Edit
                                </DropdownMenuItem>
                            )}
                            {onEdit && onDelete && <DropdownMenuSeparator />}
                            {onDelete && (
                                <DropdownMenuItem
                                    className="text-red-500 focus:text-red-500"
                                    onClick={() => open("delete", row.original)}
                                >
                                    <Trash2 className="mr-2 h-3.5 w-3.5" />
                                    Delete
                                </DropdownMenuItem>
                            )}
                        </DropdownMenuContent>
                    </DropdownMenu>
                ),
            })
        }

        // S.No
        cols.push({
            id: "sno",
            size: 55,
            minSize: 55,
            maxSize: 65,
            meta: { noReorder: true },   // [NEW] noReorder locks this column
            header: "S.No.",
            cell: ({ row, table }) => {
                const { pageIndex, pageSize } = table.getState().pagination
                return <span className="tabular-nums">{row.index + 1 + pageIndex * pageSize}</span>
            },
        })

        // Dynamic columns from server
        serverCols.forEach((col) => {
            const size = columnSizes[col] ?? 160
            const minSize = Math.max(size - 40, 100)
            const maxSize = size + 140

            cols.push({
                id: col,              // [NEW] explicit id required for columnOrder to work
                accessorKey: col,
                size,
                minSize,
                maxSize,
                header: ({ column }) => <SortableHeader column={column} title={toTitle(col)} />,
                cell: ({ getValue }) => (
                    <div className="break-words whitespace-normal">{String(getValue() ?? "")}</div>
                ),
            })
        })

        return cols
    }

    /* ── table instance ───────────────────────────────────────── */
    const table = useReactTable<DataRow>({
        data,
        columns,
        getCoreRowModel: getCoreRowModel(),
        columnResizeMode: "onChange",
        pageCount: Math.ceil(total / pageSize) || 1,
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
            columnOrder,              // [NEW] wire columnOrder into table
            pagination: { pageIndex, pageSize },
        },
        onPaginationChange: (updater) => {
            const next = typeof updater === "function" ? updater({ pageIndex, pageSize }) : updater
            setPageIndex(next.pageIndex ?? 0)
            setPageSize(next.pageSize ?? 10)
        },
        onRowSelectionChange: setRowSelection,
        onSortingChange: setSorting,
        onColumnFiltersChange: setColumnFilters,
        onGlobalFilterChange: setGlobalFilter,
        onColumnVisibilityChange: setColumnVisibility,
        onColumnOrderChange: setColumnOrder,   // [NEW]
    })

    // [NEW] drag-and-drop handlers for column reorder
    const handleDragStart = (colId: string) => { dragColRef.current = colId }
    const handleDragOver = (e: React.DragEvent, colId: string) => {
        e.preventDefault()
        dragOverColRef.current = colId
    }
    const handleDrop = () => {
        const from = dragColRef.current
        const to = dragOverColRef.current
        if (!from || !to || from === to) return
        setColumnOrder(prev => {
            const order = prev.length ? [...prev] : table.getAllLeafColumns().map(c => c.id)
            const fi = order.indexOf(from)
            const ti = order.indexOf(to)
            if (fi === -1 || ti === -1) return prev
            const next = [...order]
            next.splice(fi, 1)
            next.splice(ti, 0, from)
            return next
        })
        dragColRef.current = null
        dragOverColRef.current = null
    }

    /* ── export helpers ───────────────────────────────────────── */
    const getExportData = async () => {
        const builtFilters: FetchFilter = {}
        for (const f of filters) {
            const match = columnFilters.find((cf) => cf.id === f.columnId)
            builtFilters[f.columnId] = (match?.value as any[]) ?? []
        }
        return fetchData({ pageIndex: 0, pageSize: total, sorting, filters: builtFilters, globalFilter: debouncedSearch })
    }

    // [NEW] export with progress bar
    const handleExport = async (type: "excel" | "pdf") => {
        setIsExporting(true)
        setExportProgress(0)
        const tick = setInterval(() => setExportProgress(p => Math.min(p + 12, 85)), 300)
        try {
            const res = await getExportData()
            setExportProgress(95)
            if (type === "excel") exportToExcel(res.data, `${exportFileName}.xlsx`)
            else exportToPDF(res.columns, res.data, `${exportFileName}.pdf`)
            setExportProgress(100)
            setTimeout(() => { setIsExporting(false); setExportProgress(0) }, 600)
        } catch {
            setIsExporting(false)
            setExportProgress(0)
        } finally {
            clearInterval(tick)
        }
    }

    /* ── render ───────────────────────────────────────────────── */
    const isFiltered = columnFilters.length > 0 || !!globalFilter
    const activeFilters = filters.filter(f => columnFilters.some(cf => cf.id === f.columnId))  // [NEW]

    return (
        <div className={cn("space-y-4", className)}>

            {/* ── Header ── */}
            {(title || description) && (
                <div className="flex flex-wrap items-center justify-between gap-2">
                    <div>
                        {title && <h2 className="text-2xl font-bold tracking-tight">{title}</h2>}
                        {description && <p className="text-sm text-muted-foreground">{description}</p>}
                    </div>
                    {!hideAddButton && onAdd && (
                        < Button onClick={() => openDialog("add")} className="gap-1.5">
                            Add User
                            <UserPlus className="h-4 w-4" />
                        </Button>
                    )}
                </div>
            )}

            {/* ── Toolbar ── */}
            <div className={cn(
                "flex items-center justify-between gap-3 flex-wrap",
                "rounded-xl border px-3 py-2.5",
                T.border, T.surfaceRaised,
            )}>
                {/* Left: search + faceted filters */}
                <div className="flex flex-1 items-center gap-2 flex-wrap">
                    {/* Search Bar */}
                    <div className="relative">
                        <Search className={cn(
                            "absolute left-2.5 top-1/2 -translate-y-1/2 h-3.5 w-3.5 pointer-events-none",
                            T.textMuted
                        )} />
                        <Input
                            placeholder="Search…"
                            value={globalFilter}
                            onChange={(e) => setGlobalFilter(e.target.value.replace(/[^a-zA-Z0-9\s]/g, ""))}
                            className={cn(
                                "h-8 w-44 lg:w-56 pl-8 pr-3 rounded-lg text-sm",
                                "border-slate-200 dark:border-zinc-700",
                                "bg-white dark:bg-zinc-900",
                                "placeholder:text-slate-400 dark:placeholder:text-zinc-500",
                                "focus-visible:ring-1 focus-visible:ring-blue-400 focus-visible:border-blue-400",
                                "transition-all duration-150",
                            )}
                        />
                    </div>

                    {/* Filters like role, status etc. Faceted filters */}
                    {filters.map((f) => {
                        const col = table.getAllColumns().find((c) => c.id === f.columnId)
                        return col ? (
                            <FacetedFilter key={f.columnId} column={col} title={f.title} options={f.options} />
                        ) : null
                    })}

                    {/* Reset button */}
                    {isFiltered && (
                        <Button
                            variant="ghost"
                            size="sm"
                            className="h-8 px-2"
                            onClick={() => { table.resetColumnFilters(); setGlobalFilter("") }}
                        >
                            Reset <X className="h-3 w-3" />
                        </Button>
                    )}
                </div>

                {/* Right: stale indicator + refresh + exports + column visibility */}
                <div className="flex items-center gap-2">

                    {/* [NEW] Stale data indicator — click to toggle auto-refresh */}
                    {staleLabel && (
                        <TooltipProvider delayDuration={200}>
                            <Tooltip>
                                <TooltipTrigger asChild>
                                    <button
                                        onClick={() => setAutoRefresh(a => !a)}
                                        className={cn(
                                            "flex items-center gap-1 h-8 px-2.5 rounded-lg text-xs font-medium border transition-all duration-150",
                                            autoRefresh
                                                ? "border-blue-300 text-blue-600 bg-blue-50 dark:border-blue-700 dark:text-blue-400 dark:bg-blue-950/30"
                                                : "border-slate-200 text-slate-400 dark:border-zinc-700 dark:text-zinc-500 hover:bg-slate-100 dark:hover:bg-zinc-800"
                                        )}
                                    >
                                        <Clock className="h-3 w-3" />
                                        {staleLabel}
                                    </button>
                                </TooltipTrigger>
                                <TooltipContent side="bottom" className="text-xs">
                                    {autoRefresh
                                        ? "Auto-refresh ON (every 60s) — click to disable"
                                        : "Click to enable auto-refresh every 60s"}
                                </TooltipContent>
                            </Tooltip>
                        </TooltipProvider>
                    )}

                    {/* [NEW] Manual refresh button */}
                    <TooltipProvider delayDuration={200}>
                        <Tooltip>
                            <TooltipTrigger asChild>
                                <Button
                                    variant="outline"
                                    size="sm"
                                    className="h-8 w-8 p-0"
                                    onClick={triggerRefetch}
                                    disabled={isFetching}
                                >
                                    <RefreshCw className={cn("h-3.5 w-3.5", isFetching && "animate-spin")} />
                                </Button>
                            </TooltipTrigger>
                            <TooltipContent side="bottom" className="text-xs">Refresh data</TooltipContent>
                        </Tooltip>
                    </TooltipProvider>

                    {/* [NEW] Excel export — now with progress + tooltip showing row count */}
                    <TooltipProvider delayDuration={200}>
                        <Tooltip>
                            <TooltipTrigger asChild>
                                <Button
                                    variant="outline" size="sm" className="h-8 gap-1.5"
                                    onClick={() => handleExport("excel")}
                                    disabled={isExporting}
                                >
                                    {isExporting
                                        ? <Loader2 className="h-4 w-4 animate-spin" />
                                        : <FileSpreadsheet className="h-4 w-4" />}
                                    Excel
                                </Button>
                            </TooltipTrigger>
                            <TooltipContent side="bottom" className="text-xs">
                                Export {total.toLocaleString()} rows with current filters
                            </TooltipContent>
                        </Tooltip>
                    </TooltipProvider>

                    {/* [NEW] PDF export — now with progress + tooltip */}
                    <TooltipProvider delayDuration={200}>
                        <Tooltip>
                            <TooltipTrigger asChild>
                                <Button
                                    variant="outline" size="sm" className="h-8 gap-1.5"
                                    onClick={() => handleExport("pdf")}
                                    disabled={isExporting}
                                >
                                    {isExporting
                                        ? <Loader2 className="h-4 w-4 animate-spin" />
                                        : <FileText className="h-4 w-4" />}
                                    PDF
                                </Button>
                            </TooltipTrigger>
                            <TooltipContent side="bottom" className="text-xs">
                                Export {total.toLocaleString()} rows with current filters
                            </TooltipContent>
                        </Tooltip>
                    </TooltipProvider>

                    <ColumnVisibilityToggle table={table} />
                </div>
            </div>

            {/* [NEW] Export progress bar — only visible while exporting */}
            {isExporting && (
                <div className="relative h-1 w-full rounded-full bg-slate-100 dark:bg-zinc-800 overflow-hidden">
                    <div
                        className="absolute inset-y-0 left-0 bg-blue-500 rounded-full transition-all duration-300 ease-out"
                        style={{ width: `${exportProgress}%` }}
                    />
                </div>
            )}

            {/* [NEW] Active filter chips — only visible when faceted filters are selected */}
            {activeFilters.length > 0 && (
                <div className="flex items-center gap-2 flex-wrap">
                    <span className={cn("text-xs font-medium", T.textMuted)}>Active filters:</span>
                    {activeFilters.map((f) => {
                        const vals = (columnFilters.find(cf => cf.id === f.columnId)?.value as string[]) ?? []
                        return (
                            <div
                                key={f.columnId}
                                className="flex items-center gap-1 h-6 px-2 rounded-md bg-blue-50 dark:bg-blue-950/30 border border-blue-200 dark:border-blue-800 text-xs text-blue-700 dark:text-blue-300"
                            >
                                <span className="font-medium">{f.title}:</span>
                                <span>
                                    {vals.map(v => f.options.find(o => o.value === v)?.label ?? v).join(", ")}
                                </span>
                                <button
                                    onClick={() => table.getColumn(f.columnId)?.setFilterValue(undefined)}
                                    className="ml-0.5 hover:text-blue-900 dark:hover:text-blue-100 transition-colors"
                                >
                                    <X className="h-2.5 w-2.5" />
                                </button>
                            </div>
                        )
                    })}
                    <button
                        onClick={() => { table.resetColumnFilters(); setGlobalFilter("") }}
                        className={cn("flex items-center gap-1 text-xs hover:underline", T.textMuted)}
                    >
                        <FilterX className="h-3 w-3" /> Clear all
                    </button>
                </div>
            )}

            {/* ── Table ── */}
            <div className="overflow-x-auto rounded-xl border border-border">
                <Table className={cn(
                    "w-full table-fixed border-collapse",
                    "[&_th]:border-b [&_th]:border-r [&_th:last-child]:border-r-0 [&_th]:border-border",
                    "[&_td]:border-b [&_td]:border-r [&_td:last-child]:border-r-0 [&_td]:border-border/60",
                    "[&_thead]:bg-gray-100 dark:[&_thead]:bg-zinc-800",
                    "[&_tbody_tr:nth-child(even)]:bg-gray-50 dark:[&_tbody_tr:nth-child(even)]:bg-zinc-900",
                    "[&_tbody_tr:hover]:bg-gray-100 dark:[&_tbody_tr:hover]:bg-zinc-800",
                    "[&_td]:break-words [&_td]:whitespace-normal",
                    // Soft fade on tbody only during subsequent fetches — no layout shift
                    "[&_tbody]:transition-opacity [&_tbody]:duration-200",
                    isFetching && "[&_tbody]:opacity-40 [&_tbody]:pointer-events-none",
                )}>
                    <TableHeader>
                        {table.getHeaderGroups().map((group) => (
                            <TableRow key={group.id}>
                                {group.headers.map((header) => {
                                    const isSticky = header.column.columnDef.meta?.sticky === "left"
                                    const noReorder = header.column.columnDef.meta?.noReorder   // [NEW]
                                    return (
                                        <TableHead
                                            key={header.id}
                                            style={{
                                                width: header.getSize(),
                                                left: isSticky ? 0 : undefined,
                                            }}
                                            // [NEW] drag attributes — only on reorderable columns
                                            draggable={!noReorder}
                                            onDragStart={() => !noReorder && handleDragStart(header.column.id)}
                                            onDragOver={(e) => !noReorder && handleDragOver(e, header.column.id)}
                                            onDrop={handleDrop}
                                            className={cn(
                                                "px-3 py-2 text-left select-none",
                                                !noReorder && "cursor-grab active:cursor-grabbing",  // [NEW]
                                                isSticky && "sticky left-0 z-20 bg-gray-100 dark:bg-zinc-800 shadow-[2px_0_6px_-1px_rgba(0,0,0,0.1)]"
                                            )}
                                        >
                                            {/* [NEW] grip icon on draggable headers */}
                                            <div className="flex items-center gap-1">
                                                {!noReorder && (
                                                    <GripVertical className="h-3 w-3 text-slate-300 dark:text-zinc-600 shrink-0" />
                                                )}
                                                {header.isPlaceholder ? null : flexRender(header.column.columnDef.header, header.getContext())}
                                            </div>
                                        </TableHead>
                                    )
                                })}
                            </TableRow>
                        ))}
                    </TableHeader>

                    <TableBody>
                        {isLoading ? (
                            // Hard skeleton on first load only
                            <SkeletonRows cols={Math.max(columns.length, 5)} />
                        ) : table.getRowModel().rows.length > 0 ? (
                            table.getRowModel().rows.map((row, rowIndex) => (
                                <TableRow
                                    key={row.id}
                                    className="group transition-colors duration-150"
                                    style={{
                                        // Staggered fade-in when rows arrive after a fetch
                                        animation: "fadeInRow 250ms cubic-bezier(0.16,1,0.3,1) both",
                                        animationDelay: `${Math.min(rowIndex * 18, 140)}ms`,
                                    }}
                                >
                                    {row.getVisibleCells().map((cell) => {
                                        const isSticky = cell.column.columnDef.meta?.sticky === "left"
                                        return (
                                            <TableCell
                                                key={cell.id}
                                                style={{
                                                    width: cell.column.getSize(),
                                                    left: isSticky ? 0 : undefined,
                                                    // Inline bg always wins over row-level cascade
                                                    backgroundColor: isSticky ? undefined : undefined,
                                                }}
                                                className={cn(
                                                    "px-3 py-2 align-top text-sm transition-colors duration-150",
                                                    isSticky && [
                                                        "sticky left-0 z-10",
                                                        "shadow-[2px_0_6px_-1px_rgba(0,0,0,0.08)]",
                                                        // Solid backgrounds matching exact row states
                                                        "bg-white dark:bg-zinc-950",
                                                        "group-[&:nth-child(even)]:bg-gray-50 dark:group-[&:nth-child(even)]:bg-zinc-900",
                                                        "group-hover:!bg-gray-100 dark:group-hover:!bg-zinc-800",
                                                    ]
                                                )}
                                            >
                                                {flexRender(cell.column.columnDef.cell, cell.getContext())}
                                            </TableCell>
                                        )
                                    })}
                                </TableRow>
                            ))
                        ) : (
                            // [NEW] Context-aware empty state
                            <TableRow>
                                <TableCell colSpan={columns.length} className="h-52 text-center">
                                    <div className="flex flex-col items-center gap-3">
                                        <div className="w-12 h-12 rounded-full flex items-center justify-center bg-slate-100 dark:bg-zinc-800">
                                            {isFiltered
                                                ? <FilterX className="h-5 w-5 text-slate-400 dark:text-zinc-500" />
                                                : <Search className="h-5 w-5 text-slate-400 dark:text-zinc-500" />
                                            }
                                        </div>
                                        <div className="flex flex-col gap-1">
                                            <p className="text-sm font-medium text-slate-600 dark:text-zinc-300">
                                                {isFiltered ? "No results for these filters" : "No data found"}
                                            </p>
                                            <p className="text-xs text-muted-foreground">
                                                {isFiltered
                                                    ? activeFilters.length > 0
                                                        ? `Filtering by ${activeFilters.map(f => f.title).join(", ")} — try adjusting or clearing`
                                                        : "Try changing your search term"
                                                    : "Data will appear here once available"
                                                }
                                            </p>
                                        </div>
                                        {isFiltered && (
                                            <Button
                                                size="sm"
                                                variant="outline"
                                                className="h-7 px-3 text-xs gap-1.5"
                                                onClick={() => { table.resetColumnFilters(); setGlobalFilter("") }}
                                            >
                                                <X className="h-3 w-3" /> Clear filters
                                            </Button>
                                        )}
                                    </div>
                                </TableCell>
                            </TableRow>
                        )}
                    </TableBody>
                </Table>
            </div>

            {/* Keyframe for row stagger — injected once via a style tag */}
            <style>{`
                @keyframes fadeInRow {
                    from { opacity: 0; transform: translateY(4px); }
                    to   { opacity: 1; transform: translateY(0);   }
                }
            `}</style>

            {/* ── Pagination ── */}
            <Pagination table={table} total={total} isFetching={isFetching} />

            {/* ── Dialogs (rendered at root, controlled by local state) ── */}
            {dialogMode === "add" && onAdd && onAdd(closeDialog)}
            {dialogMode === "edit" && activeRow && onEdit && onEdit(activeRow, closeDialog)}
            {dialogMode === "delete" && activeRow && onDelete && onDelete(activeRow, closeDialog)}
        </div >
    )
}

/* ══════════════════════════════════════════════════════════════════════════════
   SUB-COMPONENTS  (small, pure, colocated)
══════════════════════════════════════════════════════════════════════════════ */

/** Skeleton rows shown on the very first load */
function SkeletonRows({ cols }: { cols: number }) {
    return (
        <>
            {Array.from({ length: 8 }).map((_, i) => (
                <TableRow key={i}>
                    {Array.from({ length: cols }).map((_, j) => (
                        <TableCell key={j} className="px-3 py-2">
                            <div
                                className="h-4 rounded bg-gray-200 dark:bg-zinc-700 animate-pulse"
                                style={{ width: `${50 + ((i * 3 + j * 7) % 45)}%` }}
                            />
                        </TableCell>
                    ))}
                </TableRow>
            ))}
        </>
    )
}

/** Sortable column header with Asc / Desc / Hide dropdown */
function SortableHeader({ column, title, className }: { column: any; title: string; className?: string }) {
    if (!column.getCanSort()) {
        return <div className={cn(className)}>{title}</div>
    }

    const sorted = column.getIsSorted()

    return (
        <div className={cn("flex items-center space-x-2", className)}>
            <DropdownMenu>
                <DropdownMenuTrigger asChild>
                    <Button variant="ghost" size="sm" className="-ml-3 h-8 data-[state=open]:bg-accent">
                        <span>{title}</span>
                        {sorted === "desc" ? (
                            <ArrowDown className="ml-2 h-4 w-4" />
                        ) : sorted === "asc" ? (
                            <ArrowUp className="ml-2 h-4 w-4" />
                        ) : (
                            <ArrowUpDown className="ml-2 h-4 w-4" />
                        )}
                    </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="start">
                    <DropdownMenuItem onClick={() => column.toggleSorting(false)}>
                        <ArrowUp className="mr-2 h-3.5 w-3.5 text-muted-foreground/70" />
                        Asc
                    </DropdownMenuItem>
                    <DropdownMenuItem onClick={() => column.toggleSorting(true)}>
                        <ArrowDown className="mr-2 h-3.5 w-3.5 text-muted-foreground/70" />
                        Desc
                    </DropdownMenuItem>
                    {column.getCanHide() && (
                        <>
                            <DropdownMenuSeparator />
                            <DropdownMenuItem onClick={() => column.toggleVisibility(false)}>
                                <EyeOff className="mr-2 h-3.5 w-3.5 text-muted-foreground/70" />
                                Hide
                            </DropdownMenuItem>
                        </>
                    )}
                </DropdownMenuContent>
            </DropdownMenu>
        </div>
    )
}

/** Faceted filter popover (multi-select checkboxes) */
function FacetedFilter({
    column,
    title,
    options,
}: {
    column: any
    title: string
    options: { value: string; label: string; icon?: ReactNode }[]
}) {
    const selected: Set<string> = new Set((column.getFilterValue() as string[]) ?? [])

    const toggle = (value: string) => {
        const next = new Set(selected)
        next.has(value) ? next.delete(value) : next.add(value)
        column.setFilterValue(next.size > 0 ? Array.from(next) : undefined)
    }

    return (
        <Popover>
            <PopoverTrigger asChild>
                <Button variant="outline" size="sm" className="h-8 gap-1.5 border-dashed">
                    <PlusCircle className="h-3.5 w-3.5" />
                    {title}
                    {selected.size > 0 && (
                        <>
                            <div className="mx-0.5 h-4 w-px bg-border" />
                            <Badge variant="secondary" className="rounded-sm px-1 font-normal">
                                {selected.size}
                            </Badge>
                        </>
                    )}
                </Button>
            </PopoverTrigger>
            <PopoverContent className="w-48 p-0" align="start">
                <Command>
                    <CommandInput placeholder={`Filter ${title}…`} />
                    <CommandList>
                        <CommandEmpty>No results.</CommandEmpty>
                        <CommandGroup>
                            {options.map((opt) => (
                                <CommandItem key={opt.value} onSelect={() => toggle(opt.value)}>
                                    <div className={cn(
                                        "mr-2 flex h-4 w-4 items-center justify-center rounded-sm border border-primary",
                                        selected.has(opt.value)
                                            ? "bg-primary text-primary-foreground"
                                            : "opacity-50 [&_svg]:invisible"
                                    )}>
                                        <Check className="h-3 w-3" />
                                    </div>
                                    {opt.icon && <span className="mr-2">{opt.icon}</span>}
                                    <span>{opt.label}</span>
                                </CommandItem>
                            ))}
                        </CommandGroup>
                        {selected.size > 0 && (
                            <>
                                <CommandSeparator />
                                <CommandGroup>
                                    <CommandItem
                                        onSelect={() => column.setFilterValue(undefined)}
                                        className="justify-center text-center text-xs"
                                    >
                                        Clear filters
                                    </CommandItem>
                                </CommandGroup>
                            </>
                        )}
                    </CommandList>
                </Command>
            </PopoverContent>
        </Popover>
    )
}

/** Column visibility toggle dropdown */
function ColumnVisibilityToggle({ table }: { table: any }) {
    return (
        <DropdownMenu>
            <DropdownMenuTrigger asChild>
                <Button variant="outline" size="sm" className="h-8 gap-1.5">
                    <MixerHorizontalIcon className="h-4 w-4" />
                    View
                </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end" className="w-40">
                <DropdownMenuLabel className="text-xs">Toggle columns</DropdownMenuLabel>
                <DropdownMenuSeparator />
                {table
                    .getAllColumns()
                    .filter((col: any) => col.getCanHide())
                    .map((col: any) => (
                        <DropdownMenuCheckboxItem
                            key={col.id}
                            className="capitalize text-sm"
                            checked={col.getIsVisible()}
                            onCheckedChange={(v) => col.toggleVisibility(!!v)}
                        >
                            {col.id}
                        </DropdownMenuCheckboxItem>
                    ))}
            </DropdownMenuContent>
        </DropdownMenu>
    )
}

/** Pagination bar */
function Pagination({ table, total, isFetching }: { table: any; total: number; isFetching: boolean }) {
    const { pageIndex, pageSize } = table.getState().pagination
    const start = total === 0 ? 0 : pageIndex * pageSize + 1
    const end = Math.min((pageIndex + 1) * pageSize, total)

    return (
        <div className="flex items-center justify-between space-x-6 lg:space-x-8">
            {/* Rows per page */}
            <div className="flex items-center space-x-2">
                <span className="text-sm font-medium">Rows per page</span>
                <Select value={`${pageSize}`} onValueChange={(v) => table.setPageSize(Number(v))}>
                    <SelectTrigger className="h-8 w-[72px]">
                        <SelectValue />
                    </SelectTrigger>
                    <SelectContent side="top">
                        {[10, 20, 25, 50, 100, 500, 1000].map((s) => (
                            <SelectItem key={s} value={`${s}`}>{s}</SelectItem>
                        ))}
                    </SelectContent>
                </Select>
            </div>

            {/* Count + [NEW] fetching spinner */}
            <div className="flex items-center gap-2">
                <span className="flex w-[200px] items-center justify-center text-sm font-medium">
                    Showing {start}–{end} of {total.toLocaleString()} records
                </span>
                {isFetching && (
                    <div className="flex items-center gap-1 text-xs text-blue-500 dark:text-blue-400">
                        <Loader2 className="h-3 w-3 animate-spin" />
                        <span>Loading…</span>
                    </div>
                )}
            </div>

            {/* Nav buttons */}
            <div className="flex items-center space-x-2">
                {[
                    { icon: <ChevronsLeft className="h-4 w-4" />, action: () => table.setPageIndex(0), disabled: pageIndex === 0, label: "First" },
                    { icon: <ChevronLeft className="h-4 w-4" />, action: () => table.setPageIndex(pageIndex - 1), disabled: pageIndex === 0, label: "Prev" },
                    { icon: <ChevronRight className="h-4 w-4" />, action: () => table.setPageIndex(pageIndex + 1), disabled: pageIndex + 1 >= table.getPageCount(), label: "Next" },
                    { icon: <ChevronsRight className="h-4 w-4" />, action: () => table.setPageIndex(table.getPageCount() - 1), disabled: pageIndex + 1 >= table.getPageCount(), label: "Last" },
                ].map(({ icon, action, disabled, label }) => (
                    <Button key={label} variant="outline" size="icon" className="h-8 w-8" onClick={action} disabled={disabled}>
                        <span className="sr-only">{label}</span>
                        {icon}
                    </Button>
                ))}
            </div>
        </div>
    )
}

/* ══════════════════════════════════════════════════════════════════════════════
   HELPERS
══════════════════════════════════════════════════════════════════════════════ */

function toTitle(col: string) {
    return col.charAt(0).toUpperCase() + col.slice(1)
}