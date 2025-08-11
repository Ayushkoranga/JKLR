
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



export type Payment = {
    id: string
    amount: number
    status: "pending" | "processing" | "success" | "failed"
    email: string
}

export const paymentColumns: ColumnDef<Payment>[] = [
    {
        accessorKey: "sno",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="S.No." />
        ),
        cell: ({ row }) => row.index + 1,
        sortingFn: (rowA, rowB) => rowA.index - rowB.index,
    },
    {
        accessorKey: "id",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="ID" />
        ),
    },
    {
        accessorKey: "status",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Status" />
        ),
    },
    {
        accessorKey: "email",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Email" />
        ),
    },
    {
        accessorKey: "amount",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Amount" />
        ),
        cell: ({ row }) => {
            const amount = parseFloat(row.getValue("amount"))
            const formatted = new Intl.NumberFormat("en-US", {
                style: "currency",
                currency: "USD",
            }).format(amount)

            return <div className="font-medium">{formatted}</div>
        },
    },
    {
        id: "actions",
        header: () => <div className="font-medium">Action</div>,
        cell: ({ row }) => {
            const payment = row.original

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
                            onClick={() => navigator.clipboard.writeText(payment.id)}
                        >
                            Copy payment ID
                        </DropdownMenuItem>
                        <DropdownMenuSeparator />
                        <DropdownMenuItem>View customer</DropdownMenuItem>
                        <DropdownMenuItem>View payment details</DropdownMenuItem>
                    </DropdownMenuContent>
                </DropdownMenu>
            )
        },
    },
]

export type User = {
    id: string
    amount: number
    status: "pending" | "processing" | "success" | "failed"
    email: string
}

export const userColumns: ColumnDef<User>[] = [
    {
        accessorKey: "sno",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="S.No." />
        ),
        cell: ({ row }) => row.index + 1,
        sortingFn: (rowA, rowB) => rowA.index - rowB.index,
    },
    {
        accessorKey: "id",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="ID" />
        ),
    },
    {
        accessorKey: "status",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Status" />
        ),
    },
    {
        accessorKey: "email",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Email" />
        ),
    },
    {
        accessorKey: "amount",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Amount" />
        ),
        cell: ({ row }) => {
            const amount = parseFloat(row.getValue("amount"))
            const formatted = new Intl.NumberFormat("en-US", {
                style: "currency",
                currency: "USD",
            }).format(amount)

            return <div className="font-medium">{formatted}</div>
        },
    },
    {
        id: "actions",
        header: () => <div className="font-medium">Action</div>,
        cell: ({ row }) => {
            const payment = row.original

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
                            onClick={() => navigator.clipboard.writeText(payment.id)}
                        >
                            Copy payment ID
                        </DropdownMenuItem>
                        <DropdownMenuSeparator />
                        <DropdownMenuItem>View customer</DropdownMenuItem>
                        <DropdownMenuItem>View payment details</DropdownMenuItem>
                    </DropdownMenuContent>
                </DropdownMenu>
            )
        },
    },
]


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

    {
        id: "remarks",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Remarks" />
        ),
        cell: () => {
            return "";
        },
    },


    {
        accessorKey: "mutation_type_list",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Type" />
        ),
    },

    {
        accessorKey: "mutation_no_list",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Number" />
        ),
    },

    {
        id: "demand&Assets",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Demand & Assests" />
        ),
        cell: () => {
            return "";
        },
    },


    {
        id: "rentPaidByTenant",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Rent Paid By Tenant" />
        ),
        cell: () => {
            return "";
        },
    },


    {
        accessorKey: "qism_zameen",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Qism Zameen" />
        ),
    },

    {
        accessorKey: "area_marla",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Marla" />
        ),
    },
    {
        accessorKey: "area_kanal",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Kanal" />
        ),
    },
    {
        accessorKey: "khasra_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="New" />
        ),
    },
    {
        accessorKey: "old_khasra_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Old" />
        ),
    },
    {
        accessorKey: "irrigation_source",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Irrigation Source" />
        ),
    },
    {
        accessorKey: "kast_str",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Cultivator Name" />
        ),
    },
    {
        accessorKey: "owner_str",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Owners Name" />
        ),
        cell: ({ row }) => <div className="whitespace-pre-wrap">{row.getValue("owner_str")}</div>,
    },
    {
        accessorKey: "taraf_patti_nm",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Name Of Patti With Name Numberdar" />
        ),
    },
    {
        accessorKey: "khata_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Khata No" />
        ),
        cell: ({ row }) => <div className="whitespace-pre-wrap">{row.getValue("khata_no")}</div>,
    },
    {
        accessorKey: "khewat_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Khewat No" />
        ),
    },
    {
        id: "actions",
        header: () => <div className="font-medium">Action</div>,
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
]