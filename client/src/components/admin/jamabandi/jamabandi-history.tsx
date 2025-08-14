import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import type { ColumnDef, ColumnFiltersState, SortingState } from "@tanstack/react-table";
import { useState, useEffect } from "react";
import type { Jamabandi } from "./columns";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { DataTable } from "./data-table";


type JamabandiHistoryProps = {
    khasraId: string;
    jamabandiColumns: ColumnDef<Jamabandi>[];
};

function JamabandiHistory(data: JamabandiHistoryProps) {

  //  console.log('his ', data.khasraId);

    interface ServerData<T> {
        data: T[];
        total: number;
        filteredTotal: number;
    }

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


        getJamabandi({ pageIndex, pageSize, sorting, filters, globalFilter })
            .then((res) => {
                setJamabandis(res.data);
                setTotal(res.total);
            })

    }, [pageIndex, pageSize, sorting, filters, globalFilter]);



    async function getJamabandi({
        pageIndex,
        pageSize,
        sorting,
        filters,
        globalFilter,
    }: {
        pageIndex: number;
        pageSize: number;
        sorting: SortingState;
        filters: ColumnFiltersState;
        globalFilter: string;
    }): Promise<ServerData<Jamabandi>> {
        const params = {
            page: pageIndex,
            size: pageSize,
            sortField: sorting[0]?.id || "id",
            sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
            search: globalFilter || "",
            khasraId: data.khasraId,
            draw: 1,
        };


        const res = await axiosPrivate.post(`/api/v1/get-jamabandi-by-khasra`, await e(params));
        const parsed = JSON.parse(await d(res.data))
        console.log('paresed-data ', parsed)
        return {
            data: parsed.data,
            total: parsed.recordsTotal,
            filteredTotal: parsed.recordsFiltered,
        };
    };
    const [open, setOpen] = useState(true)
  
    return (
        <div>
            {/* Dialog box */}
            <Dialog open={open} onOpenChange={setOpen}>
                <DialogContent className="sm:max-w-[90vw]">
                    <DialogHeader>
                        <DialogTitle>Record Details</DialogTitle>
                        <DialogDescription>
                            Jamabandi History
                        </DialogDescription>
                    </DialogHeader>
                    <div className="-mx-4 flex-1 overflow-auto px-4 py-1 lg:flex-row lg:space-y-0 lg:space-x-12">
                        {/* {selectedVillage && <ServerSideDataTable fetchData={fetchJamabandi} testFilter={selectedData} />} */}

                        <DataTable
                            columns={data.jamabandiColumns}
                            data={jamabandis}
                            pageCount={Math.ceil(total / pageSize)}
                            totalRows={total}
                            state={{ sorting, columnFilters: filters, globalFilter }}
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

                    </div>
                </DialogContent>
            </Dialog>


        </div>
    );
}

export default JamabandiHistory;