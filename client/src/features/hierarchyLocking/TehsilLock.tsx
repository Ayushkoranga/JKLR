import {
    Dialog,
    DialogContent,
    DialogHeader,
    DialogTitle,
    DialogTrigger,
  } from "@/components/ui/dialog";
  import { Button } from "@/components/ui/button";
  import { Checkbox } from "@/components/ui/checkbox";
  import { useState } from "react";
  import { axiosPrivate } from "@/axios/axios";
  import { d, e } from "@/components/utils/crypto";
  import { toast } from "sonner";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
  
  type Props = {
    tehsilId: string;
    tehsilStatus:string
    districtStatus: string;
  };
  
  const TehsilLock = ({ tehsilId,tehsilStatus, districtStatus }: Props) => {

    const [dialogType, setDialogType] = useState<
    "lock" | "finalLock" | "unlock" | null
  >(null);

  const { auth } = useAuth() as { auth: AuthType };

  const roles = auth?.roles ?? [];
  
  const isDistrictAdmin =
    roles.includes("ROLE_DISTRICT_ADMIN");
  
    const handleVillageAction = async () => {
  
      const payload = {
        tehsilId,
        action:  "UNLOCKED",
        declarations: "NA",
      };
  
      const response = await axiosPrivate.post(
        "/api/v1/lock-action",
        await e(payload)
      );
  
  
      if (response?.status !== 200) return;
  
      const result = JSON.parse(await d(response.data));
      //   console.log("lockResponse ",result.message)
      toast.success(result.message);
      setTimeout(() => {
        window.location.reload();
      }, 1000)
  
    };
  
  
    return (
        <Dialog>
        {isDistrictAdmin && districtStatus!=="FINALIZED" && (
          <div className="flex flex-col gap-3 w-full sm:w-auto">
  
            {/* UNLOCK */}
            {["FINALIZED"].includes(tehsilStatus) && (
              <DialogTrigger asChild>
                <Button
                  type="button"
                  variant="outline"
                  className="w-full sm:min-w-[170px] border-orange-500 text-orange-600 hover:bg-orange-50 hover:text-orange-700"
                  onClick={() =>
                    setDialogType("unlock")
                  }
                >
                  Unlock Tehsil
                </Button>
              </DialogTrigger>
            )}
          </div>
        )}
  
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>
              {dialogType === "lock"
                ? "Lock Village"
                : dialogType === "finalLock"
                ? "Finalise Jamabandi"
                : "Unlock Village"}
            </DialogTitle>
          </DialogHeader>
  
          <div className="mt-2 space-y-4">
  
            {/* UNLOCK MESSAGE */}
            {dialogType === "unlock" && (
              <div className="rounded-md border border-orange-200 bg-orange-50 p-4">
                <p className="text-sm text-orange-700">
                  Are you sure you want to unlock
                  the Tehsil?
                </p>
              </div>
            )}
  
            {/* ACTION BUTTON */}
            <Button
              className="mt-4 w-full"
              onClick={handleVillageAction}
            >
              {dialogType === "lock"
                ? "Confirm Lock"
                : dialogType === "finalLock"
                ? "Final Submit"
                : "Unlock Tehsil"}
            </Button>
          </div>
        </DialogContent>
      </Dialog>
    );
  };
  
  export default TehsilLock;