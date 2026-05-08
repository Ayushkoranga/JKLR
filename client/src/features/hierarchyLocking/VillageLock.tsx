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
  villageId: string;
  status: string;
  distLockedStatus:number;
};

const VillageLock = ({ villageId, status,distLockedStatus }: Props) => {

  const { auth } = useAuth() as { auth: AuthType };
  const roles = auth?.roles ?? [];
  const isPatwari = roles.includes("ROLE_PATWARI");
  const isMasterAdmin = roles.includes("ROLE_MASTER_ADMIN");
  const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");
  const isTehsildar = roles.includes("ROLE_TEHSILDAR");
  const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
  const isSuperAdmin = roles.includes("ROLE_SUPER_ADMIN");
  const isStateAdmin = roles.includes("ROLE_STATE_ADMIN");

  const [checks, setChecks] = useState({
    draftJamabandi: false,
    backlogMutationsValid: false,
    landExtentMatches: false,
    mutationsSinceLastJamabandi: false,
  });
  const allChecked = Object.values(checks).every(Boolean);

  const [finalChecks, setFinalChecks] = useState({
    verifiedEntirety: false,
    noContradiction: false,
    allErrorsRectified: false,
  });

  const allFinalChecked = Object.values(finalChecks).every(Boolean);

  const handleVillageAction = async () => {
    if(status=="LOCKED" && isTehsildar){
      status="FINALIZED";
    }else if(status=="LOCKED" && isDistrictAdmin){
      status="UNLOCKED";
    }else if(status=="FINALIZED" && distLockedStatus==2){
      status="UNLOCKED"
    }else {
      status="LOCKED"
    }
    // const isLock = status === "LOCKED";

    const payload = {
      villageId,
      action: status,
      declarations: status === "LOCKED" ? checks : (status === "FINALIZED" ? finalChecks:"NA"),
    };

    console.log(payload)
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
    {(["READY_FOR_LOCK", "LOCKED"].includes(status) && isTehsildar) ? (
      <DialogTrigger asChild>
        <Button
          type="button"
          variant={
            status === "READY_FOR_LOCK"
              ? "default"
              : "destructive"
          }
        >
          {status === "READY_FOR_LOCK"
            ? "Lock Village"
            : "Final Lock"}
        </Button>
      </DialogTrigger>
    ) : ((status === "LOCKED" && isDistrictAdmin) || (status === "FINALIZED" && distLockedStatus==2)) ? (
      <DialogTrigger asChild>
        <Button
          type="button"
          variant="destructive"
        >
          Unlock Village
        </Button>
      </DialogTrigger>
    ) :status === "FINALIZED" &&
      isSuperAdmin ? (
      <DialogTrigger asChild>
        <Button
          type="button"
          variant="destructive"
        >
          Unlock Village
        </Button>
      </DialogTrigger>
      ):null
    }
  
    <DialogContent className="max-w-lg">
      <DialogHeader>
        <DialogTitle>
          {status === "READY_FOR_LOCK"
            ? "Lock Village"
            : status === "LOCKED" && isTehsildar
            ? "Finalise Jamabandi"
            : "Unlock Village"}
        </DialogTitle>
      </DialogHeader>
  
      <div className="mt-2 space-y-4">
  
        {/* LOCK CHECKLIST */}
        {status === "READY_FOR_LOCK" && (
          <>
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={checks.draftJamabandi}
                onCheckedChange={(val) =>
                  setChecks({
                    ...checks,
                    draftJamabandi: !!val,
                  })
                }
              />
              <label className="text-sm">
                The draft Jamabandi is as per standing order
              </label>
            </div>
  
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={checks.backlogMutationsValid}
                onCheckedChange={(val) =>
                  setChecks({
                    ...checks,
                    backlogMutationsValid: !!val,
                  })
                }
              />
              <label className="text-sm">
                All backlog mutations entered are valid
                as per Standing Order 23-A.
              </label>
            </div>
  
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={checks.landExtentMatches}
                onCheckedChange={(val) =>
                  setChecks({
                    ...checks,
                    landExtentMatches: !!val,
                  })
                }
              />
              <label className="text-sm">
                The extent of State land and common
                land matches physical Jamabandi.
              </label>
            </div>
  
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={
                  checks.mutationsSinceLastJamabandi
                }
                onCheckedChange={(val) =>
                  setChecks({
                    ...checks,
                    mutationsSinceLastJamabandi:
                      !!val,
                  })
                }
              />
              <label className="text-sm">
                Only valid backlog mutations since
                last Jamabandi are entered.
              </label>
            </div>
          </>
        )}
  
        {/* FINAL CHECKLIST */}
        {status === "LOCKED" &&  isTehsildar &&(
          <>
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={finalChecks.verifiedEntirety}
                onCheckedChange={(val) =>
                  setFinalChecks({
                    ...finalChecks,
                    verifiedEntirety: !!val,
                  })
                }
              />
              <label className="text-sm leading-snug">
                The Jamabandi has been verified in
                entirety.
              </label>
            </div>
  
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={finalChecks.noContradiction}
                onCheckedChange={(val) =>
                  setFinalChecks({
                    ...finalChecks,
                    noContradiction: !!val,
                  })
                }
              />
              <label className="text-sm leading-snug">
                No contradiction exists with Standing
                Orders or norms.
              </label>
            </div>
  
            <div className="flex items-start space-x-2">
              <Checkbox
                checked={
                  finalChecks.allErrorsRectified
                }
                onCheckedChange={(val) =>
                  setFinalChecks({
                    ...finalChecks,
                    allErrorsRectified: !!val,
                  })
                }
              />
              <label className="text-sm leading-snug">
                All inaccuracies have been rectified.
              </label>
            </div>
          </>
        )}

            {((status === "LOCKED" &&  isDistrictAdmin) || (status === "FINALIZED" &&  distLockedStatus==2)) &&(
          <>
            <div className="flex items-start space-x-2">
             
              <label className="text-sm leading-snug">
              Are you sure you want to unlock the village?
              </label>
            </div>
          </>
        )}
  
        <Button
          className="mt-4 w-full"
          disabled={
            status === "READY_FOR_LOCK"
              ? !allChecked
              : (status === "LOCKED" && isTehsildar)
              ? !allFinalChecked
              : false
          }
          onClick={handleVillageAction}
        >
          {status === "READY_FOR_LOCK"
            ? "Confirm Lock"
            : status === "LOCKED" && isTehsildar
            ? "Final Submit"
            : status === "FINALIZED" && isSuperAdmin
             ? "Unlock" 
             :"Confirm"}
        </Button>
      </div>
    </DialogContent>
  </Dialog>
  );
};

export default VillageLock;