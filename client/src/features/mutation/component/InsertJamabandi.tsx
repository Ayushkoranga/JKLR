import { useState } from "react";
import { Button } from "@/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { MoreHorizontal } from "lucide-react";
import BacklogMutationForm from "./BacklogMutationForm";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import type { AuthType } from "@/context/AuthProvider";
import useAuth from "@/hooks/useAuth";

interface InsertJamabandiProps {
  mutationId: number;
  districtId: string;
  tehsilId: string;
  villageId: string;
  status:string
}

export default function InsertJamabandi({
  mutationId,
  districtId,
  tehsilId,
  villageId,
  status
}: InsertJamabandiProps) {

  const { auth } = useAuth() as { auth: AuthType };
  const roles = auth?.roles ?? [];
  const isPatwari = roles.includes("ROLE_PATWARI");
  const isMasterAdmin = roles.includes("ROLE_MASTER_ADMIN");
  const isTehsildar = roles.includes("ROLE_TEHSILDAR");
  const isNaibTehsildar = roles.includes("ROLE_NAIB_TEHSILDAR");
  const [openDialog, setOpenDialog] = useState(false);

  const handleAction = () => {
    setOpenDialog(true); // Open dialog on click
  };

//   const handleSuccess = () => {
//     // Close dialog & optionally refresh parent data
//     setTimeout(() => {
//       setOpenDialog(false);
//     }, 300);
//   };

  return (
    <>
    {(
  (isPatwari && (status === "" || status === "MUTATION_CLARIFICATION_REQUIRED")) ||
  (isNaibTehsildar && (status === "MUTATION_SUBMITTED" || status === "MUTATION_EDITED")) ||
  (isTehsildar && status === "MUTATION_VERIFIED")
) && (
  <DropdownMenu>
    <DropdownMenuTrigger asChild>
      <Button variant="ghost" className="h-8 w-8 p-0">
        <MoreHorizontal className="h-4 w-4" />
      </Button>
    </DropdownMenuTrigger>
    <DropdownMenuContent align="end">
      <DropdownMenuItem onClick={handleAction}>
        Mutation
      </DropdownMenuItem>
    </DropdownMenuContent>
  </DropdownMenu>
)}

      <Dialog open={openDialog} onOpenChange={setOpenDialog}>
        <DialogContent className="sm:max-w-[40vw] max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Transactional Mutation</DialogTitle>
          </DialogHeader>

          <BacklogMutationForm
            districtId={districtId}
            tehsilId={tehsilId}
            villageId={villageId}
            mutationId={mutationId}
            // onSuccess={handleSuccess}
          />
        </DialogContent>
      </Dialog>
    </>
  );
}
