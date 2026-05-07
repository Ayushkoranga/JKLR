import { axiosPrivate } from "@/axios/axios";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { d, e } from "@/components/utils/crypto";
import { useEffect, useState } from "react";
import { DataTable } from "../jamabandi/data-table";
import { lockedVillageColumns, type LockedVillages } from "../jamabandi/columns";
import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";
import { Button } from "@/components/ui/button";
import { toast } from "sonner";

const VillageLockData = () => {
  const [tehsilId, setTehsilId] = useState<number>(0);
  const [lockedVillages, setLockedVillages] = useState<LockedVillages[]>([]);
  const [total, setTotal] = useState(0);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [filters, setFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");
  const [isAllVillageLocked, setIsAllVillageLocked] = useState(false);
  const [isTehsilLocked, setIsTehsilLocked] = useState(false);
  const [districtId, setDistrictId] = useState<number>(0);

  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status !== 200) return;


      const result = JSON.parse(await d(response.data));
    //  console.log("response  ", result)
      const { tehsilId: apiTehsilId } = result;

      const { districtId } = result;

      setTehsilId(Number(apiTehsilId));
    } catch (error) {
      console.error("Failed to fetch User:", error);
    }
  };

  const fetchLockedVillages = async () => {
    try {
      const param = { tehsilId };

      const response = await axiosPrivate.post(
        "/api/v1/get-locked-villages",
        await e(param)
      );

      if (response?.status !== 200) return;

      const result = JSON.parse(await d(response.data));
      setLockedVillages(result)

      const lockedResponse = await axiosPrivate.post(
        "/api/v1/is-all-village-locked-in-tehsil",
        await e(param)
      );

      if (lockedResponse?.status !== 200) return;
      setIsAllVillageLocked(JSON.parse(await d(lockedResponse.data)))

      const tehResponse = await axiosPrivate.post(
        "/api/v1/get-tehsil-by-tehsil-id",
        await e(param)
      );


      const tehLocked = JSON.parse(await d(tehResponse.data)).locked;
      setIsTehsilLocked(tehLocked);

      // const param2 = {
      //   districtId:
      // };
      // const distResponse = await axiosPrivate.post(
      //   "/api/v1/get-district-by-district-id",
      //   await e(param)
      // );


      // const distLocked = JSON.parse(await d(distResponse.data)).locked;
      // setIsDistrictLocked(distLocked);

      //  console.log("allVii ",JSON.parse(await d(lockedResponse.data))," tehLock ",tehLocked)
    } catch (error) {
      console.error("Failed:", error);
    }
  };



  const handleLockTehsil = async (status: string, level: string, isLocked: boolean) => {

    try {
      const payload = {
        villageId: "NA",
        tehsilId: tehsilId,
        districtId: "NA",
        status: status,
        level: level,
        isLocked: isLocked
        //newStatus: "JAMABANDI_REOPENED",
      };

      //  console.log("payload ", payload)
      const response = await axiosPrivate.post("/api/v1/lock-entity", await e(payload));

      // console.log(response)
      if (response?.status == 200) {
        const msg = JSON.parse(await d(response.data)).message;
        toast.success(msg);
        setTimeout(() => {
          window.location.reload();
        }, 1000)

      }

    } catch (error) {
      console.error("Enable Editing failed", error);
      alert("Failed to enable editing. Please try again.");
    }
  };

  useEffect(() => {
    fetchLoggedInUser();
  }, []);

  useEffect(() => {
    if (tehsilId !== 0) {
      fetchLockedVillages();
    }
  }, [tehsilId]);



  return (
    <section>
      <InnerHeader />
      {/* Table */}
      <div className="-mx-4 flex-1 overflow-auto px-4 py-1">

        <DataTable
          columns={lockedVillageColumns}
          data={lockedVillages}
          pageCount={Math.ceil(total / pageSize)}
          totalRows={total}
          isLoading={false}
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
      {isAllVillageLocked && !isTehsilLocked &&
        <div className="flex justify-center">
          <Button type="button" variant="destructive" onClick={() => handleLockTehsil("LOCKED", "TEHSIL", true)}>
            Lock Tehsil
          </Button>
        </div>
      }
    </section>
  );
};

export default VillageLockData;