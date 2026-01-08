import { useSearchParams } from "react-router-dom";
import { useEffect, useState } from "react";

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

    const BACKEND_STATUS: Record<string, string | string[]> = {
        approved: "JAMABANDI_APPROVED",
        rejected: "JAMABANDI_REJECTED",
        pending: "JAMABANDI_SUBMITTED",
        verified: "JAMABANDI_VERIFIED",
        resubmitted: "JAMABANDI_RESUBMITTED",
        edited: [
            "JAMABANDI_EDITED",
            "JAMABANDI_UNDER_VERIFICATION",
        ],

        //edited: "JAMABANDI_EDITED",
        clarification: "JAMABANDI_CLARIFICATION_REQUIRED",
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


    export async function getJamabandiByStatus({
        pageIndex,
        pageSize,
        status,
        districtId,
        tehsilId,
        villageId,
        }: {
        pageIndex: number;
        pageSize: number;
        status: string | string[];
        districtId: number;
        tehsilId: number;
        villageId: number;
        }): Promise<ServerData<any>> {
        const params = {
            page: pageIndex,
            size: pageSize,
            draw: 1,
            selectedData: {
                district: districtId,
                tehsil: tehsilId,
                village: villageId,  
                status: status,
            },
        };
        const res = await axiosPrivate.post(
            "/api/v1/get-jamabandi-by-status",
            await e(params)
        );
        const parsed = JSON.parse(await d(res.data));
        return {
            data: parsed.data,
            total: parsed.recordsTotal,
            filteredTotal: parsed.recordsFiltered,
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

    type District = { distId: number; distNameE: string; distNameU: string };
    type Tehsil = { tehId: number; tehNameE: string; tehNameU: string };
    type Village = { villId: number; villNameE: string; villNameU: string };

    const [districts, setDistricts] = useState<District[]>([]);
    const [tehsils, setTehsils] = useState<Tehsil[]>([]);
    const [villages, setVillages] = useState<Village[]>([]);

    const [selectedDistrict, setSelectedDistrict] = useState("");
    const [selectedTehsil, setSelectedTehsil] = useState("");
    const [selectedVillage, setSelectedVillage] = useState("");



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



    const tableState = {
        sorting,
        columnFilters,
        globalFilter,
    };

    useEffect(() => {
        const fetchUser = async () => {
            const res = await axiosPrivate.post("/api/v1/get-loggedin-user");
            const user = JSON.parse(await d(res.data));

            fetchDistricts();

            // PATWARI: everything fixed
            if (isPatwari) {
            const distId = user.districtId.toString();
            const tehId = user.tehsilId.toString();
            const villId = user.villageId.toString();

            setSelectedDistrict(distId);
            setSelectedTehsil(tehId);
            setSelectedVillage(villId);

            fetchTehsil(distId);
            fetchVillages(tehId);
            return;
            }

            // TEHSILDAR / NAIB
            if (isTehsildar || isNaibTehsildar) {
            const distId = user.districtId.toString();
            const tehId = user.tehsilId.toString();

            setSelectedDistrict(distId);
            setSelectedTehsil(tehId);
            setSelectedVillage("");
            fetchTehsil(distId);
            fetchVillages(tehId);
            return;
            }

            // MASTER ADMIN
            if (isMasterAdmin) {
            fetchDistricts();
            }
        };

        fetchUser();
    }, [roles]);

    const fetchDistricts = async () => {
        const res = await axiosPrivate.post("/api/v1/get-districts");
        setDistricts(JSON.parse(await d(res.data)));
    };

    const fetchTehsil = async (districtId: string) => {
        const res = await axiosPrivate.post(
            "/api/v1/get-tehsil-by-district",
            await e({ district: districtId })
        );
        setTehsils(JSON.parse(await d(res.data)));
    };

    const fetchVillages = async (tehsilId: string) => {
        const res = await axiosPrivate.post(
            "/api/v1/get-village-by-tehsil",
            await e({ tehsil: tehsilId })
        );
        setVillages(JSON.parse(await d(res.data)));
    };

    useEffect(() => {
        if (!backendStatus) return;

        const fetchData = async () => {
            setIsLoading(true);
            const res = await getJamabandiByStatus({
            pageIndex,
            pageSize,
            status: backendStatus,
            districtId: selectedDistrict ? Number(selectedDistrict) : 0,
            tehsilId: selectedTehsil ? Number(selectedTehsil) : 0,
            villageId: selectedVillage ? Number(selectedVillage) : 0,
            });
            setData(res.data);
            setTotal(res.total);
            setIsLoading(false);
        };
        fetchData();
    },[backendStatus, pageIndex, pageSize,selectedDistrict,selectedTehsil, selectedVillage]);

    const handleExport = async (type: "EXCEL" | "PDF") => {
        const payload = {
            status: backendStatus,
            selectedData: {
                district: selectedDistrict ? Number(selectedDistrict) : 0,
                tehsil: selectedTehsil ? Number(selectedTehsil) : 0,
                village: selectedVillage ? Number(selectedVillage) : 0,
            },
            //villageId: selectedVillage ? Number(selectedVillage) : null,
            exportType: type,
        };

        const res = await axiosPrivate.post(
            "/api/v1/export-jamabandi-by-status",
            await e(payload),
            { responseType: "blob" }
        );

        const blob = new Blob([res.data]);
        const url = window.URL.createObjectURL(blob);

        const a = document.createElement("a");
        a.href = url;
        a.download = `Jamabandi_${statusLabel}.${type === "EXCEL" ? "xlsx" : "pdf"}`;
        a.click();
        window.URL.revokeObjectURL(url);
    };

    
    return (
    <section>
        <Main>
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

        <Card>
            <CardContent className="pl-2">
            <Main>
                <div className="mb-4 flex flex-col md:flex-row md:items-center md:justify-between gap-4">

                <div className="flex flex-col sm:flex-row sm:flex-wrap gap-3 items-center">
                    <Select
                    value={selectedDistrict}
                    onValueChange={(value) => {
                        setSelectedDistrict(value);
                        setSelectedTehsil("");
                        setSelectedVillage("");
                        fetchTehsil(value);
                    }}
                    disabled={isTehsildar || isNaibTehsildar || isPatwari}
                    >
                    <SelectTrigger className="w-full sm:w-48">
                        <SelectValue placeholder="Select District" />
                    </SelectTrigger>
                    <SelectContent>
                        {districts.map((d) => (
                        <SelectItem
                            key={d.distId}
                            value={d.distId.toString()}
                        >
                            {d.distNameE} / {d.distNameU}
                        </SelectItem>
                        ))}
                    </SelectContent>
                    </Select>

                    <Select
                    value={selectedTehsil}
                    onValueChange={(value) => {
                        setSelectedTehsil(value);
                        setSelectedVillage("");
                        fetchVillages(value);
                    }}
                    disabled={isTehsildar || isNaibTehsildar || isPatwari}
                    >
                    <SelectTrigger className="w-full sm:w-48">
                        <SelectValue placeholder="Select Tehsil" />
                    </SelectTrigger>
                    <SelectContent>
                        {tehsils.map((t) => (
                        <SelectItem
                            key={t.tehId}
                            value={t.tehId.toString()}
                        >
                            {t.tehNameE} / {t.tehNameU}
                        </SelectItem>
                        ))}
                    </SelectContent>
                    </Select>

                    <Select
                    value={selectedVillage}
                    onValueChange={(value) => setSelectedVillage(value)}
                    disabled={isPatwari}
                    >
                    <SelectTrigger className="w-full sm:w-48">
                        <SelectValue placeholder="Select Village" />
                    </SelectTrigger>
                    <SelectContent>
                        {villages.map((v) => (
                        <SelectItem
                            key={v.villId}
                            value={v.villId.toString()}
                        >
                            {v.villNameE} / {v.villNameU}
                        </SelectItem>
                        ))}
                    </SelectContent>
                    </Select>
                </div>
                </div>
                <div className="-mx-4 flex-1 overflow-auto px-4 py-1">
                    <div className="flex items-center justify-end gap-2 mb-3">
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
                    </div>
                    <DataTable
                        columns={jamabandiColumns}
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
    );


};

export default StatusReport;
