import { useLayoutEffect, useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";

const RESTRICTED_ROLES = [
    "ROLE_MASTER_ADMIN",
    "ROLE_SUPER_ADMIN",
    "ROLE_DISTRICT_ADMIN",
    "ROLE_TEHSILDAR",
    "ROLE_NAIB_TEHSILDAR",
    "ROLE_PATWARI",
    "ROLE_STATE_ADMIN",
    "ROLE_SDM"
];

const ROLE_DASHBOARDS: Record<string, string> = {
    ROLE_MASTER_ADMIN: "/masterAdmin",
    ROLE_SUPER_ADMIN: "/superAdmin",
    ROLE_DISTRICT_ADMIN: "/districtAdmin",
    ROLE_TEHSILDAR: "/tehsildar",
    ROLE_NAIB_TEHSILDAR: "/naibTehsildar",
    ROLE_PATWARI: "/patwari",
    ROLE_STATE_ADMIN: "/stateAdmin",
    ROLE_SDM: "/sdm",
};

export function RoleRedirectGuard({ children }: { children: React.ReactNode }) {
    const { auth } = useAuth() as { auth: AuthType };
    const navigate = useNavigate();
    const location = useLocation();
    const [allowRender, setAllowRender] = useState(false);

    // Store last visited path in sessionStorage when navigating
    useEffect(() => {
        if (auth?.user && location.pathname !== '/' && !['/login', '/register'].includes(location.pathname)) {
            const restricted = auth.roles?.some(role =>
                RESTRICTED_ROLES.includes(role.toUpperCase())
            );
            if (restricted) {
                sessionStorage.setItem('lastVisitedPath', location.pathname);
            }
        }
    }, [location.pathname, auth]);

    useLayoutEffect(() => {
        // No user → show public home normally
        if (!auth?.user) {
            setAllowRender(true);
            return;
        }

        const restricted = auth.roles?.some(role =>
            RESTRICTED_ROLES.includes(role.toUpperCase())
        );

        if (restricted) {
            // Try to get last visited path
            const lastPath = sessionStorage.getItem('lastVisitedPath');

            // Find user's role dashboard as fallback
            const userRole = auth.roles?.find(role =>
                RESTRICTED_ROLES.includes(role.toUpperCase())
            );
            const defaultDashboard = userRole
                ? ROLE_DASHBOARDS[userRole.toUpperCase()]
                : "/default";

            const redirectTo = lastPath || defaultDashboard;
            navigate(redirectTo, { replace: true });
            return;
        }

        // Allowed → enable render
        setAllowRender(true);
    }, [auth, navigate]);

    if (!allowRender) return null;

    return <>{children}</>;
}