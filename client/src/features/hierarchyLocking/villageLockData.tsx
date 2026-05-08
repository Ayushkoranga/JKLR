import { axiosPrivate } from "@/axios/axios";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { d, e } from "@/components/utils/crypto";
import { useEffect, useState } from "react";
import { DataTable } from "../jamabandi/data-table";
import {
  lockedVillageColumns,
  type LockedVillages,
} from "../jamabandi/columns";
import type {
  ColumnFiltersState,
  SortingState,
} from "@tanstack/react-table";
import { Button } from "@/components/ui/button";
import { toast } from "sonner";
import ReactSelect from "react-select";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import { Main } from "@/components/layout/main";
import { Card, CardContent } from "@/components/ui/card";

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

const VillageLockData = () => {
  const [lockedVillages, setLockedVillages] = useState<
    LockedVillages[]
  >([]);
  const [isLoading, setIsLoading] = useState(false);

  const [total, setTotal] = useState(0);

  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);

  const [sorting, setSorting] = useState<SortingState>([]);
  const [filters, setFilters] =
    useState<ColumnFiltersState>([]);

  const [globalFilter, setGlobalFilter] = useState("");

  const [isAllVillageLocked, setIsAllVillageLocked] =
    useState(false);

  const [isTehsilLocked, setIsTehsilLocked] =
    useState(false);

  const [districts, setDistricts] = useState<District[]>(
    []
  );

  const [selectedDistrict, setSelectedDistrict] =
    useState<string>("");

  const [tehsils, setTehsils] = useState<Tehsil[]>([]);

  const [selectedTehsils, setSelectedTehsils] =
    useState<string>("");

  const [villages, setVillages] = useState<Village[]>(
    []
  );

  const [selectedVillage, setSelectedVillages] =
    useState<string>("");

  const [selectedData, setSelectedData] = useState({
    district: "",
    tehsil: "",
    village: "",
  });

  const { auth } = useAuth() as { auth: AuthType };

  const roles = auth?.roles ?? [];

  const isPatwari = roles.includes("ROLE_PATWARI");
  const isDistrictAdmin = roles.includes(
    "ROLE_DISTRICT_ADMIN"
  );
  const isTehsildar = roles.includes("ROLE_TEHSILDAR");
  const isNaibTehsildar = roles.includes(
    "ROLE_NAIB_TEHSILDAR"
  );

  const [isInitialized, setIsInitialized] = useState(false); // ✅ FIX

  const [isAllTehsilsLocked,setIsAllTehsilsLocked]=useState(false);
  const[isDistrictLocked,setIsDistrictLocked]=useState(Number(0))

  async function getVillageList({
    pageIndex,
    pageSize,
    search,
    sortField,
    sortDirection,
    districtId,
    tehsilId,
    villageId,
  }: {
    pageIndex: number;
    pageSize: number;
    search: string;
    sortField: string;
    sortDirection: string;
    districtId?: number | null;
    tehsilId?: number | null;
    villageId?: number | null;
  }): Promise<{ data: LockedVillages[]; total: number }> {
    try {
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
        },
      };

      const response = await axiosPrivate.post(
        "/api/v1/get-locked-villages",
        await e(payload)
      );

      if (response?.status !== 200) {
        return {
          data: [],
          total: 0,
        };
      }

      const result = JSON.parse(await d(response.data));

      return {
        data: result?.data || result || [],
        total: result?.recordsTotal || result?.length || 0,
      };
    } catch (error) {
      console.error(
        "Failed to fetch village list:",
        error
      );

      return {
        data: [],
        total: 0,
      };
    }
  }

  const fetchDistricts = async () => {
    try {
      const response = await axiosPrivate.post(
        "/api/v1/get-districts"
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
// console.log("result  ",result)
        setDistricts(result);
      }
    } catch (error) {
      console.error(
        "Failed to fetch districts:",
        error
      );
    }
  };

  const fetchTehsil = async (districtId: string) => {
    try {
      const response = await axiosPrivate.post(
        "/api/v1/get-tehsil-by-district",
        await e({
          district: districtId,
        })
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setTehsils(result);
      }
    } catch (error) {
      console.error(
        "Failed to fetch tehsil:",
        error
      );
    }
  };

  const fetchVillages = async (tehsilId: string) => {
    try {
      const response = await axiosPrivate.post(
        "/api/v1/get-village-by-tehsil",
        await e({
          tehsil: tehsilId,
        })
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setVillages(result);
      }
    } catch (error) {
      console.error(
        "Failed to fetch villages:",
        error
      );
    }
  };

  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post(
        "/api/v1/get-loggedin-user"
      );

      if (response?.status !== 200) return;

      const result = JSON.parse(await d(response.data));

      const districtId =
        result.districtId?.toString() || "";

      const tehsilId =
        result.tehsilId?.toString() || "";

      const assignedVillageIds =
        result.assignedVillages?.map((v: any) =>
          v.villageId?.toString()
        ) || [];

      await fetchDistricts();

      if (
        ["ROLE_TEHSILDAR", "ROLE_NAIB_TEHSILDAR"].some(
          (role) =>
            result.roles[0].name.includes(role)
        )
      ) {
        setSelectedDistrict(districtId);
        setSelectedTehsils(tehsilId);

        setSelectedData((prev) => ({
          ...prev,
          district: districtId,
          tehsil: tehsilId,
          village: "",
        }));

        await fetchTehsil(districtId);
        await fetchVillages(tehsilId);
      } else if (
        result.roles[0].name === "ROLE_DISTRICT_ADMIN"
      ) {
        setSelectedDistrict(districtId);

        setSelectedData((prev) => ({
          ...prev,
          district: districtId,
          tehsil: "",
          village: "",
        }));

        await fetchTehsil(districtId);

// const district = districts.find(d => d.distId === districtId);
      } else if (
        result.roles[0].name === "ROLE_PATWARI"
      ) {
        const villageId = assignedVillageIds[0] || "";

        setSelectedDistrict(districtId);
        setSelectedTehsils(tehsilId);
        setSelectedVillages(villageId);

        setSelectedData((prev) => ({
          ...prev,
          district: districtId,
          tehsil: tehsilId,
          village: villageId,
        }));

        await fetchTehsil(districtId);
        await fetchVillages(tehsilId);
      }
    } catch (error) {
      console.error(
        "Failed to fetch user:",
        error
      );
    }

    setIsInitialized(true); // ✅ IMPORTANT

  };

  // const fetchLockedVillages = async () => {
  //   try {
  //     const param = {
  //       tehsilId: selectedTehsils,
  //     };

  //     const response = await axiosPrivate.post(
  //       "/api/v1/get-locked-villages",
  //       await e(param)
  //     );

  //     if (response?.status !== 200) return;

  //     const result = JSON.parse(await d(response.data));

  //     setLockedVillages(result);

  //     const lockedResponse =
  //       await axiosPrivate.post(
  //         "/api/v1/is-all-village-locked-in-tehsil",
  //         await e(param)
  //       );

  //     if (lockedResponse?.status === 200) {
  //       setIsAllVillageLocked(
  //         JSON.parse(await d(lockedResponse.data))
  //       );
  //     }

  //     const tehResponse = await axiosPrivate.post(
  //       "/api/v1/get-tehsil-by-tehsil-id",
  //       await e(param)
  //     );

  //     if (tehResponse?.status === 200) {
  //       const tehLocked = JSON.parse(
  //         await d(tehResponse.data)
  //       ).locked;

  //       setIsTehsilLocked(tehLocked);
  //     }
  //   } catch (error) {
  //     console.error("Failed:", error);
  //   }
  // };

  const handleLockTehsil = async (
    status: string,
    level: string,
    isLocked: boolean
  ) => {
    try {

      const tehsil_id =isTehsildar ? Number(selectedTehsils) : "NA" ;

      const district_id =isDistrictAdmin ? Number(selectedDistrict) : "NA" ;


      const payload = {
        villageId: "NA",
        tehsilId: tehsil_id,
        districtId: district_id,
        status,
        level,
        isLocked,
      };

      console.log(payload)
      const response = await axiosPrivate.post(
        "/api/v1/lock-entity",
        await e(payload)
      );

      if (response?.status === 200) {
        const msg = JSON.parse(
          await d(response.data)
        ).message;

        toast.success(msg);

        setTimeout(() => {
          window.location.reload();
        }, 1000);
      }
    } catch (error) {
      console.error(
        "Enable Editing failed",
        error
      );

      toast.error(
        "Failed to enable editing. Please try again."
      );
    }
  };

  const fetchData = async () => {

    if (!isInitialized) return;

    setIsLoading(true);

    const sortField =
      sorting.length > 0 ? sorting[0].id : "id";

    const sortDirection =
      sorting.length > 0 && sorting[0].desc
        ? "DESC"
        : "ASC";

    const res = await getVillageList({
      pageIndex,
      pageSize,
      search: globalFilter,
      sortField,
      sortDirection,
      districtId: selectedDistrict
        ? Number(selectedDistrict)
        : null,
      tehsilId: selectedTehsils
        ? Number(selectedTehsils)
        : null,
      villageId: selectedVillage
        ? Number(selectedVillage)
        : null,
    });

    console.log("response ",res)
    setLockedVillages(res.data);
    setTotal(res.total);

    setIsLoading(false);
  };

  useEffect(() => {
    if (!selectedTehsils || selectedTehsils === "0") return;
  
    const fetchVillageLockedStatus = async () => {
      const param = {
        tehsilId: Number(selectedTehsils),
      };
  
      try {
        const lockedResponse = await axiosPrivate.post(
          "/api/v1/is-all-village-locked-in-tehsil",
          await e(param)
        );
  
        if (lockedResponse?.status === 200) {
          setIsAllVillageLocked(
            JSON.parse(await d(lockedResponse.data))
          );
        }
  
        const tehResponse = await axiosPrivate.post(
          "/api/v1/get-tehsil-by-tehsil-id",
          await e(param)
        );
  
        if (tehResponse?.status === 200) {
          const tehLocked = JSON.parse(await d(tehResponse.data)).locked;
          setIsTehsilLocked(tehLocked);
        }
      } catch (err) {
        console.error(err);
      }
    };
    
    if(isTehsildar)
    fetchVillageLockedStatus();
  }, [selectedTehsils]);


  useEffect(() => {
    if (!selectedDistrict || selectedDistrict === "0") return;

    const fetchTehsilLockedStatus = async () => {

     // console.log("asdsdsds",selectedDistrict)
      const param = {
        districtId: Number(selectedDistrict),
      };
  
      try {
        const lockedResponse = await axiosPrivate.post(
          "/api/v1/is-all-tehsils-locked-in-district",
          await e(param)
        );
  
        if (lockedResponse?.status !== 200) return;
        setIsAllTehsilsLocked(JSON.parse(await d(lockedResponse.data)))
  
             const distResponse = await axiosPrivate.post(
          "/api/v1/get-district-by-district-id",
          await e(param)
        );
  
       
        const distLocked=JSON.parse(await d(distResponse.data)).lockedStatus;
        console.log("distLocked  ",distLocked)
        setIsDistrictLocked(distLocked);
      } catch (err) {
        console.error(err);
      }
    };

  if(isDistrictAdmin)
    fetchTehsilLockedStatus();
  }, [selectedDistrict]);


  useEffect(() => {
    fetchLoggedInUser();
  }, []);

  // useEffect(() => {
  //   // if (selectedTehsils) {
  //     // fetchLockedVillages();
  //     fetchData();
  //   // }
  // }, [pageIndex, pageSize, sorting, filters, globalFilter, selectedDistrict, selectedTehsils, selectedVillage]);


  useEffect(() => {
    fetchData();
  }, [
    isInitialized,
    pageIndex,
    pageSize,
    sorting,
    filters,
    globalFilter,
    selectedDistrict,
    selectedTehsils,
    selectedVillage,
  ]);

  return (
    <section>
      <InnerHeader />

      <Card className="col-span-1 lg:col-span-4">
        <CardContent className="pl-2">
          <Main>
            <div className="mb-4 flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
              <div>
                <h2 className="text-2xl font-bold tracking-tight">
                   Lock/Unlock Management
                </h2>
              </div>
{/* 
{isDistrictAdmin &&
               <div>
                <h2 className="text-2xl font-bold tracking-tight text-destructive">
                   District Is Locked
                </h2>
              </div>
} */}
              <div className="flex flex-col gap-3 sm:flex-row sm:flex-wrap">
                <ReactSelect
                  options={districts.map((dist) => ({
                    value: dist.distId,
                    label: `${dist.distNameE} / ${dist.distNameU}`,
                  }))}
                  value={
                    selectedDistrict
                      ? (() => {
                          const dist = districts.find(
                            (d) =>
                              d.distId.toString() ===
                              selectedDistrict
                          );

                          return dist
                            ? {
                                value: dist.distId,
                                label: `${dist.distNameE} / ${dist.distNameU}`,
                              }
                            : null;
                        })()
                      : null
                  }
                  onChange={(option) => {
                    if (!option) return;

                    setSelectedDistrict(
                      option.value.toString()
                    );

                    setSelectedTehsils("");
                    setSelectedVillages("");

                    setSelectedData((prev) => ({
                      ...prev,
                      district:
                        option.value.toString(),
                      tehsil: "",
                      village: "",
                    }));

                    fetchTehsil(
                      option.value.toString()
                    );
                  }}
                  isDisabled={
                    isPatwari ||
                    isNaibTehsildar ||
                    isTehsildar ||
                    isDistrictAdmin
                  }
                  placeholder="Select District"
                  className="w-full text-sm sm:w-48"
                  classNamePrefix="react-select"
                />

                <ReactSelect
                  options={tehsils.map((teh) => ({
                    value: teh.tehId,
                    label: `${teh.tehNameE} / ${teh.tehNameU}`,
                  }))}
                  value={
                    selectedTehsils
                      ? (() => {
                          const teh = tehsils.find(
                            (t) =>
                              t.tehId.toString() ===
                              selectedTehsils
                          );

                          return teh
                            ? {
                                value: teh.tehId,
                                label: `${teh.tehNameE} / ${teh.tehNameU}`,
                              }
                            : null;
                        })()
                      : null
                  }
                  onChange={(option) => {
                    if (!option) return;

                    setSelectedTehsils(
                      option.value.toString()
                    );

                    setSelectedVillages("");

                    setSelectedData((prev) => ({
                      ...prev,
                      tehsil:
                        option.value.toString(),
                      village: "",
                    }));

                    fetchVillages(
                      option.value.toString()
                    );
                  }}
                  isDisabled={
                    isPatwari ||
                    isNaibTehsildar ||
                    isTehsildar
                  }
                  placeholder="Select Tehsil"
                  className="w-full text-sm sm:w-48"
                  classNamePrefix="react-select"
                />

                <ReactSelect
                  options={villages.map((vill) => ({
                    value: vill.villId,
                    label: `${vill.villNameE} / ${vill.villNameU}`,
                  }))}
                  value={
                    selectedVillage
                      ? (() => {
                          const vill = villages.find(
                            (v) =>
                              v.villId.toString() ===
                              selectedVillage
                          );

                          return vill
                            ? {
                                value: vill.villId,
                                label: `${vill.villNameE} / ${vill.villNameU}`,
                              }
                            : null;
                        })()
                      : null
                  }
                  onChange={(option) => {
                    if (!option) return;

                    setSelectedVillages(
                      option.value.toString()
                    );

                    setSelectedData((prev) => ({
                      ...prev,
                      village:
                        option.value.toString(),
                    }));

                    setFilters((oldFilters) => {
                      const withoutVillage =
                        oldFilters.filter(
                          (f) =>
                            f.id !== "village"
                        );

                      return [
                        ...withoutVillage,
                        {
                          id: "village",
                          value:
                            option.value.toString(),
                        },
                      ];
                    });
                  }}
                  isDisabled={isPatwari}
                  placeholder="Select Village"
                  className="w-full text-sm sm:w-48"
                  classNamePrefix="react-select"
                />
              </div>
            </div>

            <div className="-mx-4 flex-1 overflow-auto px-4 py-1">
              <DataTable
                columns={lockedVillageColumns}
                data={lockedVillages}
                pageCount={Math.ceil(total / pageSize)}
                totalRows={total}
                isLoading={isLoading}
                isPaginated={true}
                manualPagination
                manualSorting
                manualFiltering
                state={{
                  sorting,
                  globalFilter,
                  columnFilters: filters,
                }}
                onSortingChange={setSorting}
                onGlobalFilterChange={
                  setGlobalFilter
                }
                onColumnFiltersChange={setFilters}
                pageIndex={pageIndex}
                pageSize={pageSize}
                onPaginationChange={({
                  pageIndex,
                  pageSize,
                }) => {
                  setPageIndex(pageIndex);
                  setPageSize(pageSize);
                }}
              />
            </div>

            {isAllVillageLocked && isTehsildar && !isTehsilLocked && (
          <div className="mt-4 flex justify-center">
            <Button
              type="button"
              variant="destructive"
              onClick={() =>
                handleLockTehsil(
                  "LOCKED",
                  "TEHSIL",
                  true
                )
              }
            >
              Lock Tehsil
            </Button>
          </div>
        )}

       {isAllTehsilsLocked && isDistrictAdmin && isDistrictLocked!==1 && (
          <div className="mt-4 flex justify-center">
            <Button
              type="button"
              variant="destructive"
              onClick={() =>
                handleLockTehsil(
                  "LOCKED",
                  "DISTRICT",
                  true
                )
              }
            >
              Lock District
            </Button>
          </div>
        )}
        
          </Main>
        </CardContent>
      </Card>

     
    </section>
  );
};

export default VillageLockData;