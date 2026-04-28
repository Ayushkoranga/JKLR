/* eslint-disable @typescript-eslint/no-explicit-any */
import { useEffect, useState } from "react";
import { z } from "zod";
import DocumentTitle from "@/components/DocumentTitle";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Main } from "@/components/layout/main";
import {
  Accordion,
  AccordionItem,
  AccordionTrigger,
  AccordionContent,
} from "@/components/ui/accordion";
import {
  Select,
  SelectTrigger,
  SelectValue,
  SelectContent,
  SelectItem,
} from "@/components/ui/select";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import ReactSelect from "react-select";

type District     = { distId: number; distNameE: string; distNameU: string };
type Tehsil       = { tehId: number; tehNameE: string; tehNameU: string };
type Village      = { villId: number; villNameE: string; villNameU: string };
type Caste        = { casteid: string; castename: string };
type SelectOption = { value: string; label: string };

type CultivatorType = {
  id: number | null;
  cultivator_name: string;
  caste_id: string;
  caste_name: string;
  relation: "S/o" | "D/o" | "W/o" | "Others";
  other_relation: string;
  parentage: string;
  address: string;
  share: string;

  area_kanal: number;
  area_marla: number;
  marabba_foot: number;

  land_type: SelectOption | null;
  land_subtype: SelectOption | null;
};

type OwnerType = {
  id: number | null;
  name: string;
  caste_id: string;
  caste_name: string;
  relation: "S/o" | "D/o" | "W/o" | "Others";
  other_relation: string;
  parentage: string;
  address: string;

  area_kanal: number;
  area_marla: number;
  marabba_foot: number;

  land_type: SelectOption | null;
  land_subtype: SelectOption | null;
};

/* ── Owner ── */
const ownerSchema = z
  .object({
    name: z
      .string().trim().min(1, "Please enter owner name")
      .regex(/^[\p{L}\s]+$/u, "Owner name must contain letters only"),
    relation:       z.enum(["S/o", "D/o", "W/o", "Others"]),
    other_relation: z.string().trim().optional(),
    parentage:      z.coerce.string().trim().min(1, "Please enter parentage"),
    caste_name:     z.coerce.string().trim().min(1, "Please select caste"),
    address:        z.string().trim().min(1, "Please enter address"),
    area_kanal:     z.coerce.number().min(0, "Kanal cannot be negative").optional().default(0),
    area_marla:     z.coerce.number().min(0, "Marla cannot be negative").max(19, "Max 19").optional().default(0),
    marabba_foot:   z.coerce.number().min(0, "Sqft cannot be negative").optional().default(0),
    land_type: z.any().nullable(),
    land_subtype: z.any().nullable(),
  })
  .superRefine((o, ctx) => {
    if (o.relation === "Others" && (!o.other_relation || o.other_relation === "")) {
      ctx.addIssue({
        path: ["other_relation"],
        code: z.ZodIssueCode.custom,
        message: "Please enter owner relation",
      });
    }

    if (!o.land_type) {
      ctx.addIssue({
        path: ["land_type"],
        code: z.ZodIssueCode.custom,
        message: "Please select land type",
      });
    }

    if (o.land_type?.value === "1" && !o.land_subtype) {
      ctx.addIssue({
        path: ["land_subtype"],
        code: z.ZodIssueCode.custom,
        message: "Please select land subtype",
      });
    }

    if (
      (o.area_kanal === 0 || o.area_kanal === undefined) &&
      (o.area_marla === 0 || o.area_marla === undefined) &&
      (o.marabba_foot === 0 || o.marabba_foot === undefined)
    ) {
      ctx.addIssue({
        path: ["area_kanal"],
        code: z.ZodIssueCode.custom,
        message: "At least one of Kanal, Marla, or Sqft must be greater than 0",
      });
    }
  });

/* ── Cultivator ── */
const cultivatorSchema = z
  .object({
    cultivator_name: z
      .string().trim().min(1, "Please enter cultivator name")
      .regex(/^[\p{L}\s]+$/u, "Cultivator name must contain letters only"),
    relation:        z.enum(["S/o", "D/o", "W/o", "Others"]),
    other_relation:  z.string().trim().optional(),
    parentage:       z.coerce.string().trim().min(1, "Please enter parentage"),
    caste_name:      z.coerce.string().trim().min(1, "Please select caste"),
    address:         z.string().trim().min(1, "Please enter address"),
    //kast_type:       z.string().trim().min(1, "Please enter kast type"),
    share:           z.string().trim().optional().default(""),
    area_kanal: z.coerce.number().min(0).optional().default(0),
    area_marla: z.coerce.number().min(0).max(19).optional().default(0),
    marabba_foot: z.coerce.number().min(0).optional().default(0),
    land_type:         z.any().nullable(),
    land_subtype:    z.any().nullable(),
  })
  .superRefine((o, ctx) => {
    if (o.relation === "Others" && (!o.other_relation || o.other_relation === "")) {
      ctx.addIssue({
        path: ["other_relation"],
        code: z.ZodIssueCode.custom,
        message: "Please enter cultivator relation",
      });
    }

    if (!o.land_type) {
      ctx.addIssue({
        path: ["land_type"],
        code: z.ZodIssueCode.custom,
        message: "Please select land type",
      });
    }

    if (o.land_type?.value === "1" && !o.land_subtype) {
      ctx.addIssue({
        path: ["land_subtype"],
        code: z.ZodIssueCode.custom,
        message: "Please select land subtype",
      });
    }

    if (
      (o.area_kanal === 0 || o.area_kanal === undefined) &&
      (o.area_marla === 0 || o.area_marla === undefined) &&
      (o.marabba_foot === 0 || o.marabba_foot === undefined)
    ) {
      ctx.addIssue({
        path: ["area_kanal"],
        code: z.ZodIssueCode.custom,
        message: "At least one of Kanal, Marla, or Sqft must be greater than 0",
      });
    }
});

const blankOwner = () : OwnerType => ({
  id: null,
  name: "", caste_id: "", caste_name: "",
  relation: "S/o" as const, other_relation: "",
  parentage: "", address: "",
  area_kanal: 0, area_marla: 0, marabba_foot: 0,
  land_type: null,
  land_subtype: null,
});

const blankCultivator = () :CultivatorType => ({
  id: null,
  cultivator_name: "", caste_id: "", caste_name: "",
  relation: "S/o" as const, other_relation: "",
  parentage: "", address: "", share: "",
  area_kanal: 0, area_marla: 0, marabba_foot: 0,
  land_type: null,
  land_subtype: null,
});

