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

const TehsilLock = ({ villageId, status }: Props) => {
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
      "/api/v1/village-action",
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
        {status &&

          <Button variant={status  ? "default" : "destructive"}>
            {status  ? "Lock"  : "Unlock"}
          </Button>
        }
      </DialogTrigger>

      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {status 
              ? "Lock Tehsil"
                : "Unlock Tehsil"}
          </DialogTitle>
        </DialogHeader>

        <div className="space-y-4 mt-2">
            <>
              <div className="flex items-start space-x-2">
           
                <label className="text-sm leading-snug">
                  The Jamabandi has been verified in entirety, and entries have been rectified in line with standing orders and grievance redressal camps.
                </label>
              </div>
            </>
        

          {/* 🔘 BUTTON */}
          <Button
            className="w-full mt-4"
            onClick={() => {
              if (status) {
                handleVillageAction();
              } else {
                handleVillageAction();
              }
            }}
          >
            {status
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

export default TehsilLock;