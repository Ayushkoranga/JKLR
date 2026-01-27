import { axiosPrivate } from "@/axios/axios";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu";
import { d, e } from "@/components/utils/crypto";
import type { AuthType } from "@/context/AuthProvider";
import useAuth from "@/hooks/useAuth";
import { MoreHorizontal } from "lucide-react";
import { useEffect, useState, useCallback } from "react";
import JamabandiHistory from "./jamabandi-history";
import type { ColumnDef } from "@tanstack/react-table";
import type { Jamabandi } from "./columns";
import { Textarea } from "@/components/ui/textarea";
import { Input } from "@/components/ui/input";
import ReactSelect from "react-select";
import { toast } from "sonner";
import { Label } from "@/components/ui/label";
import FullScreenLoader from "@/components/loader/FullScreenLoader";


// ---- Types
type SoilTypes = {
    soilId: string;
    soilNameU: string;
    soilNameE: string;
    soildtid: string;
};
type MutationTypes = {
    mut_id: number;
    mut_type_u: string;
    mut_type_e: string;
};

type MutationDetails = {
    mutdtl_id: string,
    mut_no: string
}

type Clarifications = {
    remark: string,
    name: string
}

// ---- Optimized Component
const JamabandiActions: React.FC<{ record: any }> = ({ record }) => {

    //  console.log("record ",record)

    const [open, setOpen] = useState(false);
    const [historyId, setHistoryId] = useState<string | null>(null);
    const [isEditable, setIsEditable] = useState(false);
    const [errors, setErrors] = useState<{ [key: string]: string }>({});
    const [isButtonDisabled, setIsButtonDisabled] = useState(false);


    const [soilType, setSoilType] = useState<SoilTypes[]>([]);
    const [mutType, setMutType] = useState<MutationTypes[]>([]);

    // Split states instead of deep object
    const [khewatId, setKhewatId] = useState("");
    const [khasraId, setkhasraId] = useState("");
    const [khataId, setkhataId] = useState("");

    const [mutationDetails, setMutationDetails] = useState<MutationDetails[]>([]);

    const [khewatNo, setKhewatNo] = useState("");
    const [khasraNo, setKhasraNo] = useState("");
    const [khataNo, setKhataNo] = useState("");
    const [ownerStr, setOwnerStr] = useState("");
    const [patti, setPatti] = useState("");
    const [kastStr, setKastStr] = useState("");
    const [lagganMall, setLagganMall] = useState("");
    const [lagganSiva, setLagganSiva] = useState("");
    const [remark, setRemark] = useState("");
    const [errorDescription, setErrorDescription] = useState("");
    const [jamabandiStatus, setJamabandiStatus] = useState("")
    //const [action, setAction] = useState("");

    const [selectedSoilType, setSelectedSoilType] = useState<{ soil_id: string; soil_name_u: string, soil_name_e: string; soildetid: string, area_kanal: number, area_marla: number, marabbaFoot: number }[]>([{
        soil_id: "",
        soil_name_u: "",
        soil_name_e: "",
        soildetid: "",
        area_kanal: 0,
        area_marla: 0,
        marabbaFoot: 0,
    }]);
    const [selectedMutationType, setSelectedMutationType] = useState<{ mut_no: string; mut_type: string; mutdtl_id: string; mut_type_e: string }[]>([]);
    const [isMutExist, setIsMutExist] = useState<boolean>(false);
    const [isKastStrExist, setIsKastStrExist] = useState<boolean>(false);
    const [clarification, setClarification] = useState<Clarifications[]>([]);


    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];
    const isTehsildar = roles.includes("ROLE_TEHSILDAR");
    const isPatwari = roles.includes("ROLE_PATWARI");
    const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");

    type MasterErrorType = {
        id: number;
        errorType: string;
    };

    type ErrorSelectOption = {
        value: number;
        label: string;
    };


    const [masterError, setMasterError] = useState<MasterErrorType[]>([]);
    const [selectedMasterError, setSelectedMasterError] = useState<ErrorSelectOption | null>(null);

    const masterErrorOptions: ErrorSelectOption[] = masterError.map(me => ({
        value: me.id,
        label: me.errorType,
    }));

    const [subError, setSubError] = useState<MasterErrorType[]>([]);
    const [selectedSubError, setSelectedSubError] = useState<ErrorSelectOption | null>(null);

    const subErrorOptions: ErrorSelectOption[] = subError.map(se => ({
        value: se.id,
        label: se.errorType,
    }));

    const [pendingMasterErrorId, setPendingMasterErrorId] = useState<number | null>(null);
    const [pendingSubErrorId, setPendingSubErrorId] = useState<number | null>(null);
    const [khewatRemark,setKhewatRemark] =useState("");
    const [khataRemark,setKhataRemark] =useState("");
    const [khasraRemark,setKhasraRemark] =useState("");



    // ---- API Fetchers
    const fetchDetail = useCallback(async () => {
        try {

            const param = {
                khasraId: record.id.toUpperCase(),
                //   soilTypeId: record.soil_typ_id
            }

            //  console.log("dd dd  ", param)
            const response = await axiosPrivate.post("/api/v1/get-jamabandi-by-khasra", await e({ param }));
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));

                   console.log(result)

                setKhewatNo(result.khewat.khewat_no || "");
                setKhewatId(result.khewat.khewat_id)
                setkhasraId(result.khasra.khasra_id)
                setkhataId(result.khata.kh_khata_id)
                setKhasraNo(result.khasra.khasra_no || "");
                setKhataNo(result.khata.khata_no || "");
                setLagganMall(result.khata?.laggan_mall ?? "");
                setLagganSiva(result.khata?.laggan_siva ?? "");
                setOwnerStr(result.khewat.owner_str || "");
                setPatti(result.khewat.taraf_patti_nm || "");
                setKastStr(result.khata.kast_str || "");
                setRemark(result.remark || "");
                setSelectedSoilType(result.soilType || []);
                setSelectedMutationType(result.mutationDetail || [])
                setMutationDetails(result.mutationDetail)
                setJamabandiStatus(result.khasra.status)
                setClarification(result.clarification);

                setPendingMasterErrorId(result.khasra.master_error_id ?? null);
                setPendingSubErrorId(result.khasra.sub_error_id ?? null);
                setErrorDescription(result.khasra.error_description ?? "");


                if (result.khata.kast_str && result.khata.kast_str.trim() !== "") {
                    setIsKastStrExist(true)
                }

                if (selectedMutationType) {
                    setIsMutExist(true);
                }

                setKhewatRemark(result.khewat.khewat_remark?? "");
                setKhataRemark(result.khata.khata_remarks?? "");
                setKhasraRemark(result.khasra.khasra_remark?? "");


            }
        } catch (err) {
            console.error("Failed: ", err);
        }
    }, [record.id]);

    const fetchOptions = async () => {
        try {
            const soilRes = await axiosPrivate.post("/api/v1/get-soil-type");
            const mutRes = await axiosPrivate.post("/api/v1/get-mutation-type");
            const masterError = await axiosPrivate.post("/api/v1/get-master-error-type");

            //   console.log("masterError ", JSON.parse(await d(masterError.data)))

            if (soilRes?.status === 200) setSoilType(JSON.parse(await d(soilRes.data)));
            if (mutRes?.status === 200) setMutType(JSON.parse(await d(mutRes.data)));
            if (masterError?.status === 200) setMasterError(JSON.parse(await d(masterError.data)));

        } catch (err) {
            console.error("Options fetch failed", err);
        }
    };



    const fetchSubError = async (masterErrorId: Number) => {

        try {
            const param = {
                masterErrorId: masterErrorId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-sub-error-by-master-error",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                //   console.log(result)
                setSubError(result);
                //setTehsils(result); // assuming response.data is an array
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    }


    useEffect(() => {

        // ----- resolve master error once
        if (
            pendingMasterErrorId &&
            masterError.length > 0 &&
            !selectedMasterError
        ) {
            const master = masterError.find(m => m.id === pendingMasterErrorId);
            if (!master) return;
            setSelectedMasterError({
                value: master.id,
                label: master.errorType,
            });

            fetchSubError(master.id); // called once
        }

        // ----- resolve sub error once
        if (
            pendingSubErrorId &&
            subError.length > 0 &&
            !selectedSubError
        ) {
            const sub = subError.find(s => s.id === pendingSubErrorId);
            if (!sub) return;

            setSelectedSubError({
                value: sub.id,
                label: sub.errorType,
            });
        }
    }, [
        pendingMasterErrorId,
        pendingSubErrorId,
        masterError,
        subError,
        selectedMasterError,
        selectedSubError
    ]);

    // ---- Handlers
    const handleOpen = useCallback(
        async (value: string) => {
            if (value === "Details") {
                await fetchOptions();
                await fetchDetail();
                setOpen(true);
                setIsEditable(false);
                setErrors({});
                setIsButtonDisabled(false);

            } else {
                setHistoryId(record.id);
            }
        },
        [fetchDetail, record.id]
    );

    const handleEditClick = () => {
        setIsEditable(true);
        setIsButtonDisabled(true);
    };

    const cleanText = (value: string) =>
        value.replace(/\s+/g, " ").trim();



    // "kasht ahad 1/1 hissa dar"

    const [isButtonClicked, setIsButtonClicked] = useState(false);

    const handleSave = useCallback(
        async (action: string) => {
            if (!validateForm()) {
                alert("Please fill all required fields correctly.");
                return; // Stop updating
            }
            const payload = {
                khewatId,
                khasraId,
                khataId,
                khewatNo: cleanText(khewatNo),
                khasraNo: cleanText(khasraNo),
                khataNo: cleanText(khataNo),
                ownerStr: cleanText(ownerStr),
                kastStr: cleanText(kastStr),
                remark: cleanText(remark),
                lagganMall: lagganMall,
                lagganSiva: lagganSiva,
                selectedSoilType,
                selectedMutationType,
                mutationDetails,
                action,
                patti: cleanText(patti),
                selectedMasterError: selectedMasterError?.value,
                selectedSubError: [1, 2].includes(selectedMasterError?.value || 0) ? selectedSubError?.value : 0,
                errorDescription: selectedMasterError?.value == 4 ? cleanText(errorDescription) : "",
                khewatRemark:cleanText(khewatRemark),
                khataRemark:cleanText(khataRemark),
                khasraRemark:cleanText(khasraRemark)
            };

           //   console.log("payload  ", payload)
            try {
                setIsButtonClicked(true); //disable button 
                const res = await axiosPrivate.post("/api/v1/update-jamabandi", await e({ jamabandi: payload }));

                if (res?.status === 200) {
                    const result = JSON.parse(await d(res.data));
                    if (result?.statusCode === "1") {
                        toast.success(result?.message);
                        setOpen(false)
                    } else {
                        toast.error(result?.message);
                    }
                }
            } catch (error: any) {
                console.error("Upload failed", error);
                // Check if error is due to status code 429
                if (error?.response && error?.response?.status === 429) {
                    toast.error(error?.response?.data);
                } else {
                    toast.error("Upload failed", {
                        description: "Something went wrong.",
                    });
                }
            }
        },
        [khewatId, khasraId, khataId, khewatNo, khasraNo, khataNo, ownerStr, kastStr, remark,lagganMall,lagganSiva, selectedSoilType, selectedMutationType, mutationDetails, errorDescription, selectedMasterError, selectedSubError]
    );


    // const handleMutationChange = (index: number, field: string, value: string) => {
    //     console.log("value  ",value)
    //     setMutationDetails((prev) => {
    //         const updated = [...prev];
    //         updated[index] = { ...updated[index], [field]: value };
    //         return updated;
    //     });
    // };

    const validateText = (value: string) => {
        // English, Urdu (Arabic range), numbers, spaces, common punctuation + slash
        return /^[\u0600-\u06FFa-zA-Z0-9\s.,،!?()'"\-\/]*$/.test(value);
    };

    // Allow only numbers
    const validateNumber = (value: string) => {
        return /^[0-9]*\.?[0-9]*$/.test(value);
    };

    // Allow only numbers , \ and character
    const validateNumberAndSpecialCharacter = (value: string) => {
        return /^[\u0600-\u06FFa-zA-Z0-9\s\/]*$/.test(value);
    };

    // Allow only numbers and \ 
    const validateNumberAndSlash = (value: string) => {
        return /^[\u0600-\u06FF0-9\s\/]*$/.test(value);
    };


    const isEmpty = (value: string) => value.trim() === "";

    const validateForm = () => {
        let valid = true;
        const newErrors: { [key: string]: string } = {};

        // Khewat No
        if (!khewatNo.trim()) {
            newErrors.khewatNo = "Khewat No is required";
            valid = false;
        }

        // Khasra No
        if (!khasraNo.trim()) {
            newErrors.khasraNo = "Khasra No is required";
            valid = false;
        }

        // Khata No
        if (!khataNo.trim()) {
            newErrors.khataNo = "Khata No is required";
            valid = false;
        }

        // Owner & Cultivator
        if (!ownerStr.trim()) {
            newErrors.ownerStr = "Owner is required";
            valid = false;
        }


        if (isKastStrExist) {
            if (!kastStr.trim()) {
                newErrors.kastStr = "Cultivator is required";
                valid = false;
            }
        }

        // if (isMutExist) {
        //     // Mutation Details
        //     mutationDetails.forEach((item, index) => {
        //         if (!item.mut_no.trim()) {
        //             newErrors[`mutation_${index}`] = "Mutation No is required";
        //             valid = false;
        //         }
        //     });

        //     // Mutation Type
        //     if (!selectedMutationType) {
        //         newErrors.selectedMutationType = "Select Mutation Type";
        //         valid = false;
        //     }
        // }
        if (!selectedSoilType) {
            newErrors.selectedSoilType = "Select Soil Type";
            valid = false;
        }

        // if (!lagganSiva) {
        //     newErrors.remark = "Add Laggan Siva";
        //     valid = false;
        // }

        // if (!lagganMall) {
        //     newErrors.remark = "Add Laggan Mall";
        //     valid = false;
        // }
        
        if (!remark) {
            newErrors.remark = "Add Remark";
            valid = false;
        }

        // selectedMutationType.forEach((item, index) => {
        //     if (item.mut_type && !item.mut_no?.trim()) {
        //         // const mutNo=item.mut_no;
        //         newErrors.selectedMutationType =
        //             "Selected Mutation No is required";
        //         valid = false;
        //     }
        // });


        if (isPatwari) {
            if (!selectedMasterError) {
                newErrors.selectedMasterError = "Selecte Error Type";
                valid = false;
            }

            if (!selectedSubError && [1, 2].includes(selectedMasterError?.value || 0)) {
                newErrors.selectedMasterError = "Selecte Sub Error Type";
                valid = false;
            }

            if (!errorDescription && selectedMasterError?.value == 4) {

                //  console.log("errorDescription  ",errorDescription)
                newErrors.errorDescription = "Add Error Description";
                valid = false;
            }
        }


        setErrors(newErrors);
        return valid;
    };



    return (
        <>
            {!record.isSummary && (
                <DropdownMenu>
                    <DropdownMenuTrigger asChild>
                        <Button variant="ghost" className="h-8 w-8 p-0"><MoreHorizontal className="h-4 w-4" /></Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                        {(
                            (isPatwari && ["JAMABANDI_CLARIFICATION_REQUIRED", "JAMABANDI_SUBMITTED", "JAMABANDI_REJECTED", "JAMABANDI_REOPENED"].includes(record.status)) ||
                            (isNaibTehsildar && ["JAMABANDI_EDITED", "JAMABANDI_RESUBMITTED", "JAMABANDI_UNDER_VERIFICATION"].includes(record.status)) ||
                            (isTehsildar && ["JAMABANDI_VERIFIED"].includes(record.status))
                            // ) && (
                        ) && record.khewat_status !== "MUTATION_UNDER_PROCESS" && (
                                <DropdownMenuItem onClick={() => handleOpen("Details")}>
                                    View Detail/Edit
                                </DropdownMenuItem>
                            )}

                        <DropdownMenuItem onClick={() => handleOpen("History")}>History</DropdownMenuItem>
                    </DropdownMenuContent>
                </DropdownMenu>
            )}

            {/* Details Dialog */}
            <Dialog open={open} onOpenChange={setOpen}>

                <DialogContent
                    className="sm:max-w-[90vw] max-h-[80vh] overflow-y-auto"  // ✅ added height + scroll
                >
                    <FullScreenLoader />
                    <DialogHeader className="sticky top-0 bg-white mx-2 z-10">
                        <DialogTitle>Record Details</DialogTitle>
                        <DialogDescription>Khasra ID: {record.id}</DialogDescription>
                    </DialogHeader>

                    <div className="mt-2 space-y-4">
                        {/* Only render form when open */}
                        {open && (
                            <form className="grid grid-cols-2 gap-4">

                                {/* Khewat No */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Khewat No</label>
                                    <Input
                                        value={khewatNo}
                                        onChange={(e) => validateNumber(e.target.value) && setKhewatNo(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter Khewat No"
                                    />
                                    {isEmpty(khewatNo) && <p className="text-red-500 text-xs">Khewat No is required</p>}
                                </div>

                                {/* Khata No */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Khata No</label>
                                    <Input
                                        value={khataNo}
                                        onChange={(e) => validateNumberAndSlash(e.target.value) && setKhataNo(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter Khata No"
                                    />
                                    {isEmpty(khataNo) && <p className="text-red-500 text-xs">Khata No is required</p>}
                                </div>
                                {/* taraf patti */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Name Of Patti</label>
                                    <Input
                                        value={patti}
                                        onChange={(e) => validateText(e.target.value) && setPatti(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter Patti"
                                    />
                                </div>

                                {/* Khasra No */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Khasra No</label>
                                    <Input
                                        value={khasraNo}
                                        onChange={(e) => validateNumberAndSpecialCharacter(e.target.value) && setKhasraNo(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter Khasra No"
                                    />
                                    {isEmpty(khasraNo) && <p className="text-red-500 text-xs">Khasra No is required</p>}
                                </div>


                                {/* Owner */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Owner</label>
                                    <Textarea
                                        value={ownerStr}
                                        onChange={(e) => validateText(e.target.value) && setOwnerStr(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter Owner Name"
                                        className="w-[400px] h-[120px]"
                                    />
                                    {isEmpty(ownerStr) && <p className="text-red-500 text-xs">Owner name is required</p>}
                                </div>

                                {/* Cultivator */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Cultivator</label>
                                    <Textarea
                                        value={kastStr}
                                        onChange={(e) => validateText(e.target.value) && setKastStr(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter Cultivator Name"
                                        className="w-[400px] h-[120px]"
                                    />
                                    {/* {isEmpty(kastStr) && <p className="text-red-500 text-xs">Cultivator name is required</p>} */}
                                </div>

                                {/* khewat remark */}
                                {khewatRemark &&
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Khewat Remark</label>
                                    <Textarea
                                        maxLength={2000}
                                        value={khewatRemark}
                                        onChange={(e) => validateText(e.target.value) && setKhewatRemark(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter khewat remark"
                                        className="w-[400px] h-[60px]"
                                    />
                                    {/* {isEmpty(kastStr) && <p className="text-red-500 text-xs">Cultivator name is required</p>} */}
                                </div>
                                }

                                {/* Khata remark */}
                                {khataRemark &&
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Khata Remark</label>
                                    <Textarea
                                        maxLength={1000}
                                        value={khataRemark}
                                        onChange={(e) => validateText(e.target.value) && setKhataRemark(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter khata remark"
                                        className="w-[400px] h-[60px]"
                                    />
                                    {/* {isEmpty(kastStr) && <p className="text-red-500 text-xs">Cultivator name is required</p>} */}
                                </div>
                                   }

                                  {/* Khasra remark */}
                                  {khasraRemark &&
                                  <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Khasra Remark</label>
                                    <Textarea
                                        maxLength={3000}
                                        value={khasraRemark}
                                        onChange={(e) => validateText(e.target.value) && setKhasraRemark(e.target.value)}
                                        disabled={!isEditable}
                                        placeholder="Enter khasra remark"
                                        className="w-[400px] h-[60px]"
                                    />
                                    {/* {isEmpty(kastStr) && <p className="text-red-500 text-xs">Cultivator name is required</p>} */}
                                </div>
                                       }

                                {/* Soil Type */}
                                <div className="flex flex-col gap-4 col-span-2">
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Soil Type
                                    </label>

                                    {(selectedSoilType.length > 0 ? selectedSoilType : [null]).map(
                                        (soil, index) => (
                                            <div key={index} className="flex gap-4 items-center">

                                                <ReactSelect
                                                    options={soilType.map((s) => ({
                                                        value: s.soilId,
                                                        label: s.soilNameE,
                                                    }))}
                                                    value={
                                                        soil?.soil_id
                                                            ? { value: soil.soil_id, label: soil.soil_name_e }
                                                            : null
                                                    }
                                                    onChange={(option) => {
                                                        if (!option) return;

                                                        setSelectedSoilType((prev: any) => {
                                                            const updated = prev.length ? [...prev] : [{}];

                                                            updated[index] = {
                                                                ...updated[index],
                                                                soil_id: option.value,
                                                                soil_name_e: option.label,
                                                            };

                                                            return updated;
                                                        });
                                                    }}
                                                    isDisabled={!isEditable}
                                                    placeholder="Select Soil Type"
                                                    className="w-60"
                                                    classNamePrefix="react-select"
                                                    menuPlacement="auto"
                                                />

                                                {/* Area (Kanal) */}
                                                <div className="flex flex-col">
                                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                                        Area (Kanal)
                                                    </label>
                                                    {/* <Input
                                                        type="number"
                                                        min={0}
                                                        value={soil?.area_kanal ?? ""}
                                                        onChange={(e) => {
                                                            const raw = e.target.value;

                                                            setSelectedSoilType((prev: any) => {
                                                                const updated = prev.length ? [...prev] : [{}];

                                                                updated[index] = {
                                                                    ...updated[index],
                                                                    area_kanal: raw === "" ? 0 : Number(raw),
                                                                };

                                                                return updated;
                                                            });
                                                        }}
                                                        disabled={!isEditable}
                                                        placeholder="Area (Kanal)"
                                                    /> */}

                                                    <Input
                                                        type="text"
                                                        inputMode="numeric"
                                                        value={soil?.area_kanal ?? ""}
                                                        onChange={(e) => {
                                                            const raw = e.target.value;

                                                            // allow only digits
                                                            if (!/^\d*$/.test(raw)) return;

                                                            setSelectedSoilType((prev: any) => {
                                                            const updated = prev.length ? [...prev] : [{}];

                                                            updated[index] = {
                                                                ...updated[index],
                                                                area_kanal: raw === "" ? 0 : Number(raw),
                                                            };

                                                            return updated;
                                                            });
                                                        }}
                                                        disabled={!isEditable}
                                                        placeholder="Area (Kanal)"
                                                    />
                                                </div>

                                                {/* Area (Marla) */}
                                                 <div className="flex flex-col">
                                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                                        Area (Marla)
                                                    </label>
                                                     {/* <Input
                                                        type="number"
                                                        min={0}
                                                        max={19.9999}
                                                        value={soil?.area_marla ?? ""}
                                                        onChange={(e) => {
                                                            const raw = e.target.value;

                                                            setSelectedSoilType((prev: any) => {
                                                                const updated = prev.length ? [...prev] : [{}];

                                                                updated[index] = {
                                                                    ...updated[index],
                                                                    area_marla:
                                                                        raw === "" ? 0 : Math.min(Number(raw), 19.9999),
                                                                };

                                                                return updated;
                                                            });
                                                        }}
                                                        disabled={!isEditable}
                                                        placeholder="Area (Marla)"
                                                    /> */}
                                                    <Input
                                                        type="text"
                                                        inputMode="decimal"
                                                        value={soil?.area_marla ?? ""}
                                                        onChange={(e) => {
                                                            let raw = e.target.value;

                                                            // allow only digits + one dot
                                                            if (!/^\d*\.?\d*$/.test(raw)) return;

                                                            // allow max 4 digits after decimal
                                                            if (raw.includes(".")) {
                                                            const [, dec] = raw.split(".");
                                                            if (dec.length > 4) return;
                                                            }

                                                            // restrict numeric max (but DO NOT convert yet)
                                                            if (raw !== "" && Number(raw) >= 20) {
                                                            raw = "19.9999";
                                                            }

                                                            setSelectedSoilType((prev: any) => {
                                                            const updated = prev.length ? [...prev] : [{}];

                                                            updated[index] = {
                                                                ...updated[index],
                                                                area_marla: raw, // ✅ KEEP AS STRING
                                                            };

                                                            return updated;
                                                            });
                                                        }}
                                                        disabled={!isEditable}
                                                        placeholder="Area (Marla)"
                                                    />
                                                </div>  
                                                

                                                {/* Area (Sqft Marabba) */}
                                                <div className="flex flex-col">
                                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                                        Area (Sqft)
                                                    </label>
                                                    {/* <Input
                                                        type="number"
                                                        min={0}
                                                        max={271}
                                                        value={soil?.marabbaFoot ?? ""}
                                                        onChange={(e) => {
                                                            const raw = e.target.value;

                                                            setSelectedSoilType((prev: any) => {
                                                                const updated = prev.length ? [...prev] : [{}];

                                                                updated[index] = {
                                                                    ...updated[index],
                                                                    marabbaFoot:    raw === "" ? 0 : Math.min(Number(raw), 271),
                                                                };

                                                                return updated;
                                                            });
                                                        }}
                                                        disabled={!isEditable}
                                                        placeholder="area (Sqft)"
                                                    /> */}
                                                    <Input
                                                        type="text"
                                                        inputMode="numeric"
                                                        value={soil?.marabbaFoot ?? ""}
                                                        onChange={(e) => {
                                                            let raw = e.target.value;

                                                            if (!/^\d*$/.test(raw)) return;

                                                            let num = raw === "" ? 0 : Number(raw);
                                                            if (num > 271) num = 271;

                                                            setSelectedSoilType((prev: any) => {
                                                            const updated = prev.length ? [...prev] : [{}];

                                                            updated[index] = {
                                                                ...updated[index],
                                                                marabbaFoot: num,
                                                            };

                                                            return updated;
                                                            });
                                                        }}
                                                        disabled={!isEditable}
                                                        placeholder="Area (Sqft)"
                                                    />
                                                </div>

                                                {/* ➕ / ➖ buttons */}
                                                {!soil?.soildetid &&
                                                    <div className="flex gap-2 mt-6">
                                                        <button
                                                            type="button"
                                                            onClick={() =>
                                                                setSelectedSoilType((prev: any) => [
                                                                    ...prev,
                                                                    {},
                                                                ])
                                                            }
                                                            disabled={!isEditable}
                                                            className="px-2 py-1 border rounded"
                                                        >
                                                            +
                                                        </button>

                                                        <button
                                                            type="button"
                                                            onClick={() =>
                                                                setSelectedSoilType((prev: any) =>
                                                                    prev.length === 1
                                                                        ? prev
                                                                        : prev.filter((_: any, i: number) => i !== index)
                                                                )
                                                            }
                                                            disabled={!isEditable || selectedSoilType.length === 1}
                                                            className="px-2 py-1 border rounded"
                                                        >
                                                            −
                                                        </button>
                                                    </div>
                                                }

                                            </div>
                                        )
                                    )}
                                </div>


                                {/* Mutation Type */}
                                <div className="flex flex-col gap-4 col-span-2">
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Mutation Type
                                    </label>

                                    {(selectedMutationType.length > 0
                                        ? selectedMutationType
                                        : [null]
                                    ).map((mutation, index) => (
                                        <div key={index} className="flex gap-4 items-center">
                                            <ReactSelect
                                                options={mutType.map((m) => ({
                                                    value: m.mut_id.toString(),
                                                    label: m.mut_type_e,
                                                }))}
                                                value={
                                                    mutation?.mut_type
                                                        ? { value: mutation.mut_type, label: mutation.mut_type_e }
                                                        : null
                                                }
                                                onChange={(option) => {
                                                    if (!option) return;

                                                    setSelectedMutationType((prev: any) => {
                                                        const updated = prev.length ? [...prev] : [{}];

                                                        updated[index] = {
                                                            ...updated[index],
                                                            mut_type: option.value,
                                                            mut_type_e: option.label,
                                                        };

                                                        return updated;
                                                    });
                                                }}
                                                isDisabled={!isEditable}
                                                placeholder="Select Mutation Type"
                                                className="w-60"
                                                classNamePrefix="react-select"
                                            />

                                            <div className="flex flex-col">
                                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                                    Mutation No
                                                </label>

                                                <Input
                                                    value={mutation?.mut_no ?? ""}
                                                    onChange={(e) => {
                                                        const value = e.target.value;

                                                        setSelectedMutationType((prev: any) => {
                                                            const updated = prev.length ? [...prev] : [{}];

                                                            updated[index] = {
                                                                ...updated[index],
                                                                mut_no: value,
                                                            };

                                                            return updated;
                                                        });
                                                    }}
                                                    disabled={!isEditable}
                                                    placeholder="Mutation No"
                                                />
                                                {selectedMutationType.some((m) => !m.mut_no?.trim()) && (
                                                    <p className="text-red-500 text-xs">
                                                        Mutation no. is required
                                                    </p>
                                                )}


                                            </div>
                                        </div>
                                    ))}
                                </div>

                                {/* Harpreet Singh 19-01-26 */}
                                     {/* Laggan - Mall */}
                                        <div>
                                        <label className="block text-sm font-medium text-gray-700 mb-1">
                                            Mall (Laggan)
                                        </label>
                                        <Input
                                            value={lagganMall}
                                            onChange={(e) => {
                                            let v = e.target.value;

                                            if (/^\d*\.?\d*$/.test(v)) {
                                                setLagganMall(v);
                                            }
                                            }}
                                            disabled={!isEditable}
                                            placeholder="Enter Mall Value"
                                        />
                                        </div>

                                        {/* Laggan - Siva */}
                                        <div>
                                        <label className="block text-sm font-medium text-gray-700 mb-1">
                                            Siva (Laggan)
                                        </label>
                                        <Input
                                            value={lagganSiva}
                                            onChange={(e) => {
                                            let v = e.target.value;

                                            if (/^\d*\.?\d*$/.test(v)) {
                                                setLagganSiva(v);
                                            }
                                            }}
                                            disabled={!isEditable}
                                            placeholder="Enter Siva Value"
                                        />
                                        </div>

                                {/* master error type */}

                                <div>
                                    <Label>Error Type</Label>
                                    <ReactSelect
                                        options={masterErrorOptions}
                                        value={selectedMasterError}
                                        onChange={(option) => {
                                            if (!option) {
                                                setSelectedMasterError(null);
                                                return;
                                            }
                                            setSelectedSubError(null)
                                            setSelectedMasterError(option);
                                            fetchSubError(option.value);
                                        }}
                                        placeholder="Select Error Type"
                                        className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                                        classNamePrefix="react-select"
                                        menuPlacement="auto"
                                        isClearable
                                        isDisabled={!isPatwari}
                                    />
                                    {!selectedMasterError && <p className="text-red-500 text-xs">Error Type is required</p>}
                                </div>

                                {/* sub error type */}
                                {[1, 2].includes(selectedMasterError?.value || 0) &&
                                    <div>
                                        <Label>Sub Error Type</Label>
                                        <ReactSelect
                                            options={subErrorOptions}
                                            value={selectedSubError}
                                            onChange={(option) => {
                                                if (!option) {
                                                    setSelectedSubError(null);
                                                    return;
                                                }
                                                setSelectedSubError(option);
                                            }}
                                            placeholder="Select Error Type"
                                            className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                                            classNamePrefix="react-select"
                                            menuPlacement="auto"
                                            isClearable
                                            isDisabled={!isPatwari}
                                        />
                                        {!selectedSubError && <p className="text-red-500 text-xs">Sub Error Type is required</p>}

                                    </div>

                                }
                                {/* Error Description */}
                                {selectedMasterError?.value == 4 &&
                                    <div className="col-span-2">
                                        <label className="block text-sm font-medium text-gray-700 mb-1">Error Description</label>
                                        <Textarea
                                            maxLength={200}
                                            value={errorDescription}
                                            onChange={(e) => validateText(e.target.value) && setErrorDescription(e.target.value)}
                                            placeholder="Enter Error Description"
                                            disabled={!isPatwari}
                                        />
                                        {isEmpty(errorDescription) && <p className="text-red-500 text-xs">Error desrciption is required</p>}
                                    </div>

                                }
                                    


                                {/* Remark */}
                                <div className="col-span-2">
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Remark</label>
                                    <Textarea
                                        maxLength={200}
                                        value={remark}
                                        onChange={(e) => validateText(e.target.value) && setRemark(e.target.value)}
                                        placeholder="Enter Remark"
                                    />
                                    {isEmpty(remark) && <p className="text-red-500 text-xs">Remark is required</p>}
                                </div>

                                {/* Action Buttons */}
                                <fieldset className="flex gap-2 col-span-2 justify-center mt-4 sticky bottom-0 z-10" disabled={isButtonClicked}>
                                    <div className="flex gap-2 col-span-2 justify-center mt-4 sticky bottom-0 z-10">
                                        {isTehsildar &&
                                            <div>
                                                <Button type="button" variant="outline" disabled={isButtonDisabled} onClick={() => handleSave("JAMABANDI_APPROVED")}>
                                                    Approve
                                                </Button>
                                                <Button type="button" variant="outline" disabled={isButtonDisabled} onClick={() => handleSave("JAMABANDI_REJECTED")}>
                                                    Reject
                                                </Button>
                                            </div>
                                        }
                                        {isNaibTehsildar &&
                                            <div>
                                                <Button type="button" variant="outline" disabled={isButtonDisabled} onClick={() => handleSave("JAMABANDI_VERIFIED")}>
                                                    Verify
                                                </Button>
                                                <Button type="button" variant="outline" disabled={isButtonDisabled} onClick={() => handleSave("JAMABANDI_CLARIFICATION_REQUIRED")}>
                                                    Seek Clarification
                                                </Button>
                                            </div>
                                        }

                                        {isPatwari && (
                                            <>
                                                {["JAMABANDI_SUBMITTED"].includes(jamabandiStatus) && (

                                                    <div>
                                                        {!isEditable &&
                                                            <Button
                                                                className="mx-2"
                                                                type="button"
                                                                onClick={() => handleSave("JAMABANDI_UNDER_VERIFICATION")}
                                                            >
                                                                Submit
                                                            </Button>
                                                        }
                                                        <Button
                                                            className="mx-2"
                                                            type="button"
                                                            onClick={isEditable ? () => handleSave("JAMABANDI_EDITED") : handleEditClick}
                                                        >
                                                            {isEditable ? "Save" : "Edit"}
                                                        </Button>
                                                    </div>
                                                )}

                                                {["JAMABANDI_CLARIFICATION_REQUIRED", "JAMABANDI_REJECTED", "JAMABANDI_REOPENED"].includes(jamabandiStatus) && (
                                                    <div>
                                                        <Button
                                                            type="button"
                                                            onClick={isEditable ? () => handleSave("JAMABANDI_RESUBMITTED") : handleEditClick}
                                                        >
                                                            {isEditable ? "Resubmit" : "Edit"}
                                                        </Button>
                                                    </div>
                                                )}
                                            </>
                                        )}

                                    </div>
                                </fieldset>
                            </form>

                        )}
                    </div>
                </DialogContent>
            </Dialog>

            {/* History Dialog */}
            <Dialog open={!!historyId} onOpenChange={() => setHistoryId(null)}>
                <DialogContent className="sm:max-w-[90vw] max-h-[90vh] flex flex-col">
                    <DialogHeader><DialogTitle>Record History</DialogTitle></DialogHeader>
                    {historyId && <JamabandiHistory khasraId={historyId.toUpperCase()} jamabandiColumns={jamabandiHistoryColumns} />}
                </DialogContent>
            </Dialog>
        </>
    );
};

// History table columns
const jamabandiHistoryColumns: ColumnDef<Jamabandi>[] = [
    { accessorKey: "sno", header: "S.No.", cell: ({ row, table }) => row.index + 1 + table.getState().pagination.pageIndex * table.getState().pagination.pageSize },
    { accessorKey: "id", header: "ID" },
    { accessorKey: "mutation_type_list", header: "Mutation Type" },
    { accessorKey: "mutation_no_list", header: "Mutation Number" },
    { accessorKey: "qism_zameen", header: "Qism Zameen" },
    { accessorKey: "area_marla", header: "Area(Marla)" },
    { accessorKey: "area_kanal", header: "Area(Kanal)" },
    { accessorKey: "khasra_no", header: "Khasra No" },
    { accessorKey: "kast_str", header: "Cultivator" },
    { accessorKey: "owner_str", header: "Owner" },
    { accessorKey: "patti", header: "Patti Name" },
    { accessorKey: "khata_no", header: "Khata No." },
    { accessorKey: "khewat_no", header: "Khewat No." },
    { accessorKey: "name", header: "Updated By" },
    { accessorKey: "updatedDate", header: "Updated On" },
    { accessorKey: "remark", header: "Remark" },
    { accessorKey: "status", header: "Status" },
];

export default JamabandiActions;
