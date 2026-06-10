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
      {accessorKey: "total_khasras_pending_maker",header: "Khasras Pending At Maker",},
      { accessorKey: "khasra_checked_by_checker", header: "Khasra Checked By Checker" },
      { accessorKey: "total_pending_checker", header: "Pending At Checker" },
      { accessorKey: "total_approved_by_approver", header: "Approved By Approver" },
      { accessorKey: "total_pending_approver", header: "Pending At Approver" },
      { accessorKey: "total_sought_clarification_by_checker", header: "Sought Clarification By Checker" },
      {
        accessorKey: "total_resubmitted_by_maker",
        header: "Resubmitted By Maker",
      },
       { accessorKey: "total_pending", header: "Total Pending" },
        { accessorKey: "total_rejected", header: "Total Rejected" }
    ];
  };

  export const getErrorReportMISColumns = () => {
    return [
      // {
      //   accessorKey: "sr_no",
      //   header: "S.No",
      // },
      {
        accessorKey: "district_name",
        header: "District",
      },
      {
        accessorKey: "tehsil_name",
        header: "Tehsil",
      },
      {
        accessorKey: "village_name",
        header: "Village",
      },
      {
        accessorKey: "total_errors",
        header: "Total Errors",
      },
  
      // ───────── Land Revenue Portal ─────────
      {
        header: "Total Errors from Land Revenue Portal",
        columns: [
          {
            accessorKey: "total_land_revenue_quasi_errors",
            header: "Quasi Judicial",
          },
          {
            accessorKey: "total_land_revenue_non_quasi_errors",
            header: "Non Quasi Judicial / Clerical Error",
          },
        ],
      },
  
      // ───────── Grievance Register ─────────
      {
        header: "Total Errors from Grievance Register",
        columns: [
          {
            accessorKey: "total_grievance_quasi_errors",
            header: "Quasi Judicial",
          },
          {
            accessorKey: "total_grievance_non_quasi_errors",
            header: "Non Quasi Judicial / Clerical Error",
          },
        ],
      },
  
      {
        accessorKey: "total_no_errors",
        header: "Total No. forwarded for freezing without errors",
      },
      {
        accessorKey: "total_other_errors",
        header: "Total Errors Others",
      },
    ];
  };
  

  
  