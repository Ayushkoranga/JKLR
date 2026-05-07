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

type Props = {
  villageId: string;
  status: string;
};

const VillageLock = ({ villageId, status }: Props) => {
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
    const isLock = status === "READY_FOR_LOCK";

    const payload = {
      villageId,
      action: isLock ? "LOCKED" : "FINALIZED",
      declarations: isLock ? checks : finalChecks,
    };

    // console.log(payload)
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
      <DialogTrigger asChild>
        {['READY_FOR_LOCK', 'LOCKED'].includes(status)  &&

          <Button variant={status === "READY_FOR_LOCK" ? "default" : "destructive"}>
             {status === "READY_FOR_LOCK" ? "Lock" : (status == "LOCKED" ? "Final Lock" : "Unlock")}
            {/* {status === "READY_FOR_LOCK" ? "Lock Village" : "Unlock Village"} */}
          </Button>
        }
      </DialogTrigger>

      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {status === "READY_FOR_LOCK"
              ? "Lock Village"
              : status === "LOCKED"
                ? "Finalise Jamabandi"
                : "Unlock Village"}
          </DialogTitle>
        </DialogHeader>

        <div className="space-y-4 mt-2">

          {/* 🔒 LOCK CHECKLIST */}
          {status === "READY_FOR_LOCK" && (
            <>
              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={checks.draftJamabandi}
                  onCheckedChange={(val) =>
                    setChecks({ ...checks, draftJamabandi: !!val })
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
                    setChecks({ ...checks, backlogMutationsValid: !!val })
                  }
                />
                <label className="text-sm">
                  All backlog mutations entered are valid as per Standing Order 23-A.
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={checks.landExtentMatches}
                  onCheckedChange={(val) =>
                    setChecks({ ...checks, landExtentMatches: !!val })
                  }
                />
                <label className="text-sm">
                  The extent of State land and common land matches physical Jamabandi.
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={checks.mutationsSinceLastJamabandi}
                  onCheckedChange={(val) =>
                    setChecks({ ...checks, mutationsSinceLastJamabandi: !!val })
                  }
                />
                <label className="text-sm">
                  Only valid backlog mutations since last Jamabandi are entered.
                </label>
              </div>
            </>
          )}

          {/* ✅ FINAL CHECKLIST */}
          {status === "LOCKED" && (
            <>
              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={finalChecks.verifiedEntirety}
                  onCheckedChange={(val) =>
                    setFinalChecks({ ...finalChecks, verifiedEntirety: !!val })
                  }
                />
                <label className="text-sm leading-snug">
                  The Jamabandi has been verified in entirety, and entries have been rectified in line with standing orders and grievance redressal camps.
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={finalChecks.noContradiction}
                  onCheckedChange={(val) =>
                    setFinalChecks({ ...finalChecks, noContradiction: !!val })
                  }
                />
                <label className="text-sm leading-snug">
                  The present Jamabandi does not contain anything contrary to applicable Standing Orders, statutory instructions, or prevailing norms.
                </label>
              </div>

              <div className="flex items-start space-x-2">
                <Checkbox
                  checked={finalChecks.allErrorsRectified}
                  onCheckedChange={(val) =>
                    setFinalChecks({ ...finalChecks, allErrorsRectified: !!val })
                  }
                />
                <label className="text-sm leading-snug">
                  All inaccuracies from digitisation or backlog mutation have been rectified and data is correct as per norms.
                </label>
              </div>
            </>
          )}

          {/* 🔘 BUTTON */}
          <Button
            className="w-full mt-4"
            disabled={
              status === "READY_FOR_LOCK"
                ? !allChecked
                : status === "LOCKED"
                  ? !allFinalChecked
                  : false
            }
            onClick={() => {
              if (status === "READY_FOR_LOCK") {
                handleVillageAction();
              } else if (status === "LOCKED") {
                handleVillageAction();
              }
            }}
          >
            {status === "READY_FOR_LOCK"
              ? "Confirm Lock"
              : status === "LOCKED"
                ? "Final Submit"
                : "Confirm"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default VillageLock;