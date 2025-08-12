
import { type ColumnDef } from "@tanstack/react-table"

import { MoreHorizontal } from "lucide-react"



import { Button } from "@/components/ui/button"
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuLabel,
    DropdownMenuSeparator,
    DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { DataTableColumnHeader } from "./data-table-column-header"

export type Jamabandi = {
    id: string
    khewat_no: string
    old_khewat_no: string
    taraf_patti_nm: string
    owner_str: string
    khata_no: string
    kast_str: string
    khasra_no: string
    old_khasra_no: string | null
    khet_name: string | null
    area_kanal: number
    area_marla: number
    qism_zameen: string
    soil_typ_id_list: string
    irrigation_source: string | null
    irr_typ_id_list: string | null
    mutation_no_list: string
    mutation_type_list: string
}


export const jamabandiColumns: ColumnDef<Jamabandi>[] = [
    // {
    //     accessorKey: "sno",
    //     header: ({ column }) => (
    //         <DataTableColumnHeader column={column} title="S.No." />
    //     ),
    //     cell: ({ row, table }) => {
    //         const pageIndex = table.getState().pagination.pageIndex; // current page
    //         const pageSize = table.getState().pagination.pageSize;
    //         return row.index + 1 + pageIndex * pageSize;
    //     },
    //     // enableSorting: false, // disable sorting for serial number
    //     // enableColumnFilter: false,
    // },

     {
        accessorKey: "id",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="ID" />
        ),
    },

    //   {
    //     id: "remarks",
    //     header: ({ column }) => (
    //         <DataTableColumnHeader column={column} title="Remarks" />
    //     ),
    //     cell: () => {
    //         return "";
    //     },
    // },

  {
  header: "١٢", // Top-level group
  columns: [
    {
      header: "Remarks", // Second-level group
      columns: [
        {
          id: "remarks", // Actual data field
          cell: () => "",
        },
      ],
    },
  ],
},



      {
        header: "١١",
        columns: [
          {
            header: "Reference Mutation Type",
            columns: [
              { accessorKey: "mutation_type_list", header: "Type" },
              { accessorKey: "mutation_no_list", header: "Number" },
            ],
          },
        ],
      },



     {
  header: "١٠", // Top-level group
  columns: [
    {
      header: "Demand & Assets", // Second-level group
      columns: [
        {
          id: "demand&Assets", // Actual data field
          cell: () => "",
        },
      ],
    },
  ],
},



         {
  header: "٩", // Top-level group
  columns: [
    {
      header: "Rent Paid By Tenant", // Second-level group
      columns: [
        {
          id: "demand&rentPaidByTenant", // Actual data field
          cell: () => "",
        },
      ],
    },
  ],
},




      {
        header: "٨",
        columns: [
          {
            header: "Area With Type",
            columns: [
              { accessorKey: "qism_zameen", header: "Qism Zameen" },
              { accessorKey: "area_marla", header: "Marla" },
              { accessorKey: "area_kanal", header: "Kanal" },
            ],
          },
        ],
      },


      {
        header: "٧",
        columns: [
          {
            header: "Khasra No. & Field Name",
            columns: [
              { accessorKey: "khasra_no", header: "New" },
              { accessorKey: "old_khasra_no", header: "Old" },
            ],
          },
        ],
      },



     {
  header: "٦", // Top-level group
  columns: [
    {
      header: "Irrigation Source", // Second-level group
      columns: [
        {
         accessorKey: "irrigation_source", header: "",
        },
      ],
    },
  ],
},

   


   {
  header: "٥", // Top-level group
  columns: [
    {
      header: "Cultivator Name", // Second-level group
      columns: [
        {
         accessorKey: "kast_str", header: "",
        
        },
      ],
    },
  ],
},



   {
  header: "٤", // Top-level group
  columns: [
    {
      header: "Owners Name", // Second-level group
      columns: [
        {
         accessorKey: "owner_str", header: "",
        
        },
      ],
    },
  ],
},


     {
  header: "٣", // Top-level group
  columns: [
    {
      header: "Name Of Patti With Name Numberdar", // Second-level group
      columns: [
        {
         accessorKey: "taraf_patti_nm", header: "",
        
        },
      ],
    },
  ],
},



        {
  header: "٢", // Top-level group
  columns: [
    {
      header: "Khata No", // Second-level group
      columns: [
        {
         accessorKey: "khata_no", header: "",
        
        },
      ],
    },
  ],
},



      {
  header: "١", // Top-level group
  columns: [
    {
      header: "Khewat No", // Second-level group
      columns: [
        {
         accessorKey: "khewat_no", header: "",
        
        },
      ],
    },
  ],
},


    {
  header: " ", // Top-level group
  columns: [
    {
      header: "Action", // Second-level group
      columns: [
        {
         id: "actions",
        header: () => <div className="font-medium"></div>,
        cell: ({ row }) => {
            const record = row.original

            return (
                <DropdownMenu>
                    <DropdownMenuTrigger asChild>
                        <Button variant="ghost" className="h-8 w-8 p-0">
                            <span className="sr-only">Open menu</span>
                            <MoreHorizontal className="h-4 w-4" />
                        </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                        <DropdownMenuLabel>Actions</DropdownMenuLabel>
                        <DropdownMenuItem
                            onClick={() => navigator.clipboard.writeText(record.id)}
                        >
                            Copy Record ID
                        </DropdownMenuItem>
                        <DropdownMenuSeparator />
                        <DropdownMenuItem>View Details</DropdownMenuItem>
                        <DropdownMenuItem>Print</DropdownMenuItem>
                    </DropdownMenuContent>
                </DropdownMenu>
            )
        },
        
        },
      ],
    },
  ],
},

   
   
]