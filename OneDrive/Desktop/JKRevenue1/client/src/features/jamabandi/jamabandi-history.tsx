import type { ColumnDef, ColumnFiltersState, SortingState } from "@tanstack/react-table";
import { useState, useEffect } from "react";
import type { Jamabandi } from "./columns";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { DataTable } from "./data-table";

type JamabandiHistoryProps = {
  khasraId: string;
  jamabandiColumns: ColumnDef<Jamabandi>[];
};

// ── Parse "DD-MM-YYYY HH:mm:ss" or "YYYY-MM-DD HH:mm:ss.SSS" → Date ─────────
function parseDate(dateStr: string): Date | null {
  if (!dateStr) return null;

  const dmyMatch = dateStr.match(/^(\d{2})-(\d{2})-(\d{4})\s+(\d{2}):(\d{2}):(\d{2})/);
  if (dmyMatch) {
    const [, day, month, year, h, m, s] = dmyMatch.map(Number);
    const dt = new Date(year, month - 1, day, h, m, s);
    return isNaN(dt.getTime()) ? null : dt;
  }

  const isoMatch = dateStr.match(/^(\d{4})-(\d{2})-(\d{2})\s+(\d{2}):(\d{2}):(\d{2})/);
  if (isoMatch) {
    const [, year, month, day, h, m, s] = isoMatch.map(Number);
    const dt = new Date(year, month - 1, day, h, m, s);
    return isNaN(dt.getTime()) ? null : dt;
  }

  return null;
}

// ── 30th April 2026 end of day ────────────────────────────────────────────────
const CUTOFF = new Date(2026, 3, 30, 23, 59, 59);

// ── Statuses that mean "backlog mutation touched this record" ─────────────────
const MUTATION_STATUSES = new Set(["JAMABANDI_UPDATED_AFTER_MUTATION"]);

// ── All 7 combination styles ──────────────────────────────────────────────────
const COMBO_STYLES = {
  A:   "bg-amber-100   dark:bg-amber-950   hover:bg-amber-200   dark:hover:bg-amber-900",
  B:   "bg-indigo-100  dark:bg-indigo-950  hover:bg-indigo-200  dark:hover:bg-indigo-900",
  C:   "bg-emerald-100 dark:bg-emerald-950 hover:bg-emerald-200 dark:hover:bg-emerald-900",
  AB:  "bg-violet-100  dark:bg-violet-950  hover:bg-violet-200  dark:hover:bg-violet-900",
  AC:  "bg-orange-100  dark:bg-orange-950  hover:bg-orange-200  dark:hover:bg-orange-900",
  BC:  "bg-cyan-100    dark:bg-cyan-950    hover:bg-cyan-200    dark:hover:bg-cyan-900",
  ABC: "bg-rose-100    dark:bg-rose-950    hover:bg-rose-200    dark:hover:bg-rose-900",
};

const LEGEND_ITEMS = {
  A: {
    style: "bg-amber-100   dark:bg-amber-950   text-amber-800   dark:text-amber-200  border border-amber-300   dark:border-amber-700",
    dot:   "bg-amber-500   dark:bg-amber-400",
    label: "Prior to Backlog Mutations",
  },
  B: {
    style: "bg-indigo-100  dark:bg-indigo-950  text-indigo-800  dark:text-indigo-200 border border-indigo-300  dark:border-indigo-700",
    dot:   "bg-indigo-500  dark:bg-indigo-400",
    label: "Position as on 30th April 2026",
  },
  C: {
    style: "bg-emerald-100 dark:bg-emerald-950 text-emerald-800 dark:text-emerald-200 border border-emerald-300 dark:border-emerald-700",
    dot:   "bg-emerald-500 dark:bg-emerald-400",
    label: "After Locking / Finalisation",
  },
  AB: {
    style: "bg-violet-100  dark:bg-violet-950  text-violet-800  dark:text-violet-200 border border-violet-300  dark:border-violet-700",
    dot:   "bg-violet-500  dark:bg-violet-400",
    label: "Prior to Backlog & as on 30th April 2026",
  },
  AC: {
    style: "bg-orange-100  dark:bg-orange-950  text-orange-800  dark:text-orange-200 border border-orange-300  dark:border-orange-700",
    dot:   "bg-orange-500  dark:bg-orange-400",
    label: "Prior to Backlog & After Locking",
  },
  BC: {
    style: "bg-cyan-100    dark:bg-cyan-950    text-cyan-800    dark:text-cyan-200   border border-cyan-300    dark:border-cyan-700",
    dot:   "bg-cyan-500    dark:bg-cyan-400",
    label: "As on 30th April 2026 & After Locking",
  },
  ABC: {
    style: "bg-rose-100    dark:bg-rose-950    text-rose-800    dark:text-rose-200   border border-rose-300    dark:border-rose-700",
    dot:   "bg-rose-500    dark:bg-rose-400",
    label: "Prior to Backlog, 30th April & After Locking",
  },
};

