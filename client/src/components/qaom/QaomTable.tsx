"use client"

import { useEffect, useState } from "react"
import { Card, CardContent } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Button } from "@/components/ui/button"
import { axiosPrivate } from "@/axios/axios"

interface QaomRow {
  qaomId: string
  qaomNameE: string
  qaomNameU?: string
  qaomNameH?: string
}

export function QaomTable() {
  const [rows, setRows] = useState<QaomRow[]>([])
  const [page, setPage] = useState(0)
  const [total, setTotal] = useState(0)
  const [search, setSearch] = useState("")
  const [pageSize, setPageSize] = useState(10)

  const fetchData = async () => {
    try {
      const res = await axiosPrivate.get("/api/v1/qaom", {
        params: {
          page,
          size: pageSize,
          search: search || undefined
        }
      })

      setRows(res.data.content || [])
      setTotal(res.data.total || 0)
    } catch (err) {
      console.error("Failed to fetch Qaom list", err)
    }
  }

  useEffect(() => {
    fetchData()
  }, [page, search, pageSize])

  const totalPages = Math.ceil(total / pageSize)

  return (
    <div className="p-4">
      <Card className="max-w-5xl">
        <CardContent className="space-y-4 pt-4">

          {/* Header Row */}
          <div className="flex justify-between items-center">
            <span className="font-medium text-lg">Qaom List</span>

            <div className="flex gap-2">
              <Input
                placeholder="Search..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value)
                  setPage(0)   // reset page on search
                }}
                className="w-40"
              />
              {search && (
                <Button variant="outline" onClick={() => setSearch("")}>
                  Clear
                </Button>
              )}
            </div>
          </div>

          {/* Table */}
          <div className="border rounded overflow-hidden">
            {/* Table Header */}
            <div className="grid grid-cols-2 bg-gray-100 text-sm font-medium border-b p-2">
              <div>S.No</div>
              <div>Qaom Name (English)</div>
            </div>

            {/* Table Rows */}
            {rows.map((r, i) => (
              <div key={r.qaomId} className="grid grid-cols-2 text-sm border-b p-2">
                <div>{page * pageSize + i + 1}</div>
                <div>{r.qaomNameE}</div>
              </div>
            ))}

            {/* Empty State */}
            {rows.length === 0 && (
              <div className="p-4 text-center text-gray-500 text-sm">
                No Records Found
              </div>
            )}
          </div>

          {/* Bottom Controls */}
          <div className="flex justify-between items-center pt-2">

            {/* Rows per Page */}
            <div className="flex items-center gap-2 text-sm">
              <span className="text-gray-600">Rows:</span>
              {[10, 20, 50].map((s) => (
                <Button
                  key={s}
                  variant={pageSize === s ? "default" : "outline"}
                  size="sm"
                  onClick={() => {
                    setPageSize(s)
                    setPage(0)
                  }}
                >
                  {s}
                </Button>
              ))}
            </div>

            {/* Pagination */}
            <div className="flex items-center gap-2">
              <Button
                variant="outline"
                disabled={page <= 0}
                onClick={() => setPage(page - 1)}
              >
                Prev
              </Button>

              <span className="text-sm px-2">
                Page {totalPages === 0 ? 0 : page + 1} / {totalPages || 1}
              </span>

              <Button
                variant="outline"
                disabled={page >= totalPages - 1}
                onClick={() => setPage(page + 1)}
              >
                Next
              </Button>
            </div>
          </div>

        </CardContent>
      </Card>
    </div>
  )
}
