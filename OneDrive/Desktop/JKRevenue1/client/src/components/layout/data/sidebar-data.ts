import {
  IconClipboardList,
  IconDatabasePlus,
  IconEyePlus,
  IconFileDiff,
  IconHistory,
  IconLayoutDashboard,
  IconMessage,
  IconNotification,
  IconPlus,
  IconSettings,
  IconSubtask,
  IconTool,
  IconUserCog,
  IconUsers,
} from '@tabler/icons-react'
import { Command } from 'lucide-react'
import { type SidebarData } from '../types'
import useAuth from '@/hooks/useAuth'
import type { AuthType } from '@/context/AuthProvider'
import { IconFileAnalytics } from '@tabler/icons-react'

const ROLES = {
  MASTER_ADMIN: "ROLE_MASTER_ADMIN",
  SUPER_ADMIN: "ROLE_SUPER_ADMIN",
  STATE_ADMIN: "ROLE_STATE_ADMIN",
  DISTRICT_ADMIN: "ROLE_DISTRICT_ADMIN",
  TEHSILDAR: "ROLE_TEHSILDAR",
  NAIB_TEHSILDAR: "ROLE_NAIB_TEHSILDAR",
  PATWARI: "ROLE_PATWARI",
  SDM: "ROLE_SDM"
}

const roleDashboardMap: { [key: string]: string } = {
  [ROLES.MASTER_ADMIN]: '/masterAdmin',
  [ROLES.SUPER_ADMIN]: '/superAdmin',
  [ROLES.DISTRICT_ADMIN]: '/districtAdmin',
  [ROLES.TEHSILDAR]: '/tehsildar',
  [ROLES.NAIB_TEHSILDAR]: '/naibTehsildar',
  [ROLES.PATWARI]: '/patwari',
  [ROLES.STATE_ADMIN]: '/stateAdmin',
  [ROLES.SDM]: '/sdm',
}


