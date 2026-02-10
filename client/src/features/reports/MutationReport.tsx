import { useEffect, useRef, useState } from "react";
import { Main } from "@/components/layout/main";
import { Card, CardContent } from "@/components/ui/card";
import ReactSelect from "react-select";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { DataTable } from "@/features/jamabandi/data-table";
import { getMutationColumns } from "@/features/reports/coulmns/mutationReportColumns";
import type { SortingState, ColumnFiltersState } from "@tanstack/react-table";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Label } from "@/components/ui/label";

type District = {
  distId: number;
  distNameE: string;
  distNameU: string;
};

type Tehsil = {
  tehId: number;
  tehNameE: string;
  tehNameU: string;
};

type Village = {
  villId: number;
  villNameE: string;
  villNameU: string;
};

const MutationReport = () => {

  const [activeTab] = useState<"MUTATION ANALYTICS">("MUTATION ANALYTICS");
  const [reportType, setReportType] = useState("DISTRICT");

  //const [reportType, setReportType] = useState<"DISTRICT" | "TEHSIL" | "VILLAGE">("DISTRICT");

  const [districts, setDistricts] = useState<District[]>([]);
  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [villages, setVillages] = useState<Village[]>([]);

  const [selectedDistrict, setSelectedDistrict] = useState("");
  const [selectedTehsil, setSelectedTehsil] = useState("");
  const [selectedVillage, setSelectedVillage] = useState("");

  const [data, setData] = useState<any[]>([]);
  const [total, setTotal] = useState(0);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [isLoading, setIsLoading] = useState(false);

  const [sorting, setSorting] = useState<SortingState>([]);
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");

  const tableState = { sorting, columnFilters, globalFilter };

  /* ================= RESET ON REPORT TYPE CHANGE ================= */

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

  /* ================= ANALYTICS API ================= */

  const fetchMutationAnalytics = async () => {
    try {
      setIsLoading(true);

      const params = {
        page: pageIndex,
        size: pageSize,
        reportType,
        filters: {
          distId: selectedDistrict,
          tehId: selectedTehsil,
          villId: selectedVillage,
        },
        draw: 1,
      };

      const res = await axiosPrivate.post("/api/analytics/get-mutation-analytics-report", await e(params));
      const parsed = JSON.parse(await d(res.data));

      setData(parsed.data);
      setTotal(parsed.recordsTotal ?? 0);

    } finally {
      setIsLoading(false);
    }
  };

  /* ================= INITIAL LOAD ================= */

  const initRef = useRef(false);
  useEffect(() => {
    if (initRef.current) return;
    initRef.current = true;
    fetchDistricts();
  }, []);

  /* ================= CONTROLLER ================= */

  useEffect(() => {
    if (activeTab === "MUTATION ANALYTICS") {
      fetchMutationAnalytics();
    }
  }, [selectedDistrict, selectedTehsil, selectedVillage, reportType, pageIndex, pageSize, sorting, columnFilters, globalFilter]);

  const handleReportTypeChange = (value: string) => {
    setReportType(value as "DISTRICT" | "TEHSIL" | "VILLAGE");
  };

  /* ================= UI ================= */

  return (
    <section>
      <Main>

        <div className="mb-6">
          <h1 className="text-2xl font-bold tracking-tight">Mutation Reports</h1>
          <p className="text-sm text-muted-foreground">Mutation workflow analytics</p>
        </div>

        {/* REPORT TYPE */}
        <Card className="mb-4">
          <CardContent className="p-4">
            {/* <div className="flex gap-6">
              {["DISTRICT", "TEHSIL", "VILLAGE"].map(type => (
                <label key={type} className="flex items-center gap-2 cursor-pointer">
                  <input type="radio" checked={reportType === type} onChange={() => setReportType(type as any)} />
                  {type}
                </label>
              ))}
            </div> */}
            <h2 className="text-lg font-semibold text-gray-800">
                Report Type
              </h2>


              <div className="inline-block rounded-md border border-gray-200 bg-gray-50 p-5">
                <RadioGroup
                  value={reportType}
                  onValueChange={handleReportTypeChange}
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
              </div>
          </CardContent>
        </Card>

        {/* FILTER CARD */}
        <Card className="mb-4">
          <CardContent className="p-4">
            <div className="flex flex-wrap gap-3">

              {/* District */}
              <ReactSelect
                options={districts.map(d => ({ value: d.distId.toString(), label: `${d.distNameE} / ${d.distNameU}` }))}
                value={districts.find(d => d.distId.toString() === selectedDistrict)
                  ? { value: selectedDistrict, label: districts.find(d => d.distId.toString() === selectedDistrict)!.distNameE }
                  : null}
                onChange={(opt) => {
                  setSelectedDistrict(opt?.value || "");
                  setSelectedTehsil("");
                  setSelectedVillage("");
                  if (opt) fetchTehsil(opt.value);
                }}
                placeholder="Select District"
                isClearable
                className="w-60"
              />

              {/* Tehsil */}
              <ReactSelect
                options={tehsils.map(t => ({ value: t.tehId.toString(), label: `${t.tehNameE} / ${t.tehNameU}` }))}
                value={tehsils.find(t => t.tehId.toString() === selectedTehsil)
                  ? { value: selectedTehsil, label: tehsils.find(t => t.tehId.toString() === selectedTehsil)!.tehNameE }
                  : null}
                onChange={(opt) => {
                  setSelectedTehsil(opt?.value || "");
                  setSelectedVillage("");
                  if (opt) fetchVillages(opt.value);
                }}
                placeholder="Select Tehsil"
                isClearable
                isDisabled={reportType === "DISTRICT"}
                className="w-60"
              />

              {/* Village */}
              <ReactSelect
                options={villages.map(v => ({ value: v.villId.toString(), label: `${v.villNameE} / ${v.villNameU}` }))}
                value={villages.find(v => v.villId.toString() === selectedVillage)
                  ? { value: selectedVillage, label: villages.find(v => v.villId.toString() === selectedVillage)!.villNameE }
                  : null}
                onChange={(opt) => setSelectedVillage(opt?.value || "")}
                placeholder="Select Village"
                isClearable
                isDisabled={reportType !== "VILLAGE"}
                className="w-60"
              />

            </div>
          </CardContent>
        </Card>

        {/* TABLE */}
        <Card>
          <CardContent className="p-2">
            <DataTable
              columns={getMutationColumns(reportType)}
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
              onPaginationChange={({ pageIndex, pageSize }) => {
                setPageIndex(pageIndex);
                setPageSize(pageSize);
              }}
            />
          </CardContent>
        </Card>

      </Main>
    </section>
  );
};

export default MutationReport;
