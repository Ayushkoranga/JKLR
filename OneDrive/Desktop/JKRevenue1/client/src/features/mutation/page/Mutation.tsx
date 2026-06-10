import { Main } from "@/components/layout/main";
import { Sun, CloudSun, Moon, RefreshCw, ChartArea, BookText, DollarSign, FileText, Check, X, Info, User2, PenBox, Send, BookAlert } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Tabs, TabsContent } from "@/components/ui/tabs";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";

import { useEffect, useState } from "react";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";

import { isSubRowSelected, type ColumnFiltersState, type SortingState } from "@tanstack/react-table";
import { backlogMutationColumns, type BacklogMutation } from "@/features/jamabandi/columns";
import { DataTable } from "@/features/jamabandi/data-table";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import BacklogMutationForm from "@/features/mutation/component/BacklogMutationForm";

import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";

import { Button } from "@/components/ui/button";
import ReactSelect from "react-select";
import BacklogInheritanceMutationForm from "../component/InheritanceMutation";
import { GreetingWithName } from "@/components/GreetingWithName";
import { Link } from "react-router-dom";
import { AppTooltip } from "@/components/AppTooltip";


interface ServerData<T> {
    data: T[];
    total: number;
    filteredTotal: number;
}

async function getBackLogMutationEntry({
    pageIndex,
    pageSize,
    sorting,
    filters,
    selectedData,
    globalFilter,
}: {
    pageIndex: number;
    pageSize: number;
    sorting: SortingState;
    filters: ColumnFiltersState;
    selectedData: {
        district: string;
        tehsil: string;
        village: string;
    };
    globalFilter: string;
}): Promise<ServerData<BacklogMutation>> {
    const params = {
        page: pageIndex,
        size: pageSize,
        sortField: sorting[0]?.id || "id",
        sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
        search: globalFilter || "",
        status: filters.find((f) => f.id === "status")?.value || "",
        //   filters:filters,
        selectedData,
        draw: 1,
    };

    const res = await axiosPrivate.post(`/api/v1/get-backlog-mutation`, await e(params));
    const parsed = JSON.parse(await d(res.data));
    const groupedData = groupByKhasraWithSoilAndMutation(parsed.data);

    //console.log('DATA: ', groupedData);

    return {
        data: groupedData,
        total: parsed.recordsTotal,
        filteredTotal: parsed.recordsFiltered,
    };
}

function normalizeArea(kanal: number, marla: number) {
    if (marla >= 20) {
        kanal = kanal + Math.floor(marla / 20);
        marla = Math.round((marla % 20) * 1e6) / 1e6;
    }
    return { kanal, marla };
}

function groupByKhasraWithSoilAndMutation(data: any[]) {
    const khasraRows: any[] = [];

    data.forEach((row) => {
        let kanal = parseFloat(row.areaKanal) || 0;
        let marla = parseFloat(row.areaMarla) || 0;
        ({ kanal, marla } = normalizeArea(kanal, marla));

        const existing = khasraRows.find((r) => r.id === row.id);

        // prepare soil item
        const soilItem =
            row.qismZameen || row.areaKanal || row.areaMarla
                ? {
                    qismZameen: row.qismZameen || "-",
                    areaKanal: kanal,
                    areaMarla: marla,
                }
                : null;

        if (existing) {
            // add soil (avoid duplicates)
            if (soilItem) {
                const alreadySoil = existing.soil_details.some(
                    (s: any) =>
                        s.qismZameen === soilItem.qismZameen &&
                        s.areaKanal === soilItem.areaKanal &&
                        s.areaMarla === soilItem.areaMarla
                );

                if (!alreadySoil) {
                    existing.soil_details.push(soilItem);

                    existing.totalKanal += kanal;
                    existing.totalMarla += marla;

                    const normalized = normalizeArea(existing.totalKanal, existing.totalMarla);
                    existing.totalKanal = normalized.kanal;
                    existing.totalMarla = normalized.marla;
                }
            }
        } else {
            khasraRows.push({
                ...row,
                soil_details: soilItem ? [soilItem] : [],
                totalKanal: soilItem ? kanal : 0,
                totalMarla: soilItem ? marla : 0,
            });
        }
    });
    return khasraRows;
}


