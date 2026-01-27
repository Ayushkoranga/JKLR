import useAuth from "@/hooks/useAuth"
import type { AuthType } from "@/context/AuthProvider"
import { QaomForm } from "./QaomForm"
import { QaomTable } from "./QaomTable"
import { Main } from "@/components/layout/main"

const SUPER_ADMIN = "ROLE_SUPER_ADMIN"

export function QaomAddPage() {
  const { auth } = useAuth() as { auth: AuthType }
  const roles = auth?.roles ?? []

  if (!roles.includes(SUPER_ADMIN)) {
    return <div className="p-6 text-red-600 font-semibold">Access Denied</div>
  }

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
