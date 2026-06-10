import { useEffect, useMemo, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { Card, CardContent } from "@/components/ui/card";
import {
  Select,
  SelectTrigger,
  SelectContent,
  SelectItem,
  SelectValue,
} from "@/components/ui/select";

import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Main } from "@/components/layout/main";
import { DataTable } from "@/features/jamabandi/data-table";
import DocumentTitle from "@/components/DocumentTitle";
import { GreetingWithName } from "@/components/GreetingWithName";
import useAuth from "@/hooks/useAuth";

import { axiosPrivate } from "@/axios/axios";
import { e, d } from "@/components/utils/crypto";
import type { SortingState } from "@tanstack/react-table";

import {
  backlogMutationColumns,
  type BacklogMutation,
} from "@/features/jamabandi/columns";
import type { AuthType } from "@/context/AuthProvider";

const MUTATION_BACKEND_STATUS: Record<string, string[]> = {
  approved: ["MUTATION_APPROVED"],
  rejected: ["MUTATION_REJECTED"],
  verified: ["MUTATION_VERIFIED"],
  resubmitted: ["MUTATION_RESUBMITTED"],
  edited: ["MUTATION_EDITED"],
  pending: ["MUTATION_SUBMITTED", "MUTATION_UNDER_PROCESS"],
  clarification: [
    "MUTATION_CLARIFICATION_REQUIRED",
    "MUTATION_CLARIFICATION_SOUGHT",
  ],
};

