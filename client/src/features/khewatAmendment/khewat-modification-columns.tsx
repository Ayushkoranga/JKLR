import { useState } from "react";
import { type ColumnDef } from "@tanstack/react-table";
import { DataTableColumnHeader } from "../jamabandi/data-table-column-header";
import { Button } from "@/components/ui/button";

// ─────────────────────────────────────────────────────────────────────────────
// Owner
// ─────────────────────────────────────────────────────────────────────────────

export type OwnerData = {
  ownerId: string;
  ownerName: string;
  relation: string;
  parentage: string;
  casteName: string;
  address: string;
  areaKanal: number;
  areaMarla: number;
  marabbaFoot: number;
  landType: string;
  landSubType: string;
  khewatNo?: string;
};

export const getOwnerColumns = (): ColumnDef<OwnerData>[] => [
  {
    accessorKey: "khewatNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat No" />
    ),
    cell: ({ row }) => row.original.khewatNo || "-",
  },
  {
    accessorKey: "ownerName",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Owner Name" />
    ),
    cell: ({ row }) => row.original.ownerName || "-",
  },
  {
    accessorKey: "relation",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Relation" />
    ),
    cell: ({ row }) => row.original.relation || "-",
  },
  {
    accessorKey: "parentage",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Parentage" />
    ),
    cell: ({ row }) => row.original.parentage || "-",
  },
  {
    accessorKey: "casteName",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Caste" />
    ),
    cell: ({ row }) => row.original.casteName || "-",
  },
  {
    accessorKey: "address",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Address" />
    ),
    cell: ({ row }) => row.original.address || "-",
  },
  {
    header: "Area",
    columns: [
      {
        accessorKey: "areaKanal",
        header: "Kanal",
        cell: ({ row }) => (
          <div className="text-right">{row.original.areaKanal ?? 0}</div>
        ),
      },
      {
        accessorKey: "areaMarla",
        header: "Marla",
        cell: ({ row }) => (
          <div className="text-right">{row.original.areaMarla ?? 0}</div>
        ),
      },
      {
        accessorKey: "marabbaFoot",
        header: "Sqft",
        cell: ({ row }) => (
          <div className="text-right">{row.original.marabbaFoot ?? 0}</div>
        ),
      },
    ],
  },
  {
    accessorKey: "landType",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Land Type" />
    ),
    cell: ({ row }) => row.original.landType || "-",
  },
  {
    accessorKey: "landSubType",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Land Sub Type" />
    ),
    cell: ({ row }) => row.original.landSubType || "-",
  },
];

// ─────────────────────────────────────────────────────────────────────────────
// Cultivator
// ─────────────────────────────────────────────────────────────────────────────

export type CultivatorData = {
  cultivatorId: string;
  cultivatorName: string;
  relation: string;
  parentage: string;
  casteName: string;
  address: string;
  share: string;
  areaKanal: number;
  areaMarla: number;
  marabbaFoot: number;
  landType: string;
  landSubType: string;
  khewatNo?: string;
  khataNo?: string;
};

