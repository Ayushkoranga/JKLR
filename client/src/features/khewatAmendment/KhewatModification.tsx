/* eslint-disable @typescript-eslint/no-explicit-any */
import { useEffect, useState } from "react";
import DocumentTitle from "@/components/DocumentTitle";
import { InnerHeader } from "@/components/layout/structure/InnerHeader";
import { Main } from "@/components/layout/main";

import {
  Select,
  SelectTrigger,
  SelectValue,
  SelectContent,
  SelectItem,
} from "@/components/ui/select";

import { Card, CardContent } from "@/components/ui/card";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";

// TYPES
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

const KhewatModification = () => {
  const [districts, setDistricts] = useState<District[]>([]);
  const [selectedDistrict, setSelectedDistrict] = useState<string>("");

  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [selectedTehsil, setSelectedTehsil] = useState<string>("");

  const [villages, setVillages] = useState<Village[]>([]);
  const [selectedVillage, setSelectedVillage] = useState<string>("");

  // ✅ NEW: KHEWAT STATE
  const [khewatDropdown, setKhewatDropdown] = useState<any[]>([]);
  const [selectedKhewatId, setSelectedKhewatId] = useState<string>("");

  // ---------------- API ----------------

  const fetchLoggedInUser = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status === 200) {
        const result = JSON.parse(await d(response.data));

        const districtId = result.districtId?.toString() || "";
        const tehsilId = result.tehsilId?.toString() || "";

        const assignedVillageIds = result.assignedVillages.map(
          (v: any) => v.villageId?.toString()
        );

        setSelectedDistrict(districtId);
        setSelectedTehsil(tehsilId);
        setSelectedVillage(assignedVillageIds[0]);
      }
    } catch (error) {
      console.error("Failed to fetch user:", error);
    }
  };

  const fetchDistricts = async () => {
    try {
      const res = await axiosPrivate.post("/api/v1/get-districts");
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setDistricts(result);
      }
    } catch (err) {
      console.error(err);
    }
  };

  const fetchTehsils = async (districtId: string) => {
    try {
      const res = await axiosPrivate.post(
        "/api/v1/get-tehsil-by-district",
        await e({ district: districtId })
      );
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setTehsils(result);
      }
    } catch (err) {
      console.error(err);
    }
  };

  const fetchVillages = async (tehsilId: string) => {
    try {
      const res = await axiosPrivate.post(
        "/api/v1/get-village-by-tehsil",
        await e({ tehsil: tehsilId })
      );
      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setVillages(result);
      }
    } catch (err) {
      console.error(err);
    }
  };

  // ✅ NEW: FETCH KHEWAT
  const fetchKhewatByVillage = async (villageId: string) => {
    try {
      const res = await axiosPrivate.post(
        "/api/v1/get-khewat-by-village",
        await e({ villageId })
      );

      if (res?.status === 200) {
        const result = JSON.parse(await d(res.data));
        setKhewatDropdown(result || []);
      }
    } catch (err) {
      console.error("Failed to fetch khewat:", err);
      setKhewatDropdown([]);
    }
  };

  // ---------------- EFFECTS ----------------

  useEffect(() => {
    fetchLoggedInUser();
  }, []);

  useEffect(() => {
    fetchDistricts();
  }, []);

  useEffect(() => {
    if (selectedDistrict) fetchTehsils(selectedDistrict);
  }, [selectedDistrict]);

  useEffect(() => {
    if (selectedTehsil) fetchVillages(selectedTehsil);
  }, [selectedTehsil]);

  // ✅ LOAD KHEWAT WHEN VILLAGE SET
  useEffect(() => {
    if (selectedVillage) {
      fetchKhewatByVillage(selectedVillage);
      setSelectedKhewatId(""); // reset
    }
  }, [selectedVillage]);

  // ---------------- UI ----------------

  return (
    <>
      <DocumentTitle title="Khewat Modification" />

      <section>
        <InnerHeader />

        <Main>
          {/* HEADER */}
          <div className="mb-4">
            <h1 className="text-2xl font-bold">
              Khewat Modification
            </h1>
            <p className="text-muted-foreground">
              Modify existing Khewat records
            </p>
          </div>

          {/* LOCATION FILTER */}
          <Card className="rounded-xl">
            <CardContent>
              {/* ✅ UPDATED GRID (4 columns now) */}
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">

                {/* District */}
                <div>
                  <label className="text-sm font-medium mb-1 block">
                    District
                  </label>
                  <Select value={selectedDistrict} disabled>
                    <SelectTrigger>
                      <SelectValue placeholder="Select District" />
                    </SelectTrigger>
                    <SelectContent>
                      {districts.map((d) => (
                        <SelectItem key={d.distId} value={d.distId.toString()}>
                          {d.distNameE} / {d.distNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* Tehsil */}
                <div>
                  <label className="text-sm font-medium mb-1 block">
                    Tehsil
                  </label>
                  <Select value={selectedTehsil} disabled>
                    <SelectTrigger>
                      <SelectValue placeholder="Select Tehsil" />
                    </SelectTrigger>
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
                  <label className="text-sm font-medium mb-1 block">
                    Village
                  </label>
                  <Select value={selectedVillage} disabled>
                    <SelectTrigger>
                      <SelectValue placeholder="Select Village" />
                    </SelectTrigger>
                    <SelectContent>
                      {villages.map((v) => (
                        <SelectItem key={v.villId} value={v.villId.toString()}>
                          {v.villNameE} / {v.villNameU}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                {/* ✅ NEW: KHEWAT DROPDOWN */}
                <div>
                  <label className="text-sm font-medium mb-1 block">
                    Khewat
                  </label>
                  <Select
                    value={selectedKhewatId}
                    onValueChange={(value) => setSelectedKhewatId(value)}
                    disabled={!selectedVillage}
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

              </div>
            </CardContent>
          </Card>

          {/* FUTURE SECTION */}
          <div className="mt-6">
            <p className="text-sm text-muted-foreground">
              Next: Load selected Khewat data & allow modification
            </p>
          </div>
        </Main>
      </section>
    </>
  );
};

export default KhewatModification;