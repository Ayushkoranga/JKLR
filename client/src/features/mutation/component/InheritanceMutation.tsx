"use client";

import React, { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { toast } from "sonner";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import ReactSelect from "react-select";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import FullScreenLoader from "@/components/loader/FullScreenLoader";

interface BacklogMutationFormProps {
    districtId: string;
    tehsilId: string;
    villageId: string;
    onSuccess?: () => void;
}




export default function BacklogInheritanceMutationForm({
    districtId,
    tehsilId,
    villageId,
    onSuccess,
}: BacklogMutationFormProps) {

    type Khewats = {
        khewatno: string;
        khewatid: string;
    };

    type MutationTypes = {
        mut_id: number;
        mut_type_e: string;
        mut_type_u: string;
    };

    type Khatas = {
        khatano: string;
        khataid: string;
    };

    // Create hooks & map types
    const [khewat, setKhewat] = useState<Khewats[]>([]);
    const [selectedKhewat, setSelectedKhewat] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [mutType, setMutType] = useState<MutationTypes[]>([]);
    const [selectedMutType, setSelectedMutType] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    // Khewat API
    const fetchKhewatByVillage = async () => {
        try {
            const param = {
                villageId: villageId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-khewat-by-village",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                setKhewat(result);
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    // Mutation & Soil Type API
    const fetchOptions = async () => {
        try {
            const mutRes = await axiosPrivate.post("/api/v1/get-mutation-type");
            if (mutRes?.status === 200) {
                const data = JSON.parse(await d(mutRes.data));
                const filtered = data.filter((item: any) => item.mut_id === "M000000119");
                setMutType(filtered);
            }
        } catch (err) {
            console.error("Options fetch failed", err);
        }
    };

    useEffect(() => {
        fetchKhewatByVillage();
        fetchOptions();
    }, []);

    if (!districtId || !tehsilId || !villageId) {
        return (
            <Card className="mt-6">
                <CardContent className="py-6 text-center text-muted-foreground">
                    Please select <strong>District</strong>, <strong>Tehsil</strong> and{" "}
                    <strong>Village</strong> above to proceed with mutation entry.
                </CardContent>
            </Card>
        );
    }

    const [isSubmitted, setIsSubmitted] = useState(false);

    const handleMutationEntrySubmit = async (
        ee: React.FormEvent<HTMLFormElement>
    ) => {
        ee.preventDefault();
        try {
            const formData = new FormData(ee.currentTarget);
            const requiredFields = ["mutation_number", "mutation_date", "patwari_name"];

            for (const field of requiredFields) {
                let value = formData.get(field)?.toString() || "";

                if (value.trim() === "") {
                    handleInputChange(field, "");
                    hasError = true;
                }
            }

            validations();
            if (hasError) return;


            formData.append("owner_str", selectedOwners?.label || "");
            formData.append("kast_str", selectedCultivators?.label || "");
            formData.append("khata_id", selectedCultivators?.value || "");
            formData.append("khata_no", selectedKhata?.no || "");
            const ownerString = getOwnerString();
            formData.append("newOwnerString", ownerString);
            formData.append("cultOrOwn", strTypeSelected);

            const data = Object.fromEntries(formData.entries());
            data["khewat_id"] = selectedKhewat.id.toString();
            data["mutation_type"] = selectedMutType.no;
            data["mut_type_id"] = selectedMutType.id.toString();

            data["district_id"] = districtId;
            data["tehsil_id"] = tehsilId;
            data["village_id"] = villageId;

            setIsSubmitted(true); // disable form immediately

            try {
                const res = await axiosPrivate.post(
                    "/api/v1/inheritance-mutation-entry",
                    await e({ mutation: data })
                );
                if (res?.status === 200) {
                    const result = JSON.parse(await d(res.data));
                    toast.success(result?.message);

                    onSuccess?.();
                }
                
            } catch (error: any) {
                setIsSubmitted(false);
                if (error.response && error.response.status === 429) {
                    toast.error(error?.response.data);
                } else {
                    toast.error(error, {
                        description: "Something went wrong.",
                    });
                }
            }
             
        } catch (err: any) {
            toast.error("Something went wrong!");
        }
    };

    const [ownerOptions, setOwnerOptions] = useState<{ label: string; value: string }[]>([]);
    const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string } | null>(null);
    const [cultivatorOptions, setCultivatorOptions] = useState<{ label: string; value: string }[]>([]);
    const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string } | null>(null);

    const handleKhewatChange = async (khewatId: string | number) => {
        try {
            const param = {
                villageId: villageId,
                khewatId: khewatId,
            };
            const response = await axiosPrivate.post("/api/v1/get-khewat-data-by-khewat-id", await e(param));
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                const parsedOptions = result[0].owner_str
                    .split(",")
                    .map((item: any) => item.trim())
                    .filter((item: any) => item !== "")
                    .map((item: any) => ({ label: item, value: item }));
                setOwnerOptions(parsedOptions);
                setSelectedOwners(null);
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    const handleKhataChange = async (khataId: string | number) => {
        try {
            const param = {
                villageId: villageId,
                khataId: khataId,
            };
            const response2 = await axiosPrivate.post("/api/v1/get-khata-by-khata-id", await e(param));
            if (response2?.status === 200) {
                const result2 = JSON.parse(await d(response2.data));
                const parsedOptions = result2.flatMap((item: any) => {
                    return item.kast_str
                        .split(",")
                        .map((name: any) => name.trim())
                        .filter((name: any) => name !== "")
                        .map((name: any) => ({
                            label: name,
                            value: item.kh_khata_id,
                        }));
                });
                setCultivatorOptions(parsedOptions);
                setSelectedCultivators(null);
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    const [owners, setOwners] = useState([
        { name: "", relation: "S/o", otherRelation: "", parentage: "", address: "", share: "" },
    ]);

    const addNewOwner = () => {
        setOwners([
            ...owners,
            { name: "", relation: "S/o", otherRelation: "", parentage: "", address: "", share: "" },
        ]);
    };

    // const handleChange = (index:any, field:any, value:any) => {
    //     const updatedOwners = [...owners];
    //     updatedOwners[index][field] = value;
    //     setOwners(updatedOwners);


    // };

    const handleChange = (index: any, field: any, value: any) => {
        const updatedOwners = [...owners];
        updatedOwners[index][field] = value;
        setOwners(updatedOwners);

        // clear the specific owner-field error immediately (matches validateOwners keys)
        handleInputChange(`owner_${index}_${field}`, value?.toString() || "");

        // if relation was changed away from 'Others', also clear otherRelation error
        if (field === "relation" && value !== "Others") {
            handleInputChange(`owner_${index}_otherRelation`, updatedOwners[index].otherRelation || "");
        }
    };

    const [errors, setErrors] = useState<{ [key: string]: string }>({});

    const handleInputChange = (fieldName: string, value: string) => {
        const isEmpty = value.trim() === "";
        setErrors((prev) => ({
            ...prev,
            [fieldName]: isEmpty
                ? `Please enter ${fieldName.replace("_", " ")}`
                : ""
        }));
    };

    let hasError = false;
    function validations() {
        hasError = false;

        if (selectedKhewat.id === "" || selectedKhewat.id === null || selectedKhewat.id === undefined) {
            handleInputChange("khewat_number", "");
            hasError = true;
        }
        if (strTypeSelected === "Owner_str") {
            if (!selectedOwners?.label?.trim()) {
                handleInputChange("owner_name", "");
                hasError = true;
            }
        }
        if (strTypeSelected === "Kast_str") {
            if (selectedKhata.id === "" || selectedKhata.id === null || selectedKhata.id === undefined) {
                handleInputChange("khata_number", "");
                hasError = true;
            }

            if (!selectedCultivators || selectedCultivators.value === "" || selectedCultivators.value === null || selectedCultivators.value === undefined) {
                handleInputChange("cultivator_name", "");
                hasError = true;
            }
        }

        if (selectedMutType.id === "" || selectedMutType.id === null || selectedMutType.id === undefined) {
            handleInputChange("mutation_type", "");
            hasError = true;
        }

        validateOwners();
    }

    // Accept an optional owners list so callers can validate a transient list (e.g., after removal)
    function validateOwners(list?: typeof owners) {
        const listToValidate = list ?? owners;
        for (let i = 0; i < listToValidate.length; i++) {
            const o = listToValidate[i];

            if (!o.name || o.name.toString().trim() === "") {
                handleInputChange(`owner_${i}_name`, "");
                hasError = true;
            } else {
                // update to current value (clears error if present)
                handleInputChange(`owner_${i}_name`, o.name.toString());
            }

            if (!o.parentage || o.parentage.toString().trim() === "") {
                handleInputChange(`owner_${i}_parentage`, "");
                hasError = true;
            } else {
                handleInputChange(`owner_${i}_parentage`, o.parentage.toString());
            }

            if (!o.address || o.address.toString().trim() === "") {
                handleInputChange(`owner_${i}_address`, "");
                hasError = true;
            } else {
                handleInputChange(`owner_${i}_address`, o.address.toString());
            }

            if (!o.share || o.share.toString().trim() === "") {
                handleInputChange(`owner_${i}_share`, "");
                hasError = true;
            } else {
                handleInputChange(`owner_${i}_share`, o.share.toString());
            }

            if (o.relation === "Others") {
                if (!o.otherRelation || o.otherRelation.toString().trim() === "") {
                    handleInputChange(`owner_${i}_otherRelation`, "");
                    hasError = true;
                } else {
                    handleInputChange(`owner_${i}_otherRelation`, o.otherRelation.toString());
                }
            } else {
                // ensure otherRelation error is cleared when not 'Others'
                handleInputChange(`owner_${i}_otherRelation`, o.otherRelation || "");
            }
        }
    }



    const getOwnerString = () => {
        return owners
            .map((o) => {
                const relationPart =
                    o.relation === "Others" && o.otherRelation
                        ? o.otherRelation
                        : o.relation;
                return `${o.name} ${relationPart}  ${o.parentage} ${o.address} ${o.share}`;
            })
            .join(", ");
    };

    const [strTypeSelected, setStrTypeSelected] = useState("Owner_str");
    const [khata, setKhata] = useState<Khatas[]>([]);
    const [selectedKhata, setSelectedKhata] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [selectedData, setSelectedData] = useState({
        district: "",
        tehsil: "",
        village: "",
        khewat: "",
        khata: "",
        khasra: "",
    });

    // Khata API
    const fetchKhataByKhewat = async (khewatId: string) => {
        try {
            const param = {
                villageId: villageId,
                khewatId: khewatId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-khata-by-khewat",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                setKhata(result);
            }
        } catch (error) {

            console.error("Failed to fetch Tehsil:", error);
        }
    };

    // const removeOwner = (index: any) => {
    //     if (owners.length === 1) return alert("At least one owner is required!");
    //     setOwners((prev) => prev.filter((_, i) => i !== index));
    // };


    const prettyOwnerMessage = (key: string) => {
        const m = key.match(/^owner_\d+_(.+)$/);
        if (!m) return errors[key] || "";
        const field = m[1];
        const map: Record<string, string> = {
            name: "owner name",
            parentage: "parentage",
            address: "address",
            share: "share",
            otherRelation: "relation",
        };
        return `Please enter ${map[field] ?? field.replace(/_/g, " ")}`;
    };

    const removeOwner = (index: number) => {
        if (owners.length === 1) return alert("At least one owner is required!");
        // build the next owners array (transient, before state updates)
        const next = owners.filter((_, i) => i !== index);
        // update state
        setOwners(next);

        // clear previous owner_* errors so stale messages don't remain
        setErrors((prev) => {
            const filtered = Object.fromEntries(
                Object.entries(prev).filter(([k]) => !k.startsWith("owner_"))
            );
            return filtered as { [key: string]: string };
        });
        validateOwners(next);
    };

    return (
        <>
            <FullScreenLoader />
            <form
                onSubmit={handleMutationEntrySubmit}  
            >

                <fieldset disabled={isSubmitted} className="p-4 space-y-6">

                    <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between border-b pb-4">
                        <h1 className="text-2xl font-semibold">
                            Inheritance Mutation
                        </h1>
                    </div>

                    {/* Entry Info Section */}
                    <section className="space-y-6">
                        <h2 className="text-lg font-medium border-l-4 border-blue-600 pl-3">
                            Entry Information
                        </h2>

                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div className="md:col-span-2">
                                <Label className="block text-sm font-semibold">
                                    Entry Date & Time
                                </Label>
                                <Input
                                    name="entry_datetime"
                                    value={new Date().toISOString().slice(0, 19).replace('T', ' ')}
                                    readOnly
                                    className="mt-2 w-full cursor-not-allowed rounded-md border-gray-300 bg-gray-50 shadow-sm"
                                    required
                                />
                            </div>

                            {/* Khewat */}
                            <div>
                                <Label className="block text-sm font-semibold">
                                    Khewat Number
                                </Label>
                                <ReactSelect
                                    options={khewat.map((kh) => ({
                                        value: kh.khewatid,
                                        label: kh.khewatno,
                                    }))}
                                    value={
                                        selectedKhewat.id
                                            ? { value: selectedKhewat.id, label: selectedKhewat.no }
                                            : null
                                    }
                                    onChange={(option) => {
                                        if (!option) return;
                                        setSelectedKhewat({ id: option.value, no: option.label });
                                        handleKhewatChange(option.value);
                                        fetchKhataByKhewat(option.value.toString());
                                        setSelectedKhata({ id: '', no: '' });
                                        setSelectedCultivators(null);
                                        handleInputChange("khewat_number", option.value.toString());
                                    }}
                                    placeholder="Select Khewat Number"
                                    className="mt-2 w-full text-sm"
                                    classNamePrefix="react-select"
                                    menuPlacement="auto"
                                />
                                {errors.khewat_number && (
                                    <p className="text-red-500 text-sm mt-1">{errors.khewat_number}</p>
                                )}
                            </div>
                        </div>
                    </section>

                    {/* Owner String Section */}
                    <section className="space-y-6">
                        <h2 className="text-lg font-medium border-l-4 border-blue-600 pl-3">
                            Append new owner string to:
                        </h2>

                        <div className="rounded-md border border-gray-200  p-5">
                            <RadioGroup
                                value={strTypeSelected}
                                onValueChange={setStrTypeSelected}
                                className="flex flex-col sm:flex-row sm:items-center sm:space-x-8 space-y-3 sm:space-y-0"
                            >
                                <div className="flex items-center space-x-2">
                                    <RadioGroupItem value="Owner_str" id="Owner_str" required />
                                    <Label htmlFor="Owner_str" className="font-medium">
                                        Owner_str
                                    </Label>
                                </div>

                                <div className="flex items-center space-x-2">
                                    <RadioGroupItem value="Kast_str" id="Kast_str" required />
                                    <Label htmlFor="Kast_str" className="font-medium">
                                        Kast_str
                                    </Label>
                                </div>
                            </RadioGroup>
                        </div>

                        {/* Conditional Fields */}
                        {strTypeSelected === 'Kast_str' && (
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                <div>
                                    <Label className="block text-sm font-semibold">
                                        Khata Number
                                    </Label>
                                    <ReactSelect
                                        options={khata.map((ka) => ({
                                            value: ka.khataid,
                                            label: ka.khatano,
                                        }))}
                                        value={
                                            selectedKhata.id
                                                ? { value: selectedKhata.id, label: selectedKhata.no }
                                                : null
                                        }
                                        onChange={(option) => {
                                            if (!option) return;
                                            handleKhataChange(option.value);
                                            setSelectedKhata({ id: option.value, no: option.label });
                                            setSelectedData((prev) => ({
                                                ...prev,
                                                khata: option.value.toString(),
                                                khasra: '',
                                            }));
                                            handleInputChange("khata_number", option.value.toString())
                                        }}
                                        placeholder="Select Khata Number"
                                        className="mt-2 w-full text-sm"
                                        classNamePrefix="react-select"
                                        menuPlacement="auto"
                                    />
                                    {errors.khata_number && (
                                        <p className="text-red-500 text-sm mt-1">{errors.khata_number}</p>
                                    )}
                                </div>

                                <div>
                                    <Label className="block text-sm font-semibold">
                                        Cultivator Name
                                    </Label>
                                    <ReactSelect
                                        options={cultivatorOptions || []}
                                        value={selectedCultivators}
                                        onChange={(opt) => {
                                            setSelectedCultivators(opt);
                                            handleInputChange("cultivator_name", opt?.label || "");
                                        }}
                                        placeholder="Select cultivators..."
                                        className="mt-2 text-sm"
                                        classNamePrefix="react-select"
                                    />
                                    {errors.cultivator_name && (
                                        <p className="text-red-500 text-sm mt-1">{errors.cultivator_name}</p>
                                    )}
                                </div>
                            </div>
                        )}

                        {strTypeSelected === 'Owner_str' && (
                            <div>
                                <Label className="block text-sm font-semibold ">
                                    Owner Name
                                </Label>
                                <ReactSelect
                                    options={ownerOptions || []}
                                    value={selectedOwners}
                                    onChange={(opt) => {
                                        setSelectedOwners(opt);
                                        handleInputChange("owner_name", opt?.label || "");
                                    }}
                                    placeholder="Select owners..."
                                    className="mt-2 text-sm"
                                    classNamePrefix="react-select"
                                />
                                {errors.owner_name && (
                                    <p className="text-red-500 text-sm mt-1">{errors.owner_name}</p>
                                )}
                            </div>
                        )}
                    </section>

                    {/* Mutation Section */}
                    <section className="space-y-6 border-t border-gray-200 pt-8">
                        <h2 className="text-lg font-medium border-l-4 border-blue-600 pl-3">
                            Mutation Details
                        </h2>
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div>
                                <Label className="block text-sm font-semibold">
                                    Mutation Number
                                </Label>
                                <Input
                                    id="txtmutationnumber"
                                    name="mutation_number"
                                    // className="mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500"
                                    className={`mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500
                                    ${errors.mutation_number ? "border-red-500" : ""}`
                                    }
                                    onChange={(e) => handleInputChange("mutation_number", e.target.value)}
                                />
                                {errors.mutation_number && (
                                    <p className="text-red-500 text-sm mt-1">{errors.mutation_number}</p>
                                )}
                            </div>
                            <div>
                                <Label className="block text-sm font-semibold">
                                    Mutation Date
                                </Label>
                                <Input
                                    type="date"
                                    name="mutation_date"
                                    onChange={(e) => handleInputChange("mutation_date", e.target.value)}
                                    max={new Date().toISOString().slice(0, 10)}
                                    className={`mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500
                                    ${errors.mutation_date ? "border-red-500" : ""}`
                                    }
                                />
                                {errors.mutation_date && (
                                    <p className="text-red-500 text-sm mt-1">{errors.mutation_date}</p>
                                )}
                            </div>
                            <div className="md:col-span-2">
                                <Label className="block text-sm font-semibold">
                                    Mutation Type
                                </Label>
                                <ReactSelect
                                    options={mutType.map((mt) => ({
                                        value: mt.mut_id,
                                        label: `${mt.mut_type_e}`,
                                    }))}
                                    value={
                                        selectedMutType.id
                                            ? { value: selectedMutType.id, label: `${selectedMutType.no}` }
                                            : null
                                    }
                                    onChange={(option) => {
                                        if (!option) return;
                                        setSelectedMutType({ id: option.value, no: option.label });
                                        handleInputChange("mutation_type", option.label);
                                    }}
                                    placeholder="Select Mutation Type"
                                    className="mt-2 w-full text-sm"
                                    classNamePrefix="react-select"
                                    menuPlacement="auto"
                                />
                                {errors.mutation_type && (
                                    <p className="text-red-500 text-sm mt-1">{errors.mutation_type}</p>
                                )}
                            </div>
                        </div>
                    </section>
                    <section className="space-y-6">
                        {/* Section Header */}
                        {/* Add New Owner */}
                        <div className="space-y-6">
                            <h2 className="text-2xl font-semibold  border-b pb-2 flex items-center justify-between">🧾 New Owners <span className="text-sm text-gray-500">({owners.length} total)</span></h2>
                            {owners.map((owner, index) => (
                                <Card key={index} className="shadow-sm border border-gray-200">
                                    <CardHeader className="flex flex-row justify-between items-center">
                                        <CardTitle className="text-blue-700 text-lg font-semibold">Owner {index + 1}</CardTitle>
                                        <Button type="button" variant="destructive" size="sm" onClick={() => removeOwner(index)} disabled={owners.length === 1}>Remove</Button>
                                    </CardHeader>
                                    <CardContent className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>New Owner Name</Label>
                                            <Input value={owner.name} onChange={(e) => handleChange(index, "name", e.target.value)} placeholder="Enter owner's name" className={`mt-1 w-full ${errors['owner_' + index + '_name'] ? 'border-red-500' : ''}`} />
                                            {errors['owner_' + index + '_name'] && (
                                                <p className="text-red-500 text-sm mt-1">{prettyOwnerMessage(`owner_${index}_name`)}</p>
                                            )}
                                        </div>
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Relation (S/o, D/o, W/o, Others)</Label>
                                            <select value={owner.relation} onChange={(e) => handleChange(index, "relation", e.target.value)} className="border border-input bg-background rounded-md px-3 py-2 text-sm focus:ring-2 focus:ring-ring focus:outline-none">
                                                <option value="S/o">S/o</option>
                                                <option value="D/o">D/o</option>
                                                <option value="W/o">W/o</option>
                                                <option value="Others">Others</option>
                                            </select>
                                        </div>
                                        {owner.relation === "Others" && (
                                            <div className="flex flex-col space-y-1.5">
                                                <Label>Specify Relation</Label>
                                                <Input
                                                    value={owner.otherRelation}
                                                    onChange={(e) => handleChange(index, "otherRelation", e.target.value)}
                                                    placeholder="Enter relation type"
                                                    className={`mt-1 w-full ${errors['owner_' + index + '_otherRelation'] ? 'border-red-500' : ''}`}
                                                />
                                                {errors['owner_' + index + '_otherRelation'] && (
                                                    <p className="text-red-500 text-sm mt-1">{prettyOwnerMessage(`owner_${index}_otherRelation`)}</p>
                                                )}
                                            </div>
                                        )}
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Parentage</Label>
                                            <Input value={owner.parentage} onChange={(e) => handleChange(index, "parentage", e.target.value)} placeholder="Enter parentage"
                                                className={`mt-1 w-full ${errors['owner_' + index + '_parentage'] ? 'border-red-500' : ''}`}
                                            />
                                            {errors['owner_' + index + '_parentage'] && (
                                                <p className="text-red-500 text-sm mt-1">{prettyOwnerMessage(`owner_${index}_parentage`)}</p>
                                            )}
                                        </div>
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Address</Label>
                                            <Input value={owner.address} onChange={(e) => handleChange(index, "address", e.target.value)} placeholder="Enter address"
                                                className={`mt-1 w-full ${errors['owner_' + index + '_address'] ? 'border-red-500' : ''}`}
                                            />
                                            {errors['owner_' + index + '_address'] && (
                                                <p className="text-red-500 text-sm mt-1">{prettyOwnerMessage(`owner_${index}_address`)}</p>
                                            )}
                                        </div>
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Share (e.g., 1/1, 1/2)</Label>
                                            <Input value={owner.share} onChange={(e) => handleChange(index, "share", e.target.value)} placeholder="Enter share (e.g., 1/2)"
                                                className={`mt-1 w-full ${errors['owner_' + index + '_share'] ? 'border-red-500' : ''}`}
                                            />
                                            {errors['owner_' + index + '_share'] && (
                                                <p className="text-red-500 text-sm mt-1">{prettyOwnerMessage(`owner_${index}_share`)}</p>
                                            )}
                                        </div>
                                    </CardContent>
                                </Card>
                            ))}
                            <Button onClick={addNewOwner} type="button" className="mt-2">➕ Add New Owner</Button>
                        </div>
                    </section>
                    <div>
                        <Label>Patwari Name</Label>
                        <Input name="patwari_name" placeholder="Enter Patwari Name"
                            className={`mt-1 w-full ${errors.mutation_number ? "border-red-500" : ""}`}
                            onChange={(e) => handleInputChange("patwari_name", e.target.value)}
                        />
                        {errors.patwari_name && (
                            <p className="text-red-500 text-sm mt-1">{errors.patwari_name}</p>
                        )}
                    </div>

                    {/* Remarks */}
                    {/* <div className="col-span-1 md:col-span-2">
                    <Label>Remarks (Column 12)</Label>
                    <Textarea name="remarks" className="mt-1 w-full" />
                </div> */}

                    <div className="col-span-1 md:col-span-2 flex justify-center">
                        <Button type="submit" className="w-full sm:w-auto">
                            Save Mutation
                        </Button>
                    </div>
                </fieldset>
            </form>
        </>
    );
}
