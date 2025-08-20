import UserHome from "./components/user/UserHome";
import Login from "./components/auth/Login";
import Missing from "./components/Missing";
import PersistLogin from "./components/auth/PersistLogin";
import Register from "./components/auth/Register";
import { Routes, Route } from "react-router-dom";
import Layout from "./components/auth/Layout";
import RequireAuth from "./components/auth/RequireAuth";
import ApplyForm from "./components/user/ApplyForm";
import Home from "@/components/Home";
import Sidebar from "./components/Sidebar";
import { Settings } from "lucide-react";
import Chats from "./features/chats/Chats";
import Jamabandi from "./features/jamabandi/Jamabandi";
import SettingsAccount from "./features/settings/account/SettingsAccount";
import SettingsNotifications from "./features/settings/notifications/SettingsNotifications";
import SettingsProfile from "./features/settings/profile/SettingsProfile";
import AdminTasks from "./features/tasks/AdminTasks";
import UsersData from "./features/users/UsersData";
import OuterLayout from "./layouts/OuterLayout";
import Dashboard from "./features/dashboard/Dashboard";


const ROLES = {
  USER: "ROLE_USER",
  EDITOR: "ROLE_EDITOR",
  ADMIN: "ROLE_ADMIN",
  TEHSILDAR: "ROLE_TEHSILDAR",
};

function App() {
  return (
    <>
      <Routes>
        <Route path="/" element={<Layout />}>
          {/* Public routes */}
          <Route element={<OuterLayout />}>
            <Route path="/" element={<Home />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
          </Route>
          {/* private/protected routes */}
          <Route element={<PersistLogin />}>
            <Route element={<Sidebar />}>
              <Route element={<RequireAuth allowedRoles={[ROLES.ADMIN]} />}>
                <Route path="admin" element={<Dashboard />} />
                <Route path="admin/tasks" element={<AdminTasks />} />
                <Route path="admin/chats" element={<Chats />} />
                <Route path="admin/users" element={<UsersData />} />
                <Route path="admin/jamabandi" element={<Jamabandi />} />
              </Route>

              <Route element={<RequireAuth allowedRoles={[ROLES.TEHSILDAR]} />}>
                <Route path="tehsildar" element={<Dashboard />} />
                <Route path="tehsildar/tasks" element={<AdminTasks />} />
                <Route path="tehsildar/chats" element={<Chats />} />
                <Route path="tehsildar/users" element={<UsersData />} />
              </Route>
              <Route
                element={
                  <RequireAuth allowedRoles={[ROLES.USER, ROLES.ADMIN, ROLES.TEHSILDAR]} />
                }
              >
                {/* <Route path="profile" element={<Profile />} /> */}
                <Route element={<Settings />}>
                  <Route path="profile" element={<SettingsProfile />} />
                  <Route path="profile/account" element={<SettingsAccount />} />
                  <Route
                    path="profile/notifications"
                    element={<SettingsNotifications />}
                  />
                </Route>
              </Route>
              <Route element={<RequireAuth allowedRoles={[ROLES.USER]} />}>
                <Route path="user" element={<UserHome />} />
                <Route path="/user/apply" element={<ApplyForm />} />
              </Route>
            </Route>
          </Route>

          {/* <Route index element={<Home />} /> */}
          {/* catch all */}
          <Route path="*" element={<Missing />} />
        </Route>
      </Routes>
    </>
  );
}

export default App;
