// 🔹 Separate component for Actions Cell

import { axiosPrivate } from "@/axios/axios";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu";
import { d, e } from "@/components/utils/crypto";
import type { AuthType } from "@/context/AuthProvider";
import useAuth from "@/hooks/useAuth";
import { MoreHorizontal } from "lucide-react";
import { useEffect, useState } from "react";
import JamabandiHistory from "./jamabandi-history";
import { DataTableColumnHeader } from "./data-table-column-header";
import type { ColumnDef } from "@tanstack/react-table";
import type { Jamabandi } from "./columns";
import { Textarea } from "@/components/ui/textarea";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";


export interface JamabandiResponse {
    mutation: {
        mut_type_u: string;
        mut_id: string;
    };

    khasra: {
        khewat_id: string;
        kh_khata_id: string;
        area_marla: number;
        khasra_no: string;
        khasra_id: string;
        area_kanal: number;
    };

    khata: {
        kh_khata_id: string;
        khata_no: string;
        kast_str: string;
    };

    mutationDetail: {
        mut_type: string;
        mut_no: string;
        mutdtl_id: string;
    }[];

    soilType: {
        soil_name_u: string;
        soil_id: string;
    };

    khewat: {
        khewat_no: string;
        khewat_id: string;
        owner_str: string;
    };

    remark: string;
    status: string;
    action: string
}


type SoilTypes = {
    soilId: number;
    irrigable: number;
    isCultivable: string;
    soilNameE: string;
    soilNameH: string;
    soilNameU: string;
};

type MutationTypes = {
    mut_id: number;
    mut_type_u: string;
};



