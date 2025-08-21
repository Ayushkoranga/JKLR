import { Header } from '@/components/layout/header'
import { ProfileDropdown } from '@/components/profile-dropdown'
import { Search } from '@/components/search'
import { ThemeSwitch } from '@/components/theme-switch'

import CommonDt from './commonDt'
import { NotificationDropdown } from '@/components/notifications/NotificationDropdown'

export default function UsersData() {

    return (
        <>
            <Header fixed>
                <div className='ml-auto flex items-center space-x-4'>
                <Search />
                    <NotificationDropdown />
                    <ThemeSwitch />
                    <ProfileDropdown />
                </div>
            </Header>

            <CommonDt />

        </>
    )
}
