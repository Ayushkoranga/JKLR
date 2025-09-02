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

 



export function getSidebarData(): SidebarData {
  const { auth } = useAuth() as { auth: AuthType }
  const roles = auth?.roles ?? []
  const isAdmin = roles.includes('ROLE_SUPER_ADMIN')
  const isTehsildar = roles.includes('ROLE_TEHSILDAR')
  
const baseSidebarData: Omit<SidebarData, 'navGroups'> = {
  
  user: {
    name: 'satnaing',
    email: 'satnaingdev@gmail.com',
    avatar: '/avatars/shadcn.jpg',
  },
 teams: [
  ...(isAdmin
    ? [
        {
          name: 'Admin',
          logo: Command,
          plan: 'Revenue Dashboard',
        },
      ]
    : []),

     ...(isTehsildar
    ? [
        {
          name: 'Tehsildar',
          logo: Command, // Replace with an appropriate icon
          plan: 'Tehsil Dashboard',
        },
      ]
    : []),

  // {
  //   name: 'Acme Inc',
  //   logo: GalleryVerticalEnd,
  //   plan: 'Enterprise',
  // },
  // {
  //   name: 'Acme Corp.',
  //   logo: AudioWaveform,
  //   plan: 'Startup',
  // },
]

}

  var url1="";
   var url2="";
    var url3="";
    var url4="";
    var url5="";
  if(isAdmin){
    url1='/admin';
    url2='/admin/users';
    url3='/admin/tasks';
    url4='/admin/chats';
    url5='/admin/jamabandi';
  }

    if(isTehsildar){
    url1='/tehsildar';
    url2='/tehsildar/mutation';
  }

  return {
    ...baseSidebarData,
    navGroups: [
      {
        title: 'General',
        items: [
          {
            title: 'Dashboard',
            url: url1,
            icon: IconLayoutDashboard,
          },
          ...(isAdmin
            ? [
              {
                title: 'Create Users',
                url: url2,
                icon: IconUsers,
              },
              // {
              //   title: 'View Jamabandi',
              //   url: url5,
              //   icon: IconUsers,
              // },
            ]
            : []),

                      ...(isTehsildar
            ? [
              {
                title: 'Mutation',
                url: url2,
                icon: IconUsers,
              },
              // {
              //   title: 'View Jamabandi',
              //   url: url5,
              //   icon: IconUsers,
              // },
            ]
            : []),
            
          // {
          //   title: 'Tasks',
          //   url: url3,
          //   icon: IconChecklist,
          // },
          // {
          //   title: 'Chats',
          //   url: url4,
          //   badge: '3',
          //   icon: IconMessages,
          // },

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
