import { axiosPrivate } from '@/axios/axios';
import { InnerHeader } from '@/components/layout/structure/InnerHeader';
import { d, e } from '@/components/utils/crypto';
import type { ColumnFiltersState, SortingState } from '@tanstack/react-table';
import { useEffect, useState } from 'react'
import { DataTable } from '../jamabandi/data-table';
import { lockedTehsilsColumns, type LockedTesils } from '../jamabandi/columns';
import { Button } from '@/components/ui/button';
import { toast } from 'sonner';

const TehsilLockData = () => {
  const [districtId, setDistrictId] = useState<number>(0);
  const [lockedTehsils, setLockedTehsils] = useState<LockedTesils[]>([]);
   const [total, setTotal] = useState(0);
   const [pageIndex, setPageIndex] = useState(0);
   const [pageSize, setPageSize] = useState(10);
   const [sorting, setSorting] = useState<SortingState>([]);
   const [filters, setFilters] = useState<ColumnFiltersState>([]);
   const [globalFilter, setGlobalFilter] = useState("");
   const [isAllTehsilsLocked,setIsAllTehsilsLocked]=useState(false);
   const[isDistrictLocked,setIsDistrictLocked]=useState(false)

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
       const param = { districtId:districtId };
 
       const response = await axiosPrivate.post(
         "/api/v1/get-All-tehsils-by-district-id",
         await e(param)
       );
 
       if (response?.status !== 200) return;
 
       const result = JSON.parse(await d(response.data));
       console.log("result ",result)
      setLockedTehsils(result)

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

     
      const distLocked=JSON.parse(await d(distResponse.data)).locked;
      setIsDistrictLocked(distLocked);
 
     } catch (error) {
       console.error("Failed:", error);
     }
   };

    const handleLockTehsil = async (status:string,level:string,isLocked:boolean) => {

    try {
      const payload = {
        villageId:"NA",
        tehsilId: "NA",
        districtId:districtId,
        status:status,
        level:level,
        isLocked:isLocked
        //newStatus: "JAMABANDI_REOPENED",
      };

      //  console.log("payload ", payload)
      const response = await axiosPrivate.post("/api/v1/lock-entity", await e(payload));

      // console.log(response)
      if (response?.status == 200) {
        const msg=JSON.parse(await d(response.data)).message;
        toast.success(msg);
        setTimeout(() => {
          window.location.reload();
        },1000)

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

        {isAllTehsilsLocked && !isDistrictLocked &&
      <div className="flex justify-center">
        <Button type="button" variant="destructive"  onClick={() => handleLockTehsil("LOCKED", "DISTRICT",true)}>
          Lock District
        </Button>
      </div>
}

  {isAllTehsilsLocked && isDistrictLocked &&
      <div className="flex justify-center">
        <Button type="button" variant="destructive"  onClick={() => handleLockTehsil("UNLOCKED", "DISTRICT",false)}>
          UnLock District
        </Button>
      </div>
}
     </section>
   );
}

export default TehsilLockData;