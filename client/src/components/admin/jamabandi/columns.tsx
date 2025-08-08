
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
    {
        accessorKey: "sno",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="S.No." />
        ),
        cell: ({ row, table }) => {
            const pageIndex = table.getState().pagination.pageIndex; // current page
            const pageSize = table.getState().pagination.pageSize;
            return row.index + 1 + pageIndex * pageSize;
        },
        // enableSorting: false, // disable sorting for serial number
        // enableColumnFilter: false,
    },
    {
        accessorKey: "id",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="ID" />
        ),
    },
    {
        accessorKey: "khewat_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Khewat No" />
        ),
    },
    {
        accessorKey: "owner_str",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Owners" />
        ),
        cell: ({ row }) => <div className="whitespace-pre-wrap">{row.getValue("owner_str")}</div>,
    },
    {
        accessorKey: "khata_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Khata No / Area" />
        ),
        cell: ({ row }) => <div className="whitespace-pre-wrap">{row.getValue("khata_no")}</div>,
    },
    {
        accessorKey: "khasra_no",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Khasra No" />
        ),
    },
    {
        accessorKey: "area_kanal",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Area (Kanal)" />
        ),
    },
    {
        accessorKey: "area_marla",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Area (Marla)" />
        ),
    },
    {
        accessorKey: "qism_zameen",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Land Type" />
        ),
    },
    {
        accessorKey: "mutation_type_list",
        header: ({ column }) => (
            <DataTableColumnHeader column={column} title="Mutation Type" />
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