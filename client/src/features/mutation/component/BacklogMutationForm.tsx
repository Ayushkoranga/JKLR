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
import { captureRejectionSymbol } from "events";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import { boolean, z, ZodError } from "zod";

interface BacklogMutationFormProps {
  districtId: string;
  tehsilId: string;
  villageId: string;
  mutationId?: number;
  onSuccess?: () => void;
}

type SelectOption = {
  value: string;
  label: string;
};

type Caste = {
  casteid: string;
  castename: string;
};

export default function BacklogMutationForm({
  districtId,
  tehsilId,
  villageId,
  mutationId,
  onSuccess,
}: BacklogMutationFormProps) {

  const { auth } = useAuth() as { auth: AuthType };
  const roles = auth?.roles ?? [];
  const isTehsildar = roles.includes("ROLE_TEHSILDAR");
  const isPatwari = roles.includes("ROLE_PATWARI");
  const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
  // Types
  type Khewats = { khewatno: string; khewatid: string };
  type Khatas = { khatano: string; khataid: string };
  type Khasras = { khasrano: string; khasraid: string };
  type SoilTypes = { soil_id: string; soil_name_e: string; soil_name_u: string, soildetid: string, area_kanal: number, area_marla: number, marabbaFoot: number };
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
  // const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string } | null>(null);
  const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string }[]>([]);

  const [editOwners, setEditOwners] = useState<{ foot: string; kanal: string; marabba: string; marla: string; name: string; share: string }[]>([]);
  const [cultivatorOptions, setCultivatorOptions] = useState<{ label: string; value: string }[]>([]);
  const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string }[]>([]);

  // const [editCultivators, setEditCultivators] = useState<{ name: string; share: string }[]>([]);

  const [editCultivators, setEditCultivators] = useState<{ name: string; originalShare: string; share: string; area_kanal: number; area_marla: number; marabba_foot: number; suffix: string , excludeCultivator: boolean;}[]>([]);

  const [originalKastString, setOriginalKastString] = useState("");
  const [mutationStatus, setMutationStatus] = useState("")

  // Deduction & area states
  // const [area, setArea] = useState({ kanal: 0, marla: 0, foot: 0 });
  // const urduArea = `کنال ${area.kanal} مرلہ ${area.marla} مربع فٹ ${area.foot}`;
  // const englishArea = `${area.kanal} Kanal ${area.marla} Marla ${area.foot} Sq Ft`;

  const getUrduArea = (ownerId: string) => {
    const a = areaByOwner[ownerId] || { kanal: 0, marla: 0, foot: 0 };
    return `کنال ${a.kanal} مرلہ ${a.marla} مربع فٹ ${a.foot}`;
  };

  const getEnglishArea = (ownerId: string) => {
    const a = areaByOwner[ownerId] || { kanal: 0, marla: 0, foot: 0 };
    return `${a.kanal} Kanal ${a.marla} Marla ${a.foot} Sq Ft`;
  };

  const [khasraArea, setKhasraArea] = useState<{ kanal: number, marla: number, marabbaFoot: number }>();

  const [caste, setCaste] = useState<Caste[]>([]);

  const casteOptions: SelectOption[] = caste.map(se => ({
    value: se.casteid,
    label: se.castename,
  }));

  const relationOptions: SelectOption[] = [
    { value: "S/o", label: "S/o" },
    { value: "D/o", label: "D/o" },
    { value: "W/o", label: "W/o" },
    { value: "Others", label: "Others" },
  ];

  // ---------- NEW: soil-wise calculation states ----------
  // separate multi-select for calculations (Option C)
  type SoilOption = {
    value: string;
    label: string;
    area_kanal: string;
    area_marla: string;
    marabbaFoot: string;
    soil_type_id: string
  };
  const [calcSoilTypes, setCalcSoilTypes] = useState<SoilOption[]>([]);

  // const [calcSoilTypes, setCalcSoilTypes] = useState<{ value: string; label: string; area_kanal: string; area_marla: string }[]>([]);
  // per-soil deduction values entered by user
  const [soilCalcValues, setSoilCalcValues] = useState<Record<string, { kanal: string; marla: string; foot: string }>>(
    {}
  );
  const [iskhewatUnderProcess, setIskhewatUnderProcess] = useState(false);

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

  const [khewatErrorMsg, setKhewatErrorMsg] = useState("")

  const fetchKhataByKhewat = async (khewatId: string) => {
    try {
      const param = { villageId: villageId, khewatId: khewatId };
      const response = await axiosPrivate.post("/api/v1/get-khata-by-khewat", await e(param));
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhata(result);
      }

      const param2 = {
        villageId,
        khewatId: Array.isArray(khewatId) ? khewatId : [khewatId]
      };

      const OwnerResponse = await axiosPrivate.post("/api/v1/get-khewat-data-by-khewat-id", await e(param2));
      if (OwnerResponse?.status === 200) {
        const ownerResult = JSON.parse(await d(OwnerResponse.data));
        //   console.log(ownerResult[0]?.khewat_status)
        if (ownerResult[0]?.khewat_status == "JAMABANDI_UNDER_PROCESS") {
          setIskhewatUnderProcess(true)
          setKhewatErrorMsg("The selected khewat record is under modification.")
        } else {
          isKhewatUnderProcessForMutation(khewatId)

          // setIskhewatUnderProcess(false)
          // setKhewatErrorMsg("")
        }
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


  const isKhewatUnderProcessForMutation = async (khewatId: string) => {
    try {
      const param = { khewatId: khewatId };
      const approvedMutationResponse = await axiosPrivate.post("/api/v1/get-approved-mutation-by-khewat-id", await e(param));
      if (approvedMutationResponse?.status === 200) {
        const approvedMutationResult = JSON.parse(await d(approvedMutationResponse.data));

        if (approvedMutationResult) {
          setIskhewatUnderProcess(false)
          setKhewatErrorMsg("")
        } else {
          setIskhewatUnderProcess(true)
          setKhewatErrorMsg("The selected khewat record is under mutation.")
        }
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

      setNewKhasra((prev) => {
        const base = prev.split("/")[0] || newKhasra;
        return `${base}/${khasra.no}`;
      });

      const param = { khasraId: khasra.id };
      const soilRes = await axiosPrivate.post("/api/v1/get-soil-by-khasra-id", await e(param));
      if (soilRes?.status === 200) {
        //  console.log("soilllllssss",JSON.parse(await d(soilRes.data)))
        setSoilType(JSON.parse(await d(soilRes.data)));
        setCalcSoilTypesByOwner({});
      }

      const khasraRes = await axiosPrivate.post("/api/v1/get-khasra-by-khasra-id", await e(param));
      if (khasraRes?.status === 200) {
        // console.log(JSON.parse(await d(khasraRes.data)))
        const kharsa = JSON.parse(await d(khasraRes.data));

        const data = {
          kanal: kharsa.areaKanal,
          marla: kharsa.areaMarla,
          marabbaFoot: kharsa.areaSqftMarabba
        }
        setKhasraArea(data)
      }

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

  const fetchCasteData = async () => {
    try {

      const response = await axiosPrivate.post("/api/v1/get-caste");

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        // console.log(result)
        setCaste(result)
      }
    } catch (error) {
      console.error("Failed to fetch mutation data:", error);
    }
  };

  const [isFieldsDisabled, setIsFieldsDisabled] = useState(false);

  const mutationData = async () => {
    try {

      setIsFieldsDisabled(true);
      const param = { mutationId: mutationId };
      const response = await axiosPrivate.post("/api/v1/get-backlog-mutation-by-mutation-id", await e(param));
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        // console.log("mutResult ", result)

        const khewatObj = {
          id: result?.mutData.oldKhewatId,
          no: result?.mutData.oldKhewatNo
        }

        fetchKhataByKhewat(result?.mutData.oldKhewatId);
        // fetchKhataByKhewat(result?.mutData.oldKhewatId);

        const khataObj = {
          id: result?.mutData.oldKhataId,
          no: result?.mutData.oldKhataNo
        }

        await handleKhataChange(result?.mutData.oldKhataId)

        // fetchKhasraByKhata(result?.mutData.oldKhataId,result?.mutData.oldKhataNo);

        const khasraObj = {
          id: result?.mutData.oldKhasraId,
          no: result?.mutData.oldKhasraNo
        }

        await handleKhasraChange(khasraObj);

        const seenPairs = new Set<string>();
        const selOwnerarr: { label: string; value: string }[] = [];
        const grouped: Record<string, SoilOption[]> = {};
        const dedSoils: dedSoilType[] = [];

        // Step 1: collect unique owners, soils, and deductions
        result?.dedSoilArea?.forEach((ow: any) => {
          const owner = ow.deductionFromOwner?.trim() || "Unknown Owner";
          const soilKey = `${owner}-${ow.soilTypeId}`;
          if (seenPairs.has(soilKey)) return;
          seenPairs.add(soilKey);

          if (!selOwnerarr.some((o) => o.value === owner)) {
            selOwnerarr.push({ label: owner, value: owner });
          }

          const soil: SoilOption = {
            value: ow.soilTypeId,
            label: ow.soilTypeName,
            area_kanal: ow.areaKanal,
            area_marla: ow.areaMarla,
            marabbaFoot: ow.areaSqftMarabba,
            soil_type_id: ow.soilTypeId,
          };

          if (!grouped[owner]) grouped[owner] = [];
          grouped[owner].push(soil);

          dedSoils.push({
            ownerId: owner,
            soilId: ow.soilTypeId,
            ded_kanal: ow.areaKanal,
            ded_marla: ow.areaMarla,
            ded_foot: ow.areaSqftMarabba,
            soil_type_name: ow.soilTypeName,
            soil_type_id: ow.soilTypeId,
          });
        });

        // Step 2: handle all owners together (not per soil)
        const parsedOwners = handleOwnerChange(selOwnerarr);

        // Step 3: compute remaining areas per owner
        parsedOwners.forEach((parsed) => {
          const totalK = parseFloat(parsed.kanal || "0");
          const totalM = parseFloat(parsed.marla || "0");
          const totalF = parseFloat(parsed.marabba || "0");

          const ownerDeductions = dedSoils.filter((d) => d.ownerId === parsed.name);
          const dedK = ownerDeductions.reduce((acc, d) => acc + parseFloat(d.ded_kanal || "0"), 0);
          const dedM = ownerDeductions.reduce((acc, d) => acc + parseFloat(d.ded_marla || "0"), 0);
          const dedF = ownerDeductions.reduce((acc, d) => acc + parseFloat(d.ded_foot || "0"), 0);

          // const kanalDiff = (totalK - dedK).toFixed(2);
          // const marlaDiff = (totalM - dedM).toFixed(2);
          // const footDiff = (totalF - dedF).toFixed(2);
          const ownerSqft = areaInSquareFoot(totalK, totalM, totalF);

          // ✅ convert deduction to sqft
          const deductSqft = areaInSquareFoot(dedK, dedM, dedF);

          // ✅ subtract
          const diffSqft = ownerSqft - deductSqft;

          // ✅ normalize (your fixed function)
          const normalized = normalizeLandUnits(0, 0, diffSqft);

          setAreaByOwner((prev) => ({
            ...prev,
            //[parsed.name]: { kanal: kanalDiff, marla: marlaDiff, foot: footDiff },
            [parsed.name]: { kanal: normalized.kanal.toString(), marla: normalized.marla.toString(), foot: normalized.marabba.toString() },
          }));

          setReplaceAreaByOwner(prev => {
            const exists = prev.some(item => item.old === parsed.name);

            const updatedItem = {
              old: parsed.name,
              //new: replaceAreaInOwnerString(parsed.name, parseFloat(kanalDiff), parseFloat(marlaDiff), parseFloat(footDiff))
              new: replaceAreaInOwnerString(parsed.name, normalized.kanal, normalized.marla, normalized.marabba)
            };

            return exists
              ? prev.map(item => (item.old === parsed.name ? updatedItem : item))
              : [...prev, updatedItem];
          });
        });


        setSelectedOwners(selOwnerarr);
        //  setCalcSoilTypesByOwner(grouped);
        setSoilCalcValuesByOwner(dedSoils);

        //  console.log("dedSoils  ",dedSoils)
        setNewConsolidateSoilArea(consolidateSoilWise(dedSoils).grandTotal);
        // getUpdatedCultivatorString(originalKastString);

        // console.log("grouped  ",editOwners)
        setCalcSoilTypesByOwner(grouped);
        setSelectedKhasra(khasraObj);
        setSelectedKhata(khataObj);
        setSelectedKhewat(khewatObj);
        setStrTypeSelected(result?.mutData.updateString)
        setSelectedOwners(selOwnerarr);
        // setOwners(result.newOwner)
        // console.log("grouped  ",result.newOwner)
        setOwners(
          result.newOwner.map((o: any) => ({
            ...o,
            caste_id: o.caste_id
          }))
        );
        setNewSoilAreas(result.mutSoilDet)

        const newSoilType = []
        result?.mutSoilDet?.map((ns) => {
          const nsObj = {
            id: ns.soilId,
            name: ns.soilName
          }
          newSoilType.push(nsObj)
        })

        // console.log(newSoilType)
        setSelectedSoilTypes(newSoilType)

        const mutTypeObj = {
          id: result?.mutData.mutationTypeId,
          no: result?.mutData.mutationType
        }
        setSelectedMutType(mutTypeObj)

        setMutationNumber(result?.mutData?.mutationNumber || "");
        // setMutationDate(result?.mutData?.mutationDate || "");

        if (result?.mutData?.mutationDate) {
          const [year, month, day] = result.mutData.mutationDate;
          const formattedDate = `${year}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
          setMutationDate(formattedDate);
        }
        // setPatwariName(result?.mutData?.patwariName)
        setNewKhata(result?.mutData?.newKhataNo)
        setNewKhasra(result?.mutData?.newKhasraNo)
        //setEditCultivators(result?.mutCultivators)
        setEditCultivators(
          (result?.mutCultivators ?? []).map((c: any) => ({
            ...c,
            excludeCultivator: c.excludeCultivator ?? false,
          }))
        );
        //console.log("result?.mutData?.status",result?.mutData?.status)
        setMutationStatus(result?.mutData?.status)

        const khataId = result.kh_khata_id; // or from props/state

        const parsedOptions = result?.mutCultivators.map((ns: any, index: number) => ({
          label: `Cultivator: ${ns.name}${ns.originalShare ? " [Share: " + ns.originalShare + "]" : ""
            }`,
          value: `${khataId}_${index}_${ns.name}`, // unique value
          isEdit: ns.isEdit, // keep the flag
        }));

        // console.log("parsedOptions", parsedOptions)
        // 2️⃣ Set all options
        setCultivatorOptions(parsedOptions || []);

        // 3️⃣ Set selected options — only those with isEdit === true
        const selected = parsedOptions?.filter((opt: any) => opt.isEdit === true) || [];
        setSelectedCultivators(selected);

        // console.log(parsedOptions);


      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  useEffect(() => {

    if (!isPatwari)
      setIsSubmitted(true)

    if (!!mutationId) {
      mutationData();
    } else {
      fetchMaxKhataAndKhasra();
    }
    //  console.log(mutationId)
    fetchKhewatByVillage();
    fetchOptions();
    fetchCasteData();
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

  // const NameShareParser = (entry: string) => {
  //   if (!entry) return [];

  //   return entry
  //     .split(",")
  //     .map((e) => e.trim())
  //     .filter(Boolean)
  //     .map((text) => {
  //       const original = text;

  //       // ---- SHARE ----
  //       const shareMatch = text.match(/(\d+\s*\/\s*\d+)/);
  //       const share = shareMatch ? shareMatch[1].replace(/\s+/g, "") : "";

  //       // ---- AREA (inside parentheses) ----
  //       const areaMatch = text.match(/\(([^)]+)\)/);

  //       let kanal = Number(0);
  //       let marla = Number(0);
  //       let sqft = Number(0);

  //       if (areaMatch) {
  //         const areaText = areaMatch[1];

  //         const k = areaText.match(/(\d+)\s*kanal/i);
  //         const m = areaText.match(/(\d+)\s*marla/i);
  //         const s = areaText.match(/(\d+)\s*sqft/i);

  //         kanal = k ? Number(k[1]) : 0;
  //         marla = m ? Number(m[1]) : 0;
  //         sqft = s ? Number(s[1]) : 0;
  //       }

  //       // ---- NAME ----
  //       let name = text;

  //       if (shareMatch) {
  //         name = name.substring(0, shareMatch.index).trim();
  //       }

  //       return {
  //         name,
  //         share,
  //         kanal,
  //         marla,
  //         sqft,
  //       };
  //     });
  // };

  // This function remove extra text from every sub-string
  const NameShareParser = (entry: string) => {
    if (!entry) return { cultivators: [] };

    const parts = entry
      .split(",")
      .map((p) => p.trim())
      .filter(Boolean);

    const cultivators = parts.map((p) => {
      // Match the first fraction in the substring
      const shareMatch = p.match(/\d+\s*\/\s*\d+/);

      let name = "";
      let share = "";
      let suffix = "";
      let kanal = 0;
      let marla = 0;
      let sqft = 0;

      if (shareMatch) {
        share = shareMatch[0].replace(/\s+/g, "");
        const idx = shareMatch.index ?? 0;
        name = p.substring(0, idx).trim();
        //  name = p.trim();
        suffix = p.substring(idx + share.length).trim();

        // Extract area info if present in parentheses
        const areaMatch = p.match(/\(([^)]+)\)/);
        if (areaMatch) {
          const areaText = areaMatch[1];
          const k = areaText.match(/(\d+)\s*kanal/i);
          const m = areaText.match(/(\d+)\s*marla/i);
          const s = areaText.match(/(\d+)\s*sqft/i);

          kanal = k ? Number(k[1]) : 0;
          marla = m ? Number(m[1]) : 0;
          sqft = s ? Number(s[1]) : 0;
        }
      } else {
        // if no share found, whole string is name, suffix empty
        name = p.trim();
        suffix = "";
      }

      return {
        name,
        share,
        suffix,
        kanal,
        marla,
        sqft,
      };
    });

    return { cultivators };
  };

  // This function remove extra text from the end of the string
  //    const NameShareParser = (entry: string) => {
  //   if (!entry) return { cultivators: [], suffix: "" };

  //   const shareRegex = /\d+\s*\/\s*\d+/g;
  //   let lastMatch: RegExpExecArray | null = null;
  //   let match;

  //   while ((match = shareRegex.exec(entry)) !== null) {
  //     lastMatch = match;
  //   }

  //   let suffix = "";
  //   let mainPart = entry;

  //   if (lastMatch) {
  //     const endIndex = lastMatch.index + lastMatch[0].length;
  //     suffix = entry.substring(endIndex).trim();
  //     mainPart = entry.substring(0, endIndex);
  //   }

  //   const parts = mainPart
  //     .split(",")
  //     .map((p) => p.trim())
  //     .filter(Boolean);

  //   const cultivators = parts.map((p) => {
  //     const shareMatch = p.match(/\d+\s*\/\s*\d+/);
  //     const share = shareMatch ? shareMatch[0].replace(/\s+/g, "") : "";

  //     const name = p.replace(shareMatch?.[0] ?? "", "").trim();

  //     return {
  //       name,
  //       share,
  //       kanal: 0,
  //       marla: 0,
  //       sqft: 0,
  //     };
  //   });

  //   return { cultivators, suffix };
  // };

  // original function
  // const NameShareParser = (entry: string) => {
  //   if (!entry) return [];

  //   const parts = entry
  //     .split(",")
  //     .map((p) => p.trim())
  //     .filter(Boolean);

  //   const parseSingle = (text: string) => {
  //     const original = text;

  //     // ---- SHARE ----
  //     const shareMatch = text.match(/(\d+\s*\/\s*\d+)/u);
  //     const share = shareMatch ? shareMatch[1].replace(/\s+/g, "") : "";

  //     // ---- AREA ----
  //     let kanal = 0;
  //     let marla = 0;
  //     let sqft = 0;

  //     const areaMatch = text.match(/\(([^)]+)\)/u);
  //     if (areaMatch) {
  //       const areaText = areaMatch[1];

  //       const k = areaText.match(/(\d+)\s*kanal/i);
  //       const m = areaText.match(/(\d+)\s*marla/i);
  //       const s = areaText.match(/(\d+)\s*sqft/i);

  //       kanal = k ? Number(k[1]) : 0;
  //       marla = m ? Number(m[1]) : 0;
  //       sqft = s ? Number(s[1]) : 0;
  //     }

  //     // ---- NAME ----
  //     let name = text
  //       .replace(/\([^)]*\)/g, " ") // remove area
  //       .replace(shareMatch?.[1] ?? "", " ")
  //       .replace(/[()\[\]]+/g, " ")
  //       .replace(/[-\s]+$/u, "")
  //       .trim();

  //     if (!name) name = original;

  //     return {
  //       name,
  //       share,
  //       kanal,
  //       marla,
  //       sqft,
  //     };
  //   };

  //   return parts.map(parseSingle);
  // };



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
    // Kanal = 5445 sqft, Marla = 272 sqft (based on earlier logic)
    return Math.max(0, (k || 0) * 5445 + (m || 0) * 272 + (f || 0));
  };

  const fromSqFt = (sq: number) => {
    if (isNaN(sq) || sq <= 0) return { kanal: 0, marla: 0, foot: 0 };
    const kanal = Math.floor(sq / 5445);
    sq = sq % 5445;
    const marla = Math.floor(sq / 272);
    sq = sq - marla * 272;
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

    if (field === "area_marla") {
      const n = Number(value);
      if (n > 19) value = "19";
    }
    // restrict marabba foot to max 271
    if (field === "marabba_foot") {
      const n = Number(value);
      if (n > 271) value = "271";
    }

     if (
      (field === "area_marla" || field === "marabba_foot" || field === "area_kanal") &&
      value === ""
    ) {
      value = 0;
    }
    // used for editCultivators currently and also earlier owner fields possibly
    setEditCultivators((prev) => prev.map((item, i) => (i === index ? { ...item, [field]: value } : item)));
  };

  // const removeOwner = (index: any) => {
  //   if (owners.length === 1) return alert("At least one owner is required!");
  //   setOwners((prev) => prev.filter((_, i) => i !== index));
  // };

  const [strTypeSelected, setStrTypeSelected] = useState("");

  //   const handleOwnerChange = (owners: { label: string; value: string }[]) => {
  //   const  parsed = owners.map((o) => {
  //       const parsedOwner = OwnerShareParser(o.label)[0];

  //       return {
  //         name: parsedOwner.name,
  //         kanal: parsedOwner.kanal,
  //         marla: parsedOwner.marla,
  //         marabba: parsedOwner.marabba,
  //         foot: parsedOwner.foot,
  //         share: parsedOwner.share,
  //       };
  //     });

  //     // console.log("parsed ", parsed)
  //     setEditOwners(parsed);
  //   };

  const handleOwnerChange = (owners: { label: string; value: string }[]) => {
    const parsed = owners.map((o) => {
      const parsedOwner = OwnerShareParser(o.label)[0];
      return {
        name: parsedOwner.name,
        kanal: parsedOwner.kanal,
        marla: parsedOwner.marla,
        marabba: parsedOwner.marabba,
        foot: parsedOwner.foot,
        share: parsedOwner.share,
      };
    });

    setEditOwners(parsed);
    return parsed; // immediate return if needed elsewhere
  };


  const [owners, setOwners] = useState([
    { name: "", caste_id: "", caste_name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "", area_kanal: 0, area_marla: 0, marabba_foot: 0 },
  ]);

  //const addNewOwner = () => setOwners((prev) => [...prev, { name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "" }]);

  // const handleChange = (index: number, field: any, value: any) => {
  //   const updatedOwners = [...owners];
  //   updatedOwners[index][field] = value;
  //   setOwners(updatedOwners);
  // };

  const addNewOwner = () => {
    setOwners(prev => {
      const next = [...prev, { name: "", caste_id: "", caste_name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "", area_kanal: 0, area_marla: 0, marabba_foot: 0 }];
      // Clear owner errors (optional)
      setErrors(prevErr => {
        const filtered = Object.fromEntries(Object.entries(prevErr).filter(([k]) => !k.startsWith("owner_")));
        return filtered as { [k: string]: string };
      });
      return next;
    });
  };

  const removeOwner = (index: number) => {
    if (owners.length === 1) {
      alert("At least one owner required");
      return;
    }
    const next = owners.filter((_, i) => i !== index);
    setOwners(next);
    // clear owner_* errors and revalidate next list
    setErrors(prev => {
      const filtered = Object.fromEntries(Object.entries(prev).filter(([k]) => !k.startsWith("owner_")));
      return filtered as { [k: string]: string };
    });
    validateOwnersArray(next);
  };


  const handleDeleteMutation = async () => {
    try {
        setIsSubmitted(true);
        const res = await axiosPrivate.post(
            "/api/v1/delete-backlog-mutation-by-mutation-id",await e({ mutationId: mutationId }),
            
        );
        if (res?.status === 200) {
            const result = JSON.parse(await d(res.data));
            if (result?.success) {
                toast.success(result?.message || "Mutation deleted successfully!");
                setTimeout(() => {
                        window.location.reload();
                }, 1000);
            } else {
                toast.error(result?.message || "Failed to delete mutation.");
                setIsSubmitted(false);
            }
        }
    } catch (error: any) {
        setIsSubmitted(false);
        toast.error("Failed to delete mutation.");
    }
  };

  const handleChange = (index: number, field: string, value: any) => {

    if (field === "area_marla") {
      const n = Number(value);
      if (n > 19) value = "19";
    }
    // restrict marabba foot to max 271
    if (field === "marabba_foot") {
      const n = Number(value);
      if (n > 271) value = "271";
    }

    if (
      (field === "area_marla" || field === "marabba_foot" || field === "area_kanal") &&
      value === ""
    ) {
      value = 0;
    }


    setOwners((prev) => {
      const next = [...prev];
      next[index] = { ...next[index], [field]: value };
      return next;
    });
  };

  const [areaByOwner, setAreaByOwner] = useState<
    Record<string, { kanal: string; marla: string; foot: string }>
  >({});

  const [newConsolidateSoilArea, setNewConsolidateSoilArea] = useState<{
    soilId: string;
    deducted_Kanal: number;
    deducted_Marla: number;
    deducted_Marabba: number;
  }>();

  const [replaceAreaByOwner, setReplaceAreaByOwner] = useState<{ old: string; new: string }[]>([]);
  const [isAreNegetive, setIsAreaNegetaive] = useState(false);

  const handleAreaInputChange = (
    ownerId: string,
    soilId: string,
    field: "kanal" | "marla" | "foot",
    value: string,
    soil_type_id: string,
    soil_type_name: string
  ) => {

    //  console.log(soil_type_id)
    //  editOwners.map((e)=>e.kanal)
    // console.log(calcSoilTypesByOwner)

    //restrict the inputs beyond the area of selected soils
    // const soilMeta = calcSoilTypesByOwner[ownerId]?.find(
    //   (x) => x.value === soilId
    // );

    // if (soilMeta) {
    //   const maxK = Number(soilMeta.area_kanal);
    //   const maxM = Number(soilMeta.area_marla);

    //   if (field === "kanal") {
    //     if (Number(value) > maxK) value = maxK.toString();
    //   }

    //   if (field === "marla") {
    //     if (Number(value) > maxM) value = maxM.toString();
    //   }
    // }
    // restriction end         

    // restrict marla to max 19 when existing soil marla > 19
    if (field === "marla") {
      const n = Number(value);
      if (n > 19) value = "19";
    }
    // restrict marabba foot to max 271
    if (field === "foot") {
      const n = Number(value);
      if (n > 271) value = "271";
    }

    const dedField =
      field === "kanal"
        ? "ded_kanal"
        : field === "marla"
          ? "ded_marla"
          : "ded_foot";

    setSoilCalcValuesByOwner(prev => {
      const exists = prev.some(e => e.ownerId === ownerId && e.soilId === soilId);

      let updatedList;

      if (exists) {
        updatedList = prev.map(e =>
          e.ownerId === ownerId && e.soilId === soilId
            ? { ...e, [dedField]: value }
            : e
        );
      } else {
        updatedList = [
          ...prev,
          {
            ownerId,
            soilId,
            ded_kanal: field === "kanal" ? value : "0",
            ded_marla: field === "marla" ? value : "0",
            ded_foot: field === "foot" ? value : "0",
            soil_type_id,
            soil_type_name
          }
        ];
      }

      const ownerSoils = updatedList.filter(e => e.ownerId === ownerId);

      const totalK = ownerSoils.reduce((s, e) => s + parseFloat(e.ded_kanal || "0"), 0);
      const totalM = ownerSoils.reduce((s, e) => s + parseFloat(e.ded_marla || "0"), 0);
      const totalF = ownerSoils.reduce((s, e) => s + parseFloat(e.ded_foot || "0"), 0);

      const owner = editOwners.find(x => x.name === ownerId);
      const ownerK = parseFloat(owner?.kanal || "0");
      const ownerM = parseFloat(owner?.marla || "0");
      const ownerF = parseFloat(owner?.marabba || "0");

      // const kanalDiff = (ownerK - totalK).toFixed(2);
      // const marlaDiff = (ownerM - totalM).toFixed(2);
      // const footDiff = (ownerF - totalF).toFixed(2);

      // ✅ Convert owner total to sqft
      const ownerSqft = areaInSquareFoot(ownerK, ownerM, ownerF);

      // ✅ Convert deducted total to sqft
      const deductSqft = areaInSquareFoot(totalK, totalM, totalF);

      // ✅ Subtract
      const diffSqft = ownerSqft - deductSqft;
      const normalized = normalizeLandUnits(0, 0, diffSqft);


      // const hasNegative = Number(kanalDiff) < 0 || Number(marlaDiff) < 0 || Number(footDiff) < 0;
      // if (hasNegative) {
      //   setIsAreaNegetaive(hasNegative)
      // } else {
      //   setIsAreaNegetaive(false)
      // }

      const hasNegative = diffSqft < 0;
      setIsAreaNegetaive(hasNegative);

      // setAreaByOwner(prevArea => ({
      //   ...prevArea,
      //   [ownerId]: {
      //     kanal: kanalDiff,
      //     marla: marlaDiff,
      //     foot: footDiff
      //   }
      // }));

      setAreaByOwner(prevArea => ({
        ...prevArea,
        [ownerId]: {
          kanal: normalized.kanal.toString(),
          marla: normalized.marla.toString(),
          foot: normalized.marabba.toString()
        }
      }));

      setReplaceAreaByOwner(prev => {
        const exists = prev.some(item => item.old === ownerId);

        const updatedItem = {
          old: ownerId,
          //new: replaceAreaInOwnerString(ownerId, parseFloat(kanalDiff), parseFloat(marlaDiff), parseFloat(footDiff))
          new: replaceAreaInOwnerString(ownerId, normalized.kanal, normalized.marla, normalized.marabba)
        };


        return exists
          ? prev.map(item => (item.old === ownerId ? updatedItem : item))
          : [...prev, updatedItem];
      });

      // attach it to the relevant record(s)
      updatedList = updatedList.map(e =>
        e.ownerId === ownerId
          //? { ...e, deductedStr: replaceAreaInOwnerString(ownerId, parseFloat(kanalDiff), parseFloat(marlaDiff), parseFloat(footDiff)) }
          ? { ...e, deductedStr:  replaceAreaInOwnerString(ownerId, normalized.kanal, normalized.marla, normalized.marabba) }
          : e
      );

      // console.log("updatedList ",updatedList)

      setNewConsolidateSoilArea(consolidateSoilWise(updatedList).grandTotal);
      //  console.log(consolidateSoilWise(updatedList))

      return updatedList;
    });
  };


  const replaceAreaInOwnerString = (ownerText: string, kanal: number, marla: number, foot: number): string => {
    if (!ownerText) return "";
    let updated = ownerText;
    updated = updated.replace(/\d+\s*kanal/i, `${kanal} kanal`);
    updated = updated.replace(/\d+\s*(marla|marala)/i, `${marla} marla`);
    updated = updated.replace(/\d+\s*(marabba|maraba)/i, `${foot} marabba`);
    return updated.trim();
  };

  const getOwnerString = () => {
    return owners
      .map((o) => {
        const relationPart = o.relation === "Others" && o.other_relation ? o.other_relation : o.relation;
        return `${o.name.trim()} ${relationPart} ${o.parentage.trim()} ${o.caste_name.trim()} ${o.address.trim()} ${o.share.trim()} (${o.area_kanal} kanal ${o.area_marla} marla ${o.marabba_foot} sqft)`;
      })
      .join(", ");
  };

  type ReplaceEntry = { old: string; new: string };

  const replaceOwnerSubstring = (original: string, pairs: ReplaceEntry[]): string => {
    if (!original || !pairs?.length) return original;

    let result = original;

    for (const { old, new: newVal } of pairs) {
      if (!old || !newVal) continue;

      const normalizedOld = old.trim();
      const normalizedNew = newVal.trim();

      // escape regex chars for safe matching
      const escapedOld = normalizedOld.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");

      const regex = new RegExp(`\\b${escapedOld}\\b`, "gi");
      result = result.replace(regex, normalizedNew);
    }

    return result;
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

  function consolidateSoilWise(values: any[]) {
    const soilMap: Record<string, any> = {
      TOTAL: {
        soilId: 'TOTAL',
        deducted_Kanal: 0,
        deducted_Marla: 0,
        deducted_Marabba: 0
      }
    };

    values.forEach(item => {
      const soilId = item.soilId;

      if (!soilMap[soilId]) {
        soilMap[soilId] = {
          soilId,
          deducted_Kanal: 0,
          deducted_Marla: 0,
          deducted_Marabba: 0
        };
      }

      const kanal = Number(item.ded_kanal || 0);
      const marla = Number(item.ded_marla || 0);
      const marabba = Number(item.ded_foot || 0);

      // Soil-wise sum
      soilMap[soilId].deducted_Kanal += kanal;
      soilMap[soilId].deducted_Marla += marla;
      soilMap[soilId].deducted_Marabba += marabba;

      // Grand total sum
      soilMap.TOTAL.deducted_Kanal += kanal;
      soilMap.TOTAL.deducted_Marla += marla;
      soilMap.TOTAL.deducted_Marabba += marabba;
    });

    return {
      soilWise: Object.values(soilMap).filter(v => v.soilId !== 'TOTAL'),
      grandTotal: soilMap.TOTAL
    };
  }


  const [isSubmitted, setIsSubmitted] = useState(false);
  const [isButtonClicked, setIsButtonClicked] = useState(false);
  const [errors, setErrors] = useState<{ [key: string]: string }>({});

  const cleanText = (value: string) =>
    value.replace(/\s+/g, " ").trim();

  // ---------- Submit (includes soil_wise_deductions) ----------
  const handleMutationEntrySubmit = async (ee: React.FormEvent<HTMLFormElement>) => {
    ee.preventDefault();
    try {
      const formData = new FormData(ee.currentTarget);
      const data: any = Object.fromEntries(formData.entries());

      const owner_str_label =
        (strTypeSelected === "Owner_str" || strTypeSelected === "Both")
          ? selectedOwners.map((o) => o.label).join(", ")
          : "";

      const kast_str_label =
        (strTypeSelected === "Kast_str" || strTypeSelected === "Both")
          ? (selectedCultivators?.map((c) => c.label).join(", ") || "")
          : "";

      const submitter = (ee.nativeEvent as SubmitEvent).submitter as HTMLButtonElement;
      const action = submitter?.value; // e.g. MUTATION_APPROVED
         
      // for validation 
      // Build Zod validation object
      const validationData = {
        khewat_id: selectedKhewat.id?.toString() || "",
        khata_id: selectedKhata.id?.toString() || "",
        khasra_id: selectedKhasra.id?.toString() || "",
        new_khata_no: newKhata || "",
        new_khasra_no: newKhasra || "",

        // 🔹 Mutation details
        mutation_number: mutationNumber,
        mutation_date: mutationDate,
        mutation_type: selectedMutType.no || "",
        officer_remark: officerRemark || "",

        // 🔹 Soil types (Qism Zameen)
        soil_types: selectedSoilTypes.map((s: any) =>
          s.id?.toString?.() ?? s.value?.toString?.() ?? ""
        ),

        // 🔹 Patwari
        // patwari_name: patwariName,
        owners,
        strTypeSelected,
        owner_str_label,
        kast_str_label,

      };

      // Validate with Zod schema
      var result = mutationSchema.safeParse(validationData);
         if(action === "MUTATION_CLARIFICATION_REQUIRED")
          result.success=true;
           
      if (!result.success) {
        const uiErrors = zodErrorToUIErrors(result.error);
        setErrors(uiErrors);
        toast.error("Validation failed", {
          description: "Please fix the errors before submitting.",
        });
        return;
      }

      // 🔍 Extra business validation: owner-wise soil deductions
      const ownerSoilOk = validateOwnerSoilDeductions();
      if (!ownerSoilOk) {
        return; // stop submit if owner/soil validation failed
      }

      const cultivatorOk = validateCultivatorShares();
      if (!cultivatorOk) {
        return; // stop submit if cultivator validation failed
      }

      const soilAreasOk = validateNewSoilAreas();
      if (!soilAreasOk) {
        return;
      }

      const newOwners = getOwnerString();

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
      //   data["soil_type"] = selectedSoilType.no;
      //  data["soil_type_id"] = selectedSoilType.id?.toString() || "NA";
      //  data["soil_wise_deductions"] = soilCalcValuesByOwner || "NA";

      //  data["owner_str"] = selectedOwners.map((ow => ow.label)) || "NA";
      // data["kast_str"] = selectedCultivators?.label || "NA";
      data["updated_kast_str"] = ['Kast_str', 'Both'].includes(strTypeSelected) ? getUpdatedCultivatorString(originalKastString) : "NA";
      data["new_owners"] = newOwners;
      data["mutation_nature"] = "TRANSACTIONAL";

      //  const originalOwnerStr = originalOwnerString;
      //   const oldOwnerStr = editOwners.map((e) => e.name);
      // const replacedOwnerStr = replaceAreaByOwner;

      //  console.log("replaceAreaByOwner ", replaceAreaByOwner)
      //  console.log("orig :", originalOwnerStr, "  old  ", oldOwnerStr, "  new  ", replacedOwnerStr)
      //  console.log("replacedOwnerStr  ", replacedOwnerStr)
      data["updated_owner_str"] = ['Owner_str', 'Both'].includes(strTypeSelected) ? replaceOwnerSubstring(originalOwnerString, replaceAreaByOwner) : "NA";
      data["new_owner_objects"] = JSON.stringify(owners);

      //  const consolidatedSoil = consolidateSoilWise(soilCalcValuesByOwner);
      data["individual_deductions"] = soilCalcValuesByOwner;
      // data["consolidate_deductions"] = newConsolidateSoilArea;
      data["updation_string"] = strTypeSelected;
      data["new_soil_area"] = newSoilAreas;
      data["old_khasra_area"] = khasraArea;
      // data["cultivators_object"] = editCultivators;
      data["cultivators_object"] = getModifiedCultivators();

      data["mutation_id"] = !!mutationId ? mutationId : 0;
      data["is_calculation_exceed_khasra"] = false;

      let totalNewkanal = Number(0);
      let totalNewMarla = Number(0);
      let totalNewMarabba = Number(0);
      newSoilAreas.map((c) => {
        totalNewkanal += Number(c.kanal) || 0;
        totalNewMarla += Number(c.marla) || 0;
        totalNewMarabba += Number(c.marabbaFoot) || 0;
      })


      const totalKhasraArea = areaInSquareFoot(
        khasraArea?.kanal,
        khasraArea?.marla,
        khasraArea?.marabbaFoot
      );

      const totalNewSoilSqft = areaInSquareFoot(
        totalNewkanal,
        totalNewMarla,
        totalNewMarabba
      );

      // if ((totalNewkanal > Number(khasraArea?.kanal)) || (totalNewMarla > Number(khasraArea?.marla))) {
      if ((totalNewSoilSqft > totalKhasraArea)) {
        data["is_calculation_exceed_khasra"] = true;
        //alert("New soil area should not exceeds the existing khasra area")
        // return;
      }

      const cleaned = selectedCultivators.map(c => ({
        ...c,
        label: cleanCultivatorName(c.label)
      }));
      const ownerSeller = soilCalcValuesByOwner.filter(e => e.ownerId).map(e => cleanText(`${e.ownerId}`)).join(",")
      // const kastSeller = getModifiedCultivators().filter(e => e.isEdited).map(e => cleanText(`${e.name} ${e.originalShare}`)).join(",");
      const kastSeller = cleaned.map(e => cleanText(`${e.label}`)).join(",");
      const seller = strTypeSelected == "Both" ? ownerSeller + "," + kastSeller : (strTypeSelected == "Owner_str" ? ownerSeller : kastSeller);

      data["seller"] = seller;
      data["buyer"] = newOwners;

      // const modified = getModifiedCultivators();
      // data["owner_selected_str"] =selectedOwners.map((o)=>{return `${o.label}`}).join(",")
      //   console.log("selectedCultivators ",kastSeller)
      // areaByOwner


      // console.log("soilCalcValuesByOwner:", soilCalcValuesByOwner);


      if (['Owner_str', 'Both'].includes(strTypeSelected) && action != "MUTATION_CLARIFICATION_REQUIRED" ) {
        const error = getAreaError(soilCalcValuesByOwner, newSoilAreas);
        if (error) {
          toast.error(error);
          return;
        }
      }

      var kanalGrandTotal = Number(0);
      var marlaGrandTotal = Number(0);
      var marabbaGrandTotal = Number(0);
      owners.map((owner) => {
        kanalGrandTotal += Number(owner.area_kanal) || 0;
        marlaGrandTotal += Number(owner.area_marla) || 0;
        marabbaGrandTotal += Number(owner.marabba_foot) || 0;
      })


      //console.log("newConsolidateSoilArea", newConsolidateSoilArea);
      const deductedTotals = normalizeLandUnits(
        newConsolidateSoilArea?.deducted_Kanal,
        newConsolidateSoilArea?.deducted_Marla,
        newConsolidateSoilArea?.deducted_Marabba
      );

      const newOwnerTotals = normalizeLandUnits(
        kanalGrandTotal,
        marlaGrandTotal,
        marabbaGrandTotal
      );

      const newSoilTotals = normalizeLandUnits(
        totalNewkanal,
        totalNewMarla,
        totalNewMarabba
      );

      // console.log("totdeductedTotalsals", deductedTotals);
      // console.log("newOwnerTotals", newOwnerTotals);
      // console.log("newSoilTotals", newSoilTotals);


      data["status"] = action;

      const newOwnersConsolidateShare = sumShares(owners);

      if (newOwnersConsolidateShare != 1 && action != "MUTATION_CLARIFICATION_REQUIRED") {
        toast.error("Sum of shares of new owners should be equal to 1")
        return;
      }

      if ((newOwnerTotals?.kanal != deductedTotals?.kanal || newOwnerTotals?.marla != deductedTotals?.marla || newOwnerTotals?.marabba != deductedTotals?.marabba) && ['Owner_str', 'Both'].includes(strTypeSelected) && action != "MUTATION_CLARIFICATION_REQUIRED") {
        toast.error("Total quantum of soil is not equal to deducted soil area")
        return;
      }

      if ((newOwnerTotals?.kanal != newSoilTotals?.kanal || newOwnerTotals?.marla != newSoilTotals?.marla || newOwnerTotals?.marabba != newSoilTotals?.marabba) && ['Kast_str', 'Both'].includes(strTypeSelected) && action != "MUTATION_CLARIFICATION_REQUIRED") {
        toast.error("Total quantum of new soil is not equal to the new owner soil area")
        return;
      }

      if (selectedCultivators.length === 0 && ['Kast_str', 'Both'].includes(strTypeSelected) && action != "MUTATION_CLARIFICATION_REQUIRED") {
        toast.error("Please select at least one cultivator");
        return;
      }

    // console.log("Submitting Mutation Data:", data);
      //console.log("action  ", action)

      setIsSubmitted(true); // disable form immediately
      setIsButtonClicked(true); //disable button 
      if (action == "MUTATION_SUBMITTED") {
        const res = await axiosPrivate.post("/api/v1/backlog-mutation-entry", await e({ mutation: data }));
        if (res?.status === 200) {
          const result = JSON.parse(await d(res.data));
          toast.success(result?.message || "Mutation saved successfully!");
          // optionally call onSuccess
          onSuccess?.();
        }
      } else {

        const res = await axiosPrivate.post("/api/v1/edit-backlog-mutation", await e({ mutation: data }));
        if (res?.status === 200) {
          const result = JSON.parse(await d(res.data));
          toast.success(result?.message || "Mutation updated successfully!");

          // Reload after 2 seconds (2000 milliseconds)
          setTimeout(() => {
            window.location.reload();
          }, 1000);
        }
      }


    } catch (error: any) {
      setIsSubmitted(false);
      console.error("Mutation Save Failed:", error);
      if (error.response?.status === 429) {
        toast.error(error?.response.data || "Too many requests. Try again later.");
      } else {
        toast.error(error?.response.data);
      }
    }
  };


  // function normalizeLandUnits(kanal = 0, marla = 0, marabba = 0) {
  //   kanal = Number(kanal) || 0;
  //   marla = Number(marla) || 0;
  //   marabba = Number(marabba) || 0;

  //   // Convert marla to kanal
  //   if (marla >= 20) {
  //     const extraKanal = Math.floor(marla / 20);
  //     kanal += extraKanal;
  //     marla = marla % 20;
  //   }

  //   return {
  //     kanal,
  //     marla,
  //     marabba
  //   };
  // }

  function normalizeLandUnits(kanal = 0, marla = 0, marabba = 0) {
    kanal = Number(kanal) || 0;
    marla = Number(marla) || 0;
    marabba = Number(marabba) || 0;

    // 1 Kanal = 20 Marla, 1 Marla = 272 sqft → 1 Kanal = 5440 sqft
    const totalSqft = (kanal * 5440) + (marla * 272) + marabba;

    // Step 2: Convert back to Kanal / Marla / Marabba
    // const normalizedKanal = Math.floor(totalSqft / 5440);
    // const remainAfterKanal = totalSqft % 5440;
    // const normalizedMarla = Math.floor(remainAfterKanal / 272);
    // const normalizedMarabba = remainAfterKanal % 272;
    const sign = totalSqft < 0 ? -1 : 1;
    let absSqft = Math.abs(totalSqft);

    const normalizedKanal = Math.floor(absSqft / 5440);
    absSqft = absSqft % 5440;

    const normalizedMarla = Math.floor(absSqft / 272);
    const normalizedMarabba = absSqft % 272;

    return {
      kanal: normalizedKanal * sign,
      marla: normalizedMarla * sign,
      marabba: normalizedMarabba * sign
    };
  }


  function areaInSquareFoot(kanal = 0, marla = 0, marabba = 0) {
    kanal = Number(kanal) || 0;
    marla = Number(marla) || 0;
    marabba = Number(marabba) || 0;

    // 1 Kanal = 20 Marla, 1 Marla = 272 sqft → 1 Kanal = 5440 sqft
    const totalSqft = (kanal * 5440) + (marla * 272) + marabba;
    return totalSqft;
  }

  type OwnerShare = {
    share: string | number | null | undefined;
  };

  function sumShares(owners: OwnerShare[]): number | string {
    const gcd = (a: number, b: number): number =>
      b === 0 ? Math.abs(a) : gcd(b, a % b);

    let numerator = 0;
    let denominator = 1;

    for (const owner of owners) {
      if (!owner?.share) continue;

      let num = 0;
      let den = 1;

      if (typeof owner.share === "string" && owner.share.includes("/")) {
        const parts = owner.share.split("/").map(Number);
        if (parts.length === 2 && parts[1] !== 0) {
          [num, den] = parts;
        }
      } else {
        num = Number(owner.share) || 0;
      }

      // a/b + c/d = (ad + bc) / bd
      numerator = numerator * den + num * denominator;
      denominator *= den;

      // Reduce immediately to prevent overflow growth
      const divisor = gcd(numerator, denominator);
      numerator /= divisor;
      denominator /= divisor;
    }

    return denominator === 1 ? numerator : `${numerator}/${denominator}`;
  }



  const getAreaError = (
    deductions: {
      soil_type_id: string;
      soil_type_name: string;
      ded_kanal: string;
      ded_marla: string;
      ded_foot: string;
    }[],
    soils: {
      soilId: string;
      soilName: string;
      kanal: string;
      marla: string;
      marabbaFoot: string;
    }[]
  ) => {
    // ---- aggregate deductions by soil ----
    const totals: Record<
      string,
      { kanal: number; marla: number; foot: number; name: string }
    > = {};

    for (const d of deductions) {
      if (!totals[d.soil_type_id]) {
        totals[d.soil_type_id] = {
          kanal: 0,
          marla: 0,
          foot: 0,
          name: d.soil_type_name,
        };
      }

      totals[d.soil_type_id].kanal += Number(d.ded_kanal);
      totals[d.soil_type_id].marla += Number(d.ded_marla);
      totals[d.soil_type_id].foot += Number(d.ded_foot);
    }

    // ---- create soil master lookup ----
    const soilMap = new Map(
      soils.map(s => [s.soilId, s])
    );

    // check for extra deduction soils
    for (const soilId in totals) {
      if (!soilMap.has(soilId)) {
        return `Extra soil deduction found: ${totals[soilId].name}`;
      }
    }

    // ---- compare areas ----
    for (const soil of soils) {
      const total = totals[soil.soilId];

      if (!total) {
        return `Soil missing: ${soil.soilName}`;
      }

      //  console.log("soil ",soil);
      //    console.log("total ",total);
      //   console.log(normalizeLandUnits(total.kanal,total.marla,total.foot));

      const finalTotal = normalizeLandUnits(total.kanal, total.marla, total.foot,);

      if (
        finalTotal.kanal !== Number(soil.kanal) ||
        finalTotal.marla !== Number(soil.marla) ||
        finalTotal.marabba !== Number(soil.marabbaFoot)
      ) {
        return `Area of deducted soil '${soil.soilName}' is not matching with new soil area`;
      }
    }

    return ""; //all good
  };




  const cleanCultivatorName = (label: string) => {
    return label
      .replace(/^Cultivator:\s*/i, "")   // remove "Cultivator:"
      .replace(/\s*\[.*?\]\s*$/, "")     // remove "[Share: ...]"
      .trim();
  };

  const getModifiedCultivators = () => {
    return editCultivators.map(c => {
      const isEdited = c.share !== c.originalShare;
      return {
        name: c.name,
        originalShare: c.originalShare,
        editedShare: c.share,
        area_kanal: c.area_kanal,
        area_marla: c.area_marla,
        marabba_foot: c.marabba_foot,
        isEdited: isEdited,
        suffix: c.suffix,
        excludeCultivator: c.excludeCultivator, 
      };
    });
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
        setOriginalKastString(result2[0].kast_str)
        // console.log("result2[0].kast_str ", result2[0].kast_str)
        const parsedOptions = result2.flatMap((item: any) => {
          const nameShareArray = NameShareParser(item.kast_str); // returns array of {name, share}
          // console.log("nameShareArray ", nameShareArray)
          //  setEditCultivators(nameShareArray);
          const unifiedArray = nameShareArray.cultivators.map((c) => ({
            name: c.name,
            originalShare: c.share, // store original
            share: c.share,
            area_kanal: c.kanal,
            area_marla: c.marla,
            marabba_foot: c.sqft,
            suffix: c.suffix,
            excludeCultivator: false,
          }));
          // console.log("unifiedArray ", unifiedArray)
          setEditCultivators(unifiedArray);


          return nameShareArray.cultivators.map((ns: any, index: number) => ({
            label: `Cultivator: ${ns.name}${ns.share ? " [Share: " + ns.share + "]" : ""}`,
            value: `${item.kh_khata_id}_${index}_${ns.name}`, // ✅ UNIQUE
          }));
        });

        //  console.log(parsedOptions);

        // ✅ Set fetched owners as options
        setCultivatorOptions(parsedOptions);

        // ✅ Reset selected owners (so dropdown shows placeholder)
        setSelectedCultivators([]);
        //  console.log(parsedOptions)

      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
    // You can fetch data, update other state, etc.
  };

  const [calcSoilTypesByOwner, setCalcSoilTypesByOwner] = useState<Record<string, SoilOption[]>>({});

  type dedSoilType = {
    ownerId: string;
    soilId: string;
    ded_kanal: string;
    ded_marla: string;
    ded_foot: string;
    soil_type_name: string;
    soil_type_id: string;
  }
  const [soilCalcValuesByOwner, setSoilCalcValuesByOwner] = useState<dedSoilType[]>([]);

  // Instead of single selected soil, now store an array
  const [selectedSoilTypes, setSelectedSoilTypes] = useState<
    { id: string; name: string,soilDetId:string }[]
  >([]);

  const [newSoilAreas, setNewSoilAreas] = useState<
    { soilId: string; soilName: string; kanal: string; marla: string, marabbaFoot: string,soilDetId:string }[]
  >([]);


  const handleMultiSoilSelect = (options: any) => {
    if (!options) {
      setSelectedSoilTypes([]);
      setNewSoilAreas([]);
      return;
    }

    const selected = options.map((o: any) => ({ id: o.value, name: o.label ,soilDetId:o.soilDetId}));
    setSelectedSoilTypes(selected);

    setNewSoilAreas((prev) => {
      const updated = [...prev];

      selected.forEach((s: any) => {
        const exists = updated.some((p) => p.soilId === s.id);
        if (!exists) {
          updated.push({
            soilId: s.id,
            soilName: s.name,
            kanal: "0",
            marla: "0",
            marabbaFoot: "0",
            soilDetId:s.soilDetId
          });
        }
      });

      return updated.filter((a) =>
        selected.some((s: any) => s.id === a.soilId)
      );
    });
  };

  const updateSoilArea = (soilId: string, field: "kanal" | "marla" | "marabbaFoot", value: string) => {
    // restrict marla to max 19
    if (field === "marla") {
      const n = Number(value);
      if (n > 19) value = "19";
    }
    // restrict marabba foot to max 271
    if (field === "marabbaFoot") {
      const n = Number(value);
      if (n > 271) value = "271";
    }

    setNewSoilAreas((prev) =>
      prev.map((s) =>
        s.soilId === soilId
          ? { ...s, [field]: value === "" ? 0 : Number(value) }
          : s
      )
    );
  };

  const [mutationNumber, setMutationNumber] = useState("");
  const [mutationDate, setMutationDate] = useState("");
  //const [patwariName, setPatwariName] = useState("");
  const [officerRemark, setOfficerRemark] = useState("");



  //validation starts here 

  // ---------- ownerSchema ----------
  const ownerSchema = z
    .object({
      name: z.string()
        .trim()
        .min(1, "Please enter owner name")
        .regex(/^[\p{L}\s]+$/u, "Owner name can't be empty and must contain letters only"),

      relation: z.enum(["S/o", "D/o", "W/o", "Others"]),

      other_relation: z.string().trim().optional(),

      parentage: z.coerce.string()
        .trim()
        .min(1, "Please enter parentage"),

      caste_id: z.coerce.string()
        .trim()
        .min(1, "Please select caste"),

      address: z.string()
        .trim()
        .min(1, "Please enter address"),

      share: z.string()
        .trim()
        .min(1, "Please enter share (e.g., 1/2)")
        .regex(/^\d+\/\d+$/, "Share must be in format (eg. 1/2)")
        .refine((val) => {
          const [numStr, denStr] = val.split("/");
          const num = Number(numStr);
          const den = Number(denStr);
          return num >= 1 && den >= 1 && den <= 9999 && num <= den;
        }, { message: "Invalid share entered" }),

      // 👇 IMPORTANT: use coerce.string()
      // area_kanal: z.coerce.string().trim().optional(),
      // area_marla: z.coerce.string().trim().optional(),
      // marabba_foot: z.coerce.string().trim().optional(),
    })
    .superRefine((o, ctx) => {
      // Relation validation
      if (o.relation === "Others" && !o.other_relation?.trim()) {
        ctx.addIssue({
          path: ["other_relation"],
          code: z.ZodIssueCode.custom,
          message: "Please enter owner relation",
        });
      }

      // Convert area fields to numbers safely
      // const kanal = o.area_kanal?.trim() ? Number(o.area_kanal) : 0;
      // const marla = o.area_marla?.trim() ? Number(o.area_marla) : 0;
      // const foot = o.marabba_foot?.trim() ? Number(o.marabba_foot) : 0;

      // Add error ONLY if all fields are zero
      // if (kanal === 0 && marla === 0 && foot === 0) {
      //   ["area_kanal", "area_marla", "marabba_foot"].forEach((field) => {
      //     ctx.addIssue({
      //       path: [field],
      //       code: z.ZodIssueCode.custom,
      //       message: "At least one area value is required",
      //     });
      //   });
      // }
      // ELSE case: do nothing
      // Zod will automatically remove errors from all fields when any value is non-zero
    });

  const cultivatorSchema = z.object({
    // selectedCultivators: z.array(z.string()).min(1, "Please select at least one cultivator"),
    name: z.string().trim().min(1),
    share: z.string()
      .trim()
      .min(1, "Please enter share (e.g., 1/2)")
      .regex(/^\d+\/\d+$/, "Share must be in format like 1/2")
      .refine((val) => {
        if (val === "" || !/^\d+\/\d+$/.test(val)) return true;
        const [numStr, denStr] = val.split("/");
        const num = Number(numStr);
        const den = Number(denStr);
        return num >= 1 && den >= 1 && den <= 9999 && num <= den;
      }, {
        message: "Invalid share entered"
      }),
  });


  const validateCultivatorShares = (): boolean => {
    if (!(strTypeSelected === "Kast_str" || strTypeSelected === "Both")) {
      return true;
    }
    if (editCultivators.length === 0) return true;

    // clear old errors for cultivator shares
    setErrors(prev => {
      const clone: { [k: string]: string } = {};
      for (const [key, val] of Object.entries(prev)) {
        if (!key.startsWith("cultivator_")) clone[key] = val;
      }
      return clone;
    });

    const newErrors: { [k: string]: string } = {};

    editCultivators.forEach((c, index) => {

      if (c.excludeCultivator) {
        return;
      }
      const res = cultivatorSchema.safeParse(c);

      if (!res.success) {
        for (const issue of res.error.errors) {
          if (issue.path[0] === "share") {
            newErrors[`cultivator_${index}_share`] = issue.message;
          }
        }
      }
    });


    if (Object.keys(newErrors).length > 0) {
      setErrors(prev => ({ ...prev, ...newErrors }));
      toast.error("Validation failed", {
        description: "Please fix cultivator shares before submitting.",
      });
      return false;
    }

    return true;
  };


  const updateTypeSchema = z.enum(["Owner_str", "Kast_str", "Both"]);
  const mutationBaseSchema = z.object({
    khewat_id: z.string().min(1, "Please select Khewat number"),
    //strTypeSelected: z.enum(["Owner_str", "Kast_str", "Both"]),

    strTypeSelected: updateTypeSchema
      .or(z.literal(""))
      .refine((val) => val !== "", {
        message: "Please select where to update (Owner / Cultivator / Both)",
      }),

    owner_str_label: z.string().optional().transform((s) => (s ? s.trim() : "")),
    khata_id: z.string()
      .trim()
      .min(1, "Please select Khata number"),

    khasra_id: z.string()
      .trim()
      .min(1, "Please select Khasra number"),
    kast_str_label: z.string().optional().transform((s) => (s ? s.trim() : "")),

    mutation_number: z.string()
      .trim()
      .min(1, "Please enter mutation number")
      .regex(/^[\p{L}\p{N} ]+$/u, "Mutation number can't be empty."),
    mutation_date: z.string().min(1, "Please enter mutation date").trim(),
    mutation_type: z.string().min(1, "Please select mutation type").trim(),
    new_khata_no: z.string()
      .trim()
      .min(1, "New Khata number is required"),
    new_khasra_no: z.string()
      .trim()
      .min(1, "New Khasra number is required"),
    soil_types: z.array(z.string())
      .min(1, "Please select at least one soil type"),

    // patwari_name: z.string()
    //   .trim()
    //   .min(1, "Please enter patwari name")
    //   .regex(/^[\p{L}\s]+$/u, "Patwari name can't be empty and must contain letters only"),
    officer_remark: z.string().trim().min(1, "Please enter remark"),

    owners: z.array(ownerSchema).min(1, "Please add at least one owner"),
  });

  const mutationSchema = mutationBaseSchema.superRefine((data, ctx) => {
    if (data.strTypeSelected === "Owner_str" || data.strTypeSelected === "Both") {
      if (!data.owner_str_label) {
        ctx.addIssue({
          path: ["owner_str_label"],
          code: z.ZodIssueCode.custom,
          message: "Please select owner name",
        });
      }
    }

  });

  const mutationPartialSchema = mutationBaseSchema.partial();

  // reuse your keyMap and zodErrorToUIErrors (ensure they exist inside component scope)
  const keyMap: { [k: string]: string } = {
    khewat_id: "khewat_number",
    khata_id: "khata_number",
    khasra_id: "khasra_number",
    owner_str_label: "owner_name",
    kast_str_label: "cultivator_name",
    mutation_number: "mutation_number",
    mutation_date: "mutation_date",
    mutation_type: "mutation_type",
    // patwari_name: "patwari_name",
    new_khata_no: "new_khata_no",
    new_khasra_no: "new_khasra_no",
    soil_types: "soil_types",

    strTypeSelected: "update_in",
    officer_remark: "officer_remark",

  };

  function validateFieldLive(fieldName: string, value: any, extra?: any) {
    const partial: any = { [fieldName]: value ?? "" };

    // include contextual fields for conditional refinements if provided
    if (extra?.strTypeSelected) partial.strTypeSelected = extra.strTypeSelected;
    if (extra?.khewat_id) partial.khewat_id = extra.khewat_id;
    if (extra?.khata_id) partial.khata_id = extra.khata_id;
    if (extra?.owner_str_label) partial.owner_str_label = extra.owner_str_label;
    if (extra?.kast_str_label) partial.kast_str_label = extra.kast_str_label;

    // clear existing error for this field key
    const uiKey = keyMap[String(fieldName)] ?? String(fieldName);
    setErrors(prev => {
      const clone = { ...prev };
      delete clone[uiKey];
      return clone;
    });

    const res = mutationPartialSchema.safeParse(partial);
    if (!res.success) {
      const uiErrors = zodErrorToUIErrors(res.error);
      setErrors(prev => ({ ...prev, ...uiErrors }));
    }
  }

  // Convert ZodError to UI errors (safe & defensive)
  function zodErrorToUIErrors(err: ZodError) {
    const uiErrors: { [key: string]: string } = {};
    for (const issue of err.errors) {
      const path = issue.path;
      if (!path || path.length === 0) continue;
      if (path[0] === "owners" && typeof path[1] === "number") {
        const idx = path[1] as number;
        const field = String(path[2] ?? "");
        uiErrors[`owner_${idx}_${field}`] = issue.message;
        continue;
      }
      const uiKey = keyMap[String(path[0])] ?? String(path.join("_"));
      uiErrors[uiKey] = issue.message;
    }
    return uiErrors;
  }

  function validateOwnerFieldLive(index: number, field: string, value: any) {
    const orig = owners[index];
    if (!orig) return;

    const candidate = { ...orig, [field]: value };

    // clear previous specific owner_<index>_<field> error immediately
    setErrors(prev => {
      const filtered = Object.fromEntries(
        Object.entries(prev).filter(([k]) => (k !== `owner_${index}_${field}`))
      );
      return filtered as { [k: string]: string };
    });

    const res = ownerSchema.safeParse(candidate);
    if (!res.success) {
      const ownerUI: { [k: string]: string } = {};
      for (const issue of res.error.errors) {
        const fld = String(issue.path[0] ?? "");
        ownerUI[`owner_${index}_${fld}`] = issue.message;
      }
      setErrors(prev => ({ ...prev, ...ownerUI }));
    }
  }


  // Validate all owners at once (use on submit or when removing owners)
  function validateOwnersArray(list?: typeof owners) {
    const arr = list ?? owners;

    // clear owner_* errors
    setErrors((prev) => {
      const filtered = Object.fromEntries(Object.entries(prev).filter(([k]) => !k.startsWith("owner_")));
      return filtered as { [k: string]: string };
    });

    const allOwnerErrors: { [k: string]: string } = {};
    arr.forEach((owner, idx) => {
      const res = ownerSchema.safeParse(owner);
      if (!res.success) {
        for (const issue of res.error.errors) {
          const field = String(issue.path[0] ?? "");
          allOwnerErrors[`owner_${idx}_${field}`] = issue.message;
        }
      }
    });

    if (Object.keys(allOwnerErrors).length > 0) {
      setErrors((prev) => ({ ...prev, ...allOwnerErrors }));
    }
  }


  // 🔍 Extra validation: owner-wise SOIL deductions
  const validateOwnerSoilDeductions = (): boolean => {
    // Only when Owner side is being updated
    if (!(strTypeSelected === "Owner_str" || strTypeSelected === "Both")) {
      return true;
    }

    if (selectedOwners.length === 0) {
      return true;
    }

    // Clear previous sale_owner_* errors
    setErrors((prev) => {
      const clone: { [k: string]: string } = {};
      Object.entries(prev).forEach(([key, value]) => {
        if (!key.startsWith("sale_owner_")) clone[key] = value;
      });
      return clone;
    });

    const newErrors: { [k: string]: string } = {};

    selectedOwners.forEach((owner, index) => {
      const ownerId = owner.value;

      // 1️⃣ Prefilled base area for this owner
      // IMPORTANT: editOwners[idx] corresponds to selectedOwners[idx]
      const base = editOwners[index];
      const ownerK = parseFloat(base?.kanal ?? "0") || 0;
      const ownerM = parseFloat(base?.marla ?? "0") || 0;
      const ownerF = parseFloat(base?.marabba ?? "0") || 0;

      // 2️⃣ All SOIL deductions for this owner
      const ownerSoils = soilCalcValuesByOwner.filter(
        (s) => s.ownerId === ownerId
      );

      const totalK = ownerSoils.reduce(
        (sum, s) => sum + (parseFloat(s.ded_kanal || "0") || 0),
        0
      );
      const totalM = ownerSoils.reduce(
        (sum, s) => sum + (parseFloat(s.ded_marla || "0") || 0),
        0
      );
      const totalF = ownerSoils.reduce(
        (sum, s) => sum + (parseFloat(s.ded_foot || "0") || 0),
        0
      );

      // 3️⃣ Must enter something > 0 in at least one of Kanal/Marla/Ft
      const totalSum = totalK + totalM + totalF;
      if (ownerSoils.length === 0 || totalSum <= 0) {
        newErrors[`sale_owner_${index}_area`] =
          `Please enter soil-wise deduction (Kanal / Marla / Sq Ft) for ${owner.label}. ` +
          `All three values cannot be zero.`;
        return;
      }

      // 4️⃣ Deduction must not exceed original area (compare in sq ft)
      // const originalSq = toSqFt(ownerK, ownerM, ownerF);
      // const dedSq = toSqFt(totalK, totalM, totalF);

      // if (dedSq > originalSq) {
      //   newErrors[`sale_owner_${index}_area`] =
      //     `Total soil deduction for ${owner.label} cannot be more than their original area ` +
      //     `(${ownerK} Kanal, ${ownerM} Marla, ${ownerF} Sq Ft).`;
      //   return;
      // }

      // 5️⃣ (Extra guard) Dimension-wise: each total cannot exceed prefilled
      // if (totalK > ownerK || totalM > ownerM || totalF > ownerF) {
      //   newErrors[`sale_owner_${index}_area`] =
      //     `For ${owner.label}, total deducted Kanal/Marla/Sq Ft must not exceed the prefilled values.`;
      // }
    });

    if (Object.keys(newErrors).length > 0) {
      setErrors((prev) => ({ ...prev, ...newErrors }));
      toast.error("Soil deduction validation failed", {
        description: "Please check owner-wise soil deduction values.",
      });
      return false;
    }

    return true;
  };


  // 🔍 Extra validation for Qism Zameen – newSoilAreas
  const validateNewSoilAreas = (): boolean => {
    // If no soil types selected, nothing to validate
    if (!newSoilAreas || newSoilAreas.length === 0) {
      return true;
    }

    // clear previous new_soil_* errors
    setErrors(prev => {
      const clone: { [k: string]: string } = {};
      for (const [key, val] of Object.entries(prev)) {
        if (!key.startsWith("new_soil_")) clone[key] = val;
      }
      return clone;
    });

    const newErrors: { [k: string]: string } = {};

    newSoilAreas.forEach((soilRow, index) => {
      const k = parseFloat(soilRow.kanal || "0") || 0;
      const m = parseFloat(soilRow.marla || "0") || 0;
      const f = parseFloat(soilRow.marabbaFoot || "0") || 0;

      const total = k + m + f;

      // Rule: Kanal/Marla/SqFt can't ALL be zero or empty
      if (total <= 0) {
        newErrors[`new_soil_${index}_area`] =
          `Please enter area for soil type "${soilRow.soilName}". ` +
          `Kanal / Marla / Sq Ft cannot all be zero.`;
      }
    });

    if (Object.keys(newErrors).length > 0) {
      setErrors(prev => ({ ...prev, ...newErrors }));
      toast.error("Soil area validation failed", {
        description: "Please check Qism Zameen (Soil Type) areas.",
      });
      return false;
    }

    return true;
  };



  // key disable fields when submitted

  const restrictInputKeys = (
    e: React.KeyboardEvent<HTMLInputElement>,
    type: "number" | "number-with-character" | "text-with-symbols" | "share" | "name" | "custom"
  ) => {
    const key = e.key;
    const input = e.currentTarget;
    const value = input.value;
    const cursorPos = input.selectionStart || 0;

    // Always allow navigation & editing keys
    const navKeys = ["Backspace", "Delete", "Tab", "Enter", "ArrowLeft", "ArrowRight", "ArrowUp", "ArrowDown", "Home", "End"];
    if (navKeys.includes(key)) return;
    if ((e.ctrlKey || e.metaKey) && ["a", "c", "v", "x"].includes(key.toLowerCase())) return;

    switch (type) {
      case "number":
        if (!/[0-9]/.test(key)) e.preventDefault();
        break;

      case "number-with-character":
        if (!/^[\p{L}\p{N} ]+$/u.test(key)) e.preventDefault();
        break;

      case "text-with-symbols":
        if (!/[a-zA-Z0-9 ]/.test(key) && !["/", "_", "-", ",", ".", "'"].includes(key)) {
          e.preventDefault();
        }
        break;

      case "name":
        if (!/[a-zA-Z\s]/.test(key)) e.preventDefault();
        break;

      case "share": {
        if (!/[0-9/]/.test(key)) {
          e.preventDefault();
          return;
        }

        // 1. Block "/" at the very beginning
        if (key === "/" && cursorPos === 0) {
          e.preventDefault();
          return;
        }

        // 2. Block second "/"
        if (key === "/" && value.includes("/")) {
          e.preventDefault();
          return;
        }

        // Simulate what the input will look like after this key
        const newValue = value.slice(0, cursorPos) + key + value.slice(cursorPos);
        const parts = newValue.split("/");

        // 3. Block leading zero in numerator (only if it would become "0X...")
        if (parts[0] && parts[0].startsWith("0") && parts[0].length > 1 && key >= "0" && key <= "9") {
          e.preventDefault();
          return;
        }

        // 4. Block leading zero in denominator (only after / exists)
        if (parts.length === 2 && parts[1].startsWith("0") && parts[1].length > 1 && key >= "0" && key <= "9") {
          e.preventDefault();
          return;
        }

        // 5. Block denominator > 99
        if (parts.length === 2 && parts[1] && key >= "0" && key <= "9") {
          const den = parseInt(parts[1], 10);
          if (den > 9999) {
            e.preventDefault();
            return;
          }
        }

        break;
      }

      default:
        break;
    }
  };



  // function handleGrandTotalChange(index: number, field: string, value: string) {

  //    const consolidatedSoil = consolidateSoilWise(soilCalcValuesByOwner);
  //   // console.log("consolidatedSoil", consolidatedSoil.grandTotal.deducted_Kanal)

  // handleChange(index, "area_kanal", consolidatedSoil.grandTotal.deducted_Kanal);
  // handleChange(index, "area_marla", consolidatedSoil.grandTotal.deducted_Marla);
  // handleChange(index, "marabba_foot",consolidatedSoil.grandTotal.deducted_Foot);

  // }

  // ---------- UI ----------
  return (
    <>
      <FullScreenLoader />

      <form noValidate
        onSubmit={handleMutationEntrySubmit}
      >

        <fieldset disabled={isSubmitted} className="grid grid-cols-1 gap-8 md:grid-cols-2 p-6 bg-white shadow rounded-lg">

          {/* Entry Date */}
          <div className="md:col-span-2 space-y-1">
            <Label className="font-semibold">Entry Date & Time</Label>
            <Input
              name="entry_datetime"
              value={new Date().toISOString().slice(0, 19).replace("T", " ")}
              readOnly
              className="mt-1 w-full cursor-not-allowed bg-gray-100"
            />
          </div>

          {/* Khewat */}

          <div className="space-y-1">
            <Label className="font-semibold">Khewat Number</Label>
            <ReactSelect
              options={khewat.map(kh => ({ value: kh.khewatid, label: kh.khewatno }))}
              value={
                selectedKhewat.id
                  ? { value: selectedKhewat.id, label: selectedKhewat.no }
                  : null
              }
              onChange={(option) => {
                if (!option) return;
                setSelectedKhewat({ id: option.value, no: option.label });
                fetchKhataByKhewat(option.value.toString());
                setSelectedKhata({ id: "", no: "" });
                setSelectedKhasra({ id: "", no: "" });
                setSelectedCultivators([]);
                setSelectedOwners([]);
                validateFieldLive("khewat_id", option.value.toString());
              }}
              placeholder="Select Khewat Number"
              className="react-select-container"
              classNamePrefix="react-select"
              isDisabled={isFieldsDisabled}
            />
            {iskhewatUnderProcess && (
              <div className="w-full flex justify-center">
                <Label className="text-red-600 text-sm mt-1">
                  {khewatErrorMsg}
                </Label>
              </div>
            )}
            {errors["khewat_number"] && (
              <p className="text-red-600 text-sm mt-1">{errors["khewat_number"]}</p>
            )}
          </div>

          {/* Khata */}
          <div className="space-y-1">
            <Label className="font-semibold">Khata Number</Label>
            <ReactSelect
              options={khata.map(ka => ({ value: ka.khataid, label: ka.khatano }))}
              value={
                selectedKhata.id
                  ? { value: selectedKhata.id, label: selectedKhata.no }
                  : null
              }
              onChange={(option) => {
                if (!option) return;
                setSelectedKhata({ id: option.value, no: option.label });
                fetchKhasraByKhata(option.value.toString(), option.label.toString());
                setSelectedKhasra({ id: "", no: "" });
                validateFieldLive("khata_id", option.value.toString());
              }}
              placeholder="Select Khata Number"
              className="react-select-container"
              classNamePrefix="react-select"
              isDisabled={isFieldsDisabled}
            />
            {errors["khata_number"] && (
              <p className="text-red-600 text-sm mt-1">{errors["khata_number"]}</p>
            )}
          </div>

          {/* Khasra */}
          <div className="space-y-1">
            <Label className="font-semibold">Khasra Number</Label>
            <ReactSelect
              options={khasra.map(ks => ({ value: ks.khasraid, label: ks.khasrano }))}
              value={
                selectedKhasra.id
                  ? { value: selectedKhasra.id, label: selectedKhasra.no }
                  : null
              }
              onChange={(option) => {
                if (!option) return;
                const newSelection = { id: option.value, no: option.label };
                setSelectedKhasra(newSelection);
                handleKhasraChange(newSelection);
                setCalcSoilTypes([]);
                setNewSoilAreas([]);
                setSoilCalcValuesByOwner([]);
                setAreaByOwner({});
                validateFieldLive("khasra_id", option.value.toString());
              }}
              placeholder="Select Khasra Number"
              className="react-select-container"
              classNamePrefix="react-select"
              isDisabled={isFieldsDisabled}
            />
            {errors["khasra_number"] && (
              <p className="text-red-600 text-sm mt-1">{errors["khasra_number"]}</p>
            )}
          </div>

          {/* Khasra Area Badge */}
          {selectedKhasra.no !== "" && (
            <div className="md:col-span-2 bg-blue-50 border-l-4 border-blue-600 p-4 rounded">
              <h3 className="text-lg font-medium">
                Area in Khasra: {khasraArea?.kanal} kanal, {khasraArea?.marla} marla
              </h3>
            </div>
          )}

          {/* Update in Section */}
          <section className="md:col-span-2 space-y-4">
            <h2 className="text-lg font-semibold border-l-4 border-blue-600 pl-3">
              Update in:
            </h2>

            <div className="rounded-md border border-gray-200 bg-gray-50 p-5">
              <RadioGroup
                value={strTypeSelected}
                onValueChange={setStrTypeSelected}
                className="flex flex-col sm:flex-row sm:items-center sm:space-x-8 space-y-3 sm:space-y-0"
                disabled={isFieldsDisabled}
              >
                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="Owner_str" id="Owner_str" />
                  <Label htmlFor="Owner_str">Owner</Label>
                </div>

                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="Kast_str" id="Kast_str" />
                  <Label htmlFor="Kast_str">Cultivator</Label>
                </div>

                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="Both" id="Both" />
                  <Label htmlFor="Both">Both</Label>
                </div>
              </RadioGroup>
              {errors["update_in"] && (
                <p className="text-red-600 text-sm mt-1">{errors["update_in"]}</p>
              )}
            </div>
          </section>

          {/* Owner Select */}
          {(strTypeSelected === "Owner_str" || strTypeSelected === "Both") && (
            <div className="space-y-1">
              <Label className="font-semibold">Owner Name</Label>
              <ReactSelect
                isMulti
                options={ownerOptions || []}
                value={selectedOwners}
                onChange={(options) => {
                  const newOwners = options ?? [];

                  setSelectedOwners([...newOwners]);
                  handleOwnerChange([...newOwners]);
                  setSoilCalcValuesByOwner((prev) =>
                    prev.filter((item) =>
                      newOwners.some((o) => o.value === item.ownerId)
                    )
                  );

                  setCalcSoilTypesByOwner((prev) => {
                    const updated = {};
                    newOwners.forEach((o) => {
                      updated[o.value] = prev[o.value] || [];
                    });
                    return updated;
                  });

                  setAreaByOwner((prev) => {
                    const updated = {};
                    newOwners.forEach((o) => {
                      if (prev[o.value]) updated[o.value] = prev[o.value];
                    });
                    return updated;
                  });

                  setReplaceAreaByOwner((prev) =>
                    prev.filter((item) =>
                      newOwners.some((o) => o.value === item.old)
                    )
                  );
                  const ownerLabel = newOwners.map((o) => o.label).join(", ");
                  validateFieldLive("owner_str_label", ownerLabel, {
                    strTypeSelected,
                  });
                }}
                placeholder="Select owners..."
                className="react-select-container"
                classNamePrefix="react-select"
                // isDisabled={isFieldsDisabled}
              />
              {errors["owner_name"] && (
                <p className="text-red-600 text-sm mt-1"> {errors["owner_name"]} </p>
              )}
            </div>
          )}

          {/* Owner Area & Soil Sections */}
          {selectedOwners.length > 0 &&
            (strTypeSelected === "Owner_str" || strTypeSelected === "Both") &&
            selectedOwners.map((owner, ownerIndex) => {
              const ownerId = owner.value;
              const soilList = calcSoilTypesByOwner[ownerId] || [];
              //  console.log(soilList)
              return (
                <div
                  key={ownerId}
                  className="md:col-span-2 border border-gray-300 rounded-lg p-6 bg-gray-50 space-y-6"
                >
                  <h3 className="text-blue-700 font-semibold text-lg">
                    Sale Owner Area – {owner.label}
                  </h3>

                  {/* Owner Area */}
                  <div className="flex flex-wrap gap-4">
                    <div>
                      <Label>Kanal</Label>
                      <Input
                        type="number"
                        className="mt-1 w-32"
                        value={editOwners[ownerIndex]?.kanal || ""}
                        onChange={(e) =>
                          handleInputChange(ownerIndex, "kanal", e.target.value)
                        }
                      />
                    </div>
                    <div>
                      <Label>Marla</Label>
                      <Input
                        type="number"
                        className="mt-1 w-32"
                        value={editOwners[ownerIndex]?.marla || ""}
                        onChange={(e) =>
                          handleInputChange(ownerIndex, "marla", e.target.value)
                        }
                      />
                    </div>
                    <div>
                      <Label>Sq Ft</Label>
                      <Input
                        type="number"
                        className="mt-1 w-32"
                        value={editOwners[ownerIndex]?.marabba || ""}
                        onChange={(e) =>
                          handleInputChange(ownerIndex, "foot", e.target.value)
                        }
                      />
                    </div>
                  </div>

                  {/* Soil Deduction */}
                  <div className="space-y-2">
                    <h3 className="text-green-700 font-semibold">
                      Soil Wise Deduction
                    </h3>

                    <ReactSelect
                      isMulti
                      options={soilType.map((sl) => ({
                        value: sl.soildetid,
                        label: sl.soil_name_e,
                        area_kanal: sl.area_kanal.toString(),
                        area_marla: sl.area_marla.toString(),
                        marabbaFoot: sl.marabbaFoot.toString(),
                        soil_type_id: sl.soil_id
                      }))}
                      value={soilList}
                      onChange={(options) => {
                        const selected = options ?? [];

                        // extract selected soil ids
                        const selectedSoilIds = selected.map(o => o.soil_type_id);

                        // 🔑 remove only deselected soil areas
                        setSoilCalcValuesByOwner(prev =>
                          prev.filter(
                            item =>
                              item.ownerId !== ownerId ||
                              selectedSoilIds.includes(item.soil_type_id)
                          )
                        );

                        // update selected soils
                        setCalcSoilTypesByOwner((prev) => ({
                          ...prev,
                          [ownerId]: [...(options ?? [])],
                        }))
                      }}

                      placeholder="Select soil types"
                      className="react-select-container"
                      classNamePrefix="react-select"
                      // isDisabled={isFieldsDisabled}
                    />
                  </div>

                  {/* Soil Input Cards */}
                  {soilList.map((soil) => {
                    const soilVals =
                      soilCalcValuesByOwner.find(
                        (x) => x.ownerId === ownerId && x.soilId === soil.value
                      ) || {
                        ded_kanal: "0",
                        ded_marla: "0",
                        ded_foot: "0",
                      };

                    return (
                      <div
                        key={soil.value}
                        className="border rounded-lg p-5 bg-white space-y-3"
                      >
                        <h4 className="font-semibold">
                          {soil.label} ({soil.area_kanal} Kanal, {soil.area_marla} Marla)
                        </h4>

                        <div className="flex flex-wrap gap-4">
                          <div>
                            <Label>Kanal</Label>
                            <Input
                              type="number"
                              className="mt-1 w-28"
                              value={soilVals.ded_kanal}
                              onChange={(e) =>
                                handleAreaInputChange(
                                  ownerId,
                                  soil.value,
                                  "kanal",
                                  e.target.value,
                                  soil.soil_type_id,
                                  soil.label
                                )
                              }
                            />
                          </div>

                          <div>
                            <Label>Marla</Label>
                            <Input
                              type="number"
                              className="mt-1 w-28"
                              value={soilVals.ded_marla}
                              onChange={(e) =>
                                handleAreaInputChange(
                                  ownerId,
                                  soil.value,
                                  "marla",
                                  e.target.value,
                                  soil.soil_type_id,
                                  soil.label
                                )
                              }
                            />
                          </div>

                          <div>
                            <Label>Sq Ft</Label>
                            <Input
                              type="number"
                              className="mt-1 w-28"
                              value={soilVals.ded_foot}
                              onChange={(e) =>
                                handleAreaInputChange(
                                  ownerId,
                                  soil.value,
                                  "foot",
                                  e.target.value,
                                  soil.soil_type_id,
                                  soil.label
                                )
                              }
                            />
                          </div>
                        </div>
                      </div>
                    );
                  })}

                  {/* Per-owner soil deduction error goes here */}
                  {errors[`sale_owner_${ownerIndex}_area`] && (
                    <p className="text-red-600 text-sm mt-2">
                      {errors[`sale_owner_${ownerIndex}_area`]}
                    </p>
                  )}
                  {/* Final computed areas */}
                  <div className="space-y-2">
                    <h4 className="text-blue-600 font-semibold">New Area (Urdu)</h4>
                    {/* <p
                      className={`p-2 rounded border ${isAreNegetive ? "bg-red-50 text-red-700 border-red-500" : "bg-white"
                        }`}
                    > */}
                    <p
                      className={`p-2 rounded border "bg-white"`}
                    >
                      {getUrduArea(owner.value)}
                    </p>

                    <h4 className="text-blue-600 font-semibold">New Area (English)</h4>
                    {/* <p
                      className={`p-2 rounded border ${isAreNegetive ? "bg-red-50 text-red-700 border-red-500" : "bg-white"
                        }`}
                    > */}
                    <p
                      className={`p-2 rounded border "bg-white"`}
                    >
                      {getEnglishArea(owner.value)}
                    </p>
                  </div>

                </div>
              );
            })}

          {/* Cultivator */}
          {editCultivators.length > 0 &&
            (strTypeSelected === "Kast_str" || strTypeSelected === "Both") && (
              <div className="md:col-span-2 space-y-4">
                <div>
                  <Label>Select Seller (Cultivator):</Label>
                  <ReactSelect
                    options={cultivatorOptions}
                    value={selectedCultivators}
                    onChange={setSelectedCultivators}
                    placeholder="Select cultivators..."
                    className="react-select-container"
                    classNamePrefix="react-select"
                    isMulti
                  />
                  {errors[`selectedCultivators`] && (
                    <p className="text-red-600 text-sm mt-1"> {errors[`selectedCultivators`]} </p>
                  )}
                </div>

                <h3 className="text-xl font-semibold text-gray-700">
                  Edit Cultivator
                </h3>

                {editCultivators.map((cultivator, index) => (
                  <div
                    key={index}
                    className="border p-5 rounded-lg bg-gray-50 space-y-3"
                  >
                  <div className="flex items-center gap-2">
                    <input
                      type="checkbox"
                      id={`excludeCultivator_${index}`}
                      checked={cultivator.excludeCultivator}
                      onChange={(e) =>
                        handleInputChange(index, "excludeCultivator", e.target.checked)
                      }
                      className="h-4 w-4 rounded border-gray-300 accent-blue-600 cursor-pointer"
                    />
                    <Label
                      htmlFor={`excludeCultivator_${index}`}
                      className="text-sm font-medium text-gray-700 cursor-pointer select-none"
                    >Exclude Cultivator</Label>
                  </div>

                    <Label className="font-semibold">Cultivator</Label>

                    <div className="flex flex-wrap gap-4">
                      <Input
                        type="text"
                        className="w-72 bg-gray-100 cursor-not-allowed"
                        value={cultivator.name}
                        readOnly
                      />
                      <div className="space-y-1">
                        <Label>Share</Label>
                        <Input
                          type="text"
                          className="w-32"
                          value={cultivator.share}
                          onChange={(e) =>
                            handleInputChange(index, "share", e.target.value)
                          }
                          onKeyDown={(e) => restrictInputKeys(e, "share")}
                        />
                      </div>
                      <div className="space-y-1">
                        <Label>Kanal</Label>
                        <Input
                          type="number"
                          value={cultivator.area_kanal}
                          onChange={(e) => {
                            handleInputChange(index, "area_kanal", e.target.value);
                            validateOwnerFieldLive(index, "area_kanal", e.target.value);
                          }}
                          className="w-full"
                        />
                      </div>

                      {/* Marla */}
                      <div className="space-y-1">
                        <Label>Marla</Label>
                        <Input
                          type="number"
                          value={cultivator.area_marla}
                          onChange={(e) => {
                            handleInputChange(index, "area_marla", e.target.value);
                            validateOwnerFieldLive(index, "area_marla", e.target.value);
                          }}
                          className="w-full"
                        />
                      </div>

                      {/* Sq Ft */}
                      <div className="space-y-1">
                        <Label>Sq Ft</Label>
                        <Input
                          type="number"
                          value={cultivator.marabba_foot}
                          onChange={(e) => {
                            handleInputChange(index, "marabba_foot", e.target.value);
                            validateOwnerFieldLive(index, "marabba_foot", e.target.value);
                          }}
                          className="w-full"
                        />
                      </div>
                      {errors[`cultivator_${index}_share`] && (
                        <p className="text-red-600 text-sm mt-1"> {errors[`cultivator_${index}_share`]} </p>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}

          {/* New Owner Section */}
          <div className="md:col-span-2 space-y-6">
            <h2 className="text-xl font-semibold border-b pb-2">
              New Owners <span className="text-sm text-gray-500">({owners.length} total)</span>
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
                  <div className="space-y-1">
                    <Label>New Owner Name</Label>
                    <Input
                      placeholder="Enter owner's name"
                      value={owner.name}
                      onChange={(e) => {
                        handleChange(index, "name", e.target.value);
                        validateOwnerFieldLive(index, "name", e.target.value);
                      }}
                      onKeyDown={(e) => restrictInputKeys(e, "name")}
                    />
                    {errors[`owner_${index}_name`] && (
                      <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_name`]}</p>
                    )}
                  </div>

                  <div className="flex flex-col space-y-1.5">
                    <Label>Relation (S/o, D/o, W/o, Others)</Label>

                    <ReactSelect
                      options={relationOptions}
                      value={
                        relationOptions.find(
                          (opt) => opt.value === owner.relation
                        ) ?? null
                      }
                      onChange={(option) => {
                        const value = option?.value ?? "";

                        handleChange(index, "relation", value);
                        validateOwnerFieldLive(index, "relation", value);
                      }}
                      placeholder="Select Relation"
                      className="w-full text-sm"
                      classNamePrefix="react-select"
                      menuPlacement="auto"
                      isClearable
                    />

                    {errors[`owner_${index}_relation`] && (
                      <p className="text-red-600 text-sm mt-1">
                        {errors[`owner_${index}_relation`]}
                      </p>
                    )}
                  </div>
                  {owner.relation === "Others" && (
                    <div className="space-y-1">
                      <Label>Specify Relation</Label>
                      <Input
                        value={owner.other_relation}
                        onChange={(e) => {
                          handleChange(index, "other_relation", e.target.value);
                          validateOwnerFieldLive(index, "other_relation", e.target.value);
                        }}
                      />
                      {errors[`owner_${index}_other_relation`] && (
                        <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_other_relation`]}</p>
                      )}
                    </div>
                  )}

                  <div className="space-y-1">
                    <Label>Parentage</Label>
                    <Input
                      value={owner.parentage}
                      onChange={(e) => {
                        handleChange(index, "parentage", e.target.value);
                        validateOwnerFieldLive(index, "parentage", e.target.value);
                      }}
                      onKeyDown={(e) => restrictInputKeys(e, "text-with-symbols")}
                      placeholder="Enter parentage"
                    />
                    {errors[`owner_${index}_parentage`] && (
                      <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_parentage`]}</p>
                    )}
                  </div>

                  {/* Caste */}
                  <div className="flex flex-col space-y-1.5" >
                    <Label>Caste</Label>
                    <ReactSelect
                      options={casteOptions}
                      value={
                        casteOptions.find(
                          (opt) => String(opt.value) === String(owner.caste_id)
                        ) ?? null
                      }
                      onChange={(option) => {
                        const value = option?.value ?? "";
                        handleChange(index, "caste_id", value);
                        handleChange(index, "caste_name", option?.label ?? "");
                        validateOwnerFieldLive(index, "caste_id", value);
                      }}
                      placeholder="Select Caste"
                      className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                      classNamePrefix="react-select"
                      menuPlacement="auto"
                      isClearable
                    />
                    {errors[`owner_${index}_caste_id`] && (
                      <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_caste_id`]}</p>
                    )}
                  </div>

                  <div className="space-y-1">
                    <Label>Address</Label>
                    <Input
                      value={owner.address}
                      onChange={(e) => {
                        handleChange(index, "address", e.target.value);
                        validateOwnerFieldLive(index, "address", e.target.value);
                      }}
                      onKeyDown={(e) => restrictInputKeys(e, "text-with-symbols")}
                      placeholder="Enter address"
                    />
                    {errors[`owner_${index}_address`] && (
                      <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_address`]}</p>
                    )}
                  </div>

                  <div className="space-y-1">
                    <Label>Share (e.g., 1/1, 1/2)</Label>
                    <Input
                      value={owner.share}
                      onChange={(e) => {
                        handleChange(index, "share", e.target.value);
                        //handleGrandTotalChange(index, "share", e.target.value);
                        validateOwnerFieldLive(index, "share", e.target.value);
                      }} placeholder="Enter share (e.g., 1/2)"
                      onKeyDown={(e) => restrictInputKeys(e, "share")}
                    />
                    {errors[`owner_${index}_share`] && (
                      <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_share`]}</p>
                    )}
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                    {/* Kanal */}
                    <div className="space-y-1">
                      <Label>Kanal</Label>
                      <Input
                        type="number"
                        value={owner.area_kanal}
                        onChange={(e) => {
                          handleChange(index, "area_kanal", e.target.value);
                          validateOwnerFieldLive(index, "area_kanal", e.target.value);
                        }}
                        className="w-full"
                      />
                      {errors[`owner_${index}_area_kanal`] && (
                        <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_area_kanal`]}</p>
                      )}
                    </div>

                    {/* Marla */}
                    <div className="space-y-1">
                      <Label>Marla</Label>
                      <Input
                        type="number"
                        value={owner.area_marla}
                        onChange={(e) => {
                          handleChange(index, "area_marla", e.target.value);
                          validateOwnerFieldLive(index, "area_marla", e.target.value);
                        }}
                        className="w-full"
                      />
                      {errors[`owner_${index}_area_marla`] && (
                        <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_area_marla`]}</p>
                      )}
                    </div>

                    {/* Sq Ft */}
                    <div className="space-y-1">
                      <Label>Sq Ft</Label>
                      <Input
                        type="number"
                        value={owner.marabba_foot}
                        onChange={(e) => {
                          handleChange(index, "marabba_foot", e.target.value);
                          validateOwnerFieldLive(index, "marabba_foot", e.target.value);
                        }}
                        className="w-full"
                      />
                      {errors[`owner_${index}_marabba_foot`] && (
                        <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_marabba_foot`]}</p>
                      )}
                    </div>
                  </div>

                </CardContent>
              </Card>
            ))}

            <Button type="button" onClick={addNewOwner} className="mt-2">
              ➕ Add New Owner
            </Button>
          </div>

          {/* New Khata and Khasra */}
          <div className="space-y-1">
            <Label>New Khata Number</Label>
            <Input
              name="new_khata_no"
              className="w-full"
              value={newKhata}
              readOnly
            />
            {errors["new_khata_no"] && (
              <p className="text-red-600 text-sm mt-1">{errors["new_khata_no"]}</p>
            )}
          </div>

          <div className="space-y-1">
            <Label>New Khasra Number</Label>
            <Input
              name="new_khasra_no"
              className="w-full"
              value={newKhasra}
              readOnly
            />
            {errors["new_khasra_no"] && (
              <p className="text-red-600 text-sm mt-1">{errors["new_khasra_no"]}</p>
            )}
          </div>

          {/* Mutation Type */}
          <div className="space-y-1">
            <Label>Mutation Type</Label>
            <ReactSelect
              options={mutType.map((mt) => ({
                value: mt.mut_id,
                label: mt.mut_type_e,
              }))}
              value={
                selectedMutType.id
                  ? { value: selectedMutType.id, label: selectedMutType.no }
                  : null
              }
              onChange={(option) => {
                if (!option) return;
                setSelectedMutType({ id: option.value, no: option.label });
                validateFieldLive("mutation_type", option.label);
              }}
              placeholder="Select Mutation Type"
              className="react-select-container"
              classNamePrefix="react-select"
            />
            {errors["mutation_type"] && (
              <p className="text-red-600 text-sm mt-1">{errors["mutation_type"]}</p>
            )}
          </div>

          <div className="space-y-1">
            <Label>Mutation Number</Label>
            <Input
              name="mutation_number"
              placeholder="Enter Mutation Number"
              value={mutationNumber}
              // maxLength={4}
              onChange={(e) => {
                const value = e.target.value;
                setMutationNumber(value);
                validateFieldLive("mutation_number", value);
              }}
              onKeyDown={(e) => restrictInputKeys(e, "number-with-character")}
            />
            {errors["mutation_number"] && (
              <p className="text-red-600 text-sm mt-1">{errors["mutation_number"]}</p>
            )}
          </div>

          <div className="space-y-1">
            <Label>Mutation Date</Label>
            <Input
              type="date"
              name="mutation_date"
              max={new Date().toISOString().slice(0, 10)}
              value={mutationDate}
              onChange={(e) => {
                const value = e.target.value;
                setMutationDate(value);
                validateFieldLive("mutation_date", value);
              }}
            />
            {errors["mutation_date"] && (
              <p className="text-red-600 text-sm mt-1">{errors["mutation_date"]}</p>
            )}
          </div>

          {/* Soil Type */}
          <div className="space-y-1">
            <Label>Qism Zameen (Soil Type)</Label>
            <ReactSelect
              isMulti
              options={soilType.map((sl) => ({
                value: sl.soil_id,
                label: sl.soil_name_e,
                soilDetId:sl.soildetid
              }))}

              value={selectedSoilTypes.map((s) => ({
                value: s.id,
                label: s.name,
                soilDetId:s.soilDetId
              }))}

              //onChange={handleMultiSoilSelect}
              onChange={(options) => {
                handleMultiSoilSelect(options);
                const selected = options ?? [];
                const values = selected.map((o: any) => String(o?.value ?? ""));
                validateFieldLive("soil_types", values);
              }}
              placeholder="Select Soil Type"
              className="react-select-container"
              classNamePrefix="react-select"
              // isDisabled={isFieldsDisabled}
            />
            {errors["soil_types"] && (
              <p className="text-red-600 text-sm mt-1">{errors["soil_types"]}</p>
            )}
          </div>

          {/* Soil Kanal/Marla */}
          {newSoilAreas.map((soil, index) => (
            <div
              key={soil.soilId}
              className="col-span-1 md:col-span-2 bg-gray-50 rounded-lg border p-6 shadow-sm space-y-6"
            >
              <h3 className="text-lg font-semibold text-gray-800 border-b pb-2">
                Soil Type - {soil.soilName}
              </h3>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                {/* Kanal */}
                <div className="space-y-1">
                  <Label>Kanal</Label>
                  <Input
                    type="number"
                    value={soil.kanal}
                    className="w-full"
                    onChange={(e) =>
                      updateSoilArea(soil.soilId, "kanal", e.target.value)
                    }
                  />
                </div>

                {/* Marla */}
                <div className="space-y-1">
                  <Label>Marla</Label>
                  <Input
                    type="number"
                    value={soil.marla}
                    className="w-full"
                    onChange={(e) =>
                      updateSoilArea(soil.soilId, "marla", e.target.value)
                    }
                  />
                </div>

                {/* Sq Ft */}
                <div className="space-y-1">
                  <Label>Sq Ft</Label>
                  <Input
                    type="number"
                    value={soil.marabbaFoot}
                    className="w-full"
                    onChange={(e) =>
                      updateSoilArea(soil.soilId, "marabbaFoot", e.target.value)
                    }
                  />
                </div>
              </div>
              {/* Per-soil error */}
              {errors[`new_soil_${index}_area`] && (
                <p className="text-red-600 text-sm mt-2">
                  {errors[`new_soil_${index}_area`]}
                </p>
              )}
            </div>
          ))}

          {/* Patwari */}
          {/* <div className="space-y-1">
              <Label>Patwari Name</Label>
              <Input
                type="text"
                name="patwari_name"
                placeholder="Enter Patwari Name"
                value={patwariName}
                onChange={(e) => {
                  const value = e.target.value;
                  setPatwariName(value);
                  validateFieldLive("patwari_name", value);
                }}
                onKeyDown={(e) => restrictInputKeys(e, "name")}
              />
              {errors["patwari_name"] && (
                <p className="text-red-600 text-sm mt-1">{errors["patwari_name"]}</p>
              )}
            </div> */}

        </fieldset>

        <fieldset disabled={isButtonClicked}>

          {/* Remark */}
          <div className="col-span-2">
            <label >Remark</label>
            <Textarea
              name="officer_remark"
              placeholder="Enter Remark"
              value={officerRemark}
              onChange={(e) => {
                const val = e.target.value;
                setOfficerRemark(val);
                validateFieldLive("officer_remark", val);
              }}
            />
            {errors["officer_remark"] && (
              <p className="text-red-600 text-sm mt-1">{errors["officer_remark"]}</p>
            )}
          </div>

          {/* Action Buttons */}
          {/* {(!iskhewatUnderProcess && isPatwari) && */}
          <div className="flex gap-2 col-span-2 justify-center mt-4 sticky bottom-0 z-10">
            {isTehsildar && mutationStatus == "MUTATION_VERIFIED" &&
              <div>
                <Button type="submit" variant="outline" name="but_val" value={"MUTATION_APPROVED"}>
                  Approve
                </Button>
                <Button type="submit" variant="outline" name="but_val" value={"MUTATION_REJECTED"}>
                  Reject
                </Button>
              </div>
            }
            {isNaibTehsildar && (mutationStatus == "MUTATION_SUBMITTED" || mutationStatus == "MUTATION_RESUBMITTED") &&
              <div className="flex gap-3">
                <Button type="submit" variant="outline" name="but_val" value={"MUTATION_VERIFIED"}>
                  Verify
                </Button>
                <Button type="submit" variant="outline" name="but_val" value={"MUTATION_CLARIFICATION_REQUIRED"}>
                  Seek Clarification
                </Button>
              </div>
            }

            {(
              (isPatwari && !iskhewatUnderProcess && mutationStatus === "") ||
              (isPatwari && (mutationStatus === "MUTATION_CLARIFICATION_REQUIRED" || mutationStatus === "MUTATION_REJECTED"))
            ) && (
                <>
                  {mutationStatus === "" && (
                    <div>
                      <Button
                        className="mx-2"
                        type="submit"
                        value="MUTATION_SUBMITTED"
                        name="but_val"
                      >
                        Submit
                      </Button>
                    </div>
                  )}

                  {(mutationStatus === "MUTATION_CLARIFICATION_REQUIRED" || mutationStatus === "MUTATION_REJECTED") && (
                    <div className="flex gap-3">
                      <Button
                        type="submit"
                        value="MUTATION_RESUBMITTED"
                        name="but_val"
                      >
                        Resubmit
                      </Button>
                  
                        <Button
                            type="button"               
                            variant="destructive"
                            onClick={handleDeleteMutation}  
                        >
                            Delete
                        </Button>
                    </div>
                  )}

                  {/* {(mutationStatus === "MUTATION_REJECTED") && (
                    <div>
                        <Button
                            type="button"               
                            variant="destructive"
                            onClick={handleDeleteMutation}  
                        >
                            Delete
                        </Button>
                    </div>
                  )} */}
                </>
              )}
          </div>
          {/* } */}
        </fieldset>
      </form>
    </>

  );
}
