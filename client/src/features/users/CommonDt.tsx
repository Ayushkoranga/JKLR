import { Main } from '@/components/layout/main'
import { IconMailPlus, IconUserPlus } from "@tabler/icons-react";
import { useGenericDialog } from "./components/server-side/GenericDialogProvider";
import { GenericPrimaryButtons } from "./components/server-side/GenericPrimaryButtons";
import { ServerSideDataTable } from "./components/server-side/server-side-data-table";
import { fetchUsersFromServer } from "./components/server-side/get-data-from-server";
import { GenericDialogs } from "./components/server-side/GenericDialogs";
import { UsersActionDialog } from "./components/users-action-dialog";
import { UsersInviteDialog } from "./components/users-invite-dialog";
import { UsersDeleteDialog } from "./components/users-delete-dialog";
import useAuth from '@/hooks/useAuth';
import type { AuthType } from '@/context/AuthProvider';
import { DataTable } from './components/server-side/BTableX';
import { getAssignableRoles, userStatus } from './data/data';

export default function CommonDt() {

    // Access the dialog context
    const { setOpen } = useGenericDialog<unknown>()

    // Dynamic button configuration
    const buttons = [
        // { label: "Invite User", icon: <IconMailPlus size={18} />, variant: "outline", action: "invite" },
        { label: "Add User", icon: <IconUserPlus size={18} />, variant: "default", action: "add" },
    ]

    const { auth } = useAuth() as { auth: AuthType }
    const roles = auth?.roles ?? []
    const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN")

    // ✅ derive these from your existing data helpers
    const roleOptions = getAssignableRoles(roles)
    const statusOptions = userStatus

    return (
        <>
            <Main>
                {/* <div className='mb-2 flex flex-wrap items-center justify-between space-y-2'>
                    <div>
                        <h2 className='text-2xl font-bold tracking-tight'>Users List</h2>
                        <p className='text-muted-foreground'>
                            Manage your users and their roles here.
                        </p>
                    </div>

                    {
                        !isDistrictAdmin && <GenericPrimaryButtons
                            buttons={buttons}
                            onAction={(action) => setOpen(action)}
                        />
                    }
                </div> */}
                <div className='-mx-4 flex-1 overflow-auto px-4 py-1 lg:flex-row lg:space-y-0 lg:space-x-12'>
                    <DataTable
                        fetchData={fetchUsersFromServer}
                        title="Users List"
                        description="Manage your users and their roles here."
                        filters={[
                            { columnId: "role", title: "Role", options: roleOptions },
                            { columnId: "isactive", title: "Status", options: statusOptions },
                        ]}
                        hiddenColumns={["id", "districtid", "tehsilid", "villageid", "isactive"]}
                        columnSizes={{ village: 280, email: 250, mobile: 120 }}
                        hideAddButton={isDistrictAdmin}
                        exportFileName="users"
                        onAdd={(close) => (
                            <UsersActionDialog open onOpenChange={(open) => !open && close()} />
                        )}
                        onEdit={(row, close) => (
                            <UsersActionDialog open currentRow={row} onOpenChange={(open) => !open && close()} />
                        )}
                        onDelete={(row, close) => (
                            <UsersDeleteDialog open currentRow={row} onOpenChange={(open) => !open && close()} />
                        )}
                    />


                </div>
            </Main>
         
        </>
    )
}
