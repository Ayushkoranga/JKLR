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
  tehsilId: string;
  villageStatus: string;
};

const TehsilLock = ({ tehsilId, villageStatus }: Props) => {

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
        {villageStatus=="LOCKED" &&

          <Button variant="default">
            Unlock Village
          </Button>
        }
      </DialogTrigger>

      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {villageStatus 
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
              if (villageStatus) {
                handleVillageAction();
              } else {
                handleVillageAction();
              }
            }}
          >
            {villageStatus
              ? "Confirm Lock"
              : villageStatus === "LOCKED"
                ? "Final Submit"
                : "Confirm"}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default TehsilLock;