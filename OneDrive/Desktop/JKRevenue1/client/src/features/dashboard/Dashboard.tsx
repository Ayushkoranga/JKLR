/* eslint-disable @typescript-eslint/no-explicit-any */
import { Main } from "@/components/layout/main";
import { Sun, CloudSun, Moon, DollarSign, Check, X, Info, User2, PenBox, Send, BookAlert, FileText } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { LanguageDropdownButton } from "@/components/LanguageDropdownButton";
import { Tabs, TabsContent } from "@/components/ui/tabs";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import { ExportButton } from "@/features/reports/exportUtil";

import {
  Select,
  SelectTrigger,
  SelectValue,
  SelectContent,
  SelectItem,
} from "@/components/ui/select";

import { useEffect, useRef, useState } from "react";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";

import type { ColumnFiltersState, SortingState } from "@tanstack/react-table";
import { jamabandiColumns, jamabandiColumnsWithSelect, type Jamabandi } from "@/features/jamabandi/columns";
import { DataTable } from "@/features/jamabandi/data-table";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import CreateAnnouncementDialog from "@/components/notifications/CreateAnnouncementDialog";
import { Label } from "@/components/ui/label";
import ReactSelect from "react-select";
import { motion } from "framer-motion";
import DocumentTitle from "@/components/DocumentTitle";
import { se } from "date-fns/locale";
import { GreetingWithName } from "@/components/GreetingWithName";
import { AppTooltip } from "@/components/AppTooltip";
import { Button } from "@/components/ui/button";
import { toast } from "sonner";
import { Link } from "react-router-dom";
import PageMeta from "@/components/PageMeta";
import { UsersActionDialog } from "@/features/users/components/users-action-dialog";

interface ServerData<T> {
  data: T[];
  total: number;
  filteredTotal: number;
}

async function getJamabandi({
  pageIndex,
  pageSize,
  sorting,
  //filters,
  filterStatus,
  selectedData,
  globalFilter,
}: {
  pageIndex: number;
  pageSize: number;
  sorting: SortingState;
  filters: ColumnFiltersState;
  filterStatus: string
  selectedData: {
    district: string;
    tehsil: string;
    village: string;
    khewat: string
  };
  globalFilter: string;
}): Promise<ServerData<Jamabandi>> {
  const params = {
    page: pageIndex,
    size: pageSize,
    sortField: sorting[0]?.id || "id",
    sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
    search: globalFilter || "",
    // status: filters.find((f) => f.id === "status")?.value || "",
    //   filters:filters,
    status: filterStatus,
    selectedData,
    draw: 1,
  };

  //console.log(params)

  const res = await axiosPrivate.post(`/api/v1/get-jamabandi`, await e(params));
  const parsed = JSON.parse(await d(res.data));
  // console.log('DATA', parsed);
  return {
    data: parsed.data,
    total: parsed.recordsTotal,
    filteredTotal: parsed.recordsFiltered,
  };
}


// helper to normalize kanal/marla
function normalizeArea(kanal: number, marla: number) {
  if (marla >= 20) {
    kanal = kanal + Math.floor(marla / 20);
    marla = Math.round((marla % 20) * 1e6) / 1e6;

  }
  return { kanal, marla };
}