export const getCultivatorColumns = (): ColumnDef<CultivatorData>[] => [
  {
    accessorKey: "khewatNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat No" />
    ),
    cell: ({ row }) => row.original.khewatNo || "-",
  },
  {
    accessorKey: "khataNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khata No" />
    ),
    cell: ({ row }) => row.original.khataNo || "-",
  },
  {
    accessorKey: "cultivatorName",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Cultivator Name" />
    ),
    cell: ({ row }) => row.original.cultivatorName || "-",
  },
  {
    accessorKey: "relation",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Relation" />
    ),
    cell: ({ row }) => row.original.relation || "-",
  },
  {
    accessorKey: "parentage",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Parentage" />
    ),
    cell: ({ row }) => row.original.parentage || "-",
  },
  {
    accessorKey: "casteName",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Caste" />
    ),
    cell: ({ row }) => row.original.casteName || "-",
  },
  {
    accessorKey: "address",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Address" />
    ),
    cell: ({ row }) => row.original.address || "-",
  },
  {
    accessorKey: "share",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Share" />
    ),
    cell: ({ row }) => row.original.share || "-",
  },
  {
    header: "Area",
    columns: [
      {
        accessorKey: "areaKanal",
        header: "Kanal",
        cell: ({ row }) => (
          <div className="text-right">{row.original.areaKanal ?? 0}</div>
        ),
      },
      {
        accessorKey: "areaMarla",
        header: "Marla",
        cell: ({ row }) => (
          <div className="text-right">{row.original.areaMarla ?? 0}</div>
        ),
      },
      {
        accessorKey: "marabbaFoot",
        header: "Sqft",
        cell: ({ row }) => (
          <div className="text-right">{row.original.marabbaFoot ?? 0}</div>
        ),
      },
    ],
  },
  {
    accessorKey: "landType",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Land Type" />
    ),
    cell: ({ row }) => row.original.landType || "-",
  },
  {
    accessorKey: "landSubType",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Land Sub Type" />
    ),
    cell: ({ row }) => row.original.landSubType || "-",
  },
];

// ─────────────────────────────────────────────────────────────────────────────
// Land — updated type with nested arrays instead of flat strings
// ─────────────────────────────────────────────────────────────────────────────

// export type LandSoilDetail = {
//   soil_id: string;
//   soilName: string;
//   area_kanal: number;
//   area_marla: number;
//   marabbaFoot: number;
// };

// export type LandMutationDetail = {
//   mut_type: string;
//   mut_type_e: string;
//   mut_no: string;
// };

// export type LandData = {
//   // IDs needed for edit pre-fill
//   id?: number;
//   khasraId?: string;
//   khewatId?: string;
//   khataId?: string;

//   // Display keys
//   khasraNo: string;
//   khewatNo: string;
//   khataNo: string;

//   // Nested arrays — NOT flat strings anymore
//   soilDetails: LandSoilDetail[];
//   mutationDetails: LandMutationDetail[];
// };

 export type LandData = {
  khewatNo: string;
  khataNo: string;
  khasraNo: string;
  soilName: string;
  mutationType: string;
  areaKanal: number;
  areaMarla: number;
  marabbaFoot: number;
  mutationNo: string;
};
// ─────────────────────────────────────────────────────────────────────────────
// ExpandableDetailCell — lives HERE (same file as LandData type & getLandColumns)
// Self-contained: manages its own open/close state, needs no external state
// ─────────────────────────────────────────────────────────────────────────────

// const ExpandableDetailCell = ({ row }: { row: LandData }) => {
//   const [open, setOpen] = useState(false);

//   return (
//     <div className="min-w-[300px]">
//       <Button
//         size="sm"
//         variant="ghost"
//         className="text-xs h-7 px-2"
//         onClick={() => setOpen((o) => !o)}
//       >
//         {open ? "▲ Hide Details" : "▼ View Details"}
//       </Button>

