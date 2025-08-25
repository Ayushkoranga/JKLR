"use client";

import React from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
import { Card, CardContent } from "@/components/ui/card";
import { toast } from "sonner";

interface BacklogMutationFormProps {
    districtId: string;
    tehsilId: string;
    villageId: string;
    onSuccess?: () => void; // ✅ new callback for dialog auto-close
    onError?: (error?: string) => void; // ✅ optional error callback
}

const khewats = ["101", "102", "103"];
const khatas = ["201", "202", "203"];
const khasras = ["301", "302", "303"];

export default function BacklogMutationForm({
    districtId,
    tehsilId,
    villageId,
    onSuccess,
    onError,
}: BacklogMutationFormProps) {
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

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        try {
            const formData = new FormData(e.currentTarget);
            const data = Object.fromEntries(formData.entries());

            // Simulate API call (replace with real fetch/axios call)
            console.log("Submitted Data:", data);

            toast.success("Mutation Saved Successfully!");
            onSuccess?.(); // ✅ auto-close dialog
        } catch (err: any) {
            toast.error("Something went wrong!");
            onError?.(err?.message);
        }
    };

    return (
        <>

            <form
                onSubmit={handleSubmit}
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
                        className="mt-1 w-full"
                    />
                </div>

                {/* Khewat */}
                <div>
                    <Label>Khewat Number</Label>
                    <select
                        name="khewat_no"
                        required
                        className="mt-1 w-full rounded-md border p-2 dark:bg-neutral-900 dark:text-white"
                    >
                        <option value="">Select Khewat</option>
                        {khewats.map((k) => (
                            <option key={k} value={k}>
                                {k}
                            </option>
                        ))}
                    </select>
                </div>

                {/* Khata */}
                <div>
                    <Label>Khata Number</Label>
                    <select
                        name="khata_no"
                        required
                        className="mt-1 w-full rounded-md border p-2 dark:bg-neutral-900 dark:text-white"
                    >
                        <option value="">Select Khata</option>
                        {khatas.map((k) => (
                            <option key={k} value={k}>
                                {k}
                            </option>
                        ))}
                    </select>
                </div>

                {/* Khasra */}
                <div>
                    <Label>Khasra Number</Label>
                    <select
                        name="khasra_no"
                        className="mt-1 w-full rounded-md border p-2 dark:bg-neutral-900 dark:text-white"
                    >
                        <option value="">Select Khasra</option>
                        {khasras.map((k) => (
                            <option key={k} value={k}>
                                {k}
                            </option>
                        ))}
                    </select>
                </div>

                {/* New Khasra */}
                <div>
                    <Label>New Khasra Number</Label>
                    <Input
                        name="new_khasra_no"
                        placeholder="Enter new khasra if splitting"
                        className="mt-1 w-full"
                    />
                </div>

                {/* Mutation Type / Number */}
                <div>
                    <Label>Mutation Type</Label>
                    <Input name="mutation_type" required className="mt-1 w-full" />
                </div>
                <div>
                    <Label>Mutation Number</Label>
                    <Input name="mutation_number" required className="mt-1 w-full" />
                </div>

                {/* Mutation Date */}
                <div>
                    <Label>Mutation Date</Label>
                    <Input type="date" name="mutation_date" required className="mt-1 w-full" />
                </div>

                {/* Owner */}
                <div>
                    <Label>Owner Name (Cultivator)</Label>
                    <Input name="owner_name" className="mt-1 w-full" />
                </div>

                {/* Area */}
                <div>
                    <Label>Area Kanal</Label>
                    <Input type="number" step="0.01" name="area_kanal" className="mt-1 w-full" />
                </div>
                <div>
                    <Label>Area Marla</Label>
                    <Input type="number" step="0.01" name="area_marla" className="mt-1 w-full" />
                </div>

                {/* Soil Type */}
                <div>
                    <Label>Qism Zameen (Soil Type)</Label>
                    <Input
                        name="soil_type"
                        placeholder="Enter Soil Type"
                        required
                        className="mt-1 w-full"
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
        // <Card className="mt-6 w-full">
        //     <CardContent className="p-4 sm:p-6 lg:p-8">

        //     </CardContent>
        // </Card>
    );
}
