import { useEffect, useRef, useState } from "react";
import { Main } from "@/components/layout/main";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { CalendarIcon, FileDown } from "lucide-react";

import { DataTable } from "@/features/jamabandi/data-table";
import { getErrorReportMISColumns, getReportMISColumns, type ReportMISColumn } from "@/features/reports/coulmns/reportMISColumns";
// import { getErrorReportMISColumns } from "@/features/reports/coulmns/reportMISColumns";

import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import type { SortingState, ColumnFiltersState, } from "@tanstack/react-table";
import ReactSelect from "react-select";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Label } from "@/components/ui/label";
import { ExportButton } from "./exportUtil";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { Calendar } from "@/components/ui/calendar";
import { format } from "date-fns"
import { InnerHeader } from "@/components/layout/structure/InnerHeader";

const ReportMIS = () => {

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

  type Overview = {
    totalKhewats: number;
    totalKhatas: number;
    totalKhasras: number;
    totalKhasrasEdited: number;
    khasraPendingChecker: number;
    khasraPendingApprover: number;
    totalRejected: number;
    totalResubmitted: number;
    totalApprovedFreezed: number;
  }

  type MasterErrorType = {
    id: number;
    errorType: string;
  };

  type ErrorSelectOption = {
    value: number;
    label: string;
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


  const [progressOverview, setProgressOverview] = useState<Overview | null>(null);
  const [tehsilMIS, setTehsilMIS] = useState<TehsilMISCounts | null>(null);
  const [villageMIS, setVillageMIS] = useState<VillageMISCounts | null>(null);

  const [districtMIS, setDistrictMIS] = useState<DistrictMISCounts | null>(null);


  const tableState = {
    sorting,
    columnFilters,
    globalFilter,
  };

  const [activeTab, setActiveTab] = useState<
    "MIS SUMMARY" | "DETAILED ANALYTICS" | "ERROR MANAGEMENT" | "PROGRESS OVERVIEW"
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

  const [masterError, setMasterError] = useState<MasterErrorType[]>([]);
  const [selectedMasterError, setSelectedMasterError] = useState<ErrorSelectOption | null>(null);

  const masterErrorOptions: ErrorSelectOption[] = masterError.map(me => ({
    value: me.id,
    label: me.errorType,
  }));

  const [subError, setSubError] = useState<MasterErrorType[]>([]);
  const [selectedSubError, setSelectedSubError] = useState<ErrorSelectOption | null>(null);

  const subErrorOptions: ErrorSelectOption[] = subError.map(se => ({
    value: se.id,
    label: se.errorType,
  }));

  // const [pendingMasterErrorId, setPendingMasterErrorId] = useState<number | null>(null);
  // const [pendingSubErrorId, setPendingSubErrorId] = useState<number | null>(null);

  const { auth } = useAuth() as { auth: AuthType };
  const roles = auth?.roles ?? [];
  const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");

  const [fromOnDate, setFromOnDate] = useState<Date | undefined>()
  const [toDate, setToDate] = useState<Date | undefined>()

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

      const param = {
        distId: selectedDistrict,
        tehId: selectedTehsils,
        villId: selectedVillage
      }
      // console.log(param)
      const res = await axiosPrivate.post("/api/analytics/get-dist-teh-vill-report-count", await e({ param }));
      const parsed = JSON.parse(await d(res.data));
      // console.log("District MIS counts response:", parsed);

      parsed.map((e: any) => {
        // console.log(e)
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

  const fetchProgressOverView = async () => {
    try {

      const param = {
        distId: selectedDistrict,
        tehId: selectedTehsils,
        villId: selectedVillage
      }
      // console.log(param)
      const res = await axiosPrivate.post("/api/analytics/get-progress-overview-report", await e({ param }));
      const parsed = JSON.parse(await d(res.data));
      // console.log("overView MIS counts response:", parsed);

      setProgressOverview(parsed);

    } catch (err) {
      console.error("Failed to load district MIS counts", err);
    }
  };


  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data));

        const districtId = result.districtId?.toString() || "";
        // const tehsilId = result.tehsilId?.toString() || "";
        // const villId = result.villageId?.toString() || "";
        // console.log(result)
        // jamabandiCount();
        fetchDistricts();
        if (result.roles[0].name == "ROLE_DISTRICT_ADMIN") {

          setSelectedDistrict(districtId);
          fetchTehsil(districtId);
          // fetchVillages(tehsilId);
        }
      }
    } catch (error) {
      console.error("Failed to fetch User:", error);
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


  const fetchErrorMaster = async () => {
    const masterError = await axiosPrivate.post("/api/v1/get-master-error-type");
    if (masterError?.status === 200) setMasterError(JSON.parse(await d(masterError.data)));
  }


  const userFetchedRef = useRef(false);
  useEffect(() => {
    if (userFetchedRef.current) return;

    userFetchedRef.current = true;
    fetchLoggedInUser();
  }, []);



  useEffect(() => {

    if (activeTab === "MIS SUMMARY") {
      fetchDistrictMIS();
      fetchDistricts();
    }

    if (activeTab === "PROGRESS OVERVIEW")
      fetchProgressOverView()

    if (activeTab === "DETAILED ANALYTICS")
      fetchMISReport()

    if (activeTab === "ERROR MANAGEMENT") {
      fetchErrorReport()
      fetchErrorMaster()
    }

  }, [selectedDistrict, selectedTehsils, selectedVillage, activeTab, pageIndex, pageSize, sorting, filters, globalFilter, reportType, selectedMasterError, selectedSubError, fromOnDate, toDate]);

  // useEffect(() => {
  // fetchErrorMaster()
  // },[])

  const fromDateStr = fromOnDate ? format(fromOnDate, "yyyy-MM-dd") : "";
  const toDateStr = toDate ? format(toDate, "yyyy-MM-dd") : "";

  const fetchMISReport = async () => {
    try {
      setIsLoading(true);
      const params = {
        page: pageIndex,
        size: pageSize,
        // sortField: sorting[0]?.id || "id",
        // sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
        search: globalFilter || "",
        filters: {
          distId: selectedDistrict,
          tehId: selectedTehsils,
          villId: selectedVillage,
          fromOnDate: fromDateStr,
          toDate: toDateStr
        },
        reportType: reportType,
        draw: 1,
      };

      console.log("params  ", params)

      const res = await axiosPrivate.post(
        "/api/analytics/get-detailed-analytic-report",
        await e(params)
      );

      const parsed = JSON.parse(await d(res.data));

      // console.log("parsed  ", parsed)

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


  const fetchErrorReport = async () => {
    try {
      setIsLoading(true);

      const params = {
        page: pageIndex,
        size: pageSize,
        // sortField: sorting[0]?.id || "id",
        // sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
        search: globalFilter || "",
        filters: {
          distId: selectedDistrict,
          tehId: selectedTehsils,
          villId: selectedVillage,
          masterError: selectedMasterError?.value || "",
          subError: selectedSubError?.value || "",
          fromOnDate: fromDateStr,
          toDate: toDateStr
        },
        draw: 1,
      };

      const res = await axiosPrivate.post(
        "/api/analytics/get-error-report",
        await e(params)
      );

      const parsed = JSON.parse(await d(res.data));

      // console.log("parsed  ", parsed)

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


  const fetchSubError = async (masterErrorId: Number) => {

    try {
      const param = {
        masterErrorId: masterErrorId,
      };
      const response = await axiosPrivate.post(
        "/api/v1/get-sub-error-by-master-error",
        await e(param)
      );
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        //   console.log(result)
        setSubError(result);
        //setTehsils(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  }

  const [fromOpen, setFromOpen] = useState(false)
    const [toDateOpen, setToDateOpen] = useState(false)



  return (
    <section>
      <InnerHeader/>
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
              { key: "PROGRESS OVERVIEW", label: "Progress Overview" },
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

        {/* {activeTab === "MIS SUMMARY" && ( */}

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
                  if (!option) {
                    setSelectedDistrict("")
                    setSelectedTehsils("");
                    setSelectedVillages("");
                    return;
                  }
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
                isClearable
                isDisabled={isDistrictAdmin}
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
                  if (!option) {
                    setSelectedTehsils("");
                    setSelectedVillages("");
                    return;
                  }
                  setSelectedTehsils(option.value.toString());
                  setSelectedVillages("");
                  fetchVillages(option.value.toString());
                }}
                placeholder="Select Tehsil"
                className="w-full sm:w-48 text-sm"
                classNamePrefix="react-select"
                menuPlacement="auto"
                isDisabled={reportType == "DISTRICT" && activeTab === "DETAILED ANALYTICS"}
                isClearable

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
                  if (!option) {
                    setSelectedVillages("")
                    return;
                  }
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
                isDisabled={reportType != "VILLAGE" && activeTab === "DETAILED ANALYTICS"}
                isClearable
              />

              {/* master error type */}
              {activeTab === "ERROR MANAGEMENT" && (
                <div className="flex flex-col md:flex-row gap-4">

                  {/* Master Error */}
                  <div className="flex-1">
                    <ReactSelect
                      options={masterErrorOptions}
                      value={selectedMasterError}
                      onChange={(option) => {
                        if (!option) {
                          setSelectedMasterError(null);
                          setSelectedSubError(null);
                          return;
                        }
                        setSelectedSubError(null);
                        setSelectedMasterError(option);
                        fetchSubError(option.value);
                      }}
                      placeholder="Select Error Type"
                      className="w-full text-sm"
                      classNamePrefix="react-select"
                      menuPlacement="auto"
                      isClearable
                    />
                  </div>

                  {/* Sub Error */}
                  <div className="flex-1">
                    <ReactSelect
                      options={subErrorOptions}
                      value={selectedSubError}
                      onChange={(option) => {
                        if (!option) {
                          setSelectedSubError(null);
                          return;
                        }
                        setSelectedSubError(option);
                      }}
                      placeholder="Select Sub Error Type"
                      className="w-full text-sm"
                      classNamePrefix="react-select"
                      menuPlacement="auto"
                      isClearable
                    />
                  </div>

                </div>
              )}

              {["DETAILED ANALYTICS", "ERROR MANAGEMENT"].includes(activeTab) &&
                <div>
                  <Popover open={fromOpen} onOpenChange={setFromOpen}>
                    <PopoverTrigger asChild>
                      <Button variant="outline" className="w-[200px] justify-start">
                        <CalendarIcon className="mr-2 h-4 w-4" />
                        {fromOnDate ? format(fromOnDate, "dd/MM/yyyy") : "From/On date"}
                      </Button>
                    </PopoverTrigger>

                    <PopoverContent className="w-auto p-0">
                      <Calendar
                        mode="single"
                        selected={fromOnDate}
                        onSelect={(date) => {
                          if (!date) return
                          setFromOnDate(date)
                          setFromOpen(false)   // 👈 close popover
                        }}
                      />
                    </PopoverContent>
                  </Popover>

                  <Popover open={toDateOpen} onOpenChange={setToDateOpen}>
                    <PopoverTrigger asChild>
                      <Button variant="outline" className="w-[200px] justify-start">
                        <CalendarIcon className="mr-2 h-4 w-4" />
                        {toDate ? format(toDate, "dd/MM/yyyy") : "To date"}
                      </Button>
                    </PopoverTrigger>

                    <PopoverContent className="w-auto p-0">
                      <Calendar
                        mode="single"
                        selected={toDate}
                         onSelect={(date) => {
                          if (!date) return
                          setToDate(date)
                          setToDateOpen(false)   // 👈 close popover
                        }}
                      />
                    </PopoverContent>
                  </Popover>
                </div>
              }
            </div>
          </CardContent>
        </Card>
        {/* )} */}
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

        {/* khewat , khata,khasra report */}

        {activeTab === "PROGRESS OVERVIEW" && (
          <Card>
            <CardContent className="p-0">
              <div className="grid grid-cols-3 border text-sm">

                {/* ---------- Header Row ---------- */}
                <div className="border-r border-b p-4 text-center font-semibold text-lg">
                  Khewat Wise
                </div>
                <div className="border-r border-b p-4 text-center font-semibold text-lg">
                  Khata Wise
                </div>
                <div className="border-b p-4 text-center font-semibold text-lg">
                  Khasra Wise
                </div>

                {/* ---------- Total Number ---------- */}
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Number of Khewats:</span>{" "}
                    {progressOverview?.totalKhewats ?? "-"}
                  </p>
                </div>
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Number of Khatas:</span>{" "}
                    {progressOverview?.totalKhatas ?? "-"}
                  </p>
                </div>
                <div className="border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Number of Khasras:</span>{" "}
                    {progressOverview?.totalKhasras ?? "-"}
                  </p>
                </div>

                {/* ---------- Total Edited ---------- */}
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Edited Khasras in Khewats:</span>{" "}
                    {progressOverview?.totalKhasrasEdited ?? "-"}
                  </p>
                </div>
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Edited Khasras in Khatas:</span>{" "}
                    {progressOverview?.totalKhasrasEdited ?? "-"}
                  </p>
                </div>
                <div className="border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Khasras Edited:</span>{" "}
                    {progressOverview?.totalKhasrasEdited ?? "-"}
                  </p>
                </div>

                {/* ---------- Total Pending ---------- */}
                <div className="border-r border-b p-4">
                  <p className="font-medium mb-2">Total Pending Khasras in Khewats </p>
                  <ul className="list-disc pl-5 space-y-1">
                    <li>
                      <span className="font-medium">Pending with Checker:</span>{" "}
                      {progressOverview?.khasraPendingChecker ?? "-"}
                    </li>
                    <li>
                      <span className="font-medium">Pending with Approver:</span>{" "}
                      {progressOverview?.khasraPendingApprover ?? "-"}
                    </li>
                  </ul>
                </div>

                <div className="border-r border-b p-4">
                  <p className="font-medium mb-2">Total Pending Khasras in Khatas</p>
                  <ul className="list-disc pl-5 space-y-1">
                    <li>
                      <span className="font-medium">Pending with Checker:</span>{" "}
                      {progressOverview?.khasraPendingChecker ?? "-"}
                    </li>
                    <li>
                      <span className="font-medium">Pending with Approver:</span>{" "}
                      {progressOverview?.khasraPendingApprover ?? "-"}
                    </li>
                  </ul>
                </div>

                <div className="border-b p-4">
                  <p className="font-medium mb-2">Total Khasras Pending</p>
                  <ul className="list-disc pl-5 space-y-1">
                    <li>
                      <span className="font-medium">Pending with Checker:</span>{" "}
                      {progressOverview?.khasraPendingChecker ?? "-"}
                    </li>
                    <li>
                      <span className="font-medium">Pending with Approver:</span>{" "}
                      {progressOverview?.khasraPendingApprover ?? "-"}
                    </li>
                  </ul>
                </div>

                {/* ---------- Total Rejected ---------- */}
                <div className="border-r border-b p-4 font-medium">

                  <p>
                    <span className="font-medium">Total Rejected Khasras in Khewats :</span>{" "}
                    {progressOverview?.totalRejected ?? "-"}
                  </p>
                </div>
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Rejected Khasras in Khatas:</span>{" "}
                    {progressOverview?.totalRejected ?? "-"}
                  </p>
                </div>
                <div className="border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Khasras Rejected:</span>{" "}
                    {progressOverview?.totalRejected ?? "-"}
                  </p>
                </div>

                {/* ---------- Total Resubmitted ---------- */}
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Resubmitted Khasras in Khewats:</span>{" "}
                    {progressOverview?.totalResubmitted ?? "-"}
                  </p>
                </div>
                <div className="border-r border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Resubmitted Khasras in Khatas:</span>{" "}
                    {progressOverview?.totalResubmitted ?? "-"}
                  </p>
                </div>
                <div className="border-b p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Khasras Resubmitted:</span>{" "}
                    {progressOverview?.totalResubmitted ?? "-"}
                  </p>
                </div>

                {/* ---------- Total Approved ---------- */}
                <div className="border-r p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Approved Khasras in Khewats:</span>{" "}
                    {progressOverview?.totalApprovedFreezed ?? "-"}
                  </p>
                </div>
                <div className="border-r p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Approved Khasras in Khatas:</span>{" "}
                    {progressOverview?.totalApprovedFreezed ?? "-"}
                  </p>
                </div>
                <div className="p-4 font-medium">
                  <p>
                    <span className="font-medium">Total Khasras Approved:</span>{" "}
                    {progressOverview?.totalApprovedFreezed ?? "-"}
                  </p>
                </div>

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

                <ExportButton
                  reportKey="MIS"
                  format="EXCEL"
                  columns={getReportMISColumns(reportType)}
                  filters={{ reportType, distId: selectedDistrict, tehId: selectedTehsils, villId: selectedVillage }}
                  apiEndPoint={"/api/analytics/get-detailed-analytic-report"}
                />

                <ExportButton
                  reportKey="MIS"
                  format="PDF"
                  columns={getReportMISColumns(reportType)}
                  filters={{ reportType, distId: selectedDistrict, tehId: selectedTehsils, villId: selectedVillage }}
                  apiEndPoint={"/api/analytics/get-detailed-analytic-report"}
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

        {activeTab === "ERROR MANAGEMENT" && (
          <Card>
            <CardContent className="pl-2">
              <div className="flex items-center justify-end mb-3 px-4">

                <ExportButton
                  reportKey="MIS"
                  format="EXCEL"
                  columns={getErrorReportMISColumns()}
                  filters={{ distId: selectedDistrict, tehId: selectedTehsils, villId: selectedVillage, masterError: selectedMasterError?.value || "", subError: selectedSubError?.value || "" }}
                  apiEndPoint={"/api/analytics/get-error-report"}
                />

                <ExportButton
                  reportKey="MIS"
                  format="PDF"
                  columns={getErrorReportMISColumns()}
                  filters={{ distId: selectedDistrict, tehId: selectedTehsils, villId: selectedVillage, masterError: selectedMasterError?.value || "", subError: selectedSubError?.value || "" }}
                  apiEndPoint={"/api/analytics/get-error-report"}
                />
              </div>

              <div className="-mx-4 flex-1 overflow-auto px-4 py-1">
                <DataTable
                  columns={getErrorReportMISColumns()}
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