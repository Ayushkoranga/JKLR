import { Cross2Icon } from '@radix-ui/react-icons'
import { IconFileSpreadsheet, IconFileTypePdf } from '@tabler/icons-react'
import { type Table } from '@tanstack/react-table'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { DataTableViewOptions } from '../data-table-view-options'
import { getAssignableRoles, userTypes } from '../../data/data'
import { DataTableFacetedFilter } from '../data-table-faceted-filter'
import { useEffect, useState } from 'react'
import { axiosPrivate } from '@/axios/axios'
import { d, e } from '@/components/utils/crypto'
import useAuth from '@/hooks/useAuth'
import type { AuthType } from '@/context/AuthProvider'

interface DataTableToolbarProps<TData> {
    table: Table<TData>
    onExportExcel?: () => void
    onExportPDF?: () => void
}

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




export function GenerticDataTableToolbar<TData>({
    table,
    onExportExcel,
    onExportPDF,
}: DataTableToolbarProps<TData>) {
    const isFiltered =
        table.getState().columnFilters.length > 0 ||
        !!table.getState().globalFilter

    // const districtCol = table.getColumn('district');
    // const tehsilCol = table.getColumn('tehsil');
    // const villageCol = table.getColumn('village');

    // const [districts, setDistricts] = useState<District[]>([]); // list from API
    // const [selectedDistrict, setSelectedDistrict] = useState<string>(""); // chosen district

    // const [tehsils, setTehsils] = useState<Tehsil[]>([]);
    // const [selectedTehsils, setSelectedTehsils] = useState<string>(""); // chosen tehsil

    // const [villages, setVillages] = useState<village[]>([]);
    // const [selectedVillage, setSelectedVillages] = useState<string>(""); // chosen village 

    // const fetchDistricts = async () => {
    //     try {
    //         const response = await axiosPrivate.post("/api/v1/get-districts");
    //         if (response?.status === 200) {
    //             const result = JSON.parse(await d(response.data));
    //             //   console.log(result)
    //             setDistricts(result); // assuming response.data is an array
    //         }
    //     } catch (error) {
    //         console.error("Failed to fetch districts:", error);
    //     }
    // };

    // // Update fetch functions to return data
    // const fetchTehsil = async (districtId: string): Promise<Tehsil[]> => {
    //     try {
    //         const param = { district: districtId };
    //         const response = await axiosPrivate.post("/api/v1/get-tehsil-by-district", await e(param));
    //         if (response?.status === 200) {
    //             return JSON.parse(await d(response.data));
    //         }
    //     } catch (err) {
    //         console.error("Failed to fetch Tehsil:", err);
    //     }
    //     return [];
    // };

    // const fetchVillages = async (tehsilId: string): Promise<village[]> => {
    //     try {
    //         const param = { tehsil: tehsilId };
    //         const response = await axiosPrivate.post("/api/v1/get-village-by-tehsil", await e(param));
    //         if (response?.status === 200) {
    //             return JSON.parse(await d(response.data));
    //         }
    //     } catch (err) {
    //         console.error("Failed to fetch Village:", err);
    //     }
    //     return [];
    // };

    // useEffect(() => {
    //     fetchDistricts();
    // }, []);

    // useEffect(() => {
    //     const districtId = districtCol?.getFilterValue() as string | null;
    //     if (districtId) {
    //         fetchTehsil(districtId).then((res) => {
    //             setTehsils(res);
    //             tehsilCol?.setFilterValue(null); // reset tehsil safely
    //             villageCol?.setFilterValue(null);
    //             setVillages([]);
    //         });
    //     } else {
    //         setTehsils([]);
    //         tehsilCol?.setFilterValue(null);
    //         setVillages([]);
    //         villageCol?.setFilterValue(null);
    //     }
    // }, [districtCol?.getFilterValue()]);

    // useEffect(() => {
    //     const tehsilId = tehsilCol?.getFilterValue() as string | null;
    //     if (tehsilId) {
    //         fetchVillages(tehsilId).then((res) => {
    //             setVillages(res);
    //             villageCol?.setFilterValue(null);
    //         });
    //     } else {
    //         setVillages([]);
    //         villageCol?.setFilterValue(null);
    //     }
    // }, [tehsilCol?.getFilterValue()]);

    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];

    const filteredUserTypes = getAssignableRoles(roles);


    const roleColumn = table
        .getAllColumns()
        .find(c => c.id === 'role');

    const sanitizeSearch = (value: string) => value.replace(/[^a-zA-Z0-9\s]/g, "");



    return (
        <>
            <div className="flex items-center justify-between">
                {/* LEFT SIDE */}
                <div className="flex flex-1 flex-col-reverse items-start gap-y-2 sm:flex-row sm:items-center sm:space-x-2">
                    <Input
                        placeholder="Search..."
                        value={(table.getState().globalFilter as string) ?? ''}
                        onChange={(e) => {
                            const cleaned = sanitizeSearch(e.target.value);
                            table.setGlobalFilter(cleaned);
                        }}
                        className="h-8 w-[150px] lg:w-[250px]"
                    />

                    <div className="flex gap-x-2">
                        {roleColumn && (
                            <DataTableFacetedFilter
                                column={roleColumn}
                                title="Role"
                                options={filteredUserTypes.map((t) => ({ ...t }))}
                            />
                        )}
                    </div>

                    {/* <div className="flex gap-x-2">
                        {districtCol && (
                            <DataTableFacetedFilter
                                column={districtCol}
                                title="District"
                                options={districts.map(d => ({ value: d.distId.toString(), label: d.distNameE }))}
                            />
                        )}

                        {tehsilCol && (
                            <DataTableFacetedFilter
                                column={tehsilCol}
                                title="Tehsil"
                                options={tehsils.map(t => ({ value: t.tehId.toString(), label: t.tehNameE }))}
                            />
                        )}

                        {villageCol && (
                            <DataTableFacetedFilter
                                column={villageCol}
                                title="Village"
                                options={villages.map(v => ({ value: v.villId.toString(), label: v.villNameE }))}
                            />
                        )}
                    </div> */}



                    {isFiltered && (
                        <Button
                            variant="ghost"
                            onClick={() => {
                                table.resetColumnFilters()
                                table.setGlobalFilter('')
                            }}
                            className="h-8 px-2 lg:px-3"
                        >
                            Reset
                            <Cross2Icon className="ml-2 h-4 w-4" />
                        </Button>
                    )}
                </div>



                {/* RIGHT SIDE */}
                <div className="flex items-center gap-2">
                    {onExportExcel && (
                        <Button variant="outline" size="sm" onClick={onExportExcel}>
                            <IconFileSpreadsheet size={16} className="mr-1" />
                            Excel
                        </Button>
                    )}

                    {onExportPDF && (
                        <Button variant="outline" size="sm" onClick={onExportPDF}>
                            <IconFileTypePdf size={16} className="mr-1" />
                            PDF
                        </Button>
                    )}

                    <DataTableViewOptions table={table} />
                </div>
            </div>


        </>


    )
}
