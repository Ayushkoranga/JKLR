'use client'

import { Main } from '@/components/layout/main'
import { IconUserPlus, IconUsers, IconUserCheck, IconUserX, IconShield } from '@tabler/icons-react'

import useAuth from '@/hooks/useAuth'
import type { AuthType } from '@/context/AuthProvider'
import { useEffect, useState } from 'react'
import { cn } from '@/lib/utils'
import { useGenericDialog } from './components/server-side/GenericDialogProvider'
import { fetchUsersFromServer } from './components/server-side/get-data-from-server'
import { GenericPrimaryButtons } from './components/server-side/GenericPrimaryButtons'
import { ServerSideDataTable } from './components/server-side/server-side-data-table'
import { GenericDialogs } from './components/server-side/GenericDialogs'
import { UsersActionDialog } from './components/users-action-dialog'
import { UsersInviteDialog } from './components/users-invite-dialog'
import { UsersDeleteDialog } from './components/users-delete-dialog'
import { InnerHeader } from '@/components/layout/structure/InnerHeader'

/* ─── Stat card types ──────────────────────────────────────────────────── */

interface StatCardProps {
    label: string
    value: number | string
    sub?: string
    icon: React.ReactNode
    accentClass: string   // tailwind border-top color utility via inline style trick
    accentHex: string
    delay?: number
}

/* ─── Animated stat card ───────────────────────────────────────────────── */

function StatCard({ label, value, sub, icon, accentHex, delay = 0 }: StatCardProps) {
    const [visible, setVisible] = useState(false)

    useEffect(() => {
        const t = setTimeout(() => setVisible(true), delay)
        return () => clearTimeout(t)
    }, [delay])

    return (
        <div
            className={cn(
                'relative flex flex-col gap-1 rounded-xl border bg-card px-5 py-4 shadow-sm transition-all duration-500',
                visible ? 'translate-y-0 opacity-100' : 'translate-y-3 opacity-0'
            )}
            style={{ borderTop: `3px solid ${accentHex}` }}
        >
            {/* icon watermark */}
            <div
                className='pointer-events-none absolute right-4 top-6 opacity-[20]'
                style={{ color: accentHex }}
                aria-hidden
            >
                <div className='scale-[2.2] origin-top-right'>{icon}</div>
            </div>

            <span className='text-[11px] font-semibold uppercase tracking-widest text-muted-foreground'>
                {label}
            </span>
            <span className='text-3xl font-bold tracking-tight text-foreground leading-none'>
                {value}
            </span>
            {sub && (
                <span className='text-xs text-muted-foreground mt-0.5'>{sub}</span>
            )}
        </div>
    )
}

/* ─── Divider with label ───────────────────────────────────────────────── */

function SectionDivider({ label }: { label: string }) {
    return (
        <div className='flex items-center gap-3 mb-1'>
            <span className='text-[11px] font-semibold uppercase tracking-widest text-muted-foreground whitespace-nowrap'>
                {label}
            </span>
            <div className='h-px flex-1 bg-border' />
        </div>
    )
}

