import { type ColumnDef } from "@tanstack/react-table";
import { DataTableColumnHeader } from "../jamabandi/data-table-column-header";

export type KhewatRectificationRow = {
  khewatId: string;
  khewatNo: string;
  ownerStr: string;
  khewatPeriod?: string | null;
  tarafPattiNm?: string | null;
  khewatRemark?: string | null;
};

export const khewatRectificationColumns: ColumnDef<KhewatRectificationRow>[] = [
  {
    accessorKey: "khewatNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat No" />
    ),
  },
  {
    accessorKey: "khewatID",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat ID" />
    ),
  },
  {
    accessorKey: "ownerStr",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Owner Name" />
    ),
  },
  {
    accessorKey: "khewatPeriod",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat Period" />
    ),
  },
  {
    accessorKey: "tarafPattiNm",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Taraf / Patti Name" />
    ),
  },
  {
    accessorKey: "khewatRemark",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat Remark" />
    ),
  },
];



export type KhataRectificationRow = {
  khKhataId: string;
  khataNo: string | null;
  khataRemarks: string | null;
  createBy: string | null;
  kastStr: string | null;
};

export const khataRectificationColumns: ColumnDef<KhataRectificationRow>[] = [
  {
    accessorKey: "khKhataId",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khata ID" />
    ),
  },
  {
    accessorKey: "khataNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khata No" />
    ),
  },
  {
    accessorKey: "kastStr",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Kast Str" />
    ),
  },
  {
    accessorKey: "khataRemarks",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khata Remarks" />
    ),
  },
  {
    accessorKey: "createBy",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Created By" />
    ),
  },
];


export type KhasraRectificationRow = {
  khasraId: string;
  khasraNo: string;
  khetName?: string | null;
  areaKanal?: string | number | null;
  areaMarla?: string | number | null;
  khasraRemark?: string | null;
};

export const khasraRectificationColumns: ColumnDef<KhasraRectificationRow>[] = [
  {
    accessorKey: "khasraId",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khasra ID" />
    ),
  },
  {
    accessorKey: "khasraNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khasra No" />
    ),
  },
  {
    accessorKey: "khetName",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khet Name" />
    ),
  },
  {
    accessorKey: "areaKanal",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Area Kanal" />
    ),
  },
  {
    accessorKey: "areaMarla",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Area Marla" />
    ),
  },
  {
    accessorKey: "khasraRemark",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khasra Remark" />
    ),
  },
];