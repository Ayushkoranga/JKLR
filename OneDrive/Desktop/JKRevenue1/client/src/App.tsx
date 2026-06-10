import Login from "./components/auth/Login";
import Missing from "./components/Missing";
import { Routes, Route } from "react-router-dom";
import Layout from "./components/auth/Layout";
import RequireAuth from "./components/auth/RequireAuth";
import Home from "@/components/Home";
import Sidebar from "./components/Sidebar";
import Chats from "./features/chats/Chats";
import SettingsAccount from "./features/settings/account/SettingsAccount";
import SettingsNotifications from "./features/settings/notifications/SettingsNotifications";
import SettingsProfile from "./features/settings/profile/SettingsProfile";
import AdminTasks from "./features/tasks/AdminTasks";
import OuterLayout from "./components/layout/structure/OuterLayout";
import Dashboard from "./features/dashboard/Dashboard";
import Settings from "./features/settings/Settings";
import Mutation from "@/features/mutation/page/Mutation";
import FileManager from "./components/FileManager/FileManager";
import Analytics from "./components/Analytics/Analytics";
import StatusReport from "./features/reports/StatusReport";

import ReportMIS from "./features/reports/reportMIS";
import { RoleRedirectGuard } from "./RoleRedirectGuard";
import KhewatRectification from "./features/khewatAmendment/khewatRectfication";
import { QaomAddPage } from "./components/qaom/QaomAddPage";
import MutationStatusReport from "./features/mutation/page/MutationStatusReport";
import MutationReport from "./features/reports/MutationReport";
import AuditLogs from "./features/jamabandi/AuditLogs";
import KhewatModification from "./features/khewatAmendment/KhewatModification";
import VillageLockData from "./features/hierarchyLocking/villageLockData";
import DistrictLockData from "./features/hierarchyLocking/DistrictLockData";
import TehsilLockData from "./features/hierarchyLocking/TehsilLockData";
import HierarchyLockReport from "./features/hierarchyLocking/HierarchyLockReport";
import UsersPage from "./features/users/UsersPage";

const ROLES = {
  MASTER_ADMIN: "ROLE_MASTER_ADMIN",
  SUPER_ADMIN: "ROLE_SUPER_ADMIN",
  DISTRICT_ADMIN: "ROLE_DISTRICT_ADMIN",
  TEHSILDAR: "ROLE_TEHSILDAR",
  NAIB_TEHSILDAR: "ROLE_NAIB_TEHSILDAR",
  PATWARI: "ROLE_PATWARI",
  STATE_ADMIN: "ROLE_STATE_ADMIN",
  SDM: "ROLE_SDM"
};