function RoleDistributionCard({
    stats,
}: {
    stats: {
        superAdmins: number
        districtAdmins: number
        tehsildars: number
        nts: number
        girdawars: number
        patwaris: number
        thirdParty: number
        root: number
    }
}) {
    const items = [
        {
            label: 'Root',
            value: stats.root,
            color: 'bg-orange-500',
        },
        {
            label: 'Super Admin',
            value: stats.superAdmins,
            color: 'bg-amber-500',
        },
        {
            label: 'District Admin',
            value: stats.districtAdmins,
            color: 'bg-blue-500',
        },
        {
            label: 'Tehsildar',
            value: stats.tehsildars,
            color: 'bg-violet-500',
        },
        {
            label: 'Naib Tehsildar',
            value: stats.nts,
            color: 'bg-pink-500',
        },
        {
            label: 'Girdawar',
            value: stats.girdawars,
            color: 'bg-pink-500',
        },
        {
            label: 'Patwari',
            value: stats.patwaris,
            color: 'bg-teal-500',
        },
        {
            label: '3rd Party',
            value: stats.thirdParty,
            color: 'bg-slate-500',
        },
    ]

    return (
        <div className='mb-6 rounded-xl border bg-card shadow-sm'>
            {/* header */}
            <div className='border-b px-4 py-3'>
                <h2 className='text-xs font-semibold uppercase tracking-widest text-muted-foreground'>
                    Role Distribution
                </h2>
            </div>

            {/* single row */}
            <div className='flex overflow-x-auto'>
                {items.map((item, index) => (
                    <div
                        key={item.label}
                        className={cn(
                            'min-w-[140px] flex-1 px-4 py-4',
                            index !== items.length - 1 && 'border-r'
                        )}
                    >
                        <div className='flex items-center gap-2'>
                            <span
                                className={`h-2.5 w-2.5 rounded-full ${item.color}`}
                            />

                            <span className='text-xs text-muted-foreground whitespace-nowrap'>
                                {item.label}
                            </span>
                        </div>

                        <div className='mt-2 text-2xl font-bold tracking-tight'>
                            {item.value}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    )
}

/* ─── Main page ────────────────────────────────────────────────────────── */

export default function UsersPage() {
    const { setOpen } = useGenericDialog<unknown>()

    const { auth } = useAuth() as { auth: AuthType }
    const roles = auth?.roles ?? []
    const isDistrictAdmin = roles.includes('ROLE_DISTRICT_ADMIN')
    const isStateAdmin = roles.includes('ROLE_STATE_ADMIN')

    /* live stats fetched once on mount */
    const [stats, setStats] = useState({
        total: 0,
        active: 0,
        inactive: 0,
        admins: 0,

        patwaris: 0,
        nts: 0,
        girdawars: 0,
        masterAdmins: 0,
        superAdmins: 0,
    })

    useEffect(() => {
        fetchUsersFromServer({
            pageIndex: 0,
            pageSize: 9999,
            sorting: [],
            globalFilter: '',
            filters: { role: [], isactive: [] },
        }).then((res) => {
            const all = res.data
            setStats({
                total: res.total,

                active: all.filter((u) => u.isactive === true).length,

                inactive: all.filter((u) => u.isactive === false).length,

                admins: all.filter((u) =>
                    [
                        'MASTER ADMIN',
                        'STATE ADMIN',
                        'DISTRICT ADMIN',
                        'SUPER ADMIN',
                    ].includes(u.role)
                ).length,

                superAdmins: all.filter((u) => u.role === 'SUPER ADMIN').length,

                districtAdmins: all.filter((u) => u.role === 'DISTRICT ADMIN').length,

                patwaris: all.filter((u) => u.role === 'PATWARI').length,

                nts: all.filter((u) => u.role === 'NAIB TEHSILDAR').length,

                girdawars: all.filter((u) => u.role === 'GIRDAWAR').length,

                tehsildars: all.filter((u) => u.role === 'TEHSILDAR').length,

                thirdParty: all.filter((u) => u.role === 'JKRP' || u.role === 'BHUNAKSHA').length,

                root: all.filter((u) => u.role === 'MASTER ADMIN').length,

            })
        })
    }, [])

    const buttons = [
        {
            label: 'Add User',
            icon: <IconUserPlus size={16} />,
            variant: 'default',
            action: 'add',
        },
    ]

    const statCards: Omit<StatCardProps, 'delay'>[] = [
        {
            label: 'Total Users',
            value: stats.total,
            sub: 'all registrations',
            icon: <IconUsers size={24} />,
            accentClass: '',
            accentHex: '#64748b',
        },
        {
            label: 'Active',
            value: stats.active,
            sub:
                stats.total > 0
                    ? `${Math.round((stats.active / stats.total) * 100)}% of total`
                    : '—',
            icon: <IconUserCheck size={24} />,
            accentClass: '',
            accentHex: '#22c55e',
        },
        {
            label: 'Inactive',
            value: stats.inactive,
            sub: 'require attention',
            icon: <IconUserX size={24} />,
            accentClass: '',
            accentHex: '#ef4444',
        },
        // {
        //     label: 'Admins',
        //     value: stats.admins,
        //     sub: 'district · state · master',
        //     icon: <IconShield size={24} />,
        //     accentClass: '',
        //     accentHex: '#3b82f6',
        // },
    ]

    return (
        <>
            <InnerHeader fixed />

            <Main>


                {/* ── Page header ── */}
                <div className='mb-6 flex flex-wrap items-start justify-between gap-4'>
                    <div className='space-y-0.5'>
                        <div className='flex items-center gap-2'>
                            {/* accent bar */}
                            <span className='inline-block h-7 w-1 rounded-full bg-primary' aria-hidden />
                            <h1 className='text-2xl font-bold tracking-tight leading-none'>
                                User Management
                            </h1>
                        </div>
                        <p className='text-sm text-muted-foreground pl-3'>
                            Manage registrations, roles &amp; access across districts
                        </p>
                    </div>

                    {!isDistrictAdmin && !isStateAdmin && (
                        <GenericPrimaryButtons
                            buttons={buttons}
                            onAction={(action) => setOpen(action)}
                        />
                    )}
                </div>

                {/* ── Stat cards ── */}
                <div className='mb-6 grid grid-cols-2 gap-3 sm:grid-cols-3'>
                    {statCards.map((card, i) => (
                        <StatCard key={card.label} {...card} delay={i * 80} />
                    ))}
                </div>
                {/* Role Wise Card */}
                <RoleDistributionCard stats={stats} />

                {/* ── Table section ── */}
                <SectionDivider label='All Users' />

                <div className='-mx-4 flex-1 overflow-auto px-4 py-1'>
                    <ServerSideDataTable
                        fetchData={fetchUsersFromServer}
                        showActions={!isStateAdmin}
                    />
                </div>
            </Main>

            {/* ── Dialogs ── */}
            <GenericDialogs
                entityName='user'
                ActionDialog={UsersActionDialog}
                InviteDialog={UsersInviteDialog}
                DeleteDialog={UsersDeleteDialog}
            />
        </>
    )
}