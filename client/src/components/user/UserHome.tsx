import { useEffect, useState } from "react";
import DocumentTitle from "../DocumentTitle";
import Dashboard from "./Dashboard";
import { toast } from "sonner";
import { axiosPrivate } from "@/axios/axios";
import { d } from "../utils/crypto";
import type { ApplicationStatus } from "./Dashboard";

type ApplicationType = {
  hasApplied: boolean;
  status: ApplicationStatus;
  applicationDate: string;
}

const UserHome: React.FC = () => {

  const [application, setApplication] = useState<ApplicationType>({
    hasApplied: false,
    status: "NOT_APPLIED",
    applicationDate: ""
  });

  useEffect(() => {
    async function checkIfApplied() {
      try {
        const response = await axiosPrivate.post("/api/user/post-applied");
        const result = JSON.parse(await d(response?.data));
        if (result) {
          setApplication({ ...application, status: result?.status, hasApplied: result?.hasApplied, applicationDate: result?.applicationDate })
        }
      } catch {
        toast.error("Unable to check if already applied.")
      }
    };

    checkIfApplied();
  }, [])

  return (
    <>
      <DocumentTitle title="Home" />
      <Dashboard hasApplied={application?.hasApplied} applicationDate={application.applicationDate} status={application.status} postName="Post-Graduate Diploma in Archaeology" />
    </>
  );
};

export default UserHome;