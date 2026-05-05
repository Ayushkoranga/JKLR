import { useSearchParams } from "react-router-dom";
import { useEffect, useMemo, useState } from "react";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Main } from "@/components/layout/main";
import { Button } from "@/components/ui/button";
import { FileDown } from "lucide-react";

import { DataTable } from "@/features/jamabandi/data-table";
import { jamabandiColumns } from "@/features/jamabandi/columns";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import {
    Select,
    SelectTrigger,
    SelectValue,
    SelectContent,
    SelectItem,
} from "@/components/ui/select";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import DocumentTitle from "@/components/DocumentTitle";
import { GreetingWithName } from "@/components/GreetingWithName";
import { Label } from "@/components/ui/label";
import ReactSelect from "react-select";
import PageMeta from "@/components/PageMeta";
import { number } from "framer-motion";

const BACKEND_STATUS: Record<string, string | string[]> = {
    approved: ["JAMABANDI_APPROVED"],
    rejected: ["JAMABANDI_REJECTED"],
    pending: ["JAMABANDI_SUBMITTED", "JAMABANDI_REOPENED"],
    verified: ["JAMABANDI_VERIFIED"],
    resubmitted: ["JAMABANDI_RESUBMITTED"],
    edited: [
        "JAMABANDI_EDITED",
        "JAMABANDI_UNDER_VERIFICATION"
    ],
    clarification: ["JAMABANDI_CLARIFICATION_REQUIRED"],
};

const STATUS_LABEL: Record<string, string> = {
    approved: "Approved",
    rejected: "Rejected",
    pending: "Pending",
    verified: "Verified",
    resubmitted: "Re-Submitted",
    edited: "Edited / Under Verification",
    clarification: "Sent for Clarification",
};


type ServerData<T> = {
    data: T[];
    total: number;
    filteredTotal: number;
};

type penUnfree = {
    value: string;
    label: string;
};

type StatusOption = {
    value: string;
    label: string;
};

export async function getJamabandiByStatus({
    pageIndex,
    pageSize,
    status,
    districtId,
    tehsilId,
    villageId,
    khewatId,
    khataId,
    khasraId,
}: {
    pageIndex: number;
    pageSize: number;
    status: string | string[];
    districtId: number;
    tehsilId: number;
    villageId: number;
    khewatId: string;
    khataId: string;
    khasraId: string;
}): Promise<ServerData<any>> {
    const params = {
        page: pageIndex,
        size: pageSize,
        draw: 1,
        selectedData: {
            district: districtId,
            tehsil: tehsilId,
            village: villageId,
            khewat: khewatId,
            khata: khataId,
            khasra: khasraId,
            status: status,
        },
    };

    // console.log(params)
    const res = await axiosPrivate.post(
        "/api/v1/get-jamabandi-by-status",
        await e(params)
    );
    const dRes = JSON.parse(await d(res.data));
    // console.log("res",JSON.parse(await d(res.data)))
    const processed = groupByKhasraAndKhata(dRes.data);
    // console.log("processed", processed.length)
    //   const parsed = JSON.parse(await d(res.data));
    //  console.log("processed", parsed)
    return {
        data: processed,
        total: dRes.recordsTotal,
        filteredTotal: dRes.recordsTotal,
    };
}