const Mutation = () => {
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

    const [districts, setDistricts] = useState<District[]>([]); // list from API
    const [selectedDistrict, setSelectedDistrict] = useState<string>(""); // chosen district

    const [tehsils, setTehsils] = useState<Tehsil[]>([]);
    const [selectedTehsils, setSelectedTehsils] = useState<string>(""); // chosen tehsil

    const [villages, setVillages] = useState<village[]>([]);
    const [selectedVillage, setSelectedVillages] = useState<string>(""); // chosen village

    const [openDialog, setOpenDialog] = useState(false); // for backlog mutation entry form
    const [openInheritanceDialog, setOpenInheritanceDialog] = useState(false);
    // const [openAddDialog, setOpenAddDialog] = useState(false);

    const [selectedData, setSelectedData] = useState({
        district: "",
        tehsil: "",
        village: "",
    });

    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];
    const isPatwari = roles.includes("ROLE_PATWARI");
    const isMasterAdmin = roles.includes("ROLE_MASTER_ADMIN");
    const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");
    const isTehsildar = roles.includes("ROLE_TEHSILDAR");
    const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
    const isSuperAdmin = roles.includes("ROLE_SUPER_ADMIN");
    const isStateAdmin = roles.includes("ROLE_STATE_ADMIN");

    const [villageStatus, setVillageStatus] = useState("")

    const [counts, setCounts] = useState({
        total_count: 0,
        approved_count: 0,
        rejected_count: 0,
        submitted_count: 0,
        verified_count: 0,
        edited_count: 0,
        resubmitted_count: 0,
        clarificationrequired_count: 0
    });

    const fetchDistricts = async () => {
        try {
            const response = await axiosPrivate.post("/api/v1/get-districts");
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                //   console.log(result)
                setDistricts(result); // assuming response.data is an array
            }
        } catch (error) {
            console.error("Failed to fetch districts:", error);
        }
    };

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

    const fetchLoggedInUser = async () => {
        try {
            const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));

                const districtId = result.districtId?.toString() || 0;
                const tehsilId = result.tehsilId?.toString() || 0;
                // const villId = result.villageId?.toString() || "";


                // VillageID from assigned villages table - SKY - 01/02/2026
                const assignedVillageIds = result.assignedVillages.map((v: any) => v.villageId?.toString());


                jamabandiCount();
                fetchDistricts();
                // console.log(result)
                // if (result.roles[0].name !== "ROLE_SUPER_ADMIN" || result.roles[0].name !== "ROLE_DISTRICT_ADMIN" ) {


                //     setSelectedData((prev) => ({
                //         ...prev,
                //         village: villId,
                //     }));

                //     setSelectedDistrict(districtId);
                //     setSelectedTehsils(tehsilId);
                //     setSelectedVillages(villId);
                //     fetchDistricts();
                //     fetchTehsil(districtId);
                //     fetchVillages(tehsilId);
                // } else if (isMasterAdmin) {
                //     fetchDistricts();
                // }

                if (["ROLE_TEHSILDAR", "ROLE_NAIB_TEHSILDAR"].some(role =>
                    result.roles[0].name.includes(role))) {

                    setSelectedDistrict(districtId);
                    setSelectedTehsils(tehsilId);

                    setSelectedData(prev => ({
                        ...prev,
                        district: districtId,
                        tehsil: tehsilId,
                        village: "",
                    }));

                    fetchTehsil(districtId);
                    fetchVillages(tehsilId);
                }

                else if (["ROLE_DISTRICT_ADMIN"].some(role =>
                    result.roles[0].name.includes(role))) {

                    setSelectedDistrict(districtId);

                    setSelectedData(prev => ({
                        ...prev,
                        district: districtId,
                        tehsil: "",
                        village: "",
                    }));

                    fetchTehsil(districtId);
                }

                else if (result.roles[0].name == "ROLE_PATWARI") {


                    const villageId = assignedVillageIds[0];

                    setSelectedData((prev) => ({
                        ...prev,
                        village: villageId,
                    }));
                    setSelectedDistrict(districtId);
                    setSelectedTehsils(tehsilId);
                    setSelectedVillages(villageId);

                    fetchTehsil(districtId);
                    fetchVillages(tehsilId);
                    // fetchKhewatByVillage(villId)

                    const response = await axiosPrivate.post(
                        "/api/v1/is-village-locked",
                        await e({ villageId })
                    );

                    const status = JSON.parse(await d(response.data)).status;

                    // console.log("response ",JSON.parse(await d(response.data)))
                    setVillageStatus(status)

                }

            }
        } catch (error) {
            console.error("Failed to fetch User:", error);
        }
    };

    const jamabandiCount = async () => {
        try {

            const param = {
                districtId: selectedDistrict,
                tehsilId: selectedTehsils,
                villageId: selectedVillage,
            };

            // console.log(param)
            const response = await axiosPrivate.post("/api/v1/get-mutation-count", await e(param));
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                // console.log(result)
                setCounts(result);
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    // For server-side
    const [backlogmutation, setBacklogMutation] = useState<BacklogMutation[]>([]);
    const [total, setTotal] = useState(0);
    const [pageIndex, setPageIndex] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [sorting, setSorting] = useState<SortingState>([]);
    const [filters, setFilters] = useState<ColumnFiltersState>([]);
    const [globalFilter, setGlobalFilter] = useState("");

    const fetchMutationData = async () => {

        const res = await getBackLogMutationEntry({
            pageIndex,
            pageSize,
            sorting,
            filters,
            globalFilter,
            selectedData,
        });

        setBacklogMutation(res.data);
        setTotal(res.total);
    };


    // For server-side
    useEffect(() => {
        fetchLoggedInUser();

        if ((!selectedDistrict && !selectedVillage)) return;
        fetchMutationData();
        //  fetchMutationData();

    }, [pageIndex, pageSize, sorting, filters, globalFilter, selectedDistrict, selectedTehsils, selectedVillage]);

    useEffect(() => {
        if (isMasterAdmin || isSuperAdmin || isStateAdmin) {
            fetchMutationData();
        }
    }, [pageIndex, pageSize, sorting, filters, globalFilter, selectedDistrict, selectedTehsils, selectedVillage]);

    return (
        <section>
            <InnerHeader />

            <Main>
                <div className="mb-2 flex items-center justify-between space-y-2">
                    <h1 className="text-2xl font-bold tracking-tight mb-4">
                        <GreetingWithName name={auth?.name} />
                    </h1>

                </div>
                <Tabs
                    orientation="vertical"
                    defaultValue="overview"
                    className="space-y-4"
                >


                    <TabsContent value="overview" className="space-y-4">
                        {/* here the tabs work */}
                        {/* Counts Div */}
                        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
                            {/* <Link to={`/superAdmin/mutation-status-report?status=${status}`} target="_blank"> */}
                            <AppTooltip content="Total Records" side="bottom" align="center">
                                <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                    <CardHeader className="flex flex-row items-center justify-between pb-2">
                                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                            Total
                                        </CardTitle>
                                        <div className="bg-pink-100 dark:bg-gray-800 text-pink-600 dark:text-pink-400 p-2 rounded-full">
                                            <FileText />
                                        </div>
                                    </CardHeader>
                                    <CardContent>
                                        <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                            {counts?.total_count}
                                        </div>
                                    </CardContent>
                                </Card>
                            </AppTooltip>

                            {/* </Link> */}

                            <AppTooltip content="Click to view approved records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=approved"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Approved
                                            </CardTitle>
                                            <div className="bg-green-100 dark:bg-gray-800 text-green-600 dark:text-green-400 p-2 rounded-full">
                                                <Check />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.approved_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>

                            <AppTooltip content="Click to view rejected records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=rejected"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Rejected
                                            </CardTitle>
                                            <div className="bg-red-100 dark:bg-gray-800 text-red-600 dark:text-red-400 p-2 rounded-full">
                                                <X />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.rejected_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>

                            <AppTooltip content="Click to view pending records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=pending"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Pending
                                            </CardTitle>
                                            <div className="bg-yellow-100 dark:bg-gray-800 text-yellow-600 dark:text-yellow-400 p-2 rounded-full">
                                                <Info />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.submitted_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>

                            <AppTooltip content="Click to view verified records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=verified"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Verified
                                            </CardTitle>
                                            <div className="bg-green-100 dark:bg-gray-800 text-green-600 dark:text-green-400 p-2 rounded-full">
                                                <User2 />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.verified_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>

                            <AppTooltip content="Click to view edited/submitted records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=edited"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Edited/Submitted
                                            </CardTitle>
                                            <div className="bg-blue-100 dark:bg-gray-800 text-blue-600 dark:text-blue-400 p-2 rounded-full">
                                                <PenBox />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.edited_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>

                            <AppTooltip content="Click to view re-submitted records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=resubmitted"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Re-Submitted
                                            </CardTitle>
                                            <div className="bg-sky-100 dark:bg-gray-800 text-sky-600 dark:text-sky-400 p-2 rounded-full">
                                                <Send />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.resubmitted_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>

                            <AppTooltip content="Click to view clarification required records" side="bottom" align="center">
                                <Link
                                    to="mutation-status-report?status=clarification"
                                    target="_blank"
                                    className="block"
                                >
                                    <Card className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                                        <CardHeader className="flex flex-row items-center justify-between pb-2">
                                            <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                                                Sent For Clarification
                                            </CardTitle>
                                            <div className="bg-violet-100 dark:bg-gray-800 text-violet-600 dark:text-violet-400 p-2 rounded-full">
                                                <BookAlert />
                                            </div>
                                        </CardHeader>
                                        <CardContent>
                                            <div className="text-3xl font-bold text-gray-900 dark:text-white">
                                                {counts?.clarificationrequired_count}
                                            </div>
                                        </CardContent>
                                    </Card>
                                </Link>
                            </AppTooltip>
                        </div>


                        <div className="grid grid-cols-1 gap-4">
                            <Card className="col-span-1 lg:col-span-4">
                                <CardContent className="pl-2">
                                    <Main>
                                        {/* Top Header */}
                                        <div className="mb-4 flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
                                            {/* Heading */}
                                            <div>
                                                <h2 className="text-2xl font-bold tracking-tight">
                                                    Mutation Tracker & Entry
                                                </h2>
                                            </div>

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
                                                        setSelectedData(prev => ({
                                                            ...prev,
                                                            district: option.value.toString(),
                                                            tehsil: "",
                                                            village: "",
                                                        }));
                                                        fetchTehsil(option.value.toString())
                                                    }}
                                                    isDisabled={isPatwari || isNaibTehsildar || isTehsildar || isDistrictAdmin}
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
                                                        setSelectedData(prev => ({
                                                            ...prev,
                                                            tehsil: option.value.toString(),
                                                            village: "",
                                                        }));
                                                        setSelectedVillages("");
                                                        fetchVillages(option.value.toString());
                                                    }}
                                                    isDisabled={isPatwari || isNaibTehsildar || isTehsildar}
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
                                                    isDisabled={isPatwari}
                                                    placeholder="Select Village"
                                                    className="w-full sm:w-48 text-sm"
                                                    classNamePrefix="react-select"
                                                    menuPlacement="auto"
                                                />


                                                {isPatwari && selectedVillage && villageStatus!=="LOCKED" && villageStatus!=="FINALIZED" && (
                                                    <Dialog open={openInheritanceDialog} onOpenChange={setOpenInheritanceDialog}>
                                                        <DialogTrigger asChild>
                                                            <Button variant="default">Inheritance Mutation</Button>
                                                        </DialogTrigger>
                                                        <DialogContent className="sm:max-w-[40vw] max-h-[90vh] overflow-y-auto">
                                                            {/* <DialogHeader>
                                                                <DialogTitle>Inheritance Mutation</DialogTitle>
                                                            </DialogHeader> */}
                                                            <BacklogInheritanceMutationForm
                                                                districtId={selectedDistrict}
                                                                tehsilId={selectedTehsils}
                                                                villageId={selectedVillage}
                                                                mutationRecord={""}
                                                                onSuccess={() => {
                                                                    setTimeout(() => {
                                                                        setOpenInheritanceDialog(false);
                                                                        fetchMutationData();
                                                                    }, 500); // .5 seconds delay (500ms)
                                                                }}
                                                            />
                                                        </DialogContent>
                                                    </Dialog>
                                                )}

                                                {/* Add Mutation button + dialog */}
                                                {isPatwari && selectedVillage && villageStatus!=="LOCKED" && villageStatus!=="FINALIZED" && (
                                                    <Dialog open={openDialog} onOpenChange={setOpenDialog}>
                                                        <DialogTrigger asChild>
                                                            <Button variant="default">Transactional Mutation</Button>
                                                        </DialogTrigger>
                                                        <DialogContent className="sm:max-w-[40vw] max-h-[90vh] overflow-y-auto">
                                                            <DialogHeader>
                                                                <DialogTitle>Transactional Mutation</DialogTitle>
                                                            </DialogHeader>
                                                            <BacklogMutationForm
                                                                districtId={selectedDistrict}
                                                                tehsilId={selectedTehsils}
                                                                villageId={selectedVillage}
                                                                onSuccess={() => {
                                                                    setTimeout(() => {
                                                                        setOpenDialog(false);
                                                                        fetchMutationData();
                                                                    }, 500); // .5 seconds delay (500ms)
                                                                }}
                                                            />
                                                        </DialogContent>
                                                    </Dialog>
                                                )}


                                            </div>
                                        </div>


                                        <div className="-mx-4 flex-1 overflow-auto px-4 py-1 lg:flex-row lg:space-y-0 lg:space-x-12">


                                            <DataTable
                                                columns={backlogMutationColumns}
                                                data={backlogmutation}
                                                pageCount={Math.ceil(total / pageSize)}
                                                totalRows={total}
                                                state={{
                                                    sorting,
                                                    columnFilters: filters,
                                                    globalFilter,
                                                }}
                                                isPaginated={true}
                                                getRowClassName={(row) =>
                                                    row.areaExceed
                                                        ? "bg-red-50 text-red-700 hover:bg-red-100 border-l-4 border-red-600"
                                                        : ""
                                                }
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
                                                }} isLoading={false} />

                                        </div>

                                    </Main>
                                </CardContent>
                            </Card>
                        </div>
                    </TabsContent>
                </Tabs>
            </Main>
        </section >
    );
};

export default Mutation;
