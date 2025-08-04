import React from "react";
import { Button } from "@/components/ui/button"; // Assuming shadcn/ui
import { Badge } from "@/components/ui/badge";
import { useNavigate } from "react-router-dom";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";

export type ApplicationStatus = "NOT_APPLIED" | "SUBMITTED" | "UNDER_REVIEW" | "APPROVED" | "REJECTED";

interface UserDashboardProps {
  hasApplied: boolean;
  status?: ApplicationStatus;
  applicationDate?: string;
  postName?: string;
}

const Dashboard: React.FC<UserDashboardProps> = ({
  hasApplied,
  status = "NOT_APPLIED",
  applicationDate,
  postName,
}) => {
  const navigate = useNavigate();

  const { auth } = useAuth() as { auth: AuthType }

  const handleAction = () => {
    if (!hasApplied) {
      navigate("/user/apply");
    } else {
      navigate("/application-details");
    }
  };

  return (
    <div className="min-h-screen bg-gray-100 py-10 px-4">
      <div className="max-w-3xl mx-auto bg-white shadow-md rounded-xl p-6">
        <h2 className="text-2xl font-bold text-gray-800 mb-2">Welcome, {auth?.name} 👋</h2>

        <div className="mt-4">
          {!hasApplied ? (
            <>
              <p className="text-gray-600 mb-4">
                You haven’t applied for the post yet. Start your application now.
              </p>
              <Button onClick={handleAction} className="cursor-pointer">Apply for Post</Button>
            </>
          ) : (
            <>
              <p className="text-gray-700 mb-2">
                You applied for <strong>{postName}</strong> on <strong>{applicationDate}</strong>.
              </p>
              <div className="flex items-center gap-2 mb-4">
                <span className="text-gray-600">Application Status:</span>
                <Badge variant="outline" className="uppercase tracking-wide">
                  {status.replace("_", " ")}
                </Badge>
              </div>
              <Button onClick={handleAction} variant="secondary">
                View Application
              </Button>
            </>
          )}
        </div>

        <hr className="my-6 border-gray-200" />

        <div>
          <h3 className="text-lg font-semibold text-gray-800 mb-2">Important Dates</h3>
          <ul className="list-disc list-inside text-gray-600">
            <li>Last date to apply: July 31, 2025</li>
            <li>Admit card release: August 15, 2025</li>
            <li>Exam date: September 1, 2025</li>
          </ul>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
