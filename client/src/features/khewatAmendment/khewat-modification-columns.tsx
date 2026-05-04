import { type ColumnDef } from "@tanstack/react-table";
import { DataTableColumnHeader } from "../jamabandi/data-table-column-header";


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
          <div className="text-right">
            {row.original.areaKanal ?? 0}
          </div>
        ),
      },
      {
        accessorKey: "areaMarla",
        header: "Marla",
        cell: ({ row }) => (
          <div className="text-right">
            {row.original.areaMarla ?? 0}
          </div>
        ),
      },
      {
        accessorKey: "marabbaFoot",
        header: "Sqft",
        cell: ({ row }) => (
          <div className="text-right">
            {row.original.marabbaFoot ?? 0}
          </div>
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

  // 🔥 IMPORTANT FIELD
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


export type LandData = {
  khasraNo: string;
  khewatNo: string;
  khataNo: string;

  soilType: string;
  areaKanal: number;
  areaMarla: number;
  marabbaFoot: number;

  mutationType: string;
  mutationNo: string;
};

export const getLandColumns = (): ColumnDef<LandData>[] => [
  {
    accessorKey: "khewatNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat No" />
    ),
  },
  {
    accessorKey: "khataNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khata No" />
    ),
  },
  {
    accessorKey: "khasraNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khasra No" />
    ),
  },

  {
    accessorKey: "soilType",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Soil Type" />
    ),
  },

  {
    header: "Area",
    columns: [
      { accessorKey: "areaKanal", header: "Kanal" },
      { accessorKey: "areaMarla", header: "Marla" },
      { accessorKey: "marabbaFoot", header: "Sqft" },
    ],
  },

  {
    accessorKey: "mutationType",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Mutation Type" />
    ),
  },
  {
    accessorKey: "mutationNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Mutation No" />
    ),
  },
];