const JamabandiActions: React.FC<{ record: any }> = ({ record }) => {
    const [open, setOpen] = useState(false);
    // const [formData, setFormData] = useState({
    //     ...record,
    //     remark: "",
    //     action: "",
    // });
    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];
    const isTehsildar = roles.includes("ROLE_TEHSILDAR");

    const [historyId, setHistoryId] = useState<string | null>(null);
    const [isEditable, setIsEditable] = useState(false);
    const [isButtonDisabled, setIsButtonDisabled] = useState(false);
    const [errors, setErrors] = useState<{ [key: string]: string }>({});
    const [formData1, setFormData1] = useState<JamabandiResponse | null>(null);
    const [selectedSoilType, setSelectedSoilType] = useState<string>("");
    const [soilType, setSoilType] = useState<SoilTypes[]>([]); // list from API
    const [mutType, setMutType] = useState<MutationTypes[]>([]);
     const [selectedMutationType, setSelectedMutationType] = useState<string>("");

    const fetchDetail = async () => {
        try {
            const param = { khasraId: record.id };
            const response = await axiosPrivate.post("/api/v1/get-jamabandi-by-khasra", await e(param));

            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                setFormData1(result);

                // ✅ preselect soil type from detail
                const soilId = result.soilType.soil_id?.toString() || "";
                const mutId = result.mutation.mut_id?.toString() || "";
                setSelectedSoilType(soilId);
                setSelectedMutationType(mutId);

            }
        } catch (error) {
            console.error("Failed: ", error);
        }
    };

    const fetchSoilType = async () => {
        try {
            const response = await axiosPrivate.post("/api/v1/get-soil-type");

            if (response?.status === 200) {
                const result: SoilTypes[] = JSON.parse(await d(response.data));
                setSoilType(result);

              //  console.log("Soil types: ", result);
            }
        } catch (error) {
            console.error("Failed: ", error);
        }
    };

    const fetchMutationType = async () => {
        try {
            const response = await axiosPrivate.post("/api/v1/get-mutation-type");

            if (response?.status === 200) {
                const result: MutationTypes[] = JSON.parse(await d(response.data));
                setMutType(result);

              //  console.log("Mutation types: ",result);
            }
        } catch (error) {
            console.error("Failed: ", error);
        }
    };


    // Handlers (same as your code, but scoped properly)
    const handleOpen = (value: string) => {
        if (value === "Details") {
          //  console.log("sss  ",mutType)
            // setFormData1({ ...formData1, remark: "", action: "" });
            fetchDetail();
            fetchSoilType();
            fetchMutationType();
            setOpen(true);
            setIsEditable(false);
            setIsButtonDisabled(false);
            setHistoryId(null);
        } else {
            setHistoryId(record.id);
        }
    };

    // const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    //     const { name, value } = e.target;
    //     setFormData1((prev: any) => ({ ...prev, [name]: value }));
    // };

    const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;

        setFormData1((prev: any) => {
            if (!prev) return prev;

            const keys = name.split("."); // e.g. "khewat.khewat_no"
            const updated = { ...prev };

            let obj: any = updated;
            for (let i = 0; i < keys.length - 1; i++) {
                obj[keys[i]] = { ...obj[keys[i]] }; // clone each level
                obj = obj[keys[i]];
            }
            obj[keys[keys.length - 1]] = value;


            return updated;
        });
    };


    const handleEditClick = () => {
        setIsEditable(true);
        setIsButtonDisabled(true);
    };

    const validateForm = () => {
        let newErrors: { [key: string]: string } = {};
        const kanalValue = Number(formData1?.khasra.area_kanal);
        const marlaValue = Number(formData1?.khasra.area_marla);

        if (!formData1?.khewat.khewat_no?.trim()) newErrors.khewat_no = "Khewat No is required";
        if (!formData1?.khasra.khasra_no?.trim()) newErrors.khasra_no = "Khasra No is required";
        if (!formData1?.khata.khata_no?.trim()) newErrors.khata_no = "Khata No is required";
        if (!formData1?.mutationDetail || formData1?.mutationDetail.length === 0) {
            newErrors.mutationDetail = "At least one mutation number is required";
        } else {
            formData1?.mutationDetail.forEach((detail, index) => {
                if (!detail.mut_no?.trim()) {
                    newErrors[`mutationDetail_${index}`] = `Mutation No ${index + 1} is required`;
                }
            });
        }
        if (!formData1?.mutation.mut_type_u?.trim()) newErrors.mutation_type_list = "Mutation Type List is required";
        if (!formData1?.soilType.soil_name_u?.trim()) newErrors.qism_zameen = "Qism Zameen is required";
        if (!formData1?.khewat.owner_str?.trim()) newErrors.owner_str = "Owner is required";
        if (!formData1?.khata.kast_str?.trim()) newErrors.kast_str = "Cultivator is required";
        if (!formData1?.remark?.trim()) newErrors.remark = "Remark is required";
        if (!formData1?.khasra.area_kanal || isNaN(kanalValue) || kanalValue < 0) newErrors.area_kanal = "Area (Kanal) must be positive";
        if (!formData1?.khasra.area_marla || isNaN(marlaValue) || marlaValue < 0) newErrors.area_marla = "Area (Marla) must be positive";

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const updateJamabandi = async (updatedData: typeof formData1) => {
        try {
            const param = { jamabandi: updatedData };
            const response = await axiosPrivate.post("/api/v1/update-jamabandi", await e(param));
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                alert(result?.message);
                // window.location.reload();
            }
        } catch (error) {
            console.error("Failed: ", error);
        }
    };

    const handleSave = (action: string) => {
        if (action === "Updated" && !validateForm()) {
            alert("Please fix the errors before saving.");
            return;
        }
        setFormData1((prev: any) => ({ ...prev, action }));
        console.log(formData1)
        // updateJamabandi({ ...formData1, action });
          updateJamabandi(formData1);
    };

    return (
        <>
            {/* Actions Menu */}
            {!record.isSummary && (
                <DropdownMenu>
                    <DropdownMenuTrigger asChild>
                        <Button variant="ghost" className="h-8 w-8 p-0">
                            <span className="sr-only">Open menu</span>
                            <MoreHorizontal className="h-4 w-4" />
                        </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                        {record.status !== "Approved" &&
                            record.status !== "Rejected" &&
                            isTehsildar && (
                                <DropdownMenuItem onClick={() => handleOpen("Details")}>
                                    View Detail
                                </DropdownMenuItem>
                            )}
                        <DropdownMenuItem onClick={() => handleOpen("History")}>
                            History
                        </DropdownMenuItem>
                    </DropdownMenuContent>
                </DropdownMenu>
            )}

            {/* Details Dialog */}
            <Dialog open={open} onOpenChange={setOpen}>
                <DialogContent className="sm:max-w-[90vw]">
                    <DialogHeader>
                        <DialogTitle>Record Details</DialogTitle>
                        <DialogDescription>Khasra ID: {record.id}</DialogDescription>
                    </DialogHeader>
                    <form className="space-y-4">
                        <div className="grid grid-cols-2 gap-4">
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Khewat No
                                </label>
                                <Input
                                    name="khewat.khewat_no"
                                    value={formData1?.khewat.khewat_no}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.khewat_no && (
                                    <p className="text-red-500 text-xs">
                                        {errors.khewat_no}
                                    </p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Khasra No
                                </label>
                                <Input
                                    name="khasra.khasra_no"
                                    value={formData1?.khasra.khasra_no}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.khasra_no && (
                                    <p className="text-red-500 text-xs">
                                        {errors.khasra_no}
                                    </p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Khata No
                                </label>
                                <Input
                                    name="khata.khata_no"
                                    value={formData1?.khata.khata_no}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.khata_no && (
                                    <p className="text-red-500 text-xs">
                                        {errors.khata_no}
                                    </p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Area (Kanal)
                                </label>
                                <Input
                                    name="khasra.area_kanal"
                                    value={formData1?.khasra.area_kanal}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.area_kanal && (
                                    <p className="text-red-500 text-xs">
                                        {errors.area_kanal}
                                    </p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Area (Marla)
                                </label>
                                <Input
                                    name="khasra.area_marla"
                                    value={formData1?.khasra.area_marla}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.area_marla && (
                                    <p className="text-red-500 text-xs">
                                        {errors.area_marla}
                                    </p>
                                )}
                            </div>

                            {formData1?.mutationDetail && formData1.mutationDetail.length > 0 && <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Mutation No List
                                </label>

                                {formData1?.mutationDetail.map((detail, index) => (
                                    <Input
                                        key={detail.mutdtl_id}
                                        name={`mutationDetail[${index}].mut_no`}
                                        value={detail.mut_no}
                                        onChange={(e) => {
                                            const newList = [...formData1.mutationDetail];
                                            newList[index] = { ...newList[index], mut_no: e.target.value };
                                            setFormData1({ ...formData1, mutationDetail: newList });
                                        }}
                                        disabled={!isEditable}
                                        className="mb-2"
                                    />
                                ))}

                                {errors.mutationDetail && (
                                    <p className="text-red-500 text-xs">{errors.mutationDetail}</p>
                                )}
                            </div>

                            }

                            {formData1?.mutation?.mut_type_u?.trim() && (
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Mutation Type List
                                    </label>
                                    {/* <Input
                                        name="mutation.mut_type_u"
                                        value={formData1.mutation.mut_type_u}
                                        onChange={handleChange}
                                        disabled={!isEditable}
                                    /> */}

                                      <Select
                                    value={selectedMutationType}
                                    onValueChange={(value) => {
                                        setSelectedMutationType(value);

                                        // find full object from list
                                        const selectedMutation = mutType.find((mut) => mut.mut_id.toString() === value);

                                        if (selectedMutation) {
                                            setFormData1((prev) =>
                                                prev
                                                    ? {
                                                        ...prev,
                                                        mutation: {
                                                            mut_id: selectedMutation.mut_id.toString(),
                                                            mut_type_u: selectedMutation.mut_type_u,
                                                        },
                                                    }
                                                    : prev
                                            );
                                        }
                                    }}
                                    disabled={!isEditable}
                                >
                                    <SelectTrigger className="w-full sm:w-48">
                                        <SelectValue placeholder="Select Mutation Type" />
                                    </SelectTrigger>
                                    <SelectContent>
                                        {mutType.map((mut) => (
                                            <SelectItem key={mut.mut_id} value={mut.mut_id.toString()}>
                                                {mut.mut_type_u}
                                            </SelectItem>
                                        ))}
                                    </SelectContent>
                                </Select>
                                    {errors.mutation_type_list && (
                                        <p className="text-red-500 text-xs">{errors.mutation_type_list}</p>
                                    )}
                                </div>
                            )}


                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Qism Zameen
                                </label>
                                {/* <Input
                                    name="soilType.soil_name_u"
                                    value={formData1?.soilType.soil_name_u}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                /> */}

                                <Select
                                    value={selectedSoilType}
                                    onValueChange={(value) => {
                                        setSelectedSoilType(value);

                                        // find full object from list
                                        const selectedSoil = soilType.find((soil) => soil.soilId.toString() === value);

                                        if (selectedSoil) {
                                            setFormData1((prev) =>
                                                prev
                                                    ? {
                                                        ...prev,
                                                        soilType: {
                                                            soil_id: selectedSoil.soilId.toString(),
                                                            soil_name_u: selectedSoil.soilNameU,
                                                        },
                                                    }
                                                    : prev
                                            );
                                        }
                                    }}
                                    disabled={!isEditable}
                                >
                                    <SelectTrigger className="w-full sm:w-48">
                                        <SelectValue placeholder="Select Soil Type" />
                                    </SelectTrigger>
                                    <SelectContent>
                                        {soilType.map((soil) => (
                                            <SelectItem key={soil.soilId} value={soil.soilId.toString()}>
                                                {soil.soilNameU}
                                            </SelectItem>
                                        ))}
                                    </SelectContent>
                                </Select>


                                {errors.qism_zameen && (
                                    <p className="text-red-500 text-xs">
                                        {errors.qism_zameen}
                                    </p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Owner
                                </label>
                                <Input
                                    name="khewat.owner_str"
                                    value={formData1?.khewat.owner_str}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.owner_str && (
                                    <p className="text-red-500 text-xs">
                                        {errors.owner_str}
                                    </p>
                                )}
                            </div>

                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Cultivator
                                </label>
                                <Input
                                    name="khata.kast_str"
                                    value={formData1?.khata.kast_str}
                                    onChange={handleChange}
                                    disabled={!isEditable}
                                />
                                {errors.kast_str && (
                                    <p className="text-red-500 text-xs">
                                        {errors.kast_str}
                                    </p>
                                )}
                            </div>
                        </div>

                        <Textarea
                            name="remark"
                            value={formData1?.remark || ""}
                            onChange={handleChange}
                            placeholder="Enter additional notes..."
                        />
                        {errors.remark && (
                            <p className="text-red-500 text-xs">
                                {errors.remark}
                            </p>
                        )}

                        <div className="flex justify-end gap-2 pt-4">
                            <Button
                                type="button"
                                variant="outline"
                                disabled={isButtonDisabled}
                                onClick={() => handleSave("Approved")}
                            >
                                Approve
                            </Button>
                            <Button
                                type="button"
                                variant="outline"
                                disabled={isButtonDisabled}
                                onClick={() => handleSave("Rejected")}
                            >
                                Reject
                            </Button>
                            {/* <Button type="button" onClick={handleEditClick}>Edit</Button> */}

                            {(formData1?.status == "" ||
                                formData1?.status == null) && (
                                    <Button
                                        type="button"
                                        onClick={
                                            isEditable
                                                ? () => handleSave("Updated")
                                                : handleEditClick
                                        }
                                    >
                                        {isEditable ? "Save" : "Edit"}
                                    </Button>
                                )}
                        </div>
                    </form>
                </DialogContent>
            </Dialog>

            {/* History Dialog */}
            <Dialog open={!!historyId} onOpenChange={() => setHistoryId(null)}>
                <DialogContent className="sm:max-w-[90vw] max-h-[90vh] flex flex-col">
                    <DialogHeader>
                        <DialogTitle>Record History</DialogTitle>
                        <DialogDescription>Jamabandi History</DialogDescription>
                    </DialogHeader>
                    <JamabandiHistory
                        khasraId={historyId!}
                        jamabandiColumns={jamabandiHistoryColumns}
                    />
                </DialogContent>
            </Dialog>
        </>
    );
};

const jamabandiHistoryColumns: ColumnDef<Jamabandi>[] = [
    {
        accessorKey: "sno",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="S.No." />
        ),
        cell: ({ row, table }) => {
            const pageIndex = table.getState().pagination.pageIndex; // current page
            const pageSize = table.getState().pagination.pageSize;
            return row.index + 1 + pageIndex * pageSize;
        },
        // enableSorting: false, // disable sorting for serial number
        // enableColumnFilter: false,
    },

    {
        accessorKey: "id",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="ID" />
        ),
    },

    {
        accessorKey: "mutation_type_list",
        header: "Mutation Type",
    },

    {
        accessorKey: "mutation_no_list",
        header: "Mutation Number",
    },

    {
        accessorKey: "qism_zameen",
        header: "Qism Zameen",
    },

    {
        accessorKey: "area_marla",
        header: "Area(Marla)",
    },

    {
        accessorKey: "area_kanal",
        header: "Area(Kanal)",
    },

    {
        accessorKey: "khasra_no",
        header: "Khasra No",
    },
    {
        accessorKey: "kast_str",
        header: "Cultivator Name",
    },
    {
        accessorKey: "owner_str",
        header: "Owner Name",
    },
    {
        accessorKey: "khata_no",
        header: "Khata No.",
    },
    {
        accessorKey: "khewat_no",
        header: "Khewat No.",
    },

    {
        accessorKey: "name",
        header: "Updated By.",
    },
    {
        accessorKey: "updatedDate",
        header: "Updated On",
    },
    {
        accessorKey: "remark",
        header: "Remark",
    },

    {
        accessorKey: "status",
        header: "Status",
    },
];


export default JamabandiActions;