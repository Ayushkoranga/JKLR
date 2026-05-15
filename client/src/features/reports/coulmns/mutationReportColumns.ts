import type { ColumnDef } from "@tanstack/react-table";
import { createElement } from "react";
import { AuditActions } from "@/features/jamabandi/AuditActions";

export const getMutationColumns = (reportType: string): ColumnDef<any>[] => {
  const locationColumns: ColumnDef<any>[] =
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
    { accessorKey: "total_mutation", header: "Total Mutation" },
    { accessorKey: "pending_at_maker", header: "Pending At Maker" },
    { accessorKey: "checked_by_checker", header: "Checked By Checker" },
    { accessorKey: "pending_at_checker", header: "Pending At Checker" },
    { accessorKey: "approved_by_approver", header: "Approved By Approver" },
    { accessorKey: "pending_at_approver", header: "Pending At Approver" },
    { accessorKey: "sought_clarification", header: "Sought Clarification" },
    { accessorKey: "resubmitted_by_maker", header: "Resubmitted By Maker" },
    { accessorKey: "total_pending", header: "Total Pending" },
    { accessorKey: "total_rejected", header: "Total Rejected" },
  ];
};

export const getAuditColumns = (onViewClick: (record: any) => void): ColumnDef<any>[] => [
  {
    accessorKey: "actions",
    header: "Action",
    cell: (info) => {
      const record = info.row.original;
      return createElement(AuditActions, { record, onViewClick });
    },
  },
  { accessorKey: "remarks", header: "Remarks" },
  { accessorKey: "khewat_no", header: "Khewat No" },
  { accessorKey: "khata_no", header: "Khata No" },
  { accessorKey: "khasra_no", header: "Khasra No" },
  { accessorKey: "cultivator_name", header: "Cultivator Name" },
  { accessorKey: "owner_name", header: "Owner Name" },
];

export const getLockColumns = (reportType: string): ColumnDef<any>[] => {
  const locationColumns: ColumnDef<any>[] =
      reportType === "DISTRICT"
          ? [
              { accessorKey: "dist_name_e", header: "District Name" },
            ]
          : reportType === "TEHSIL"
          ? [
              { accessorKey: "dist_name_e", header: "District Name" },
              { accessorKey: "teh_name_e", header: "Tehsil Name" },
            ]
          : reportType === "VILLAGE"
          ? [
              { accessorKey: "dist_name_e", header: "District Name" },
              { accessorKey: "teh_name_e", header: "Tehsil Name" },
              { accessorKey: "vill_name_e", header: "Village Name" },
            ]
          : [];

  return [
    ...locationColumns,
    { accessorKey: "locked", header: "Whether Locked" },
    { accessorKey: "finalized", header: "Whether Finalized" },
  ];
};


// export const auditColumns: ColumnDef<any>[] = [
//   { accessorKey: "action", header: "Action" },
//   { accessorKey: "remarks", header: "Remarks" },
//   { accessorKey: "khewat_no", header: "Khewat No" },
//   { accessorKey: "khata_no", header: "Khata No" },
//   { accessorKey: "khasra_no", header: "Khasra No" },
//   { accessorKey: "cultivator_name", header: "Cultivator Name" },
//   { accessorKey: "owner_name", header: "Owner Name" },
// ];
