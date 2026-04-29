import { axiosPrivate } from "@/axios/axios";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { d, e } from "@/components/utils/crypto";
import { useEffect, useState } from "react";
import { DataTable } from "./data-table";
import { lockedVillageColumns, type LockedVillages } from "./columns";
import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";

const MamabandiLocking = () => {
  const [tehsilId, setTehsilId] = useState<number>(0);
    const [lockedVillages, setLockedVillages] = useState<LockedVillages[]>([]);
    const [total, setTotal] = useState(0);
    const [pageIndex, setPageIndex] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [sorting, setSorting] = useState<SortingState>([]);
    const [filters, setFilters] = useState<ColumnFiltersState>([]);
    const [globalFilter, setGlobalFilter] = useState("");
  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status !== 200) return;

      const result = JSON.parse(await d(response.data));

      const { tehsilId: apiTehsilId } = result;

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
        
    } catch (error) {
      console.error("Failed:", error);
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
    </section>
  );
};

export default MamabandiLocking;