import {
  IconBarrierBlock,
  IconBug,
  IconChecklist,
  IconError404,
  IconLayoutDashboard,
  IconLock,
  IconLockAccess,
  IconMessages,
  IconNotification,
  IconServerOff,
  IconSettings,
  IconTool,
  IconUserCog,
  IconUserOff,
  IconUsers,
} from '@tabler/icons-react'
import { AudioWaveform, Command, GalleryVerticalEnd } from 'lucide-react'
import { type SidebarData } from '../types'
import useAuth from '@/hooks/useAuth'
import type { AuthType } from '@/context/AuthProvider'

const baseSidebarData: Omit<SidebarData, 'navGroups'> = {
  user: {
    name: 'satnaing',
    email: 'satnaingdev@gmail.com',
    avatar: '/avatars/shadcn.jpg',
  },
  teams: [
    {
      name: 'Shadcn Admin',
      logo: Command,
      plan: 'Vite + ShadcnUI',
    },
    {
      name: 'Acme Inc',
      logo: GalleryVerticalEnd,
      plan: 'Enterprise',
    },
    {
      name: 'Acme Corp.',
      logo: AudioWaveform,
      plan: 'Startup',
    },
  ],
}

export function getSidebarData(): SidebarData {
  const { auth } = useAuth() as { auth: AuthType }
  const roles = auth?.roles ?? []
  const isAdmin = roles.includes('ROLE_ADMIN')


  return {
    ...baseSidebarData,
    navGroups: [
      {
        title: 'General',
        items: [
          {
            title: 'Dashboard',
            url: '/admin',
            icon: IconLayoutDashboard,
          },
          ...(isAdmin
            ? [
              {
                title: 'Create Users',
                url: '/admin/users',
                icon: IconUsers,
              },
            ]
            : []),
          {
            title: 'Tasks',
            url: '/admin/tasks',
            icon: IconChecklist,
          },
          {
            title: 'Chats',
            url: '/admin/chats',
            badge: '3',
            icon: IconMessages,
          },

        ],
      },
      // {
      //   title: 'Pages',
      //   items: [
      //     {
      //       title: 'Auth',
      //       icon: IconLockAccess,
      //       items: [
      //         { title: 'Sign In', url: '/sign-in' },
      //         { title: 'Sign In (2 Col)', url: '/sign-in-2' },
      //         { title: 'Sign Up', url: '/sign-up' },
      //         { title: 'Forgot Password', url: '/forgot-password' },
      //         { title: 'OTP', url: '/otp' },
      //       ],
      //     },
      //     {
      //       title: 'Errors',
      //       icon: IconBug,
      //       items: [
      //         { title: 'Unauthorized', url: '/401', icon: IconLock },
      //         { title: 'Forbidden', url: '/403', icon: IconUserOff },
      //         { title: 'Not Found', url: '/404', icon: IconError404 },
      //         { title: 'Internal Server Error', url: '/500', icon: IconServerOff },
      //         { title: 'Maintenance Error', url: '/503', icon: IconBarrierBlock },
      //       ],
      //     },
      //   ],
      // },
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
