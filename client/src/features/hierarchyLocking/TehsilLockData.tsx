import { axiosPrivate } from '@/axios/axios';
import { InnerHeader } from '@/components/layout/structure/InnerHeader';
import { d, e } from '@/components/utils/crypto';
import type { ColumnFiltersState, SortingState } from '@tanstack/react-table';
import { useEffect, useState } from 'react'
import { DataTable } from '../jamabandi/data-table';
import { lockedTehsilsColumns, type LockedTesils } from '../jamabandi/columns';

const TehsilLockData = () => {
  const [districtId, setDistrictId] = useState<number>(0);
  const [lockedTehsils, setLockedTehsils] = useState<LockedTesils[]>([]);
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
 
       const { districtId: apiDistrictId } = result;
 
       setDistrictId(Number(apiDistrictId));
     } catch (error) {
       console.error("Failed to fetch User:", error);
     }
   };
 
   const fetchLockedVillages = async () => {
     try {
       const param = { district:districtId };
 
       const response = await axiosPrivate.post(
         "/api/v1/get-tehsil-by-district",
         await e(param)
       );
 
       if (response?.status !== 200) return;
 
       const result = JSON.parse(await d(response.data));
      //  console.log("result ",result)
      setLockedTehsils(result)
 
     } catch (error) {
       console.error("Failed:", error);
     }
   };
 
   useEffect(() => {
     fetchLoggedInUser();
   }, []);
 
   useEffect(() => {
     if (districtId !== 0) {
       fetchLockedVillages();
     }
   }, [districtId]);
 
   return (
     <section>
       <InnerHeader />
       {/* Table */}
       <div className="-mx-4 flex-1 overflow-auto px-4 py-1">
 
         <DataTable
           columns={lockedTehsilsColumns}
           data={lockedTehsils}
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
}

export default TehsilLockData;