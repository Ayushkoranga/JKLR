import { useEffect, useState } from "react";
import { Main } from "@/components/layout/main";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Card, CardContent } from "@/components/ui/card";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import ReactSelect from "react-select";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { DataTable } from "@/features/jamabandi/data-table";
import type { SortingState, ColumnFiltersState, ColumnDef } from "@tanstack/react-table";
import { getAuditColumns } from "../reports/coulmns/mutationReportColumns";
import type { Jamabandi } from "@/features/jamabandi/columns";
import JamabandiHistory from "./jamabandi-history";
import HighlightedWords from "./hightlited-word";
import { ExportButton } from "../reports/exportUtil";


interface ServerData<T> {
  data: T[];
  total: number;
  filteredTotal: number;
}

async function getAuditLogs({
  pageIndex,
  pageSize,
  sorting,
  globalFilter,
  selectedData,
}: {
  pageIndex: number;
  pageSize: number;
  sorting: SortingState;
  globalFilter: string;
  
  selectedData: {
    district: string;
    tehsil: string;
    village: string;
    khewat: string;
    khata: string;
    khasra: string;
  };
}): Promise<ServerData<any>> {
  const params = {
    page: pageIndex,
    size: pageSize,
    sortField: sorting[0]?.id || "id",
    sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
    search: globalFilter || "",
    selectedData,
    draw: 1,
  };

  const res = await axiosPrivate.post(`/api/v1/get-audit-logs`, await e(params));
  const parsed = JSON.parse(await d(res.data));

  return {
    data: parsed.data,
    total: parsed.recordsTotal,
    filteredTotal: parsed.recordsFiltered,
  };
}