const KhewatModification = () => {

  // ── Location dropdowns (unchanged) ──────────
  const [districts,        setDistricts]        = useState<District[]>([]);
  const [selectedDistrict, setSelectedDistrict] = useState("");

  const [tehsils,          setTehsils]          = useState<Tehsil[]>([]);
  const [selectedTehsil,   setSelectedTehsil]   = useState("");

  const [villages,         setVillages]         = useState<Village[]>([]);
  const [selectedVillage,  setSelectedVillage]  = useState("");

  const [khewatDropdown,   setKhewatDropdown]   = useState<any[]>([]);
  const [selectedKhewatId, setSelectedKhewatId] = useState("");

  const [khataDropdown,    setKhataDropdown]    = useState<any[]>([]);
  const [selectedKhataId,  setSelectedKhataId]  = useState("");

  const [khasraDropdown,   setKhasraDropdown]   = useState<any[]>([]);
  const [selectedKhasraId, setSelectedKhasraId] = useState("");

  // ── Shared ──────────────────────────────────
  const [caste, setCaste] = useState<Caste[]>([]);

  // ── Section states ───────────────────────────
  const [owners, setOwners] = useState<OwnerType[]>([blankOwner()]);
  const [ownerErrors, setOwnerErrors] = useState<{ [key: string]: string }>({});

  //const [cultivators,      setCultivators]      = useState([blankCultivator()]);
  const [cultivators, setCultivators] = useState<CultivatorType[]>([blankCultivator()]);
  const [cultivatorErrors, setCultivatorErrors] = useState<{ [key: string]: string }>({});

  const [landTypes, setLandTypes] = useState<SelectOption[]>([]);

  const [openAccordions, setOpenAccordions] = useState<string[]>([]);
  const [isOwnerEnabled, setIsOwnerEnabled] = useState(false);
  const [isCultivatorEnabled, setIsCultivatorEnabled] = useState(false);
  const [isLandEnabled, setIsLandEnabled] = useState(false);

  const [existingOwnerText, setExistingOwnerText] = useState("");
  const [existingCultivatorText, setExistingCultivatorText] = useState("");
  const [existingKhasraText, setExistingKhasraText] = useState("");

  const [landSubTypeOptions, setLandSubTypeOptions] = useState<SelectOption[]>([]);
  const [selectedLandSubType, setSelectedLandSubType] = useState<SelectOption | null>(null);

  const [importKhewatId, setImportKhewatId] = useState("");
  const [importMessage, setImportMessage] = useState("");

  const [importKhataId, setImportKhataId] = useState("");
  const [importKhataMessage, setImportKhataMessage] = useState("");

  // ── Shared option lists ──────────────────────
  const relationOptions: SelectOption[] = [
    { value: "S/o",    label: "S/o"    },
    { value: "D/o",    label: "D/o"    },
    { value: "W/o",    label: "W/o"    },
    { value: "Others", label: "Others" },
  ];

  const [landTypeOptions, setLandTypeOptions] = useState<SelectOption[]>([]);

  const casteOptions: SelectOption[] = caste.map((c) => ({
    value: c.casteid,
    label: c.castename,
  }));

  const fetchLoggedInUser = async () => {
    const res    = await axiosPrivate.post("/api/v1/get-loggedin-user");
    const result = JSON.parse(await d(res.data));
    const districtId         = result.districtId?.toString() || "";
    const tehsilId           = result.tehsilId?.toString()   || "";
    const assignedVillageIds = result.assignedVillages.map((v: any) => v.villageId?.toString());
    setSelectedDistrict(districtId);
    setSelectedTehsil(tehsilId);
    setSelectedVillage(assignedVillageIds[0] || "");
  };

  const fetchDistricts = async () => {
    const res = await axiosPrivate.post("/api/v1/get-districts");
    setDistricts(JSON.parse(await d(res.data)));
  };

  const fetchTehsils = async (districtId: string) => {
    const res = await axiosPrivate.post(
      "/api/v1/get-tehsil-by-district",
      await e({ district: districtId })
    );
    setTehsils(JSON.parse(await d(res.data)));
  };

  const fetchVillages = async (tehsilId: string) => {
    const res = await axiosPrivate.post(
      "/api/v1/get-village-by-tehsil",
      await e({ tehsil: tehsilId })
    );
    setVillages(JSON.parse(await d(res.data)));
  };

  const fetchKhewat = async (villageId: string) => {
    const res = await axiosPrivate.post(
      "/api/v1/get-khewat-by-village",
      await e({ villageId })
    );
    setKhewatDropdown(JSON.parse(await d(res.data)) || []);
  };

  const fetchKhata = async (khewatId: string) => {
    const res = await axiosPrivate.post(
      "/api/v1/get-khata-by-khewat",
      await e({ villageId: selectedVillage, khewatId })
    );
    setKhataDropdown(JSON.parse(await d(res.data)) || []);
  };


  const fetchKhasra = async (khataId: string) => {
    try {
      const param = {
        villageId: selectedVillage,
        khataId: khataId,
      };
      const response = await axiosPrivate.post(
        "/api/v1/get-khasra-by-khata",
        await e(param)
      );
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhasraDropdown(result); 
      }
    } catch (error) {
      console.error("Failed to fetch Khasra:", error);
    }
  };

  const fetchCasteData = async () => {
    try {
      const res = await axiosPrivate.post("/api/v1/get-caste");
      if (res?.status === 200) setCaste(JSON.parse(await d(res.data)));
    } catch (err) {
      console.error("Failed to fetch caste data:", err);
    }
  };

  // const handleCancel = () => {
  //   // reset owners
  //   setOwners([blankOwner()]);

  //   // reset cultivators
  //   setCultivators([blankCultivator()]);

  //   // clear errors
  //   setOwnerErrors({});
  //   setCultivatorErrors({});

  //   // reset land type
  //   setLandTypes([]);

  //   // close all accordions
  //   setOpenAccordions([]);
  // };


  const handleCancel = () => {
    // reset owners
    setOwners([blankOwner()]);

    // reset cultivators
    setCultivators([blankCultivator()]);

    // clear errors
    setOwnerErrors({});
    setCultivatorErrors({});

    // reset land type
    setLandTypes([]);
    setSelectedLandSubType(null);

    // ✅ reset dropdowns
    setSelectedKhewatId("");
    setSelectedKhataId("");
    setSelectedKhasraId("");

    // ✅ reset dropdown lists
    setKhataDropdown([]);
    setKhasraDropdown([]);

    // ✅ reset existing text displays
    setExistingOwnerText("");
    setExistingCultivatorText("");
    setExistingKhasraText("");

    // ✅ reset accordion states
    setOpenAccordions([]);
    setIsOwnerEnabled(false);
    setIsCultivatorEnabled(false);
    setIsLandEnabled(false);
  };

  const fetchLandTypeOptions = async () => {
    try {
      const res = await axiosPrivate.get("/api/v1/get-all-land-categories");
      if (res?.status === 200) {
        const data = JSON.parse(await d(res.data));
        const mapped: SelectOption[] = data.map((item: { id: number; landType: string }) => ({
          value: String(item.id),
          label: item.landType,
        }));
        setLandTypeOptions(mapped);
      }
    } catch (err) {
      console.error("Failed to fetch land type options:", err);
    }
  };

  const fetchlandSubTypeOptions = async () => {
    try {
      const res = await axiosPrivate.get("/api/v1/get-all-land-status");
      if (res?.status === 200) {
        const data = JSON.parse(await d(res.data));
        console.log(data);
        const mapped: SelectOption[] = data.map((item: any) => ({
          value: String(item.id),
          label: item.landSubTypeName,
        }));
        setLandSubTypeOptions(mapped);
      }
    } catch (err) {
      console.error("Failed to fetch land subtype:", err);
    }
  };

  const fetchKhasraQuantum = async (khasraId: string) => {
    const res = await axiosPrivate.post(
      "/api/v1/get-khasra-quantum",
      await e({ khasraId })
    );

    const result = JSON.parse(await d(res.data));

    const kanal = Number(result.area_kanal || 0);
    const marla = Number(result.area_marla || 0);
    const sqft = Number(result.area_sqft_marabba || 0);

    let totalSqft =
      (kanal * 20 * 272) +
      (marla * 272) +
      sqft;


    const kanalOut = Math.floor(totalSqft / (20 * 272));
    totalSqft = totalSqft % (20 * 272);

    const marlaOut = Math.floor(totalSqft / 272);
    const sqftOut = Math.round(totalSqft % 272);

    const quantumStr = `Khasra No. ${result.khasra_no} → ${kanalOut} Kanal ${marlaOut} Marla ${sqftOut} Sqft`;

    setExistingKhasraText(quantumStr);
  };


  const mappedOwners = owners.map((o) => ({
    id: (o as any).id ?? null,
    districtId: Number(selectedDistrict),
    tehsilId: Number(selectedTehsil),
    villageId: Number(selectedVillage),
    khewatId: selectedKhewatId,

    ownerName: o.name,
    relation: o.relation,
    otherRelation: o.other_relation,
    parentage: o.parentage,
    casteId: Number(o.caste_id),
    address: o.address,

    areaKanal: o.area_kanal,
    areaMarla: o.area_marla,
    marabbaFoot: o.marabba_foot,

    landType: o.land_type ? Number(o.land_type.value) : null,
    landSubType: o.land_subtype ? Number(o.land_subtype.value) : null,
  }));


  const mappedCultivators = cultivators.map((c) => ({
    id: (c as any).id ?? null,
    districtId: Number(selectedDistrict),
    tehsilId: Number(selectedTehsil),
    villageId: Number(selectedVillage),
    khewatId: selectedKhewatId,
    khataId: selectedKhataId,

    
    name: c.cultivator_name,
    relation: c.relation,
    otherRelation: c.other_relation,
    parentage: c.parentage,
    address: c.address,
    share: c.share,
    casteId: c.caste_id,
    areaKanal: c.area_kanal,
    areaMarla: c.area_marla,
    marabbaFoot: c.marabba_foot,
    landType: c.land_type ? Number(c.land_type.value) : null,
    landSubType: c.land_subtype ? Number(c.land_subtype.value) : null,
  }));

  const mappedLandTypes = [
    {
      districtId: Number(selectedDistrict),
      tehsilId: Number(selectedTehsil),
      villageId: Number(selectedVillage),
      khewatId: selectedKhewatId,
      khataId: selectedKhataId,
      khasraId: selectedKhasraId,
      landTypes: landTypes.map((l) => Number(l.value)),
      landSubType: selectedLandSubType ? Number(selectedLandSubType.value) : null,
    },
  ];

  // const handleSave = async () => {
  //   validateOwnersArray();
  //   validateCultivatorsArray();

  //   const hasOwnerErrors = Object.keys(ownerErrors).length > 0;
  //   const hasCultivatorErrors = Object.keys(cultivatorErrors).length > 0;

  //   if (hasOwnerErrors || hasCultivatorErrors) {
  //     setOpenAccordions(["owner", "cultivator", "land"]);
  //     alert("Please fix validation errors before saving");
  //     return;
  //   }

  //   try {
  //     const payload = {
  //       owners: mappedOwners,
  //       cultivators: mappedCultivators,
  //       landTypes: mappedLandTypes,
  //     };

  //     console.log("FINAL DATA", payload);

  //     const encrypted = await e(payload);
  //     await axiosPrivate.post(
  //       "/api/khewatModification/saveOwnerCultivatorAndLandType",
  //       encrypted,
  //       {
  //         headers: {
  //           "Content-Type": "text/plain;charset=UTF-8",
  //           "Accept": "application/json",
  //         },
  //         transformRequest: [(data) => data],
  //       }
  //     );

  //     alert("Data saved successfully");
  //     handleCancel();

  //   } catch (error: any) {
  //     console.error(error);
  //     alert("Error saving data");
  //   }
  // };

  const handleSave = async () => {
    // Validate and capture errors synchronously
    const ownerErrs: { [key: string]: string } = {};
    owners.forEach((owner, idx) => {
      const res = ownerSchema.safeParse(owner);
      if (!res.success)
        res.error.errors.forEach((issue) => {
          ownerErrs[`owner_${idx}_${String(issue.path[0] ?? "")}`] = issue.message;
        });
    });

    const cultivatorErrs: { [key: string]: string } = {};
    cultivators.forEach((cultivator, idx) => {
      const res = cultivatorSchema.safeParse(cultivator);
      if (!res.success)
        res.error.errors.forEach((issue) => {
          cultivatorErrs[`cultivator_${idx}_${String(issue.path[0] ?? "")}`] = issue.message;
        });
    });

    // ✅ Set errors for display on fields
    setOwnerErrors(ownerErrs);
    setCultivatorErrors(cultivatorErrs);

    if (Object.keys(ownerErrs).length > 0 || Object.keys(cultivatorErrs).length > 0) {
      setOpenAccordions(["owner", "cultivator", "land"]);
      alert("Please fix validation errors before saving");
      return;
    }

    try {
      const payload = {
        owners: mappedOwners,
        cultivators: mappedCultivators,
        landTypes: mappedLandTypes,
      };

      const encrypted = await e(payload);
      await axiosPrivate.post(
        "/api/khewatModification/saveOwnerCultivatorAndLandType",
        encrypted,
        {
          headers: { "Content-Type": "text/plain;charset=UTF-8", "Accept": "application/json" },
          transformRequest: [(data) => data],
        }
      );

      alert("Data saved successfully");
      handleCancel();
    } catch (error: any) {
      console.error(error);
      alert("Error saving data");
    }
  };

  useEffect(() => {
    fetchLoggedInUser();
    fetchDistricts();
    fetchCasteData();
    fetchLandTypeOptions();
    fetchlandSubTypeOptions();
  }, []);

  useEffect(() => {
    if (selectedDistrict) fetchTehsils(selectedDistrict);
  }, [selectedDistrict]);

  useEffect(() => {
    if (selectedTehsil) fetchVillages(selectedTehsil);
  }, [selectedTehsil]);

  useEffect(() => {
    if (selectedVillage) {
      fetchKhewat(selectedVillage);

      setSelectedKhewatId("");
      setSelectedKhataId("");
      setSelectedKhasraId("");

      setOwners([blankOwner()]);
      setCultivators([blankCultivator()]);
      setLandTypes([]);
      setExistingOwnerText("");
      setExistingCultivatorText("");
    }
  }, [selectedVillage]);

  useEffect(() => {
    if (selectedKhewatId) {
      fetchKhata(selectedKhewatId);
      fetchKhewatOwnerData(selectedKhewatId);
      fetchSavedOwners(selectedKhewatId);

      setIsOwnerEnabled(true);
      setIsCultivatorEnabled(false);
      setIsLandEnabled(false);
      setOpenAccordions(["owner"]);

      setSelectedKhataId("");
      setSelectedKhasraId("");

      setCultivators([blankCultivator()]);
      setLandTypes([]);
      setExistingCultivatorText("");

    } else {
      setIsOwnerEnabled(false);
      setExistingOwnerText("");
      setOwners([blankOwner()]);
    }
  }, [selectedKhewatId]);

  useEffect(() => {
    if (selectedKhataId) {
      fetchKhasra(selectedKhataId);
      fetchCultivatorData(selectedKhataId);
      fetchSavedCultivators(selectedKhataId);

      setIsCultivatorEnabled(true);
      setIsLandEnabled(false);
      setOpenAccordions(["owner", "cultivator"]);

      setSelectedKhasraId("");
      setLandTypes([]);

    } else {
      setIsCultivatorEnabled(false);
      setExistingCultivatorText("");
      setCultivators([blankCultivator()]);
    }
  }, [selectedKhataId]);

  useEffect(() => {
    if (selectedKhasraId) {
      setIsLandEnabled(true);
      fetchSavedLandTypes(selectedKhasraId);
      fetchKhasraQuantum(selectedKhasraId);
      setOpenAccordions(["owner", "cultivator", "land"]);
    } else {
      setIsLandEnabled(false);
      setLandTypes([]);
      setExistingKhasraText("");
    }
  }, [selectedKhasraId]);

  useEffect(() => {
    if (!importKhewatId) return;
    setImportMessage("");
    if (importKhewatId === selectedKhewatId) {
      alert("Cannot import from same khewat");
      setImportKhewatId("");
      return;
    }
    fetchSavedOwners(importKhewatId, true);
  }, [importKhewatId]);

  useEffect(() => {
    if (!importKhataId) return;

    setImportKhataMessage("");

    if (importKhataId === selectedKhataId) {
      alert("Cannot import from same khata");
      setImportKhataId("");
      return;
    }

    fetchSavedCultivators(importKhataId, true);

  }, [importKhataId]);

  const restrictInputKeys = (
    e: React.KeyboardEvent<HTMLInputElement>,
    type: "number" | "number-with-character" | "text-with-symbols" | "share" | "name"
  ) => {
    const key       = e.key;
    const input     = e.currentTarget;
    const value     = input.value;
    const cursorPos = input.selectionStart || 0;

    const navKeys = ["Backspace","Delete","Tab","Enter","ArrowLeft","ArrowRight","ArrowUp","ArrowDown","Home","End"];
    if (navKeys.includes(key)) return;
    if ((e.ctrlKey || e.metaKey) && ["a","c","v","x"].includes(key.toLowerCase())) return;

    switch (type) {
      case "number":
        if (!/[0-9]/.test(key)) e.preventDefault();
        break;
      case "number-with-character":
        if (!/^[\p{L}\p{N} ]+$/u.test(key)) e.preventDefault();
        break;
      case "text-with-symbols":
        if (!/[a-zA-Z0-9 ]/.test(key) && !["/","_","-",",",".","'"].includes(key))
          e.preventDefault();
        break;
      case "name":
        if (!/[a-zA-Z\s]/.test(key)) e.preventDefault();
        break;
      case "share": {
        if (!/[0-9/]/.test(key)) { e.preventDefault(); return; }
        if (key === "/" && cursorPos === 0)     { e.preventDefault(); return; }
        if (key === "/" && value.includes("/")) { e.preventDefault(); return; }
        const newValue = value.slice(0, cursorPos) + key + value.slice(cursorPos);
        const parts    = newValue.split("/");
        if (parts[0]?.startsWith("0") && parts[0].length > 1 && key >= "0" && key <= "9")
          { e.preventDefault(); return; }
        if (parts.length === 2 && parts[1]?.startsWith("0") && parts[1].length > 1 && key >= "0" && key <= "9")
          { e.preventDefault(); return; }
        if (parts.length === 2 && parts[1] && key >= "0" && key <= "9") {
          if (parseInt(parts[1], 10) > 9999) { e.preventDefault(); return; }
        }
        break;
      }
    }
  };

  const validateOwnerFieldLive = (index: number, field: string, value: any) => {
    const candidate = { ...owners[index], [field]: value };
    setOwnerErrors((prev) => { const n = { ...prev }; delete n[`owner_${index}_${field}`]; return n; });
    const res = ownerSchema.safeParse(candidate);
    if (!res.success) {
      const errs: { [k: string]: string } = {};
      res.error.errors.forEach((issue) => {
        errs[`owner_${index}_${String(issue.path[0] ?? "")}`] = issue.message;
      });
      setOwnerErrors((prev) => ({ ...prev, ...errs }));
    }
  };

  const validateOwnersArray = (list?: typeof owners) => {
    const arr = list ?? owners;
    setOwnerErrors((prev) =>
      Object.fromEntries(Object.entries(prev).filter(([k]) => !k.startsWith("owner_"))) as { [k: string]: string }
    );
    const errs: { [k: string]: string } = {};
    arr.forEach((owner, idx) => {
      const res = ownerSchema.safeParse(owner);
      if (!res.success)
        res.error.errors.forEach((issue) => {
          errs[`owner_${idx}_${String(issue.path[0] ?? "")}`] = issue.message;
        });
    });
    if (Object.keys(errs).length > 0) setOwnerErrors((prev) => ({ ...prev, ...errs }));
  };

  // const handleOwnerChange = (index: number, field: string, value: any) => {
  //   if (field === "area_marla")   { const n = Number(value); if (n > 19)  value = "19"; }
  //   if (field === "marabba_foot") { const n = Number(value); if (n > 271) value = "271"; }
  //   if (["area_marla","marabba_foot","area_kanal"].includes(field) && value === "") value = 0;
  //   if (["area_kanal","area_marla","marabba_foot"].includes(field)) value = Number(value);
  //   setOwners((prev) => { const next = [...prev]; next[index] = { ...next[index], [field]: value }; return next; });
  // };

  const handleOwnerChange = (index: number, field: string, value: any) => {

    // Land Type
    if (field === "land_type") {
      setOwners(prev => {
        const next = [...prev];
        next[index] = {
          ...next[index],
          land_type: value,
          land_subtype: null
        };
        return next;
      });
      return;
    }

    // Land Subtype
    if (field === "land_subtype") {
      setOwners(prev => {
        const next = [...prev];
        next[index] = {
          ...next[index],
          land_subtype: value
        };
        return next;
      });
      return;
    }

    // Existing logic
    if (field === "area_marla") {
      const n = Number(value);
      if (n > 19) value = "19";
    }

    if (field === "marabba_foot") {
      const n = Number(value);
      if (n > 271) value = "271";
    }

    if (["area_marla","marabba_foot","area_kanal"].includes(field) && value === "") {
      value = 0;
    }

    if (["area_kanal","area_marla","marabba_foot"].includes(field)) {
      value = Number(value);
    }

    setOwners(prev => {
      const next = [...prev];
      next[index] = { ...next[index], [field]: value };
      return next;
    });
  };

  const addNewOwner = () => {
    setOwners((prev) => {
      const next = [...prev, blankOwner()];
      setOwnerErrors((prevErr) =>
        Object.fromEntries(Object.entries(prevErr).filter(([k]) => !k.startsWith("owner_"))) as { [k: string]: string }
      );
      return next;
    });
  };

  const removeOwner = (index: number) => {
    if (owners.length === 1) { alert("At least one owner required"); return; }
    const next = owners.filter((_, i) => i !== index);
    setOwners(next);
    setOwnerErrors((prev) =>
      Object.fromEntries(Object.entries(prev).filter(([k]) => !k.startsWith("owner_"))) as { [k: string]: string }
    );
    validateOwnersArray(next);
  };

  const validateCultivatorFieldLive = (index: number, field: string, value: any) => {
    const candidate = { ...cultivators[index], [field]: value };
    setCultivatorErrors((prev) => { const n = { ...prev }; delete n[`cultivator_${index}_${field}`]; return n; });
    const res = cultivatorSchema.safeParse(candidate);
    if (!res.success) {
      const errs: { [k: string]: string } = {};
      res.error.errors.forEach((issue) => {
        errs[`cultivator_${index}_${String(issue.path[0] ?? "")}`] = issue.message;
      });
      setCultivatorErrors((prev) => ({ ...prev, ...errs }));
    }
  };

  const validateCultivatorsArray = (list?: typeof cultivators) => {
    const arr = list ?? cultivators;
    setCultivatorErrors((prev) =>
      Object.fromEntries(Object.entries(prev).filter(([k]) => !k.startsWith("cultivator_"))) as { [k: string]: string }
    );
    const errs: { [k: string]: string } = {};
    arr.forEach((cultivator, idx) => {
      const res = cultivatorSchema.safeParse(cultivator);
      if (!res.success)
        res.error.errors.forEach((issue) => {
          errs[`cultivator_${idx}_${String(issue.path[0] ?? "")}`] = issue.message;
        });
    });
    if (Object.keys(errs).length > 0) setCultivatorErrors((prev) => ({ ...prev, ...errs }));
  };

  // const handleCultivatorChange = (index: number, field: string, value: any) => {
  //   setCultivators((prev) => { const next = [...prev]; next[index] = { ...next[index], [field]: value }; return next; });
  // };

  // const handleCultivatorChange = (index: number, field: string, value: any) => {
  //   if (field === "area_marla") { if (Number(value) > 19) value = "19"; }
  //   if (field === "marabba_foot") { if (Number(value) > 271) value = "271"; }

  //   if (["area_kanal","area_marla","marabba_foot"].includes(field)) {
  //     value = value === "" ? 0 : Number(value);
  //   }

  //   setCultivators((prev) => {
  //     const next = [...prev];
  //     next[index] = { ...next[index], [field]: value };
  //     return next;
  //   });


  // };

  const handleCultivatorChange = (index: number, field: string, value: any) => {

    // Land Type change
    if (field === "land_type") {
      setCultivators(prev => {
        const next = [...prev];
        next[index] = {
          ...next[index],
          land_type: value,
          land_subtype: null // reset subtype
        };
        return next;
      });
      return;
    }

    // Land Subtype change
    if (field === "land_subtype") {
      setCultivators(prev => {
        const next = [...prev];
        next[index] = {
          ...next[index],
          land_subtype: value
        };
        return next;
      });
      return;
    }

    // Area validations (existing logic)
    if (field === "area_marla") {
      if (Number(value) > 19) value = "19";
    }

    if (field === "marabba_foot") {
      if (Number(value) > 271) value = "271";
    }

    if (["area_kanal", "area_marla", "marabba_foot"].includes(field)) {
      value = value === "" ? 0 : Number(value);
    }

    // Default update
    setCultivators(prev => {
      const next = [...prev];
      next[index] = {
        ...next[index],
        [field]: value
      };
      return next;
    });
  };

  const addNewCultivator = () => {
    setCultivators((prev) => {
      const next = [...prev, blankCultivator()];
      setCultivatorErrors((prevErr) =>
        Object.fromEntries(Object.entries(prevErr).filter(([k]) => !k.startsWith("cultivator_"))) as { [k: string]: string }
      );
      return next;
    });
  };

  const removeCultivator = (index: number) => {
    if (cultivators.length === 1) { alert("At least one cultivator required"); return; }
    const next = cultivators.filter((_, i) => i !== index);
    setCultivators(next);
    setCultivatorErrors((prev) =>
      Object.fromEntries(Object.entries(prev).filter(([k]) => !k.startsWith("cultivator_"))) as { [k: string]: string }
    );
    validateCultivatorsArray(next);
  };

  const fetchKhewatOwnerData = async (khewatId: string) => {
    try {
      const param = {
        villageId: selectedVillage,
        khewatId: [khewatId],
      };

      const response = await axiosPrivate.post(
        "/api/v1/get-khewat-data-by-khewat-id",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));

        const ownerStr = result
          .map((row: any) => row?.owner_str ?? "")
          .filter((str: string) => str.trim() !== "")
          .join(" | ");

        setExistingOwnerText(ownerStr);
      }
    } catch (error) {
      console.error("Failed to fetch khewat owner data:", error);
    }
  };

  const fetchCultivatorData = async (khataId: string) => {
    try {
      const param = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: khataId,
      };

      const response = await axiosPrivate.post(
        "/api/v1/get-kast-by-khata",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));

        const kastStr = result
          .map((row: any) => row?.kast_str ?? "")
          .filter((str: string) => str.trim() !== "")
          .join(" | ");

        setExistingCultivatorText(kastStr);
      }
    } catch (error) {
      console.error("Failed to fetch cultivator data:", error);
    }
  };

  // const fetchSavedOwners = async (khewatId: string) => {
  //   try {
  //     const param = {
  //       villageId: Number(selectedVillage),
  //       khewatId: khewatId,
  //     };
  //     const response = await axiosPrivate.post(
  //       "/api/khewatModification/getOwners",
  //       await e(param)
  //     );

  //     if (response?.status === 200) {
  //       const data = JSON.parse(await d(response.data));

  //       if (data && data.length > 0) {
  //         const mapped = data.map((o: any) => ({
  //         id: o.id ?? null,
  //         name: o.ownerName,
  //         relation: o.relation,
  //         other_relation: o.otherRelation || "",
  //         parentage: o.parentage,
  //         caste_id: String(o.casteId || ""),
  //         caste_name: caste.find(c => c.casteid === String(o.casteId))?.castename || "",
  //         address: o.address,
  //         area_kanal: o.areaKanal || 0,
  //         area_marla: o.areaMarla || 0,
  //         marabba_foot: o.marabbaFoot || 0,
  //         land_type: landTypeOptions.find(opt => Number(opt.value) === o.landType) || null,       // ✅ add
  //         land_subtype: landSubTypeOptions.find(opt => Number(opt.value) === o.landSubType) || null,
  //       }));

  //         setOwners(mapped);
  //       } else {
  //         setOwners([blankOwner()]);
  //       }
  //     }
  //   } catch (error) {
  //     console.error("Failed to fetch saved owners:", error);
  //   }
  // };

  const fetchSavedOwners = async (khewatId: string, isImport = false) => {
    try {
      const param = {
        villageId: Number(selectedVillage),
        khewatId: khewatId,
      };

      const response = await axiosPrivate.post(
        "/api/khewatModification/getOwners",
        await e(param)
      );

      if (response?.status === 200) {
        const data = JSON.parse(await d(response.data));

        if (data && data.length > 0) {
          if (isImport) {
            setImportMessage("");
          }
          const mapped = data.map((o: any) => ({
            id: isImport ? null : o.id ?? null,

            name: o.ownerName,
            relation: o.relation,
            other_relation: o.otherRelation || "",
            parentage: o.parentage,
            caste_id: String(o.casteId || ""),
            caste_name:
              caste.find(c => c.casteid === String(o.casteId))?.castename || "",
            address: o.address,
            area_kanal: o.areaKanal || 0,
            area_marla: o.areaMarla || 0,
            marabba_foot: o.marabbaFoot || 0,

            land_type: landTypeOptions.find(opt => Number(opt.value) === o.landType) || null,
            land_subtype: landSubTypeOptions.find(opt => Number(opt.value) === o.landSubType) || null,
          }));

          setOwners(prev => {
            if (isImport) {
              return [...prev, ...mapped]; // merge
            } else {
              return mapped; // normal
            }
          });

        } else {
          if (isImport) {
            setImportMessage("No owners found in selected khewat");
          } else {
            setOwners([blankOwner()]);
          }

        }
      }
    } catch (error) {
      console.error("Failed to fetch saved owners:", error);
    }
  };

  // const fetchSavedCultivators = async (khataId: string) => {
  //   try {
  //     const param = {
  //       villageId: Number(selectedVillage),
  //       khewatId: selectedKhewatId,
  //       khataId: khataId,
  //     };
  //     const response = await axiosPrivate.post(
  //       "/api/khewatModification/getCultivators",
  //        await e(param)
  //     );

  //     if (response?.status === 200) {
  //       const data = JSON.parse(await d(response.data));

  //       if (data && data.length > 0) {
  //         const mapped = data.map((c: any) => ({
  //           id: c.id ?? null,
  //           cultivator_name: c.name,
  //           relation: c.relation,
  //           other_relation: c.otherRelation || "",
  //           parentage: c.parentage,
  //           caste_id: String(c.casteId || ""),
  //           caste_name: caste.find(opt => opt.casteid === String(c.casteId))?.castename || "",
  //           address: c.address,
  //           share: c.share || "",
  //           area_kanal: c.areaKanal || 0,
  //           area_marla: c.areaMarla || 0,
  //           marabba_foot: c.marabbaFoot || 0,

  //           land_type: landTypeOptions.find(opt => Number(opt.value) === c.landType) || null,
  //           land_subtype: landSubTypeOptions.find(opt => Number(opt.value) === c.landSubType) || null,
  //         }));

  //         setCultivators(mapped);
  //       } else {
  //         setCultivators([blankCultivator()]);
  //       }
  //     }
  //   } catch (error) {
  //     console.error("Failed to fetch cultivators:", error);
  //   }
  // };

  const fetchSavedCultivators = async (khataId: string, isImport = false) => {
    try {
      const param = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: khataId,
      };

      const response = await axiosPrivate.post(
        "/api/khewatModification/getCultivators",
        await e(param)
      );

      if (response?.status === 200) {
        const data = JSON.parse(await d(response.data));
        if (data && data.length > 0) {
          if (isImport) {
            setImportKhataMessage("");
          }

          const mapped = data.map((c: any) => ({
            id: isImport ? null : c.id ?? null,
            cultivator_name: c.name,
            relation: c.relation,
            other_relation: c.otherRelation || "",
            parentage: c.parentage,
            caste_id: String(c.casteId || ""),
            caste_name:
              caste.find(opt => opt.casteid === String(c.casteId))?.castename || "",
            address: c.address,
            share: c.share || "",

            area_kanal: c.areaKanal || 0,
            area_marla: c.areaMarla || 0,
            marabba_foot: c.marabbaFoot || 0,

            land_type:
              landTypeOptions.find(opt => Number(opt.value) === c.landType) || null,

            land_subtype:
              landSubTypeOptions.find(opt => Number(opt.value) === c.landSubType) || null,
          }));

          setCultivators(prev => {
            if (isImport) {
              return [...prev, ...mapped]; // merge
            } else {
              return mapped; // normal
            }
          });
        } else {

          if (isImport) {
            setImportKhataMessage("No cultivators found in selected khata");
          } else {
            setCultivators([blankCultivator()]);
          }
        }
      }
    } catch (error) {
      console.error("Failed to fetch cultivators:", error);
    }
  };



  const fetchSavedLandTypes = async (khasraId: string) => {
    try {

      const param = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: selectedKhataId,
        khasraId: khasraId,
      };
      const response = await axiosPrivate.post(
        "/api/khewatModification/getLandTypes",
        await e(param)
      );

      if (response?.status === 200) {
        const data = JSON.parse(await d(response.data));

        if (data && data.length > 0) {
          const types = data[0].landTypes || [];
          const mapped = types.map((id: number) => {
            const option = landTypeOptions.find(
              (opt) => Number(opt.value) === id
            );

            return option || { value: String(id), label: String(id) };
          });

          setLandTypes(mapped);
        } else {
          setLandTypes([]);
        }
      }
    } catch (error) {
      console.error("Failed to fetch land types:", error);
    }
  };

  // const fetchSavedLandTypes = async (khasraId: string) => {
  //   try {
  //     const param = {
  //       villageId: Number(selectedVillage),
  //       khewatId: selectedKhewatId,
  //       khataId: selectedKhataId,
  //       khasraId: khasraId,
  //     };

  //     const response = await axiosPrivate.post(
  //       "/api/khewatModification/getLandTypes",
  //       await e(param)
  //     );

  //     if (response?.status === 200) {
  //       const data = JSON.parse(await d(response.data));

  //       if (data && data.length > 0) {

  //         const types = data[0].landTypes || [];
  //         const mapped = types.map((id: number) => {
  //           const option = landTypeOptions.find(
  //             (opt) => Number(opt.value) === id
  //           );
  //           return option || { value: String(id), label: String(id) };
  //         });

  //         setLandTypes(mapped);

  //         const subTypeId = data[0].landSubType;

  //         if (subTypeId) {
  //           const selected = landSubTypeOptions.find(
  //             (opt) => Number(opt.value) === subTypeId
  //           );

  //           setSelectedLandSubType(selected || null);
  //         } else {
  //           setSelectedLandSubType(null);
  //         }

  //       } else {
  //         setLandTypes([]);
  //         setSelectedLandSubType(null);
  //       }
  //     }
  //   } catch (error) {
  //     console.error("Failed to fetch land types:", error);
  //   }
  // };


  return (
    <>
      <DocumentTitle title="Khewat Modification" />

      <section>
        <InnerHeader />

        <Main>
          <div className="mb-4">
            <h1 className="text-2xl font-bold">Khewat Modification</h1>
            <p className="text-muted-foreground">Modify existing Khewat records</p>
          </div>

          <Card className="rounded-xl">
            <CardContent>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-6 gap-4">

                {/* District */}
                <div>
                  <label className="text-sm font-medium">District</label>
                  <Select value={selectedDistrict} disabled>
                    <SelectTrigger className="w-full"><SelectValue /></SelectTrigger>
                    <SelectContent>
                      {districts.map((dist) => (
                        <SelectItem key={dist.distId} value={dist.distId.toString()}>
                          {dist.distNameE} / {dist.distNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Tehsil */}
                <div>
                  <label className="text-sm font-medium">Tehsil</label>
                  <Select value={selectedTehsil} disabled>
                    <SelectTrigger className="w-full"><SelectValue /></SelectTrigger>
                    <SelectContent>
                      {tehsils.map((t) => (
                        <SelectItem key={t.tehId} value={t.tehId.toString()}>
                          {t.tehNameE} / {t.tehNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Village */}
                <div>
                  <label className="text-sm font-medium">Village</label>
                  <Select value={selectedVillage} disabled>
                    <SelectTrigger className="w-full"><SelectValue /></SelectTrigger>
                    <SelectContent>
                      {villages.map((v) => (
                        <SelectItem key={v.villId} value={v.villId.toString()}>
                          {v.villNameE} / {v.villNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Khewat */}
                <div>
                  <label className="text-sm font-medium">Khewat</label>
                  <Select
                    value={selectedKhewatId}
                    onValueChange={setSelectedKhewatId}
                    disabled={!selectedVillage}
                  >
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Select Khewat" />
                    </SelectTrigger>
                    <SelectContent>
                      {khewatDropdown.map((k: any) => (
                        <SelectItem
                          key={k.khewatid ?? k.khewatID}
                          value={String(k.khewatid ?? k.khewatID)}
                        >
                          {k.khewatno ?? k.khewatNo}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Khata */}
                <div>
                  <label className="text-sm font-medium">Khata</label>
                  <Select
                    value={selectedKhataId}
                    onValueChange={setSelectedKhataId}
                    disabled={!selectedKhewatId}
                  >
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Select Khata" />
                    </SelectTrigger>
                    <SelectContent>
                      {khataDropdown.map((k: any, index) => (
                        <SelectItem
                          key={`${k.khataid ?? k.khataId}_${index}`}
                          value={String(k.khataid ?? k.khataId)}
                        >
                          {k.khatano ?? k.khataNo}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Khasra */}
                <div>
                  <label className="text-sm font-medium">Khasra</label>
                  <Select
                    value={selectedKhasraId}
                    onValueChange={setSelectedKhasraId}
                    disabled={!selectedKhataId}
                  >
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Select Khasra" />
                    </SelectTrigger>
                    <SelectContent>
                      {khasraDropdown.map((k: any, index) => (
                        <SelectItem
                          key={`${k.khasraid}_${index}`}
                          value={String(k.khasraid)}
                        >
                          {k.khasrano}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

              </div>
            </CardContent>
          </Card>

          {/* ── Accordion sections ── */}
          <div className="mt-6">
            <Accordion type="multiple" value={openAccordions} onValueChange={setOpenAccordions} className="w-full rounded-xl border p-4">
              <AccordionItem value="owner">
                <AccordionTrigger className="text-base font-semibold" disabled={!isOwnerEnabled}>
                  <span>Owner Details</span>
                  <span className="ml-2 text-sm font-normal text-muted-foreground">
                    ({owners.length} {owners.length === 1 ? "owner" : "owners"})
                  </span>
                </AccordionTrigger>

                <AccordionContent>
                  <div className="space-y-4 pt-2">

                    {/* Existing Owner String (Readonly Display) */}
                    <div className="flex flex-col space-y-1.5">
                      <Label>Existing Owner Details</Label>

                      <textarea
                        value={existingOwnerText}
                        readOnly
                        placeholder="Existing owner details will appear here..."
                        className="w-full min-h-[100px] max-h-[400px] overflow-y-auto resize-none rounded-md border border-input bg-muted px-3 py-2 text-sm"
                        rows={1}
                        onInput={(e: any) => {
                          e.target.style.height = "auto";
                          e.target.style.height = e.target.scrollHeight + "px";
                        }}
                      />
                    </div>

                    <div className="flex flex-col w-[250px]">
                      <Label>Import Data from Khewat</Label>
                      <Select
                        value={importKhewatId}
                        onValueChange={setImportKhewatId}
                      >
                        <SelectTrigger>
                          <SelectValue placeholder="Select Khewat to import" />
                        </SelectTrigger>
                        <SelectContent>
                          {khewatDropdown.map((k: any) => (
                            <SelectItem
                              key={k.khewatid ?? k.khewatID}
                              value={String(k.khewatid ?? k.khewatID)}
                            >
                              {k.khewatno ?? k.khewatNo}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      {importMessage && (
                        <p className="text-sm text-red-600 mt-1">
                          {importMessage}
                        </p>
                      )}
                    </div>

                    {owners.map((owner, index) => (
                      <Card key={index} className="shadow-sm border border-gray-200">
                        <CardHeader className="flex flex-row justify-between items-center py-3 px-4">
                          <CardTitle className="text-blue-700 text-base font-semibold">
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

                        {/* <CardContent className="flex flex-wrap gap-3 px-4 pb-4 items-end">

                          <div className="flex flex-col min-w-[160px] flex-1">
                            <Label>Owner Name</Label>
                            <Input
                              value={owner.name}
                              placeholder="Enter owner's name"
                              onChange={(e) => {
                                handleOwnerChange(index, "name", e.target.value);
                                validateOwnerFieldLive(index, "name", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_name`] && (
                                <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_name`]}</p>
                              )}
                          </div>

                          <div className="flex flex-col min-w-[140px] flex-1">
                            <Label>Relation</Label>
                            <ReactSelect
                              options={relationOptions}
                              value={relationOptions.find((opt) => opt.value === owner.relation) ?? null}
                              onChange={(option) => {
                                const value = option?.value ?? "";
                                handleOwnerChange(index, "relation", value);
                                validateOwnerFieldLive(index, "relation", value);
                              }}
                              className="text-sm"
                              menuPortalTarget={document.body}
                              isClearable
                            />
                          </div>

                          {owner.relation === "Others" && (
                            <div className="flex flex-col min-w-[140px] flex-1">
                              <Label>Specify</Label>
                              <Input
                                value={owner.other_relation}
                                onChange={(e) => {
                                  handleOwnerChange(index, "other_relation", e.target.value);
                                  validateOwnerFieldLive(index, "other_relation", e.target.value);
                                }}
                              />
                            </div>
                          )}

                          <div className="flex flex-col min-w-[160px] flex-1">
                            <Label>Parentage</Label>
                            <Input
                              value={owner.parentage}
                              placeholder="Enter owner's parentage"
                              onChange={(e) => {
                                handleOwnerChange(index, "parentage", e.target.value);
                                validateOwnerFieldLive(index, "parentage", e.target.value);
                              }}
                            />
                          </div>

                          <div className="flex flex-col min-w-[140px] flex-1">
                            <Label>Caste</Label>
                            <ReactSelect
                              options={casteOptions}
                              value={casteOptions.find((opt) => String(opt.value) === String(owner.caste_id)) ?? null}
                              onChange={(option) => {
                                handleOwnerChange(index, "caste_id", option?.value ?? "");
                                handleOwnerChange(index, "caste_name", option?.label ?? "");
                                validateOwnerFieldLive(index, "caste_name", option?.value);
                              }}
                              className="text-sm"
                              menuPortalTarget={document.body}
                              isClearable
                            />
                            {ownerErrors[`owner_${index}_caste_name`] &&
                            <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_caste_name`]}</p>}
                          </div>

                          <div className="flex flex-col min-w-[200px] flex-1">
                            <Label>Address</Label>
                            <Input
                              value={owner.address}
                              placeholder="Enter owner's address"
                              onChange={(e) => {
                                handleOwnerChange(index, "address", e.target.value);
                                validateOwnerFieldLive(index, "address", e.target.value);
                              }}
                            />
                          </div>

                          <div className="flex flex-col min-w-[80px]">
                            <Label>Kanal</Label>
                            <Input
                              type="number"
                              value={owner.area_kanal}
                              onChange={(e) => {
                                handleOwnerChange(index, "area_kanal", e.target.value);
                                validateOwnerFieldLive(index, "area_kanal", e.target.value);
                              }}
                            />
                          </div>

                          <div className="flex flex-col min-w-[80px]">
                            <Label>Marla</Label>
                            <Input
                              type="number"
                              value={owner.area_marla}
                              onChange={(e) => {
                                handleOwnerChange(index, "area_marla", e.target.value);
                                validateOwnerFieldLive(index, "area_marla", e.target.value);
                              }}
                            />
                          </div>

                          <div className="flex flex-col min-w-[90px]">
                            <Label>Sqft</Label>
                            <Input
                              type="number"
                              value={owner.marabba_foot}
                              onChange={(e) => {
                                handleOwnerChange(index, "marabba_foot", e.target.value);
                                validateOwnerFieldLive(index, "marabba_foot", e.target.value);
                              }}
                            />
                          </div>

                          <div className="flex flex-col min-w-[160px]">
                            <Label>Land Type</Label>
                            <ReactSelect
                              options={landTypeOptions}
                              value={owner.land_type}
                              onChange={(selected) =>
                                handleOwnerChange(index, "land_type", selected)
                              }
                              placeholder="Select"
                              className="text-sm"
                              menuPortalTarget={document.body}
                            />
                            {ownerErrors[`owner_${index}_land_type`] &&
                            <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_land_type`]}</p>}
                          </div>

                          {owner.land_type?.value === "1" && (
                            <div className="flex flex-col min-w-[160px]">
                              <Label>Land Subtype</Label>
                              <ReactSelect
                                options={landSubTypeOptions}
                                value={owner.land_subtype}
                                onChange={(selected) =>
                                  handleOwnerChange(index, "land_subtype", selected)
                                }
                                placeholder="Select"
                                className="text-sm"
                                menuPortalTarget={document.body}
                              />
                              {ownerErrors[`owner_${index}_land_subtype`] &&
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_land_subtype`]}</p>}
                            </div>
                          )}

                        </CardContent> */}

                        <CardContent className="flex flex-wrap gap-3 px-4 pb-4 items-end">
                          {/* Owner Name */}
                          <div className="flex flex-col min-w-[160px] flex-1">
                            <Label>Owner Name</Label>
                            <Input
                              value={owner.name}
                              placeholder="Enter owner's name"
                              onChange={(e) => {
                                handleOwnerChange(index, "name", e.target.value);
                                validateOwnerFieldLive(index, "name", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_name`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_name`]}</p>
                            )}
                          </div>

                          {/* Relation */}
                          <div className="flex flex-col min-w-[140px] flex-1">
                            <Label>Relation</Label>
                            <ReactSelect
                              options={relationOptions}
                              value={relationOptions.find((opt) => opt.value === owner.relation) ?? null}
                              onChange={(option) => {
                                const value = option?.value ?? "";
                                handleOwnerChange(index, "relation", value);
                                validateOwnerFieldLive(index, "relation", value);
                              }}
                              className="text-sm"
                              menuPortalTarget={document.body}
                              isClearable
                            />
                            {ownerErrors[`owner_${index}_relation`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_relation`]}</p>
                            )}
                          </div>

                          {/* Other Relation */}
                          {owner.relation === "Others" && (
                            <div className="flex flex-col min-w-[140px] flex-1">
                              <Label>Specify</Label>
                              <Input
                                value={owner.other_relation}
                                onChange={(e) => {
                                  handleOwnerChange(index, "other_relation", e.target.value);
                                  validateOwnerFieldLive(index, "other_relation", e.target.value);
                                }}
                              />
                              {ownerErrors[`owner_${index}_other_relation`] && (
                                <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_other_relation`]}</p>
                              )}
                            </div>
                          )}

                          {/* Parentage */}
                          <div className="flex flex-col min-w-[160px] flex-1">
                            <Label>Parentage</Label>
                            <Input
                              value={owner.parentage}
                              placeholder="Enter owner's parentage"
                              onChange={(e) => {
                                handleOwnerChange(index, "parentage", e.target.value);
                                validateOwnerFieldLive(index, "parentage", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_parentage`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_parentage`]}</p>
                            )}
                          </div>

                          {/* Caste */}
                          <div className="flex flex-col min-w-[140px] flex-1">
                            <Label>Caste</Label>
                            <ReactSelect
                              options={casteOptions}
                              value={casteOptions.find((opt) => String(opt.value) === String(owner.caste_id)) ?? null}
                              onChange={(option) => {
                                handleOwnerChange(index, "caste_id", option?.value ?? "");
                                handleOwnerChange(index, "caste_name", option?.label ?? "");
                                validateOwnerFieldLive(index, "caste_name", option?.value);
                              }}
                              className="text-sm"
                              menuPortalTarget={document.body}
                              isClearable
                            />
                            {ownerErrors[`owner_${index}_caste_name`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_caste_name`]}</p>
                            )}
                          </div>

                          {/* Address */}
                          <div className="flex flex-col min-w-[200px] flex-1">
                            <Label>Address</Label>
                            <Input
                              value={owner.address}
                              placeholder="Enter owner's address"
                              onChange={(e) => {
                                handleOwnerChange(index, "address", e.target.value);
                                validateOwnerFieldLive(index, "address", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_address`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_address`]}</p>
                            )}
                          </div>

                          {/* Kanal */}
                          <div className="flex flex-col min-w-[80px]">
                            <Label>Kanal</Label>
                            <Input
                              type="number"
                              value={owner.area_kanal}
                              onChange={(e) => {
                                handleOwnerChange(index, "area_kanal", e.target.value);
                                validateOwnerFieldLive(index, "area_kanal", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_area_kanal`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_area_kanal`]}</p>
                            )}
                          </div>

                          {/* Marla */}
                          <div className="flex flex-col min-w-[80px]">
                            <Label>Marla</Label>
                            <Input
                              type="number"
                              value={owner.area_marla}
                              onChange={(e) => {
                                handleOwnerChange(index, "area_marla", e.target.value);
                                validateOwnerFieldLive(index, "area_marla", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_area_marla`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_area_marla`]}</p>
                            )}
                          </div>

                          {/* Sqft */}
                          <div className="flex flex-col min-w-[90px]">
                            <Label>Sqft</Label>
                            <Input
                              type="number"
                              value={owner.marabba_foot}
                              onChange={(e) => {
                                handleOwnerChange(index, "marabba_foot", e.target.value);
                                validateOwnerFieldLive(index, "marabba_foot", e.target.value);
                              }}
                            />
                            {ownerErrors[`owner_${index}_marabba_foot`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_marabba_foot`]}</p>
                            )}
                          </div>

                          {/* Land Type */}
                          <div className="flex flex-col min-w-[160px]">
                            <Label>Land Type</Label>
                            <ReactSelect
                              options={landTypeOptions}
                              value={owner.land_type}
                              onChange={(selected) => {
                                handleOwnerChange(index, "land_type", selected);
                                validateOwnerFieldLive(index, "land_type", selected);
                              }}
                              placeholder="Select"
                              className="text-sm"
                              menuPortalTarget={document.body}
                            />
                            {ownerErrors[`owner_${index}_land_type`] && (
                              <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_land_type`]}</p>
                            )}
                          </div>

                          {/* Land Subtype (only for State Land) */}
                          {owner.land_type?.value === "1" && (
                            <div className="flex flex-col min-w-[160px]">
                              <Label>Land Subtype</Label>
                              <ReactSelect
                                options={landSubTypeOptions}
                                value={owner.land_subtype}
                                onChange={(selected) => {
                                  handleOwnerChange(index, "land_subtype", selected);
                                  validateOwnerFieldLive(index, "land_subtype", selected);
                                }}
                                placeholder="Select"
                                className="text-sm"
                                menuPortalTarget={document.body}
                              />
                              {ownerErrors[`owner_${index}_land_subtype`] && (
                                <p className="text-red-600 text-xs">{ownerErrors[`owner_${index}_land_subtype`]}</p>
                              )}
                            </div>
                          )}

                        </CardContent>
                      </Card>
                    ))}

                    <Button type="button" onClick={addNewOwner} className="mt-2">
                      ➕ Add New Owner
                    </Button>
                  </div>
                </AccordionContent>
              </AccordionItem>
 
              <AccordionItem value="cultivator">
                <AccordionTrigger className="text-base font-semibold" disabled={!isCultivatorEnabled}>
                  <span>Cultivator Details</span>
                  <span className="ml-2 text-sm font-normal text-muted-foreground">
                    ({cultivators.length} {cultivators.length === 1 ? "cultivator" : "cultivators"})
                  </span>
                </AccordionTrigger>

                <AccordionContent>
                  <div className="space-y-4 pt-2">

                    {/* Existing Cultivator Details */}
                    <div className="flex flex-col space-y-1.5">
                      <Label>Existing Cultivator Details</Label>

                      <textarea
                        value={existingCultivatorText}
                        readOnly
                        placeholder="Existing cultivator details will appear here..."
                        className="w-full min-h-[80px] max-h-[300px] overflow-y-auto resize-none rounded-md border border-input bg-muted px-3 py-2 text-sm"
                        rows={1}
                        onInput={(e: any) => {
                          e.target.style.height = "auto";
                          e.target.style.height = e.target.scrollHeight + "px";
                        }}
                      />
                    </div>

                    <div className="flex flex-col w-[250px]">
                      <Label>Import Data from Khata</Label>
                      <Select
                        value={importKhataId}
                        onValueChange={setImportKhataId}
                      >
                        <SelectTrigger>
                          <SelectValue placeholder="Select Khata to import" />
                        </SelectTrigger>
                        <SelectContent>
                          {khataDropdown.map((k: any) => (
                            <SelectItem
                              key={k.khataid ?? k.khataId}
                              value={String(k.khataid ?? k.khataId)}
                            >
                              {k.khatano ?? k.khataNo}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>

                      {importKhataMessage && (
                        <p className="text-sm text-red-600 mt-1">
                          {importKhataMessage}
                        </p>
                      )}
                    </div>

                    {cultivators.map((cultivator, index) => (
                      <Card key={index} className="shadow-sm border border-gray-200">
                        <CardHeader className="flex flex-row justify-between items-center py-3 px-4">
                          <CardTitle className="text-green-700 text-base font-semibold">
                            Cultivator {index + 1}
                          </CardTitle>
                          <Button
                            type="button"
                            variant="destructive"
                            size="sm"
                            onClick={() => removeCultivator(index)}
                            disabled={cultivators.length === 1}
                          >
                            Remove
                          </Button>
                        </CardHeader>

                        {/* ✅ UPDATED FLEX LAYOUT */}
                        <CardContent className="flex flex-wrap gap-3 px-4 pb-4 items-end">

                          {/* Cultivator Name */}
                          <div className="flex flex-col min-w-[160px] flex-1">
                            <Label>Cultivator Name</Label>
                            <Input
                              value={cultivator.cultivator_name}
                              placeholder="Enter cultivator's name"
                              onChange={(e) => {
                                handleCultivatorChange(index, "cultivator_name", e.target.value);
                                validateCultivatorFieldLive(index, "cultivator_name", e.target.value);
                              }}
                              onKeyDown={(e) => restrictInputKeys(e, "name")}
                            />
                            {cultivatorErrors[`cultivator_${index}_cultivator_name`] && (
                              <p className="text-red-600 text-xs">
                                {cultivatorErrors[`cultivator_${index}_cultivator_name`]}
                              </p>
                            )}
                          </div>

                          {/* Relation */}
                          <div className="flex flex-col min-w-[140px] flex-1">
                            <Label>Relation</Label>
                            <ReactSelect
                              options={relationOptions}
                              value={relationOptions.find((opt) => opt.value === cultivator.relation) ?? null}
                              onChange={(option) => {
                                const value = option?.value ?? "";
                                handleCultivatorChange(index, "relation", value);
                                validateCultivatorFieldLive(index, "relation", value);
                              }}
                              placeholder="Select Relation"
                              className="text-sm"
                              menuPortalTarget={document.body}
                              isClearable
                            />
                            {cultivatorErrors[`cultivator_${index}_relation`] && (
                              <p className="text-red-600 text-xs">
                                {cultivatorErrors[`cultivator_${index}_relation`]}
                              </p>
                            )}
                          </div>

                          {/* Other relation */}
                          {cultivator.relation === "Others" && (
                            <div className="flex flex-col min-w-[140px] flex-1">
                              <Label>Specify Relation</Label>
                              <Input
                                value={cultivator.other_relation}
                                placeholder="Enter relation type"
                                onChange={(e) => {
                                  handleCultivatorChange(index, "other_relation", e.target.value);
                                  validateCultivatorFieldLive(index, "other_relation", e.target.value);
                                }}
                              />
                              {cultivatorErrors[`cultivator_${index}_other_relation`] && (
                                <p className="text-red-600 text-xs">
                                  {cultivatorErrors[`cultivator_${index}_other_relation`]}
                                </p>
                              )}
                            </div>
                          )}

                          {/* Parentage */}
                          <div className="flex flex-col min-w-[160px] flex-1">
                            <Label>Parentage</Label>
                            <Input
                              value={cultivator.parentage}
                              placeholder="Enter parentage"
                              onChange={(e) => {
                                handleCultivatorChange(index, "parentage", e.target.value);
                                validateCultivatorFieldLive(index, "parentage", e.target.value);
                              }}
                            />
                            {cultivatorErrors[`cultivator_${index}_parentage`] && (
                              <p className="text-red-600 text-xs">
                                {cultivatorErrors[`cultivator_${index}_parentage`]}
                              </p>
                            )}
                          </div>

                          {/* Caste */}
                          <div className="flex flex-col min-w-[140px] flex-1">
                            <Label>Caste</Label>
                            <ReactSelect
                              options={casteOptions}
                              value={casteOptions.find((opt) => String(opt.value) === String(cultivator.caste_id)) ?? null}
                              onChange={(option) => {
                                handleCultivatorChange(index, "caste_id", option?.value ?? "");
                                handleCultivatorChange(index, "caste_name", option?.label ?? "");
                                validateCultivatorFieldLive(index, "caste_name", option?.value);
                              }}
                              placeholder="Select Caste"
                              className="text-sm"
                              menuPortalTarget={document.body}
                              isClearable
                            />
                            {cultivatorErrors[`cultivator_${index}_caste_name`] && (
                              <p className="text-red-600 text-xs">
                                {cultivatorErrors[`cultivator_${index}_caste_name`]}
                              </p>
                            )}
                          </div>

                          {/* Address */}
                          <div className="flex flex-col min-w-[200px] flex-1">
                            <Label>Address</Label>
                            <Input
                              value={cultivator.address}
                              placeholder="Enter address"
                              onChange={(e) => {
                                handleCultivatorChange(index, "address", e.target.value);
                                validateCultivatorFieldLive(index, "address", e.target.value);
                              }}
                            />
                            {cultivatorErrors[`cultivator_${index}_address`] && (
                              <p className="text-red-600 text-xs">
                                {cultivatorErrors[`cultivator_${index}_address`]}
                              </p>
                            )}
                          </div>

                          {/* Kanal */}
                          <div className="flex flex-col w-[80px]">
                            <Label>Kanal</Label>
                            <Input
                              type="number"
                              value={cultivator.area_kanal}
                              onChange={(e) => {
                                handleCultivatorChange(index, "area_kanal", e.target.value);
                                validateCultivatorFieldLive(index, "area_kanal", e.target.value);
                              }}
                            />
                            {cultivatorErrors[`cultivator_${index}_area_kanal`] && (
                              <p className="text-red-600 text-xs">{cultivatorErrors[`cultivator_${index}_area_kanal`]}</p>
                            )}
                          </div>

                          {/* Marla */}
                          <div className="flex flex-col w-[80px]">
                            <Label>Marla</Label>
                            <Input
                              type="number"
                              value={cultivator.area_marla}
                              onChange={(e) => handleCultivatorChange(index, "area_marla", e.target.value)}
                            />
                          </div>

                          {/* Sqft */}
                          <div className="flex flex-col w-[90px]">
                            <Label>Sqft</Label>
                            <Input
                              type="number"
                              value={cultivator.marabba_foot}
                              onChange={(e) => handleCultivatorChange(index, "marabba_foot", e.target.value)}
                            />
                          </div>

                          {/* Share */}
                          <div className="flex flex-col min-w-[80px]">
                            <Label>Share</Label>
                            <Input
                              value={cultivator.share}
                              placeholder="Enter share (e.g., 1/2)"
                              onChange={(e) => {
                                handleCultivatorChange(index, "share", e.target.value);
                                validateCultivatorFieldLive(index, "share", e.target.value);
                              }}
                              onKeyDown={(e) => restrictInputKeys(e, "share")}
                            />
                            {cultivatorErrors[`cultivator_${index}_share`] && (
                              <p className="text-red-600 text-xs">
                                {cultivatorErrors[`cultivator_${index}_share`]}
                              </p>
                            )}
                          </div>

                          {/* Land Type */}
                          <div className="flex flex-col min-w-[160px]">
                            <Label>Land Type</Label>
                            <ReactSelect
                              options={landTypeOptions}
                              value={cultivator.land_type}
                              onChange={(selected) =>
                                handleCultivatorChange(index, "land_type", selected)
                              }
                              placeholder="Select"
                              className="text-sm"
                              menuPortalTarget={document.body}
                            />
                            {cultivatorErrors[`cultivator_${index}_land_type`] &&
                            <p className="text-red-600 text-xs">{cultivatorErrors[`cultivator_${index}_land_type`]}</p>}
                          </div>

                          {cultivator.land_type?.value === "1" && (
                            <div className="flex flex-col min-w-[160px]">
                              <Label>Land Subtype</Label>
                              <ReactSelect
                                options={landSubTypeOptions}
                                value={cultivator.land_subtype}
                                onChange={(selected) =>
                                  handleCultivatorChange(index, "land_subtype", selected)
                                }
                                placeholder="Select"
                                className="text-sm"
                                menuPortalTarget={document.body}
                              />
                              {cultivatorErrors[`cultivator_${index}_land_subtype`] &&
                              <p className="text-red-600 text-xs">{cultivatorErrors[`cultivator_${index}_land_subtype`]}</p>}
                            </div>
                          )}
                        </CardContent>
                      </Card>
                    ))}

                    <Button type="button" onClick={addNewCultivator} className="mt-2">
                      ➕ Add New Cultivator
                    </Button>
                  </div>
                </AccordionContent>
              </AccordionItem>
 
              <AccordionItem value="land">
                <AccordionTrigger className="text-base font-semibold" disabled={!isLandEnabled}>
                  Land Details
                </AccordionTrigger>

                <AccordionContent>
                  <div className="flex flex-col space-y-1.5">
                    <Label>Existing Khasra Quantum</Label>

                    <textarea
                      value={existingKhasraText}
                      readOnly
                      placeholder="Khasra quantum will appear here..."
                      className="w-full min-h-[80px] max-h-[300px] overflow-y-auto resize-none rounded-md border border-input bg-muted px-3 py-2 text-sm"
                      rows={1}
                      onInput={(e: any) => {
                        e.target.style.height = "auto";
                        e.target.style.height = e.target.scrollHeight + "px";
                      }}
                    />
                  </div>
                  <Card className="shadow-sm border border-gray-200 mt-3">
                    <CardContent className="p-4">

                      <div className="flex flex-wrap gap-4">
                      {/* Land Type */}
                      <div className="flex flex-col flex-1 min-w-[250px] space-y-2">
                        <Label>Land Type</Label>
                        <ReactSelect
                          options={landTypeOptions}
                          value={landTypes}
                          onChange={(selected) => setLandTypes(selected as SelectOption[])}
                          isMulti
                          placeholder="Select Land Type"
                          className="text-sm"
                          menuPortalTarget={document.body}
                          styles={{
                            menuPortal: (base) => ({ ...base, zIndex: 9999 }),
                          }}
                        />
                      </div>

                      {/* Land Subtype */}
                      <div className="flex flex-col flex-1 min-w-[250px] space-y-2">
                        <Label>Land Subtype</Label>
                        <ReactSelect
                          options={landSubTypeOptions}
                          value={selectedLandSubType}
                          onChange={(selected) => setSelectedLandSubType(selected as SelectOption)}
                          placeholder="Select Land Subtype"
                          className="text-sm"
                          menuPortalTarget={document.body}
                          styles={{
                            menuPortal: (base) => ({ ...base, zIndex: 9999 }),
                          }}
                        />
                      </div>

                    </div>

                    </CardContent>
                  </Card>
                </AccordionContent>
              </AccordionItem>

            </Accordion>

            <div className="flex justify-center gap-4 mt-6">
              <Button type="button" variant="outline" onClick={handleCancel}> Cancel </Button>
              <Button type="button" onClick={handleSave}> Save </Button>
            </div>
          </div>

        </Main>
      </section>
    </>
  );
};

export default KhewatModification;
