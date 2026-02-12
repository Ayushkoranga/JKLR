// AuditLogs.tsx
import { useEffect, useState } from "react";
import { Main } from "@/components/layout/main";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Card, CardContent } from "@/components/ui/card";
import { Select, SelectTrigger, SelectValue, SelectContent, SelectItem } from "@/components/ui/select";
import ReactSelect from "react-select";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { DataTable } from "@/features/jamabandi/data-table";
import type { SortingState, ColumnFiltersState } from "@tanstack/react-table";
import { auditColumns } from "../reports/coulmns/mutationReportColumns";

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

  const selectedData = {
    district: selectedDistrict,
    tehsil: selectedTehsil,
    village: selectedVillage,
    khewat: selectedKhewat?.value?.toString() || "",
    khata: selectedKhata?.value?.toString() || "",
    khasra: selectedKhasra?.value?.toString() || "",
  };

  // ===== FETCH DATA WHEN FILTER CHANGES =====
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

  // ===== BASIC MASTER DATA =====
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
          <h1 className="text-2xl font-bold tracking-tight">Audit Logs</h1>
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
            {selectedKhewat.id && (
                <DataTable
                columns={auditColumns}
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
            )}
          </CardContent>
        </Card>
      </Main>
    </section>
  );
}
