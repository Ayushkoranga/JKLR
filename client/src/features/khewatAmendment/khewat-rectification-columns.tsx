import { type ColumnDef } from "@tanstack/react-table";
import { DataTableColumnHeader } from "../jamabandi/data-table-column-header";
import { MoreHorizontal, Trash2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuTrigger,
  DropdownMenuContent,
  DropdownMenuItem,
} from "@/components/ui/dropdown-menu";

export type KhewatRectificationRow = {
  khewatID: string;
  khewatNo: string;
  ownerStr: string;
  oldKhewatNo?: string | null;
  tarafPattiNm?: string | null;
  khewatRemark?: string | null;
};

//export const khewatRectificationColumns: ColumnDef<KhewatRectificationRow>[] = [
export const getKhewatRectificationColumns = (onDelete: (row: KhewatRectificationRow) => void
  ): ColumnDef<KhewatRectificationRow>[] => [
  {
    id: "action",
    header: () => <div className="text-right">Action</div>,
    cell: ({ row }) => {
      const data = row.original;

      return (
        <div className="flex justify-end">
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon">
                <MoreHorizontal className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>

            <DropdownMenuContent align="end">
              <DropdownMenuItem
                className="text-red-600 cursor-pointer"
                onClick={() => onDelete(data)}
                >
                <Trash2 className="mr-2 h-4 w-4" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      );
    },
  },
  {
    accessorKey: "khewatNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khewat No" />
    ),
  },
  {
    accessorKey: "oldKhewatNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Old Khewat No" />
    ),
  },
  // {
  //   accessorKey: "khewatID",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Khewat ID" />
  //   ),
  // },
  {
    accessorKey: "ownerStr",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Owner Name" />
    ),
  },
  // {
  //   accessorKey: "oldKhewatNo",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Old Khewat No" />
  //   ),
  // },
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

//export const khataRectificationColumns: ColumnDef<KhataRectificationRow>[] = [
export const getKhataRectificationColumns = (onDelete: (row: KhataRectificationRow) => void
  ): ColumnDef<KhataRectificationRow>[] => [
  {
    id: "action",
    header: () => <div className="text-right">Action</div>,
    cell: ({ row }) => {
      const data = row.original;

      return (
        <div className="flex justify-end">
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon">
                <MoreHorizontal className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>

            <DropdownMenuContent align="end">
              <DropdownMenuItem
                className="text-red-600 cursor-pointer"
                onClick={() => onDelete(data)}
                >
                <Trash2 className="mr-2 h-4 w-4" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      );
    },
  },
  // {
  //   accessorKey: "khKhataId",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Khata ID" />
  //   ),
  // },
  {
    accessorKey: "khataNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Khata No" />
    ),
  },
  {
    accessorKey: "oldKhataNo",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="Old Khata Number" />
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
  
];


export type KhasraRectificationRow = {
  khasraId: string;
  khasraNo: string;
  khetName?: string | null;
  areaKanal?: string | number | null;
  areaMarla?: string | number | null;
  khasraRemark?: string | null;
};

//export const khasraRectificationColumns: ColumnDef<KhasraRectificationRow>[] = [
export const getKhasraRectificationColumns = (
  onDelete: (row: KhasraRectificationRow) => void
): ColumnDef<KhasraRectificationRow>[] => [
  {
    id: "action",
    header: () => <div className="text-right">Action</div>,
    cell: ({ row }) => {
      const data = row.original;

      return (
        <div className="flex justify-end">
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon">
                <MoreHorizontal className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>

            <DropdownMenuContent align="end">
              <DropdownMenuItem
                className="text-red-600 cursor-pointer"
                onClick={() => onDelete(data)}
              >
                <Trash2 className="mr-2 h-4 w-4" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      );
    },
  },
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