//       {open && (
//         <div className="mt-2 space-y-3 pr-2">
//           {/* ── Soil sub-table ── */}
//           <div>
//             <p className="text-xs font-semibold text-blue-700 mb-1">
//               Soil Details ({row.soilDetails.length})
//             </p>
//             {row.soilDetails.length === 0 ? (
//               <p className="text-xs text-muted-foreground">No soil records</p>
//             ) : (
//               <table className="w-full text-xs border rounded overflow-hidden">
//                 <thead className="bg-muted">
//                   <tr>
//                     <th className="px-2 py-1 text-left font-medium">Soil Type</th>
//                     <th className="px-2 py-1 text-right font-medium">Kanal</th>
//                     <th className="px-2 py-1 text-right font-medium">Marla</th>
//                     <th className="px-2 py-1 text-right font-medium">Sqft</th>
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {row.soilDetails.map((s, i) => (
//                     <tr
//                       key={i}
//                       className={
//                         i % 2 === 0
//                           ? "bg-white dark:bg-gray-900"
//                           : "bg-gray-50 dark:bg-gray-800"
//                       }
//                     >
//                       <td className="px-2 py-1 border-t">{s.soilName || "-"}</td>
//                       <td className="px-2 py-1 border-t text-right">{s.area_kanal ?? 0}</td>
//                       <td className="px-2 py-1 border-t text-right">{s.area_marla ?? 0}</td>
//                       <td className="px-2 py-1 border-t text-right">{s.marabbaFoot ?? 0}</td>
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>

//           {/* ── Mutation sub-table ── */}
//           <div>
//             <p className="text-xs font-semibold text-green-700 mb-1">
//               Mutation Details ({row.mutationDetails.length})
//             </p>
//             {row.mutationDetails.length === 0 ? (
//               <p className="text-xs text-muted-foreground">No mutation records</p>
//             ) : (
//               <table className="w-full text-xs border rounded overflow-hidden">
//                 <thead className="bg-muted">
//                   <tr>
//                     <th className="px-2 py-1 text-left font-medium">Mutation Type</th>
//                     <th className="px-2 py-1 text-left font-medium">Mutation No</th>
//                   </tr>
//                 </thead>
//                 <tbody>
//                   {row.mutationDetails.map((m, i) => (
//                     <tr
//                       key={i}
//                       className={
//                         i % 2 === 0
//                           ? "bg-white dark:bg-gray-900"
//                           : "bg-gray-50 dark:bg-gray-800"
//                       }
//                     >
//                       <td className="px-2 py-1 border-t">{m.mut_type_e || "-"}</td>
//                       <td className="px-2 py-1 border-t">{m.mut_no || "-"}</td>
//                     </tr>
//                   ))}
//                 </tbody>
//               </table>
//             )}
//           </div>
//         </div>
//       )}
//     </div>
//   );
// };

// ─────────────────────────────────────────────────────────────────────────────
// getLandColumns — onEdit callback passed from parent for the Edit button
// ─────────────────────────────────────────────────────────────────────────────

// export const getLandColumns = (
//   onEdit?: (row: LandData) => void
// ): ColumnDef<LandData>[] => [
//   {
//     accessorKey: "khewatNo",
//     header: ({ column }) => (
//       <DataTableColumnHeader column={column} title="Khewat No" />
//     ),
//     cell: ({ row }) => row.original.khewatNo || "-",
//   },
//   {
//     accessorKey: "khataNo",
//     header: ({ column }) => (
//       <DataTableColumnHeader column={column} title="Khata No" />
//     ),
//     cell: ({ row }) => row.original.khataNo || "-",
//   },
//   {
//     accessorKey: "khasraNo",
//     header: ({ column }) => (
//       <DataTableColumnHeader column={column} title="Khasra No" />
//     ),
//     cell: ({ row }) => row.original.khasraNo || "-",
//   },
//   {
//     // Summary counts so user knows what's inside before expanding
//     id: "soilCount",
//     header: "Soil / Mutation",
//     cell: ({ row }) => (
//       <span className="text-xs text-muted-foreground">
//         {row.original.soilDetails.length} soil,{" "}
//         {row.original.mutationDetails.length} mutation
//       </span>
//     ),
//   },
//   {
//     // Expandable detail cell — all expand logic is self-contained inside
//     id: "details",
//     header: "Details",
//     cell: ({ row }) => <ExpandableDetailCell row={row.original} />,
//   },
//   // {
//   //   id: "actions",
//   //   header: "Actions",
//   //   cell: ({ row }) => (
//   //     <Button
//   //       size="sm"
//   //       variant="outline"
//   //       onClick={() => onEdit(row.original)}
//   //     >
//   //       Edit
//   //     </Button>
//   //   ),
//   // },
// ];


export const getLandColumns = (): ColumnDef<LandData>[] => [
  {
    accessorKey: "khewatNo",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Khewat" />,
    cell: ({ row }) => row.original.khewatNo || "-",
  },
  {
    accessorKey: "khataNo",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Khata" />,
    cell: ({ row }) => row.original.khataNo || "-",
  },
  {
    accessorKey: "khasraNo",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Khasra" />,
    cell: ({ row }) => row.original.khasraNo || "-",
  },
  {
    accessorKey: "soilName",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Soil" />,
    cell: ({ row }) => row.original.soilName || "-",
  },
  {
    accessorKey: "areaKanal",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Kanal" />,
    cell: ({ row }) => <div className="text-right">{row.original.areaKanal ?? 0}</div>,
  },
  {
    accessorKey: "areaMarla",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Marla" />,
    cell: ({ row }) => <div className="text-right">{row.original.areaMarla ?? 0}</div>,
  },
  {
    accessorKey: "marabbaFoot",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Sqft" />,
    cell: ({ row }) => <div className="text-right">{row.original.marabbaFoot ?? 0}</div>,
  },
  {
    accessorKey: "mutationType",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Mutation" />,
    cell: ({ row }) => row.original.mutationType || "-",
  },
  {
    accessorKey: "mutationNo",
    header: ({ column }) => <DataTableColumnHeader column={column} title="Mutation No" />,
    cell: ({ row }) => row.original.mutationNo || "-",
  },
];



export type AgristackData = {
  khasraNo: string;
  surveyNumber: string;
  farmlandPlotId: string;
  landVillageCode: string;
  villageName: string;
  acquisitionType: string;
  acquisitionTypeName: string;
  ownershipType: string;
  ownershipTypeName: string;
  khataNumber: string;
  mainOwnerNumber: string;
  ownerNumber: string;
  ownerNameII: string;
  identifierNameRawII: string;
  ownerExtent: string;
  totalPlotArea: string;
};

export const getAgristackColumns = (): ColumnDef<AgristackData>[] => [
  {
    accessorKey: "farmlandPlotId",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Farmland Plot Id"
      />
    ),
    cell: ({ row }) => row.original.farmlandPlotId || "-",
  },

  {
    accessorKey: "landVillageCode",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Land Village Code"
      />
    ),
    cell: ({ row }) => row.original.landVillageCode || "-",
  },

  {
    accessorKey: "mainOwnerNumber",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Main Owner Number"
      />
    ),
    cell: ({ row }) => row.original.mainOwnerNumber || "-",
  },

  {
    accessorKey: "ownerExtent",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Owner Extent"
      />
    ),
    cell: ({ row }) => row.original.ownerExtent || "-",
  },

  {
    accessorKey: "ownerNumber",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Owner Number"
      />
    ),
    cell: ({ row }) => row.original.ownerNumber || "-",
  },

  {
    accessorKey: "surveyNumber",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Survey Number"
      />
    ),
    cell: ({ row }) => row.original.surveyNumber || "-",
  },

  {
    accessorKey: "totalPlotArea",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Total Plot Area"
      />
    ),
    cell: ({ row }) => row.original.totalPlotArea || "-",
  },

  {
    accessorKey: "ownershipType",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Ownership Type"
      />
    ),
    cell: ({ row }) => row.original.ownershipType || "-",
  },

  // {
  //   accessorKey: "landUnitType",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader
  //       column={column}
  //       title="Land Unit Type"
  //     />
  //   ),
  //   cell: ({ row }) => row.original.landUnitType || "-",
  // },

  {
    accessorKey: "ownerNameII",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Owner Name II"
      />
    ),
    cell: ({ row }) => row.original.ownerNameII || "-",
  },

  {
    accessorKey: "identifierNameRawII",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Identifier Name Raw II"
      />
    ),
    cell: ({ row }) => row.original.identifierNameRawII || "-",
  },

  {
    accessorKey: "khataNumber",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Khata Number"
      />
    ),
    cell: ({ row }) => row.original.khataNumber || "-",
  },

  // {
  //   accessorKey: "acquisitionDate",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader
  //       column={column}
  //       title="Acquisition Date"
  //     />
  //   ),
  //   cell: ({ row }) => row.original.acquisitionDate || "-",
  // },

  {
    accessorKey: "acquisitionType",
    header: ({ column }) => (
      <DataTableColumnHeader
        column={column}
        title="Acquisition Type"
      />
    ),
    cell: ({ row }) => row.original.acquisitionTypeName || "-",
  },
];