"use client";

import React, { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { z, ZodError } from "zod";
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
import type { AuthType } from "@/context/AuthProvider";
import useAuth from "@/hooks/useAuth";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";

interface BacklogMutationFormProps {
    districtId: string;
    tehsilId: string;
    villageId: string;
    // NEW for Edit mode
    // mode?: "add" | "edit";
    // initialData?: any;
    mutationRecord?: any
    onSuccess?: () => void;

}

export default function BacklogInheritanceMutationForm({
    districtId,
    tehsilId,
    villageId,
    onSuccess,
    // mode = "add",
    // initialData = null,
    mutationRecord
}: BacklogMutationFormProps) {

    const { auth } = useAuth() as { auth: AuthType };
    const roles = auth?.roles ?? [];
    const isTehsildar = roles.includes("ROLE_TEHSILDAR");
    const isPatwari = roles.includes("ROLE_PATWARI");
    const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");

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

    type Caste = {
        casteid: string;
        castename: string;
    };

    type SelectOption = {
        value: string;
        label: string;
    };

    type Khewat = {
        id: string;
        no: string;
    };

    // Create hooks & map types
    const [khewat, setKhewat] = useState<Khewats[]>([]);
    // const [selectedKhewat, setSelectedKhewat] = useState<{
    //     id: string | number;
    //     no: string;
    // }[]>([{ id: "", no: "" }]);

    const [selectedKhewat, setSelectedKhewat] = useState<
        { id: string | number; no: string }[]
    >([]);

    const [mutType, setMutType] = useState<MutationTypes[]>([]);
    const [selectedMutType, setSelectedMutType] = useState<{
        id: string | number;
        no: string;
    }>({ id: "", no: "" });

    const [mutationStatus, setMutationStatus] = useState("")

    const [caste, setCaste] = useState<Caste[]>([]);

    const [khewatErrorMsg, setKhewatErrorMsg] = useState("")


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
                setKhewat(result);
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
        } catch (err) {
            console.error("Options fetch failed", err);
        }
    };

    useEffect(() => {
        //     if(!isPatwari)
        //   setIsSubmitted(true)

        fetchKhewatByVillage();
        fetchOptions();
        fetchCasteData();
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

    const [isSubmitted, setIsSubmitted] = useState(false);
    const [errors, setErrors] = useState<{ [key: string]: string }>({});

    const handleMutationEntrySubmit = async (
        ee: React.FormEvent<HTMLFormElement>
    ) => {
        ee.preventDefault();
        setErrors({}); // Clear previous errors

        try {
            // Collect form data
            const formData = new FormData(ee.currentTarget);
            const mutation_number = formData.get("mutation_number")?.toString() || "";
            const mutation_date = formData.get("mutation_date")?.toString() || "";
            const mutation_type = selectedMutType.id?.toString() || "";
            // const patwari_name = formData.get("patwari_name")?.toString() || "";

            //  const action = mutationRecord !== "" ? "UPDATE" : "SAVE";
            //  console.log("Button Action =>", action);

             const submitter = (ee.nativeEvent as SubmitEvent).submitter as HTMLButtonElement;
             const action = submitter?.value; // e.g. MUTATION_APPROVED

            // Build Zod validation object
            const validationData = {
                khewat_id: selectedKhewat.map(k => k.id).join(","), // "1,2,3"
                strTypeSelected: strTypeSelected,
                owner_str_label: selectedOwners?.label || "",
               // kast_str_label: selectedCultivators?.label || "",
                kast_str_label: selectedCultivators?.value || "",
                //khata_id: selectedKhata.id?.toString() || "",
                khata_id: selectedKhata.map(k => k.id).filter(id => String(id).trim() !== "").join(","),
                officer_remark: officerRemark || "",
                mutation_number,
                mutation_date,
                mutation_type,
                // patwari_name,
                owners,
            };

            // Validate with Zod schema
            const result = mutationSchema.safeParse(validationData);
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


            const khewatNos = selectedKhewat
                .map((row: any) => row?.no ?? "")
                .filter((str: string) => str.trim() !== "")
                .join(",");

            const khewatIds = selectedKhewat
                .map((row: any) => row?.id ?? "")
                .filter((str: string) => str.trim() !== "")
                .join(",");

            const newOwnerString = getOwnerString();
            // console.log("newOwnerString =>", newOwnerString, "oldOwnerString =>", originalOwnerString, "  selectedOwners?.label =>", selectedOwners?.label);
            // const updatedOwnerString = originalOwnerString.replace(selectedOwners?.label || "", newOwnerString);
            // const updatedKastString = originalKastString.replace(selectedCultivators?.label || "", newOwnerString);

            const updatedOwnerString = originalOwnerString.replace(
                new RegExp(`${selectedOwners?.label}[^,]*`),
                newOwnerString
            );
            
            const updatedKastString = originalKastString.replace(
                new RegExp(`${selectedCultivators?.value}[^,]*`),
                newOwnerString
            );

            // All validations passed, prepare data for submission
            formData.append("owner_selected_str", ['Owner_str', 'Both'].includes(strTypeSelected) ? selectedOwners?.label || "" : "");
            //formData.append("kast_selected_str", ['Kast_str', 'Both'].includes(strTypeSelected) ? selectedCultivators?.label || "" : "");
            formData.append("kast_selected_str", ['Kast_str', 'Both'].includes(strTypeSelected) ? selectedCultivators?.value || "" : "");
            // formData.append("old_khata_id", selectedCultivators?.value || "");
            // formData.append("old_khata_no", selectedKhata?.no || "");
            const khataIds = selectedKhata.map(k => k.id).filter(id => String(id).trim() !== "").join(",");
            const khataNos = selectedKhata.map(k => k.no).filter(no => no.trim() !== "").join(",");
            formData.append("old_khata_id", khataIds);
            formData.append("old_khata_no", khataNos);

            formData.append("new_owners", newOwnerString);
            formData.append("updation_string", strTypeSelected);

            const data = Object.fromEntries(formData.entries());
            data["old_khewat_id"] = khewatIds;
            data["old_khewat_no"] = khewatNos;
            data["mutation_type"] = selectedMutType.no;
            data["mut_type_id"] = selectedMutType.id.toString();

            data["district_id"] = districtId;
            data["tehsil_id"] = tehsilId;
            data["village_id"] = villageId;
            // data["updated_owner_str"] = ['Owner_str', 'Both'].includes(strTypeSelected) ? originalOwnerString + "," + newOwnerString : "";
            // data["updated_kast_str"] = ['Kast_str', 'Both'].includes(strTypeSelected) ? originalKastString + "," + newOwnerString : "";
            // console.log("updatedOwnerString", updatedOwnerString);
            data["updated_owner_str"] = ['Owner_str', 'Both'].includes(strTypeSelected) ? updatedOwnerString : "";
            data["updated_kast_str"] = ['Kast_str', 'Both'].includes(strTypeSelected) ? updatedKastString : "";
            data["new_owner_objects"] = JSON.stringify(owners);
            data["mutation_nature"] = "INHERITANCE";

            data["status"] = action;

            if (mutationRecord !== "") {
                data["mutation_id"] = mutationRecord?.id;

            }

            const ownerSeller = selectedOwners?.label || "";
            //const kastSeller = selectedCultivators?.label || "";
            const kastSeller = selectedCultivators?.value || "";

            const seller = strTypeSelected == "Both" ? ownerSeller + "," + kastSeller : (strTypeSelected == "Owner_str" ? ownerSeller : kastSeller);
            data["seller"] = seller;
            data["buyer"] = newOwnerString;
            //  data["btn_action"] = action;


            // if (['Kast_str', 'Both'].includes(strTypeSelected)) {
            const consolidateShare = sumShares(owners)
            if (consolidateShare != 1 && action != "MUTATION_CLARIFICATION_REQUIRED") {
                toast.error("Sum of shares of new owners should be equal to 1")
                return;
            }
            // }

            // if (['Owner_str', 'Both'].includes(strTypeSelected) && selectedOwners) {
            //     const original = parseAreaFromOwnerString(selectedOwners.label);
            //     const originalSqFt = toSqFt(original.kanal, original.marla, original.foot);
            //     const newTotalSqFt = getTotalNewOwnerArea();

            //     if (newTotalSqFt > originalSqFt) {
            //         toast.error("Total area of new owners exceeds the original owner's area");
            //         return;
            //     }
            // }


            // console.log("data", data)
            try {

                setIsSubmitted(true); // disable form immediately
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
                if (error.response && error.response.status === 429) {
                    toast.error(error?.response.data);
                } else {
                    toast.error(error, {
                        description: "Something went wrong."
                    });
                }
            }
        } catch (err: any) {
            toast.error("Something went wrong!");
        }
    };

    type OwnerShare = {
        share: string | number | null | undefined;
    };

    const parseAreaFromOwnerString = (label: string): { kanal: number; marla: number; foot: number } => {
        const kanal = parseInt(label.match(/(\d+)\s*kanal/i)?.[1] ?? "0");
        const marla = parseInt(label.match(/(\d+)\s*(marla|marala)/i)?.[1] ?? "0");
        const foot = parseInt(label.match(/(\d+)\s*(marabba|maraba|sqft)/i)?.[1] ?? "0");
        return { kanal, marla, foot };
    };

    const toSqFt = (kanal: number, marla: number, foot: number): number => {
        return (kanal * 20 * 272.25) + (marla * 272.25) + foot;
    };

    const getTotalNewOwnerArea = (): number => {
        return owners.reduce((total, o) => {
            return total + toSqFt(
                Number(o.area_kanal) || 0,
                Number(o.area_marla) || 0,
                Number(o.marabba_foot) || 0
            );
        }, 0);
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

    type OptionType = {
        value: string | number;
        label: string;
    };


    // ---------- ownerSchema ----------
    const ownerSchema = z.object({
        name: z.string()
            .trim()
            .min(1, "Please enter owner name")
            .regex(/^[\p{L}\s]+$/u, "Owner name can't be empty and must contain letters only"),

        relation: z.enum(["S/o", "D/o", "W/o", "Others"]),

        other_relation: z.string()
            .trim()
            .optional(),

        parentage: z.coerce.string()
            .trim()
            .min(1, "Please enter parentage"),
        //.regex(/^\d+(\.\d+)?$/, "Parentage can't be empty and must contain only digits"),

        caste_name: z.coerce.string()
            .trim()
            .min(1, "Please select caste"),

        address: z.string()
            .trim()
            .min(1, "Please enter address"),

        // share: z.string()
        //     .trim()
        //     .min(1, "Please enter share (e.g., 1/2)")
        //     .regex(/^\d+\/\d+$/, "Share must be in format(eg. 1/2)")
        //     .refine((val) => {
        //         if (val === "" || !/^\d+\/\d+$/.test(val)) return true;
        //         const [numStr, denStr] = val.split("/");
        //         const num = Number(numStr);
        //         const den = Number(denStr);
        //         return num >= 1 && den >= 1 && den <= 9999 && num <= den;
        //     }, {
        //         message: "Invalid share entered"
        //     })
        share: z.string().trim().optional().default(""),
        area_kanal: z.coerce.number().min(0, "Area in kanal can't be negative").optional().default(0),
        area_marla: z.coerce.number().min(0, "Area in marla can't be negative").max(19).optional().default(0),
        marabba_foot: z.coerce.number().min(0, "Marabba foot can't be negative").max(271).optional().default(0),


    })
        .superRefine((o, ctx) => {
            if (o.relation === "Others" && (!o.other_relation || o.other_relation === "")) {
                ctx.addIssue({
                    path: ["other_relation"],
                    code: z.ZodIssueCode.custom,
                    message: "Please enter owner relation",
                });
            }
        });


    // ---------- mutationSchema () ----------
    // Base schema without refinements
    const mutationBaseSchema = z.object({
        khewat_id: z.string().min(1, "Please select Khewat number"),
        strTypeSelected: z.enum(["Owner_str", "Kast_str", "Both"]),

        owner_str_label: z.string().optional().transform((s) => (s ? s.trim() : "")),
        khata_id: z.string().optional().transform((s) => (s ? s.trim() : "")),
        kast_str_label: z.string().optional().transform((s) => (s ? s.trim() : "")),

        mutation_number: z.string()
            .trim()
            .min(1, "Please enter mutation number")
            .regex(/^[\p{L}\p{N} ]+$/u, "Mutation number can't be empty."),
        mutation_date: z.string().min(1, "Please enter mutation date").trim(),
        mutation_type: z.string().min(1, "Please select mutation type").trim(),

        // patwari_name: z.string()
        //     .trim()
        //     .min(1, "Please enter patwari name")
        //     .regex(/^[\p{L}\s]+$/u, "Patwari name can't be empty and must contain letters only"),

        officer_remark: z.string().trim().min(1, "Please enter remark"),

        owners: z.array(ownerSchema).min(1, "Please add at least one owner"),
    });

    // const mutationSchema = mutationBaseSchema.superRefine((data, ctx) => {
    //     if (['Owner_str', 'Both'].includes(data.strTypeSelected)) {
    //         if (!data.owner_str_label) {
    //             ctx.addIssue({
    //                 path: ["owner_str_label"],
    //                 code: z.ZodIssueCode.custom,
    //                 message: "Please select owner name",
    //             });
    //         }
    //     }

    //     if (['Kast_str', 'Both'].includes(data.strTypeSelected)) {
    //         if (!data.khata_id) {
    //             ctx.addIssue({
    //                 path: ["khata_id"],
    //                 code: z.ZodIssueCode.custom,
    //                 message: "Please select khata number",
    //             });
    //         }
    //         if (!data.kast_str_label) {
    //             ctx.addIssue({
    //                 path: ["kast_str_label"],
    //                 code: z.ZodIssueCode.custom,
    //                 message: "Please select cultivator",
    //             });
    //         }
    //     }

    // });

    const mutationSchema = mutationBaseSchema.superRefine((data, ctx) => {
        if (['Owner_str', 'Both'].includes(data.strTypeSelected)) {
            if (!data.owner_str_label) {
                ctx.addIssue({
                    path: ["owner_str_label"],
                    code: z.ZodIssueCode.custom,
                    message: "Please select owner name",
                });
            }
        }

        if (['Kast_str', 'Both'].includes(data.strTypeSelected)) {
            if (!data.khata_id) {
                ctx.addIssue({
                    path: ["khata_id"],
                    code: z.ZodIssueCode.custom,
                    message: "Please select khata number",
                });
            }
            if (!data.kast_str_label) {
                ctx.addIssue({
                    path: ["kast_str_label"],
                    code: z.ZodIssueCode.custom,
                    message: "Please select cultivator",
                });
            }

            // ← Share validation belongs HERE
            data.owners?.forEach((owner: any, i: number) => {
                const val = owner.share ?? "";
                if (!val || !/^\d+\/\d+$/.test(val)) {
                    ctx.addIssue({
                        path: ["owners", i, "share"],
                        code: z.ZodIssueCode.custom,
                        message: !val ? "Please enter share (e.g., 1/2)" : "Share must be in format (e.g., 1/2)",
                    });
                    return;
                }
                const [numStr, denStr] = val.split("/");
                const num = Number(numStr);
                const den = Number(denStr);
                if (!(num >= 1 && den >= 1 && den <= 9999 && num <= den)) {
                    ctx.addIssue({
                        path: ["owners", i, "share"],
                        code: z.ZodIssueCode.custom,
                        message: "Invalid share entered",
                    });
                }
            });
        }
    });

    const mutationPartialSchema = mutationBaseSchema.partial();

    // reuse your keyMap and zodErrorToUIErrors (ensure they exist inside component scope)
    const keyMap: { [k: string]: string } = {
        khewat_id: "khewat_number",
        owner_str_label: "owner_name",
        khata_id: "khata_number",
        kast_str_label: "cultivator_name",
        mutation_number: "mutation_number",
        mutation_date: "mutation_date",
        mutation_type: "mutation_type",
        //   patwari_name: "patwari_name",
        officer_remark: "officer_remark"
    };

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


    function validateOwnerFieldLive(index: number, field: string, value: any) {
        //  console.log("field ",field,"  value ",value)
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


    // validations end here 


    // key disabled function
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

                // 5. Block denominator > 9999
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


    const [ownerOptions, setOwnerOptions] = useState<{ label: string; value: string }[]>([]);
    const [selectedOwners, setSelectedOwners] = useState<{ label: string; value: string } | null>(null);
    const [cultivatorOptions, setCultivatorOptions] = useState<{ label: string; value: string }[]>([]);
    const [selectedCultivators, setSelectedCultivators] = useState<{ label: string; value: string } | null>(null);
    const [originalOwnerString, setOriginalOwnerString] = useState("");
    const [originalKastString, setOriginalKastString] = useState("");
    const [iskhewatUnderProcess, setIskhewatUnderProcess] = useState(false);


    const handleKhewatChange = async (khewatId: Array<number | string>, preselectOwner?: string | null) => {
        try {
            const param = { villageId, khewatId };
            // console.log("handleKhewatChange", param)
            const response = await axiosPrivate.post("/api/v1/get-khewat-data-by-khewat-id", await e(param));
            //  console.log("handleKhewatChange", JSON.parse(await d(response.data)))
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                
                 const hasUnderProcess = result?.some(
                (item: any) => item?.khewat_status === "JAMABANDI_UNDER_PROCESS"
                 );
                if (hasUnderProcess) {
                    setIskhewatUnderProcess(true)
                    setKhewatErrorMsg("The selected khewat record is under modification.")

                } else {
                    // setIskhewatUnderProcess(false)
                    // setKhewatErrorMsg("")
                    isKhewatUnderProcessForMutation(khewatId.toString())
                }
                const ownerStr = result
                    .map((row: any) => row?.owner_str ?? "")
                    .filter((str: string) => str.trim() !== "")
                    .join("|");

                setOriginalOwnerString(ownerStr);
                //  console.log("result ",result)
                const parsedOptions = ownerStr
                     .split(/[|,]/) 
                    .map((item: any) => item.trim())
                    .filter((item: any) => item !== "")
                    .map((item: any) => ({ label: item, value: item }));

                //   console.log("ownerStr ", ownerStr)
                // const parsedOptions = ownerStr
                //     .split(/[|,]/)
                //     .map((item: any) => item.trim())
                //     .filter((item: any) => item !== "")
                //     .map((item: any) => {
                //         const name = item.split(/\d/)[0].trim(); // take text before first number
                //         return { label: name, value: name };
                //     });

                setOwnerOptions(parsedOptions);

                if (preselectOwner) {
                    const found = parsedOptions.find((o: { label: string; }) => o.label === preselectOwner);
                    setSelectedOwners(found ?? { label: preselectOwner, value: preselectOwner });
                } else {
                    setSelectedOwners(null);
                }

                // isKhewatUnderProcessForMutation(khewatId.toString())
            }
        } catch (error) {
            console.error("Failed to fetch khewat data:", error);
        }
    };

    // const handleKhataChange = async (khataId: string | number, preselectCultivator?: string | null) => {
    //     try {
    //         const param = { villageId, khataId };
    //         const response2 = await axiosPrivate.post("/api/v1/get-khata-by-khata-id", await e(param));
    //         if (response2?.status === 200) {
    //             const result2 = JSON.parse(await d(response2.data));
    //             const kastStr = result2[0]?.kast_str ?? "";
    //             setOriginalKastString(kastStr);

    //             const parsedOptions = result2.flatMap((item: any) => {
    //                 return item.kast_str
    //                     .split(",")
    //                     .map((name: any) => name.trim())
    //                     .filter((name: any) => name !== "")
    //                     .map((name: any) => ({ label: name, value: item.kh_khata_id }));
    //             });

    //             setCultivatorOptions(parsedOptions);

    //             if (preselectCultivator) {
    //                 const found = parsedOptions.find((o: { label: string; }) => o.label === preselectCultivator);
    //                 setSelectedCultivators(found ?? { label: preselectCultivator, value: preselectCultivator });
    //             } else {
    //                 setSelectedCultivators(null);
    //             }
    //         }
    //     } catch (error) {
    //         console.error("Failed to fetch khata data:", error);
    //     }
    // };

    // const handleKhataChange = async (khataIds: Array<string | number>, preselectCultivator?: string | null) => {
    //     try {
    //         const param = { villageId, khataId: khataIds };
    //         console.log("handleKhataChange param =>", param); 
    //         const response2 = await axiosPrivate.post("/api/v1/get-khata-by-khata-id", await e(param));
    //         console.log("handleKhataChange result =>", JSON.parse(await d(response2.data))); 
    //         if (response2?.status === 200) {
    //             const result2 = JSON.parse(await d(response2.data));

    //             // Aggregate ALL kast_str from all returned khatas
    //             const allKastStr = result2
    //                 .map((item: any) => item.kast_str ?? "")
    //                 .filter((s: string) => s.trim() !== "")
    //                 .join(",");
    //             setOriginalKastString(allKastStr);

    //             const parsedOptions = result2.flatMap((item: any) =>
    //                 item.kast_str
    //                     .split(",")
    //                     .map((name: any) => name.trim())
    //                     .filter((name: any) => name !== "")
    //                     .map((name: any) => ({ label: name, value: item.kh_khata_id }))
    //             );
    //             setCultivatorOptions(parsedOptions);

    //             if (preselectCultivator) {
    //                 const found = parsedOptions.find((o: { label: string }) => o.label === preselectCultivator);
    //                 setSelectedCultivators(found ?? { label: preselectCultivator, value: preselectCultivator });
    //             } else {
    //                 setSelectedCultivators(null);
    //             }
    //         }
    //     } catch (error) {
    //         console.error("Failed to fetch khata data:", error);
    //     }
    // };

    const handleKhataChange = async (khataIds: Array<string | number>, preselectCultivator?: string | null) => {
        try {
            const allResults: any[] = [];

            for (const id of khataIds) {
                const res = await axiosPrivate.post("/api/v1/get-khata-by-khata-id", await e({ villageId, khataId: id }));
                if (res?.status === 200) {
                    const result = JSON.parse(await d(res.data));
                    allResults.push(...result);
                }
            }

            const allKastStr = allResults
                .map((item: any) => item.kast_str ?? "")
                .filter((s: string) => s.trim() !== "")
                .join("|");
            setOriginalKastString(allKastStr);

            // const parsedOptions = allResults.flatMap((item: any) =>
            //     (item.kast_str ?? "")
            //         .split(",")
            //         .map((name: any) => name.trim())
            //         .filter((name: any) => name !== "")
            //         .map((name: any) => ({ label: name, value: item.kh_khata_id }))
            // );

            const parsedOptions = allResults.flatMap((item: any) =>
                
                (item.kast_str ?? "")
                    .split(/[|,]/)
                    .map((name: any) => name.trim())
                    .filter((name: any) => name !== "")
                    // .map((name: any) => ({ label: name, value: item.kh_khata_id }))
                    // .map((item: any) => {
                    //     const name = item.split(/\d/)[0].trim(); // take text before first number
                    //     return { label: name, value: name };
                    // })
                    .map((item: any) => {
                      //  console.log("Raw ", item);
                        const original = item;

                        // remove "kasht" from beginning only
                        const display = original.replace(/^kasht\s+/i, "");
                        return {
                            label: display,
                            value: original,
                        };
                    })
            );

            setCultivatorOptions(parsedOptions);
            

            // if (preselectCultivator) {
            //     const found = parsedOptions.find((o: { label: string }) => o.label === preselectCultivator);
            //     setSelectedCultivators(found ?? { label: preselectCultivator, value: preselectCultivator });
            // } else {
            //     setSelectedCultivators(null);
            // }
            if (preselectCultivator) {
                const found = parsedOptions.find(
                    (o: { value: string }) => o.value === preselectCultivator
                );

                setSelectedCultivators(
                    found ?? {
                        label: preselectCultivator
                            .replace(/^kasht\s+/i, "")
                            .trim(), // ✅ clean UI
                        value: preselectCultivator // ✅ original
                    }
                );
            } else {
                setSelectedCultivators(null);
            }
        } catch (error) {
            console.error("Failed to fetch khata data:", error);
        }
    };




    const [owners, setOwners] = useState([
        //{ name: "", caste_id: "", caste_name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "" },
        { name: "", caste_id: "", caste_name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "", area_kanal: 0, area_marla: 0, marabba_foot: 0 }
    ]);

    // const addNewOwner = () => {
    //     setOwners([
    //         ...owners,
    //         { name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "" },
    //     ]);
    // };

    const addNewOwner = () => {
        setOwners(prev => {

            const next = [...prev, { name: "", caste_id: "", caste_name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "", area_kanal: 0, area_marla: 0, marabba_foot: 0 }];
            //const next = [...prev, { name: "", caste_id: "", caste_name: "", relation: "S/o", other_relation: "", parentage: "", address: "", share: "" }];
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

    // const handleChange = (index: number, field: string, value: any) => {
    //     setOwners((prev) => {
    //         const next = [...prev];
    //         next[index] = { ...next[index], [field]: value };
    //         return next;
    //     });
    // };

    const handleChange = (index: number, field: string, value: any) => {
        if (field === "area_marla") {
            const n = Number(value);
            if (n > 19) value = "19";
        }
        if (field === "marabba_foot") {
            const n = Number(value);
            if (n > 271) value = "271";
        }
        if ((field === "area_marla" || field === "marabba_foot" || field === "area_kanal") && value === "") {
            value = 0;
        }

        if (field === "area_kanal" || field === "area_marla" || field === "marabba_foot") {
            value = Number(value);
        }

        setOwners((prev) => {
            const next = [...prev];
            next[index] = { ...next[index], [field]: value };
            return next;
        });
    };

    // const getOwnerString = () => {
    //     return owners
    //         .map((o) => {
    //             const relationPart = o.relation === "Others" && o.other_relation ? o.other_relation : o.relation;
    //             //return `${o.name.trim()} ${relationPart} ${o.parentage.trim()} ${o.caste_name.trim()} ${o.address.trim()} ${o.share.trim()}`;
    //             return `${o.name.trim()} ${relationPart} ${o.parentage.trim()} ${o.caste_name.trim()} ${o.address.trim()} ${o.share.trim()} (${o.area_kanal} kanal ${o.area_marla} marla ${o.marabba_foot} sqft)`;

    //         })
    //         .join(", ");
    // };


    const getOwnerString = () => {
        return owners
            .map((o) => {
                const relationPart = o.relation === "Others" && o.other_relation ? o.other_relation : o.relation;
                const sharePart = o.share.trim() ? ` ${o.share.trim()}` : "";
                // const areaPart = (strTypeSelected === "Owner_str" || strTypeSelected === "Both")
                //     ? ` ${o.area_kanal} kanal ${o.area_marla} marala ${o.marabba_foot} marabba foot`
                //     : "";
                return `${o.name.trim()} ${relationPart} ${o.parentage.trim()} ${o.caste_name.trim()} ${o.address.trim()}${sharePart}`;
            })
            .join(", ");
    };

    const [strTypeSelected, setStrTypeSelected] = useState("Owner_str");
    const [khata, setKhata] = useState<Khatas[]>([]);
    // const [selectedKhata, setSelectedKhata] = useState<{
    //     id: string | number;
    //     no: string;
    // }>({ id: "", no: "" });

    const [selectedKhata, setSelectedKhata] = useState<{
        id: string | number;
        no: string;
    }[]>([]);


    const [selectedData, setSelectedData] = useState({
        district: "",
        tehsil: "",
        village: "",
        khewat: "",
        khata: "",
        khasra: "",
    });

    // Khata API
    const fetchKhataByKhewat = async (khewatId: Array<number | string>) => {
        try {
            const param = {
                villageId: villageId,
                khewatId: khewatId,
            };
            const response = await axiosPrivate.post(
                "/api/v1/get-khatas-by-multiple-khewat",
                await e(param)
            );
            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                setKhata(result);
            }
        } catch (error) {

            console.error("Failed to fetch Tehsil:", error);
        }
    };

    //edit starts here 

    const [mutationNo, setMutationNo] = useState<string>("");
    const [mutationDate, setMutationDate] = useState<string>("");
    // const [patwariName, setPatwariName] = useState<string>("");
    const [officerRemark, setOfficerRemark] = useState<string>("");

    // Convert "dd-MM-yyyy HH:mm:ss" → "yyyy-MM-dd"
    const formatDate = (value: string | null | undefined): string => {
        if (!value) return "";
        const [datePart] = value.split(" ");
        if (!datePart) return "";
        const [day, month, year] = datePart.split("-");
        if (!day || !month || !year) return "";
        return `${year}-${month.padStart(2, "0")}-${day.padStart(2, "0")}`;
    };


    const fetchOwnerData = async (mutationId: any) => {
        try {
            const param = { mutationId: mutationId };
            const response = await axiosPrivate.post(
                "/api/v1/get-backlog-mutation-by-mutation-id",
                await e(param)
            );

            if (response?.status === 200) {
                const result = JSON.parse(await d(response.data));
                // console.log("edit data",result)
                setOwners(
                    result.newOwner.map((o: any) => ({
                        ...o,
                        caste_id: o.caste_id,
                        caste_name: o.caste_name
                    }))
                );
                //  setOwners(result.newOwner)
            }
        } catch (error) {
            console.error("Failed to fetch mutation data:", error);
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

    useEffect(() => {
        if (mutationRecord === "") return;

        setMutationNo(mutationRecord?.mutationNo ?? mutationRecord?.mutation_number ?? "");
        fetchOwnerData(mutationRecord?.id);

        setMutationDate(
            formatDate(mutationRecord?.mutationDate ?? mutationRecord?.mutation_date ?? "")
        );
        //  setPatwariName(mutationRecord?.patwariName ?? mutationRecord?.patwari_name ?? "");
        setMutationStatus(mutationRecord?.status)


        if (mutType.length > 0) {
            const label =
                mutationRecord?.mutationType ??
                (mutationRecord as any).mutation_type ??
                "";

            if (label) {
                const match = mutType.find(mt => mt.mut_type_e === label);
                if (match) {
                    setSelectedMutType({
                        id: match.mut_id,
                        no: match.mut_type_e,
                    });
                }
            }
        }

        // const isKast = mutationRecord.updateString === "Kast_str";
        // setStrTypeSelected(isKast ? "Kast_str" : "Owner_str");

        const validTypes = ["Kast_str", "Owner_str", "Both"];
        if (validTypes.includes(mutationRecord.updateString)) {
            setStrTypeSelected(mutationRecord.updateString);
        }

        //   console.log(mutationRecord)
        //alert(mutationRecord.oldKhewatId+" - "+mutationRecord.oldKhewatNo+" - "+mutationRecord.ownerSelectedStr)

        if (mutationRecord.oldKhewatId && mutationRecord.oldKhewatNo) {
            // setSelectedKhewat([{
            //     id: mutationRecord.oldKhewatId,
            //     no: mutationRecord.oldKhewatNo,
            // }]);

            const selectedKhewat: Khewat[] = mutationRecord.oldKhewatId
                .split(",")
                .map((id: any, index: any) => ({
                    id: id.trim(),
                    no: mutationRecord.oldKhewatNo.split(",")[index]?.trim() ?? "",
                }))
                .filter((k: any) => k.id !== "");

            setSelectedKhewat(selectedKhewat || []);

            const ids = Array.isArray(mutationRecord.oldKhewatId) ? mutationRecord.oldKhewatId : mutationRecord.oldKhewatId.toString().split(",");

            handleKhewatChange(
                ids,
                mutationRecord.ownerSelectedStr ?? null
            );
            fetchKhataByKhewat(mutationRecord.oldKhewatId.toString());
        }

        // if (['Kast_str', 'Both'].includes(mutationRecord.updateString) && mutationRecord.oldKhataId && mutationRecord.oldKhataNo) {
        //     setSelectedKhata({
        //         id: mutationRecord.oldKhataId,
        //         no: mutationRecord.oldKhataNo,
        //     });

        //     handleKhataChange(
        //         mutationRecord.oldKhataId.toString(),
        //         mutationRecord.kastSelectedStr ?? null
        //     );
        // }

        if (['Kast_str', 'Both'].includes(mutationRecord.updateString) && mutationRecord.oldKhataId && mutationRecord.oldKhataNo) {
            const selectedKhataArr = mutationRecord.oldKhataId
                .split(",")
                .map((id: string, index: number) => ({
                    id: id.trim(),
                    no: mutationRecord.oldKhataNo.split(",")[index]?.trim() ?? "",
                }))
                .filter((k: any) => k.id !== "");
            setSelectedKhata(selectedKhataArr);

            const ids = selectedKhataArr.map((k: any) => k.id);
            handleKhataChange(ids, mutationRecord.kastSelectedStr ?? null);
        }
    }, [mutationRecord, mutType]);

    const [initialPrefillDone, setInitialPrefillDone] = useState(false);

    useEffect(() => {
        if (!mutationRecord || initialPrefillDone) return;

        if (['Owner_str', 'Both'].includes(strTypeSelected) && ownerOptions.length > 0) {
            setSelectedOwners({
                label: mutationRecord.ownerSelectedStr,
                value: mutationRecord.ownerSelectedStr,
            });
            setInitialPrefillDone(true);
        }

        if (['Kast_str', 'Both'].includes(strTypeSelected) && cultivatorOptions.length > 0) {
            setSelectedCultivators({
                label: mutationRecord.kastSelectedStr,
                value: mutationRecord.kastSelectedStr,
            });
            setInitialPrefillDone(true);
        }

    }, [ownerOptions, cultivatorOptions, strTypeSelected, mutationRecord]);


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

    const isKhewatUnderProcessForMutation = async (khewatId: string) => {
        try {
            const param = { khewatId: khewatId };
            const approvedMutationResponse = await axiosPrivate.post("/api/v1/get-approved-mutation-by-khewat-id", await e(param));
            // console.log("approvedMutationResponse",JSON.parse(await d(approvedMutationResponse.data)))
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


    const handleDeleteMutation = async () => {
        try {
            setIsSubmitted(true);
            const res = await axiosPrivate.post(
                "/api/v1/delete-backlog-mutation-by-mutation-id",await e({ mutationId: mutationRecord?.id }),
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


    return (
        <>
            <FullScreenLoader />
            <form onSubmit={handleMutationEntrySubmit}>
                <fieldset disabled={isSubmitted} className="p-4 space-y-6">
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
                                    // value={
                                    //     selectedKhewat.length > 0
                                    //         ? selectedKhewat.map(kh => ({
                                    //             value: kh.id,
                                    //             label: kh.no,
                                    //         }))
                                    //         : []
                                    // }
                                    value={
                                        selectedKhewat.length > 0
                                            ? {
                                                value: selectedKhewat[0].id,
                                                label: selectedKhewat[0].no,
                                            }
                                            : null
                                    }
                                    // onChange={(options) => {
                                    //     if (!options) return;

                                    //     const selected = options.map(opt => ({
                                    //         id: opt.value,
                                    //         no: opt.label,
                                    //     }));

                                    //     setSelectedKhewat(selected || []);

                                    //     // Example: handle multiple IDs
                                    //     const ids = options.map(opt => opt.value.toString());

                                    //     handleKhewatChange(ids);
                                    //     fetchKhataByKhewat(ids);
                                    //     // validateFieldLive("khewat_id", ids[0]);
                                    // }}
                                    onChange={(option) => {
                                        if (!option) return;

                                        const selected = {
                                            id: option.value,
                                            no: option.label,
                                        };

                                        setSelectedKhewat([selected]); // keep array (important for backend compatibility)

                                        const id = option.value.toString();

                                        handleKhewatChange([id]); // still send array
                                        fetchKhataByKhewat([id]); // still send array
                                    }}

                                    placeholder="Select Khewat Number"
                                    className="mt-2 w-full text-sm"
                                    classNamePrefix="react-select"
                                    menuPlacement="auto"
                                    //isMulti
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
                                onValueChange={(val) => {
                                    setStrTypeSelected(val);
                                    validateFieldLive("strTypeSelected", val);
                                }}
                                className="flex flex-col sm:flex-row sm:items-center sm:space-x-8 space-y-3 sm:space-y-0">
                                <div className="flex items-center space-x-2">
                                    <RadioGroupItem value="Owner_str" id="Owner_str" required />
                                    <Label htmlFor="Owner_str" className="font-medium">
                                        Owner_str
                                    </Label>
                                </div>

                                <div className="flex items-center space-x-2">
                                    <RadioGroupItem value="Kast_str" id="Kast_str" required />
                                    <Label htmlFor="Kast_str" className="font-medium">
                                        Kast_str
                                    </Label>
                                </div>

                                <div className="flex items-center space-x-2">
                                    <RadioGroupItem value="Both" id="Both" />
                                    <Label htmlFor="Both">Both</Label>
                                </div>
                            </RadioGroup>
                        </div>
                        {/* Conditional Fields */}
                        {(strTypeSelected === "Kast_str" || strTypeSelected === "Both") && (
                            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                                <div>
                                    <Label className="block text-sm font-semibold">
                                        Khata Number
                                    </Label>
                                    <ReactSelect
                                        options={khata.map((ka) => ({ value: ka.khataid, label: ka.khatano }))}
                                        // value={
                                        //     selectedKhata.length > 0
                                        //         ? selectedKhata.map(kh => ({ value: kh.id, label: kh.no }))
                                        //         : []
                                        // }
                                        value={
                                            selectedKhata.length > 0
                                                ? {
                                                    value: selectedKhata[0].id,
                                                    label: selectedKhata[0].no,
                                                }
                                                : null
                                        }
                                        // onChange={(options) => {
                                        //     if (!options) return;
                                        //     const selected = options.map(opt => ({ id: opt.value, no: opt.label }));
                                        //     setSelectedKhata(selected);
                                        //     setSelectedCultivators(null);
                                        //     setOriginalKastString("");
                                        //     const ids = options.map(opt => opt.value.toString());
                                        //     handleKhataChange(ids);
                                        //     validateFieldLive("khata_id", ids[0] || "", { strTypeSelected });
                                        // }}
                                        onChange={(option) => {
                                            if (!option) return;

                                            const selected = {
                                                id: option.value,
                                                no: option.label,
                                            };

                                            setSelectedKhata([selected]); // keep array

                                            // reset dependent data
                                            setSelectedCultivators(null);
                                            setOriginalKastString("");

                                            const id = option.value.toString();

                                            handleKhataChange([id]); // still array
                                            validateFieldLive("khata_id", id, { strTypeSelected });
                                        }}
                                        placeholder="Select Khata Number"
                                        className="mt-2 w-full text-sm"
                                        classNamePrefix="react-select"
                                        menuPlacement="auto"
                                        //isMulti
                                    />
                                    {errors["khata_number"] && (
                                        <p className="text-red-600 text-sm mt-1">{errors["khata_number"]}</p>
                                    )}
                                </div>
                                <div>
                                    <Label className="block text-sm font-semibold">
                                        Cultivator Name
                                    </Label>
                                    <ReactSelect
                                        options={cultivatorOptions || []}
                                        value={selectedCultivators}
                                        onChange={(opt) => {
                                            setSelectedCultivators(opt);
                                            validateFieldLive("kast_str_label", opt?.label || "", { strTypeSelected });
                                        }}
                                        placeholder="Select cultivators..."
                                        className="mt-2 text-sm"
                                        classNamePrefix="react-select"
                                    />
                                    {errors["cultivator_name"] && (
                                        <p className="text-red-600 text-sm mt-1">{errors["cultivator_name"]}</p>
                                    )}
                                </div>
                            </div>
                        )}
                        {(strTypeSelected === "Owner_str" || strTypeSelected === "Both") && (
                            <div>
                                <Label className="block text-sm font-semibold ">
                                    Owner Name
                                </Label>
                                <ReactSelect
                                    options={ownerOptions || []}
                                    value={selectedOwners}
                                    onChange={(opt) => {
                                        setSelectedOwners(opt);
                                        validateFieldLive("owner_str_label", opt?.label || "", { strTypeSelected });
                                    }}
                                    placeholder="Select owners..."
                                    className="mt-2 text-sm"
                                    classNamePrefix="react-select"
                                />
                                {errors["owner_name"] && (
                                    <p className="text-red-600 text-sm mt-1">{errors["owner_name"]}</p>
                                )}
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
                                    id="txtmutationnumber"
                                    name="mutation_number"
                                    // maxLength={4}
                                    placeholder="Enter Mutation Number"
                                    className={`mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500`}
                                    value={mutationNo}
                                    onChange={(e) => {
                                        setMutationNo(e.target.value);
                                        validateFieldLive("mutation_number", e.target.value);
                                    }}
                                    onKeyDown={(e) => restrictInputKeys(e, "number-with-character")}
                                />
                                {errors["mutation_number"] && (
                                    <p className="text-red-600 text-sm mt-1">{errors["mutation_number"]}</p>
                                )}
                            </div>
                            <div>
                                <Label className="block text-sm font-semibold">
                                    Mutation Date
                                </Label>
                                <Input
                                    type="date"
                                    name="mutation_date"
                                    max={new Date().toISOString().slice(0, 10)}
                                    className={`mt-2 w-full rounded-md border-gray-300 shadow-sm focus:ring-blue-500 focus:border-blue-500`}
                                    value={mutationDate}
                                    onChange={(e) => {
                                        setMutationDate(e.target.value);
                                        validateFieldLive("mutation_date", e.target.value);
                                    }}
                                />
                                {errors["mutation_date"] && (
                                    <p className="text-red-600 text-sm mt-1">{errors["mutation_date"]}</p>
                                )}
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
                                        validateFieldLive("mutation_type", option.label);
                                    }}
                                    placeholder="Select Mutation Type"
                                    className="mt-2 w-full text-sm"
                                    classNamePrefix="react-select"
                                    menuPlacement="auto"
                                />
                                {errors["mutation_type"] && (
                                    <p className="text-red-600 text-sm mt-1">{errors["mutation_type"]} </p>
                                )}
                            </div>
                        </div>
                    </section>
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
                                            <Input value={owner.name}
                                                onChange={(e) => {
                                                    handleChange(index, "name", e.target.value);
                                                    validateOwnerFieldLive(index, "name", e.target.value);
                                                }}
                                                onKeyDown={(e) => restrictInputKeys(e, "name")}
                                                placeholder="Enter owner's name"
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
                                            <div className="flex flex-col space-y-1.5">
                                                <Label>Specify Relation</Label>
                                                <Input
                                                    value={owner.other_relation}
                                                    onChange={(e) => {
                                                        handleChange(index, "other_relation", e.target.value);
                                                        validateOwnerFieldLive(index, "other_relation", e.target.value);
                                                    }}
                                                    onKeyDown={(e) => restrictInputKeys(e, "text-with-symbols")}
                                                    placeholder="Enter relation type"
                                                />
                                                {errors[`owner_${index}other_relation`] && (
                                                    <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}other_relation`]}</p>
                                                )}
                                            </div>
                                        )}
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Parentage</Label>
                                            <Input value={owner.parentage}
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
                                                    validateOwnerFieldLive(index, "caste_name", option?.value);
                                                }}
                                                placeholder="Select Caste"
                                                className="w-full sm:w-48 md:w-64 lg:w-full text-sm"
                                                classNamePrefix="react-select"
                                                menuPlacement="auto"
                                                isClearable
                                            />
                                            {errors[`owner_${index}_caste_name`] && (
                                                <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_caste_name`]}</p>
                                            )}

                                        </div>

                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Address</Label>
                                            <Input value={owner.address}
                                                onChange={(e) => {
                                                    handleChange(index, "address", e.target.value);
                                                    validateOwnerFieldLive(index, "address", e.target.value);
                                                }}
                                                placeholder="Enter address"
                                                onKeyDown={(e) => restrictInputKeys(e, "text-with-symbols")}
                                            />
                                            {errors[`owner_${index}_address`] && (
                                                <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_address`]}</p>
                                            )}
                                        </div>

                                        {/* {(strTypeSelected === "Kast_str" || strTypeSelected === "Both") && ( */}
                                        <div className="flex flex-col space-y-1.5">
                                            <Label>Share (e.g., 1/1, 1/2)</Label>
                                            <Input value={owner.share}
                                                onChange={(e) => {
                                                    handleChange(index, "share", e.target.value);
                                                    validateOwnerFieldLive(index, "share", e.target.value);
                                                }} placeholder="Enter share (e.g., 1/2)"
                                                onKeyDown={(e) => restrictInputKeys(e, "share")}
                                            />
                                            {errors[`owner_${index}_share`] && (
                                                <p className="text-red-600 text-sm mt-1">{errors[`owner_${index}_share`]}</p>
                                            )}
                                        </div>
                                        {/* )} */}

                                        {/* {(strTypeSelected === "Owner_str" || strTypeSelected === "Both") && (
                                            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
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
                                        )} */}
                                    </CardContent>
                                    {/* {(strTypeSelected === "Owner_str" || strTypeSelected === "Both") && selectedOwners && (() => {
                                        const original = parseAreaFromOwnerString(selectedOwners.label);
                                        const originalSqFt = toSqFt(original.kanal, original.marla, original.foot);
                                        const newTotalSqFt = getTotalNewOwnerArea();
                                        const isOver = newTotalSqFt > originalSqFt;
                                        return (
                                            <div className={`p-3 rounded border text-sm ${isOver ? "bg-red-50 border-red-400 text-red-700" : "bg-green-50 border-green-400 text-green-700"}`}>
                                                <p>Original Area: {original.kanal} kanal {original.marla} marala {original.foot} marabba foot</p>
                                                <p>New Owners Total:</p>
                                                {isOver && <p className="font-semibold mt-1">⚠️ Total area exceeds original!</p>}
                                            </div>
                                        );
                                    })()} */}
                                </Card>
                            ))}
                            <Button onClick={addNewOwner} type="button" className="mt-2">➕ Add New Owner</Button>
                        </div>
                    </section>
                    {/* <div>
                        <Label>Patwari Name</Label>
                        <Input name="patwari_name" placeholder="Enter Patwari Name" value={patwariName}
                            onChange={(e) => {
                                setPatwariName(e.target.value);
                                validateFieldLive("patwari_name", e.target.value);
                            }}
                            onKeyDown={(e) => restrictInputKeys(e, "name")}
                        />
                        {errors["patwari_name"] && (
                            <p className="text-red-600 text-sm mt-1">{errors["patwari_name"]}</p>
                        )}
                    </div> */}

                    {/* Remarks */}
                    {/* <div className="col-span-1 md:col-span-2">
                    <Label>Remarks (Column 12)</Label>
                    <Textarea name="remarks" className="mt-1 w-full" />
                </div> */}

                    {/* <div className="col-span-1 md:col-span-2 flex justify-center">
                        <Button type="submit" className="w-full sm:w-auto">
                            {mutationRecord !== "" ? "Update Mutation" : "Save Mutation"}
                        </Button>
                    </div> */}
                </fieldset>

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
                {/* {!iskhewatUnderProcess && */}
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
                                {(mutationStatus === "") && (
                                    <div>
                                        <Button
                                            className="mx-2"
                                            type="submit"
                                            value={"MUTATION_SUBMITTED"}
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
                                            value={"MUTATION_RESUBMITTED"}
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
            </form>
        </>
    );
}
