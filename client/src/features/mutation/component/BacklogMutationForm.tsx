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

interface BacklogMutationFormProps {
    districtId: string;
    tehsilId: string;
    villageId: string;
    onSuccess?: () => void; // ✅ new callback for dialog auto-close
}

export default function BacklogMutationForm({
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
    type Khatas = {
        khatano: string;
        khataid: string;
    };
    type Khasras = {
        khasrano: string;
        khasraid: string;
    };
    type SoilTypes = {
        soil_id: string;
        soil_name_e: string;
        soil_name_u: string;
    };
    type MutationTypes = {
        mut_id: number;
        mut_type_e: string;
        mut_type_u: string;
    };

    // Create hooks & map types
    const [khewat, setKhewat] = useState<Khewats[]>([]);
    const [selectedKhewat, setSelectedKhewat] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });
    const [khata, setKhata] = useState<Khatas[]>([]);
    const [selectedKhata, setSelectedKhata] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });
    const [khasra, setKhasra] = useState<Khasras[]>([]);
    const [selectedKhasra, setSelectedKhasra] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });
    const [soilType, setSoilType] = useState<SoilTypes[]>([]);
    const [selectedSoilType, setSelectedSoilType] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });
    const [mutType, setMutType] = useState<MutationTypes[]>([]);
    const [selectedMutType, setSelectedMutType] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [newKhata, setNewKhata] = useState<string>("");
    const [newKhasra, setNewKhasra] = useState<string>("");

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
                // console.log(result);
                setKhewat(result); // assuming response.data is an array
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    const [originalOwnerString,setOriginalOwnerString]=useState("");

    // Khata API
    const fetchKhataByKhewat = async (khewatId: string) => {
        try {
            const param = {
                villageId: villageId,
                khewatId: khewatId,
            };
            const response = await axiosPrivate.post("/api/v1/get-khata-by-khewat", await e(param));
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                console.log(result);
                setKhata(result); // assuming response.data is an array
            }

            const OwnerResponse = await axiosPrivate.post("/api/v1/get-khewat-data-by-khewat-id", await e(param));

            if (OwnerResponse?.status === 200) {
                const ownerResult = JSON.parse(await d(OwnerResponse.data));
                //   console.log(result);
                const parsedOptions = ownerResult[0].owner_str
                //  OwnerShareParser(parsedOptions)
                setOriginalOwnerString(parsedOptions);
                console.log(parsedOptions)
                const OwnerParsedOptions = OwnerShareParser(parsedOptions).flatMap((item: any) => {
                    setEditOwners(item)
                    return {
                        label: `${item.name}`, // e.g., "افروزہ (1/5)"
                        value: `${item.name}`,
                    };
                });

                // console.log(OwnerParsedOptions)
                // ✅ Set fetched owners as options
                setOwnerOptions(OwnerParsedOptions);

                // ✅ Reset selected owners (so dropdown shows placeholder)
                //  setSelectedOwners(null);
                //  console.log(parsedOptions)
            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };

    // Khasra API
    const fetchKhasraByKhata = async (khataId: string, khataNo: string) => {
        try {

            const param = {
                villageId: villageId,
                khataId: khataId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-khasra-by-khata",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                //   console.log(result);
                setKhasra(result); // assuming response.data is an array
                handleKhataChange(khataId);
                setNewKhata((prev) => {
                    // if prev is empty, fall back to some known base value
                    const base = prev.split("/")[0] || newKhata; // 👈 use a known base number here
                    return `${base}/${khataNo}`;
                });


            }
        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };


    const handleKhasraChange = async (khasra: { id: string | number; no: string }) => {
        try {

            const param = {

                khasraId: khasra.id,
            };
            console.log(selectedKhasra)
            const soilRes = await axiosPrivate.post("/api/v1/get-soil-by-khasra-id", await e(param));

            console.log(JSON.parse(await d(soilRes.data)))
            if (soilRes?.status === 200) setSoilType(JSON.parse(await d(soilRes.data)));

            setNewKhasra((prev) => {
                // if prev is empty, fall back to some known base value
                const base = prev.split("/")[0] || newKhasra; // 👈 use a known base number here
                return `${base}/${khasra.no}`;
            });

        } catch (error) {
            console.error("Failed to fetch Tehsil:", error);
        }
    };


    // Mutation & Soil Type API
    const fetchOptions = async () => {
        try {
            //  const soilRes = await axiosPrivate.post("/api/v1/get-soil-type");
            const mutRes = await axiosPrivate.post("/api/v1/get-mutation-type");

            // if (soilRes?.status === 200)
            //     setSoilType(JSON.parse(await d(soilRes.data)));
            // console.log(JSON.parse(await d(soilRes.data)));
            //  if (mutRes?.status === 200) setMutType(JSON.parse(await d(mutRes.data)));
            // console.log(JSON.parse(await d(mutRes.data)));
            if (mutRes?.status === 200) {
                const data = JSON.parse(await d(mutRes.data));
                const filtered = data.filter((item: any) => item.mut_id !== "M000000119");
                setMutType(filtered);
            }
        } catch (err) {
            console.error("Options fetch failed", err);
        }
    };

    // Mutation & Soil Type API
    const fetchMaxKhataAndKhasra = async () => {
        try {
            const khataRes = await axiosPrivate.post("/api/v1/get-max-khata-of-village", await e(villageId));
            const khasraRes = await axiosPrivate.post("/api/v1/get-max-khasra-of-village", await e(villageId));

            // console.log(JSON.parse(await d(khataRes.data)));
            if (khataRes?.status === 200) {
                const maxKhata = JSON.parse(await d(khataRes.data));
                const newKhataNo = (maxKhata + 1).toString();
                setNewKhata(newKhataNo);
                //  console.log("newkahat ", newKhata)
            }

            if (khasraRes?.status === 200) {
                const maxKhasra = JSON.parse(await d(khasraRes.data));
                const newKhasraNo = (maxKhasra + 1).toString();
                setNewKhasra(newKhasraNo);
                // console.log("newkahat ", newKhasra)
            }
        } catch (err) {
            console.error("Options fetch failed", err);
        }
    };

    // used useEffect for onload call for khewat & Mutation & Soil Type.
    useEffect(() => {
        fetchKhewatByVillage();
        fetchOptions();
        fetchMaxKhataAndKhasra()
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

    const handleMutationEntrySubmit = async (ee: React.FormEvent<HTMLFormElement>) => {
        ee.preventDefault();
      
        try {
          const formData = new FormData(ee.currentTarget);
          const data: any = Object.fromEntries(formData.entries());
      
          // Attach dropdown + computed fields manually
          data["district_id"] = districtId;
          data["tehsil_id"] = tehsilId;
          data["village_id"] = villageId;
      
          data["old_khewat_no"] = selectedKhewat.no;
          data["old_khewat_id"] = selectedKhewat.id?.toString() || "NA";
          data["old_khata_no"] = selectedKhata.no;
          data["old_khata_id"] = selectedKhata.id?.toString() || "NA";
          data["old_khasra_no"] = selectedKhasra.no;
          data["old_khasra_id"] = selectedKhasra.id?.toString() || "NA";
      
          data["mutation_type"] = selectedMutType.no;
          data["mut_type_id"] = selectedMutType.id?.toString() || "NA";
          data["soil_type"] = selectedSoilType.no;
          data["soil_type_id"] = selectedSoilType.id?.toString() || "NA";
      
          // ✅ Include deducted and computed new area
          data["deducted_kanal"] = deductedKanal;
          data["deducted_marla"] = deductedMarla;
          data["deducted_foot"] = deductedFoot;
          data["remaining_kanal"] = area.kanal;
          data["remaining_marla"] = area.marla;
          data["remaining_foot"] = area.foot;
      
          // ✅ Attach readable area strings
          data["urdu_area_str"] = `کنال ${area.kanal} مرلہ ${area.marla} مربع فٹ ${area.foot}`;
          data["english_area_str"] = `${area.kanal} Kanal ${area.marla} Marla ${area.foot} Sq Ft`;
      
          // ✅ Owner and cultivator info
          data["owner_str"] = selectedOwners?.label || "NA";
          data["kast_str"] = selectedCultivators?.label || "NA";
      
          // ✅ New Owner Names Combined
          
          data["new_owners"] = getOwnerString();

          const originalOwnerStr=originalOwnerString;
          const oldOwnerStr=editOwners.map((e)=>e.name);
          const replacedOwnerStr= replaceArea;

       //  console.log("dd   ",replaceOwnerSubstring(originalOwnerStr,oldOwnerStr[0],replacedOwnerStr))
         data["updated_owner_str"] = replaceOwnerSubstring(originalOwnerStr,oldOwnerStr[0],replacedOwnerStr);
          // ✅ Debug Log
          console.log("Submitting Mutation Data:", data);
      
          // 🔐 Encrypt and send to backend
        //   const res = await axiosPrivate.post(
        //     "/api/v1/backlog-mutation-entry",
        //     await e({ mutation: data })
        //   );
      
        //   if (res?.status === 200) {
        //     const result = JSON.parse(await d(res.data));
        //     toast.success(result?.message || "Mutation saved successfully!");
      
        //     // Optional auto-close callback
        //     onSuccess?.();
        //   }
        } catch (error: any) {
          console.error("Mutation Save Failed:", error);
      
          if (error.response?.status === 429) {
            toast.error(error?.response.data || "Too many requests. Try again later.");
          } else {
            toast.error("Failed to save mutation entry.");
          }
        }
      };
      



    const [ownerOptions, setOwnerOptions] = useState<{ label: string; value: string }[]>([]);
    // const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string }[]>([]);
    const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string } | null>(null);
    const [editOwners, setEditOwners] = useState<{ foot: string, kanal: string, marabba: string, marla: string, name: string; share: string }[]>([]);


    const [cultivatorOptions, setCultivatorOptions] = useState<{ label: string; value: string }[]>([]);
    // const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string }[]>([]);
    const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string } | null>(null);

    const [editCultivators, setEditCultivators] = useState<{ name: string; share: string }[]>([]);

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
                const parsedOptions = result2.flatMap((item: any) => {
                    const nameShareArray = NameShareParser(item.kast_str); // returns array of {name, share}
                    setEditCultivators(nameShareArray);
                    return nameShareArray.map((ns: any) => ({
                        label: `Cultivator:  ${ns.name}${ns.share ? " [Share: " + ns.share + "]" : ""}`, // e.g., "افروزہ (1/5)"
                        value: item.kh_khata_id,
                    }));
                });

                //  console.log(parsedOptions);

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

    const handleChange = (index: number, field: any, value: any) => {
        const updatedOwners = [...owners];
        updatedOwners[index][field] = value;
        setOwners(updatedOwners);
    };


    const NameShareParser = (entry: string) => {
        if (!entry) return [];

        // Split by comma into individual entries
        const parts = entry
            .split(",")
            .map((part) => part.trim())
            .filter((part) => part.length > 0);

        // Function to parse one entry
        const parseSingle = (text: string) => {
            const orig = text;
            text = text.trim();

            // Replace parentheses or square brackets with spaces
            text = text.replace(/[()\[\]]+/g, " ");

            // Match fraction pattern like 1/2 or 1 / 5
            const match = text.match(/(\d+\s*\/\s*\d+)/u);
            if (match) {
                const share = match[1].replace(/\s+/g, ""); // normalize -> "1/2"
                let name = text.replace(match[1], "").trim();
                name = name.replace(/[-\s]+$/u, "").trim();

                return {
                    name: name === "" ? orig : name,
                    share,
                };
            }

            // No fraction found
            return {
                name: text,
                share: "",
            };
        };

        // Parse each part and return an array of results
        return parts.map(parseSingle);
    };
    const OwnerShareParser = (entry: string) => {
        if (!entry) return [];

        // Step 1: Split by commas
        const parts = entry
            .split(",")
            .map((part) => part.trim())
            .filter((part) => part.length > 0);

        // Step 2: Parse each person’s info
        const parseSingle = (text: string) => {
            const originalText = text.trim();

            // Remove brackets or unwanted symbols
            text = originalText.replace(/[()\[\]]+/g, " ");

            // Extract area info
            const kanalMatch = text.match(/(\d+)\s*kanal/i);
            const marlaMatch = text.match(/(\d+)\s*(?:marla|marala)/i);
            const marabbaMatch = text.match(/(\d+)\s*marabba/i);
            const footMatch = text.match(/(\d+)\s*foot/i);

            const kanal = kanalMatch ? kanalMatch[1] : "0";
            const marla = marlaMatch ? marlaMatch[1] : "0";
            const marabba = marabbaMatch ? marabbaMatch[1] : "0";
            const foot = footMatch ? footMatch[1] : "0";

            // Extract fractional share if any (e.g. 1/2)
            const shareMatch = text.match(/(\d+\s*\/\s*\d+)/);
            const share = shareMatch ? shareMatch[1].replace(/\s+/g, "") : "";

            // Remove all the parsed parts from the name
            // text = text
            //     .replace(/(\d+\s*kanal)/i, "")
            //     .replace(/(\d+\s*marla)/i, "")
            //     .replace(/(\d+\s*marabba)/i, "")
            //     .replace(/(\d+\s*foot)/i, "")
            //     .replace(/(\d+\s*\/\s*\d+)/, "")
            //     .trim();

            // Remaining part is name + relation info
            const name = text.trim();

            return {
                name,
                kanal,
                marla,
                marabba,
                foot,
                share,
            };
        };

        // Step 3: Return parsed array
        return parts.map(parseSingle);
    };


    const [area, setArea] = useState({ kanal: 0, marla: 0, foot: 0 });

    const urduArea = `کنال ${area.kanal} مرلہ ${area.marla} مربع فٹ ${area.foot}`;
    const englishArea = `${area.kanal} Kanal ${area.marla} Marla ${area.foot} Sq Ft`;

    const handleInputChange = (index: number, field: any, value: any) => {
        console.log(field)
        setEditCultivators(prev =>
            prev.map((item, i) =>
                i === index ? { ...item, [field]: value } : item
            )
        );
    };



    const removeOwner = (index: any) => {
        if (owners.length === 1) return alert("At least one owner is required!");
        setOwners(owners.filter((_, i) => i !== index));
    };

    const [strTypeSelected, setStrTypeSelected] = useState("Owner_str");


    const handleOwnerChange = (newSelection: { label: string, value: string }) => {
        // console.log("ownSubStr  ", newSelection)
        //console.log(OwnerShareParser(ownSubStr))
        const areaStr = OwnerShareParser(newSelection.label)
       // console.log("areaStr  ", areaStr)
        setEditOwners(areaStr)

    }


 const [deductedArea, setDeductedArea] = useState({kanal: "0",marla: "0",foot: "0"});

 const [deductedKanal, setDeductedKanal] = useState("0");
const [deductedMarla, setDeductedMarla] = useState("0");
const [deductedFoot, setDeductedFoot] = useState("0");
const [replaceArea,setReplaceArea]=useState("");

const handleAreaInputChange = (field: string, value: string) => {
  // Update the local deducted field
  switch (field) {
    case "kanal":
      setDeductedKanal(value);
      break;
    case "marla":
      setDeductedMarla(value);
      break;
    case "sqFt":
      setDeductedFoot(value);
      break;
  }

  // Compute differences for all owners
  editOwners.forEach((owner) => {
    const origKanal = parseFloat(owner.kanal || "0");
    const origMarla = parseFloat(owner.marla || "0");
    const origSqFt = parseFloat(owner.foot || "0");

    const diffKanal=origKanal - parseFloat(field === "kanal" ? value : deductedKanal);
    const diffMarla=origMarla - parseFloat(field === "marla" ? value : deductedMarla);
    const diffSqFt=origSqFt - parseFloat(field === "sqFt" ? value : deductedFoot);
    // Differences
    const diff={
        kanal:diffKanal,
        marla:diffMarla,
        foot:diffSqFt
    }
      setArea(diff)
      setReplaceArea(replaceAreaInOwnerString(owner.name,diffKanal,diffMarla,diffSqFt))
    // console.log(replaceAreaInOwnerString(owner.name,diffKanal,diffMarla,diffSqFt))
  //  console.log(diff);
    // console.log(
    //     `Owner: ${owner.name || "unknown"} | Kanal diff: ${diffKanal}, Marla diff: ${diffMarla}, SqFt diff: ${diffSqFt}`
    //   );
      });
};

const replaceAreaInOwnerString = (ownerText: string, kanal: number, marla: number, foot: number): string => {
    if (!ownerText) return "";
  
    let updated = ownerText;
  
    // Replace kanal, marla, and foot using regex
    updated = updated.replace(/\d+\s*kanal/i, `${kanal} kanal`);
    updated = updated.replace(/\d+\s*(marla|marala)/i, `${marla} marla`);
    updated = updated.replace(/\d+\s*foot/i, `${foot} foot`);
  
    // If an area type didn't exist, append it neatly at the end
    // if (!/\d+\s*kanal/i.test(updated)) updated += ` ${kanal} kanal`;
    // if (!/\d+\s*(marla|marala)/i.test(updated)) updated += ` ${marla} marla`;
    // if (!/\d+\s*foot/i.test(updated)) updated += ` ${foot} foot`;
  
    return updated.trim();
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



const replaceOwnerSubstring = (original: string, oldPart: string, newPart: string): string => {
    if (!original || !oldPart) return original;
  
    // Trim to avoid space mismatches
    const normalizedOriginal = original.trim();
    const normalizedOld = oldPart.trim();
  
    // Use regex for flexible matching (case insensitive, handles punctuation)
    const regex = new RegExp(`\\b${normalizedOld}\\b`, "i");
  
    // Replace only first occurrence
    const updated = normalizedOriginal.replace(regex, newPart.trim());
  
    return updated;
  };


    return (
        <>
            <form
                onSubmit={handleMutationEntrySubmit}
                className="grid grid-cols-1 gap-4 md:grid-cols-2"
            >
                {/* Hidden IDs */}
                <Input type="hidden" name="district_id" value={districtId} />
                <Input type="hidden" name="tehsil_id" value={tehsilId} />
                <Input type="hidden" name="village_id" value={villageId} />

                {/* Entry Date */}
                <div className="col-span-1 md:col-span-2">
                    <Label>Entry Date & Time</Label>
                    <Input
                        name="entry_datetime"
                        value={new Date().toISOString().slice(0, 19).replace("T", " ")}
                        readOnly
                        className="mt-1 w-full cursor-not-allowed"
                    />
                </div>

                {/* Khewat */}
                <div>
                    <Label>Khewat Number</Label>
                    <ReactSelect
                        options={khewat.map((kh) => ({
                            value: kh.khewatid, // ID
                            label: kh.khewatno, // Khewat No
                        }))}
                        value={
                            selectedKhewat.id
                                ? {
                                    value: selectedKhewat.id,
                                    label: selectedKhewat.no,
                                }
                                : null
                        }
                        onChange={(option) => {
                            if (!option) return;
                            // Store both ID and No (label) in the state
                            setSelectedKhewat({ id: option.value, no: option.label });
                            fetchKhataByKhewat(option.value.toString()); // Fetch Khata data based on Khewat ID
                            setSelectedKhata({ id: "", no: "" }); // Reset Khata selection
                            setSelectedKhasra({ id: "", no: "" }); // Reset Khasra selection
                            setSelectedCultivators(null)
                        }}
                        placeholder="Select Khewat Number"
                        className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                        classNamePrefix="react-select"
                        menuPlacement="auto"
                    />
                </div>

                {/* Khata */}
                <div>
                    <Label>Khata Number</Label>
                    <ReactSelect
                        options={khata.map((ka) => ({
                            value: ka.khataid, // ID
                            label: ka.khatano, // Khata No
                        }))}
                        value={
                            selectedKhata.id
                                ? {
                                    value: selectedKhata.id,
                                    label: selectedKhata.no,
                                }
                                : null
                        }
                        onChange={(option) => {
                            if (!option) return;
                            // Store both ID and No (label) in the state
                            setSelectedKhata({ id: option.value, no: option.label });
                            //  setNewKhata("");
                            fetchKhasraByKhata(option.value.toString(), option.label.toString()); // Fetch Khasra data based on Khata ID
                            setSelectedKhasra({ id: "", no: "" }); // Reset Khasra selection
                        }}
                        placeholder="Select Khata Number"
                        className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                        classNamePrefix="react-select"
                        menuPlacement="auto"
                    />
                </div>


                {/* Khasra */}
                <div>
                    <Label>Khasra Number</Label>
                    <ReactSelect
                        options={khasra.map((ks) => ({
                            value: ks.khasraid, // ID
                            label: ks.khasrano, // Khasra No
                        }))}
                        value={
                            selectedKhasra.id
                                ? {
                                    value: selectedKhasra.id,
                                    label: selectedKhasra.no,
                                }
                                : null
                        }
                        onChange={(option) => {
                            if (!option) return;
                            // Store both ID and No (label) in the state
                            const newSelection = { id: option.value, no: option.label };
                            setSelectedKhasra(newSelection);
                            handleKhasraChange(newSelection);
                        }}
                        placeholder="Select Khasra Number"
                        className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                        classNamePrefix="react-select"
                        menuPlacement="auto"
                    />
                </div>

                {/* Owner String Section */}
                {/* <section className="space-y-6">
                    <h2 className="text-lg font-medium border-l-4 border-blue-600 pl-3">
                        Owner String Configuration
                    </h2>

                    <div className="rounded-md border border-gray-200  p-5">
                        <RadioGroup
                            value={strTypeSelected}
                            onValueChange={setStrTypeSelected}
                            className="flex flex-col sm:flex-row sm:items-center sm:space-x-8 space-y-3 sm:space-y-0"
                        >
                            <div className="flex items-center space-x-2">
                                <RadioGroupItem value="Owner_str" id="Owner_str" />
                                <Label htmlFor="Owner_str" className="font-medium">
                                    Owner_str
                                </Label>
                            </div>

                            <div className="flex items-center space-x-2">
                                <RadioGroupItem value="Kast_str" id="Kast_str" />
                                <Label htmlFor="Kast_str" className="font-medium">
                                    Kast_str
                                </Label>
                            </div>
                        </RadioGroup>
                    </div>
                </section> */}

                {/* {strTypeSelected === 'Owner_str' && ( */}
                <div>
                    <Label className="block text-sm font-semibold ">
                        Owner Name
                    </Label>
                    <ReactSelect
                        options={ownerOptions || []}
                        value={selectedOwners}
                        onChange={(option) => {
                            if (!option) {
                                setSelectedOwners(null);
                                return;
                            }
                            const newSelection = { label: option?.label, value: option?.value };
                            setSelectedOwners(newSelection)
                            handleOwnerChange(newSelection);
                        }
                        }
                        placeholder="Select owners..."
                        className="mt-2 text-sm"
                        classNamePrefix="react-select"
                    />
                </div>
                {/* )} */}


                {/* {strTypeSelected === 'Owner_str' && selectedOwners != null && */}
                {selectedOwners != null &&
                    <div>
                        <h3 style={{ color: "blue" }}>Sale Owner Area</h3>
                        <div style={{ padding: "20px", border: "1px solid #ccc", borderRadius: "10px" }}>
                            <div>

                                {editOwners.map((own, index) => (

                                    <div style={{ marginTop: "20px" }}>
                                        <h3 className="font-medium">Selected Owner: {own?.name}</h3>
                                        <label>Kanal:</label>
                                        <Input
                                            type="number"
                                            style={{ width: "100px", marginRight: "10px" }}
                                            value={own.kanal}
                                            onChange={(e) =>
                                                handleInputChange(index, "kanal", e.target.value)
                                            }></Input>
                                        <label>marla:</label>
                                        <Input
                                            type="number"
                                            style={{ width: "100px", marginRight: "10px" }}
                                            value={own.marla}
                                            onChange={(e) =>
                                                handleInputChange(index, "marla", e.target.value)
                                            }></Input>
                                        <label>Sq Ft:</label>
                                        <Input
                                            type="number"
                                            style={{ width: "100px", marginRight: "10px" }}
                                            value={own.foot}
                                            onChange={(e) =>
                                                handleInputChange(index, "foot", e.target.value)
                                            }></Input>
                                    </div>
                                ))}
                            </div>

                            <div style={{ marginTop: "20px" }}>
                                <h3 className="font-medium">Deducted Area</h3>
                                <div style={{ marginTop: "20px" }}>

                                    <label>Kanal:</label>
                                    <Input type="number"
                                        style={{ width: "100px", marginRight: "10px" }}
                                        value={deductedKanal}
                                        onChange={(e) =>
                                            handleAreaInputChange("kanal", e.target.value)
                                        }
                                    ></Input>
                                    <label>marla:</label>
                                    <Input type="number"
                                        style={{ width: "100px", marginRight: "10px" }}
                                        value={deductedMarla}
                                        onChange={(e) =>
                                            handleAreaInputChange("marla", e.target.value)
                                        }
                                    ></Input>
                                    <label>Sq Ft:</label>
                                    <Input type="number"
                                        style={{ width: "100px", marginRight: "10px" }}
                                        value={deductedFoot}
                                        onChange={(e) =>
                                            handleAreaInputChange("sqFt", e.target.value)
                                        }
                                    ></Input>
                                </div>
                            </div>

                            <div style={{ marginTop: "20px" }}>
                                <h4 style={{ color: "blue" }}>New Area (Urdu):</h4>
                                <p>{urduArea}</p>

                                <h4 style={{ color: "blue" }}>New Area (English):</h4>
                                <p>{englishArea}</p>
                            </div>
                        </div>

                    </div>
                }


                {/* Cultivator */}
                {/* {strTypeSelected === 'Kast_str' && ( */}
                <div>
                    <Label>Select Seller (Cultivator):</Label>

                    <ReactSelect
                        options={cultivatorOptions}        // available owners
                        value={selectedCultivators}        // only user-chosen owners
                        onChange={setSelectedCultivators}  // update selection
                        placeholder="Select cultivators..."
                        className="mt-2"
                        classNamePrefix="react-select"
                    />
                </div>
                {/* )} */}

                {/* {editCultivators.length > 0 && strTypeSelected === 'Kast_str' && */}
                {editCultivators.length > 0 &&
                    <div>
                        <h3 style={{ fontWeight: "bold", color: "black" }}>Edit Cultivator</h3>

                        {editCultivators.map((cultivator, index) => (
                            <div
                                key={index}
                                style={{
                                    padding: "15px",
                                    border: "1px solid #ccc",
                                    borderRadius: "10px",
                                    marginBottom: "10px",
                                }}
                            >
                                <Label style={{ fontWeight: "bold" }}>
                                    Cultivators:
                                </Label>

                                <div style={{ display: "flex", gap: "10px", marginTop: "8px" }}>
                                    <div>
                                        <Input
                                            type="text"
                                            style={{ width: "300px" }}
                                            value={cultivator.name}
                                            onChange={(e) =>
                                                handleInputChange(index, "name", e.target.value)
                                            }
                                            readOnly
                                        />
                                    </div>

                                    <div>
                                        <Input
                                            type="text"
                                            style={{ width: "100px" }}
                                            value={cultivator.share}
                                            onChange={(e) =>
                                                handleInputChange(index, "share", e.target.value)
                                            }
                                        />
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                }







                {/* Add New Owner */}
                <div className="space-y-6">
                    <h2 className="text-2xl font-semibold  border-b pb-2 flex items-center justify-between">
                        🧾 New Owners
                        <span className="text-sm text-gray-500">({owners.length} total)</span>
                    </h2>

                    {owners.map((owner, index) => (
                        <Card key={index} className="shadow-sm border border-gray-200">
                            <CardHeader className="flex flex-row justify-between items-center">
                                <CardTitle className="text-blue-700 text-lg font-semibold">
                                    Owner {index + 1}
                                </CardTitle>
                                <Button
                                    type="button"
                                    variant="destructive"
                                    size="sm"
                                    onClick={() => removeOwner(index)}
                                    disabled={owners.length === 1}
                                >
                                    Remove
                                </Button>
                            </CardHeader>

                            <CardContent className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                {/* Name */}
                                <div className="flex flex-col space-y-1.5">
                                    <Label>New Owner Name</Label>
                                    <Input
                                        value={owner.name}
                                        onChange={(e) => handleChange(index, "name", e.target.value)}
                                        placeholder="Enter owner's name"
                                        required
                                    />
                                </div>

                                {/* Relation */}
                                <div className="flex flex-col space-y-1.5">
                                    <Label>Relation (S/o, D/o, W/o, Others)</Label>
                                    <select
                                        value={owner.relation}
                                        onChange={(e) => handleChange(index, "relation", e.target.value)}
                                        className="border border-input bg-background rounded-md px-3 py-2 text-sm focus:ring-2 focus:ring-ring focus:outline-none"
                                    >
                                        <option value="S/o">S/o</option>
                                        <option value="D/o">D/o</option>
                                        <option value="W/o">W/o</option>
                                        <option value="Others">Others</option>
                                    </select>
                                </div>

                                {/* Specify Relation if “Others” */}
                                {owner.relation === "Others" && (
                                    <div className="flex flex-col space-y-1.5">
                                        <Label>Specify Relation</Label>
                                        <Input
                                            value={owner.otherRelation}
                                            onChange={(e) => handleChange(index, "otherRelation", e.target.value)}
                                            placeholder="Enter relation type"
                                        />
                                    </div>
                                )}

                                {/* Parentage */}
                                <div className="flex flex-col space-y-1.5">
                                    <Label>Parentage</Label>
                                    <Input
                                        value={owner.parentage}
                                        onChange={(e) => handleChange(index, "parentage", e.target.value)}
                                        placeholder="Enter parentage"
                                    />
                                </div>

                                {/* Address */}
                                <div className="flex flex-col space-y-1.5">
                                    <Label>Address</Label>
                                    <Input
                                        value={owner.address}
                                        onChange={(e) => handleChange(index, "address", e.target.value)}
                                        placeholder="Enter address"
                                    />
                                </div>

                                {/* Share */}
                                <div className="flex flex-col space-y-1.5">
                                    <Label>Share (e.g., 1/1, 1/2)</Label>
                                    <Input
                                        value={owner.share}
                                        onChange={(e) => handleChange(index, "share", e.target.value)}
                                        placeholder="Enter share (e.g., 1/2)"
                                    />
                                </div>
                            </CardContent>
                        </Card>
                    ))}

                    {/* Add Button */}
                    <Button onClick={addNewOwner} type="button" className="mt-2">
                        ➕ Add New Owner
                    </Button>
                </div>
                <div>
                    <Label>New Khata Number</Label>
                    <Input name="new_khata_no" required className="mt-1 w-full" value={newKhata} placeholder="Enter new khata" readOnly />
                </div>

                {/* New Khasra */}
                <div>
                    <Label>New Khasra Number</Label>
                    <Input
                        name="new_khasra_no"
                        placeholder="Enter new khasra if splitting"
                        className="mt-1 w-full"
                        value={newKhasra}
                        readOnly
                    />
                </div>


                {/* Mutation Type */}
                <div>
                    <Label>Mutation Type</Label>
                    <ReactSelect
                        options={mutType.map((mt) => ({
                            value: mt.mut_id, // ID
                            label: `${mt.mut_type_e} / ${mt.mut_type_u}`, // Mutation Type
                        }))}
                        value={
                            selectedMutType.id
                                ? {
                                    value: selectedMutType.id,
                                    label: `${selectedMutType.no}`,
                                }
                                : null
                        }
                        onChange={(option) => {
                            if (!option) return;
                            // Store both ID and No (label) in the state
                            setSelectedMutType({ id: option.value, no: option.label });
                        }}
                        placeholder="Select Mutation Type"
                        className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                        classNamePrefix="react-select"
                        menuPlacement="auto"
                    />
                </div>

                <div>
                    <Label>Mutation Number</Label>
                    <Input name="mutation_number" required className="mt-1 w-full" />
                </div>

                {/* Mutation Date */}
                <div>
                    <Label>Mutation Date</Label>
                    <Input
                        type="date"
                        name="mutation_date"
                        required
                        className="mt-1 w-full"
                    />
                </div>



                {/* Area */}
                <div>
                    <Label>Area Kanal</Label>
                    <Input
                        type="number"
                        step="0.01"
                        name="area_kanal"
                        className="mt-1 w-full"
                    />
                </div>
                <div>
                    <Label>Area Marla</Label>
                    <Input
                        type="number"
                        step="0.01"
                        name="area_marla"
                        className="mt-1 w-full"
                    />
                </div>

                {/* Soil Type */}
                <div>
                    <Label>Qism Zameen (Soil Type)</Label>
                    <ReactSelect
                        options={soilType.map((sl) => ({
                            value: sl.soil_id, // ID
                            label: `${sl.soil_name_e} / ${sl.soil_name_u}`, // Soil Type Name
                        }))}
                        value={
                            selectedSoilType.id
                                ? {
                                    value: selectedSoilType.id,
                                    label: `${selectedSoilType.no}`,
                                }
                                : null
                        }
                        onChange={(option) => {
                            if (!option) return;
                            // Store both ID and No (label) in the state
                            setSelectedSoilType({ id: option.value, no: option.label });
                        }}
                        placeholder="Select Qism Zameen (Soil Type)"
                        className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                        classNamePrefix="react-select"
                        menuPlacement="auto"
                    />
                </div>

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
                <div className="col-span-1 md:col-span-2">
                    <Label>Remarks (Column 12)</Label>
                    <Textarea name="remarks" className="mt-1 w-full" />
                </div>

                <div className="col-span-1 md:col-span-2 flex justify-center">
                    <Button type="submit" className="w-full sm:w-auto">
                        Save Mutation
                    </Button>
                </div>
            </form>
        </>
    );
}