function groupByKhasraAndKhata(
  data: any[],
  setKhewatBubble?: (val: { no: string; kanal: number; marla: number } | null) => void,
  setIskhewatUnderProcess?: (val: boolean) => void,
  lastBubbleKhewatRef?: React.RefObject<string | null>

) {
  const result: any[] = [];
  const seenOwners = new Set<string>();
  const seenKhata = new Set<string>();
  let khataRows: any[] = [];
  let khewatTotals = { kanal: 0, marla: 0 };
  let currentKhewatNo: any = null; // track current khewat for totals

  const pushKhataTotals = () => {
    if (khataRows.length === 0) return;

    let sumKanal = khataRows.reduce((a, r) => a + r.totalKanal, 0);
    let sumMarla = khataRows.reduce((a, r) => a + r.totalMarla, 0);
    const normalized = normalizeArea(sumKanal, sumMarla);

    result.push(...khataRows);
    result.push({
      isKhataTotalRow: true,
      totalKanal: normalized.kanal,
      totalMarla: normalized.marla,
      fullRow: true,
    });

    khataRows = [];
  };

  const pushKhewatTotals = (khewatNo: string) => {
    const normalized = normalizeArea(khewatTotals.kanal, khewatTotals.marla);

    result.push({
      isKhewatTotalRow: true,
      totalKanal: normalized.kanal,
      totalMarla: normalized.marla,
      fullRow: true,
    });

    // ✅ update bubble ONLY if khewat changed
    if (
      setKhewatBubble &&
      lastBubbleKhewatRef &&
      lastBubbleKhewatRef.current !== khewatNo
    ) {
      setKhewatBubble({
        no: khewatNo,
        kanal: normalized.kanal,
        marla: normalized.marla,
      });

      lastBubbleKhewatRef.current = khewatNo;
    }

    khewatTotals = { kanal: 0, marla: 0 };
  };



  data.forEach((row, index) => {
    // console.log("khewat status  ",row.khewat_status)
    // remember current khewat
    // if(row.khewat_status === "MUTATION_UNDER_PROCESS"){
    //   console.log("khewat status  ",row.khewat_status)
    //    setIskhewatUnderProcess(true);
    // }
    // if (row.khewat_status === "MUTATION_UNDER_PROCESS") {
    //   setIskhewatUnderProcess?.(true);
    // } else {
    //   setIskhewatUnderProcess?.(false);
    // }
    if (setIskhewatUnderProcess && row.khewat_status === "MUTATION_UNDER_PROCESS") {
      //  console.log("mutttttt")
      setTimeout(() => setIskhewatUnderProcess(true), 100);
    }

    currentKhewatNo = row.khewat_no;

    // parse & normalize row area
    let kanal = parseFloat(row.area_kanal) || 0;
    let marla = parseFloat(row.area_marla) || 0;
    ({ kanal, marla } = normalizeArea(kanal, marla));

    // check if khasra already exists
    const existing = khataRows.find(r => r.khasra_no === row.khasra_no);
    if (existing) {
      existing.soil_details.push({
        qism_zameen: row.qism_zameen,
        area_kanal: kanal,
        area_marla: marla,
      });

      existing.totalKanal += kanal;
      existing.totalMarla += marla;

      // normalize totals for this khasra
      const normalized = normalizeArea(existing.totalKanal, existing.totalMarla);
      existing.totalKanal = normalized.kanal;
      existing.totalMarla = normalized.marla;
    } else {
      const ownerKey = row.khewat_no + "_" + row.owner_str;
      const showOwner = !seenOwners.has(ownerKey);
      if (showOwner) seenOwners.add(ownerKey);

      const khataKey = row.khata_no;
      const showKhata = !seenKhata.has(khataKey);
      if (seenKhata) seenKhata.add(khataKey)

      khataRows.push({
        ...row,
        showOwner,
        soil_details: [
          { qism_zameen: row.qism_zameen, area_kanal: kanal, area_marla: marla },
        ],
        totalKanal: kanal,
        totalMarla: marla,
        showKhata

      });
    }

    // accumulate khewat totals
    khewatTotals.kanal += kanal;
    khewatTotals.marla += marla;

    // detect boundaries
    const next = data[index + 1];
    const khataChange = !next || next.khataId !== row.khataId;
    const khewatChange = !next || next.khewat_no !== row.khewat_no;
    const lastRow = index === data.length - 1;

    if (khataChange || lastRow) pushKhataTotals();
    if (khewatChange || lastRow) pushKhewatTotals(currentKhewatNo);
  });

  return result;
}

