import type { ColumnDef } from "@tanstack/react-table";

export type MutationReportType = "DISTRICT" | "TEHSIL" | "VILLAGE";

export const getMutationColumns = (reportType: string): ColumnDef<any>[] => {

  const locationColumns: ColumnDef<any>[] =
    reportType === "DISTRICT"
      ? [
          { id: "district", accessorKey: "district_name", header: "District Name" },
        ]
      : reportType === "TEHSIL"
      ? [
          //{ id: "district", accessorKey: "district_name", header: "District Name" },
          { id: "tehsil", accessorKey: "tehsil_name", header: "Tehsil Name" },
        ]
      : [
        //   { id: "district", accessorKey: "district_name", header: "District Name" },
        //   { id: "tehsil", accessorKey: "tehsil_name", header: "Tehsil Name" },
          { id: "village", accessorKey: "village_name", header: "Village Name" },
        ];

  return [
    ...locationColumns,

    { id: "total_mutation", accessorKey: "total_mutation", header: "Total Mutation" },
    { id: "pending_at_maker", accessorKey: "pending_at_maker", header: "Pending At Maker" },
    { id: "checked_by_checker", accessorKey: "checked_by_checker", header: "Checked By Checker" },
    { id: "pending_at_checker", accessorKey: "pending_at_checker", header: "Pending At Checker" },
    { id: "approved_by_approver", accessorKey: "approved_by_approver", header: "Approved By Approver" },
    { id: "pending_at_approver", accessorKey: "pending_at_approver", header: "Pending At Approver" },
    { id: "sought_clarification", accessorKey: "sought_clarification", header: "Sought Clarification" },
    { id: "resubmitted_by_maker", accessorKey: "resubmitted_by_maker", header: "Resubmitted By Maker" },
    { id: "total_pending", accessorKey: "total_pending", header: "Total Pending" },
    { id: "total_rejected", accessorKey: "total_rejected", header: "Total Rejected" },
  ];
};
