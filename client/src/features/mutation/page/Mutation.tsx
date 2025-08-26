import { Main } from "@/components/layout/main";
import { Sun, CloudSun, Moon } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Tabs, TabsContent } from "@/components/ui/tabs";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";

import {
    Select,
    SelectTrigger,
    SelectValue,
    SelectContent,
    SelectItem,
} from "@/components/ui/select";

import { useEffect, useState } from "react";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";

import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";
import { jamabandiColumns, type Jamabandi } from "@/features/jamabandi/columns";
import { DataTable } from "@/features/jamabandi/data-table";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import BacklogMutationForm from "@/features/mutation/component/BacklogMutationForm";

import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";

import { toast } from "sonner";
import { Button } from "@/components/ui/button";


interface ServerData<T> {
    data: T[];
    total: number;
    filteredTotal: number;
}

async function getJamabandi({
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
}): Promise<ServerData<Jamabandi>> {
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

    const res = await axiosPrivate.post(`/api/v1/get-jamabandi`, await e(params));
    const parsed = JSON.parse(await d(res.data));
    return {
        data: parsed.data,
        total: parsed.recordsTotal,
        filteredTotal: parsed.recordsFiltered,
    };
}

function addSummaryRows(data: any[]) {
    const result: any[] = [];
    let currentGroup: any[] = [];

    data.forEach((row, index) => {
        currentGroup.push(row);

        const isLastRow =
            index === data.length - 1 || data[index + 1].khewat_no !== row.khewat_no;

        if (isLastRow) {
            // push group rows
            result.push(...currentGroup);

            // calculate sum for this khewat_no
            const sumKanal = currentGroup.reduce(
                (acc, r) => acc + (parseFloat(r.area_kanal) || 0),
                0
            );

            const sumMarla = currentGroup.reduce(
                (acc, r) => acc + (parseFloat(r.area_marla) || 0),
                0
            );

            const total_kanal_combined = sumKanal + Math.floor(sumMarla / 20);
            const total_marla_combined = sumMarla % 20;

            // insert summary row
            result.push({
                isSummary: true,
                khewat_no: row.khewat_no,
                area_kanal: total_kanal_combined,
                area_marla: total_marla_combined,
            });

            currentGroup = [];
        }
    });
    // console.log(result)

    return result;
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

    const handleVillageChange = (value: string) => {
        setSelectedVillages(value);
        if (value) {
            setOpenDialog(true); // ✅ open dialog when village selected
        }
    };

    const handleFormSuccess = () => {
        toast.success("Form submitted successfully!");
        setOpenDialog(false); // ✅ auto-close on success
    };

    const handleFormError = (errMsg?: string) => {
        toast.error(errMsg || "Form submission failed. Please try again.");
        // ✅ keep dialog open
    };

    const [selectedData, setSelectedData] = useState({
        district: "",
        tehsil: "",
        village: "",
    });

    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];
    const isTehsildar = roles.includes("ROLE_TEHSILDAR");

    const [counts, setCounts] = useState({
        total_count: 0,
        approved_count: 0,
        rejected_count: 0,
        updated_count: 0,
    });

    const getGreetingWithName = (name?: string) => {
        const hour = new Date().getHours();

        let icon;
        let greetingText;

        if (hour < 12) {
            icon = <Sun className="text-yellow-400" size={24} />;
            greetingText = "Good Morning";
        } else if (hour < 18) {
            icon = <CloudSun className="text-blue-400" size={24} />;
            greetingText = "Good Afternoon";
        } else {
            icon = <Moon className="text-indigo-500" size={24} />;
            greetingText = "Good Evening";
        }

        return (
            <span className="flex items-center space-x-2">
                {icon}
                <span>
                    {greetingText}, {name}
                </span>
            </span>
        );
    };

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
                // console.log(result)
                if (result.roles[0].name == "ROLE_TEHSILDAR") {
                    const districtId = result.districtId?.toString() || "";
                    const tehsilId = result.tehsilId?.toString() || "";

                    setSelectedDistrict(districtId);
                    setSelectedTehsils(tehsilId);
                    fetchDistricts();
                    fetchTehsil(districtId);
                    fetchVillages(tehsilId);
                }
            }
        } catch (error) {
            console.error("Failed to fetch User:", error);
        }
    };

    const jamabandiCount = async () => {
        try {
            const response = await axiosPrivate.post("/api/v1/get-jamabandi-count");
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
    const [jamabandis, setJamabandis] = useState<Jamabandi[]>([]);
    const [total, setTotal] = useState(0);
    const [pageIndex, setPageIndex] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [sorting, setSorting] = useState<SortingState>([]);
    const [filters, setFilters] = useState<ColumnFiltersState>([]);
    const [globalFilter, setGlobalFilter] = useState("");

    // For server-side
    useEffect(() => {
        jamabandiCount();
        fetchLoggedInUser();
        fetchDistricts();
        if (selectedVillage) {
            getJamabandi({
                pageIndex,
                pageSize,
                sorting,
                filters,
                globalFilter,
                selectedData,
            }).then((res) => {
                setJamabandis(addSummaryRows(res.data));
                setTotal(res.total);
            });
        }
    }, [pageIndex, pageSize, sorting, filters, globalFilter]);

    return (
        <section>
            <InnerHeader />

            <Main>
                <div className="mb-2 flex items-center justify-between space-y-2">
                    <h1 className="text-2xl font-bold tracking-tight mb-4">
                        {getGreetingWithName(auth?.name)}
                    </h1>

                </div>
                <Tabs
                    orientation="vertical"
                    defaultValue="overview"
                    className="space-y-4"
                >


                    <TabsContent value="overview" className="space-y-4">

                        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">

                            <Card>
                                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                                    <CardTitle className="text-sm font-medium">Total Mutations</CardTitle>
                                    <svg
                                        xmlns="http://www.w3.org/2000/svg"
                                        viewBox="0 0 24 24"
                                        fill="none"
                                        stroke="currentColor"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                        strokeWidth="2"
                                        className="text-muted-foreground h-4 w-4"
                                    >
                                        <path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
                                    </svg>
                                </CardHeader>
                                <CardContent>
                                    <div className="text-2xl font-bold">
                                        {counts?.total_count}
                                    </div>
                                </CardContent>
                            </Card>

                            <Card>
                                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                                    <CardTitle className="text-sm font-medium">
                                        Mutation Types
                                    </CardTitle>
                                    <svg
                                        xmlns="http://www.w3.org/2000/svg"
                                        viewBox="0 0 24 24"
                                        fill="none"
                                        stroke="currentColor"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                        strokeWidth="2"
                                        className="text-muted-foreground h-4 w-4"
                                    >
                                        <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                                        <circle cx="9" cy="7" r="4" />
                                        <path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
                                    </svg>
                                </CardHeader>
                                <CardContent>
                                    <div className="text-2xl font-bold">
                                        {counts?.approved_count}
                                    </div>
                                </CardContent>
                            </Card>

                            <Card>
                                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                                    <CardTitle className="text-sm font-medium">Total Area (Kanal/Marla)</CardTitle>
                                    <svg
                                        xmlns="http://www.w3.org/2000/svg"
                                        viewBox="0 0 24 24"
                                        fill="none"
                                        stroke="currentColor"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                        strokeWidth="2"
                                        className="text-muted-foreground h-4 w-4"
                                    >
                                        <rect width="20" height="14" x="2" y="5" rx="2" />
                                        <path d="M2 10h20" />
                                    </svg>
                                </CardHeader>
                                <CardContent>
                                    <div className="text-2xl font-bold">
                                        {counts?.updated_count}
                                    </div>
                                </CardContent>
                            </Card>

                            <Card>
                                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                                    <CardTitle className="text-sm font-medium">
                                        Most Recent Mutation
                                    </CardTitle>
                                    <svg
                                        xmlns="http://www.w3.org/2000/svg"
                                        viewBox="0 0 24 24"
                                        fill="none"
                                        stroke="currentColor"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                        strokeWidth="2"
                                        className="text-muted-foreground h-4 w-4"
                                    >
                                        <path d="M22 12h-4l-3 9L9 3l-3 9H2" />
                                    </svg>
                                </CardHeader>
                                <CardContent>
                                    <div className="text-2xl font-bold">
                                        {counts?.rejected_count}
                                    </div>
                                </CardContent>
                            </Card>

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
                                                <Select
                                                    value={selectedDistrict}
                                                    onValueChange={(value) => {
                                                        setSelectedVillages("");
                                                        setSelectedTehsils("");
                                                        setSelectedDistrict(value);
                                                        fetchTehsil(value);
                                                    }}
                                                    disabled={isTehsildar}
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
                                                        fetchVillages(value);
                                                    }}
                                                    disabled={isTehsildar}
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
                                                        setSelectedData((prev) => ({
                                                            ...prev,
                                                            village: value,
                                                        }));

                                                        setFilters((oldFilters) => {
                                                            const currentFilters = Array.isArray(oldFilters) ? oldFilters : [];
                                                            const withoutVillage = currentFilters.filter((f) => f.id !== "village");
                                                            return [...withoutVillage, { id: "village", value }];
                                                        });
                                                    }}
                                                >
                                                    <SelectTrigger className="w-full sm:w-48">
                                                        <SelectValue placeholder="Select Village" />
                                                    </SelectTrigger>
                                                    <SelectContent>
                                                        {villages.map((vill) => (
                                                            <SelectItem
                                                                key={vill.villId}
                                                                value={vill.villId.toString()}
                                                            >
                                                                {vill.villNameE} / {vill.villNameU}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectContent>
                                                </Select>

                                                {/* Add Mutation button + dialog */}
                                                {selectedVillage && (
                                                    <Dialog open={openDialog} onOpenChange={setOpenDialog}>
                                                        <DialogTrigger asChild>
                                                            <Button variant="default">Add Mutation</Button>
                                                        </DialogTrigger>
                                                        <DialogContent className="sm:max-w-[90vw] max-h-[90vh] overflow-y-auto">
                                                            <DialogHeader>
                                                                <DialogTitle>Add Mutation</DialogTitle>
                                                            </DialogHeader>
                                                            <BacklogMutationForm
                                                                districtId={selectedDistrict}
                                                                tehsilId={selectedTehsils}
                                                                villageId={selectedVillage}
                                                                onSuccess={() => {
                                                                    setTimeout(() => {
                                                                        setOpenDialog(false);
                                                                    }, 100); // 1 seconds delay (1000ms)
                                                                }}
                                                            />
                                                        </DialogContent>
                                                    </Dialog>
                                                )}
                                            </div>
                                        </div>


                                        <div className="-mx-4 flex-1 overflow-auto px-4 py-1 lg:flex-row lg:space-y-0 lg:space-x-12">

                                            {selectedVillage && (
                                                <DataTable
                                                    columns={jamabandiColumns}
                                                    data={jamabandis}
                                                    pageCount={Math.ceil(total / pageSize)}
                                                    totalRows={total}
                                                    state={{
                                                        sorting,
                                                        columnFilters: filters,
                                                        globalFilter,
                                                    }}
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
                                                />
                                            )}
                                        </div>

                                    </Main>
                                </CardContent>
                            </Card>
                        </div>


                    </TabsContent>
                </Tabs>
            </Main>
        </section>
    );
};

export default Mutation;
