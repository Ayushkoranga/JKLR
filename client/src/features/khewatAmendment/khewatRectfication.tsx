/* eslint-disable @typescript-eslint/no-explicit-any */
import { useEffect, useState } from "react";
import DocumentTitle from "@/components/DocumentTitle";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Main } from "@/components/layout/main";

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { IconPlus } from "@tabler/icons-react";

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
import {type KhewatRectificationRow, type KhataRectificationRow, type KhasraRectificationRow, getKhewatRectificationColumns, getKhataRectificationColumns, getKhasraRectificationColumns } from "./khewat-rectification-columns";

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
  const [kastStr, setKastStr] = useState("");  // Owner string (name + father/husband)
  //const [khewatPeriodKhata, setKhewatPeriodKhata] = useState("");  // Optional
  const [isSavingKhata, setIsSavingKhata] = useState(false);

  // Khasra Form States
  const [showAddKhasraCard, setShowAddKhasraCard] = useState(false);
  const [khasraNo, setKhasraNo] = useState("");
  const [khasraRemark, setKhasraRemark] = useState("");
  const [areaKanal, setAreaKanal] = useState("");
  const [areaMarla, setAreaMarla] = useState("");
  const [areaSqft, setAreaSqft] = useState("");
  const [isSavingKhasra, setIsSavingKhasra] = useState(false);


  useEffect(() => {
    setShowAddKhewatCard(false);
  }, [selectedVillage]);

  useEffect(() => {
    resetLocationFilters();
  }, [activeTab]);

  const resetLocationFilters = () => {
    setSelectedDistrict("");
    setSelectedTehsil("");
    setSelectedVillage("");

    setTehsils([]);
    setVillages([]);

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
      onClick: () => setShowAddKhasraCard((prev) => !prev),
      disabled: !selectedVillage || !selectedKhewatId || !selectedKhataId,
    },
  } as const;

  // ------------------ API CALLS ------------------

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

      const param = {
        villageId: Number(selectedVillage),
        khewatId: selectedKhewatId,
        khataId: khataId,
        pageIndex: pIndex,
        pageSize: pSize,
      };

      const response = await axiosPrivate.post(
        "/api/analytics/get-khasra-by-khata",
        await e(param)
      );

      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));

        setKhasraList(result.data || []);
        setKhasraTotalRows(result.totalRows || 0);
        setKhasraPageCount(Math.ceil((result.totalRows || 0) / pSize));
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


  // Khasra API
  // const fetchKhasraByKhata = async (khataId: string) => {
  //   try {
  //     const param = {
  //       villageId: selectedVillage,
  //       khataId: khataId,
  //     };
  //     const response = await axiosPrivate.post(
  //       "/api/v1/get-khasra-by-khata",
  //       await e(param)
  //     );
  //     if (response?.status === 200) {
  //       const result = JSON.parse(await d(response.data));
  //       // console.log(result);
  //       setKhasra(result); // assuming response.data is an array
  //     }
  //   } catch (error) {
  //     console.error("Failed to fetch Tehsil:", error);
  //   }
  // };

  // ------------------ EFFECTS ------------------

  useEffect(() => {
    fetchDistricts();
  }, []);


  // const handleSaveKhewat = async () => {
  //   if (!selectedVillage) {
  //       alert("Please select Village first.");
  //       return;
  //   }

  //   if (!khewatNo.trim()) {
  //       alert("Please enter Khewat Number.");
  //       return;
  //   }

  //   if (!ownerName.trim()) {
  //       alert("Please enter Owner Name.");
  //       return;
  //   }

  //   try {
  //       setIsSaving(true);

  //       const payload = {
  //       khewatNo: khewatNo.trim(),
  //       ownerStr: ownerName.trim(),
  //       villageId: Number(selectedVillage),
  //       khewatPeriod: khewatPeriod.trim(),
  //       tarafPattiNm: tarafPattiNm.trim(),
  //       khewatRemark: khewatRemark.trim(),
  //       };

  //       console.log("Saving Khewat with payload:", payload);

  //       const res = await axiosPrivate.post(
  //       "/api/analytics/create-khewat",
  //       await e(payload)
  //       );

  //       const saved =  (res.data);
  //       console.log("Saved Khewat:", saved);

  //       alert("Khewat added successfully!");
  //       await fetchKhewatByVillage(selectedVillage);

  //       // Reset form
  //       setKhewatNo("");
  //       setOwnerName("");
  //       setKhewatPeriod("");
  //       setKhewatRemark("");
  //       setTarafPattiNm("");
  //       setShowAddKhewatCard(false);

  //   } catch (err) {
  //       console.error("Save Khewat failed:", err);
  //       alert("Failed to save Khewat. Please try again.");
  //   } finally {
  //       setIsSaving(false);
  //   }
  // };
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

      // ✅ decrypt response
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



  // const handleSaveKhata = async () => {
  //   if (!selectedVillage || !selectedKhewatId) {
  //     alert("Please select Village and Khewat.");
  //     return;
  //   }

  //   if (!khataNo.trim()) {
  //     alert("Please enter Khata Number.");
  //     return;
  //   }

  //   if (!kastStr.trim()) {
  //     alert("Please enter Owner String (Kast Str).");
  //     return;
  //   }

  //   try {
  //     setIsSavingKhata(true);
  //     const payload = {
  //       khewatId: selectedKhewatId,
  //       villageId: Number(selectedVillage),
  //       khataNo: khataNo.trim(),
  //       khataRemarks: khataRemarks.trim() || null,
  //       kastStr: kastStr.trim(),
  //       khewatPeriod: khewatPeriodKhata.trim() || null,
  //     };


  //     const res = await axiosPrivate.post(
  //       "/api/analytics/create-khata", 
  //       await e(payload)
  //     );

  //     //const saved = JSON.parse(await d(res.data));
  //     console.log("Saved Khata:", res.data);

  //     alert("Khata added successfully!");
  //     await fetchKhataListByKhewat(selectedKhewatId, khataPageIndex, khataPageSize);

  //     setKhataNo("");
  //     setKhataRemarks("");
  //     setKastStr("");
  //     setKhewatPeriodKhata("");
  //     setShowAddKhataCard(false);   

  //   } catch (err) {
  //     console.error("Save Khata failed:", err);
  //     alert("Failed to save Khata. Please try again.");
  //   } finally {
  //     setIsSavingKhata(false);
  //   }
  // };

  // const handleSaveKhasra = async () => {
  //   if (!selectedVillage || !selectedKhewatId || !selectedKhataId) {
  //     alert("Please select Village, Khewat, and Khata first.");
  //     return;
  //   }

  //   if (!khasraNo.trim()) {
  //     alert("Khasra Number is required.");
  //     return;
  //   }

  //   try {
  //     setIsSavingKhasra(true);

  //     const payload = {
  //       khataId: selectedKhataId,
  //       khewatId: selectedKhewatId,
  //       villageId: Number(selectedVillage),
  //       khasraNo: khasraNo.trim(),
  //       khasraRemark: khasraRemark.trim() || null,
  //       areaKanal: areaKanal ? Number(areaKanal) : null,
  //       areaMarla: areaMarla ? Number(areaMarla) : null,
  //       areaSqft: areaSqft ? Number(areaSqft) : null,
  //     };

  //     const res = await axiosPrivate.post(
  //       "/api/analytics/create-khasra", // Adjust endpoint if needed
  //       await e(payload)
  //     );

  //     console.log("Saved Khasra raw response:", res.data); // No decryption for now, as per your pattern

  //     alert("Khasra added successfully!");
  //     await fetchKhasraListByKhata(selectedKhataId, khasraPageIndex, khasraPageSize);

  //     // Reset form
  //     setKhasraNo("");
  //     setKhasraRemark("");
  //     setAreaKanal("");
  //     setAreaMarla("");
  //     setAreaSqft("");
  //     setShowAddKhasraCard(false);

  //   } catch (err) {
  //     console.error("Save Khasra failed:", err);
  //     alert("Failed to save Khasra. Please try again.");
  //   } finally {
  //     setIsSavingKhasra(false);
  //   }
  // };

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
        oldKhataNo:oldKhataNo.trim()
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

    try {
      setIsSavingKhasra(true);

      const payload = {
        khataId: selectedKhataId,
        khewatId: selectedKhewatId,
        villageId: Number(selectedVillage),
        khasraNo: khasraNo.trim(),
        khasraRemark: khasraRemark.trim() || null,
        areaKanal: areaKanal ? Number(areaKanal) : null,
        areaMarla: areaMarla ? Number(areaMarla) : null,
        areaSqft: areaSqft ? Number(areaSqft) : null,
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
        setKhasraRemark("");
        setAreaKanal("");
        setAreaMarla("");
        setAreaSqft("");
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

  //delete methods for khewat, khata and khasras

  // const handleDeleteKhewat = async (khewatId: string, villageId: string | number) => {
  //   if (!khewatId) {
  //     alert("Khewat ID missing!");
  //     return;
  //   }

  //   if (!villageId) {
  //     alert("Village not selected!");
  //     return;
  //   }

  //   const confirmDelete = window.confirm("Are you sure you want to delete this Khewat?");
  //   if (!confirmDelete) return;

  //   try {
  //     const payload = {
  //       khewatId: khewatId,
  //       villageId: Number(villageId),
  //     };

  //     const res = await axiosPrivate.post(
  //       "/api/analytics/delete-khewat",
  //       await e(payload)
  //     );

  //     const result = JSON.parse(await d(res.data));
  //     console.log("Delete Khewat Response:", result);

  //     if (result?.statusCode === "1") {
  //       alert(result?.message || "Khewat deleted successfully!");
  //       await fetchKhewatByVillage(selectedVillage);
  //     } else {
  //       alert(result?.message || "Failed to delete khewat");
  //     }
  //   } catch (err) {
  //     console.error("Delete khewat failed:", err);
  //     alert("Failed to delete khewat. Please try again.");
  //   }
  // };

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


  // khata delete
  // const handleDeleteKhata = async (khataId: string) => {
  //   if (!selectedVillage) {
  //     alert("Please select Village first.");
  //     return;
  //   }

  //   if (!selectedKhewatId) {
  //     alert("Khewat ID missing!");
  //     return;
  //   }

  //   if (!khataId) {
  //     alert("Khata ID missing!");
  //     return;
  //   }

  //   const confirmDelete = window.confirm("Are you sure you want to delete this Khata?");
  //   if (!confirmDelete) return;

  //   try {
  //     const payload = {
  //       villageId: Number(selectedVillage),
  //       khewatId: selectedKhewatId,
  //       khataId: khataId,
  //     };

  //     const res = await axiosPrivate.post("/api/analytics/delete-khata", await e(payload));
  //     const result = JSON.parse(await d(res.data));

  //     if (result?.statusCode === "1") {
  //       alert(result?.message || "Khata deleted successfully!");
  //       await fetchKhataListByKhewat(selectedKhewatId, khataPageIndex, khataPageSize);

  //       setSelectedKhataId("");
  //       setKhasraList([]);
  //       setKhasraTotalRows(0);
  //       setKhasraPageCount(0);
  //       setKhasraPageIndex(0);
  //     } else {
  //       alert(result?.message || "Failed to delete Khata.");
  //     }
  //   } catch (err) {
  //     console.error("Delete Khata failed:", err);
  //     alert("Failed to delete Khata. Please try again.");
  //   }
  // };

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
                    ${
                      activeTab === tab.key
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
            {/* <CardHeader className="pb-2">
              <CardTitle className="text-base font-semibold">Location Filters</CardTitle>
            </CardHeader> */}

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
                    disabled={!selectedDistrict}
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
                      if (activeTab === "ADD KHEWAT") fetchKhewatByVillage(value);
                      if (activeTab === "ADD KHATA") fetchKhewatDropdownByVillage(value);
                      if (activeTab === "ADD KHASRA") fetchKhewatDropdownByVillage(value);
                    }}
                    disabled={!selectedTehsil}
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

                {/* Add Khewat button only in ADD KHEWAT tab */}
                <div className="mt-6 flex justify-end">
                  <Button
                    className="flex items-center gap-2 rounded-lg px-5 py-2.5 text-sm font-semibold shadow-sm transition-all duration-200 hover:shadow-md active:scale-[0.98] disabled:opacity-60 disabled:cursor-not-allowed"
                    onClick={actionButtonConfig[activeTab].onClick}
                    disabled={actionButtonConfig[activeTab].disabled}
                  >
                    <IconPlus size={18} />
                    {actionButtonConfig[activeTab].label}
                  </Button>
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
                                    onChange={(e) => setKhewatNo(e.target.value)}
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
                                    onChange={(e) => setOldKhewatNo(e.target.value)}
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
                                    onChange={(e) => setOwnerName(e.target.value)}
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
                                    onChange={(e) => setTarafPattiNm(e.target.value)}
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
                            onChange={(e) => setKhataNo(e.target.value)}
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
                            onChange={(e) => setOldKhataNo(e.target.value)}
                            placeholder="e.g., 12345 or 45/2"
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
                            onChange={(e) => setKastStr(e.target.value)}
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
                            onChange={(e) => setKhasraNo(e.target.value)}
                            placeholder="e.g., 123/45"
                            required
                            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                          />
                        </div>

                        {/* Area Kanal – optional */}
                        <div>
                          <label className="text-sm font-medium mb-1 block">Area Kanal</label>
                          <input
                            type="number"
                            value={areaKanal}
                            onChange={(e) => setAreaKanal(e.target.value)}
                            placeholder="e.g., 5"
                            step="1"
                            min="0"
                            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                          />
                        </div>

                        {/* Area Marla – optional */}
                        <div>
                          <label className="text-sm font-medium mb-1 block">Area Marla</label>
                          <input
                            type="number"
                            value={areaMarla}
                            onChange={(e) => setAreaMarla(e.target.value)}
                            placeholder="e.g., 10"
                            step="1"
                            min="0"
                            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                          />
                        </div>

                        {/* Area Sqft – optional */}
                        <div>
                          <label className="text-sm font-medium mb-1 block">Area Sqft</label>
                          <input
                            type="number"
                            value={areaSqft}
                            onChange={(e) => setAreaSqft(e.target.value)}
                            placeholder="e.g., 200"
                            step="0.01"
                            min="0"
                            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                          />
                        </div>

                        {/* Khasra Remarks – optional */}
                        <div className="sm:col-span-2 lg:col-span-3">
                          <label className="text-sm font-medium mb-1 block">Khasra Remarks</label>
                          <textarea
                            value={khasraRemark}
                            onChange={(e) => setKhasraRemark(e.target.value)}
                            placeholder="Additional notes about this khasra"
                            rows={3}
                            className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-primary"
                          />
                        </div>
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