const StatusReport = () => {

    const [data, setData] = useState<any[]>([]);
    const [isLoading, setIsLoading] = useState(false);

    const [pageIndex, setPageIndex] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [total, setTotal] = useState(0);
    const [sorting, setSorting] = useState<SortingState>([]);
    const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([]);
    const [globalFilter, setGlobalFilter] = useState("");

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

    type Khewats = {
        khewatno: string;
        khewatid: string;
    };

    type Khatas = {
        khatano: string;
        khataid: string;
    };
    type Khasras = {
        khasrano: string;
        khasraid: string;
    };

    const [districts, setDistricts] = useState<District[]>([]); // list from API
    const [selectedDistrict, setSelectedDistrict] = useState<string>(""); // chosen district

    const [tehsils, setTehsils] = useState<Tehsil[]>([]);
    const [selectedTehsils, setSelectedTehsils] = useState<string>(""); // chosen tehsil

    const [villages, setVillages] = useState<village[]>([]);
    const [selectedVillage, setSelectedVillages] = useState<string>(""); // chosen village 

    const [khewat, setKhewat] = useState<Khewats[]>([]);
    const [selectedKhewat, setSelectedKhewat] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [khata, setKhata] = useState<Khatas[]>([]);
    const [selectedKhata, setSelectedKhata] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [khasra, setKhasra] = useState<Khasras[]>([]);
    const [selectedKhasra, setSelectedKhasra] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [searchParams] = useSearchParams();
    const status = searchParams.get("status")?.toLowerCase() || "";
    const backendStatus = BACKEND_STATUS[status];

    const statusLabel = STATUS_LABEL[status] ?? "Unknown Status";

    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];


    const isMasterAdmin = roles.includes("ROLE_MASTER_ADMIN");
    const isTehsildar = roles.includes("ROLE_TEHSILDAR");
    const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
    const isPatwari = roles.includes("ROLE_PATWARI");
    const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");
    const isSuperAdmin = roles.includes("ROLE_SUPER_ADMIN");
    const [villageStatus, setVillageStatus] = useState("")


    const pendingUnfreezed: StatusOption[] = [
        { value: "JAMABANDI_SUBMITTED", label: "Pending" },
        { value: "JAMABANDI_REOPENED", label: "Unfreezed" },
    ];
    const [selectedPendingUnfreezed, setSelectedPendingUnfreezed] = useState<StatusOption | null>(null);

    const tableState = {
        sorting,
        columnFilters,
        globalFilter,
    };


    // useEffect(() => {
    //     const fetchUser = async () => {
    //         const res = await axiosPrivate.post("/api/v1/get-loggedin-user");
    //         const user = JSON.parse(await d(res.data));

    //         fetchDistricts();

    //         // PATWARI: everything fixed
    //         if (isPatwari) {
    //             const distId = user.districtId.toString();
    //             const tehId = user.tehsilId.toString();
    //             const villId = user.villageId.toString();

    //             setSelectedDistrict(distId);
    //             setSelectedTehsils(tehId);
    //             setSelectedVillages(villId);

    //             fetchTehsil(distId);
    //             fetchVillages(tehId);

    //             fetchKhewatByVillage(villId);

    //             return;
    //         }

    //         // TEHSILDAR / NAIB
    //         if (isTehsildar || isNaibTehsildar) {
    //             const distId = user.districtId.toString();
    //             const tehId = user.tehsilId.toString();

    //             setSelectedDistrict(distId);
    //             setSelectedTehsils(tehId);
    //             setSelectedVillages("");
    //             fetchTehsil(distId);
    //             fetchVillages(tehId);
    //             return;
    //         }

    //         // MASTER ADMIN
    //         if (isMasterAdmin) {
    //             fetchDistricts();
    //         }
    //     };

    //     fetchUser();
    // }, [roles]);

    useEffect(() => {
        const fetchUser = async () => {
            try {
                const res = await axiosPrivate.post("/api/v1/get-loggedin-user");
                const user = JSON.parse(await d(res.data));

               // console.log("user", user);

                fetchDistricts();

                if (isPatwari) {
                    const distId = user.districtId?.toString() || "";
                    const tehId = user.tehsilId?.toString() || "";
                    // const villId = user.villageId?.toString() || "";

                    // VillageID from assigned villages table - SKY - 01/02/2026
                    const assignedVillageIds = user.assignedVillages.map((v: any) => v.villageId?.toString());

                    setSelectedDistrict(distId);
                    setSelectedTehsils(tehId);
                    setSelectedVillages(assignedVillageIds[0]);

                    await fetchTehsil(distId);
                    await fetchVillages(tehId);
                    await fetchKhewatByVillage(assignedVillageIds[0]);

                    const villageId=assignedVillageIds[0];
                    const response = await axiosPrivate.post("/api/v1/is-village-locked",await e({villageId}));
                      const status = JSON.parse(await d(response.data)).status;
                    
                              // console.log("response ",JSON.parse(await d(response.data)))
                              setVillageStatus(status)

                }

                else if (isTehsildar || isNaibTehsildar) {
                    const distId = user.districtId?.toString() || "";
                    const tehId = user.tehsilId?.toString() || "";

                    setSelectedDistrict(distId);
                    setSelectedTehsils(tehId);

                    await fetchTehsil(distId);
                    await fetchVillages(tehId);
                }

                else if (isDistrictAdmin) {
                    const distId = user.districtId?.toString() || "";
                    setSelectedDistrict(distId);
                    await fetchTehsil(distId);
                }

                else {
                    fetchDistricts();
                }

                // ✅ THIS IS THE KEY
                setIsReady(true);

            } catch (err) {
                console.error(err);
                setIsReady(true); // prevent deadlock
            }
        };

        fetchUser();
    }, [roles]);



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

    // Khewat API
    const fetchKhewatByVillage = async (villageId: string) => {
        try {
            const param = {
                villageId: villageId,
            };

            const response = await axiosPrivate.post(
                "/api/v1/get-khewat-by-village",
                await e(param)
            );

            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                setKhewat(result);
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    // Khata API
    const fetchKhataByKhewat = async (khewatId: string) => {
        try {
            const param = {
                villageId: selectedVillage,
                khewatId: khewatId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-khata-by-khewat",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                // console.log(result);
                setKhata(result); // assuming response.data is an array
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    // Khasra API
    const fetchKhasraByKhata = async (khataId: string) => {
        try {
            const param = {
                villageId: selectedVillage,
                khataId: khataId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-khasra-by-khata",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                // console.log(result);
                setKhasra(result); // assuming response.data is an array
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    const urlStatus = BACKEND_STATUS[status] ?? [];
    const pendingOverrideStatus = useMemo<string[]>(() => {
        if (!selectedPendingUnfreezed) return [];
        return [selectedPendingUnfreezed?.value];
    }, [selectedPendingUnfreezed]);


    const finalBackendStatus = useMemo<string[]>(() => {
        // Only override when URL status is "pending"
        if (status === "pending" && pendingOverrideStatus.length > 0) {
            return pendingOverrideStatus;
        }
        return Array.isArray(urlStatus) ? urlStatus : [urlStatus];
    }, [status, urlStatus, pendingOverrideStatus]);

    const [isReady, setIsReady] = useState(false);
     const [isVillageLocked, setIsVillageLocked] = useState(false)


    useEffect(() => {
        if (!isReady) return;                 // ⛔ STOP
        if (!backendStatus?.length) return;   // ⛔ STOP

        const fetchData = async () => {
            //  console.count("FETCH JAMABANDI"); // DEBUG
            setIsLoading(true);

            const res = await getJamabandiByStatus({
                pageIndex,
                pageSize,
                status: finalBackendStatus,
                districtId: selectedDistrict ? Number(selectedDistrict) : 0,
                tehsilId: selectedTehsils ? Number(selectedTehsils) : 0,
                villageId: selectedVillage ? Number(selectedVillage) : 0,
                khewatId: selectedKhewat.id ? String(selectedKhewat.id) : "",
                khataId: selectedKhata.id ? String(selectedKhata.id) : "",
                khasraId: selectedKhasra.id ? String(selectedKhasra.id) : "",
            });

            setData(res.data);
            setTotal(res.total);
            setIsLoading(false);
        };

        fetchData();
    }, [
        isReady,              // ✅ critical
        pageIndex,
        pageSize,
        finalBackendStatus,
        selectedDistrict,
        selectedTehsils,
        selectedVillage,
        selectedKhewat.id,
        selectedKhata.id,
        selectedKhasra.id,
        selectedPendingUnfreezed,
    ]);


    useEffect(() => {
        if (!isReady) return;
        setPageIndex(0);
    }, [
        isReady,
        finalBackendStatus,
        selectedDistrict,
        selectedTehsils,
        selectedVillage,
        selectedKhewat.id,
        selectedKhata.id,
        selectedKhasra.id,
        selectedPendingUnfreezed,
    ]);



    // const handleExport = async (type: "EXCEL" | "PDF") => {
    //     const payload = {
    //         status: backendStatus,
    //         selectedData: {
    //             district: selectedDistrict ? Number(selectedDistrict) : 0,
    //             tehsil: selectedTehsils ? Number(selectedTehsils) : 0,
    //             village: selectedVillage ? Number(selectedVillage) : 0,
    //         },
    //         //villageId: selectedVillage ? Number(selectedVillage) : null,
    //         exportType: type,
    //     };

    //     const res = await axiosPrivate.post(
    //         "/api/v1/export-jamabandi-by-status",
    //         await e(payload),
    //         { responseType: "blob" }
    //     );

    //     const blob = new Blob([res.data]);
    //     const url = window.URL.createObjectURL(blob);

    //     const a = document.createElement("a");
    //     a.href = url;
    //     a.download = `Jamabandi_${statusLabel}.${type === "EXCEL" ? "xlsx" : "pdf"}`;
    //     a.click();
    //     window.URL.revokeObjectURL(url);
    // };


    return (
        <>
            <PageMeta
                title="Status Wise Report"
                description="Dashboard for managing Jamabandi records and land mutation digitally, streamlining land record management and ensuring accurate updates."
            />
            <section>
                <InnerHeader />
                <Main>
                    <div className="mb-4 flex flex-col sm:flex-row sm:items-center sm:justify-between space-y-2 sm:space-y-0">
                        <h1 className="text-2xl font-bold tracking-tight sm:mb-0">
                            <GreetingWithName name={auth?.name} />
                        </h1>
                    </div>


                    <Card>
                        <CardContent className="pl-2">
                            <Main>
                                <div className="mb-4 flex flex-col md:flex-row md:items-center md:justify-between gap-4">

                                    <div className="mb-4">
                                        <h1 className="text-2xl font-bold tracking-tight">
                                            {statusLabel} Jamabandi Records
                                        </h1>
                                        <p className="text-sm text-muted-foreground mt-1">
                                            You are viewing all jamabandi records currently marked as{" "}
                                            <span className="font-medium text-foreground">
                                                {statusLabel}
                                            </span>.
                                        </p>
                                    </div>

                                    {/* District / Tehsil / Village Selects + Language dropdown on md+ */}
                                    <div className="flex flex-col sm:flex-row sm:flex-wrap gap-3 items-center">

                                        {/* District */}
                                        <Select
                                            value={selectedDistrict}
                                            onValueChange={(value) => {
                                                setSelectedVillages("");
                                                setSelectedTehsils("");
                                                // Reset dependent selections
                                                setSelectedKhewat({ id: "", no: "" });   // ✅ Reset Khewat
                                                setSelectedKhata({ id: "", no: "" });    // ✅ Reset Khata
                                                setSelectedKhasra({ id: "", no: "" });   // ✅ Reset Khasra

                                                setSelectedDistrict(value);
                                                fetchTehsil(value);
                                            }}
                                            disabled={isTehsildar || isPatwari || isNaibTehsildar || isDistrictAdmin}
                                        >
                                            <SelectTrigger className="w-full sm:w-48">
                                                <SelectValue placeholder="Select District" />
                                            </SelectTrigger>
                                            <SelectContent>
                                                {districts.map((district) => (
                                                    <SelectItem
                                                        key={district.distId}
                                                        value={district.distId.toString()}
                                                    >
                                                        {district.distNameE} / {district.distNameU}
                                                    </SelectItem>
                                                ))}
                                            </SelectContent>
                                        </Select>

                                        {/* Tehsil */}
                                        <Select
                                            value={selectedTehsils}
                                            onValueChange={(value) => {
                                                setSelectedTehsils(value);
                                                setSelectedVillages("");
                                                // Reset dependent selections
                                                setSelectedKhewat({ id: "", no: "" });   // ✅ Reset Khewat
                                                setSelectedKhata({ id: "", no: "" });    // ✅ Reset Khata
                                                setSelectedKhasra({ id: "", no: "" });   // ✅ Reset Khasra

                                                fetchVillages(value);

                                            }}
                                            disabled={isTehsildar || isPatwari || isNaibTehsildar}
                                        >
                                            <SelectTrigger className="w-full sm:w-48">
                                                <SelectValue placeholder="Select Tehsil" />
                                            </SelectTrigger>
                                            <SelectContent>
                                                {tehsils.map((teh) => (
                                                    <SelectItem
                                                        key={teh.tehId}
                                                        value={teh.tehId.toString()}
                                                    >
                                                        {teh.tehNameE} / {teh.tehNameU}
                                                    </SelectItem>
                                                ))}
                                            </SelectContent>
                                        </Select>

                                        {/* Village */}
                                        <Select
                                            value={selectedVillage}
                                            onValueChange={(value) => {
                                                setSelectedVillages(value);

                                                // Reset dependent selections
                                                setSelectedKhewat({ id: "", no: "" });   // ✅ Reset Khewat
                                                setSelectedKhata({ id: "", no: "" });    // ✅ Reset Khata
                                                setSelectedKhasra({ id: "", no: "" });   // ✅ Reset Khasra

                                                fetchKhewatByVillage(value);

                                            }}
                                            disabled={isPatwari}
                                        >
                                            <SelectTrigger className="w-full sm:w-48">
                                                <SelectValue placeholder="Select Village" />
                                            </SelectTrigger>
                                            <SelectContent>
                                                {villages.map((vill) => (
                                                    <SelectItem key={vill.villId} value={vill.villId.toString()}>
                                                        {vill.villNameE} / {vill.villNameU}
                                                    </SelectItem>
                                                ))}
                                            </SelectContent>
                                        </Select>

                                        {/* Khewat */}
                                        <div>
                                            {/* <Label>Khewat Number</Label> */}
                                            <ReactSelect
                                                options={khewat.map((kh) => ({
                                                    value: kh.khewatid, // ID
                                                    label: kh.khewatno, // Khewat No
                                                }))}
                                                value={
                                                    selectedKhewat.id
                                                        ? {
                                                            value: selectedKhewat.id,
                                                            label: selectedKhewat.no,
                                                        }
                                                        : null
                                                }
                                                onChange={(option) => {
                                                    if (!option) return;
                                                    // Store both ID and No (label) in the state
                                                    setSelectedKhewat({ id: option.value, no: option.label });

                                                    fetchKhataByKhewat(option.value.toString()); // Fetch Khata data based on Khewat ID
                                                    setSelectedKhata({ id: "", no: "" }); // Reset Khata selection
                                                    setSelectedKhasra({ id: "", no: "" }); // Reset Khasra selection
                                                }}
                                                placeholder="Select Khewat Number"
                                                className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                                                classNamePrefix="react-select"
                                                menuPlacement="auto"
                                            />
                                        </div>
                                        {/* Khata */}
                                        <div>
                                            {/* <Label>Khata Number</Label> */}
                                            <ReactSelect
                                                options={khata.map((ka) => ({
                                                    value: ka.khataid, // ID
                                                    label: ka.khatano, // Khata No
                                                }))}
                                                value={
                                                    selectedKhata.id
                                                        ? {
                                                            value: selectedKhata.id,
                                                            label: selectedKhata.no,
                                                        }
                                                        : null
                                                }
                                                onChange={(option) => {
                                                    if (!option) return;
                                                    // Store both ID and No (label) in the state
                                                    setSelectedKhata({ id: option.value, no: option.label });

                                                    fetchKhasraByKhata(option.value.toString()); // Fetch Khasra data based on Khata ID
                                                    setSelectedKhasra({ id: "", no: "" }); // Reset Khasra selection
                                                }}
                                                placeholder="Select Khata Number"
                                                className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                                                classNamePrefix="react-select"
                                                menuPlacement="auto"
                                            />
                                        </div>

                                        {/* Khasra */}
                                        <div>
                                            {/* <Label>Khasra Number</Label> */}
                                            <ReactSelect
                                                options={khasra.map((ks) => ({
                                                    value: ks.khasraid, // ID
                                                    label: ks.khasrano, // Khasra No
                                                }))}
                                                value={
                                                    selectedKhasra.id
                                                        ? {
                                                            value: selectedKhasra.id,
                                                            label: selectedKhasra.no,
                                                        }
                                                        : null
                                                }
                                                onChange={(option) => {
                                                    if (!option) return;
                                                    // Store both ID and No (label) in the state
                                                    setSelectedKhasra({ id: option.value, no: option.label });

                                                }}
                                                placeholder="Select Khasra Number"
                                                className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                                                classNamePrefix="react-select"
                                                menuPlacement="auto"
                                            />
                                        </div>

                                        {/* Language dropdown visible only on md and up */}
                                        {/* <div className="hidden md:block self-start">
                          <LanguageDropdownButton
                            selectedLanguage={selectedLanguage}
                            setSelectedLanguage={setSelectedLanguage}
                            setSelectedData={setSelectedData}
                          />
                        </div> */}

                                    </div>
                                </div>

                                {status == "pending" &&
                                    <div className="w-48">
                                        <ReactSelect
                                            options={pendingUnfreezed}
                                            value={selectedPendingUnfreezed}
                                            onChange={(option) => {
                                                setSelectedPendingUnfreezed(option ?? null)
                                                //handleStatusChange()
                                            }
                                            }
                                            placeholder="Select status"
                                            className="text-sm"
                                            classNamePrefix="react-select"
                                            menuPlacement="auto"
                                        // isClearable
                                        />
                                    </div>
                                }

                                <div className="-mx-4 flex-1 overflow-auto px-4 py-1">
                                    {/* <div className="flex items-center justify-end gap-2 mb-3">
                                        <Button
                                            variant="outline"
                                            size="sm"
                                            onClick={() => handleExport("EXCEL")}
                                        >
                                            <FileDown className="mr-2 h-4 w-4" />
                                            Export Excel
                                        </Button>
                                        <Button
                                            variant="outline"
                                            size="sm"
                                            onClick={() => handleExport("PDF")}
                                        >
                                            <FileDown className="mr-2 h-4 w-4" />
                                            Export PDF
                                        </Button>
                                    </div> */}
                                    <DataTable
                                        columns={jamabandiColumns(villageStatus)}
                                        data={data}
                                        pageCount={Math.ceil(total / pageSize)}
                                        totalRows={total}
                                        state={tableState}
                                        isLoading={isLoading}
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
                            </Main>
                        </CardContent>
                    </Card>
                </Main>
            </section>
        </>
    );


};

export default StatusReport;

function normalizeArea(kanal: number, marla: number) {
    if (marla >= 20) {
        kanal = kanal + Math.floor(marla / 20);
        marla = Math.round((marla % 20) * 1e6) / 1e6;

    }
    return { kanal, marla };
}


function groupByKhasraAndKhata(data: any[]) {
    if (!Array.isArray(data)) return [];

    const result: any[] = [];
    const seenOwners = new Set<string>();
    const seenKhata = new Set<string>();

    let khataRows: any[] = [];
    let khewatTotals = { kanal: 0, marla: 0 };
    let currentKhewatNo: string | null = null;

    const pushKhataTotals = () => {
        if (khataRows.length === 0) return;

        const sumKanal = khataRows.reduce((a, r) => a + r.totalKanal, 0);
        const sumMarla = khataRows.reduce((a, r) => a + r.totalMarla, 0);
        const normalized = normalizeArea(sumKanal, sumMarla);

        result.push(...khataRows);
        result.push({
            isKhataTotalRow: true,
            totalKanal: normalized.kanal,
            totalMarla: normalized.marla,
            fullRow: true,
        });

        khataRows = [];
    };

    const pushKhewatTotals = () => {
        const normalized = normalizeArea(khewatTotals.kanal, khewatTotals.marla);

        result.push({
            isKhewatTotalRow: true,
            totalKanal: normalized.kanal,
            totalMarla: normalized.marla,
            fullRow: true,
        });

        khewatTotals = { kanal: 0, marla: 0 };
    };

    data.forEach((row, index) => {
        currentKhewatNo = row.khewat_no;

        let kanal = parseFloat(row.area_kanal) || 0;
        let marla = parseFloat(row.area_marla) || 0;
        ({ kanal, marla } = normalizeArea(kanal, marla));

        const existing = khataRows.find(r => r.khasra_no === row.khasra_no);

        if (existing) {
            existing.soil_details.push({
                qism_zameen: row.qism_zameen,
                area_kanal: kanal,
                area_marla: marla,
            });

            existing.totalKanal += kanal;
            existing.totalMarla += marla;

            const normalized = normalizeArea(existing.totalKanal, existing.totalMarla);
            existing.totalKanal = normalized.kanal;
            existing.totalMarla = normalized.marla;
        } else {
            const ownerKey = `${row.khewat_no}_${row.owner_str}`;
            const showOwner = !seenOwners.has(ownerKey);
            if (showOwner) seenOwners.add(ownerKey);

            const khataKey = row.khata_no;
            const showKhata = !seenKhata.has(khataKey);
            if (showKhata) seenKhata.add(khataKey);

            khataRows.push({
                ...row,
                showOwner,
                showKhata,
                soil_details: [
                    { qism_zameen: row.qism_zameen, area_kanal: kanal, area_marla: marla },
                ],
                totalKanal: kanal,
                totalMarla: marla,
            });
        }

        khewatTotals.kanal += kanal;
        khewatTotals.marla += marla;

        const next = data[index + 1];
        const khataChange = !next || next.khataId !== row.khataId;
        const khewatChange = !next || next.khewat_no !== row.khewat_no;

        if (khataChange) pushKhataTotals();
        if (khewatChange) pushKhewatTotals();
    });

    return result;
}