export function getSidebarData(): SidebarData {
  // eslint-disable-next-line react-hooks/rules-of-hooks
  const { auth } = useAuth() as { auth: AuthType }
  const roles = auth?.roles ?? []
  const isAllowed = auth?.isDashboardVisible
  const hasRole = (role: string) => roles.includes(role)

  //  console.log("auth  ",auth)


  const dashboardUrl =
    roles.find((role) => roleDashboardMap[role])
      ? roleDashboardMap[roles.find((role) => roleDashboardMap[role])!]
      : ''

  const isMasterAdmin = hasRole(ROLES.MASTER_ADMIN)
  const isSuperAdmin = hasRole(ROLES.SUPER_ADMIN)
  const isDistrictAdmin = hasRole(ROLES.DISTRICT_ADMIN)
  const isTehsildar = hasRole(ROLES.TEHSILDAR)
  const isNaibTehsildar = hasRole(ROLES.NAIB_TEHSILDAR)
  const isPatwari = hasRole(ROLES.PATWARI)
  const isStateAdmin = hasRole(ROLES.STATE_ADMIN)
  const isSdm = hasRole(ROLES.SDM)


  const baseTeams = []
  if (isMasterAdmin) {
    baseTeams.push({ name: 'Master Admin', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isSuperAdmin) {
    baseTeams.push({ name: 'Super Admin', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isDistrictAdmin) {
    baseTeams.push({ name: 'District Admin', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isTehsildar) {
    baseTeams.push({ name: 'Tehsildar', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isNaibTehsildar) {
    baseTeams.push({ name: 'Naib Tehsildar', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isPatwari) {
    baseTeams.push({ name: 'Patwari', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isStateAdmin) {
    baseTeams.push({ name: 'State Admin', logo: Command, plan: 'Revenue Dashboard' })
  }
  if (isSdm) {
    baseTeams.push({ name: 'SDM', logo: Command, plan: 'Revenue Dashboard' })
  }

  // URLs based on roles
  const urls = {
    dashboard: dashboardUrl,
    users: `${dashboardUrl}/users`,
    mutation: `${dashboardUrl}/mutation`,
    tasks: `${dashboardUrl}/tasks`,
    chats: `${dashboardUrl}/chats`,
    analytics: `${dashboardUrl}/analytics`,
    reports: `${dashboardUrl}/reports`,
    qaom: `${dashboardUrl}/qaom`,
    jamabandiRectification: `${dashboardUrl}/jamabandiRectification`,
    mutationReports: `${dashboardUrl}/mutation-reports`,
    auditLogs: `${dashboardUrl}/audit-logs`,
    villageLocking:`${dashboardUrl}/village-locking-management`,
    tehsilLocking:`${dashboardUrl}/tehsil-locking-managment`,
    districtLocking:`${dashboardUrl}/district-locking-management`,
    khewatModification: `${dashboardUrl}/khewatModification`,
    hierarchyLockReport:`${dashboardUrl}/hierarchy-lock-reports`
  }


  const navItems = [
    {
      title: 'Jamabandi Dashboard',
      url: urls.dashboard,
      icon: IconLayoutDashboard,
    },

    ...(isMasterAdmin ? [

      {
        title: 'Analytics',
        url: urls.analytics,
        icon: IconDatabasePlus,
      },

      {
        title: 'Manage Users',
        url: urls.users,
        icon: IconUsers,
      },

      {
        title: 'Tasks',
        url: urls.tasks,
        icon: IconSubtask,
      },
      {
        title: 'Chats',
        url: urls.chats,
        icon: IconMessage,
      },
      {
        title: 'Jamabandi Reports',
        url: urls.reports,
        icon: IconFileAnalytics,
      },

      ...(isAllowed ? [
        {
          title: 'Mutation Dashboard',
          url: urls.mutation,
          icon: IconDatabasePlus,
        }
      ] : []),
      {
        title: 'Qaom',
        url: urls.qaom,
        icon: IconFileAnalytics,
      },
      {
        title: 'Mutation Reports',
        url: urls.mutationReports,
        icon: IconFileAnalytics,
      },
      {
        title: 'Change Logs',
        url: urls.auditLogs,
        icon: IconClipboardList,
      },
      {
        title: 'Lock Report',
        url: urls.hierarchyLockReport,
        icon: IconClipboardList,
      },

    ] : []),

    ...(isSuperAdmin
      ? [
        {
          title: 'Manage Users',
          url: urls.users,
          icon: IconUsers,
        },
        {
          title: 'Jamabandi Reports',
          url: urls.reports,
          icon: IconFileAnalytics,
        },
       
        //   {
        //   title: 'Qaom',
        //   url: urls.qaom,
        //   icon: IconFileAnalytics,
        // },
        // {
        //   title: 'Jamabandi Rectification',
        //   url: urls.khewat,
        //   icon: IconFileDiff,
        // },

        ...(isAllowed ? [
          {
            title: 'Mutation Dashboard',
            url: urls.mutation,
            icon: IconDatabasePlus,
          }
        ] : []),

         {
          title: 'Mutation Reports',
          url: urls.mutationReports,
          icon: IconFileAnalytics,
        },

         {
        title: 'Change Logs',
        url: urls.auditLogs,
        icon: IconClipboardList,
      },

       {
        title: 'District Unlock Management',
        url: urls.districtLocking,
        icon: IconClipboardList,
      },
       {
        title: 'Lock Report',
        url: urls.hierarchyLockReport,
        icon: IconClipboardList,
      },

      ]
      : []),

      ...(isStateAdmin
      ? [
        {
          title: 'Manage Users',
          url: urls.users,
          icon: IconUsers,
        },
        {
          title: 'Jamabandi Reports',
          url: urls.reports,
          icon: IconFileAnalytics,
        },
       
        //   {
        //   title: 'Qaom',
        //   url: urls.qaom,
        //   icon: IconFileAnalytics,
        // },
        // {
        //   title: 'Jamabandi Rectification',
        //   url: urls.khewat,
        //   icon: IconFileDiff,
        // },

        ...(isAllowed ? [
          {
            title: 'Mutation Dashboard',
            url: urls.mutation,
            icon: IconDatabasePlus,
          }
        ] : []),

         {
          title: 'Mutation Reports',
          url: urls.mutationReports,
          icon: IconFileAnalytics,
        },

         {
        title: 'Change Logs',
        url: urls.auditLogs,
        icon: IconClipboardList,
      },

      ]
      : []),

    ...(isDistrictAdmin
      ? [
        ...(isAllowed ? [
          {
            title: 'Mutation Dashboard',
            url: urls.mutation,
            icon: IconDatabasePlus,
          }
        ] : []),
        {
          title: 'Manage Users',
          url: urls.users,
          icon: IconUsers,
        },
        {
          title: 'Jamabandi Reports',
          url: urls.reports,
          icon: IconFileAnalytics,
        },
          {
          title: 'District/Tehsil Lock/Unlock Management',
          url: urls.tehsilLocking,
          icon: IconFileAnalytics,
        },
      ]
      : []),

    ...(isTehsildar
      ? [
        // {
        //   title: 'Mutation',
        //   url: urls.mutation,
        //   icon: IconDatabasePlus,
        // },
        ...(isAllowed ? [
          {
            title: 'Mutation Dashboard',
            url: urls.mutation,
            icon: IconDatabasePlus,
          }
        ] : []),

         {
          title: 'Village Lock/Unlock Management',
          url: urls.villageLocking,
          icon: IconFileAnalytics,
        },
      ]
      : []),

    ...(isNaibTehsildar
      ? [
        // {
        //   title: 'Mutation',
        //   url: urls.mutation,
        //   icon: IconDatabasePlus,
        // },
        ...(isAllowed ? [
          {
            title: 'Mutation Dashboard',
            url: urls.mutation,
            icon: IconDatabasePlus,
          }
        ] : []),
      ]
      : []),

    ...(isPatwari
      ? [
        ...(isAllowed ? [
          {
            title: 'Mutation Dashboard',
            url: urls.mutation,
            icon: IconDatabasePlus,
          }
        ] : []),
        {
          title: 'Jamabandi Rectification',
          url: urls.jamabandiRectification,
          icon: IconFileDiff,
        },
        {
          title: 'Khewat Modification',
          url: urls.khewatModification,
          icon: IconFileDiff,
        },
      ]
      : []),
  ]

  return {
    teams: baseTeams,
    navGroups: [
      {
        title: 'General',
        items: navItems,
      },
      {
        title: 'Other',
        items: [
          {
            title: 'Settings',
            icon: IconSettings,
            items: [
              { title: 'Profile', url: '/profile', icon: IconUserCog },
              { title: 'Account', url: '/profile/account', icon: IconTool },
              { title: 'Notifications', url: '/profile/notifications', icon: IconNotification },
            ],
          },
        ],
      },
    ],
  }
}
