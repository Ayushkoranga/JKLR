import { Cross2Icon } from '@radix-ui/react-icons'
import { IconFileSpreadsheet, IconFileTypePdf } from '@tabler/icons-react'
import { type Table } from '@tanstack/react-table'
import { Button } from '@/components/ui/button'
import { Input } from '@/components/ui/input'
import { DataTableViewOptions } from '../data-table-view-options'

interface DataTableToolbarProps<TData> {
    table: Table<TData>
    onExportExcel?: () => void
    onExportPDF?: () => void
}

export function GenerticDataTableToolbar<TData>({
    table,
    onExportExcel,
    onExportPDF,
}: DataTableToolbarProps<TData>) {
    const isFiltered =
        table.getState().columnFilters.length > 0 ||
        !!table.getState().globalFilter

    return (
        <div className="flex items-center justify-between">
            {/* LEFT SIDE */}
            <div className="flex flex-1 flex-col-reverse items-start gap-y-2 sm:flex-row sm:items-center sm:space-x-2">
                <Input
                    placeholder="Search..."
                    value={(table.getState().globalFilter as string) ?? ''}
                    onChange={(e) => table.setGlobalFilter(e.target.value)}
                    className="h-8 w-[150px] lg:w-[250px]"
                />

                {isFiltered && (
                    <Button
                        variant="ghost"
                        onClick={() => {
                            table.resetColumnFilters()
                            table.setGlobalFilter('')
                        }}
                        className="h-8 px-2 lg:px-3"
                    >
                        Reset
                        <Cross2Icon className="ml-2 h-4 w-4" />
                    </Button>
                )}
            </div>

            {/* RIGHT SIDE */}
            <div className="flex items-center gap-2">
                {onExportExcel && (
                    <Button variant="outline" size="sm" onClick={onExportExcel}>
                        <IconFileSpreadsheet size={16} className="mr-1" />
                        Excel
                    </Button>
                )}

                {onExportPDF && (
                    <Button variant="outline" size="sm" onClick={onExportPDF}>
                        <IconFileTypePdf size={16} className="mr-1" />
                        PDF
                    </Button>
                )}

                <DataTableViewOptions table={table} />
            </div>
        </div>
    )
}
