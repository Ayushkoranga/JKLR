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

export default function BacklogMutationForm({
  districtId,
  tehsilId,
  villageId,
  onSuccess,
}: BacklogMutationFormProps) {
  // Types
  type Khewats = { khewatno: string; khewatid: string };
  type Khatas = { khatano: string; khataid: string };
  type Khasras = { khasrano: string; khasraid: string };
  type SoilTypes = { soil_id: string; soil_name_e: string; soil_name_u: string, soildetid: string, area_kanal: number, area_marla: number };
  type MutationTypes = { mut_id: number; mut_type_e: string; mut_type_u: string };

  // States (existing)
  const [khewat, setKhewat] = useState<Khewats[]>([]);
  const [selectedKhewat, setSelectedKhewat] = useState<{ id: string | number; no: string }>({ id: "", no: "" });
  const [khata, setKhata] = useState<Khatas[]>([]);
  const [selectedKhata, setSelectedKhata] = useState<{ id: string | number; no: string }>({ id: "", no: "" });
  const [khasra, setKhasra] = useState<Khasras[]>([]);
  const [selectedKhasra, setSelectedKhasra] = useState<{ id: string | number; no: string }>({ id: "", no: "" });
  const [soilType, setSoilType] = useState<SoilTypes[]>([]);
  const [selectedSoilType, setSelectedSoilType] = useState<{ id: string | number; no: string }>({ id: "", no: "" });
  const [mutType, setMutType] = useState<MutationTypes[]>([]);
  const [selectedMutType, setSelectedMutType] = useState<{ id: string | number; no: string }>({ id: "", no: "" });

  const [newKhata, setNewKhata] = useState<string>("");
  const [newKhasra, setNewKhasra] = useState<string>("");

  // Additional states
  const [originalOwnerString, setOriginalOwnerString] = useState("");
  const [ownerOptions, setOwnerOptions] = useState<{ label: string; value: string }[]>([]);
  const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string } | null>(null);
  const [editOwners, setEditOwners] = useState<
    { foot: string; kanal: string; marabba: string; marla: string; name: string; share: string }[]
  >([]);
  const [cultivatorOptions, setCultivatorOptions] = useState<{ label: string; value: string }[]>([]);
  const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string } | null>(null);
  const [editCultivators, setEditCultivators] = useState<{ name: string; share: string }[]>([]);
  const [originalKastString, setOriginalKastString] = useState("");

  // Deduction & area states
  const [area, setArea] = useState({ kanal: 0, marla: 0, foot: 0 });
  const urduArea = `کنال ${area.kanal} مرلہ ${area.marla} مربع فٹ ${area.foot}`;
  const englishArea = `${area.kanal} Kanal ${area.marla} Marla ${area.foot} Sq Ft`;

  const [deductedArea, setDeductedArea] = useState({ kanal: "0", marla: "0", foot: "0" });
  const [deductedKanal, setDeductedKanal] = useState("0");
  const [deductedMarla, setDeductedMarla] = useState("0");
  const [deductedFoot, setDeductedFoot] = useState("0");
  const [replaceArea, setReplaceArea] = useState("");

  // ---------- NEW: soil-wise calculation states ----------
  // separate multi-select for calculations (Option C)
  type SoilOption = {
    value: string;
    label: string;
    area_kanal: string;
    area_marla: string;
  };
  const [calcSoilTypes, setCalcSoilTypes] = useState<SoilOption[]>([]);

  // const [calcSoilTypes, setCalcSoilTypes] = useState<{ value: string; label: string; area_kanal: string; area_marla: string }[]>([]);
  // per-soil deduction values entered by user
  const [soilCalcValues, setSoilCalcValues] = useState<Record<string, { kanal: string; marla: string; foot: string }>>(
    {}
  );
  // -----------------------------------------------------

  // API calls
  const fetchKhewatByVillage = async () => {
    try {
      const param = { villageId: villageId };
      const response = await axiosPrivate.post("/api/v1/get-khewat-by-village", await e(param));
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhewat(result);
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchKhataByKhewat = async (khewatId: string) => {
    try {
      const param = { villageId: villageId, khewatId: khewatId };
      const response = await axiosPrivate.post("/api/v1/get-khata-by-khewat", await e(param));
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhata(result);
      }

      const OwnerResponse = await axiosPrivate.post("/api/v1/get-khewat-data-by-khewat-id", await e(param));
      if (OwnerResponse?.status === 200) {
        const ownerResult = JSON.parse(await d(OwnerResponse.data));
        const parsedOptions = ownerResult[0].owner_str;
        setOriginalOwnerString(parsedOptions);
        const OwnerParsedOptions = OwnerShareParser(parsedOptions).flatMap((item: any) => {
          setEditOwners(item);
          return {
            label: `${item.name}`,
            value: `${item.name}`,
          };
        });
        setOwnerOptions(OwnerParsedOptions);
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchKhasraByKhata = async (khataId: string, khataNo: string) => {
    try {
      const param = { villageId: villageId, khataId: khataId };
      const response = await axiosPrivate.post("/api/v1/get-khasra-by-khata", await e(param));
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhasra(result);
        handleKhataChange(khataId);
        setNewKhata((prev) => {
          const base = prev.split("/")[0] || newKhata;
          return `${base}/${khataNo}`;
        });
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const handleKhasraChange = async (khasra: { id: string | number; no: string }) => {
    try {
      const param = { khasraId: khasra.id };
      const soilRes = await axiosPrivate.post("/api/v1/get-soil-by-khasra-id", await e(param));
      if (soilRes?.status === 200) {
        console.log(JSON.parse(await d(soilRes.data)))
        setSoilType(JSON.parse(await d(soilRes.data)));
      }
      setNewKhasra((prev) => {
        const base = prev.split("/")[0] || newKhasra;
        return `${base}/${khasra.no}`;
      });
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchOptions = async () => {
    try {
      const mutRes = await axiosPrivate.post("/api/v1/get-mutation-type");
      if (mutRes?.status === 200) {
        const data = JSON.parse(await d(mutRes.data));
        const filtered = data.filter((item: any) => item.mut_id !== "M000000119");
        setMutType(filtered);
      }
    } catch (err) {
      console.error("Options fetch failed", err);
    }
  };

  const fetchMaxKhataAndKhasra = async () => {
    try {
      const khataRes = await axiosPrivate.post("/api/v1/get-max-khata-of-village", await e(villageId));
      const khasraRes = await axiosPrivate.post("/api/v1/get-max-khasra-of-village", await e(villageId));
      if (khataRes?.status === 200) {
        const maxKhata = JSON.parse(await d(khataRes.data));
        setNewKhata((maxKhata + 1).toString());
      }
      if (khasraRes?.status === 200) {
        const maxKhasra = JSON.parse(await d(khasraRes.data));
        setNewKhasra((maxKhasra + 1).toString());
      }
    } catch (err) {
      console.error("Options fetch failed", err);
    }
  };

  useEffect(() => {
    fetchKhewatByVillage();
    fetchOptions();
    fetchMaxKhataAndKhasra();
  }, []);

  if (!districtId || !tehsilId || !villageId) {
    return (
      <Card className="mt-6">
        <CardContent className="py-6 text-center text-muted-foreground">
          Please select <strong>District</strong>, <strong>Tehsil</strong> and <strong>Village</strong> above to proceed with mutation entry.
        </CardContent>
      </Card>
    );
  }

  // ---------- Helper parsers ----------
  const NameShareParser = (entry: string) => {
    if (!entry) return [];
    const parts = entry.split(",").map((p) => p.trim()).filter(Boolean);
    const parseSingle = (text: string) => {
      const orig = text;
      text = text.replace(/[()\[\]]+/g, " ").trim();
      const match = text.match(/(\d+\s*\/\s*\d+)/u);
      if (match) {
        const share = match[1].replace(/\s+/g, "");
        let name = text.replace(match[1], "").trim();
        name = name.replace(/[-\s]+$/u, "").trim();
        return { name: name === "" ? orig : name, share };
      }
      return { name: text, share: "" };
    };
    return parts.map(parseSingle);
  };

  const OwnerShareParser = (entry: string) => {
    if (!entry) return [];
    const parts = entry.split(",").map((p) => p.trim()).filter(Boolean);
    const parseSingle = (text: string) => {
      const originalText = text.trim();
      text = originalText.replace(/[()\[\]]+/g, " ");
      const kanalMatch = text.match(/(\d+)\s*kanal/i);
      const marlaMatch = text.match(/(\d+)\s*(?:marla|marala)/i);
      const marabbaMatch = text.match(/(\d+)\s*marabba/i);
      const footMatch = text.match(/(\d+)\s*foot/i);
      const kanal = kanalMatch ? kanalMatch[1] : "0";
      const marla = marlaMatch ? marlaMatch[1] : "0";
      const marabba = marabbaMatch ? marabbaMatch[1] : "0";
      const foot = footMatch ? footMatch[1] : "0";
      const shareMatch = text.match(/(\d+\s*\/\s*\d+)/);
      const share = shareMatch ? shareMatch[1].replace(/\s+/g, "") : "";
      const name = text.trim();
      return { name, kanal, marla, marabba, foot, share };
    };
    return parts.map(parseSingle);
  };

  // ---------- Area helpers (sqft conversions) ----------
  const toSqFt = (k: number, m: number, f: number) => {
    // Kanal = 5445 sqft, Marla = 272.25 sqft (based on earlier logic)
    return Math.max(0, (k || 0) * 5445 + (m || 0) * 272.25 + (f || 0));
  };

  const fromSqFt = (sq: number) => {
    if (isNaN(sq) || sq <= 0) return { kanal: 0, marla: 0, foot: 0 };
    const kanal = Math.floor(sq / 5445);
    sq = sq % 5445;
    const marla = Math.floor(sq / 272.25);
    sq = sq - marla * 272.25;
    return { kanal, marla, foot: Math.round(sq) };
  };

  // ---------- Soil-wise helpers ----------
  // const handleSoilCalcChange = (soilId: string, field: "kanal" | "marla" | "foot", value: string) => {
  //   setSoilCalcValues((prev) => ({
  //     ...prev,
  //     [soilId]: {
  //       ...prev[soilId],
  //       [field]: value,
  //     },
  //   }));
  // };

  // calculates remaining area for a soil: total original (sum of all editOwners) - soilDeduction
  const calculateSoilRemaining = (soilId: string) => {
    // total original in sqft (sum of all owners)
    const totalOriginalSq = editOwners.reduce((acc, o) => {
      const ok = parseFloat(o.kanal || "0") || 0;
      const om = parseFloat(o.marla || "0") || 0;
      const of = parseFloat(o.foot || "0") || 0;
      return acc + toSqFt(ok, om, of);
    }, 0);

    const ded = soilCalcValues[soilId] || { kanal: "0", marla: "0", foot: "0" };
    const dk = parseFloat(ded.kanal || "0") || 0;
    const dm = parseFloat(ded.marla || "0") || 0;
    const df = parseFloat(ded.foot || "0") || 0;
    const dedSq = toSqFt(dk, dm, df);

    const remSq = Math.max(0, totalOriginalSq - dedSq);
    return fromSqFt(remSq);
  };

  // ---------- Existing handlers ----------
  const handleInputChange = (index: number, field: any, value: any) => {
    // used for editCultivators currently and also earlier owner fields possibly
    setEditCultivators((prev) => prev.map((item, i) => (i === index ? { ...item, [field]: value } : item)));
  };

  const removeOwner = (index: any) => {
    if (owners.length === 1) return alert("At least one owner is required!");
    setOwners((prev) => prev.filter((_, i) => i !== index));
  };

  const [strTypeSelected, setStrTypeSelected] = useState("Owner_str");

  const handleOwnerChange = (newSelection: { label: string; value: string }) => {
    const areaStr = OwnerShareParser(newSelection.label);
    setEditOwners(areaStr);
  };

  const [owners, setOwners] = useState([
    { name: "", relation: "S/o", otherRelation: "", parentage: "", address: "", share: "" },
  ]);
  const addNewOwner = () => setOwners((prev) => [...prev, { name: "", relation: "S/o", otherRelation: "", parentage: "", address: "", share: "" }]);
  const handleChange = (index: number, field: any, value: any) => {
    const updatedOwners = [...owners];
    updatedOwners[index][field] = value;
    setOwners(updatedOwners);
  };

  const DEFAULT = { kanal: "0", marla: "0", foot: "0" };

  // handle global deduction inputs and compute owner diffs (existing behavior)
  const handleAreaInputChange = (soilId: string, field: string, value: string) => {
    setSoilCalcValues((prev) => {
      const prevEntry = prev[soilId] ?? DEFAULT;

      // 1️⃣ Safe update
      const updated = {
        ...prev,
        [soilId]: {
          kanal: prevEntry.kanal,
          marla: prevEntry.marla,
          foot: prevEntry.foot,
          [field]: value,
        },
      };

      // 2️⃣ Sum all soil fields
      let totalKanal = 0;
      let totalMarla = 0;
      let totalFoot = 0;

      Object.values(updated).forEach((val: any) => {
        totalKanal += parseFloat(val.kanal || "0");
        totalMarla += parseFloat(val.marla || "0");
        totalFoot += parseFloat(val.foot || "0");
      });

      // 3️⃣ Owner base totals
      let ownerTotalKanal = 0;
      let ownerTotalMarla = 0;
      let ownerTotalFoot = 0;
      let ownStr = "";

      editOwners.forEach((owner) => {
        ownerTotalKanal += parseFloat(owner.kanal || "0");
        ownerTotalMarla += parseFloat(owner.marla || "0");
        ownerTotalFoot += parseFloat(owner.foot || "0");
        ownStr = owner.name;
      });

      const kanalDiff = (ownerTotalKanal - totalKanal).toFixed(2);
      const marlaDiff = (ownerTotalMarla - totalMarla).toFixed(2);
      const footDiff = (ownerTotalFoot - totalFoot).toFixed(2);

      // 4️⃣ Remaining area
      const remaining = {
        kanal: kanalDiff,
        marla: marlaDiff,
        foot: footDiff,
      };

      setReplaceArea(
        replaceAreaInOwnerString(
          ownStr,
          parseFloat(kanalDiff),
          parseFloat(marlaDiff),
          parseFloat(footDiff)
        )
      );

      setArea(remaining);

      return updated;
    });
  };


  const replaceAreaInOwnerString = (ownerText: string, kanal: number, marla: number, foot: number): string => {
    if (!ownerText) return "";
    let updated = ownerText;
    updated = updated.replace(/\d+\s*kanal/i, `${kanal} kanal`);
    updated = updated.replace(/\d+\s*(marla|marala)/i, `${marla} marla`);
    updated = updated.replace(/\d+\s*foot/i, `${foot} foot`);
    return updated.trim();
  };

  const getOwnerString = () =>
    owners
      .map((o) => {
        const relationPart = o.relation === "Others" && o.otherRelation ? o.otherRelation : o.relation;
        return `${o.name} ${relationPart}  ${o.parentage} ${o.address} ${o.share}`;
      })
      .join(", ");

  const replaceOwnerSubstring = (original: string, oldPart: string, newPart: string): string => {
    if (!original || !oldPart) return original;
    const normalizedOriginal = original.trim();
    const normalizedOld = oldPart.trim();
    const regex = new RegExp(`\\b${normalizedOld}\\b`, "i");
    const updated = normalizedOriginal.replace(regex, newPart.trim());
    return updated;
  };

  const replaceCultivatorSubstring = (original: string, oldName: string, newPart: string): string => {
    if (!original || !oldName) return original;
    const safeOriginal = original.trim();
    const safeOldName = oldName.trim();
    const pattern = `\\b${safeOldName}(?:\\s+\\d+\\/\\d+)?\\b`;
    const regex = new RegExp(pattern, "i");
    return safeOriginal.replace(regex, newPart.trim());
  };

  const getUpdatedCultivatorString = (original: string) => {
    let updated = original;
    editCultivators.forEach((c) => {
      const newPart = c.share ? `${c.name} ${c.share}` : c.name;
      updated = replaceCultivatorSubstring(updated, c.name, newPart);
    });
    return updated;
  };

  // ---------- Submit (includes soil_wise_deductions) ----------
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

      // Include deducted and computed new area (global)
      // data["deducted_kanal"] = deductedKanal;
      // data["deducted_marla"] = deductedMarla;
      // data["deducted_foot"] = deductedFoot;
      data["remaining_kanal"] = area.kanal;
      data["remaining_marla"] = area.marla;
      data["remaining_foot"] = area.foot;

      // Attach readable area strings
      //   data["urdu_area_str"] = `کنال ${area.kanal} مرلہ ${area.marla} مربع فٹ ${area.foot}`;
      //  data["english_area_str"] = `${area.kanal} Kanal ${area.marla} Marla ${area.foot} Sq Ft`;

      // Owner and cultivator info
      data["owner_str"] = selectedOwners?.label || "NA";
      data["kast_str"] = selectedCultivators?.label || "NA";
      data["updated_kast_str"] = getUpdatedCultivatorString(originalKastString);

      // New owner names
      data["new_owners"] = getOwnerString();

      const originalOwnerStr = originalOwnerString;
      const oldOwnerStr = editOwners.map((e) => e.name);
      const replacedOwnerStr = replaceArea;
      // console.log("replacedOwnerStr  ", replacedOwnerStr)
      data["updated_owner_str"] = replaceOwnerSubstring(originalOwnerStr, oldOwnerStr[0], replacedOwnerStr);

      // ---------- Attach soil-wise deductions (ded + remaining) ----------
      const soilWise = calcSoilTypes.map((soil) => {
        const values = soilCalcValues[soil.value] || { kanal: "0", marla: "0", foot: "0" };

        const dedK = parseFloat(values.kanal || "0") || 0;
        const dedM = parseFloat(values.marla || "0") || 0;
        const dedF = parseFloat(values.foot || "0") || 0;

        const rem = calculateSoilRemaining(soil.value);

        return {
          soil_id: soil.value,
          ded_kanal: dedK,
          ded_marla: dedM,
          ded_foot: dedF,
          rem_kanal: rem.kanal,
          rem_marla: rem.marla,
          rem_foot: rem.foot,
        };
      });

      data["soil_wise_deductions"] = soilWise;
      // ---------- end soil-wise attach ----------

      console.log("Submitting Mutation Data:", data);

      const res = await axiosPrivate.post("/api/v1/backlog-mutation-entry", await e({ mutation: data }));
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        toast.success(result?.message || "Mutation saved successfully!");
        // optionally call onSuccess
        onSuccess?.();
      }
    } catch (error: any) {
      console.error("Mutation Save Failed:", error);
      if (error.response?.status === 429) {
        toast.error(error?.response.data || "Too many requests. Try again later.");
      } else {
        toast.error("Failed to save mutation entry.");
      }
    }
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
        //  console.log("result2  ",result2)
        setOriginalKastString(result2[0].kast_str)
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




  // ---------- UI ----------
  return (
    <>
      <FullScreenLoader />
      <form onSubmit={handleMutationEntrySubmit} className="grid grid-cols-1 gap-4 md:grid-cols-2">
        {/* Hidden IDs */}
        <Input type="hidden" name="district_id" value={districtId} />
        <Input type="hidden" name="tehsil_id" value={tehsilId} />
        <Input type="hidden" name="village_id" value={villageId} />

        {/* Entry Date */}
        <div className="col-span-1 md:col-span-2">
          <Label>Entry Date & Time</Label>
          <Input name="entry_datetime" value={new Date().toISOString().slice(0, 19).replace("T", " ")} readOnly className="mt-1 w-full cursor-not-allowed" required />
        </div>

        {/* Khewat */}
        <div>
          <Label>Khewat Number</Label>
          <ReactSelect
            options={khewat.map((kh) => ({ value: kh.khewatid, label: kh.khewatno }))}
            value={selectedKhewat.id ? { value: selectedKhewat.id, label: selectedKhewat.no } : null}
            onChange={(option) => {
              if (!option) return;
              setSelectedKhewat({ id: option.value, no: option.label });
              fetchKhataByKhewat(option.value.toString());
              setSelectedKhata({ id: "", no: "" });
              setSelectedKhasra({ id: "", no: "" });
              setSelectedCultivators(null);
              setSelectedOwners(null)
            }}
            placeholder="Select Khewat Number"
            className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
            classNamePrefix="react-select"
            menuPlacement="auto"
            required
          />
        </div>

        {/* Khata */}
        <div>
          <Label>Khata Number</Label>
          <ReactSelect
            options={khata.map((ka) => ({ value: ka.khataid, label: ka.khatano }))}
            value={selectedKhata.id ? { value: selectedKhata.id, label: selectedKhata.no } : null}
            onChange={(option) => {
              if (!option) return;
              setSelectedKhata({ id: option.value, no: option.label });
              fetchKhasraByKhata(option.value.toString(), option.label.toString());
              setSelectedKhasra({ id: "", no: "" });
            }}
            placeholder="Select Khata Number"
            className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
            classNamePrefix="react-select"
            menuPlacement="auto"
            required
          />
        </div>

        {/* Khasra */}
        <div>
          <Label>Khasra Number</Label>
          <ReactSelect
            options={khasra.map((ks) => ({ value: ks.khasraid, label: ks.khasrano }))}
            value={selectedKhasra.id ? { value: selectedKhasra.id, label: selectedKhasra.no } : null}
            onChange={(option) => {
              if (!option) return;
              const newSelection = { id: option.value, no: option.label };
              setSelectedKhasra(newSelection);
              handleKhasraChange(newSelection);
              setCalcSoilTypes([]);

            }}
            placeholder="Select Khasra Number"
            className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
            classNamePrefix="react-select"
            menuPlacement="auto"
            required
          />
        </div>

        {/* Owner String Section */}
        <section className="space-y-6">
          <h2 className="text-lg font-medium border-l-4 border-blue-600 pl-3">
            Update in:
          </h2>

          <div className="rounded-md border border-gray-200  p-5">
            <RadioGroup
              value={strTypeSelected}
              onValueChange={(value) => {
                setStrTypeSelected(value);
                setSelectedOwners(null);
              }}
              className="flex flex-col sm:flex-row sm:items-center sm:space-x-8 space-y-3 sm:space-y-0"
            >
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="Owner_str" id="Owner_str" required />
                <Label htmlFor="Owner_str" className="font-medium">
                  Owner
                </Label>
              </div>

              <div className="flex items-center space-x-2">
                <RadioGroupItem value="Kast_str" id="Kast_str" required />
                <Label htmlFor="Kast_str" className="font-medium">
                  Cultivator
                </Label>
              </div>

              <div className="flex items-center space-x-2">
                <RadioGroupItem value="Both" id="Both" required />
                <Label htmlFor="Both" className="font-medium">
                  Both
                </Label>
              </div>
            </RadioGroup>
          </div>
        </section>

        {/* Owner Name */}
        {(strTypeSelected == "Owner_str" || strTypeSelected == "Both") &&
          <div>
            <Label className="block text-sm font-semibold ">Owner Name</Label>
            <ReactSelect
              options={ownerOptions || []}
              value={selectedOwners}
              onChange={(option) => {
                if (!option) {
                  setSelectedOwners(null);
                  return;
                }
                const newSelection = { label: option?.label, value: option?.value };
                setSelectedOwners(newSelection);
                handleOwnerChange(newSelection);
              }}
              placeholder="Select owners..."
              className="mt-2 text-sm"
              classNamePrefix="react-select"
              required
            />
          </div>

        }

        {/* Selected Owners & Deduction */}
        {selectedOwners != null && (
          <div>
            <h3 style={{ color: "blue" }}>Sale Owner Area</h3>
            <div style={{ padding: "20px", border: "1px solid #ccc", borderRadius: "10px" }}>
              <div>
                {editOwners.map((own, index) => (
                  <div style={{ marginTop: "20px" }} key={index}>
                    <h3 className="font-medium">Selected Owner: {own?.name}</h3>
                    <label>Kanal:</label>
                    <Input type="number" style={{ width: "100px", marginRight: "10px" }} value={own.kanal} onChange={(e) => handleInputChange(index, "kanal", e.target.value)} />
                    <label>marla:</label>
                    <Input type="number" style={{ width: "100px", marginRight: "10px" }} value={own.marla} onChange={(e) => handleInputChange(index, "marla", e.target.value)} />
                    <label>Sq Ft:</label>
                    <Input type="number" style={{ width: "100px", marginRight: "10px" }} value={own.foot} onChange={(e) => handleInputChange(index, "foot", e.target.value)} />
                  </div>
                ))}
              </div>


              {/* ---------------- SOIL-WISE DEDUCTION BLOCK (APPENDED) ---------------- */}
              <div style={{ marginTop: "30px" }}>
                <h3 className="font-medium" style={{ color: "green" }}>
                  Soil Wise Deduction
                </h3>

                <div style={{ width: "250px" }}>
                  <ReactSelect
                    isMulti
                    options={soilType.map(sl => ({
                      value: sl.soildetid,
                      label: sl.soil_name_e,
                      area_kanal: sl.area_kanal.toString(),
                      area_marla: sl.area_marla.toString(),
                    }))}
                    value={calcSoilTypes}
                    onChange={(options) => setCalcSoilTypes([...(options ?? [])])}
                    placeholder="Select soil types for calculation"
                    className="mt-2 text-sm"
                    required
                  />
                </div>

                {calcSoilTypes.length > 0 &&
                  calcSoilTypes.map((soil) => {
                    const val = {
                      kanal: soilCalcValues[soil.value]?.kanal ?? "0",
                      marla: soilCalcValues[soil.value]?.marla ?? "0",
                      foot: soilCalcValues[soil.value]?.foot ?? "0",
                    };

                    //   const rem = calculateSoilRemaining(soil.value);
                    return (
                      <div key={soil.value} style={{ border: "1px solid #ccc", padding: "15px", marginTop: "20px", borderRadius: "10px" }}>
                        <h4 style={{ fontWeight: "bold" }}>{soil.label} ({soil.area_kanal} Kanal , {soil.area_marla} Marla)</h4>
                        <div style={{ marginTop: "10px" }}>
                          <label>Kanal:</label>
                          <Input
                            type="number"
                            style={{ width: "100px", marginRight: "10px" }}
                            value={val.kanal}
                            onChange={(e) => handleAreaInputChange(soil.value, "kanal", e.target.value)}
                          />

                          <label>Marla:</label>
                          <Input
                            type="number" style={{ width: "100px", marginRight: "10px" }} value={val.marla} onChange={(e) => handleAreaInputChange(soil.value, "marla", e.target.value)} />

                          <label>Sq Ft:</label>
                          <Input type="number" style={{ width: "100px", marginRight: "10px" }} value={val.foot} onChange={(e) => handleAreaInputChange(soil.value, "foot", e.target.value)} />
                        </div>

                        {/* <div style={{ marginTop: "10px" }}>
                          <strong>Remaining for {soil.label}:</strong>
                          <p>
                            {rem.kanal} Kanal, {rem.marla} Marla, {rem.foot} SqFt
                          </p>
                        </div> */}
                      </div>
                    );
                  })}
              </div>

              <div style={{ marginTop: "20px" }}>
                <h4 style={{ color: "blue" }}>New Area (Urdu):</h4>
                <p>{urduArea}</p>

                <h4 style={{ color: "blue" }}>New Area (English):</h4>
                <p>{englishArea}</p>
              </div>
              {/* ---------------- END SOIL-WISE BLOCK ---------------- */}
            </div>
          </div>
        )}


        {/* Cultivator */}
        {/* <div>
          <Label>Select Seller (Cultivator):</Label>
          <ReactSelect options={cultivatorOptions} value={selectedCultivators} onChange={setSelectedCultivators} placeholder="Select cultivators..." className="mt-2" classNamePrefix="react-select" />
        </div> */}
        {/* {editCultivators.length > 0 && (strTypeSelected == "Kast_str" || strTypeSelected == "Both") && ( */}
        {(strTypeSelected == "Kast_str" || strTypeSelected == "Both") && (
          <div>
            <h3 style={{ fontWeight: "bold", color: "black" }}>Edit Cultivator</h3>
            {editCultivators.map((cultivator, index) => (
              <div key={index} style={{ padding: "15px", border: "1px solid #ccc", borderRadius: "10px", marginBottom: "10px" }}>
                <Label style={{ fontWeight: "bold" }}>Cultivators:</Label>
                <div style={{ display: "flex", gap: "10px", marginTop: "8px" }}>
                  <div>
                    <Input type="text" style={{ width: "300px" }} value={cultivator.name} onChange={(e) => handleInputChange(index, "name", e.target.value)} readOnly required />
                  </div>
                  <div>
                    <Input type="text" style={{ width: "100px" }} value={cultivator.share} onChange={(e) => handleInputChange(index, "share", e.target.value)} required />
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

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

        <div>
          <Label>New Khata Number</Label>
          <Input name="new_khata_no" required className="mt-1 w-full" value={newKhata} placeholder="Enter new khata" readOnly />
        </div>

        <div>
          <Label>New Khasra Number</Label>
          <Input name="new_khasra_no" placeholder="Enter new khasra if splitting" className="mt-1 w-full" value={newKhasra} readOnly required />
        </div>

        {/* Mutation Type */}
        <div>
          <Label>Mutation Type</Label>
          <ReactSelect
            options={mutType.map((mt) => ({ value: mt.mut_id, label: `${mt.mut_type_e}` }))}
            value={selectedMutType.id ? { value: selectedMutType.id, label: `${selectedMutType.no}` } : null}
            onChange={(option) => {
              if (!option) return;
              setSelectedMutType({ id: option.value, no: option.label });
            }}
            placeholder="Select Mutation Type"
            className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
            classNamePrefix="react-select"
            menuPlacement="auto"
            required
          />
        </div>

        <div>
          <Label>Mutation Number</Label>
          <Input name="mutation_number" required className="mt-1 w-full" />
        </div>

        <div>
          <Label>Mutation Date</Label>
          <Input type="date" name="mutation_date" required className="mt-1 w-full" />
        </div>

        <div>
          <Label>Area Kanal</Label>
          <Input type="number" step="0.01" name="area_kanal" className="mt-1 w-full" required />
        </div>
        <div>
          <Label>Area Marla</Label>
          <Input type="number" step="0.01" name="area_marla" className="mt-1 w-full" required />
        </div>

        {/* Soil Type (single - kept for mutation saving) */}
        <div>
          <Label>Qism Zameen (Soil Type)</Label>
          <ReactSelect
            options={soilType.map((sl) => ({ value: sl.soil_id, label: `${sl.soil_name_e}` }))}
            value={selectedSoilType.id ? { value: selectedSoilType.id, label: `${selectedSoilType.no}` } : null}
            onChange={(option) => {
              if (!option) return;
              setSelectedSoilType({ id: option.value, no: option.label });
            }}
            placeholder="Select Qism Zameen (Soil Type)"
            className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
            classNamePrefix="react-select"
            menuPlacement="auto"
            required
          />
        </div>

        <div>
          <Label>Patwari Name</Label>
          <Input name="patwari_name" placeholder="Enter Patwari Name" required className="mt-1 w-full" />
        </div>

        {/* <div className="col-span-1 md:col-span-2">
          <Label>Remarks (Column 12)</Label>
          <Textarea name="remarks" className="mt-1 w-full" required />
        </div> */}

        <div className="col-span-1 md:col-span-2 flex justify-center">
          <Button type="submit" className="w-full sm:w-auto">Save Mutation</Button>
        </div>
      </form>
    </>
  );
}
