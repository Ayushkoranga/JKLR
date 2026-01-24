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
  lagganMall?: number | string | null;
  lagganSiva?: number | string | null;
};

//export const khataRectificationColumns: ColumnDef<KhataRectificationRow>[] = [
export const getKhataRectificationColumns = (
  onDelete: (row: KhataRectificationRow) => void
): ColumnDef<KhataRectificationRow>[] => [
  // ✅ Action (grouped header + empty subheader)
  {
    header: "Action",
    columns: [
      {
        id: "action",
        header: "",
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
    ],
  },

  // ✅ Khata No (grouped header + empty subheader)
  {
    header: "Khata No",
    columns: [
      {
        accessorKey: "khataNo",
        header: "",
      },
    ],
  },

  // ✅ Old Khata Number (grouped header + empty subheader)
  {
    header: "Old Khata Number",
    columns: [
      {
        accessorKey: "oldKhataNo",
        header: "",
      },
    ],
  },

  // ✅ Rent (grouped header + 2 sub columns)
  {
    header: "Rent",
    columns: [
      {
        accessorKey: "lagganMall",
        header: "Mall",
        cell: ({ row }) => {
          const v = row.original.lagganMall;
          return <div className="text-right">{v ?? "-"}</div>;
        },
        size: 120,
      },
      {
        accessorKey: "lagganSiva",
        header: "Siva",
        cell: ({ row }) => {
          const v = row.original.lagganSiva;
          return <div className="text-right">{v ?? "-"}</div>;
        },
        size: 120,
      },
    ],
  },

  // ✅ Kast Str (grouped header + empty subheader)
  {
    header: "Kast Str",
    columns: [
      {
        accessorKey: "kastStr",
        header: "",
      },
    ],
  },

  // ✅ Khata Remarks (grouped header + empty subheader)
  {
    header: "Khata Remarks",
    columns: [
      {
        accessorKey: "khataRemarks",
        header: "",
      },
    ],
  },
];

export type KhasraRectificationRow = {
  khasraId: string;
  khasraNo: string;
  khetName?: string | null;
  soil_details?: {
    qism_zameen: string;
    area_kanal: number;
    area_marla: number;
  }[];
  mutation_details?: {
    mut_type_e: string;
    mut_no: string;
  }[];
  totalKanal?: number;   // ✅ ADD THIS
  totalMarla?: number;   // ✅ ADD THIS
  areaKanal?: string | number | null;
  areaMarla?: string | number | null;
   
};

//export const khasraRectificationColumns: ColumnDef<KhasraRectificationRow>[] = [
export const getKhasraRectificationColumns = (
  onDelete: (row: KhasraRectificationRow) => void
): ColumnDef<KhasraRectificationRow>[] => [
  // ✅ Action (grouped header + empty subheader)
  {
    header: "Action",
    columns: [
      {
        id: "action",
        header: "",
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
    ],
  },

  // ✅ Khasra No (grouped header + empty subheader)
  {
    header: "Khasra No",
    columns: [
      {
        accessorKey: "khasraNo",
        header: "",
      },
    ],
  },

  // ✅ Area With Type (group header + 3 sub headers)
  {
    header: "Area With Type",
    columns: [
      {
        accessorKey: "qism_zameen",
        header: "Qism Zameen",
        cell: ({ row }) => {
          const soils = row.original.soil_details || [];

          return (
            <div>
              {soils.map((soil, index) => (
                <div
                  key={index}
                  className={`py-1 ${
                    index < soils.length - 1 ? "border-b border-gray-300" : ""
                  }`}
                  style={{ whiteSpace: "nowrap" }}
                >
                  {soil.qism_zameen}
                </div>
              ))}

              {/* ✅ only khasra total */}
              <div className="font-bold pt-2" style={{ whiteSpace: "nowrap" }}>
                <span>Total</span>
              </div>
            </div>
          );
        },
        size: 200,
      },

      {
        id: "marla",
        header: "Marla",
        cell: ({ row }) => {
          const soils = row.original.soil_details || [];
          const totals = row.original.totalMarla ?? 0;

          return (
            <div>
              {soils.map((soil, index) => (
                <div
                  key={index}
                  className={`py-1 ${
                    index < soils.length - 1 ? "border-b border-gray-300" : ""
                  }`}
                  style={{ whiteSpace: "nowrap" }}
                >
                  {soil.area_marla}
                </div>
              ))}

              <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
                <span>{totals}</span>
              </div>
            </div>
          );
        },
        size: 100,
      },

      {
        id: "kanal",
        header: "Kanal",
        cell: ({ row }) => {
          const soils = row.original.soil_details || [];
          const totals = row.original.totalKanal ?? 0;

          return (
            <div>
              {soils.map((soil, index) => (
                <div
                  key={index}
                  className={`py-1 ${
                    index < soils.length - 1 ? "border-b border-gray-300" : ""
                  }`}
                  style={{ whiteSpace: "nowrap" }}
                >
                  {soil.area_kanal}
                </div>
              ))}

              <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
                <span>{totals}</span>
              </div>
            </div>
          );
        },
        size: 100,
      },
    ],
  },
  // ✅ Mutation Details (NEW GROUP)
  // {
  //   header: "Mutation Details",
  //   columns: [
  //     {
  //       id: "mutationType",
  //       header: "Mutation Type",
  //       cell: ({ row }) => {
  //         const muts = row.original.mutation_details || [];

  //         return (
  //           <div>
  //             {muts.length === 0 ? (
  //               <div className="text-muted-foreground">-</div>
  //             ) : (
  //               muts.map((m, index) => (
  //                 <div
  //                   key={index}
  //                   className={`py-1 ${
  //                     index < muts.length - 1 ? "border-b border-gray-300" : ""
  //                   }`}
  //                   style={{ whiteSpace: "nowrap" }}
  //                 >
  //                   {m.mut_type_e}
  //                 </div>
  //               ))
  //             )}
  //           </div>
  //         );
  //       },
  //       size: 200,
  //     },

  //     {
  //       id: "mutationNo",
  //       header: "Mutation No",
  //       cell: ({ row }) => {
  //         const muts = row.original.mutation_details || [];

  //         return (
  //           <div>
  //             {muts.length === 0 ? (
  //               <div className="text-muted-foreground">-</div>
  //             ) : (
  //               muts.map((m, index) => (
  //                 <div
  //                   key={index}
  //                   className={`py-1 ${
  //                     index < muts.length - 1 ? "border-b border-gray-300" : ""
  //                   }`}
  //                   style={{ whiteSpace: "nowrap" }}
  //                 >
  //                   {m.mut_no}
  //                 </div>
  //               ))
  //             )}
  //           </div>
  //         );
  //       },
  //       size: 150,
  //     },
  //   ],
  // },

  {
    header: "Mutation Details",
    columns: [
      {
        id: "mutationType",
        header: "",
        cell: ({ row }) => {
          const muts = row.original.mutation_details || [];

          if (muts.length === 0) {
            return <div className="text-muted-foreground">-</div>;
          }
          return (
            <div>
              {muts.map((m, index) => {
                // if mut_no is already a string like "123" or "123,456"
                const mutNo = (m.mut_no ?? "").toString().trim();

                return (
                  <div
                    key={index}
                    className={`py-1 ${
                      index < muts.length - 1 ? "border-b border-gray-300" : ""
                    }`}
                    style={{ whiteSpace: "nowrap" }}
                  >
                    {/* ✅ Type + No in one line */}
                    {m.mut_type_e}
                    {mutNo ? ` - ${mutNo}` : ""}
                  </div>
                );
              })}
            </div>
          );
        },
        size: 250,
      },
    ],
  }
];

