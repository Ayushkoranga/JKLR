"use client"

import { useEffect, useState } from "react"
import { Card, CardContent } from "@/components/ui/card"
import { DataTable } from "@/features/jamabandi/data-table"
import { qaomColumns, type Qaom } from "./qaomColumns"
import { axiosPrivate } from "@/axios/axios"
import type { SortingState } from "@tanstack/react-table"

export function QaomTable() {
  const [data, setData] = useState<Qaom[]>([])
  const [total, setTotal] = useState(0)

  const [pageIndex, setPageIndex] = useState(0)
  const [pageSize, setPageSize] = useState(10)

  const [sorting, setSorting] = useState<SortingState>([])
  const [globalFilter, setGlobalFilter] = useState("")
  const [isLoading, setIsLoading] = useState(false)

  const fetchData = async () => {
    setIsLoading(true)
    try {
      const res = await axiosPrivate.get("/api/v1/qaom", {
        params: {
          page: pageIndex,
          size: pageSize,
          search: globalFilter || undefined,
          sort: sorting?.[0]?.id,
          dir: sorting?.[0]?.desc ? "desc" : "asc",
        },
      })

      setData(res.data.content || [])
      setTotal(res.data.total || 0)
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {
    fetchData()
  }, [pageIndex, pageSize, globalFilter, sorting])

  return (
    <div className="p-4">
      <Card className="max-w-5xl mt-4">
        <CardContent className="pt-4 space-y-3">

          <div className="flex items-center">
            <span className="font-medium">Qaom List</span>
          </div>

          {/* DataTable */}
          <div className="-mx-4 overflow-auto px-4">
            <DataTable
              columns={qaomColumns}
              data={data}
              pageCount={Math.ceil(total / pageSize)}
              totalRows={total}
              isLoading={isLoading}
              isPaginated
              manualPagination
              manualSorting
              manualFiltering
              state={{
                sorting,
                globalFilter,
              }}
              onSortingChange={setSorting}
              onGlobalFilterChange={setGlobalFilter}
              pageIndex={pageIndex}
              pageSize={pageSize}
              onPaginationChange={({ pageIndex, pageSize }) => {
                setPageIndex(pageIndex)
                setPageSize(pageSize)
              }}
            />
          </div>

        </CardContent>
      </Card>
    </div>
  )
}
