import { useEffect, useRef, useState } from "react";
import { Main } from "@/components/layout/main";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Card, CardContent } from "@/components/ui/card";
import ReactSelect from "react-select";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { DataTable } from "@/features/jamabandi/data-table";
import { getLockColumns } from "@/features/reports/coulmns/mutationReportColumns";
import type { SortingState, ColumnFiltersState } from "@tanstack/react-table";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Label } from "@/components/ui/label";
import { ExportButton } from "../reports/exportUtil";


/* ================= TYPES ================= */

type District = { distId: number; distNameE: string; distNameU: string };
type Tehsil = { tehId: number; tehNameE: string; tehNameU: string };
type Village = { villId: number; villNameE: string; villNameU: string };

const HierarchyLockReport = () => {

  /* ================= TAB ================= */

  const [activeTab, setActiveTab] = useState<"MUTATION ANALYTICS">("MUTATION ANALYTICS");
  const [reportType, setReportType] = useState("DISTRICT");

  /* ================= FILTERS ================= */

  const [districts, setDistricts] = useState<District[]>([]);
  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [villages, setVillages] = useState<Village[]>([]);

  const [selectedDistrict, setSelectedDistrict] = useState("");
  const [selectedTehsil, setSelectedTehsil] = useState("");
  const [selectedVillage, setSelectedVillage] = useState("");

  /* ================= TABLE ================= */

  const [data, setData] = useState<any[]>([]);
  const [total, setTotal] = useState(0);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [isLoading, setIsLoading] = useState(false);

  const [sorting, setSorting] = useState<SortingState>([]);
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");

  const tableState = { sorting, columnFilters, globalFilter };

  /* ================= RESET ON RADIO ================= */

  useEffect(() => {
    if (reportType === "DISTRICT") {
      setSelectedTehsil("");
      setSelectedVillage("");
    }
    if (reportType === "TEHSIL") {
      setSelectedVillage("");
    }
  }, [reportType]);

  /* ================= DROPDOWN APIs ================= */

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


  const fetchMutationAnalytics = async () => {
    try {
      setIsLoading(true);

      const params = {
        page: pageIndex,
        size: pageSize,
        filters: {
          reportType,
          distId: selectedDistrict,
          tehId: selectedTehsil,
          villId: selectedVillage,
        },
        draw: 1,
      };

      const res = await axiosPrivate.post("/api/analytics/get-lock-report", await e(params));
      const parsed = JSON.parse(await d(res.data));

      // console.log("parsed ",parsed)
      setData(parsed.data);
      setTotal(parsed.recordsTotal ?? 0);

    } finally {
      setIsLoading(false);
    }
  };

  const initRef = useRef(false);
  useEffect(() => {
    if (initRef.current) return;
    initRef.current = true;
    fetchDistricts();
  }, []);


  useEffect(() => {
    if (activeTab === "MUTATION ANALYTICS") {
      fetchMutationAnalytics();
    }
  }, [
    activeTab,
    reportType,
    selectedDistrict,
    selectedTehsil,
    selectedVillage,
    pageIndex,
    pageSize,
    sorting,
    columnFilters,
    globalFilter
  ]);

  /* ================= UI ================= */

  return (
    <section>
      <InnerHeader/>
      <Main>

        <div className="mb-6">
          <h1 className="text-2xl font-bold tracking-tight">District/Tehsil/Village Reports</h1>
        </div>

        {/* ================= TABS ================= */}

        {/* <div className="border-b mb-6">
          <div className="flex gap-6">
            {["MUTATION ANALYTICS"].map(tab => (
              <button
                key={tab}
                onClick={() => setActiveTab(tab as any)}
                className={`pb-2 text-sm font-medium border-b-2 ${
                  activeTab === tab
                    ? "border-primary text-primary"
                    : "border-transparent text-muted-foreground"
                }`}
              >
                {tab}
              </button>
            ))}
          </div>
        </div> */}
        {activeTab === "MUTATION ANALYTICS" && (
          <>
            {/* REPORT TYPE */}
            <Card className="mb-4">
              <CardContent className="p-4">
                 
                <RadioGroup
                  value={reportType}
                  onValueChange={setReportType}
                  className="flex flex-col sm:flex-row sm:items-center sm:space-x-4 space-y-3 sm:space-y-0"
                >
                  <div className="flex items-center space-x-2">
                    <RadioGroupItem value="DISTRICT" id="DISTRICT" />
                    <Label htmlFor="DISTRICT">DISTRICT</Label>
                  </div>

                  <div className="flex items-center space-x-2">
                    <RadioGroupItem value="TEHSIL" id="TEHSIL" />
                    <Label htmlFor="TEHSIL">TEHSIL</Label>
                  </div>

                  <div className="flex items-center space-x-2">
                    <RadioGroupItem value="VILLAGE" id="VILLAGE" />
                    <Label htmlFor="VILLAGE">VILLAGE</Label>
                  </div>
                </RadioGroup>
              </CardContent>
            </Card>

            {/* FILTERS */}
            <Card className="mb-4">
              <CardContent className="p-4 flex flex-wrap gap-3">

                <ReactSelect
                  options={districts.map(d => ({ value: d.distId.toString(), label: d.distNameE }))}
                  value={districts.find(d=>d.distId.toString()===selectedDistrict)
                    ? {value:selectedDistrict,label:districts.find(d=>d.distId.toString()===selectedDistrict)!.distNameE}
                    : null}
                  onChange={(opt)=>{
                    setSelectedDistrict(opt?.value||"");
                    setSelectedTehsil("");
                    setSelectedVillage("");
                    if(opt) fetchTehsil(opt.value);
                  }}
                  placeholder="Select District"
                  isClearable
                  className="w-60"
                />

                <ReactSelect
                  options={tehsils.map(t => ({ value: t.tehId.toString(), label: t.tehNameE }))}
                  value={tehsils.find(t=>t.tehId.toString()===selectedTehsil)
                    ? {value:selectedTehsil,label:tehsils.find(t=>t.tehId.toString()===selectedTehsil)!.tehNameE}
                    : null}
                  onChange={(opt)=>{
                    setSelectedTehsil(opt?.value||"");
                    setSelectedVillage("");
                    if(opt) fetchVillages(opt.value);
                  }}
                  isDisabled={reportType==="DISTRICT"}
                  placeholder="Select Tehsil"
                  isClearable
                  className="w-60"
                />

                <ReactSelect
                  options={villages.map(v => ({ value: v.villId.toString(), label: v.villNameE }))}
                  value={villages.find(v=>v.villId.toString()===selectedVillage)
                    ? {value:selectedVillage,label:villages.find(v=>v.villId.toString()===selectedVillage)!.villNameE}
                    : null}
                  onChange={(opt)=>setSelectedVillage(opt?.value||"")}
                  isDisabled={reportType!=="VILLAGE"}
                  placeholder="Select Village"
                  isClearable
                  className="w-60"
                />

              </CardContent>
            </Card>

            {/* TABLE */}
            <Card>
              <CardContent className="p-2">
                <div className="flex justify-end mb-3 px-4">
                  <ExportButton
                    reportKey="LockReport"
                    format="EXCEL"
                    columns={getLockColumns(reportType)}
                    filters={{
                      reportType,
                      distId: selectedDistrict,
                      tehId: selectedTehsil,
                      villId: selectedVillage
                    }}
                    apiEndPoint="/api/analytics/get-lock-report"
                  />

                  <ExportButton
                    reportKey="LockReport"
                    format="PDF"
                    columns={getLockColumns(reportType)}
                    filters={{
                      reportType,
                      distId: selectedDistrict,
                      tehId: selectedTehsil,
                      villId: selectedVillage
                    }}
                    apiEndPoint="/api/analytics/get-lock-report"
                  />
                </div>

                <DataTable
                  columns={getLockColumns(reportType)}
                  data={data}
                  pageCount={Math.ceil(total / pageSize)}
                  totalRows={total}
                  isLoading={isLoading}
                  state={tableState}
                  isPaginated
                  onSortingChange={setSorting}
                  onColumnFiltersChange={setColumnFilters}
                  onGlobalFilterChange={setGlobalFilter}
                  manualPagination
                  manualSorting
                  manualFiltering
                  pageIndex={pageIndex}
                  pageSize={pageSize}
                  onPaginationChange={({ pageIndex, pageSize })=>{
                    setPageIndex(pageIndex);
                    setPageSize(pageSize);
                  }}
                />
              </CardContent>
            </Card>
          </>
        )}

      </Main>
    </section>
  );
};

export default HierarchyLockReport;
