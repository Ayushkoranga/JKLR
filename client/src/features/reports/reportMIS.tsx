import { useEffect, useState } from "react";
import { Main } from "@/components/layout/main";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { FileDown } from "lucide-react";

import { DataTable } from "@/features/jamabandi/data-table";
import { getReportMISColumns } from "@/features/reports/coulmns/reportMISColumns";
import type { ReportMISColumn } from "@/features/reports/coulmns/reportMISColumns";

import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import type { SortingState, ColumnFiltersState, } from "@tanstack/react-table";
import ReactSelect from "react-select";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Label } from "@/components/ui/label";
import { ExportButton } from "./exportUtil";



const ReportMIS = () => {

  // type District = {
  //   distId: number;
  //   distNameE: string;
  //   distNameU: string;
  // };

  type DistrictMISCounts = {
    total_districts: number;
    initiated_districts: number;
    completed_districts: number;
  };

  type TehsilMISCounts = {
    total_tehsils: number;
    initiated_tehsils: number;
    completed_tehsils: number;
  };

  type VillageMISCounts = {
    total_villages: number;
    initiated_villages: number;
    completed_villages: number;
  };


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

  type village = {
    villId: number;
    villNameE: string;
    villNameU: string;
  };



  const [data, setData] = useState<ReportMISColumn[]>([]);
  const [isLoading, setIsLoading] = useState(false);

  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [total, setTotal] = useState(0);

  const [sorting, setSorting] = useState<SortingState>([]);
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");

  const [districts, setDistricts] = useState<District[]>([]);
  const [villageTehsils, setVillageTehsils] = useState<any[]>([]);


  const [tehsilDistrictId, setTehsilDistrictId] = useState("");

  const [villageDistrictId, setVillageDistrictId] = useState("");
  const [villageTehsilId, setVillageTehsilId] = useState("");

  const [districtMIS, setDistrictMIS] = useState<DistrictMISCounts | null>(null);
  const [tehsilMIS, setTehsilMIS] = useState<TehsilMISCounts | null>(null);
  const [villageMIS, setVillageMIS] = useState<VillageMISCounts | null>(null);

  // ================= Report Filter States (Radio Based) =================
  const [reportDistrictId, setReportDistrictId] = useState("");
  const [reportTehsilId, setReportTehsilId] = useState("");
  const [reportTehsils, setReportTehsils] = useState<any[]>([]);




  const tableState = {
    sorting,
    columnFilters,
    globalFilter,
  };

  const [activeTab, setActiveTab] = useState<
    "MIS SUMMARY" | "DETAILED ANALYTICS" | "ERROR MANAGEMENT"
  >("MIS SUMMARY");

  const [selectedDistrict, setSelectedDistrict] = useState<string>(""); // chosen district
  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [selectedTehsils, setSelectedTehsils] = useState<string>(""); // chosen tehsil
  const [selectedVillage, setSelectedVillages] = useState<string>(""); // chosen village
  const [villages, setVillages] = useState<village[]>([]);
  const [selectedData, setSelectedData] = useState({
    district: "",
    tehsil: "",
    village: "",
  });

  const [filters, setFilters] = useState<ColumnFiltersState>([]);

  const [reportType, setReportType] = useState("DISTRICT");



  const fetchTehsil = async (disrictId: string) => {
    try {
      const param = {
        district: disrictId,
      };
      const response = await axiosPrivate.post(
        "/api/v1/get-tehsil-by-district",
        await e(param)
      );
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        //   console.log(result)
        setTehsils(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchVillages = async (tehsilId: string) => {
    try {
      const param = {
        tehsil: tehsilId,
      };
      const response = await axiosPrivate.post(
        "/api/v1/get-village-by-tehsil",
        await e(param)
      );
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        //   console.log(result)
        setVillages(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };



  // district level MIS counts
  const fetchDistrictMIS = async () => {
    try {
      //  alert("fetching district level MIS counts");
      // const res = await axiosPrivate.post("/api/analytics/get-district-level-counts");
      const param = {
        distId: selectedDistrict,
        tehId: selectedTehsils,
        villId: selectedVillage
      }
      console.log(param)
      const res = await axiosPrivate.post("/api/analytics/get-dist-teh-vill-report-count", await e({ param }));
      const parsed = JSON.parse(await d(res.data));
      console.log("District MIS counts response:", parsed);

      parsed.map((e: any) => {
        console.log(e)
        if (e.level_name == "DISTRICT") {

          const distObj = {
            total_districts: e.total_count,
            initiated_districts: e.total_initiated,
            completed_districts: e.total_freezed
          }
          setDistrictMIS(distObj);

        } else if (e.level_name == "TEHSIL") {
          const tehObj = {
            total_tehsils: e.total_count,
            initiated_tehsils: e.total_initiated,
            completed_tehsils: e.total_freezed
          }
          setTehsilMIS(tehObj)
        } else {
          const villObj = {
            total_villages: e.total_count,
            initiated_villages: e.total_initiated,
            completed_villages: e.total_freezed
          }
          setVillageMIS(villObj)
        }

      })

    } catch (err) {
      console.error("Failed to load district MIS counts", err);
    }
  };

  const fetchDistricts = async () => {
    try {
      const res = await axiosPrivate.post("/api/v1/get-districts");
      const parsed = JSON.parse(await d(res.data));
      setDistricts(parsed);
    } catch (err) {
      console.error("Failed to load districts", err);
    }
  };

  useEffect(() => {
    fetchDistricts();
    if (activeTab === "MIS SUMMARY")
      fetchDistrictMIS();

    if (activeTab === "DETAILED ANALYTICS") {

      fetchMISReport()

    }

  }, [selectedDistrict, selectedTehsils, selectedVillage, activeTab, pageIndex, pageSize, sorting, filters, globalFilter,reportType]);


  // by default report type is DISTRICT for now 


  useEffect(() => {
    if (reportType !== "VILLAGE") {
      setReportTehsilId("");
      setReportTehsils([]);
    }
  }, [reportType]);

  useEffect(() => {
    // fetchVillageTehsilsByDistrict(villageDistrictId);
    setVillageTehsilId(""); // reset when district changes
  }, [villageDistrictId]);


  const handleExport = async (type: "EXCEL" | "PDF") => {
    const payload = {
      reportType: "MIS",
      exportType: type,
    };

    const res = await axiosPrivate.post(
      "/api/v1/export-mis-report",
      await e(payload),
      { responseType: "blob" }
    );

    const blob = new Blob([res.data]);
    const url = window.URL.createObjectURL(blob);

    const a = document.createElement("a");
    a.href = url;
    a.download = `MIS_Report.${type === "EXCEL" ? "xlsx" : "pdf"}`;
    a.click();
    window.URL.revokeObjectURL(url);
  };



  const fetchMISReport = async () => {
    try {
      setIsLoading(true);

      const params = {
        page: pageIndex,
        size: pageSize,
        // sortField: sorting[0]?.id || "id",
        // sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
        search: globalFilter || "",
        distId: selectedDistrict,
        tehId: selectedTehsils,
        villId: selectedVillage,
        reportType:reportType,
        draw: 1,
      };

      const res = await axiosPrivate.post(
        "/api/analytics/get-detailed-analytic-report",
        await e(params)
      );

      const parsed = JSON.parse(await d(res.data));

      console.log("parsed  ", parsed)

      setData(parsed.data);
      setTotal(parsed.recordsTotal ?? 0);

    } catch (error) {
      console.error("Error fetching MIS report", error);
      setData([]);
      setTotal(0);
    } finally {
      setIsLoading(false);
    }
  };




  return (
    <section>
      <Main>
        <div className="mb-6">
          <h1 className="text-2xl font-bold tracking-tight">
            Reports (MIS)
          </h1>
          <p className="text-sm text-muted-foreground">
            Management Information System summary report
          </p>
        </div>

        <div className="border-b mb-6">
          <div className="flex gap-6">
            {[
              { key: "MIS SUMMARY", label: "MIS Summary" },
              { key: "DETAILED ANALYTICS", label: "Detailed Analytics" },
              { key: "ERROR MANAGEMENT", label: "Error Management" }
            ].map((tab) => (
              <button
                key={tab.key}
                onClick={() => setActiveTab(tab.key as any)}
                className={`pb-2 text-sm font-medium border-b-2 transition-colors
          ${activeTab === tab.key
                    ? "border-primary text-primary"
                    : "border-transparent text-muted-foreground hover:text-foreground"
                  }
        `}
              >
                {tab.label}
              </button>
            ))}
          </div>
        </div>

        {activeTab === "MIS SUMMARY" && (

        <Card>
          <CardContent className="p-4 space-y-4">

            {/* District / Tehsil / Village Selects */}
            <div className="flex flex-col sm:flex-row sm:flex-wrap gap-3">

              {/* District */}
              <ReactSelect
                options={districts.map((dist) => ({ value: dist.distId, label: `${dist.distNameE} / ${dist.distNameU}` }))}
                value={
                  selectedDistrict
                    ? (() => {
                      const dist = districts.find(
                        (d) => d.distId.toString() === selectedDistrict
                      );
                      return dist
                        ? { value: dist.distId, label: `${dist.distNameE} / ${dist.distNameU}` }
                        : null;
                    })()
                    : null
                }
                onChange={(option) => {
                  if (!option) return;
                  setSelectedDistrict(option.value.toString());
                  // if (isMasterAdmin) { fetchTehsil(option.value.toString()) }
                  setSelectedTehsils("");
                  setSelectedVillages("");
                  fetchTehsil(option.value.toString())
                }}
                placeholder="Select District"
                className="w-full sm:w-48 text-sm"
                classNamePrefix="react-select"
                menuPlacement="auto"
              />

              {/* Tehsil */}
              <ReactSelect
                options={tehsils.map((teh) => ({ value: teh.tehId, label: `${teh.tehNameE} / ${teh.tehNameU}` }))}
                value={
                  selectedTehsils
                    ? (() => {
                      const teh = tehsils.find(
                        (t) => t.tehId.toString() === selectedTehsils
                      );
                      return teh
                        ? { value: teh.tehId, label: `${teh.tehNameE} / ${teh.tehNameU}` }
                        : null;
                    })()
                    : null
                }
                onChange={(option) => {
                  if (!option) return;
                  setSelectedTehsils(option.value.toString());
                  setSelectedVillages("");
                  fetchVillages(option.value.toString());
                }}
                placeholder="Select Tehsil"
                className="w-full sm:w-48 text-sm"
                classNamePrefix="react-select"
                menuPlacement="auto"
              />

              {/* Village */}
              <ReactSelect
                options={villages.map((vill) => ({ value: vill.villId, label: `${vill.villNameE} / ${vill.villNameU}` }))}
                value={
                  selectedVillage
                    ? (() => {
                      const vill = villages.find((t) => t.villId.toString() === selectedVillage);
                      return vill
                        ? { value: vill.villId, label: `${vill.villNameE} / ${vill.villNameU}` }
                        : null;
                    })()
                    : null
                }
                onChange={(option) => {
                  if (!option) return;
                  setSelectedVillages(option.value.toString());
                  setSelectedData((prev) => ({
                    ...prev,
                    village: option.value.toString(),
                  }));

                  setFilters((oldFilters) => {
                    const currentFilters = Array.isArray(oldFilters) ? oldFilters : [];
                    const withoutVillage = currentFilters.filter((f) => f.id !== "village");
                    return [...withoutVillage, { id: "village", value: option.value.toString() }];
                  });
                }}
                placeholder="Select Village"
                className="w-full sm:w-48 text-sm"
                classNamePrefix="react-select"
                menuPlacement="auto"
              />

            </div>
          </CardContent>
        </Card>
)}
        {activeTab === "MIS SUMMARY" && (
          <Card>
            <CardContent className="p-4 space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">

                {/* District Level Card */}
                <Card>
                  <div className="border-b px-4 py-3 flex justify-center">
                    <h3 className="text-lg font-semibold">
                      District Level
                    </h3>
                  </div>
                  <CardContent className="p-4 space-y-2">
                    <div className="text-lg">
                      <p>
                        <span className="font-medium">Total Districts:</span>{" "}
                        {districtMIS?.total_districts ?? "-"}
                      </p>
                      <p>
                        <span className="font-medium">Total Districts Initiated:</span>{" "}
                        {districtMIS?.initiated_districts ?? "-"}
                      </p>
                      <p>
                        <span className="font-medium">
                          Total Districts Completed / Freezed:
                        </span>{" "}
                        {districtMIS?.completed_districts ?? "-"}
                      </p>
                    </div>
                  </CardContent>
                </Card>

                {/* Tehsil Level Card */}
                <Card>
                  <div className="border-b px-4 py-3 flex justify-center">
                    <h3 className="text-lg font-semibold">
                      Tehsil Level
                    </h3>
                  </div>

                  <CardContent className="p-4 space-y-3">

                    <div className="text-lg space-y-1">
                      <p>
                        <span className="font-medium">Total Tehsils:</span>{" "}
                        {tehsilMIS?.total_tehsils ?? "-"}
                      </p>
                      <p>
                        <span className="font-medium">Total Tehsils Initiated:</span>{" "}
                        {tehsilMIS?.initiated_tehsils ?? "-"}
                      </p>
                      <p>
                        <span className="font-medium">
                          Total Tehsils Completed / Freezed:
                        </span>{" "}
                        {tehsilMIS?.completed_tehsils ?? "-"}
                      </p>
                    </div>
                  </CardContent>
                </Card>
                {/* Village Level Card */}
                <Card>
                  <div className="border-b px-4 py-3 flex justify-center">
                    <h3 className="text-lg font-semibold">
                      Village Level
                    </h3>
                  </div>

                  <CardContent className="p-4 space-y-4">

                    <div className="text-lg space-y-1">
                      <p>
                        <span className="font-medium">Total Villages:</span>{" "}
                        {villageMIS?.total_villages ?? "-"}
                      </p>
                      <p>
                        <span className="font-medium">Total Villages Initiated:</span>{" "}
                        {villageMIS?.initiated_villages ?? "-"}
                      </p>
                      <p>
                        <span className="font-medium">
                          Total Villages Completed / Freezed:
                        </span>{" "}
                        {villageMIS?.completed_villages ?? "-"}
                      </p>
                    </div>
                  </CardContent>
                </Card>
              </div>

            </CardContent>
          </Card>

        )}

        {/* ===================== TABLE CARD ===================== */}
        {activeTab === "DETAILED ANALYTICS" && (
          <Card>
            <CardContent className="pl-2">

              <h2 className="text-lg font-semibold text-gray-800">
                Report Type
              </h2>


              <div className="inline-block rounded-md border border-gray-200 bg-gray-50 p-5">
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
              </div>

              <div className="flex items-center justify-end mb-3 px-4">
                {/* <Button
                  variant="outline"
                  size="sm"
                  onClick={() => handleExport("EXCEL")}
                >
                  <FileDown className="mr-2 h-4 w-4" />
                  Export Excel
                </Button> */}
                <ExportButton
  reportKey="MIS"
  format="EXCEL"
  columns={getReportMISColumns(reportType)}
  filters={{reportType}}
  apiEndPoint={ "/api/analytics/get-detailed-analytic-report"}
/>

<ExportButton
  reportKey="MIS"
  format="PDF"
  columns={getReportMISColumns(reportType)}
  filters={{reportType }}
  apiEndPoint={ "/api/analytics/get-detailed-analytic-report"}
/>

              </div>

              <div className="-mx-4 flex-1 overflow-auto px-4 py-1">
                <DataTable
                  columns={getReportMISColumns(reportType)}
                  data={data}
                  pageCount={Math.ceil(total / pageSize)}
                  totalRows={total}
                  isLoading={isLoading}

                  state={tableState}
                  isPaginated={true}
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
              </div>

            </CardContent>
          </Card>
        )}
        {/* </CardContent>
        </Card> */}

      </Main>
    </section>
  );


};
export default ReportMIS;