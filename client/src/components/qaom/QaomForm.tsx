"use client"

import { useState } from "react"
import { Input } from "@/components/ui/input"
import { Button } from "@/components/ui/button"
import { Card, CardContent } from "@/components/ui/card"
import { toast } from "sonner"
import { axiosPrivate } from "@/axios/axios"

const enRegex = /^[A-Za-z ]+$/
const urduRegex = /^[\u0600-\u06FF ]+$/
const hindiRegex = /^[\u0900-\u097F ]+$/

type QaomRow = {
  en: string
  ur: string
  hi: string
  errEn?: string
  errUr?: string
  errHi?: string
}

export function QaomForm() {
  const [rows, setRows] = useState<QaomRow[]>([
    { en: "", ur: "", hi: "" }
  ])

  const addRow = () => {
    setRows([...rows, { en: "", ur: "", hi: "" }])
  }

  const removeRow = (index: number) => {
    const newRows = rows.filter((_, i) => i !== index)
    if (newRows.length === 0) newRows.push({ en: "", ur: "", hi: "" })
    setRows(newRows)
  }

  const handleChange = (index: number, field: keyof QaomRow, value: string) => {
    const newRows = [...rows]
    newRows[index][field] = value
    setRows(newRows)
  }

  const validate = () => {
    let valid = true
    const updated = rows.map(r => {
      const row = { ...r, errEn: "", errUr: "", errHi: "" }

      if (!row.en) {
        row.errEn = "Required"
        valid = false
      } else if (!enRegex.test(row.en)) {
        row.errEn = "English alphabets only"
        valid = false
      }

      if (row.ur && !urduRegex.test(row.ur)) {
        row.errUr = "Urdu only"
        valid = false
      }

      if (row.hi && !hindiRegex.test(row.hi)) {
        row.errHi = "Hindi only"
        valid = false
      }

      return row
    })

    setRows(updated)
    return valid
  }

  const handleSave = async () => {
    if (!validate()) return

    try {
      const payload = rows.map(r => ({
        qaomNameE: r.en,
        qaomNameU: r.ur,
        qaomNameH: r.hi,
      }))

      await axiosPrivate.post("/api/v1/qaom/bulk", payload, {
        headers: { "Content-Type": "application/json" }
      })

      toast.success("Qaoms saved successfully")
      setRows([{ en: "", ur: "", hi: "" }])

    } catch (e) {
      toast.error("Failed to save Qaoms")
      console.error(e)
    }
  }

  const handleReset = () => {
    setRows([{ en: "", ur: "", hi: "" }])
  }

  return (
  <div className="p-4">

    <Card className="max-w-5xl">
      <CardContent className="pt-4 space-y-4">

        <div className="flex justify-between items-center">
          <span className="font-medium">Qaom Entries</span>
          <Button variant="secondary" onClick={addRow}>
            + Add Row
          </Button>
        </div>

        <div className="border rounded overflow-hidden">
          {/* Table Header */}
          <div className="grid grid-cols-4 bg-gray-100 text-sm font-medium border-b p-2">
            <div>English *</div>
            {/* <div className="text-right">Urdu</div> */}
            <div>Urdu</div>
            <div>Hindi</div>
            <div className="text-center">Action</div>
          </div>

          {/* Table Rows */}
          {rows.map((row, i) => (
            <div key={i} className="grid grid-cols-4 gap-2 items-start border-b p-2">
              <div>
                <Input
                  placeholder="English *"
                  value={row.en}
                  onChange={(e) => handleChange(i, "en", e.target.value)}
                />
                {row.errEn && <p className="text-xs text-red-500">{row.errEn}</p>}
              </div>

              <div>
                <Input
                  dir="rtl"
                  placeholder="اردو"
                  value={row.ur}
                  onChange={(e) => handleChange(i, "ur", e.target.value)}
                  className="text-right"
                />
                {row.errUr && <p className="text-xs text-red-500">{row.errUr}</p>}
              </div>

              <div>
                <Input
                  placeholder="हिंदी"
                  value={row.hi}
                  onChange={(e) => handleChange(i, "hi", e.target.value)}
                />
                {row.errHi && <p className="text-xs text-red-500">{row.errHi}</p>}
              </div>

              <div className="flex justify-center items-center">
                <Button
                  size="sm"
                  variant="destructive"
                  onClick={() => removeRow(i)}
                >
                  ✕
                </Button>
              </div>
            </div>
          ))}
        </div>

        {/* Buttons */}
        <div className="flex justify-end gap-3 pt-2">
          <Button variant="outline" onClick={handleReset}>Reset</Button>
          <Button onClick={handleSave}>Save All</Button>
        </div>
      </CardContent>
    </Card>
  </div>
)

}
