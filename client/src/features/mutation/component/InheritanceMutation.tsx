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
import { Select } from "@radix-ui/react-select";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import FullScreenLoader from "@/components/loader/FullScreenLoader";

interface BacklogMutationFormProps {
    districtId: string;
    tehsilId: string;
    villageId: string;
    onSuccess?: () => void; // ✅ new callback for dialog auto-close
}

export default function BacklogInheritanceMutationForm({
    districtId,
    tehsilId,
    villageId,
    onSuccess,
}: BacklogMutationFormProps) {
    // Define types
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
            //  console.log(param)
            const response = await axiosPrivate.post(
                "/api/v1/get-khewat-by-village",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                // console.log(result);
                setKhewat(result); // assuming response.data is an array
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
            // console.log(JSON.parse(await d(mutRes.data)));
        } catch (err) {
            console.error("Options fetch failed", err);
        }
    };

    // used useEffect for onload call for khewat & Mutation & Soil Type.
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

    const handleMutationEntrySubmit = async (
        ee: React.FormEvent<HTMLFormElement>
    ) => {
        ee.preventDefault();
        try {
            const formData = new FormData(ee.currentTarget);
            // formData.append("owner_str", selectedOwners.map(o => o.value).join(","));
            formData.append("owner_str", selectedOwners?.label || "");
            // formData.append("kast_str", selectedCultivators.map(o => o.value).join(","));
            formData.append("kast_str", selectedCultivators?.label || "");
            formData.append("khata_id", selectedCultivators?.value || "");
            formData.append("khata_no", selectedKhata?.no || "");
            //  formData.append("new_owners", owners.toString());

            const ownerString = getOwnerString();
            formData.append("newOwnerString", ownerString);
            formData.append("cultOrOwn", strTypeSelected);

            const data = Object.fromEntries(formData.entries());


            //  console.log("data", data)

            // Manually add ReactSelect values
            data["khewat_id"] = selectedKhewat.id.toString();
            data["mutation_type"] = selectedMutType.no;
            data["mut_type_id"] = selectedMutType.id.toString();
            //  data["owner_str"] = selectedOwners;

            // Simulate API call (replace with real fetch/axios call)
            // console.log("Submitted Data:", data);

            try {
                const res = await axiosPrivate.post(
                    "/api/v1/inheritance-mutation-entry",
                    await e({ mutation: data })
                );
                if (res?.status === 200) {
                    const result = JSON.parse(await d(res.data));
                    toast.success(result?.message);
                }
            } catch (error: any) {
                // console.error("Upload failed", error);
                // Check if error is due to status code 429
                if (error.response && error.response.status === 429) {
                    toast.error(error?.response.data);
                } else {
                    toast.error("Upload failed", {
                        description: "Something went wrong while uploading the file.",
                    });
                }
            }

            onSuccess?.(); // ✅ auto-close dialog
        } catch (err: any) {
            toast.error("Something went wrong!");
        }
    };

    const [ownerOptions, setOwnerOptions] = useState<{ label: string; value: string }[]>([]);
    // const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string }[]>([]);

    const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string } | null>(null);

    const [cultivatorOptions, setCultivatorOptions] = useState<{ label: string; value: string }[]>([]);
    // const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string }[]>([]);
    const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string } | null>(null);



    const handleKhewatChange = async (khewatId: string | number) => {

        try {
            const param = {
                villageId: villageId,
                khewatId: khewatId,
            };

            // console.log(param)
            const response = await axiosPrivate.post("/api/v1/get-khewat-data-by-khewat-id", await e(param));

            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                //   console.log(result);

                const parsedOptions = result[0].owner_str
                    .split(",")
                    .map((item: any) => item.trim()) // remove extra spaces
                    .filter((item: any) => item !== "") // remove empty values
                    .map((item: any) => ({ label: item, value: item }));

                // ✅ Set fetched owners as options
                setOwnerOptions(parsedOptions);

                // ✅ Reset selected owners (so dropdown shows placeholder)
                setSelectedOwners(null);
                //  console.log(parsedOptions)
            }

            // const response2 = await axiosPrivate.post("/api/v1/get-khewat-khata-data-by-khewat-id", await e(param));
            // if (response2?.status === 200) {
            //     const result2 = JSON.parse(await d(response2.data));
            //     console.log("ssss ",result2);
            //   //  const kastArray = JSON.parse(result2);

            //     // const parsedOptions = result2[0].kast_str
            //     //     .split(",")
            //     //     .map((item) => item.trim()) // remove extra spaces
            //     //     .filter((item) => item !== "") // remove empty values
            //     //     .map((item) => ({ label: item, value: item }));

            //     const parsedOptions = result2.flatMap((item) => {
            //         return item.kast_str
            //           .split(",")
            //           .map((name) => name.trim())
            //           .filter((name) => name !== "")
            //           .map((name) => ({
            //             label: name,
            //             value: item.kh_khata_id,
            //           }));
            //       });



            //     // ✅ Set fetched owners as options
            //     setCultivatorOptions(parsedOptions);

            //     // ✅ Reset selected owners (so dropdown shows placeholder)
            //     setSelectedCultivators(null);
            //     console.log(parsedOptions)
            // }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
        // You can fetch data, update other state, etc.
    };



    const handleKhataChange = async (khataId: string | number) => {

        try {
            const param = {
                villageId: villageId,
                khataId: khataId,
            };

            // console.log(param)

            const response2 = await axiosPrivate.post("/api/v1/get-khata-by-khata-id", await e(param));
            if (response2?.status === 200) {
                const result2 = JSON.parse(await d(response2.data));
                // console.log("ssss ",result2);
                //  const kastArray = JSON.parse(result2);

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



                // ✅ Set fetched owners as options
                setCultivatorOptions(parsedOptions);

                // ✅ Reset selected owners (so dropdown shows placeholder)
                setSelectedCultivators(null);
                //  console.log(parsedOptions)
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
        // You can fetch data, update other state, etc.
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

    const handleChange = (index:any, field:any, value:any) => {
        const updatedOwners = [...owners];
        updatedOwners[index][field] = value;
        setOwners(updatedOwners);
    };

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
                // console.log(result);
                setKhata(result); // assuming response.data is an array
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

      const removeOwner = (index: any) => {
    if (owners.length === 1) return alert("At least one owner is required!");
    setOwners((prev) => prev.filter((_, i) => i !== index));
  };
    return (
        <>
         <FullScreenLoader/>
            <form
                onSubmit={handleMutationEntrySubmit}
                className="p-4 space-y-6"
            >
                {/* Hidden IDs */}
                <Input type="hidden" name="district_id" value={districtId} />
                <Input type="hidden" name="tehsil_id" value={tehsilId} />
                <Input type="hidden" name="village_id" value={villageId} />

                {/* FORM HEADER */}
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
                                }}
                                placeholder="Select Khewat Number"
                                className="mt-2 w-full text-sm"
                                classNamePrefix="react-select"
                                menuPlacement="auto"
                                required
                            />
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
                                <RadioGroupItem value="Owner_str" id="Owner_str" required/>
                                <Label htmlFor="Owner_str" className="font-medium">
                                    Owner_str
                                </Label>
                            </div>

                            <div className="flex items-center space-x-2">
                                <RadioGroupItem value="Kast_str" id="Kast_str" required/>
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
                                    }}
                                    placeholder="Select Khata Number"
                                    className="mt-2 w-full text-sm"
                                    classNamePrefix="react-select"
                                    menuPlacement="auto"
                                    required
                                />
                            </div>

                            <div>
                                <Label className="block text-sm font-semibold">
                                    Cultivator Name
                                </Label>
                                <ReactSelect
                                    options={cultivatorOptions || []}
                                    value={selectedCultivators}
                                    onChange={setSelectedCultivators}
                                    placeholder="Select cultivators..."
                                    className="mt-2 text-sm"
                                    classNamePrefix="react-select"
                                    required
                                />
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
                                onChange={setSelectedOwners}
                                placeholder="Select owners..."
                                className="mt-2 text-sm"
                                classNamePrefix="react-select"
                                required
                            />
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
                                name="mutation_number"
                                required
                                className="mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500"
                            />
                        </div>

                        <div>
                            <Label className="block text-sm font-semibold">
                                Mutation Date
                            </Label>
                            <Input
                                type="date"
                                name="mutation_date"
                                required
                                className="mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500"
                            />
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
                                }}
                                placeholder="Select Mutation Type"
                                className="mt-2 w-full text-sm"
                                classNamePrefix="react-select"
                                menuPlacement="auto"
                                required
                            />
                        </div>
                    </div>
                </section>



                {/* Add New Owner */}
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
                  <Input value={owner.name} onChange={(e) => handleChange(index, "name", e.target.value)} placeholder="Enter owner's name" required />
                </div>
                <div className="flex flex-col space-y-1.5">
                  <Label>Relation (S/o, D/o, W/o, Others)</Label>
                  <select value={owner.relation} onChange={(e) => handleChange(index, "relation", e.target.value)} className="border border-input bg-background rounded-md px-3 py-2 text-sm focus:ring-2 focus:ring-ring focus:outline-none" required>
                    <option value="S/o">S/o</option>
                    <option value="D/o">D/o</option>
                    <option value="W/o">W/o</option>
                    <option value="Others">Others</option>
                  </select>
                </div>
                {owner.relation === "Others" && (
                  <div className="flex flex-col space-y-1.5">
                    <Label>Specify Relation</Label>
                    <Input value={owner.otherRelation} onChange={(e) => handleChange(index, "otherRelation", e.target.value)} placeholder="Enter relation type" required />
                  </div>
                )}
                <div className="flex flex-col space-y-1.5">
                  <Label>Parentage</Label>
                  <Input value={owner.parentage} onChange={(e) => handleChange(index, "parentage", e.target.value)} placeholder="Enter parentage" required />
                </div>
                <div className="flex flex-col space-y-1.5">
                  <Label>Address</Label>
                  <Input value={owner.address} onChange={(e) => handleChange(index, "address", e.target.value)} placeholder="Enter address" required />
                </div>
                <div className="flex flex-col space-y-1.5">
                  <Label>Share (e.g., 1/1, 1/2)</Label>
                  <Input value={owner.share} onChange={(e) => handleChange(index, "share", e.target.value)} placeholder="Enter share (e.g., 1/2)" required />
                </div>
              </CardContent>
            </Card>
          ))}
          <Button onClick={addNewOwner} type="button" className="mt-2">➕ Add New Owner</Button>
        </div>
                </section>


                {/* Patwari */}
                <div>
                    <Label>Patwari Name</Label>
                    <Input
                        name="patwari_name"
                        placeholder="Enter Patwari Name"
                        required
                        className="mt-1 w-full"
                    />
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
            </form>
        </>
    );
}