function JamabandiHistory({ khasraId, jamabandiColumns }: JamabandiHistoryProps) {
  interface ServerData<T> {
    data: T[];
    total: number;
    filteredTotal: number;
  }

  const [jamabandis, setJamabandis] = useState<Jamabandi[]>([]);
  const [total, setTotal] = useState(0);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [filters, setFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");

  useEffect(() => {
    getJamabandi({ pageIndex, pageSize, sorting, filters, globalFilter }).then((res) => {
      setJamabandis(res.data);
      setTotal(res.total);
    });
  }, [pageIndex, pageSize, sorting, filters, globalFilter]);

  async function getJamabandi({
    pageIndex, pageSize, sorting, filters, globalFilter,
  }: {
    pageIndex: number; pageSize: number; sorting: SortingState;
    filters: ColumnFiltersState; globalFilter: string;
  }): Promise<ServerData<Jamabandi>> {
    const params = {
      page: pageIndex, size: pageSize,
      sortField: sorting[0]?.id || "id",
      sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
      search: globalFilter || "", khasraId, draw: 1,
    };
    const res = await axiosPrivate.post(`/api/v1/get-history-by-khasra`, await e(params));
    const parsed = JSON.parse(await d(res.data));
    return {
      data: parsed.data,
      total: parsed.recordsTotal,
      filteredTotal: parsed.recordsFiltered,
    };
  }

  // ── Is village finalized? (same on every row, just read first row) ──────────
  const isVillageFinalized =
    jamabandis.length > 0 &&
    ((jamabandis[0] as any).village_status || "").toUpperCase() === "FINALIZED";

  // ── A: Prior to Backlog — latest row that is NOT a mutation status ───────────
  const priorIndex = (() => {
    let bestIdx = -1;
    let bestDate: Date | null = null;
    jamabandis.forEach((row, idx) => {
      const status = ((row as any).status || "").toUpperCase();
      if (MUTATION_STATUSES.has(status)) return;
      const dt = parseDate((row as any).updatedDate);
      if (!dt) return;
      if (!bestDate || dt > bestDate) { bestDate = dt; bestIdx = idx; }
    });
    return bestIdx;
  })();

  // ── B: As on 30th April — latest row with updatedDate ≤ CUTOFF ─────────────
  const cutoffIndex = (() => {
    let bestIdx = -1;
    let bestDate: Date | null = null;
    jamabandis.forEach((row, idx) => {
      const dt = parseDate((row as any).updatedDate);
      if (!dt) return;
      if (dt <= CUTOFF && (!bestDate || dt > bestDate)) { bestDate = dt; bestIdx = idx; }
    });
    return bestIdx;
  })();

  // ── C: After Locking — latest row overall (only when village is FINALIZED) ──
  const finalizedIndex = (() => {
    if (!isVillageFinalized) return -1;
    let bestIdx = -1;
    let bestDate: Date | null = null;
    jamabandis.forEach((row, idx) => {
      const dt = parseDate((row as any).updatedDate);
      if (!dt) return;
      if (!bestDate || dt > bestDate) { bestDate = dt; bestIdx = idx; }
    });
    return bestIdx;
  })();

  // ── Row class + which legend keys are active ────────────────────────────────
  const activeLegendKeys = new Set<keyof typeof LEGEND_ITEMS>();

  function getRowClassName(_row: Jamabandi, rowIndex: number): string {
    const isA = rowIndex === priorIndex;
    const isB = rowIndex === cutoffIndex;
    const isC = rowIndex === finalizedIndex;

    if (isA && isB && isC) { activeLegendKeys.add("ABC"); return COMBO_STYLES.ABC; }
    if (isA && isB)        { activeLegendKeys.add("AB");  return COMBO_STYLES.AB;  }
    if (isA && isC)        { activeLegendKeys.add("AC");  return COMBO_STYLES.AC;  }
    if (isB && isC)        { activeLegendKeys.add("BC");  return COMBO_STYLES.BC;  }
    if (isA)               { activeLegendKeys.add("A");   return COMBO_STYLES.A;   }
    if (isB)               { activeLegendKeys.add("B");   return COMBO_STYLES.B;   }
    if (isC)               { activeLegendKeys.add("C");   return COMBO_STYLES.C;   }
    return "";
  }

  // ── Pre-compute legend keys by running classifier over all rows ─────────────
  // (getRowClassName is also called by DataTable per row, this just populates
  jamabandis.forEach((row, idx) => getRowClassName(row, idx));
   
  return (
    <div className="flex flex-col overflow-hidden" style={{ maxHeight: "calc(90vh - 80px)" }}>

      <div className="shrink-0 w-full rounded-md border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900 p-3 mb-3">
        <div className="flex flex-wrap gap-2">

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-amber-100 dark:bg-amber-950 text-amber-800 dark:text-amber-200 border border-amber-300 dark:border-amber-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-amber-500 dark:bg-amber-400" />
            Prior to Backlog Mutations
          </div>

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-indigo-100 dark:bg-indigo-950 text-indigo-800 dark:text-indigo-200 border border-indigo-300 dark:border-indigo-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-indigo-500 dark:bg-indigo-400" />
            Position as on 30th April 2026
          </div>

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-emerald-100 dark:bg-emerald-950 text-emerald-800 dark:text-emerald-200 border border-emerald-300 dark:border-emerald-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-emerald-500 dark:bg-emerald-400" />
            After Locking / Finalisation
          </div>

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-violet-100 dark:bg-violet-950 text-violet-800 dark:text-violet-200 border border-violet-300 dark:border-violet-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-violet-500 dark:bg-violet-400" />
            Prior to Backlog &amp; as on 30th April 2026
          </div>

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-orange-100 dark:bg-orange-950 text-orange-800 dark:text-orange-200 border border-orange-300 dark:border-orange-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-orange-500 dark:bg-orange-400" />
            Prior to Backlog &amp; After Locking
          </div>

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-cyan-100 dark:bg-cyan-950 text-cyan-800 dark:text-cyan-200 border border-cyan-300 dark:border-cyan-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-cyan-500 dark:bg-cyan-400" />
            As on 30th April 2026 &amp; After Locking
          </div>

          <div className="flex items-center gap-2 rounded-md px-3 py-2 text-xs font-semibold bg-rose-100 dark:bg-rose-950 text-rose-800 dark:text-rose-200 border border-rose-300 dark:border-rose-700">
            <span className="h-2.5 w-2.5 rounded-full shrink-0 bg-rose-500 dark:bg-rose-400" />
            Prior to Backlog, 30th April &amp; After Locking
          </div>

        </div>
      </div>

      {/* ── Data Table — scrollable ────────────────────────────────────── */}
      <div className="flex-1 overflow-y-auto min-h-0">
        <DataTable
          columns={jamabandiColumns}
          data={jamabandis}
          pageCount={Math.ceil(total / pageSize)}
          totalRows={total}
          state={{ sorting, columnFilters: filters, globalFilter }}
          isPaginated={true}
          isLoading={false}
          onSortingChange={setSorting}
          onColumnFiltersChange={setFilters}
          onGlobalFilterChange={setGlobalFilter}
          manualPagination
          manualSorting
          manualFiltering
          pageIndex={pageIndex}
          pageSize={pageSize}
          onPaginationChange={({ pageIndex, pageSize }) => {
            setPageIndex(pageIndex);
            setPageSize(pageSize);
          }}
          getRowClassName={getRowClassName}
        />
      </div>
    </div>
  );
}

export default JamabandiHistory;