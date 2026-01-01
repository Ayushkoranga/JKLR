import type { ColumnDef } from "@tanstack/react-table";

export type ReportType = "DISTRICT" | "TEHSIL" | "VILLAGE";

export type ReportMISColumn = {
  name: string;
  totalKhewats: number;
  totalKhewatsEdited: number;
  totalKhatas: number;
  totalKhatasEdited: number;
  totalKhasras: number;
  totalKhasrasEdited: number;
  khasraEditsPendingWithChecker: number;
  khasraEditsPendingWithApprover: number;
  totalPending: number;
  totalRejected: number;
  totalResubmitted: number;
  totalApprovedFreezed: number;
};
export const getReportMISColumns = (reportType: string) => {
    const locationColumns =
      reportType === "DISTRICT"
        ? [
            { accessorKey: "district_name", header: "District Name" },
          ]
        : reportType === "TEHSIL"
        ? [
            { accessorKey: "district_name", header: "District Name" },
            { accessorKey: "tehsil_name", header: "Tehsil Name" },
          ]
        : reportType === "VILLAGE"
        ? [
            { accessorKey: "district_name", header: "District Name" },
            { accessorKey: "tehsil_name", header: "Tehsil Name" },
            { accessorKey: "village_name", header: "Village Name" },
          ]
        : [];
  
    return [
      ...locationColumns,
  
      { accessorKey: "total_khewats", header: "Total Khewats" },
      { accessorKey: "total_khewats_edited", header: "Khewats Edited" },
      { accessorKey: "total_khatas", header: "Total Khatas" },
      { accessorKey: "total_khatas_edited", header: "Khatas Edited" },
      { accessorKey: "total_khasras", header: "Total Khasras" },
      { accessorKey: "total_khasras_edited", header: "Khasras Edited" },
      {
        accessorKey: "total_khasras_directly_submitted",
        header: "Khasra Directly Submitted",
      },
      { accessorKey: "khasra_pending_checker", header: "Pending with Checker" },
      { accessorKey: "khasra_pending_approver", header: "Pending with Approver" },
      { accessorKey: "total_pending", header: "Total Pending" },
      { accessorKey: "total_rejected", header: "Rejected" },
      { accessorKey: "total_resubmitted", header: "Resubmitted" },
      {
        accessorKey: "total_approved_freezed",
        header: "Approved / Freezed",
      },
    ];
  };
  
  