const Dashboard = () => {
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

  type village = {
    villId: number;
    villNameE: string;
    villNameU: string;
  };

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
  const isAllMutApproved =true
   

  const [selectedJamabandiIds, setSelectedJamabandiIds] = useState<string[]>([]);


  const [khewatBubble, setKhewatBubble] = useState<{ no: string; kanal: number, marla: number } | null>(null);
  const [iskhewatUnderProcess, setIskhewatUnderProcess] = useState(false);
  const [selectedLandType, setSelectedLandType] = useState<string>("");



  const [districts, setDistricts] = useState<District[]>([]); // list from API
  const [selectedDistrict, setSelectedDistrict] = useState<string>(""); // chosen district

  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [selectedTehsils, setSelectedTehsils] = useState<string>(""); // chosen tehsil

  const [villages, setVillages] = useState<village[]>([]);
  const [selectedVillage, setSelectedVillages] = useState<string>(""); // chosen village 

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

  const [selectedLanguage, setSelectedLanguage] = useState(""); // chosen language
  const [isVillageFreezed, setIsVillageFreezed] = useState(false)
  const [villageStatus, setVillageStatus] = useState("");
  const [showProfileModal, setShowProfileModal] = useState(false);
  const [loggedInUserRow, setLoggedInUserRow] = useState<any>(null);

  const [selectedData, setSelectedData] = useState({
    district: "",
    tehsil: "",
    village: "",
    khewat: "",
    khata: "",
    khasra: "",
    lang: selectedLanguage,
  });



  //const { auth } = useAuth() as { auth: AuthType };
  const { auth, setAuth } = useAuth() as {
    auth: AuthType;
    setAuth: React.Dispatch<React.SetStateAction<AuthType>>;
  };
  const roles = auth?.roles ?? [];
  const chkRole = roles.toString();
  const isMasterAdmin = roles.includes("ROLE_MASTER_ADMIN");
  const isTehsildar = roles.includes("ROLE_TEHSILDAR");
  const isPatwari = roles.includes("ROLE_PATWARI");
  const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
  const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");
  const isSuperAdmin = roles.includes("ROLE_SUPER_ADMIN");
  const isStateAdmin = roles.includes("ROLE_STATE_ADMIN");
  const isSdm = roles.includes("ROLE_SDM");



  const [counts, setCounts] = useState({
    total_count: 0,
    approved_count: 0,
    rejected_count: 0,
    submitted_count: 0,
    verified_count: 0,
    edited_count: 0,
    resubmitted_count: 0,
    clarificationrequired_count: 0,
    reopened: 0
  });


  // Access the dialog context
  // const { setOpen } = useGenericDialog<unknown>()

  // Dynamic button configuration
  // const buttons = [
  //   { label: "Invite User", icon: <IconMailPlus size={18} />, variant: "outline", action: "invite" },
  //   { label: "Add User", icon: <IconUserPlus size={18} />, variant: "default", action: "add" },
  // ]

  const fetchDistricts = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-districts");
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        //   console.log(result)
        setDistricts(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch districts:", error);
    }
  };

  const fetchTehsil = async (disrictId: string) => {
    try {
      const param = {
        district: disrictId,
      };
      const response = await axiosPrivate.post(
        "/api/v1/get-tehsil-by-district",
        await e(param)
      );
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        // console.log(result)
        setTehsils(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchVillages = async (tehsilId: string) => {
    try {
      const param = {
        tehsil: tehsilId,
      };
      const response = await axiosPrivate.post(
        "/api/v1/get-village-by-tehsil",
        await e(param)
      );
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        //   console.log(result)
        setVillages(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  // Khewat API
  const fetchKhewatByVillage = async (villageId: string) => {
    try {
      const param = {
        villageId: villageId,
      };

      const response = await axiosPrivate.post(
        "/api/v1/get-khewat-by-village",
        await e(param)
      );

      // console.log(" dsfdfdsdfdsfsdf  ",response?.status)
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        // console.log(result);
        setKhewat(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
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
        // console.log(result);
        setKhata(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  // Khasra API
  const fetchKhasraByKhata = async (khataId: string) => {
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
        // console.log(result);
        setKhasra(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchVillageDetails = async (villageId: string) => {
    try {
      // 1. Fetch if village is freezed
      const freezedResponse = await axiosPrivate.post(
        "/api/v1/get-isVillage-freezed",
        await e({ villageId })
      );
      setIsVillageFreezed(JSON.parse(await d(freezedResponse.data)));

      // 2. Fetch village lock status
      const lockResponse = await axiosPrivate.post(
        "/api/v1/is-village-locked",
        await e({ villageId })
      );
      const status = JSON.parse(await d(lockResponse.data)).status;
      setVillageStatus(status);
    } catch (error) {
      console.error("Failed to fetch village details:", error);
    }
  };


  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status !== 200) return;

      const result = JSON.parse(await d(response.data));

      const {
        districtId,
        tehsilId,
        roles = [],
        assignedVillages = [],
      } = result;

      const alreadyShown = sessionStorage.getItem("dashboardPopupShown") === "true";

      if (!result.profileUpdated && !alreadyShown) {
        setLoggedInUserRow({
          id: result.id,
          firstname: result.firstname ?? "",
          middlename: result.middlename ?? "",
          lastname: result.lastname ?? "",
          email: result.email ?? "",
          mobile: result.mobile ?? "",
          isactive: true,
          role: result.roles?.[0]?.name ?? "",
          district: result.districtId?.toString() ?? "",
          tehsil: result.tehsilId?.toString() ?? "",
          village: "",
          username: result.username ?? "",
          password: "",
          confirmpassword: "",
          isEdit: true,
        });
        setShowProfileModal(true);
      }

      const roleName = roles[0]?.name ?? "";

      const district = districtId?.toString() || "";
      const tehsil = tehsilId?.toString() || "";

      const assignedVillageIds = assignedVillages
        .map((v: { villageId: any }) => v.villageId?.toString())
        .filter(Boolean);

      // console.log("assignedVillageIds", assignedVillageIds);

      fetchDistricts();

      // Shared helpers
      const loadDistrict = () => {
        if (!district) return;
        setSelectedDistrict(district);
        fetchTehsil(district);
      };

      const loadTehsil = () => {
        if (!tehsil) return;
        setSelectedTehsils(tehsil);
        fetchVillages(tehsil);
      };



      switch (roleName) {
        case "ROLE_TEHSILDAR":
          loadDistrict();
          loadTehsil();
          break;

        case "ROLE_NAIB_TEHSILDAR":
        case "ROLE_GIRDAWAR":
          loadDistrict();
          loadTehsil();
          break;

        case "ROLE_PATWARI": {
          loadDistrict();
          loadTehsil();

          // reopen modal every login only if not already shown in this session
          if (!alreadyShown) {
            setShowProfileModal(false);
            setTimeout(() => {
              setShowProfileModal(true);
            }, 200);
          }

          const villageId = assignedVillageIds[0];

          if (!villageId) break;

          setSelectedVillages(villageId);

          fetchKhewatByVillage(villageId);

          fetchVillageDetails(villageId);

          break;
        }

        case "ROLE_SDM": {
          loadDistrict();
          loadTehsil();

          // reopen modal every login only if not already shown in this session
          if (!alreadyShown) {
            setShowProfileModal(false);
            setTimeout(() => {
              setShowProfileModal(true);
            }, 200);
          }

          const villageId = assignedVillageIds[0];

          if (villageId) {
            setSelectedVillages(villageId);
            fetchKhewatByVillage(villageId);
            fetchVillageDetails(villageId);
          }

          break;
        }

        case "ROLE_DISTRICT_ADMIN":
          loadDistrict();
          break;

        default:
          console.warn("Unhandled role:", roleName);
      }

    } catch (error) {
      console.error("Failed to fetch User:", error);
    }
  };


  const jamabandiCount = async () => {
    try {
      const param = {
        districtId: selectedDistrict,
        tehsilId: selectedTehsils,
        villageId: selectedVillage,
      };
      // console.log("param ", param)
      const response = await axiosPrivate.post("/api/v1/get-jamabandi-count", await e(param));
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));
        // console.log(result)
        setCounts(result);
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const handleDownloadLogs = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/download-logs", null, {
        responseType: "blob",
        headers: {
          Accept: "application/octet-stream", // ensure correct response
        },
      });

      // Log raw response to confirm content
      //console.log(response);

      const disposition = response.headers["content-disposition"];
      const fileNameMatch = disposition && disposition.match(/filename="(.+)"/);
      const fileName = fileNameMatch ? fileNameMatch[1] : "catalina.out";

      const blob = new Blob([response.data], { type: "application/octet-stream" });
      const url = window.URL.createObjectURL(blob);

      const link = document.createElement("a");
      link.href = url;
      link.download = fileName;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
      window.URL.revokeObjectURL(url);
    } catch (error: any) {
      console.error("Error downloading logs:", error);
      if (error.response) console.error("Server response:", error.response);
      toast.error("Failed to download logs. Please check the console for details.");
    }
  };


  // For server-side
  const [jamabandis, setJamabandis] = useState<Jamabandi[]>([]);
  const [total, setTotal] = useState(0);
  const [pageIndex, setPageIndex] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [sorting, setSorting] = useState<SortingState>([]);
  const [filters, setFilters] = useState<ColumnFiltersState>([]);
  const [globalFilter, setGlobalFilter] = useState("");
  const [filterStatus, setFilterStatus] = useState("");
  const [isLoading, setIsLoading] = useState(false); // Track loading state for the table

  const lastBubbleKhewatRef = useRef<string | null>(null);


  useEffect(() => {
    const handler = (e: MouseEvent) => {
      const target = e.target as HTMLInputElement;
      if (
        target.tagName !== "INPUT" ||
        target.type !== "checkbox" ||
        !target.dataset.jamabandiId
      ) {
        return;
      }

      e.preventDefault();
      const id = target.dataset.jamabandiId;
      if (!id) return;

      //  console.log("Checkbox clicked → ID:", id); // ← Shows exactly which ID was clicked

      setSelectedJamabandiIds((prev) => {
        const isCurrentlyChecked = prev.includes(id);
        const newSelected = isCurrentlyChecked
          ? prev.filter((x) => x !== id)
          : [...prev, id];
        return newSelected;
      });
    };
    document.addEventListener("click", handler);
    return () => document.removeEventListener("click", handler);
  }, []);


  const handleAssignLandType = async () => {
    if (selectedJamabandiIds.length === 0) {
      alert("Please select at least one Khasra record.");
      return;
    }

    if (!selectedLandType) {
      alert("Please select a land type.");
      return;
    }

    try {
      const payload = {
        khasraIds: selectedJamabandiIds,
        landType: selectedLandType,
      };

      const response = await axiosPrivate.post("/api/v1/assign-land-type", await e(payload));

      if (response?.status === 200) {
        toast.success("Land type assigned successfully.");

        setSelectedJamabandiIds([]);
        setSelectedLandType("");

        // refresh table
        setIsLoading(true);
        getJamabandi({
          pageIndex,
          pageSize,
          sorting,
          filters,
          globalFilter,
          filterStatus,
          selectedData,
        }).then(res => {
          const processed = groupByKhasraAndKhata(
            res.data,
            setKhewatBubble,
            setIskhewatUnderProcess,
            lastBubbleKhewatRef
          );
          setJamabandis(processed);
          setTotal(res.total);
        }).finally(() => setIsLoading(false));
      }

    } catch (error) {
      console.error("Assign land type failed", error);
      alert("Failed to assign land type. Please try again.");
    }
  };

  const handleEnableEditing = async () => {
    // console.log("Selected Jamabandi IDs:", selectedJamabandiIds);
    if (selectedJamabandiIds.length === 0) {
      alert("Please select at least one Jamabandi record.");
      return;
    }

    try {
      const payload = {
        role: roles.toString(),
        jamabandiIds: selectedJamabandiIds,
        //newStatus: "JAMABANDI_REOPENED",
      };

      const response = await axiosPrivate.post("/api/v1/update-jamabandi-status", await e(payload));

      if (response?.status == 200) {
        toast.success("Jamabandi status updated");

        setSelectedJamabandiIds([]);
        // refresh table
        setIsLoading(true);
        getJamabandi({
          pageIndex,
          pageSize,
          sorting,
          filters,
          globalFilter,
          filterStatus,
          selectedData,
        }).then(res => {
          const processed = groupByKhasraAndKhata(
            res.data,
            setKhewatBubble,
            setIskhewatUnderProcess,
            lastBubbleKhewatRef
          );
          setJamabandis(processed);
          setTotal(res.total);
        }).finally(() => setIsLoading(false));

      }

    } catch (error) {
      console.error("Enable Editing failed", error);
      alert("Failed to enable editing. Please try again.");
    }
  };


  const handleVillageLocking = async (status:string,level:string,isLocked:boolean) => {

    try {
      const payload = {
        villageId:selectedVillage,
        tehsilId: "NA",
        districtId:"NA",
        status:status,
        level:level,
        isLocked:isLocked
        //newStatus: "JAMABANDI_REOPENED",
      };

      //  console.log("payload ", payload)
      const response = await axiosPrivate.post("/api/v1/lock-entity", await e(payload));

      // console.log(response)
      if (response?.status == 200) {
         const result = JSON.parse(await d(response.data));
        toast.success(result.message);
        setTimeout(() => {
          window.location.reload();
        },1000)

      }

    } catch (error) {
      console.error("Enable Editing failed", error);
      alert("Failed to enable editing. Please try again.");
    }
  };

  useEffect(() => {
    if (!selectedDistrict && !isMasterAdmin && !isSuperAdmin && !isStateAdmin) return;
    // For roles where tehsil/village may be optional
    jamabandiCount();
  }, [selectedDistrict, selectedTehsils, selectedVillage]);


  // const userFetchedRef = useRef(false);
  // useEffect(() => {
  //   if (userFetchedRef.current) return;

  //   userFetchedRef.current = true;
  //   fetchLoggedInUser();
  // }, []);

    useEffect(() => {
   fetchLoggedInUser();
      }, []);
  // For server-side
  useEffect(() => {
     if (selectedKhewat.id) {
      setIsLoading(true);
      //   setKhewatBubble(null); // reset bubble before fetch (optional)
      setIskhewatUnderProcess(false)

      getJamabandi({
        pageIndex,
        pageSize,
        sorting,
        filters,
        globalFilter,
        filterStatus,
        selectedData,
      }).then((res) => {

        const processed = groupByKhasraAndKhata(res.data, setKhewatBubble, setIskhewatUnderProcess, lastBubbleKhewatRef);
        // console.log("processed", processed)
        setJamabandis(processed);
        setTotal(res.total);
      }).catch((error) => {
        console.error("Error fetching jamabandi data:", error);
      }).finally(() => {
        setIsLoading(false);
      });
    }
  }, [pageIndex, pageSize, sorting, filters, globalFilter, selectedDistrict, selectedTehsils, selectedVillage, selectedLanguage, selectedKhewat, selectedKhata, selectedKhasra]);


  return (
    <>
      <PageMeta
        title="Jamabandi Dashboard"
        description="Dashboard for managing Jamabandi records and land mutation digitally, streamlining land record management and ensuring accurate updates."
      />

      <section>
        <InnerHeader />

        <Main>
          <div className="mb-4 flex flex-col sm:flex-row sm:items-center sm:justify-between space-y-2 sm:space-y-0">
            <h1 className="text-2xl font-bold tracking-tight sm:mb-0">
              <GreetingWithName name={auth?.name} />
            </h1>
            {isMasterAdmin && (
              <div className="flex justify-center sm:justify-end">
                <CreateAnnouncementDialog />
              </div>
            )}
          </div>

          <Tabs
            orientation="vertical"
            defaultValue="overview"
            className="space-y-4"
          >
            {/* <div className="w-full overflow-x-auto pb-2 text-right">
            <TabsList>
              <TabsTrigger value="overview">Overview</TabsTrigger>
              <TabsTrigger value="analytics" disabled>
                Analytics
              </TabsTrigger>
              <TabsTrigger value="reports" disabled>
                Reports
              </TabsTrigger>
              <TabsTrigger value="notifications" disabled>
                Notifications
              </TabsTrigger>
            </TabsList>
          </div> */}

            <TabsContent value="overview" className="space-y-4">

              {/* Counts Div */}
              <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">

                <AppTooltip content="Total Records" side="bottom" align="center">
                  <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                    <CardHeader className="flex flex-row items-center justify-between pb-2">
                      <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                        Total
                      </CardTitle>
                      <div className="bg-pink-100 dark:bg-gray-800 text-pink-600 dark:text-pink-400 p-2 rounded-full">
                        <FileText />
                      </div>
                    </CardHeader>
                    <CardContent>
                      <div className="text-3xl font-bold text-gray-900 dark:text-white">
                        {counts?.total_count}
                      </div>
                    </CardContent>
                  </Card>
                </AppTooltip>

                <AppTooltip content="Click to view approved records" side="bottom" align="center">
                  <Link
                    to="status-report?status=approved"
                    target="_blank"
                    className="block"
                  >
                    <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                      <CardHeader className="flex flex-row items-center justify-between pb-2">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Approved
                        </CardTitle>
                        <div className="bg-green-100 dark:bg-gray-800 text-green-600 dark:text-green-400 p-2 rounded-full">
                          <Check />
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-3xl font-bold text-gray-900 dark:text-white">
                          {counts?.approved_count}
                        </div>
                      </CardContent>
                    </Card>

                  </Link>
                </AppTooltip>


                <AppTooltip content="Click to view rejected records" side="bottom" align="center">
                  <Link
                    to="status-report?status=rejected"
                    target="_blank"
                    className="block"
                  >
                    <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                      <CardHeader className="flex flex-row items-center justify-between pb-2">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Rejected
                        </CardTitle>
                        <div className="bg-red-100 dark:bg-gray-800 text-red-600 dark:text-red-400 p-2 rounded-full">
                          <X />
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-3xl font-bold text-gray-900 dark:text-white">
                          {counts?.rejected_count}
                        </div>
                      </CardContent>
                    </Card>
                  </Link>
                </AppTooltip>

                <AppTooltip content="Click to view pending records" side="bottom" align="center">
                  <Link
                    to="status-report?status=pending"
                    target="_blank"
                    className="block"
                  >
                    <Card className="h-full min-h-[120px] cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300 flex flex-col justify-between">
                      <CardHeader className="flex flex-row items-center justify-between ">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Total Pending
                        </CardTitle>
                        <div className="bg-yellow-100 dark:bg-gray-800 text-yellow-600 dark:text-yellow-400 p-2 rounded-full">
                          <Info className="h-4 w-4" />
                        </div>
                      </CardHeader>

                      <CardContent className=" grid grid-cols-2 gap-6">
                        <div className="text-center">
                          <div className="text-sm text-muted-foreground">
                            Pending
                          </div>
                          <div className="text-xl font-bold text-gray-900 dark:text-white">
                            {counts?.submitted_count}
                          </div>
                        </div>

                        <div className="text-center">
                          <div className="text-sm text-muted-foreground">
                            Unfreezed
                          </div>
                          <div className="text-xl font-bold text-gray-900 dark:text-white">
                            {counts?.reopened}
                          </div>
                        </div>
                      </CardContent>
                    </Card>

                  </Link>
                </AppTooltip>

                <AppTooltip content="Click to view verified records" side="bottom" align="center">
                  <Link
                    to="status-report?status=verified"
                    target="_blank"
                    className="block"
                  >
                    <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                      <CardHeader className="flex flex-row items-center justify-between pb-2">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Verified
                        </CardTitle>
                        <div className="bg-green-100 dark:bg-gray-800 text-green-600 dark:text-green-400 p-2 rounded-full">
                          <User2 />
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-3xl font-bold text-gray-900 dark:text-white">
                          {counts?.verified_count}
                        </div>
                      </CardContent>
                    </Card>
                  </Link>
                </AppTooltip>


                <AppTooltip content="Click to view edited/submitted records" side="bottom" align="center">
                  <Link
                    to="status-report?status=edited"
                    target="_blank"
                    className="block"
                  >
                    <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                      <CardHeader className="flex flex-row items-center justify-between pb-2">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Edited/Submitted
                        </CardTitle>
                        <div className="bg-blue-100 dark:bg-gray-800 text-blue-600 dark:text-blue-400 p-2 rounded-full">
                          <PenBox />
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-3xl font-bold text-gray-900 dark:text-white">
                          {counts?.edited_count}
                        </div>
                      </CardContent>
                    </Card>
                  </Link>
                </AppTooltip>

                <AppTooltip content="Click to view re-submitted records" side="bottom" align="center">
                  <Link
                    to="status-report?status=resubmitted"
                    target="_blank"
                    className="block"
                  >
                    <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                      <CardHeader className="flex flex-row items-center justify-between pb-2">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Re-Submitted
                        </CardTitle>
                        <div className="bg-sky-100 dark:bg-gray-800 text-sky-600 dark:text-sky-400 p-2 rounded-full">
                          <Send />
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-3xl font-bold text-gray-900 dark:text-white cursor-pointer">
                          {counts?.resubmitted_count}
                        </div>
                      </CardContent>
                    </Card>
                  </Link>
                </AppTooltip>

                <AppTooltip content="Click to view clarification required records" side="bottom" align="center">
                  <Link
                    to="status-report?status=clarification"
                    target="_blank"
                    className="block"
                  >
                    <Card className="cursor-pointer bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl shadow-sm transition-colors duration-300">
                      <CardHeader className="flex flex-row items-center justify-between pb-2">
                        <CardTitle className="text-gray-700 dark:text-gray-200 text-sm font-semibold">
                          Sent For Clarification
                        </CardTitle>
                        <div className="bg-violet-100 dark:bg-gray-800 text-violet-600 dark:text-violet-400 p-2 rounded-full">
                          <BookAlert />
                        </div>
                      </CardHeader>
                      <CardContent>
                        <div className="text-3xl font-bold text-gray-900 dark:text-white cursor-pointer">
                          {counts?.clarificationrequired_count}
                        </div>
                      </CardContent>
                    </Card>
                  </Link>
                </AppTooltip>
              </div>

              {/* Main heading & Datatable rendering */}
              <div className="grid grid-cols-1 gap-4">
                <Card className="col-span-1 lg:col-span-4">
                  <CardContent className="pl-2">
                    <Main>
                      {/* Top Header NEW */}
                      <div className="mb-4 flex flex-col md:flex-row md:items-center md:justify-between gap-4">

                        {/* Heading + Language Dropdown on mobile */}
                        <div className="flex justify-between items-center w-full md:w-auto">
                          <div>
                            <h2 className="text-2xl font-bold tracking-tight">Jamabandi</h2>
                            <p className="text-muted-foreground">Manage jamabandi here.</p>
                            {isMasterAdmin && (
                              <a href="#" target="_self">
                                <button
                                  className="btn table-btn btn-xs mt-1"
                                  style={{ background: "red", color: "white" }}
                                  onClick={handleDownloadLogs}
                                >
                                  Download Logs
                                </button>
                              </a>
                            )}

                          </div>

                          {/* Language dropdown visible only on small screens */}
                          <div className="md:hidden">
                            <LanguageDropdownButton
                              selectedLanguage={selectedLanguage}
                              setSelectedLanguage={setSelectedLanguage}
                              setSelectedData={setSelectedData}
                            />
                          </div>
                        </div>

                        {/* District / Tehsil / Village Selects + Language dropdown on md+ */}
                        <div className="flex flex-col sm:flex-row sm:flex-wrap gap-3 items-center">

                          {/* District */}
                          <Select
                            value={selectedDistrict}
                            onValueChange={(value) => {
                              setSelectedVillages("");
                              setSelectedTehsils("");
                              // Reset dependent selections
                              setSelectedKhewat({ id: "", no: "" });   // ✅ Reset Khewat
                              setSelectedKhata({ id: "", no: "" });    // ✅ Reset Khata
                              setSelectedKhasra({ id: "", no: "" });   // ✅ Reset Khasra

                              setSelectedData((prev) => ({
                                ...prev,
                                village: "",
                                khewat: "",
                                khata: "",
                                khasra: "",
                              }));

                              setSelectedDistrict(value);
                              fetchTehsil(value);
                            }}
                            disabled={isTehsildar || isPatwari || isNaibTehsildar || isDistrictAdmin}
                          >
                            <SelectTrigger className="w-full sm:w-48">
                              <SelectValue placeholder="Select District" />
                            </SelectTrigger>
                            <SelectContent>
                              {districts.map((district) => (
                                <SelectItem
                                  key={district.distId}
                                  value={district.distId.toString()}
                                >
                                  {district.distNameE} / {district.distNameU}
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>

                          {/* Tehsil */}
                          <Select
                            value={selectedTehsils}
                            onValueChange={(value) => {
                              setSelectedTehsils(value);
                              setSelectedVillages("");
                              // Reset dependent selections
                              setSelectedKhewat({ id: "", no: "" });   // ✅ Reset Khewat
                              setSelectedKhata({ id: "", no: "" });    // ✅ Reset Khata
                              setSelectedKhasra({ id: "", no: "" });   // ✅ Reset Khasra

                              setSelectedData((prev) => ({
                                ...prev,
                                village: "",
                                khewat: "",
                                khata: "",
                                khasra: "",
                              }));

                              fetchVillages(value);

                            }}
                            disabled={isTehsildar || isPatwari || isNaibTehsildar}
                          >
                            <SelectTrigger className="w-full sm:w-48">
                              <SelectValue placeholder="Select Tehsil" />
                            </SelectTrigger>
                            <SelectContent>
                              {tehsils.map((teh) => (
                                <SelectItem
                                  key={teh.tehId}
                                  value={teh.tehId.toString()}
                                >
                                  {teh.tehNameE} / {teh.tehNameU}
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>

                          {/* Village */}
                          <Select
                            value={selectedVillage}
                            onValueChange={(value) => {
                              setSelectedVillages(value);

                              // Reset dependent selections
                              setSelectedKhewat({ id: "", no: "" });   // ✅ Reset Khewat
                              setSelectedKhata({ id: "", no: "" });    // ✅ Reset Khata
                              setSelectedKhasra({ id: "", no: "" });   // ✅ Reset Khasra

                              setSelectedData((prev) => ({
                                ...prev,
                                village: value,
                                khewat: "",
                                khata: "",
                                khasra: "",
                              }));

                               fetchKhewatByVillage(value);
                              fetchVillageDetails(value);

                              setFilters((oldFilters) => {
                                const currentFilters = Array.isArray(oldFilters) ? oldFilters : [];
                                const withoutVillage = currentFilters.filter((f) => f.id !== "village");
                                return [...withoutVillage, { id: "village", value }];
                              });
                            }}
                            disabled={isPatwari}
                          >
                            <SelectTrigger className="w-full sm:w-48">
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

                          {/* Khewat */}
                          <div>
                            {/* <Label>Khewat Number</Label> */}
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
                                setSelectedData((prev) => ({
                                  ...prev,
                                  khewat: option.value.toString(),
                                  khata: "",
                                  khasra: ""
                                }));
                                fetchKhataByKhewat(option.value.toString()); // Fetch Khata data based on Khewat ID
                                setSelectedKhata({ id: "", no: "" }); // Reset Khata selection
                                setSelectedKhasra({ id: "", no: "" }); // Reset Khasra selection
                              }}
                              placeholder="Select Khewat Number"
                              className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                              classNamePrefix="react-select"
                              menuPlacement="auto"
                            />
                          </div>
                          {/* Khata */}
                          <div>
                            {/* <Label>Khata Number</Label> */}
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
                                setSelectedData((prev) => ({
                                  ...prev,
                                  khata: option.value.toString(),
                                  khasra: ""
                                }));
                                fetchKhasraByKhata(option.value.toString()); // Fetch Khasra data based on Khata ID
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
                            {/* <Label>Khasra Number</Label> */}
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
                                setSelectedKhasra({ id: option.value, no: option.label });
                                setSelectedData((prev) => ({
                                  ...prev,
                                  khasra: option.value.toString(),
                                }));
                              }}
                              placeholder="Select Khasra Number"
                              className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                              classNamePrefix="react-select"
                              menuPlacement="auto"
                            />
                          </div>

                          {/* Language dropdown visible only on md and up */}
                          {/* <div className="hidden md:block self-start">
                          <LanguageDropdownButton
                            selectedLanguage={selectedLanguage}
                            setSelectedLanguage={setSelectedLanguage}
                            setSelectedData={setSelectedData}
                          />
                        </div> */}

                          {iskhewatUnderProcess && (
                            <div className="w-full flex justify-center">
                              <Label className="text-red-500">
                                The selected khewat is under mutation
                              </Label>
                            </div>
                          )}

                        </div>
                      </div>

                      <div className="-mx-4 flex-1 overflow-auto px-4 py-1 lg:flex-row lg:space-y-0 lg:space-x-12">
                        {/* {selectedVillage && <ServerSideDataTable fetchData={fetchJamabandi} testFilter={selectedData} />} */}
                        <div className="mb-3 flex flex-wrap items-center gap-3">
                          {(isVillageFreezed || (selectedVillage && (isSuperAdmin || isMasterAdmin))) &&
                            <div className="flex items-center gap-2">
                              <ExportButton
                                reportKey="JAMABANDI"
                                format="EXCEL"
                                filters={{ village: selectedVillage }}
                                apiEndPoint={"/api/v1/get-jamabandi"}
                              />
                              <ExportButton
                                reportKey="JAMABANDI"
                                format="PDF"
                                filters={{ village: selectedVillage }}
                                apiEndPoint={"/api/v1/get-jamabandi"}
                              />
                            </div>
                          }
                          {isTehsildar && (
                            <Button
                              className="inline-flex items-center gap-2 rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50 hover:text-gray-900 focus:outline-none focus:ring-2 focus:ring-gray-300"
                              onClick={handleEnableEditing}
                            >
                              Approve
                            </Button>
                          )}

                          {/* Note: Patwari role does not have the "Assign Land" button as per the original code, but the code is left here for reference if needed in the future.*/}
                          {/* {isPatwari && (
                            <div className="flex items-center gap-2">
                               
                              <Select value={selectedLandType} onValueChange={setSelectedLandType}>
                                <SelectTrigger className="w-40 text-sm border-gray-300">
                                  <SelectValue placeholder="Select Land Type" />
                                </SelectTrigger>
                                <SelectContent>
                                  <SelectItem value="STATE_LAND">State Land</SelectItem>
                                  <SelectItem value="PRIVATE_LAND">Private Land</SelectItem>
                                  <SelectItem value="COMMON_LAND">Common Land</SelectItem>
                                  <SelectItem value="OTHERS">Others</SelectItem>
                                </SelectContent>
                              </Select>

                              <Button
                                className="inline-flex items-center gap-2 rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50 hover:text-gray-900 focus:outline-none focus:ring-2 focus:ring-gray-300"
                                onClick={handleAssignLandType}
                              >
                                Assign Land
                              </Button>
                            </div>
                          )} */}

                          {isDistrictAdmin && !iskhewatUnderProcess && (
                            <Button
                              className="inline-flex items-center gap-2 rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50 hover:text-gray-900 focus:outline-none focus:ring-2 focus:ring-gray-300"
                              onClick={handleEnableEditing}
                            >
                              Unfreeze
                            </Button>
                          )}
                          {isNaibTehsildar && (
                            <Button
                              className="inline-flex items-center gap-2 rounded-md border border-gray-300 bg-white px-3 py-1.5 text-sm font-medium text-gray-700 shadow-sm hover:bg-gray-50 hover:text-gray-900 focus:outline-none focus:ring-2 focus:ring-gray-300"
                              onClick={handleEnableEditing}
                            >
                              Verify
                            </Button>
                          )}

                          {isAllMutApproved &&  ["DRAFT","UNLOCKED"].includes(villageStatus) && isVillageFreezed &&
                            <div>
                              <Button
                                
                                onClick={()=>handleVillageLocking("LOCKED","VILLAGE",true)}
                                variant="destructive"
                              >
                                Lock Village
                              </Button>
                            </div>
                          }
                        </div>
                        {selectedKhewat.id && (
                          <DataTable
                            columns={jamabandiColumnsWithSelect(chkRole, selectedJamabandiIds, villageStatus)}
                            //columns={jamabandiColumnsWithSelect(isTehsildar)}
                            data={jamabandis}
                            pageCount={Math.ceil(total / pageSize)}
                            totalRows={total}
                            state={{
                              sorting,
                              columnFilters: filters,
                              globalFilter,
                            }}
                            isPaginated={false}
                            isLoading={isLoading} // Set the loading state here
                            onSortingChange={setSorting}
                            onColumnFiltersChange={setFilters}
                            onGlobalFilterChange={setGlobalFilter}
                            manualPagination
                            manualSorting
                            manualFiltering
                            pageIndex={pageIndex}
                            pageSize={pageSize}
                            onPaginationChange={({ pageIndex, pageSize }) => {
                              setPageIndex(pageIndex);
                              setPageSize(pageSize);
                            }}
                          />
                        )}
                      </div>

                      {khewatBubble && (
                        <motion.div
                          drag
                          dragMomentum={false}
                          whileHover={{ scale: 1.08 }}
                          whileTap={{ scale: 0.95 }}
                          className="fixed bottom-6 right-6
                            backdrop-blur-md bg-gradient-to-r from-indigo-500/90 to-blue-500/90
                            text-white px-6 py-4 rounded-2xl shadow-xl z-50
                            flex flex-col sm:flex-row items-center gap-2 sm:gap-3
                            cursor-move select-none border border-white/20"
                          style={{
                            boxShadow: "0 8px 20px rgba(59, 130, 246, 0.4)",
                          }}
                        >
                          <div className="flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-2 text-sm font-medium">
                            {khewatBubble.no && (
                              <span className="text-white/90 font-semibold tracking-wide">
                                🏡 Khewat&nbsp;
                                <span className="font-bold text-white">{khewatBubble.no}</span>
                              </span>
                            )}
                            <span className="hidden sm:inline text-white/70">•</span>
                            <div className="flex items-center gap-2">
                              <span className="bg-white/20 rounded-full px-3 py-1 text-xs font-semibold">
                                Marla: <span className="text-white">{khewatBubble.marla.toFixed(2)}</span>
                              </span>
                              <span className="bg-white/20 rounded-full px-3 py-1 text-xs font-semibold">
                                Kanal: <span className="text-white">{khewatBubble.kanal.toFixed(2)}</span>
                              </span>
                            </div>
                          </div>
                        </motion.div>
                      )}

                    </Main>
                  </CardContent>
                </Card>
              </div>
            </TabsContent>
          </Tabs>
        </Main>
      </section>
      <UsersActionDialog 
        open={showProfileModal} 
        onOpenChange={(open) => {
          setShowProfileModal(open);
          if (!open) {
            sessionStorage.setItem("dashboardPopupShown", "true");
          }
        }} 
        isProfileEdit={true}
      />
    </>
  );
};

export default Dashboard;
