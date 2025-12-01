import { axiosPrivate } from "@/axios/axios";
import { Button } from "@/components/ui/button";
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuTrigger } from "@/components/ui/dropdown-menu";
import { e } from "@/components/utils/crypto";
import { MoreHorizontal } from "lucide-react";
import React from "react";

interface InsertJamabandiProps {
    mutationId: number;
}

export default function InsertJamabandi({ mutationId }: InsertJamabandiProps) {

    const handleAction = async () => {
        const param = { mutationId: mutationId};

           const OwnerResponse = await axiosPrivate.post("/api/v1/insert-jamabandi", await e(param));
              if (OwnerResponse?.status === 200) {
                alert("Jamabandi Added");
              window.location.reload();
            }
    }

    return (
        <>
            {/* {!record.isSummary && ( */}
            <DropdownMenu>
                <DropdownMenuTrigger asChild>
                    <Button variant="ghost" className="h-8 w-8 p-0"><MoreHorizontal className="h-4 w-4" /></Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end">

                    <DropdownMenuItem onClick={() => handleAction()}>
                        Add Jamabandi
                    </DropdownMenuItem>


                </DropdownMenuContent>
            </DropdownMenu>
            {/* )} */}

        </>
    );
}