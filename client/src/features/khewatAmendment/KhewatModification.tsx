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
import { getLandColumns, getOwnerColumns } from "./khewat-modification-columns";
import { getCultivatorColumns } from "./khewat-modification-columns";
import type { CultivatorData, LandData, OwnerData } from "./khewat-modification-columns";
import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";
import { DataTable } from "../jamabandi/data-table";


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

  const [parentTab, setParentTab] = useState<"VIEW" | "MODIFY">("VIEW");
  const [activeTab, setActiveTab] = useState<"OWNER" | "CULTIVATOR" | "LAND">("OWNER");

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
  const [caste, setCaste] = useState<Caste[]>([]);

  const [owners, setOwners] = useState<OwnerType[]>([blankOwner()]);
  const [ownerErrors, setOwnerErrors] = useState<{ [key: string]: string }>({});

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
  const [importedOwnerKhewats, setImportedOwnerKhewats] = useState<Set<string>>(new Set());

  const [importCultivatorKhewatId, setImportCultivatorKhewatId] = useState("");
  const [importCultivatorKhataList, setImportCultivatorKhataList] = useState<any[]>([]);
  const [importKhataId, setImportKhataId] = useState("");
  const [importedPairs, setImportedPairs] = useState<Set<string>>(new Set());


  const [importKhataMessage, setImportKhataMessage] = useState("");
  const [soilTypeList, setSoilTypeList] = useState<any[]>([]);
  const [selectedSoils, setSelectedSoils] = useState<SelectOption[]>([]);
  const [soilAreas, setSoilAreas] = useState<{ soil_id: string; soil_name_e: string; area_kanal: string; area_marla: string; marabbaFoot: string }[]>([]);
  const [mutationTypeList, setMutationTypeList] = useState<any[]>([]);
  const [selectedMutations, setSelectedMutations] = useState<{ mut_type: string; mut_type_e: string; mut_no: string }[]>([]);

  const [soilErrors, setSoilErrors] = useState<string[]>([]);
  const [mutationErrors, setMutationErrors] = useState<string[]>([]);

  const [ownerGridData, setOwnerGridData] = useState<OwnerData[]>([]);
  const [isOwnerLoading, setIsOwnerLoading] = useState(false);
  const [ownerSorting, setOwnerSorting] = useState<SortingState>([]);
  const [ownerFilters, setOwnerFilters] = useState<ColumnFiltersState>([]);
  const [ownerGlobalFilter, setOwnerGlobalFilter] = useState("");

  const [ownerPageIndex, setOwnerPageIndex] = useState(0);
  const [ownerPageSize, setOwnerPageSize] = useState(10);

  const [ownerTotalRows, setOwnerTotalRows] = useState(0);
  const [ownerPageCount, setOwnerPageCount] = useState(0);

  const [cultivatorGridData, setCultivatorGridData] = useState<CultivatorData[]>([]);
  const [isCultivatorLoading, setIsCultivatorLoading] = useState(false);

  const [landGridData, setLandGridData] = useState<LandData[]>([]);
  const [isLandLoading, setIsLandLoading] = useState(false);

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

  const fetchImportKhata = async (khewatId: string) => {
    const res = await axiosPrivate.post(
      "/api/v1/get-khata-by-khewat",
      await e({ villageId: selectedVillage, khewatId })
    );

    setImportCultivatorKhataList(JSON.parse(await d(res.data)) || []);
  };

  const handleCancel = () => {
    setOwners([blankOwner()]);
    setCultivators([blankCultivator()]);
    setOwnerErrors({});
    setCultivatorErrors({});
    setLandTypes([]);
    setSelectedLandSubType(null);
    setSelectedKhewatId("");
    setSelectedKhataId("");
    setSelectedKhasraId("");

    // reset dropdown lists
    setKhataDropdown([]);
    setKhasraDropdown([]);

    // reset existing text displays
    setExistingOwnerText("");
    setExistingCultivatorText("");
    setExistingKhasraText("");

    // reset accordion states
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
        const mapped: SelectOption[] = data.map((item: { id: number; landTypeName: string }) => ({
          value: String(item.id),
          label: item.landTypeName,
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

  const fetchKhasraSoilAndMutationTypeDetails = async (khasraId: string) => {
    const res = await axiosPrivate.post(
      "/api/khewatModification/get-khasra-soil-mutation-details",
      await e({ khasraId })
    );

    const result = JSON.parse(await d(res.data));

    const soilText = result.soilDetails
      .map((s: any) =>
        `${s.soil_name_e} → ${s.area_kanal}K ${s.area_marla}M ${s.area_sqft_marabba}Sqft`
      )
      .join(" | ");

    const mutationText = result.mutationDetails
      .map((m: any) =>
        `${m.mut_type_e} (No: ${m.mut_no})`
      )
      .join(" | ");

    setExistingKhasraText(
      `Soil: ${soilText}\nMutation: ${mutationText}`
    );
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
      soilDetails: soilAreas.map((s) => ({
        soil_id: s.soil_id,
        area_kanal: Number(s.area_kanal),
        area_marla: Number(s.area_marla),
        marabbaFoot: Number(s.marabbaFoot),
      })),

      mutationDetails: selectedMutations.map((m) => ({
        mut_type: m.mut_type,
        mut_no: m.mut_no,
      })),
    },
  ];

  const handleSave = async () => {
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

    setOwnerErrors(ownerErrs);
    setCultivatorErrors(cultivatorErrs);

    if (Object.keys(ownerErrs).length > 0 || Object.keys(cultivatorErrs).length > 0) {
      setOpenAccordions(["owner", "cultivator", "land"]);
      alert("Please fix validation errors before saving");
      return;
    }
    const isSoilMutationValid = validateSoilAndMutation();
    if (!isSoilMutationValid) {
      setOpenAccordions(["owner", "cultivator", "land"]);
      alert("Please fix soil & mutation errors");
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
    fetchSoilTypes();
    fetchMutationTypes();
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

      setImportedPairs(new Set());
      setImportedOwnerKhewats(new Set());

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
      fetchSoilTypes();
      fetchMutationTypes();
      fetchSavedLandTypes(selectedKhasraId);
      fetchKhasraSoilAndMutationTypeDetails(selectedKhasraId);
      setOpenAccordions(["owner", "cultivator", "land"]);
    } else {
      setIsLandEnabled(false);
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

    if (importedOwnerKhewats.has(importKhewatId)) {
      setImportMessage("Owners from this khewat already imported");
      setImportKhewatId("");
      return;
    }

    fetchSavedOwners(importKhewatId, true);
    setImportedOwnerKhewats(prev => new Set(prev).add(importKhewatId));

  }, [importKhewatId]);

  const getImportKey = (khewatId: string, khataId: string) => {
    return `${khewatId}_${khataId}`;
  };

  useEffect(() => {
    if (!importKhataId) return;

    setImportKhataMessage("");

    if (importKhataId === selectedKhataId) {
      alert("Cannot import from same khata");
      setImportKhataId("");
      return;
    }

    const key = getImportKey(importCultivatorKhewatId, importKhataId);

    // already imported
    if (importedPairs.has(key)) {
      setImportKhataMessage("Data already imported from this Khewat & Khata");
      setImportKhataId("");
      return;
    }

    fetchSavedCultivators(importKhataId, true, importCultivatorKhewatId);

    setImportedPairs(prev => new Set(prev).add(key));
  }, [importKhataId]);
 

  useEffect(() => {
    if (!importCultivatorKhewatId) return;

    if (importCultivatorKhewatId === selectedKhewatId) {
      alert("You are already on this khewat");
      setImportCultivatorKhewatId("");
      setImportCultivatorKhataList([]);
      setImportKhataId("");
      setImportKhataMessage("");

      return;
    }

    fetchImportKhata(importCultivatorKhewatId);
    setImportKhataId("");
    setImportKhataMessage("");

  }, [importCultivatorKhewatId]);

  useEffect(() => {
    if (parentTab === "VIEW" && activeTab === "OWNER") {
      fetchOwnerGridData();
    }
  }, [parentTab, activeTab, selectedVillage, selectedKhewatId]);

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

  const handleOwnerChange = (index: number, field: string, value: any) => {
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


  const handleCultivatorChange = (index: number, field: string, value: any) => {
    if (field === "land_type") {
      setCultivators(prev => {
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
    if (field === "area_marla") {
      if (Number(value) > 19) value = "19";
    }

    if (field === "marabba_foot") {
      if (Number(value) > 271) value = "271";
    }

    if (["area_kanal", "area_marla", "marabba_foot"].includes(field)) {
      value = value === "" ? 0 : Number(value);
    }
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


  const validateSoilAndMutation = () => {
    const soilErrs: string[] = [];
    const mutationErrs: string[] = [];

    if (selectedSoils.length === 0) {
      soilErrs.push("Please select at least one soil type");
    }

    soilAreas.forEach((s, index) => {
      const kanal = Number(s.area_kanal || 0);
      const marla = Number(s.area_marla || 0);
      const sqft = Number(s.marabbaFoot || 0);

      if (kanal === 0 && marla === 0 && sqft === 0) {
        soilErrs.push(`Soil ${index + 1}: Enter area (Kanal/Marla/Sqft)`);
      }
    });

    if (selectedMutations.length === 0) {
      mutationErrs.push("Please select at least one mutation type");
    }
    selectedMutations.forEach((m, index) => {
      if (!m.mut_no || m.mut_no.trim() === "") {
        mutationErrs.push(`Mutation ${index + 1}: Enter mutation number`);
      }
    });
    setSoilErrors(soilErrs);
    setMutationErrors(mutationErrs);

    return soilErrs.length === 0 && mutationErrs.length === 0;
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

  const fetchSavedCultivators = async (khataId: string, isImport = false,khewatIdOverride?: string) => {
    try {
      const param = {
        villageId: Number(selectedVillage),
        khewatId: khewatIdOverride ?? selectedKhewatId,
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
              return [...prev, ...mapped];
            } else {
              return mapped;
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
          const record = data[0];
          const soil = record.soilDetails || [];
          const mappedSoilOptions = soil.map((s: any) => {
            const found = soilTypeList.find(
              (x: any) => String(x.soilId) === String(s.soil_id)
            );

            return {
              label: found?.soilNameE || s.soil_id,
              value: s.soil_id,
            };
          });

          setSelectedSoils(mappedSoilOptions);
          setSoilAreas(
            soil.map((s: any) => ({
              soil_id: s.soil_id,
              soil_name_e: soilTypeList.find((x: any) => String(x.soilId) === String(s.soil_id))?.soilNameE || "",
              area_kanal: String(s.area_kanal || 0),
              area_marla: String(s.area_marla || 0),
              marabbaFoot: String(s.marabbaFoot || 0),
            }))
          );

          const mutation = record.mutationDetails || [];
          setSelectedMutations(
            mutation.map((m: any) => {
              const found = mutationTypeList.find(
                (x: any) => String(x.mut_id) === String(m.mut_type)
              );
              return {
                mut_type: m.mut_type,
                mut_type_e: found?.mut_type_e || m.mut_type,
                mut_no: m.mut_no || "",
              };
            })
          );
        } else {
          setSelectedSoils([]);
          setSoilAreas([]);
          setSelectedMutations([]);
        }
      }
    } catch (error) {
      console.error("Failed to fetch land types:", error);
    }
  };

  const fetchSoilTypes = async () => {
    try {
      const res = await axiosPrivate.post("/api/v1/get-soil-type");
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setSoilTypeList(result || []);
      }
    } catch (err) {
      console.error("Failed to fetch soil types", err);
    }
  };

  const fetchMutationTypes = async () => {
    try {
      const res = await axiosPrivate.post("/api/v1/get-mutation-type");
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setMutationTypeList(result || []);
      }
    } catch (err) {
      console.error("Failed to fetch mutation types", err);
    }
  };

  const handleSoilMultiSelect = (options: any) => {
    const selected = options ?? [];
    setSelectedSoils(selected);

    setSoilAreas((prev) => {
      const updated = [...prev];

      selected.forEach((s: any) => {
        const exists = updated.some((x) => x.soil_id === s.value);
        if (!exists) {
          updated.push({
            soil_id: s.value,
            soil_name_e: s.label,
            area_kanal: "0",
            area_marla: "0",
            marabbaFoot: "0",
          });
        }
      });

      return updated.filter((x) =>
        selected.some((s: any) => s.value === x.soil_id)
      );
    });
  };

  const updateSoilArea = (
    soilId: string,
    field: "area_kanal" | "area_marla" | "marabbaFoot",
    value: string
  ) => {

    if (field === "area_kanal" && !/^\d*$/.test(value)) return;

    if (field === "area_marla") {
      if (!/^\d*\.?\d*$/.test(value)) return;
      if (Number(value) >= 20) value = "19.9999";
    }

    if (field === "marabbaFoot") {
      if (!/^\d*$/.test(value)) return;
      if (Number(value) >= 272) value = "271";
    }

    setSoilAreas((prev) =>
      prev.map((row) =>
        row.soil_id === soilId ? { ...row, [field]: value } : row
      )
    );
  };

  const handleMutationMultiSelect = (options: any) => {
    const selected = options ?? [];
    setSelectedMutations((prev) => {
      return selected.map((opt: any) => {
        const old = prev.find((x) => x.mut_type === opt.value);
        return {
          mut_type: opt.value,
          mut_type_e: opt.label,
          mut_no: old?.mut_no ?? "",
        };
      });
    });
  };

  const updateMutationNo = (mutType: string, value: string) => {
    setSelectedMutations((prev) =>
      prev.map((m) =>
        m.mut_type === mutType ? { ...m, mut_no: value } : m
      )
    );
  };

  const fetchOwnerGridData = async () => {
    if (!selectedVillage) return;

    try {
      setIsOwnerLoading(true);

      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId || null,
      };

      const res = await axiosPrivate.post(
        "/api/khewatModification/getOwners",
        await e(payload)
      );

      if (res?.status === 200) {
        const data = JSON.parse(await d(res.data));

        const mapped: OwnerData[] = (data || []).map((o: any) => ({
          ownerId: o.id,
          ownerName: o.ownerName,
          relation: o.relation,
          parentage: o.parentage,
          casteName:
            caste.find(c => String(c.casteid) === String(o.casteId))?.castename || "-",
          address: o.address,

          areaKanal: o.areaKanal ?? 0,
          areaMarla: o.areaMarla ?? 0,
          marabbaFoot: o.marabbaFoot ?? 0,

          landType:
            landTypeOptions.find(opt => Number(opt.value) === o.landType)?.label || "-",

          landSubType:
            landSubTypeOptions.find(opt => Number(opt.value) === o.landSubType)?.label || "-",

          khewatNo:
            khewatDropdown.find(k =>
              String(k.khewatid ?? k.khewatID) === String(o.khewatId)
            )?.khewatno ?? "-",
        }));

        setOwnerGridData(mapped);
      }
    } catch (err) {
      console.error("Failed to fetch owner grid:", err);
    } finally {
      setIsOwnerLoading(false);
    }
  };

  const fetchCultivatorGridData = async () => {
    if (!selectedVillage) return;

    try {
      setIsCultivatorLoading(true);

      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId || null,
        khataId: selectedKhataId || null,
      };

      const res = await axiosPrivate.post(
        "/api/khewatModification/getCultivators",
        await e(payload)
      );

      if (res?.status === 200) {
        const data = JSON.parse(await d(res.data));

        const mapped: CultivatorData[] = (data || []).map((c: any) => ({
          cultivatorId: c.id,
          cultivatorName: c.name,
          relation: c.relation,
          parentage: c.parentage,
          casteName:
            caste.find(x => String(x.casteid) === String(c.casteId))?.castename || "-",
          address: c.address,
          share: c.share || "-",

          areaKanal: c.areaKanal ?? 0,
          areaMarla: c.areaMarla ?? 0,
          marabbaFoot: c.marabbaFoot ?? 0,

          landType:
            landTypeOptions.find(opt => Number(opt.value) === c.landType)?.label || "-",

          landSubType:
            landSubTypeOptions.find(opt => Number(opt.value) === c.landSubType)?.label || "-",

          khewatNo:
            khewatDropdown.find(k =>
              String(k.khewatid ?? k.khewatID) === String(c.khewatId)
            )?.khewatno ?? "-",

          khataNo:
            khataDropdown.find(k =>
              String(k.khataid ?? k.khataId) === String(c.khataId)
            )?.khatano ?? "-",
        }));

        setCultivatorGridData(mapped);
      }
    } catch (err) {
      console.error("Failed to fetch cultivator grid:", err);
    } finally {
      setIsCultivatorLoading(false);
    }
  };

  useEffect(() => {
    if (parentTab === "VIEW" && activeTab === "CULTIVATOR") {
      fetchCultivatorGridData();
    }
  }, [parentTab, activeTab, selectedVillage, selectedKhewatId, selectedKhataId]);

  useEffect(() => {
    if (
      parentTab === "VIEW" &&
      activeTab === "OWNER" &&
      selectedVillage &&
      caste.length > 0 &&
      khewatDropdown.length > 0 &&
      landTypeOptions.length > 0 &&
      landSubTypeOptions.length > 0
    ) {
      fetchOwnerGridData();
    }
  }, [caste, khewatDropdown, landTypeOptions, landSubTypeOptions]);


  const fetchLandGridData = async () => {
    if (!selectedVillage) return;

    try {
      setIsLandLoading(true);

      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId || null,
        khataId: selectedKhataId || null,
        khasraId: selectedKhasraId || null,
      };

      const res = await axiosPrivate.post(
        "/api/khewatModification/getLandTypes",
        await e(payload)
      );

      if (res?.status === 200) {
        const data = JSON.parse(await d(res.data));

        const mapped: LandData[] = (data || []).map((l: any) => ({
          khasraNo:
            khasraDropdown.find(k => String(k.khasraid) === String(l.khasraId))?.khasrano || "-",

          khewatNo:
            khewatDropdown.find(k =>
              String(k.khewatid ?? k.khewatID) === String(l.khewatId)
            )?.khewatno || "-",

          khataNo:
            khataDropdown.find(k =>
              String(k.khataid ?? k.khataId) === String(l.khataId)
            )?.khatano || "-",

          soilType:
            l.soilDetails
              ?.map((s: any) => {
                const found = soilTypeList.find(
                  (x: any) => String(x.soilId) === String(s.soil_id)
                );
                return found?.soilNameE || s.soil_id;
              })
              .join(", ") || "-",

          areaKanal:
            l.soilDetails?.reduce((sum: number, s: any) => sum + (s.area_kanal || 0), 0) || 0,

          areaMarla:
            l.soilDetails?.reduce((sum: number, s: any) => sum + (s.area_marla || 0), 0) || 0,

          marabbaFoot:
            l.soilDetails?.reduce((sum: number, s: any) => sum + (s.marabbaFoot || 0), 0) || 0,

          mutationType:
            l.mutationDetails
              ?.map((m: any) => {
                const found = mutationTypeList.find(
                  (x: any) => String(x.mut_id) === String(m.mut_type)
                );
                return found?.mut_type_e || m.mut_type;
              })
              .join(", ") || "-",

          mutationNo:
            l.mutationDetails?.map((m: any) => m.mut_no).join(", ") || "-",
        }));

        setLandGridData(mapped);
      }
    } catch (err) {
      console.error("Failed to fetch land grid:", err);
    } finally {
      setIsLandLoading(false);
    }
  };

  useEffect(() => {
    if (parentTab === "VIEW" && activeTab === "LAND") {
      fetchLandGridData();
    }
  }, [parentTab, activeTab, selectedVillage, selectedKhewatId, selectedKhataId, selectedKhasraId]);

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

          <Card className="mt-4 rounded-xl shadow-sm border">
            <CardContent className="flex gap-3 p-4">
              <Button
                className="px-6"
                variant={parentTab === "VIEW" ? "default" : "outline"}
                onClick={() => setParentTab("VIEW")}
              >
                VIEW RECORDS
              </Button>

              <Button
                className="px-6"
                variant={parentTab === "MODIFY" ? "default" : "outline"}
                onClick={() => setParentTab("MODIFY")}
              >
                CREATE/MODIFY RECORDS
              </Button>
            </CardContent>
          </Card>

          <div className="mt-6">

            {parentTab === "VIEW" && (
              <Card className="mt-4 rounded-xl shadow-sm border">
                <CardHeader>
                  <CardTitle className="text-base font-semibold">
                    View Records
                  </CardTitle>
                </CardHeader>

                <CardContent>
                  {/* Child Tabs */}
                  <div className="flex gap-3 mb-4 border-b pb-3">
                    <Button
                      variant={activeTab === "OWNER" ? "default" : "outline"}
                      onClick={() => setActiveTab("OWNER")}
                    >
                      OWNER
                    </Button>

                    <Button
                      variant={activeTab === "CULTIVATOR" ? "default" : "outline"}
                      onClick={() => setActiveTab("CULTIVATOR")}
                    >
                      CULTIVATOR
                    </Button>

                    <Button
                      variant={activeTab === "LAND" ? "default" : "outline"}
                      onClick={() => setActiveTab("LAND")}
                    >
                      LAND
                    </Button>
                  </div>

                  {/* Content */}
                  <div className="pt-2">
                    {activeTab === "OWNER" &&  (
                      <DataTable
                        columns={getOwnerColumns()}
                        data={ownerGridData}
                        pageCount={ownerPageCount}
                        totalRows={ownerTotalRows}
                        state={{
                          sorting: ownerSorting,
                          columnFilters: ownerFilters,
                          globalFilter: ownerGlobalFilter,
                        }}
                        isPaginated={true}
                        isLoading={isOwnerLoading}
                        onSortingChange={setOwnerSorting}
                        onColumnFiltersChange={setOwnerFilters}
                        onGlobalFilterChange={setOwnerGlobalFilter}
                        manualPagination={true}
                        manualSorting={false}
                        manualFiltering={false}
                        pageIndex={ownerPageIndex}
                        pageSize={ownerPageSize}
                        onPaginationChange={({ pageIndex, pageSize }) => {
                          setOwnerPageIndex(pageIndex);
                          setOwnerPageSize(pageSize);
                          fetchOwnerGridData();
                        }}
                      />
                    )}
                    {activeTab === "CULTIVATOR" && (
                      <DataTable
                        columns={getCultivatorColumns()}
                        data={cultivatorGridData}
                        pageCount={ownerPageCount} 
                        totalRows={ownerTotalRows}
                        state={{
                          sorting: ownerSorting,
                          columnFilters: ownerFilters,
                          globalFilter: ownerGlobalFilter,
                        }}
                        isPaginated={true}
                        isLoading={isCultivatorLoading}
                        onSortingChange={setOwnerSorting}
                        onColumnFiltersChange={setOwnerFilters}
                        onGlobalFilterChange={setOwnerGlobalFilter}
                        manualPagination={true}
                        manualSorting={false}
                        manualFiltering={false}
                        pageIndex={ownerPageIndex}
                        pageSize={ownerPageSize}
                        onPaginationChange={({ pageIndex, pageSize }) => {
                          setOwnerPageIndex(pageIndex);
                          setOwnerPageSize(pageSize);
                          fetchCultivatorGridData();
                        }}
                      />
                    )}
                    {activeTab === "LAND" && (
                      <DataTable
                        columns={getLandColumns()}
                        data={landGridData}
                        pageCount={ownerPageCount}
                        totalRows={ownerTotalRows}
                        state={{
                          sorting: ownerSorting,
                          columnFilters: ownerFilters,
                          globalFilter: ownerGlobalFilter,
                        }}
                        isPaginated={true}
                        isLoading={isLandLoading}
                        onSortingChange={setOwnerSorting}
                        onColumnFiltersChange={setOwnerFilters}
                        onGlobalFilterChange={setOwnerGlobalFilter}
                        manualPagination={true}
                        pageIndex={ownerPageIndex}
                        pageSize={ownerPageSize}
                        onPaginationChange={({ pageIndex, pageSize }) => {
                          setOwnerPageIndex(pageIndex);
                          setOwnerPageSize(pageSize);
                          fetchLandGridData();
                        }}
                      />
                    )}
                  </div>
                </CardContent>
              </Card>
            )}
            {parentTab === "MODIFY" && (
              <Card className="mt-4 rounded-xl shadow-sm border">
                <CardHeader>
                  <CardTitle className="text-base font-semibold">
                    Create/Modify Records
                  </CardTitle>
                </CardHeader>

                <CardContent>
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

                          <div className="flex gap-3">
                            {/* Import Khewat */}
                            <div className="flex flex-col w-[250px]">
                              <Label>Import Data from Khewat</Label>
                              <Select
                                value={importCultivatorKhewatId}
                                onValueChange={setImportCultivatorKhewatId}
                              >
                                <SelectTrigger>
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

                            {/* Import Khata */}
                            <div className="flex flex-col w-[250px]">
                              <Label>Import Data from Khata</Label>
                              <Select
                                value={importKhataId}
                                onValueChange={setImportKhataId}
                                disabled={!importCultivatorKhewatId}
                              >
                                <SelectTrigger>
                                  <SelectValue placeholder="Select Khata to import" />
                                </SelectTrigger>
                                <SelectContent>
                                  {importCultivatorKhataList.map((k: any) => (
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

                              <CardContent className="flex flex-wrap gap-3 px-4 pb-4 items-end">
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

                                <div className="flex flex-col w-[80px]">
                                  <Label>Marla</Label>
                                  <Input
                                    type="number"
                                    value={cultivator.area_marla}
                                    onChange={(e) => handleCultivatorChange(index, "area_marla", e.target.value)}
                                  />
                                </div>

                                <div className="flex flex-col w-[90px]">
                                  <Label>Sqft</Label>
                                  <Input
                                    type="number"
                                    value={cultivator.marabba_foot}
                                    onChange={(e) => handleCultivatorChange(index, "marabba_foot", e.target.value)}
                                  />
                                </div>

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

                                <div className="flex flex-col min-w-[160px]">
                                  <Label>Land Type</Label>
                                  <ReactSelect
                                    options={landTypeOptions}
                                    value={cultivator.land_type}
                                    onChange={(selected) =>{
                                      handleCultivatorChange(index, "land_type", selected);
                                      validateCultivatorFieldLive(index, "land_type", selected);
                                    }}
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
                                      onChange={(selected) =>{
                                        handleCultivatorChange(index, "land_subtype", selected);
                                        validateCultivatorFieldLive(index, "land_subtype", selected);
                                      }}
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
                        <AccordionTrigger
                          className="text-base font-semibold"
                          disabled={!isLandEnabled}
                        >
                          Soil Details
                        </AccordionTrigger>

                        <AccordionContent>
                          <div className="flex flex-col space-y-1.5">
                            <Label>Existing Khasra Soil and Mutation Type</Label>
                            <textarea
                              value={existingKhasraText}
                              readOnly
                              placeholder="Khasra quantum will appear here..."
                              className="w-full min-h-[80px] max-h-[300px] overflow-y-auto resize-none rounded-md border border-input bg-muted px-3 py-2 text-sm"
                            />
                          </div>

                          <Card className="shadow-sm border border-gray-200 mt-3">
                            <CardContent className="p-4 space-y-6">
                              <div className="space-y-2">
                                <Label className="text-sm font-medium">
                                  Soil Type <span className="text-red-500">*</span>
                                </Label>
                                {soilErrors.length > 0 && (
                                  <div className="text-red-600 text-sm mb-2">
                                    {soilErrors.map((err, i) => (
                                      <p key={i}>{err}</p>
                                    ))}
                                  </div>
                                )}
                                <ReactSelect
                                  isMulti
                                  options={soilTypeList.map((s: any) => ({
                                      value: s.soilId,
                                      label: s.soilNameE,
                                  }))}
                                  value={selectedSoils}
                                  menuPortalTarget={document.body}
                                  onChange={handleSoilMultiSelect}
                                  placeholder="Select soil types"
                                />
                              </div>
                              {selectedSoils.length > 0 && (
                                <div className="space-y-4">
                                  {soilAreas.map((soil, index) => (
                                    <div
                                      key={soil.soil_id}
                                      className="rounded-xl border bg-card p-4 shadow-sm"
                                    >
                                      {/* Header */}
                                      <div className="flex justify-between items-center mb-3 border-b pb-2">
                                        <p className="font-semibold text-sm">
                                          {index + 1}. {soil.soil_name_e}
                                        </p>
                                        <span className="text-xs text-muted-foreground">
                                          Area Entry
                                        </span>
                                      </div>

                                      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">

                                        <Input
                                          placeholder="Kanal"
                                          value={soil.area_kanal}
                                          onChange={(e) =>
                                            updateSoilArea(soil.soil_id, "area_kanal", e.target.value)
                                          }
                                        />
                                        <Input
                                          placeholder="Marla"
                                          value={soil.area_marla}
                                          onChange={(e) =>
                                            updateSoilArea(soil.soil_id, "area_marla", e.target.value)
                                          }
                                        />
                                        <Input
                                          placeholder="Sqft"
                                          value={soil.marabbaFoot}
                                          onChange={(e) =>
                                            updateSoilArea(soil.soil_id, "marabbaFoot", e.target.value)
                                          }
                                        />
                                      </div>
                                    </div>
                                  ))}
                                </div>
                              )}

                              <div className="space-y-2">
                                <Label className="text-sm font-medium">
                                  Mutation Type <span className="text-red-500">*</span>
                                </Label>
                                {mutationErrors.length > 0 && (
                                  <div className="text-red-600 text-sm mb-2">
                                    {mutationErrors.map((err, i) => (
                                      <p key={i}>{err}</p>
                                    ))}
                                  </div>
                                )}
                                <ReactSelect
                                  isMulti
                                  options={mutationTypeList.map((m: any) => ({
                                    value: m.mut_id?.toString(),
                                    label: m.mut_type_e,
                                  }))}
                                  value={selectedMutations.map((m) => ({
                                    value: m.mut_type,
                                    label: m.mut_type_e,
                                  }))}
                                  onChange={handleMutationMultiSelect}
                                  placeholder="Select mutation types"
                                  menuPortalTarget={document.body}
                                />
                              </div>

                              {selectedMutations.length > 0 && (
                                <div className="space-y-4">
                                  {selectedMutations.map((mut, index) => (
                                    <div
                                      key={mut.mut_type}
                                      className="rounded-xl border bg-card p-4 shadow-sm"
                                    >
                                      {/* Header */}
                                      <div className="flex justify-between items-center mb-3 border-b pb-2">
                                        <p className="font-semibold text-sm">
                                          {index + 1}. {mut.mut_type_e}
                                        </p>
                                        <span className="text-xs text-muted-foreground">
                                          Mutation Entry
                                        </span>
                                      </div>
                                      <Input
                                        placeholder="Enter Mutation Number"
                                        value={mut.mut_no}
                                        onChange={(e) =>
                                          updateMutationNo(mut.mut_type, e.target.value)
                                        }
                                      />
                                    </div>
                                  ))}
                                </div>
                              )}
                            </CardContent>
                          </Card>
                        </AccordionContent>
                      </AccordionItem>
                  </Accordion>
            
                  <div className="flex justify-center gap-4 mt-6">
                    <Button type="button" variant="outline" onClick={handleCancel}> Cancel </Button>
                    <Button type="button" onClick={handleSave}> Save </Button>
                  </div>
                </CardContent>
              </Card>
            )}
          </div>
        </Main>
      </section>
    </>
  );
};

export default KhewatModification;
