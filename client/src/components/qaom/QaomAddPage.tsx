import { QaomForm } from "./QaomForm"
import { QaomTable } from "./QaomTable"
import { Main } from "@/components/layout/main"

export function QaomAddPage() {

  return (
    <Main>
      <div className="p-4">
        <h2 className="text-xl font-semibold">Add Qaom</h2>
        <QaomForm />
        <QaomTable />
      </div>
    </Main>
  )
}
