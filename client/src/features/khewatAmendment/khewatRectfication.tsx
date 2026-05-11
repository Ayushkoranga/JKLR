/* eslint-disable @typescript-eslint/no-explicit-any */
import { useEffect, useState } from "react";
import DocumentTitle from "@/components/DocumentTitle";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Main } from "@/components/layout/main";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { IconPlus } from "@tabler/icons-react";
import ReactSelect from "react-select";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";

import {
  Select,
  SelectTrigger,
  SelectValue,
  SelectContent,
  SelectItem,
} from "@/components/ui/select";

import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import { type KhewatRectificationRow, type KhataRectificationRow, type KhasraRectificationRow, getKhewatRectificationColumns, getKhataRectificationColumns, getKhasraRectificationColumns } from "./khewat-rectification-columns";

import { DataTable } from "../jamabandi/data-table";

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

type Village = {
  villId: number;
  villNameE: string;
  villNameU: string;
};

type SoilOption = {
  value: string;
  label: string;
};

type MapKhasraOption = {
  value: string;
  label: string;
};

const KhewatRectification = () => {
  const [districts, setDistricts] = useState<District[]>([]);
  const [selectedDistrict, setSelectedDistrict] = useState<string>("");

  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [selectedTehsil, setSelectedTehsil] = useState<string>("");

  const [villages, setVillages] = useState<Village[]>([]);
  const [selectedVillage, setSelectedVillage] = useState<string>("");

  const [showAddKhewatCard, setShowAddKhewatCard] = useState(false);

  const [khewatNo, setKhewatNo] = useState("");
  const [oldKhewatNo, setOldKhewatNo] = useState("");
  const [ownerName, setOwnerName] = useState("");
  const [isSaving, setIsSaving] = useState(false);
  //const [khewatPeriod, setKhewatPeriod] = useState("");
  const [khewatRemark, setKhewatRemark] = useState("");
  const [tarafPattiNm, setTarafPattiNm] = useState("");

  const [khewatList, setKhewatList] = useState<KhewatRectificationRow[]>([]);
  const [isTableLoading, setIsTableLoading] = useState(false);

  const [activeTab, setActiveTab] = useState<"ADD KHEWAT" | "ADD KHATA" | "ADD KHASRA">("ADD KHEWAT");


  const [khewatDropdown, setKhewatDropdown] = useState<any[]>([]);
  const [selectedKhewatId, setSelectedKhewatId] = useState<string>("");
  const [khataDropdown, setKhataDropdown] = useState<any[]>([]);
  const [selectedKhataId, setSelectedKhataId] = useState<string>("");

  // Khata Table State
  const [khataList, setKhataList] = useState<KhataRectificationRow[]>([]);
  const [isKhataTableLoading, setIsKhataTableLoading] = useState(false);

  const [khataTotalRows, setKhataTotalRows] = useState(0);
  const [khataPageCount, setKhataPageCount] = useState(0);

  const [khataSorting, setKhataSorting] = useState<SortingState>([]);
  const [khataFilters, setKhataFilters] = useState<ColumnFiltersState>([]);
  const [khataGlobalFilter, setKhataGlobalFilter] = useState("");
  const [khataPageIndex, setKhataPageIndex] = useState(0);
  const [khataPageSize, setKhataPageSize] = useState(10);

  // Khasra Table State
  const [khasraList, setKhasraList] = useState<KhasraRectificationRow[]>([]);
  const [isKhasraTableLoading, setIsKhasraTableLoading] = useState(false);

  const [khasraTotalRows, setKhasraTotalRows] = useState(0);
  const [khasraPageCount, setKhasraPageCount] = useState(0);

  const [khasraSorting, setKhasraSorting] = useState<SortingState>([]);
  const [khasraFilters, setKhasraFilters] = useState<ColumnFiltersState>([]);
  const [khasraGlobalFilter, setKhasraGlobalFilter] = useState("");
  const [khasraPageIndex, setKhasraPageIndex] = useState(0);
  const [khasraPageSize, setKhasraPageSize] = useState(10);


  // datatable controls

  const [totalRows, setTotalRows] = useState(0);
  const [pageCount, setPageCount] = useState(0);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [filters, setFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);

  // Khata Form States
  const [showAddKhataCard, setShowAddKhataCard] = useState(false);
  const [khataNo, setKhataNo] = useState("");
  const [oldKhataNo, setOldKhataNo] = useState("");
  const [khataRemarks, setKhataRemarks] = useState("");
  const [kastStr, setKastStr] = useState("");
  const [lagganMall, setLagganMall] = useState("");
  const [lagganSiva, setLagganSiva] = useState("");
  //const [khewatPeriodKhata, setKhewatPeriodKhata] = useState("");  // Optional
  const [isSavingKhata, setIsSavingKhata] = useState(false);

  // Khasra Form States
  const [showAddKhasraCard, setShowAddKhasraCard] = useState(false);
  const [khasraNo, setKhasraNo] = useState("");
  //const [khasraRemark, setKhasraRemark] = useState("");
  const [isSavingKhasra, setIsSavingKhasra] = useState(false);

  // soil type 
  const [soilTypeList, setSoilTypeList] = useState<any[]>([]);
  const [selectedSoils, setSelectedSoils] = useState<SoilOption[]>([]);

  // this will be sent to backend (soil_id, area_kanal, area_marla)
  const [khasraSoilAreas, setKhasraSoilAreas] = useState<
    { soil_id: string; soil_name_e: string; area_kanal: string; area_marla: string; marabbaFoot: string }[]
  >([]);

  const [mutTypeList, setMutTypeList] = useState<any[]>([]);
  const [selectedMutations, setSelectedMutations] = useState<
    { mut_type: string; mut_type_e: string; mut_no: string }[]
  >([]);

  // Map Khata states
  const [showMapKhataCard, setShowMapKhataCard] = useState(false);
  const [mapKhasraSelected, setMapKhasraSelected] = useState<MapKhasraOption[]>([]);
  const [mapKhasraOptions, setMapKhasraOptions] = useState<MapKhasraOption[]>([]);
  const [isMapKhasraLoading, setIsMapKhasraLoading] = useState(false);
  const [isMappingSaving, setIsMappingSaving] = useState(false);

  // Map Khata -> Khewat states (NEW)
  const [showMapKhewatCard, setShowMapKhewatCard] = useState(false);
  const [mapKhataSelected, setMapKhataSelected] = useState<any[]>([]);
  const [mapKhataOptions, setMapKhataOptions] = useState<any[]>([]);
  const [isMapKhataLoading, setIsMapKhataLoading] = useState(false);
  const [isKhataMappingSaving, setIsKhataMappingSaving] = useState(false);

  const [villageStatus, setVillageStatus] = useState("");

  useEffect(() => {
    setShowAddKhewatCard(false);
  }, [selectedVillage]);

  useEffect(() => {
    resetLocationFilters();
  }, [activeTab]);

  const resetLocationFilters = () => {
    // setSelectedDistrict("");
    // setSelectedTehsil("");
    // setSelectedVillage("");

    // setTehsils([]);
    // setVillages([]);

    // reset table state
    setSorting([]);
    setFilters([]);
    setGlobalFilter("");
    setPageIndex(0);

    // reset table data
    setKhewatList([]);
    setTotalRows(0);
    setPageCount(0);

    // reset dependent dropdowns
    setSelectedKhewatId("");
    setKhewatDropdown([]);
    setSelectedKhataId("");
    setKhataDropdown([]);

    // close add form
    setShowAddKhewatCard(false);

    // reset khata table state
    setKhataList([]);
    setKhataTotalRows(0);
    setKhataPageCount(0);
    setKhataSorting([]);
    setKhataFilters([]);
    setKhataGlobalFilter("");
    setKhataPageIndex(0);
    setKhataPageSize(10);

    // reset khasra table state
    setKhasraList([]);
    setKhasraTotalRows(0);
    setKhasraPageCount(0);
    setKhasraSorting([]);
    setKhasraFilters([]);
    setKhasraGlobalFilter("");
    setKhasraPageIndex(0);
    setKhasraPageSize(10);

    // close add forms
    setShowAddKhataCard(false);
    setShowAddKhasraCard(false);
  };

  const actionButtonConfig = {
    "ADD KHEWAT": {
      label: "Add Khewat",
      onClick: () => setShowAddKhewatCard((prev) => !prev),
      disabled: !selectedVillage,
    },
    "ADD KHATA": {
      label: "Add Khata",
      onClick: () => setShowAddKhataCard((prev) => !prev),
      disabled: !selectedVillage || !selectedKhewatId,
    },
    "ADD KHASRA": {
      label: "Add Khasra",
      //onClick: () => setShowAddKhasraCard((prev) => !prev),
      onClick: () => {
        setShowAddKhasraCard((prev) => {
          const next = !prev;
          if (next) {
            setShowMapKhataCard(false);
          }
          return next;
        });
      },
      disabled: !selectedVillage || !selectedKhewatId || !selectedKhataId,
    },
  } as const;

  // ------------------ API CALLS ------------------

  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        const districtId = result.districtId?.toString() || "";
        const tehsilId = result.tehsilId?.toString() || "";
        // const villId = result.villageId?.toString() || "";

        // VillageID from assigned villages table - SKY - 01/02/2026
        const assignedVillageIds = result.assignedVillages.map((v: any) => v.villageId?.toString());

        const villageId = assignedVillageIds[0];
        setSelectedDistrict(districtId);
        setSelectedTehsil(tehsilId);
        setSelectedVillage(villageId);

        const villResponse = await axiosPrivate.post(
          "/api/v1/is-village-locked",
          await e({ villageId })
        );

        const status = JSON.parse(await d(villResponse.data)).status;

        // console.log("response ",JSON.parse(await d(response.data)))
        setVillageStatus(status)

      }
    } catch (error) {
      console.error("Failed to fetch User:", error);
    }
  };

  const fetchMutationTypes = async () => {
    try {
      const res = await axiosPrivate.post("/api/v1/get-mutation-type");
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setMutTypeList(result || []);
      }
    } catch (err) {
      console.error("Failed to fetch mutation types", err);
    }
  };

  const fetchKhewatByVillage = async (villageId: string, pIndex = pageIndex, pSize = pageSize) => {
    try {
      setIsTableLoading(true);
      const param = {
        villageId: Number(villageId),
        pageIndex: pIndex,
        pageSize: pSize,
      };

      const response = await axiosPrivate.post(
        "/api/analytics/get-khewat-by-village",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhewatList(result.data || []);
        setTotalRows(result.totalRows || 0);
        setPageCount(Math.ceil((result.totalRows || 0) / pSize));
      }
    } catch (err) {
      console.error(err);
      setKhewatList([]);
      setTotalRows(0);
      setPageCount(0);
    } finally {
      setIsTableLoading(false);
    }
  };

  const fetchKhataListByKhewat = async (
    khewatId: string,
    pIndex = khataPageIndex,
    pSize = khataPageSize
  ) => {
    try {
      setIsKhataTableLoading(true);
      const param = {
        villageId: Number(selectedVillage),
        khewatId: khewatId,
        pageIndex: pIndex,
        pageSize: pSize,
      };

      const response = await axiosPrivate.post(
        "/api/analytics/get-khata-by-khewat",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhataList(result.data || []);
        setKhataTotalRows(result.totalRows || 0);
        setKhataPageCount(Math.ceil((result.totalRows || 0) / pSize));
      }
    } catch (err) {
      console.error("Failed to fetch khata list:", err);
      setKhataList([]);
      setKhataTotalRows(0);
      setKhataPageCount(0);
    } finally {
      setIsKhataTableLoading(false);
    }
  };

  const fetchKhasraListByKhata = async (
    khataId: string,
    pIndex = khasraPageIndex,
    pSize = khasraPageSize
  ) => {
    try {
      setIsKhasraTableLoading(true);

      // Fetch ALL rows from backend (NO pagination here)
      const param = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: khataId,
        pageIndex: 0,
        pageSize: 100000,
      };

      const response = await axiosPrivate.post(
        "/api/analytics/get-khasra-by-khata",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));

        const raw = result.data || [];

        // group full raw list
        const grouped = groupByKhasraWithSoilAndMutation(raw);

        // now do pagination after grouping
        const start = pIndex * pSize;
        const end = start + pSize;
        const paginatedGrouped = grouped.slice(start, end);

        setKhasraList(paginatedGrouped);
        setKhasraTotalRows(grouped.length);
        setKhasraPageCount(Math.ceil(grouped.length / pSize));
      }
    } catch (err) {
      console.error("Failed to fetch khasra list:", err);
      setKhasraList([]);
      setKhasraTotalRows(0);
      setKhasraPageCount(0);
    } finally {
      setIsKhasraTableLoading(false);
    }
  };

  const fetchDistricts = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-districts");
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setDistricts(result);
      }
    } catch (error) {
      console.error("Failed to fetch districts:", error);
    }
  };

  const fetchTehsils = async (districtId: string) => {
    try {
      const param = { district: districtId };
      const response = await axiosPrivate.post(
        "/api/v1/get-tehsil-by-district",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setTehsils(result);
      }
    } catch (error) {
      console.error("Failed to fetch tehsils:", error);
    }
  };

  const fetchVillages = async (tehsilId: string) => {
    try {
      const param = { tehsil: tehsilId };
      const response = await axiosPrivate.post(
        "/api/v1/get-village-by-tehsil",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setVillages(result);
      }
    } catch (error) {
      console.error("Failed to fetch villages:", error);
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

  useEffect(() => {
    fetchLoggedInUser();
  }, []);

  useEffect(() => {
    if (activeTab === "ADD KHASRA" && showAddKhasraCard) {
      fetchSoilTypes();
      fetchMutationTypes();
    }
  }, [activeTab, showAddKhasraCard]);

  const handleSoilMultiSelect = (options: any) => {
    const selected = options ?? [];
    setSelectedSoils(selected);

    setKhasraSoilAreas((prev) => {
      const updated = [...prev];

      // add newly selected soils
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

      // remove unselected soils
      return updated.filter((x) => selected.some((s: any) => s.value === x.soil_id));
    });
  };

  const updateSoilArea = (
    soilId: string,
    field: "area_kanal" | "area_marla" | "marabbaFoot",
    value: string
  ) => {

    if (field === "area_kanal") {
      if (!/^\d*$/.test(value)) return;
    }

    if (field === "area_marla") {
      if (!/^\d*\.?\d*$/.test(value)) return;
      if (value.includes(".")) {
        const [, dec] = value.split(".");
        if (dec.length > 4) return;
      }

      const n = Number(value);
      if (n >= 20) value = "19.9999";
    }

    if (field === "marabbaFoot") {
      if (!/^\d*$/.test(value)) return;
      if (Number(value) >= 272) value = "271";
    }

    setKhasraSoilAreas((prev) =>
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
      prev.map((m) => (m.mut_type === mutType ? { ...m, mut_no: value } : m))
    );
  };

  // Khewat API
  const fetchKhewatDropdownByVillage = async (villageId: string) => {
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
        setKhewatDropdown(result || []);
      }
    } catch (error) {
      console.error("Failed to fetch Khewat dropdown:", error);
      setKhewatDropdown([]);
    }
  };

  // Khata API
  const fetchKhataByKhewat = async (khewatId: string) => {
    try {
      const param = {
        villageId: selectedVillage,
        khewatId: khewatId,
      };

      const response = await axiosPrivate.post(
        "/api/v1/get-khata-by-khewat",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        setKhataDropdown(result || []);
      }
    } catch (error) {
      console.error("Failed to fetch Khata dropdown:", error);
      setKhataDropdown([]);
    }
  };

  // ------------------ EFFECTS ------------------

  useEffect(() => {
    fetchDistricts();
    fetchTehsils(selectedDistrict);
    fetchVillages(selectedTehsil);
    //fetchKhewatByVillage(selectedVillage)
  }, [selectedDistrict, selectedTehsil]);

  useEffect(() => {
    if (activeTab == "ADD KHEWAT")
      fetchKhewatByVillage(selectedVillage)

    fetchKhewatDropdownByVillage(selectedVillage)
  }, [activeTab, selectedVillage]);

  function normalizeArea(kanal: number, marla: number) {
    if (marla >= 20) {
      kanal = kanal + Math.floor(marla / 20);
      marla = Math.round((marla % 20) * 1e6) / 1e6;
    }
    return { kanal, marla };
  }

  function groupByKhasraWithSoilAndMutation(data: any[]) {
    const khasraRows: any[] = [];

    data.forEach((row) => {
      let kanal = parseFloat(row.areaKanal) || 0;
      let marla = parseFloat(row.areaMarla) || 0;
      ({ kanal, marla } = normalizeArea(kanal, marla));

      const existing = khasraRows.find((r) => r.khasraId === row.khasraId);

      // prepare soil item
      const soilItem =
        row.qism_zameen || row.areaKanal || row.areaMarla
          ? {
            qism_zameen: row.qism_zameen || "-",
            area_kanal: kanal,
            area_marla: marla,
          }
          : null;

      // prepare mutation item
      const mutationItem =
        row.mutTypeName || row.mutNo
          ? {
            mut_type_e: row.mutTypeName || row.mutType || "-",
            mut_no: row.mutNo || "-",
          }
          : null;

      if (existing) {
        // add soil (avoid duplicates)
        if (soilItem) {
          const alreadySoil = existing.soil_details.some(
            (s: any) =>
              s.qism_zameen === soilItem.qism_zameen &&
              s.area_kanal === soilItem.area_kanal &&
              s.area_marla === soilItem.area_marla
          );

          if (!alreadySoil) {
            existing.soil_details.push(soilItem);

            existing.totalKanal += kanal;
            existing.totalMarla += marla;

            const normalized = normalizeArea(existing.totalKanal, existing.totalMarla);
            existing.totalKanal = normalized.kanal;
            existing.totalMarla = normalized.marla;
          }
        }

        // add mutation (avoid duplicates)
        if (mutationItem) {
          const alreadyMut = existing.mutation_details.some(
            (m: any) =>
              m.mut_type_e === mutationItem.mut_type_e &&
              m.mut_no === mutationItem.mut_no
          );

          if (!alreadyMut) {
            existing.mutation_details.push(mutationItem);
          }
        }
      } else {
        khasraRows.push({
          khasraId: row.khasraId,
          khasraNo: row.khasraNo,
          khetName: row.khetName ?? null,

          soil_details: soilItem ? [soilItem] : [],
          mutation_details: mutationItem ? [mutationItem] : [],

          totalKanal: soilItem ? kanal : 0,
          totalMarla: soilItem ? marla : 0,
        });
      }
    });
    return khasraRows;
  }


  const handleSaveKhewat = async () => {
    if (!selectedVillage) {
      alert("Please select Village first.");
      return;
    }

    if (!khewatNo.trim()) {
      alert("Please enter Khewat Number.");
      return;
    }

    if (!ownerName.trim()) {
      alert("Please enter Owner Name.");
      return;
    }

    try {
      setIsSaving(true);

      const payload = {
        khewatNo: khewatNo.trim(),
        ownerStr: ownerName.trim(),
        villageId: Number(selectedVillage),
        oldKhewatNo: oldKhewatNo.trim(),
        tarafPattiNm: tarafPattiNm.trim(),
        khewatRemark: khewatRemark.trim(),
      };

      console.log("Saving Khewat with payload:", payload);

      const res = await axiosPrivate.post(
        "/api/analytics/create-khewat",
        await e(payload)
      );

      // decrypt response
      const result = JSON.parse(await d(res.data));
      console.log("Create Khewat Response:", result);

      if (result?.statusCode === "1") {
        alert(result?.message || "Khewat added successfully!");
        await fetchKhewatByVillage(selectedVillage);

        // Reset form
        setKhewatNo("");
        setOwnerName("");
        setOldKhewatNo("");
        //setKhewatPeriod("");
        setKhewatRemark("");
        setTarafPattiNm("");
        setShowAddKhewatCard(false);
      } else {
        alert(result?.message || "Failed to save Khewat.");
      }
    } catch (err: any) {
      console.error("Save Khewat failed:", err);

      // If backend returns error in response
      const msg =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to save Khewat. Please try again.";

      alert(msg);
    } finally {
      setIsSaving(false);
    }
  };

  const handleSaveKhata = async () => {
    if (!selectedVillage || !selectedKhewatId) {
      alert("Please select Village and Khewat.");
      return;
    }

    if (!khataNo.trim()) {
      alert("Please enter Khata Number.");
      return;
    }

    if (!kastStr.trim()) {
      alert("Please enter Cultivator name (Kast Str).");
      return;
    }

    try {
      setIsSavingKhata(true);

      const payload = {
        khewatId: selectedKhewatId,
        villageId: Number(selectedVillage),
        khataNo: khataNo.trim(),
        khataRemarks: khataRemarks.trim() || null,
        kastStr: kastStr.trim(),
        oldKhataNo: oldKhataNo.trim(),
        lagganMall: lagganMall ? Number(lagganMall) : null,
        lagganSiva: lagganSiva ? Number(lagganSiva) : null
      };

      const res = await axiosPrivate.post(
        "/api/analytics/create-khata",
        await e(payload)
      );

      const result = JSON.parse(await d(res.data));
      console.log("Create Khata Response:", result);

      if (result?.statusCode === "1") {
        alert(result?.message || "Khata added successfully!");
        await fetchKhataListByKhewat(selectedKhewatId, khataPageIndex, khataPageSize);

        setKhataNo("");
        setKhataRemarks("");
        setKastStr("");
        setOldKhataNo("");
        setLagganMall("");
        setLagganSiva("");
        //setKhewatPeriodKhata("");
        setShowAddKhataCard(false);
      } else {
        alert(result?.message || "Failed to save Khata.");
      }
    } catch (err: any) {
      console.error("Save Khata failed:", err);

      const msg =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to save Khata. Please try again.";

      alert(msg);
    } finally {
      setIsSavingKhata(false);
    }
  };

  const handleSaveKhasra = async () => {
    if (!selectedVillage || !selectedKhewatId || !selectedKhataId) {
      alert("Please select Village, Khewat, and Khata first.");
      return;
    }

    if (!khasraNo.trim()) {
      alert("Khasra Number is required.");
      return;
    }

    if (selectedSoils.length === 0) {
      alert("Please select Soil Type.");
      return;
    }

    const validSoils = khasraSoilAreas.filter((s) =>
      Number(s.area_kanal) > 0 ||
      Number(s.area_marla) > 0 ||
      Number(s.marabbaFoot) > 0
    );

    if (validSoils.length === 0) {
      alert("Please enter Kanal/Marla/Marabba for selected soil types.");
      return;
    }

    try {
      setIsSavingKhasra(true);
      const payload = {
        khataId: selectedKhataId,
        khewatId: selectedKhewatId,
        villageId: Number(selectedVillage),
        khasraNo: khasraNo.trim(),
        selectedSoilType: khasraSoilAreas
          .filter((s) => s.soil_id)
          .filter(
            (s) =>
              Number(s.area_kanal) > 0 ||
              Number(s.area_marla) > 0 ||
              Number(s.marabbaFoot) > 0
          )
          .map((s) => ({
            soil_id: s.soil_id,
            area_kanal: Number(s.area_kanal || 0),
            area_marla: Number(s.area_marla || 0),
            marabbaFoot: Number(s.marabbaFoot || 0),
          })),

        selectedMutationType: selectedMutations.map((m) => ({
          mut_type: m.mut_type,
          mut_no: m.mut_no,
        })),
      };

      const res = await axiosPrivate.post(
        "/api/analytics/create-khasra",
        await e(payload)
      );

      const result = JSON.parse(await d(res.data));
      console.log("Create Khasra Response:", result);

      if (result?.statusCode === "1") {
        alert(result?.message || "Khasra added successfully!");
        await fetchKhasraListByKhata(selectedKhataId, khasraPageIndex, khasraPageSize);

        setKhasraNo("");
        setSelectedSoils([]);
        setKhasraSoilAreas([]);
        setSelectedMutations([]);
        setShowAddKhasraCard(false);
      } else {
        alert(result?.message || "Failed to save Khasra.");
      }
    } catch (err: any) {
      console.error("Save Khasra failed:", err);
      const msg =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to save Khasra. Please try again.";
      alert(msg);
    } finally {
      setIsSavingKhasra(false);
    }
  };

  const handleDeleteKhewat = async (khewatId: string, villageId: string | number) => {
    if (!khewatId) {
      alert("Khewat ID missing!");
      return;
    }

    if (!villageId) {
      alert("Village not selected!");
      return;
    }

    const confirmDelete = window.confirm("Are you sure you want to delete this Khewat?");
    if (!confirmDelete) return;

    try {
      const payload = {
        khewatId,
        villageId: Number(villageId),
      };

      const res = await axiosPrivate.post("/api/analytics/delete-khewat", await e(payload));
      const result = JSON.parse(await d(res.data));

      console.log("Delete Khewat Response:", result);

      if (result?.statusCode === "1") {
        alert(result?.message || "Khewat deleted successfully!");

        const nextPageIndex = khewatList.length === 1 && pageIndex > 0 ? pageIndex - 1 : pageIndex;

        setPageIndex(nextPageIndex);
        await fetchKhewatByVillage(String(villageId), nextPageIndex, pageSize);
      } else {
        alert(result?.message || "Failed to delete Khewat.");
      }
    } catch (err) {
      console.error("Delete Khewat failed:", err);
      alert("Failed to delete Khewat. Please try again.");
    }
  };

  const handleDeleteKhata = async (khataId: string) => {
    if (!selectedVillage) {
      alert("Please select Village first.");
      return;
    }

    if (!selectedKhewatId) {
      alert("Khewat ID missing!");
      return;
    }

    if (!khataId) {
      alert("Khata ID missing!");
      return;
    }

    const confirmDelete = window.confirm("Are you sure you want to delete this Khata?");
    if (!confirmDelete) return;

    try {
      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId,
      };

      const res = await axiosPrivate.post("/api/analytics/delete-khata", await e(payload));
      const result = JSON.parse(await d(res.data));

      if (result?.statusCode === "1") {
        alert(result?.message || "Khata deleted successfully!");

        const nextPageIndex =
          khataList.length === 1 && khataPageIndex > 0
            ? khataPageIndex - 1
            : khataPageIndex;

        setKhataPageIndex(nextPageIndex);

        await fetchKhataListByKhewat(selectedKhewatId, nextPageIndex, khataPageSize);

        // reset khasra selection only if deleted khata was selected
        if (selectedKhataId === khataId) {
          setSelectedKhataId("");
          setKhasraList([]);
          setKhasraTotalRows(0);
          setKhasraPageCount(0);
          setKhasraPageIndex(0);
        }
      } else {
        alert(result?.message || "Failed to delete Khata.");
      }
    } catch (err) {
      console.error("Delete Khata failed:", err);
      alert("Failed to delete Khata. Please try again.");
    }
  };


  //khasra deleted 
  const handleDeleteKhasra = async (khasraId: string) => {
    if (!selectedVillage) {
      alert("Please select Village first.");
      return;
    }

    if (!selectedKhewatId) {
      alert("Khewat ID missing!");
      return;
    }

    if (!selectedKhataId) {
      alert("Khata ID missing!");
      return;
    }

    if (!khasraId) {
      alert("Khasra ID missing!");
      return;
    }

    const confirmDelete = window.confirm("Are you sure you want to delete this Khasra?");
    if (!confirmDelete) return;

    try {
      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: selectedKhataId,
        khasraId: khasraId,
      };

      const res = await axiosPrivate.post(
        "/api/analytics/delete-khasra",
        await e(payload)
      );

      const result = JSON.parse(await d(res.data));
      console.log("Delete Khasra Response:", result);

      if (result?.statusCode === "1") {
        alert(result?.message || "Khasra deleted successfully!");
        const nextPageIndex = khasraList.length === 1 && khasraPageIndex > 0
          ? khasraPageIndex - 1
          : khasraPageIndex;

        setKhasraPageIndex(nextPageIndex);
        await fetchKhasraListByKhata(selectedKhataId, nextPageIndex, khasraPageSize);
      } else {
        alert(result?.message || "Failed to delete Khasra.");
      }
    } catch (err) {
      console.error("Delete Khasra failed:", err);
      alert("Failed to delete Khasra. Please try again.");
    }
  };


  // mapping of khata according to khasra and khewat
  const handleMapKhata = () => {
    setShowMapKhataCard((prev) => {
      const next = !prev;
      if (next) {
        setShowAddKhasraCard(false);
      }
      return next;
    });
  };

  const fetchKhasraDropdownForMapping = async () => {
    try {
      setIsMapKhasraLoading(true);

      const param = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
      };

      const response = await axiosPrivate.post(
        "/api/analytics/get-khasra-by-village-and-khewat",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        const raw = result.data || [];

        // Make unique options (khasraId wise)
        const unique = Array.from(new Map(raw.map((x: any) => [x.khasraId, x])).values());

        setMapKhasraOptions(
          unique.map((x: any) => ({
            value: String(x.khasraId),
            label: String(x.khasraNo),
          }))
        );
      }
    } catch (err) {
      console.error("Failed to fetch khasra dropdown for mapping:", err);
      setMapKhasraOptions([]);
    } finally {
      setIsMapKhasraLoading(false);
    }
  };

  useEffect(() => {
    if (
      activeTab === "ADD KHASRA" &&
      showMapKhataCard &&
      selectedVillage &&
      selectedKhewatId &&
      selectedKhataId
    ) {
      fetchKhasraDropdownForMapping();
    }
  }, [activeTab, showMapKhataCard, selectedVillage, selectedKhewatId, selectedKhataId]);

  const handleUpdateMapping = async () => {
    try {
      if (!selectedVillage || !selectedKhewatId || !selectedKhataId) {
        alert("Please select Village, Khewat and Khata first.");
        return;
      }

      if (mapKhasraSelected.length === 0) {
        alert("Please select at least 1 Khasra.");
        return;
      }

      setIsMappingSaving(true);

      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: selectedKhataId,
        khasraIds: mapKhasraSelected.map((x) => x.value),
      };

      const res = await axiosPrivate.post(
        "/api/analytics/map-khasra-to-khata",
        await e(payload)
      );

      const result = JSON.parse(await d(res.data));

      if (result?.statusCode === "1") {
        alert(result?.message || "Mapping Updated Successfully!");

        // close + reset
        setShowMapKhataCard(false);
        setMapKhasraSelected([]);
        setMapKhasraOptions([]);

        // refresh khasra list
        await fetchKhasraListByKhata(selectedKhataId, 0, khasraPageSize);
        setKhasraPageIndex(0);
      } else {
        alert(result?.message || "Failed to update mapping.");
      }
    } catch (err) {
      console.error("Mapping update failed:", err);
      alert("Failed to update mapping. Please try again.");
    } finally {
      setIsMappingSaving(false);
    }
  };

  // mapping of khewat with khata

  const handleMapKhewat = () => {
    setShowMapKhewatCard((prev) => {
      const next = !prev;

      if (next) {
        setShowAddKhataCard(false);
        setMapKhataSelected([]);
        setMapKhataOptions([]);
      }

      return next;
    });
  };

  const fetchKhataDropdownForMapping = async () => {
    try {
      setIsMapKhataLoading(true);

      const payload = {
        villageId: Number(selectedVillage),
      };

      const res = await axiosPrivate.post(
        "/api/analytics/get-khata-by-village-where-khewat-missing",
        await e(payload)
      );

      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        const raw = result.data || [];

        const unique = Array.from(
          new Map(raw.map((x: any) => [x.khataId, x])).values()
        );

        setMapKhataOptions(
          unique.map((x: any) => ({
            value: String(x.khataId),
            label: `${x.khataNo} (${x.khewatId ?? "NO KHEWAT"})`,
          }))
        );
      }
    } catch (err) {
      console.error("Failed to fetch khata dropdown for mapping:", err);
      setMapKhataOptions([]);
    } finally {
      setIsMapKhataLoading(false);
    }
  };

  useEffect(() => {
    if (
      activeTab === "ADD KHATA" &&
      showMapKhewatCard &&
      selectedVillage
    ) {
      fetchKhataDropdownForMapping();
    }
  }, [activeTab, showMapKhewatCard, selectedVillage]);


  const handleUpdateKhataMapping = async () => {
    try {
      if (!selectedVillage || !selectedKhewatId) {
        alert("Please select Village and Khewat first.");
        return;
      }

      if (mapKhataSelected.length === 0) {
        alert("Please select at least 1 Khata.");
        return;
      }

      setIsKhataMappingSaving(true);

      const payload = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataIds: mapKhataSelected.map((x) => x.value),
      };

      const res = await axiosPrivate.post(
        "/api/analytics/map-khata-to-khewat", // <-- confirm endpoint
        await e(payload)
      );

      const result = JSON.parse(await d(res.data));

      if (result?.statusCode === "1") {
        alert(result?.message || "Mapping Updated Successfully!");

        setShowMapKhewatCard(false);
        setMapKhataSelected([]);
        setMapKhataOptions([]);

        // refresh khata list
        await fetchKhataListByKhewat(selectedKhewatId, 0, khataPageSize);
        setKhataPageIndex(0);
      } else {
        alert(result?.message || "Failed to update mapping.");
      }
    } catch (err) {
      console.error("Khata mapping update failed:", err);
      alert("Failed to update mapping. Please try again.");
    } finally {
      setIsKhataMappingSaving(false);
    }
  };

  const allowOnlyDigits = (value: string): string => {
    return value.replace(/[^0-9]/g, "");
  };

  const allowAlphaNumericOnly = (value: string): string => {
    return value.replace(/[^a-zA-Z0-9]/g, "");
  };

  // const allowOnlyAlphabets = (value: string): string => {
  //   return value.replace(/[^a-zA-Z\s]/g, "");
  // };

  const allowAlphaNumericSlashComma = (value: string): string => {
    return value.replace(/[^a-zA-Z0-9\s/,]/g, "");
  };

  const allowAlphaNumericSlash = (value: string): string => {
    return value.replace(/[^a-zA-Z0-9/]/g, "");
  };




  // ------------------ UI ------------------

  return (
    <>
      <DocumentTitle title="Jamabandi Rectification" />
      <section>
        <InnerHeader />

        <Main>
          {/* Page Header */}
          <div className="mb-4">
            <h1 className="text-2xl font-bold tracking-tight">
              Jamabandi Rectification (Khewat / Khata / Khasra)
            </h1>
            <p className="text-muted-foreground">
              Add/Delete Khewat, Khata and Khasra entries to rectify digitized Jamabandi as per physical Jamabandi.
            </p>
          </div>

          <div className="border-b mb-6">
            <div className="flex gap-6">
              {[
                { key: "ADD KHEWAT", label: "Add Khewat" },
                { key: "ADD KHATA", label: "Add Khata" },
                { key: "ADD KHASRA", label: "Add Khasra" },
              ].map((tab) => (
                <button
                  key={tab.key}
                  onClick={() => setActiveTab(tab.key as any)}
                  className={`pb-2 text-sm font-medium border-b-2 transition-colors
                    ${activeTab === tab.key
                      ? "border-primary text-primary"
                      : "border-transparent text-muted-foreground hover:text-foreground"
                    }
                  `}
                >
                  {tab.label}
                </button>
              ))}
            </div>
          </div>

          <Card className="rounded-xl mb-6">
            <CardContent>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">

                {/* District */}
                <div>
                  <label className="text-sm font-medium mb-1 block">District</label>
                  <Select
                    value={selectedDistrict}
                    onValueChange={(value) => {
                      setSelectedDistrict(value);
                      setSelectedTehsil("");
                      setSelectedVillage("");
                      setTehsils([]);
                      setVillages([]);
                      fetchTehsils(value);
                    }}
                    disabled={true}
                  >
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Select District" />
                    </SelectTrigger>
                    <SelectContent>
                      {districts.map((district) => (
                        <SelectItem key={district.distId} value={district.distId.toString()}>
                          {district.distNameE} / {district.distNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Tehsil */}
                <div>
                  <label className="text-sm font-medium mb-1 block">Tehsil</label>
                  <Select
                    value={selectedTehsil}
                    onValueChange={(value) => {
                      setSelectedTehsil(value);
                      setSelectedVillage("");
                      setVillages([]);
                      fetchVillages(value);
                    }}
                    disabled={true}
                  >
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Select Tehsil" />
                    </SelectTrigger>
                    <SelectContent>
                      {tehsils.map((teh) => (
                        <SelectItem key={teh.tehId} value={teh.tehId.toString()}>
                          {teh.tehNameE} / {teh.tehNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Village */}
                <div>
                  <label className="text-sm font-medium mb-1 block">Village</label>
                  <Select
                    value={selectedVillage}
                    onValueChange={(value) => {
                      setSelectedVillage(value);
                      setSorting([]);
                      setFilters([]);
                      setShowMapKhataCard(false);
                      setMapKhasraSelected([]);
                      setMapKhasraOptions([]);
                      setGlobalFilter("");
                      setPageIndex(0);
                      setSelectedKhewatId("");
                      setKhewatDropdown([]);
                      setSelectedKhataId("");
                      setKhataDropdown([]);
                      setKhataList([]);
                      setKhataTotalRows(0);
                      setKhataPageCount(0);
                      setKhataPageIndex(0);
                      // if (activeTab === "ADD KHEWAT") fetchKhewatByVillage(value);
                      // if (activeTab === "ADD KHATA") fetchKhewatDropdownByVillage(value);
                      // if (activeTab === "ADD KHASRA") fetchKhewatDropdownByVillage(value);
                    }}
                    disabled={true}
                  >
                    <SelectTrigger className="w-full">
                      <SelectValue placeholder="Select Village" />
                    </SelectTrigger>
                    <SelectContent>
                      {villages.map((vill) => (
                        <SelectItem key={vill.villId} value={vill.villId.toString()}>
                          {vill.villNameE} / {vill.villNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Khewat dropdown (only KHATA + KHASRA) */}
                {(activeTab === "ADD KHATA" || activeTab === "ADD KHASRA") && (
                  <div>
                    <label className="text-sm font-medium mb-1 block">Khewat</label>
                    <Select
                      value={selectedKhewatId}
                      onValueChange={(value) => {
                        setSelectedKhewatId(value);
                        //reset Map Khata UI when khewat changes
                        setShowMapKhataCard(false);
                        setMapKhasraSelected([]);
                        setMapKhasraOptions([]);

                        // reset Map Khewat UI (NEW)
                        setShowMapKhewatCard(false);
                        setMapKhataSelected([]);
                        setMapKhataOptions([]);

                        // reset khata selection/dropdown
                        setSelectedKhataId("");
                        setKhataDropdown([]);

                        // reset khata table state
                        setKhataSorting([]);
                        setKhataFilters([]);
                        setKhataGlobalFilter("");
                        setKhataPageIndex(0);

                        if (activeTab === "ADD KHATA") {
                          fetchKhataListByKhewat(value, 0, khataPageSize);
                        }

                        if (activeTab === "ADD KHASRA") {
                          fetchKhataByKhewat(value);
                        }
                      }}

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
                )}

                {/* Khata dropdown (only KHASRA) */}
                {activeTab === "ADD KHASRA" && (
                  <div>
                    <label className="text-sm font-medium mb-1 block">Khata</label>
                    <Select
                      value={selectedKhataId}
                      onValueChange={(value) => {
                        setSelectedKhataId(value);
                        setShowMapKhataCard(false);
                        setMapKhasraSelected([]);
                        setMapKhasraOptions([]);

                        // reset khasra table state
                        setKhasraSorting([]);
                        setKhasraFilters([]);
                        setKhasraGlobalFilter("");
                        setKhasraPageIndex(0);

                        // load khasra grid
                        fetchKhasraListByKhata(value, 0, khasraPageSize);
                      }}
                      disabled={!selectedKhewatId}
                    >
                      <SelectTrigger className="w-full">
                        <SelectValue placeholder="Select Khata" />
                      </SelectTrigger>
                      <SelectContent>
                        {khataDropdown.map((kh: any) => (
                          <SelectItem
                            key={kh.khataid ?? kh.khataId}
                            value={String(kh.khataid ?? kh.khataId)}
                          >
                            {kh.khatano ?? kh.khataNo ?? String(kh.khataid ?? kh.khataId)}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>
                )}
              </div>

              <div className="mt-6 flex justify-end gap-3">

                {/* Map Khewat Button (ONLY for ADD KHATA) */}
                {/*    {activeTab === "ADD KHATA" && (
                  <Button
                    variant="outline"
                    className="rounded-lg px-5 py-2.5 text-sm font-semibold shadow-sm transition-all duration-200 hover:shadow-md active:scale-[0.98]"
                    onClick={handleMapKhewat}
                    disabled={!selectedVillage || !selectedKhewatId}
                  >
                    Map Khata to Khewat
                  </Button>
                )}
           */}
                {/* Map Khata Button (ONLY for ADD KHASRA) */}
                {activeTab === "ADD KHASRA" && villageStatus!=="FINALIZED" && (
                  <Button
                    variant="outline"
                    className="rounded-lg px-5 py-2.5 text-sm font-semibold shadow-sm transition-all duration-200 hover:shadow-md active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed"
                    onClick={handleMapKhata}
                    disabled={actionButtonConfig["ADD KHASRA"].disabled}
                  >
                    Map Khasra to Khata
                  </Button>
                )}

                {villageStatus !== "FINALIZED" &&
                  <Button
                    className="flex items-center gap-2 rounded-lg px-5 py-2.5 text-sm font-semibold shadow-sm transition-all duration-200 hover:shadow-md active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed"
                    onClick={actionButtonConfig[activeTab].onClick}
                    disabled={actionButtonConfig[activeTab].disabled}
                  >
                    <IconPlus size={18} />
                    {actionButtonConfig[activeTab].label}
                  </Button>
                }
              </div>
            </CardContent>
          </Card>

          <Card className="rounded-xl">
            {/* <CardHeader className="pb-2">
              <CardTitle className="text-base font-semibold">
                Location Filters
              </CardTitle>
            </CardHeader> */}

            <CardContent>

              {activeTab === "ADD KHEWAT" && showAddKhewatCard && (
                <Card className="mt-6 border border-gray-200 dark:border-gray-700 rounded-xl">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Add New Khewat
                    </CardTitle>
                  </CardHeader>

                  <CardContent>
                    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">

                      {/* Khewat Number */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">Khewat Number</label>
                        <input
                          type="text"
                          value={khewatNo}
                          onChange={(e) => setKhewatNo(allowOnlyDigits(e.target.value))}
                          placeholder="Enter Khewat Number"
                          className="
                            w-full rounded-md border border-gray-300
                            px-3 py-2 text-sm
                            focus:outline-none focus:ring-2 focus:ring-primary
                            "
                        />
                      </div>

                      <div>
                        <label className="text-sm font-medium mb-1 block">Old Khewat Number</label>
                        <input
                          type="text"
                          value={oldKhewatNo}
                          onChange={(e) => setOldKhewatNo(allowOnlyDigits(e.target.value))}
                          placeholder="Enter Old Khewat Number"
                          className="
                                w-full rounded-md border border-gray-300
                                px-3 py-2 text-sm
                                focus:outline-none focus:ring-2 focus:ring-primary
                                "
                        />
                      </div>

                      {/* Owner Name */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">Owner Name</label>
                        <input
                          type="text"
                          value={ownerName}
                          onChange={(e) => setOwnerName(allowAlphaNumericSlashComma(e.target.value))}
                          placeholder="Enter Owner Name"
                          className="
                                w-full rounded-md border border-gray-300
                                px-3 py-2 text-sm
                                focus:outline-none focus:ring-2 focus:ring-primary
                                "
                        />
                      </div>

                      <div>
                        <label className="text-sm font-medium mb-1 block">Taraf Patti Name</label>
                        <input
                          type="text"
                          value={tarafPattiNm}
                          onChange={(e) => setTarafPattiNm(allowAlphaNumericSlashComma(e.target.value))}
                          placeholder="Enter Taraf Patti Name"
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
                        />
                      </div>

                      <div className="sm:col-span-2 lg:col-span-3">
                        <label className="text-sm font-medium mb-1 block">Khewat Remark</label>
                        <textarea
                          value={khewatRemark}
                          onChange={(e) => setKhewatRemark(e.target.value)}
                          placeholder="Enter Remark"
                          rows={3}
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
                        />
                      </div>
                    </div>

                    {/* Action Buttons */}
                    <div className="mt-6 flex justify-end gap-3">
                      <Button
                        variant="outline"
                        onClick={() => setShowAddKhewatCard(false)}
                      >
                        Cancel
                      </Button>

                      <Button
                        className="font-semibold"
                        onClick={handleSaveKhewat}
                        disabled={isSaving}
                      >
                        {isSaving ? "Saving..." : "Save Khewat"}
                      </Button>
                    </div>
                  </CardContent>
                </Card>
              )}

              {activeTab === "ADD KHEWAT" && selectedVillage && (
                <Card className="mt-6 rounded-xl">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Khewat List
                    </CardTitle>
                  </CardHeader>

                  <CardContent>
                    {isTableLoading ? (
                      <p className="text-sm text-muted-foreground">Loading khewat list...</p>
                    ) : khewatList.length === 0 ? (
                      <p className="text-sm text-muted-foreground">
                        No Khewat found for this village.
                      </p>
                    ) : (
                      <DataTable
                        //columns={khewatRectificationColumns}
                        columns={getKhewatRectificationColumns((row) => {
                          handleDeleteKhewat(row.khewatID, selectedVillage);
                        })}
                        data={khewatList}
                        pageCount={pageCount}
                        totalRows={totalRows}
                        state={{
                          sorting,
                          columnFilters: filters,
                          globalFilter,
                        }}
                        isPaginated={true}
                        isLoading={isTableLoading}
                        onSortingChange={setSorting}
                        onColumnFiltersChange={setFilters}
                        onGlobalFilterChange={setGlobalFilter}
                        manualPagination={true}
                        manualSorting={false}
                        manualFiltering={false}
                        pageIndex={pageIndex}
                        pageSize={pageSize}
                        onPaginationChange={({ pageIndex, pageSize }) => {
                          setPageIndex(pageIndex);
                          setPageSize(pageSize);
                          fetchKhewatByVillage(selectedVillage, pageIndex, pageSize);
                        }}
                      />
                    )}
                  </CardContent>
                </Card>
              )}

              {activeTab === "ADD KHATA" && showAddKhataCard && (
                <Card className="mt-6 border border-gray-200 dark:border-gray-700 rounded-xl">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Add New Khata
                    </CardTitle>
                  </CardHeader>

                  <CardContent>
                    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                      {/* Khata Number – required */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">
                          Khata Number <span className="text-red-500">*</span>
                        </label>
                        <input
                          type="text"
                          value={khataNo}
                          onChange={(e) => setKhataNo(allowAlphaNumericSlash(e.target.value))}
                          placeholder="e.g., 12345 or 45/2"
                          required
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>

                      {/* Khewat Period – optional */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">Old Khata Number</label>
                        <input
                          type="text"
                          value={oldKhataNo}
                          onChange={(e) => setOldKhataNo(allowAlphaNumericSlash(e.target.value))}
                          placeholder="e.g., 12345 or 45/2"
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>

                      {/* Laggan Mall */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">Laggan Mall</label>
                        <input
                          type="number"
                          min="0"
                          step="0.01"
                          value={lagganMall}
                          onChange={(e) => setLagganMall(e.target.value)}
                          placeholder="Enter Laggan Mall"
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>

                      {/* Laggan Siva */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">Laggan Siva</label>
                        <input
                          type="number"
                          min="0"
                          step="0.01"
                          value={lagganSiva}
                          onChange={(e) => setLagganSiva(e.target.value)}
                          placeholder="Enter Laggan Siva"
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>

                      {/* Kast Str (Owner) – required */}
                      <div className="sm:col-span-2 lg:col-span-3">
                        <label className="text-sm font-medium mb-1 block">
                          Cultivator Details <span className="text-red-500">*</span>
                        </label>
                        <textarea
                          value={kastStr}
                          onChange={(e) => setKastStr(allowAlphaNumericSlashComma(e.target.value))}
                          placeholder="e.g., Ram Prasad s/o Shyam Lal, age 45"
                          rows={3}
                          required
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>

                      {/* Khata Remarks – optional */}
                      <div className="sm:col-span-2 lg:col-span-3">
                        <label className="text-sm font-medium mb-1 block">Khata Remarks</label>
                        <textarea
                          value={khataRemarks}
                          onChange={(e) => setKhataRemarks(e.target.value)}
                          placeholder="Additional notes about this khata"
                          rows={2}
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>
                    </div>

                    {/* Action Buttons */}
                    <div className="mt-6 flex justify-end gap-3">
                      <Button
                        variant="outline"
                        onClick={() => setShowAddKhataCard(false)}
                      >
                        Cancel
                      </Button>
                      <Button
                        className="font-semibold"
                        onClick={handleSaveKhata}
                        disabled={isSavingKhata}
                      >
                        {isSavingKhata ? "Saving..." : "Save Khata"}
                      </Button>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Map Khewat Card (Multi select Khata dropdown only) */}
              {activeTab === "ADD KHATA" &&
                showMapKhewatCard &&
                selectedVillage &&
                selectedKhewatId && (
                  <Card className="mt-6 border border-gray-200 dark:border-gray-700 rounded-xl">
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base font-semibold">Map Khata to Khewat</CardTitle>
                    </CardHeader>

                    <CardContent>
                      <div>
                        <Label className="text-sm font-medium mb-1 block">
                          Select Khata(s) <span className="text-red-500">*</span>
                        </Label>

                        <ReactSelect
                          isMulti
                          isLoading={isMapKhataLoading}
                          options={mapKhataOptions}
                          value={mapKhataSelected}
                          onChange={(options) => setMapKhataSelected([...(options ?? [])])}
                          placeholder="Select khata(s)"
                          className="react-select-container"
                          classNamePrefix="react-select"
                        />
                      </div>

                      <div className="mt-6 flex justify-end gap-3">
                        <Button
                          variant="outline"
                          onClick={() => {
                            setShowMapKhewatCard(false);
                            setMapKhataSelected([]);
                            setMapKhataOptions([]);
                          }}
                        >
                          Close
                        </Button>

                        <Button
                          className="font-semibold"
                          disabled={mapKhataSelected.length === 0 || isKhataMappingSaving}
                          onClick={handleUpdateKhataMapping}
                        >
                          {isKhataMappingSaving ? "Updating..." : "Update"}
                        </Button>
                      </div>
                    </CardContent>
                  </Card>
                )}

              {activeTab === "ADD KHATA" && selectedVillage && selectedKhewatId && (
                <Card className="mt-6 rounded-xl">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Khata List
                    </CardTitle>
                  </CardHeader>

                  <CardContent>
                    {isKhataTableLoading ? (
                      <p className="text-sm text-muted-foreground">Loading khata list...</p>
                    ) : khataList.length === 0 ? (
                      <p className="text-sm text-muted-foreground">
                        No Khata found for this Khewat.
                      </p>
                    ) : (
                      <DataTable
                        //columns={khataRectificationColumns}
                        columns={getKhataRectificationColumns((row) =>
                          handleDeleteKhata(row.khKhataId)
                        )}
                        data={khataList}
                        pageCount={khataPageCount}
                        totalRows={khataTotalRows}
                        state={{
                          sorting: khataSorting,
                          columnFilters: khataFilters,
                          globalFilter: khataGlobalFilter,
                        }}
                        isPaginated={true}
                        isLoading={isKhataTableLoading}
                        onSortingChange={setKhataSorting}
                        onColumnFiltersChange={setKhataFilters}
                        onGlobalFilterChange={setKhataGlobalFilter}
                        manualPagination={true}
                        manualSorting={false}
                        manualFiltering={false}
                        pageIndex={khataPageIndex}
                        pageSize={khataPageSize}
                        onPaginationChange={({ pageIndex, pageSize }) => {
                          setKhataPageIndex(pageIndex);
                          setKhataPageSize(pageSize);
                          fetchKhataListByKhewat(selectedKhewatId, pageIndex, pageSize);
                        }}
                      />
                    )}
                  </CardContent>
                </Card>
              )}

              {activeTab === "ADD KHASRA" && showAddKhasraCard && (
                <Card className="mt-6 border border-gray-200 dark:border-gray-700 rounded-xl">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Add New Khasra
                    </CardTitle>
                  </CardHeader>

                  <CardContent>
                    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                      {/* Khasra Number – required */}
                      <div>
                        <label className="text-sm font-medium mb-1 block">
                          Khasra Number <span className="text-red-500">*</span>
                        </label>
                        <input
                          type="text"
                          value={khasraNo}
                          onChange={(e) => setKhasraNo(allowAlphaNumericSlash(e.target.value))}
                          placeholder="e.g., 123/45"
                          required
                          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                        />
                      </div>

                      {/* Soil Type Multi Select */}
                      <div className="sm:col-span-2 lg:col-span-3">
                        <Label className="text-sm font-medium mb-1 block">
                          Soil Type <span className="text-red-500">*</span>
                        </Label>

                        <ReactSelect
                          isMulti
                          options={soilTypeList.map((s: any) => ({
                            value: s.soilId ?? s.soil_id,
                            label: s.soilNameE ?? s.soil_name_e,
                          }))}
                          value={selectedSoils}
                          onChange={handleSoilMultiSelect}
                          placeholder="Select soil types"
                          className="react-select-container"
                          classNamePrefix="react-select"
                        />
                      </div>

                      {/* Soil wise Kanal/Marla Inputs */}

                      {selectedSoils.length > 0 && (
                        <div className="sm:col-span-2 lg:col-span-3 space-y-4">
                          {/* Section Header */}
                          <div className="flex items-center justify-between rounded-lg border bg-muted/40 px-4 py-3">
                            <div>
                              <p className="text-sm font-semibold">Soil Area Details</p>
                              <p className="text-xs text-muted-foreground">
                                Enter Kanal, Marla and Sq. Ft for each selected soil type
                              </p>
                            </div>
                            <span className="text-xs font-medium text-muted-foreground">
                              Total Selected: {khasraSoilAreas.length}
                            </span>
                          </div>

                          {/* Soil Cards */}
                          <div className="space-y-3">
                            {khasraSoilAreas.map((soil, index) => (
                              <div
                                key={soil.soil_id}
                                className="
                                    rounded-xl border bg-card p-4 shadow-sm
                                    transition hover:shadow-md
                                  "
                              >
                                {/* Soil Title Row */}
                                <div className="flex flex-wrap items-center justify-between gap-2 border-b pb-3">
                                  <div className="flex items-center gap-2">
                                    <div className="h-7 w-7 rounded-full bg-primary/10 text-primary flex items-center justify-center text-xs font-bold">
                                      {index + 1}
                                    </div>
                                    <div>
                                      <h4 className="text-sm font-semibold leading-tight">
                                        {soil.soil_name_e}
                                      </h4>
                                    </div>
                                  </div>

                                  {/* Optional small badge */}
                                  <span className="rounded-full bg-muted px-3 py-1 text-xs font-medium text-muted-foreground">
                                    Area Entry
                                  </span>
                                </div>

                                {/* Inputs Grid */}
                                <div className="mt-4 grid grid-cols-1 sm:grid-cols-3 gap-4">
                                  {/* Kanal */}
                                  <div className="space-y-1">
                                    <Label className="text-xs font-medium text-muted-foreground">
                                      Kanal
                                    </Label>
                                    <Input
                                      type="text"
                                      inputMode="numeric"
                                      value={soil.area_kanal}
                                      placeholder="0"
                                      className="h-10"
                                      onChange={(e) =>
                                        updateSoilArea(soil.soil_id, "area_kanal", e.target.value)
                                      }
                                    />
                                  </div>

                                  {/* Marla */}
                                  <div className="space-y-1">
                                    <Label className="text-xs font-medium text-muted-foreground">
                                      Marla <span className="text-[11px]">(max 19.9999)</span>
                                    </Label>
                                    <Input
                                      type="text"
                                      inputMode="decimal"
                                      value={soil.area_marla}
                                      placeholder="0"
                                      className="h-10"
                                      onChange={(e) =>
                                        updateSoilArea(soil.soil_id, "area_marla", e.target.value)
                                      }
                                    />
                                  </div>

                                  {/* Sq Ft */}
                                  {/* <div className="space-y-1">
                                    <Label className="text-xs font-medium text-muted-foreground">
                                      Sq. Ft
                                    </Label>
                                    <Input
                                      type="number"
                                      min="0"
                                      step="1"
                                      value={soil.marabbaFoot}
                                      onChange={(e) =>
                                        updateSoilArea(soil.soil_id, "marabbaFoot", e.target.value)
                                      }
                                      className="h-10"
                                      placeholder="0"
                                    />
                                  </div> */}
                                </div>
                              </div>
                            ))}
                          </div>
                        </div>
                      )}

                      {/* Mutation Type Multi Select */}
                      <div className="sm:col-span-2 lg:col-span-3">
                        <Label className="text-sm font-medium mb-1 block">
                          Mutation Type <span className="text-red-500">*</span>
                        </Label>

                        <ReactSelect
                          isMulti
                          options={mutTypeList.map((m: any) => ({
                            value: m.mut_id?.toString(),
                            label: m.mut_type_e,
                          }))}
                          value={selectedMutations.map((m) => ({
                            value: m.mut_type,
                            label: m.mut_type_e,
                          }))}
                          onChange={handleMutationMultiSelect}
                          placeholder="Select mutation types"
                          className="react-select-container"
                          classNamePrefix="react-select"
                        />
                      </div>

                      {/* Mutation No Inputs */}
                      {selectedMutations.length > 0 && (
                        <div className="sm:col-span-2 lg:col-span-3 space-y-4">
                          <div className="flex items-center justify-between rounded-lg border bg-muted/40 px-4 py-3">
                            <div>
                              <p className="text-sm font-semibold">Mutation Details</p>
                              <p className="text-xs text-muted-foreground">
                                Enter Mutation No for each selected mutation type
                              </p>
                            </div>
                            <span className="text-xs font-medium text-muted-foreground">
                              Total Selected: {selectedMutations.length}
                            </span>
                          </div>

                          <div className="space-y-3">
                            {selectedMutations.map((mut, index) => (
                              <div
                                key={mut.mut_type}
                                className="rounded-xl border bg-card p-4 shadow-sm transition hover:shadow-md"
                              >
                                <div className="flex flex-wrap items-center justify-between gap-2 border-b pb-3">
                                  <div className="flex items-center gap-2">
                                    <div className="h-7 w-7 rounded-full bg-primary/10 text-primary flex items-center justify-center text-xs font-bold">
                                      {index + 1}
                                    </div>
                                    <h4 className="text-sm font-semibold leading-tight">
                                      {mut.mut_type_e}
                                    </h4>
                                  </div>

                                  <span className="rounded-full bg-muted px-3 py-1 text-xs font-medium text-muted-foreground">
                                    Mutation Entry
                                  </span>
                                </div>

                                <div className="mt-4 grid grid-cols-1 sm:grid-cols-2 gap-4">
                                  <div className="space-y-1">
                                    <Label className="text-xs font-medium text-muted-foreground">
                                      Mutation No
                                    </Label>
                                    <Input
                                      value={mut.mut_no}
                                      onChange={(e) => updateMutationNo(mut.mut_type, allowAlphaNumericOnly(e.target.value))}
                                      className="h-10"
                                      placeholder="Enter mutation number"
                                    />
                                  </div>
                                </div>
                              </div>
                            ))}
                          </div>
                        </div>
                      )}
                    </div>

                    {/* Action Buttons */}
                    <div className="mt-6 flex justify-end gap-3">
                      <Button
                        variant="outline"
                        onClick={() => setShowAddKhasraCard(false)}
                      >
                        Cancel
                      </Button>
                      <Button
                        className="font-semibold"
                        onClick={handleSaveKhasra}
                        disabled={isSavingKhasra}
                      >
                        {isSavingKhasra ? "Saving..." : "Save Khasra"}
                      </Button>
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Map Khata Card (Multi select dropdown only) */}
              {activeTab === "ADD KHASRA" &&
                showMapKhataCard &&
                selectedVillage &&
                selectedKhewatId && (
                  <Card className="mt-6 border border-gray-200 dark:border-gray-700 rounded-xl">
                    <CardHeader className="pb-2">
                      <CardTitle className="text-base font-semibold">Map Khata</CardTitle>
                    </CardHeader>

                    <CardContent>
                      <div>
                        <Label className="text-sm font-medium mb-1 block">
                          Select Khasra(s) <span className="text-red-500">*</span>
                        </Label>

                        <ReactSelect
                          isMulti
                          isLoading={isMapKhasraLoading}
                          options={mapKhasraOptions}
                          value={mapKhasraSelected}
                          onChange={(options) => setMapKhasraSelected([...(options ?? [])])}
                          placeholder="Select khasra(s)"
                          className="react-select-container"
                          classNamePrefix="react-select"
                        />
                      </div>

                      <div className="mt-6 flex justify-end gap-3">
                        <Button
                          variant="outline"
                          onClick={() => {
                            setShowMapKhataCard(false);
                            setMapKhasraSelected([]);
                            setMapKhasraOptions([]);
                          }}
                        >
                          Close
                        </Button>

                        <Button
                          className="font-semibold"
                          disabled={mapKhasraSelected.length === 0 || isMappingSaving}
                          onClick={handleUpdateMapping}
                        >
                          {isMappingSaving ? "Updating..." : "Update"}
                        </Button>
                      </div>
                    </CardContent>
                  </Card>
                )}

              {activeTab === "ADD KHASRA" && selectedVillage && selectedKhewatId && selectedKhataId && (
                <Card className="mt-6 rounded-xl">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Khasra List
                    </CardTitle>
                  </CardHeader>

                  <CardContent>
                    {isKhasraTableLoading ? (
                      <p className="text-sm text-muted-foreground">Loading khasra list...</p>
                    ) : khasraList.length === 0 ? (
                      <p className="text-sm text-muted-foreground">
                        No Khasra found for this Khata.
                      </p>
                    ) : (
                      <DataTable
                        //columns={khasraRectificationColumns}
                        columns={getKhasraRectificationColumns((row) =>
                          handleDeleteKhasra(row.khasraId)
                        )}
                        data={khasraList}
                        pageCount={khasraPageCount}
                        totalRows={khasraTotalRows}
                        state={{
                          sorting: khasraSorting,
                          columnFilters: khasraFilters,
                          globalFilter: khasraGlobalFilter,
                        }}
                        isPaginated={true}
                        isLoading={isKhasraTableLoading}
                        onSortingChange={setKhasraSorting}
                        onColumnFiltersChange={setKhasraFilters}
                        onGlobalFilterChange={setKhasraGlobalFilter}
                        manualPagination={true}
                        manualSorting={false}
                        manualFiltering={false}
                        pageIndex={khasraPageIndex}
                        pageSize={khasraPageSize}
                        onPaginationChange={({ pageIndex, pageSize }) => {
                          setKhasraPageIndex(pageIndex);
                          setKhasraPageSize(pageSize);
                          fetchKhasraListByKhata(selectedKhataId, pageIndex, pageSize);
                        }}
                      />
                    )}
                  </CardContent>
                </Card>
              )}
            </CardContent>
          </Card>
        </Main>
      </section>
    </>
  );
};

export default KhewatRectification;