export default function AuditLogs() {
  const [districts, setDistricts] = useState<any[]>([]);
  const [tehsils, setTehsils] = useState<any[]>([]);
  const [villages, setVillages] = useState<any[]>([]);
  const [khewats, setKhewats] = useState<any[]>([]);
  const [khatas, setKhatas] = useState<any[]>([]);
  const [khasras, setKhasras] = useState<any[]>([]);

  const [selectedDistrict, setSelectedDistrict] = useState("");
  const [selectedTehsil, setSelectedTehsil] = useState("");
  const [selectedVillage, setSelectedVillage] = useState("");
  const [selectedKhewat, setSelectedKhewat] = useState<any>(null);
  const [selectedKhata, setSelectedKhata] = useState<any>(null);
  const [selectedKhasra, setSelectedKhasra] = useState<any>(null);

  const [data, setData] = useState<any[]>([]);
  const [total, setTotal] = useState(0);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");
  const [isLoading, setIsLoading] = useState(false);

  // Dialog state - changed to store khasraId instead of full record
  const [historyId, setHistoryId] = useState<string | null>(null);

  const selectedData = {
    district: selectedDistrict,
    tehsil: selectedTehsil,
    village: selectedVillage,
    khewat: selectedKhewat?.value?.toString() || "",
    khata: selectedKhata?.value?.toString() || "",
    khasra: selectedKhasra?.value?.toString() || "",
  };

  const handleViewClick = (record: any) => {
    setHistoryId(record.id);
  };

  // remove action from columns and pass handleViewClick to getAuditColumns for export buttons
  const getExportColumns = () => {
    const allColumns = getAuditColumns(handleViewClick);
    return allColumns.filter(col => { 
      const hasActionInAccessor = 'accessorKey' in col && col.accessorKey === 'actions';
      return !hasActionInAccessor;
    });
  };

  // History table columns
  const auditLogHistoryColumns: ColumnDef<Jamabandi>[] = [
    { 
      accessorKey: "sno", 
      header: "S.No.", 
      cell: ({ row, table }) => row.index + 1 + table.getState().pagination.pageIndex * table.getState().pagination.pageSize 
    },
    { accessorKey: "id", header: "ID" },
    { accessorKey: "mutation_type_list", header: "Mutation Type" },
    { accessorKey: "mutation_no_list", header: "Mutation Number" },
    { accessorKey: "qism_zameen", header: "Qism Zameen" },
    { accessorKey: "area_marla", header: "Area(Marla)" },
    { accessorKey: "area_kanal", header: "Area(Kanal)" },
    { accessorKey: "khasra_no", header: "Khasra No" },
    
    // Cultivator with highlighting
    {
      accessorKey: "kast_str",
      header: "Cultivator",
      cell: ({ row, table }) => {
        const allRows = table.getRowModel().rows;
        const currentIndex = row.index;
        const currentValue = row.original.kast_str || "";
        const status = row.original.status || "";
        
        // Compare with PREVIOUS row (index - 1)
        // First record (index 0) is legacy, so no highlighting
        const oldValue = currentIndex > 0 
          ? allRows[currentIndex - 1].original.kast_str || ""
          : "";

        const highlightJsonObject = [{
          oldValue: oldValue,
          currentValue: currentValue,
          status: status,
          khasraID: row.original.id
        }];

        return (
          <div className="px-2 py-1 whitespace-pre-wrap" dir="ltr">
            {oldValue ? (
              <HighlightedWords jsonObj={highlightJsonObject} />
            ) : (
              <span>{currentValue}</span>
            )}
          </div>
        );
      }
    },
    
    // Owner with highlighting
    {
      accessorKey: "owner_str",
      header: "Owner",
      cell: ({ row, table }) => {
        const allRows = table.getRowModel().rows;
        const currentIndex = row.index;
        const currentValue = row.original.owner_str || "";
        const status = row.original.status || "";
        
        // Compare with PREVIOUS row (index - 1)
        // First record (index 0) is legacy, so no highlighting
        const oldValue = currentIndex > 0 
          ? allRows[currentIndex - 1].original.owner_str || ""
          : "";

        const highlightJsonObject = [{
          oldValue: oldValue,
          currentValue: currentValue,
          status: status,
          khasraID: row.original.id
        }];

        return (
          <div className="px-2 py-1 whitespace-pre-wrap" dir="ltr">
            {oldValue ? (
              <HighlightedWords jsonObj={highlightJsonObject} />
            ) : (
              <span>{currentValue}</span>
            )}
          </div>
        );
      }
    },
    
    { accessorKey: "patti", header: "Patti Name" },
    { accessorKey: "khata_no", header: "Khata No." },
    { accessorKey: "khewat_no", header: "Khewat No." },
    { accessorKey: "name", header: "Updated By" },
    { accessorKey: "updatedDate", header: "Updated On" },
    { accessorKey: "remark", header: "Remark" },
    {
      accessorKey: "status",
      header: "Status",
      cell: ({ row }) => {
        const status = row.original.status;
        if (!status) return "";
        const rowStatus = status.toUpperCase();
        switch (rowStatus) {
          case "JAMABANDI_APPROVED":
            return "Freezed";
          case "JAMABANDI_REOPENED":
            return "Unfreezed";
          case "JAMABANDI_EDITED":
            return "Edited";
          case "JAMABANDI_SUBMITTED":
            return "Pending";
          case "JAMABANDI_VERIFIED":
            return "Verified";
          case "JAMABANDI_RESUBMITTED":
            return "Re-submitted";
          case "JAMABANDI_REJECTED":
            return "Rejected";
          case "JAMABANDI_CLARIFICATION_REQUIRED":
            return "Sent For Clarification";
          case "JAMABANDI_UNDER_VERIFICATION":
            return "Verification Pending";
          case "MUTATION_SUBMITTED":
            return "Mutated";
          default:
            return "";
        }
      }
    }
  ];


   

  useEffect(() => {
    if (!selectedKhewat) return; 

    setIsLoading(true);
    getAuditLogs({ pageIndex, pageSize, sorting, globalFilter, selectedData })
      .then((res) => {
        setData(res.data);
        setTotal(res.total);
      })
      .finally(() => setIsLoading(false));
  }, [pageIndex, pageSize, sorting, globalFilter, selectedDistrict, selectedTehsil, selectedVillage, selectedKhewat, selectedKhata, selectedKhasra]);

  const fetchDistricts = async () => {
    const res = await axiosPrivate.post("/api/v1/get-districts");
    setDistricts(JSON.parse(await d(res.data)));
  };

  const fetchTehsil = async (districtId: string) => {
    const res = await axiosPrivate.post("/api/v1/get-tehsil-by-district", await e({ district: districtId }));
    setTehsils(JSON.parse(await d(res.data)));
  };

  const fetchVillages = async (tehsilId: string) => {
    const res = await axiosPrivate.post("/api/v1/get-village-by-tehsil", await e({ tehsil: tehsilId }));
    setVillages(JSON.parse(await d(res.data)));
  };

  const fetchKhewat = async (villageId: string) => {
    const res = await axiosPrivate.post("/api/v1/get-khewat-by-village", await e({ villageId }));
    setKhewats(JSON.parse(await d(res.data)));
  };

  const fetchKhata = async (khewatId: string) => {
    const res = await axiosPrivate.post("/api/v1/get-khata-by-khewat", await e({ villageId: selectedVillage, khewatId }));
    setKhatas(JSON.parse(await d(res.data)));
  };

  const fetchKhasra = async (khataId: string) => {
    const res = await axiosPrivate.post("/api/v1/get-khasra-by-khata", await e({ villageId: selectedVillage, khataId }));
    setKhasras(JSON.parse(await d(res.data)));
  };

  useEffect(() => { fetchDistricts(); }, []);

  return (
    <section>
      <InnerHeader />
      <Main>
        <div className="mb-6">
          <h1 className="text-2xl font-bold tracking-tight">Change Logs</h1>
          <p className="text-sm text-muted-foreground">Track all changes, role actions & application status</p>
        </div>

        <Card className="mb-4">
          <CardContent className="p-4 flex flex-wrap gap-3">
            <Select value={selectedDistrict} onValueChange={(val)=>{setSelectedDistrict(val);setSelectedTehsil("");setSelectedVillage("");setSelectedKhewat(null);setSelectedKhata(null);setSelectedKhasra(null);fetchTehsil(val);}}>
              <SelectTrigger className="w-52"><SelectValue placeholder="District" /></SelectTrigger>
              <SelectContent>{districts.map((d:any)=>(<SelectItem key={d.distId} value={d.distId.toString()}>{d.distNameE}</SelectItem>))}</SelectContent>
            </Select>

            <Select value={selectedTehsil} onValueChange={(val)=>{setSelectedTehsil(val);setSelectedVillage("");setSelectedKhewat(null);setSelectedKhata(null);setSelectedKhasra(null);fetchVillages(val);}}>
              <SelectTrigger className="w-52"><SelectValue placeholder="Tehsil" /></SelectTrigger>
              <SelectContent>{tehsils.map((t:any)=>(<SelectItem key={t.tehId} value={t.tehId.toString()}>{t.tehNameE}</SelectItem>))}</SelectContent>
            </Select>

            <Select value={selectedVillage} onValueChange={(val)=>{setSelectedVillage(val);setSelectedKhewat(null);setSelectedKhata(null);setSelectedKhasra(null);fetchKhewat(val);}}>
              <SelectTrigger className="w-52"><SelectValue placeholder="Village" /></SelectTrigger>
              <SelectContent>{villages.map((v:any)=>(<SelectItem key={v.villId} value={v.villId.toString()}>{v.villNameE}</SelectItem>))}</SelectContent>
            </Select>

            <ReactSelect options={khewats.map((k:any)=>({value:k.khewatid,label:k.khewatno}))} value={selectedKhewat} onChange={(opt:any)=>{setSelectedKhewat(opt);setSelectedKhata(null);setSelectedKhasra(null);if(opt)fetchKhata(opt.value);}} placeholder="Khewat" className="w-52" />
            <ReactSelect options={khatas.map((k:any)=>({value:k.khataid,label:k.khatano}))} value={selectedKhata} onChange={(opt:any)=>{setSelectedKhata(opt);setSelectedKhasra(null);if(opt)fetchKhasra(opt.value);}} placeholder="Khata" className="w-52" />
            <ReactSelect options={khasras.map((k:any)=>({value:k.khasraid,label:k.khasrano}))} value={selectedKhasra} onChange={(opt:any)=>setSelectedKhasra(opt||null)} placeholder="Khasra" className="w-52" />
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-2">
            {selectedKhewat ? (
              <>
                {/* Export Buttons */}
                <div className="flex justify-end mb-3 px-4 gap-2">
                  {/* <ExportButton
                    reportKey="AUDIT_LOG"
                    format="EXCEL"
                    columns={getExportColumns()}  
                    filters={{
                      selectedData: {
                        district: selectedDistrict,
                        tehsil: selectedTehsil,
                        village: selectedVillage,
                        khewat: selectedKhewat?.value?.toString() || "",
                        khata: selectedKhata?.value?.toString() || "",
                        khasra: selectedKhasra?.value?.toString() || "",
                      }
                    }}
                    apiEndPoint="/api/v1/get-audit-logs"
                  /> */}

                  <ExportButton
                    reportKey="AUDIT_LOG"
                    format="PDF"
                    columns={getExportColumns()}  
                    filters={{
                      selectedData: {
                        district: selectedDistrict,
                        tehsil: selectedTehsil,
                        village: selectedVillage,
                        khewat: selectedKhewat?.value?.toString() || "",
                        khata: selectedKhata?.value?.toString() || "",
                        khasra: selectedKhasra?.value?.toString() || "",
                      }
                    }}
                    apiEndPoint="/api/v1/get-audit-logs"
                  />
                </div>

                {/* DataTable */}
                <DataTable
                  columns={getAuditColumns(handleViewClick)}
                  data={data}
                  pageCount={Math.ceil(total / pageSize)}
                  totalRows={total}
                  isPaginated={false}
                  isLoading={isLoading}
                  state={{ sorting, columnFilters, globalFilter }}
                  manualPagination
                  manualSorting
                  manualFiltering
                  pageIndex={pageIndex}
                  pageSize={pageSize}
                  onPaginationChange={({ pageIndex, pageSize }) => { 
                    setPageIndex(pageIndex); 
                    setPageSize(pageSize); 
                  }}
                  onSortingChange={setSorting}
                  onColumnFiltersChange={setColumnFilters}
                  onGlobalFilterChange={setGlobalFilter}
                />
              </>
            ) : (
              <div className="flex flex-col items-center justify-center py-16 text-center">
                <svg 
                  className="w-16 h-16 text-muted-foreground/40 mb-4" 
                  fill="none" 
                  stroke="currentColor" 
                  viewBox="0 0 24 24"
                >
                  <path 
                    strokeLinecap="round" 
                    strokeLinejoin="round" 
                    strokeWidth={1.5} 
                    d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" 
                  />
                </svg>
                <h3 className="text-lg font-medium text-muted-foreground mb-1">
                  No Khewat Selected
                </h3>
                <p className="text-sm text-muted-foreground/70 max-w-md">
                  Please select District, Tehsil, Village, and Khewat from the filters above to view Change logs
                </p>
              </div>
            )}
          </CardContent>
        </Card>
        {/* <Card>
          <CardContent className="p-2">
            {selectedKhewat ? (
              <DataTable
                columns={getAuditColumns(handleViewClick)}
                data={data}
                pageCount={Math.ceil(total / pageSize)}
                totalRows={total}
                isPaginated={false}
                isLoading={isLoading}
                state={{ sorting, columnFilters, globalFilter }}
                manualPagination
                manualSorting
                manualFiltering
                pageIndex={pageIndex}
                pageSize={pageSize}
                onPaginationChange={({ pageIndex, pageSize }) => { setPageIndex(pageIndex); setPageSize(pageSize); }}
                onSortingChange={setSorting}
                onColumnFiltersChange={setColumnFilters}
                onGlobalFilterChange={setGlobalFilter}
              />
            ) : (
              <div className="flex flex-col items-center justify-center py-16 text-center">
                <svg 
                  className="w-16 h-16 text-muted-foreground/40 mb-4" 
                  fill="none" 
                  stroke="currentColor" 
                  viewBox="0 0 24 24"
                >
                  <path 
                    strokeLinecap="round" 
                    strokeLinejoin="round" 
                    strokeWidth={1.5} 
                    d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" 
                  />
                </svg>
                <h3 className="text-lg font-medium text-muted-foreground mb-1">
                  No Khewat Selected
                </h3>
                <p className="text-sm text-muted-foreground/70 max-w-md">
                  Please select District, Tehsil, Village, and Khewat from the filters above to view audit logs
                </p>
              </div>
            )}
          </CardContent>
        </Card> */}

        {/* History Dialog */}
        {/* <Dialog open={!!historyId} onOpenChange={() => setHistoryId(null)}>
          <DialogContent className="sm:max-w-[90vw] max-h-[90vh] flex flex-col">
            <DialogHeader>
              <DialogTitle>Log History</DialogTitle>
            </DialogHeader>
            {historyId && (
              <JamabandiHistory 
                khasraId={historyId.toUpperCase()} 
                jamabandiColumns={auditLogHistoryColumns} 
              />
            )}
          </DialogContent>
        </Dialog> */}

        {/* History Dialog */}
        <Dialog open={!!historyId} onOpenChange={() => setHistoryId(null)}>
          <DialogContent className="sm:max-w-[90vw] max-h-[90vh] flex flex-col">
            <DialogHeader>
              <div className="flex items-center justify-between">
                <DialogTitle>Log History</DialogTitle>
                {historyId && (
                  <div className="flex gap-2">
                    {/* <ExportButton
                      reportKey="AUDIT_LOG_HISTORY"
                      format="EXCEL"
                      columns={auditLogHistoryColumns.filter(col => {
                        const colAccessor = 'accessorKey' in col ? col.accessorKey : '';
                        return colAccessor !== 'id' && colAccessor !== 'sno';
                      })}
                      filters={{
                        khasraId: historyId.toUpperCase()
                      }}
                      apiEndPoint="/api/v1/get-history-by-khasra"
                    /> */}

                    <ExportButton
                      reportKey="AUDIT_LOG_HISTORY"
                      format="PDF"
                      columns={auditLogHistoryColumns.filter(col => {
                        const colAccessor = 'accessorKey' in col ? col.accessorKey : '';
                        return colAccessor !== 'id' && colAccessor !== 'sno'; 
                      })}
                      filters={{
                        khasraId: historyId.toUpperCase()
                      }}
                      apiEndPoint="/api/v1/get-history-by-khasra"
                    />
                  </div>
                )}
              </div>
            </DialogHeader>
            {historyId && (
              <JamabandiHistory 
                khasraId={historyId.toUpperCase()} 
                jamabandiColumns={auditLogHistoryColumns} 
              />
            )}
          </DialogContent>
        </Dialog>
      </Main>
    </section>
  );
}