const roleRoutes = [
  {
    role: ROLES.MASTER_ADMIN,
    basePath: "masterAdmin",
    routes: [
      { path: "", element: <Dashboard /> },
      { path: "analytics", element: <Analytics /> },
      { path: "users", element: <UsersPage /> },
      { path: "mutation", element: <Mutation /> },
      { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
      { path: "tasks", element: <AdminTasks /> },
      { path: "chats", element: <Chats /> },
      { path: "fileManager", element: <FileManager /> },
      { path: "status-report", element: <StatusReport /> },
      { path: "reports", element: <ReportMIS /> },
      { path: "qaom", element: <QaomAddPage /> },
      { path: "mutation-reports", element: <MutationReport /> },
      { path: "audit-logs", element: <AuditLogs /> },
      { path: "hierarchy-lock-reports", element: <HierarchyLockReport /> },
    ],
  },
  {
    role: ROLES.SUPER_ADMIN,
    basePath: "superAdmin",
    routes: [
      { path: "", element: <Dashboard /> },
      { path: "users", element: <UsersPage /> },
      { path: "mutation", element: <Mutation /> },
      { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
      { path: "reports", element: <ReportMIS /> },
      { path: "status-report", element: <StatusReport /> },
      { path: "mutation-reports", element: <MutationReport /> },
      { path: "audit-logs", element: <AuditLogs /> },
      // { path: "qaom", element: <QaomAddPage /> },
      // { path: "khewat", element: <KhewatRectification /> },
      { path: "district-locking-management", element: <DistrictLockData /> },
      { path: "hierarchy-lock-reports", element: <HierarchyLockReport /> },

    ]
  },
  {
    role: ROLES.STATE_ADMIN,
    basePath: "stateAdmin",
    routes: [
      { path: "", element: <Dashboard /> },
      { path: "users", element: <UsersPage /> },
      { path: "mutation", element: <Mutation /> },
      { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
      { path: "reports", element: <ReportMIS /> },
      { path: "status-report", element: <StatusReport /> },
      { path: "mutation-reports", element: <MutationReport /> },
      { path: "audit-logs", element: <AuditLogs /> },
    ]
  },
  {
    role: ROLES.DISTRICT_ADMIN,
    basePath: "districtAdmin",
    routes: [
      { path: "", element: <Dashboard /> },
      { path: "users", element: <UsersPage /> },
      { path: "reports", element: <ReportMIS /> },
      { path: "mutation", element: <Mutation /> },
      { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
      { path: "status-report", element: <StatusReport /> },
      { path: "tehsil-locking-managment", element: <TehsilLockData /> },

    ],
  },
  {
    role: ROLES.TEHSILDAR,
    basePath: "tehsildar",
    routes: [{ path: "", element: <Dashboard /> },
    { path: "mutation", element: <Mutation /> },
    { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
    { path: "status-report", element: <StatusReport /> },
    { path: "village-locking-management", element: <VillageLockData /> },


    ],

  },
  {
    role: ROLES.NAIB_TEHSILDAR,
    basePath: "naibTehsildar",
    routes: [{ path: "", element: <Dashboard /> },
    { path: "mutation", element: <Mutation /> },
    { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
    { path: "status-report", element: <StatusReport /> },
    ],
  },
  {
    role: ROLES.PATWARI,
    basePath: "patwari",
    routes: [
      { path: "", element: <Dashboard /> },
      { path: "mutation", element: <Mutation /> },
      { path: "mutation/mutation-status-report", element: <MutationStatusReport /> },
      { path: "status-report", element: <StatusReport /> },
      { path: "jamabandiRectification", element: <KhewatRectification /> },
      { path: "khewatmodification", element: <KhewatModification /> },
    ],
  },
  {
    role: ROLES.SDM,
    basePath: "sdm",
    routes: [
      { path: "", element: <Dashboard /> },
    ],
  },
];

function App() {
  return (
    <>
      <Routes>
        <Route path="/" element={<Layout />}>
            {/* Public routes */}
            <Route
              element={
                <RoleRedirectGuard>
                  <OuterLayout />
                </RoleRedirectGuard>
              }
            >
              <Route path="/" element={<Home />} />
              <Route path="/login" element={<Login />} />
            </Route>

            {/* Protected routes inside Sidebar */}
            <Route element={<Sidebar />}>
              {/* Role-based routes */}
              {roleRoutes.map(({ role, basePath, routes }) => (
                <Route
                  key={role}
                  element={<RequireAuth allowedRoles={[role]} />}
                >
                  {routes.map(({ path, element }) => (
                    <Route
                      key={path}
                      path={`${basePath}/${path}`}
                      element={element}
                    />
                  ))}
                </Route>
              ))}

              {/* Common authenticated settings routes */}
              <Route
                element={
                  <RequireAuth
                    allowedRoles={Object.values(ROLES)}
                  />
                }
              >
                <Route element={<Settings />}>
                  <Route path="profile" element={<SettingsProfile />} />
                  <Route path="profile/account" element={<SettingsAccount />} />
                  <Route
                    path="profile/notifications"
                    element={<SettingsNotifications />}
                  />
                </Route>
              </Route>
            </Route>
          {/* Catch-all */}
          <Route path="*" element={<Missing />} />
        </Route>
      </Routes>
    </>
  );
}

export default App;
