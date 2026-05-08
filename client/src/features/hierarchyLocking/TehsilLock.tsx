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
  districtId: string;
  distLockedStatus: number;
};

const TehsilLock = ({ districtId, distLockedStatus }: Props) => {

  const handleVillageAction = async () => {
    const isLock = distLockedStatus;

    const payload = {
      districtId,
      action:  "UNLOCKED",
      declarations: "NA",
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
      <DialogTrigger asChild>
        {distLockedStatus==1 &&

          <Button variant="destructive">
            Unlock District
          </Button>
        }
      </DialogTrigger>

      <DialogContent className="max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {distLockedStatus==1 
              ? "Unlock District"
                : ""}
          </DialogTitle>
        </DialogHeader>

        <div className="space-y-4 mt-2">
            <>
              <div className="flex items-start space-x-2">
           
                <label className="text-sm leading-snug">
                 Are you sure you want to Unlock district?
                </label>
              </div>
            </>
        

          {/* 🔘 BUTTON */}
          <Button
          variant="destructive"
            className="w-full mt-4"
            onClick={() => {
            
                handleVillageAction();
             
            }}
          >
            {distLockedStatus==1
              ? "Unlock"
              : ""}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default TehsilLock;