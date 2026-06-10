import { type UserStatus } from "./schema";

export const callTypes = new Map<UserStatus, string>([
  ["active", "bg-teal-100/30 text-teal-900 dark:text-teal-200 border-teal-200"],
  ["inactive", "bg-neutral-300/40 border-neutral-300"],
  ["invited", "bg-sky-200/40 text-sky-900 dark:text-sky-100 border-sky-300"],
  [
    "suspended",
    "bg-destructive/10 dark:bg-destructive/50 text-destructive dark:text-primary border-destructive/10",
  ],
]);

export const userStatus = [
  {
    label: "Active",
    value: "TRUE",
  },
  {
    label: "Inactive",
    value: "FALSE",
  }
];

export const userTypes = [
  {
    label: "Master Admin",
    value: "MASTER_ADMIN",
  },
  {
    label: "Super Admin",
    value: "SUPER_ADMIN",
  },
  {
    label: "State Admin",
    value: "STATE_ADMIN",
  },
  {
    label: "District Admin",
    value: "DISTRICT_ADMIN",
  },
  {
    label: "Tehsildar",
    value: "TEHSILDAR",
  },
  {
    label: "Naib Tehsildar",
    value: "NAIB_TEHSILDAR",
  },
  {
    label: "Patwari",
    value: "PATWARI",
  },
  {
    label: "Girdawar",
    value: "GIRDAWAR",
  },
  {
    label: "SDM",
    value: "SDM",
  },
  {
    label: "JKRevenue+",
    value: "JKRP",
  },
  {
    label: "NGDRS",
    value: "NGDRS",
  },
  {
    label: "Bhunaksha",
    value: "BHUNAKSHA",
  },

] as const;


export const getAssignableRoles = (authRoles: string[]) => {
  if (authRoles.includes("ROLE_MASTER_ADMIN")) {
    return userTypes;
  }
  //console.log("authRoles  ",authRoles);

  if (authRoles.includes("ROLE_SUPER_ADMIN") || authRoles.includes("ROLE_STATE_ADMIN")) {
    return userTypes.filter(
      r =>
        !["MASTER_ADMIN", "JKRP", "NGDRS", "BHUNAKSHA"].includes(r.value)
    );
  }

  if (authRoles.includes("ROLE_DISTRICT_ADMIN")) {
    return userTypes.filter(r =>
      ["TEHSILDAR", "NAIB_TEHSILDAR", "PATWARI", "GIRDAWAR"].includes(r.value)
    );
  }

  return [];
};
