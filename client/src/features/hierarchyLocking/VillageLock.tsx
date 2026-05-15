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
  tehsilStatus:string;
};

const VillageLock = ({
  villageId,
  status,
  tehsilStatus
}: Props) => {
  const { auth } = useAuth() as { auth: AuthType };

  const roles = auth?.roles ?? [];

  const isTehsildar =
    roles.includes("ROLE_TEHSILDAR");


  const [dialogType, setDialogType] = useState<
    "lock" | "finalLock" | "unlock" | null
  >(null);

  const [checks, setChecks] = useState({
    draftJamabandi: false,
    backlogMutationsValid: false,
    landExtentMatches: false,
    mutationsSinceLastJamabandi: false,
  });

  const allChecked =
    Object.values(checks).every(Boolean);

  const [finalChecks, setFinalChecks] = useState({
    verifiedEntirety: false,
    noContradiction: false,
    allErrorsRectified: false,
  });

  const allFinalChecked =
    Object.values(finalChecks).every(Boolean);

  const handleVillageAction = async () => {
    let action = "";

    // LOCK
    if (dialogType === "lock") {
      action = "LOCKED";
    }

    // FINAL LOCK
    else if (dialogType === "finalLock") {
      action = "FINALIZED";
    }

    // UNLOCK
    else if (dialogType === "unlock") {
      action = "UNLOCKED";
    }

    const payload = {
      villageId,
      action,
      declarations:
        dialogType === "lock"
          ? checks
          : dialogType === "finalLock"
          ? finalChecks
          : "NA",
    };

    try {
      const response = await axiosPrivate.post(
        "/api/v1/lock-action",
        await e(payload)
      );

      if (response?.status !== 200) return;

      const result = JSON.parse(
        await d(response.data)
      );

      toast.success(result.message);

      setTimeout(() => {
        window.location.reload();
      }, 1000);
    } catch (error) {
      toast.error("Something went wrong");
    }
  };

  return (
    <Dialog>
      {isTehsildar && tehsilStatus!=="FINALIZED" && (
        <div className="flex flex-col gap-3 w-full sm:w-auto">

          {/* LOCK / FINAL LOCK */}
          {["READY_FOR_LOCK", "LOCKED"].includes(status) && (
              <DialogTrigger asChild>
                <Button
                  type="button"
                  variant={
                    status === "READY_FOR_LOCK"
                      ? "default"
                      : "destructive"
                  }
                  className="w-full sm:min-w-[170px]"
                  onClick={() =>
                    setDialogType(
                      status === "READY_FOR_LOCK"
                        ? "lock"
                        : "finalLock"
                    )
                  }
                >
                  {status === "READY_FOR_LOCK"
                    ? "Lock Village"
                    : "Final Lock"}
                </Button>
              </DialogTrigger>
            )}

          {/* UNLOCK */}
          {["FINALIZED", "LOCKED"].includes(status) && (
            <DialogTrigger asChild>
              <Button
                type="button"
                variant="outline"
                className="w-full sm:min-w-[170px] border-orange-500 text-orange-600 hover:bg-orange-50 hover:text-orange-700"
                onClick={() =>
                  setDialogType("unlock")
                }
              >
                Unlock Village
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

          {/* LOCK CHECKLIST */}
          {dialogType === "lock" && (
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
                  The draft Jamabandi is as per
                  standing order
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={
                    checks.backlogMutationsValid
                  }
                  onCheckedChange={(val) =>
                    setChecks({
                      ...checks,
                      backlogMutationsValid:
                        !!val,
                    })
                  }
                />

                <label className="text-sm">
                  All backlog mutations entered
                  are valid as per Standing Order
                  23-A.
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={
                    checks.landExtentMatches
                  }
                  onCheckedChange={(val) =>
                    setChecks({
                      ...checks,
                      landExtentMatches: !!val,
                    })
                  }
                />

                <label className="text-sm">
                  The extent of State land and
                  common land matches physical
                  Jamabandi.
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
                  Only valid backlog mutations
                  since last Jamabandi are
                  entered.
                </label>
              </div>
            </>
          )}

          {/* FINAL LOCK CHECKLIST */}
          {dialogType === "finalLock" && (
            <>
              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={
                    finalChecks.verifiedEntirety
                  }
                  onCheckedChange={(val) =>
                    setFinalChecks({
                      ...finalChecks,
                      verifiedEntirety: !!val,
                    })
                  }
                />

                <label className="text-sm leading-snug">
                  The Jamabandi has been verified
                  in entirety.
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={
                    finalChecks.noContradiction
                  }
                  onCheckedChange={(val) =>
                    setFinalChecks({
                      ...finalChecks,
                      noContradiction: !!val,
                    })
                  }
                />

                <label className="text-sm leading-snug">
                  No contradiction exists with
                  Standing Orders or norms.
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
                  All inaccuracies have been
                  rectified.
                </label>
              </div>
            </>
          )}

          {/* UNLOCK MESSAGE */}
          {dialogType === "unlock" && (
            <div className="rounded-md border border-orange-200 bg-orange-50 p-4">
              <p className="text-sm text-orange-700">
                Are you sure you want to unlock
                the village?
              </p>
            </div>
          )}

          {/* ACTION BUTTON */}
          <Button
            className="mt-4 w-full"
            disabled={
              dialogType === "lock"
                ? !allChecked
                : dialogType === "finalLock"
                ? !allFinalChecked
                : false
            }
            onClick={handleVillageAction}
          >
            {dialogType === "lock"
              ? "Confirm Lock"
              : dialogType === "finalLock"
              ? "Final Submit"
              : "Unlock Village"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default VillageLock;