const MUTATION_STATUS_LABEL: Record<string, string> = {
  approved: "Approved",
  rejected: "Rejected",
  pending: "Pending",
  verified: "Verified",
  resubmitted: "Re-Submitted",
  edited: "Edited / Under Process",
  clarification: "Sent for Clarification",
};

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

    const soilItem =
      row.qismZameen || row.areaKanal || row.areaMarla
        ? {
          qismZameen: row.qismZameen || "-",
          areaKanal: kanal,
          areaMarla: marla,
        }
        : null;

    if (existing) {
      if (soilItem) {
        const existsAlready = existing.soil_details.some(
          (s: any) =>
            s.qismZameen === soilItem.qismZameen &&
            s.areaKanal === soilItem.areaKanal &&
            s.areaMarla === soilItem.areaMarla
        );

        if (!existsAlready) {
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

async function getMutationByStatus({
  pageIndex,
  pageSize,
  status,
  search,
  sortField,
  sortDirection,
  districtId,
  tehsilId,
  villageId,
}: {
  pageIndex: number;
  pageSize: number;
  status: string[];
  search: string;
  sortField: string;
  sortDirection: string;
  districtId?: number | null;
  tehsilId?: number | null;
  villageId?: number | null;
}): Promise<{ data: BacklogMutation[]; total: number }> {
  const payload = {
    page: pageIndex,
    size: pageSize,
    draw: 1,
    search,
    sortField,
    sortDirection,
    selectedData: {
      district: districtId,
      tehsil: tehsilId,
      village: villageId,
      status, // empty [] for dashboard mode
    },
  };

  const res = await axiosPrivate.post(
    "/api/v1/get-backlog-mutation",
    await e(payload)
  );

  const parsed = JSON.parse(await d(res.data));

  return {
    data: groupByKhasraWithSoilAndMutation(parsed.data),
    total: parsed.recordsTotal,
  };
}

const MutationStatusReport = () => {
  const [searchParams] = useSearchParams();
  const urlStatus = searchParams.get("status")?.toLowerCase() || "";
  const backendStatus = MUTATION_BACKEND_STATUS[urlStatus] ?? [];
  const statusLabel = MUTATION_STATUS_LABEL[urlStatus] ?? "Unknown Status";

  const { auth } = useAuth() as { auth: AuthType };
  const roles = auth?.roles ?? [];

  const isMasterAdmin = roles.includes("ROLE_MASTER_ADMIN");
  const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");
  const isTehsildar = roles.includes("ROLE_TEHSILDAR");
  const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
  const isPatwari = roles.includes("ROLE_PATWARI");
  const isSuperAdmin = roles.includes("ROLE_SUPER_ADMIN");
  const isStateAdmin = roles.includes("ROLE_STATE_ADMIN");

  /* table state */
  const [data, setData] = useState<BacklogMutation[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [total, setTotal] = useState(0);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [globalFilter, setGlobalFilter] = useState("");

  /* region filters */
  const [districts, setDistricts] = useState<any[]>([]);
  const [tehsils, setTehsils] = useState<any[]>([]);
  const [villages, setVillages] = useState<any[]>([]);

  const [selectedDistrict, setSelectedDistrict] = useState<string>("");
  const [selectedTehsil, setSelectedTehsil] = useState<string>("");
  const [selectedVillage, setSelectedVillage] = useState<string>("");

  /* fetch logged user + initial region */
  useEffect(() => {
    const fetchUser = async () => {
      const res = await axiosPrivate.post("/api/v1/get-loggedin-user");
      const user = JSON.parse(await d(res.data));

      // VillageID from assigned villages table - SKY - 01/02/2026
      const assignedVillageIds = user.assignedVillages.map((v: any) => v.villageId?.toString());

      fetchDistricts();

      // if (isMasterAdmin) {
      //   fetchDistricts();
      // }

      if (isDistrictAdmin) {
        const distId = user.districtId.toString();
        setSelectedDistrict(distId);
        fetchTehsils(distId);
        return;
      }

      if (isPatwari) {
        const distId = user.districtId.toString();
        const tehId = user.tehsilId.toString();
        // const villId = user.villageId.toString();
        setSelectedDistrict(distId);
        setSelectedTehsil(tehId);
        setSelectedVillage(assignedVillageIds[0]);
        fetchTehsils(distId);
        fetchVillages(tehId);
        return;
      }

      if (isTehsildar || isNaibTehsildar) {
        const distId = user.districtId.toString();
        const tehId = user.tehsilId.toString();
        setSelectedDistrict(distId);
        setSelectedTehsil(tehId);
        fetchTehsils(distId);
        fetchVillages(tehId);
        return;
      }

    };

    fetchUser();
  }, [roles]);

  /* dropdown fetchers */
  const fetchDistricts = async () => {
    const res = await axiosPrivate.post("/api/v1/get-districts");
    const result = JSON.parse(await d(res.data));
    setDistricts(result);
  };

  const fetchTehsils = async (districtId: string) => {
    const payload = { district: districtId };
    const res = await axiosPrivate.post(
      "/api/v1/get-tehsil-by-district",
      await e(payload)
    );
    const result = JSON.parse(await d(res.data));
    setTehsils(result);
  };

  const fetchVillages = async (tehsilId: string) => {
    const payload = { tehsil: tehsilId };
    const res = await axiosPrivate.post(
      "/api/v1/get-village-by-tehsil",
      await e(payload)
    );
    const result = JSON.parse(await d(res.data));
    setVillages(result);
  };

  /* final status array for backend */
  const finalStatus = useMemo(() => backendStatus ?? [], [backendStatus]);

  /* fetch data */
  const fetchData = async () => {
    // if (!selectedVillage) return;
    setIsLoading(true);

    const sortField = sorting.length > 0 ? sorting[0].id : "id";
    const sortDirection =
      sorting.length > 0 && sorting[0].desc ? "DESC" : "ASC";

    const res = await getMutationByStatus({
      pageIndex,
      pageSize,
      status: finalStatus,
      search: globalFilter,
      sortField,
      sortDirection,
      districtId: selectedDistrict ? Number(selectedDistrict) : null,
      tehsilId: selectedTehsil ? Number(selectedTehsil) : null,
      villageId: selectedVillage ? Number(selectedVillage) : null,
    });

    setData(res.data);
    setTotal(res.total);
    setIsLoading(false);
  };

  /* fetch trigger */
  useEffect(() => {
   if ((!selectedDistrict && !selectedVillage)) return;
    fetchData();
  }, [
    pageIndex,
    pageSize,
    sorting,
    globalFilter,
    selectedDistrict,
    selectedTehsil,
    selectedVillage,
    finalStatus,
  ]);

useEffect(() => {
    if (isMasterAdmin || isSuperAdmin || isStateAdmin)
   fetchData();
}, [pageIndex, pageSize, sorting, globalFilter,selectedDistrict, selectedTehsil, selectedVillage]);

  /* reset pagination when filters change */
  useEffect(() => {
    setPageIndex(0);
  }, [selectedVillage, finalStatus, globalFilter]);

  return (
    <>
      <DocumentTitle title="Mutation Status Report" />

      <section>
        <InnerHeader />
        <Main>
          {/* greeting */}
          <div className="mb-4 flex items-center justify-between">
            <h1 className="text-2xl font-bold tracking-tight">
              <GreetingWithName name={auth?.name} />
            </h1>
          </div>

          <Card>
            <CardContent className="pl-2">
              <Main>
                {/* Title */}
                <div className="mb-4">
                  <h1 className="text-2xl font-bold tracking-tight">
                    {statusLabel} Mutation Records
                  </h1>
                  <p className="text-sm text-muted-foreground mt-1">
                    Viewing mutation records for status:{" "}
                    <span className="font-medium">{statusLabel}</span>
                  </p>
                </div>

                {/* Filters */}
                <div className="flex flex-col sm:flex-row sm:flex-wrap gap-3 mb-4">
                  {/* District */}
                  <Select
                    value={selectedDistrict}
                    onValueChange={(v) => {
                      setSelectedTehsil("");
                      setSelectedVillage("");
                      setSelectedDistrict(v);
                      fetchTehsils(v);
                    }}
                    disabled={isTehsildar || isNaibTehsildar || isPatwari || isDistrictAdmin}
                  >
                    <SelectTrigger className="w-full sm:w-48">
                      <SelectValue placeholder="Select District" />
                    </SelectTrigger>
                    <SelectContent>
                      {districts.map((d) => (
                        <SelectItem key={d.distId} value={d.distId.toString()}>
                          {d.distNameE} / {d.distNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>

                  {/* Tehsil */}
                  <Select
                    value={selectedTehsil}
                    onValueChange={(v) => {
                      setSelectedVillage("");
                      setSelectedTehsil(v);
                      fetchVillages(v);
                    }}
                    disabled={isTehsildar || isNaibTehsildar || isPatwari}
                  >
                    <SelectTrigger className="w-full sm:w-48">
                      <SelectValue placeholder="Select Tehsil" />
                    </SelectTrigger>
                    <SelectContent>
                      {tehsils.map((t) => (
                        <SelectItem key={t.tehId} value={t.tehId.toString()}>
                          {t.tehNameE} / {t.tehNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>

                  {/* Village */}
                  <Select
                    value={selectedVillage}
                    onValueChange={(v) => {
                      setSelectedVillage(v);
                    }}
                    disabled={isPatwari}
                  >
                    <SelectTrigger className="w-full sm:w-48">
                      <SelectValue placeholder="Select Village" />
                    </SelectTrigger>
                    <SelectContent>
                      {villages.map((v) => (
                        <SelectItem key={v.villId} value={v.villId.toString()}>
                          {v.villNameE} / {v.villNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Table */}
                <div className="-mx-4 flex-1 overflow-auto px-4 py-1">

                  <DataTable
                    columns={backlogMutationColumns}
                    data={data}
                    pageCount={Math.ceil(total / pageSize)}
                    totalRows={total}
                    isLoading={isLoading}
                    isPaginated
                    manualPagination
                    manualSorting
                    manualFiltering
                    state={{
                      sorting,
                      globalFilter,
                    }}
                    onSortingChange={setSorting}
                    onGlobalFilterChange={setGlobalFilter}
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

export default MutationStatusReport;
