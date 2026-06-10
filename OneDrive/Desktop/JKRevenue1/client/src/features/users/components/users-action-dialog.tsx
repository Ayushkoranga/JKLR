"use client";

import { z } from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/components/ui/form";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select"
import { Input } from "@/components/ui/input";
import { PasswordInput } from "@/components/password-input";
import { SelectDropdown } from "@/components/select-dropdown";
import { getAssignableRoles, userTypes } from "../data/data";
import { type User } from "../data/schema";
import axios, { axiosPrivate } from "@/axios/axios";
import { useEffect, useState } from "react";
import { d, e } from "@/components/utils/crypto";
import { toast } from "sonner";
import MultiSelect from "@/components/ui/MultiSelect";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import { Switch } from "@/components/ui/switch";



const formSchema = z
  .object({
    isactive: z.boolean(),
    district: z.string(),
    tehsil: z.string(),
    village: z.union([
      z.string(),
      z.array(z.string()),
    ]),
    username: z
      .string()
      .min(1, "Username is required.")
      .regex(/^[a-zA-Z0-9_@. ]*$/, "Username cannot contain special characters except _ @ ."),
    firstname: z
      .string()
      .min(1, "First Name is required.")
      .regex(/^[a-zA-Z0-9 ]*$/, "First Name cannot contain special characters."),
    middlename: z.string().nullable().optional().transform(v => v ?? ""),
    lastname: z
      .string()
      .min(1, "Last Name is required.")
      .regex(/^[a-zA-Z0-9 ]*$/, "Last Name cannot contain special characters."),
    mobile: z
      .string()
      .min(1, "Mobile number is required.")
      .max(10)
      .regex(/^[0-9]*$/, "Mobile number can only contain digits."),
    email: z
      .string()
      .min(1, "Email is required.")
      .email("Invalid email address."),
    password: z.string().transform((pwd) => pwd.trim()),
    confirmpassword: z.string().transform((pwd) => pwd.trim()),
    role: z.string().min(1, "Role is required."),
    isEdit: z.boolean(),
  })
  .superRefine((data, ctx) => {
    const { isEdit, password, confirmpassword, role, district, tehsil, village } = data;

    // Password required if not editing
    if (!isEdit && password.trim().length === 0) {
      ctx.addIssue({
        path: ["password"],
        code: z.ZodIssueCode.custom,
        message: "Password is required.",
      });
    }

    // Password length
    if (!isEdit || password.trim().length > 0) {
      if (password.length < 8) {
        ctx.addIssue({
          path: ["password"],
          code: z.ZodIssueCode.custom,
          message: "Password must be at least 8 characters long.",
        });
      }

      if (!/[a-z]/.test(password)) {
        ctx.addIssue({
          path: ["password"],
          code: z.ZodIssueCode.custom,
          message: "Password must contain at least one lowercase letter.",
        });
      }

      if (!/\d/.test(password)) {
        ctx.addIssue({
          path: ["password"],
          code: z.ZodIssueCode.custom,
          message: "Password must contain at least one number.",
        });
      }

      if (password !== confirmpassword) {
        ctx.addIssue({
          path: ["confirmpassword"],
          code: z.ZodIssueCode.custom,
          message: "Passwords don't match.",
        });
      }
    }


    // Role-based validation for district, tehsil, and village
    if (role === "PATWARI" || role === "GIRDAWAR") {
      // For Patwari, district, tehsil, and village are mandatory
      if (district.trim().length === 0) {
        ctx.addIssue({
          path: ["district"],
          code: z.ZodIssueCode.custom,
          message: "District is required for Patwari/Girdawar.",
        });
      }

      if (tehsil.trim().length === 0) {
        ctx.addIssue({
          path: ["tehsil"],
          code: z.ZodIssueCode.custom,
          message: "Tehsil is required for Patwari/Girdawar.",
        });
      }

      if (typeof village !== "string" || village.trim().length === 0) {
        ctx.addIssue({
          path: ["village"],
          code: z.ZodIssueCode.custom,
          message: "Village is required for Patwari/Girdawar.",
        });
      }
    } else if (role === "TEHSILDAR" || role === "NAIB_TEHSILDAR" || role === "SDM") {
      // For Tehsildar, Naib Tehsildar and SDM, only district and tehsil are mandatory
      if (district.trim().length === 0) {
        ctx.addIssue({
          path: ["district"],
          code: z.ZodIssueCode.custom,
          message: "District is required for Tehsildar/Naib Tehsildar/SDM.",
        });
      }

      if (tehsil.trim().length === 0) {
        ctx.addIssue({
          path: ["tehsil"],
          code: z.ZodIssueCode.custom,
          message: "Tehsil is required for Tehsildar/Naib Tehsildar/SDM.",
        });
      }

      if (role === "NAIB_TEHSILDAR") {
        if (!Array.isArray(village) || village.length === 0) {
          ctx.addIssue({
            path: ["village"],
            code: z.ZodIssueCode.custom,
            message: "At least one village is required for Naib Tehsildar.",
          });
        }
      }
    } else if (role === "DISTRICT_ADMIN") {
      // For District Admin, only district is mandatory
      if (district.trim().length === 0) {
        ctx.addIssue({
          path: ["district"],
          code: z.ZodIssueCode.custom,
          message: "District is required for District Admin.",
        });
      }
    }

  });


type UserForm = z.infer<typeof formSchema>;

interface Props {
  currentRow?: any;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  isProfileEdit?: boolean;
}

//const errRef = useRef<HTMLParagraphElement>(null);

export function UsersActionDialog({ currentRow, open, onOpenChange, isProfileEdit }: Props) {

  //const { auth } = useAuth() as { auth: AuthType };
  const { auth, setAuth } = useAuth() as {
    auth: AuthType;
    setAuth: React.Dispatch<React.SetStateAction<AuthType>>;
  };
  const roles = auth?.roles ?? [];

  const filteredUserTypes = getAssignableRoles(roles);

  const isDistrictAdmin = roles.includes("ROLE_DISTRICT_ADMIN");

  const [profileData, setProfileData] = useState<any>(null);
  const [loadingProfile, setLoadingProfile] = useState(false);

  useEffect(() => {
    if (open && isProfileEdit) {
      const fetchProfile = async () => {
        setLoadingProfile(true);
        try {
          const res = await axiosPrivate.post("/api/v1/get-loggedin-user");
          if (res?.status === 200) {
            const result = JSON.parse(await d(res.data));
            setProfileData({
              ...result,
              district: result.districtId?.toString() || "NA",
              tehsil: result.tehsilId?.toString() || "NA",
              village: "NA", 
              username: result.username || "NA",
              role: result.roles?.[0]?.name?.replace("ROLE_", "") || "PATWARI",
              mobile: result.mobile?.toString() || "",
              email: result.email || "",
            });
          }
        } catch (error) {
          console.error("Failed to fetch profile");
        } finally {
          setLoadingProfile(false);
        }
      };
      fetchProfile();
    } else if (!open) {
      setProfileData(null);
    }
  }, [open, isProfileEdit]);

  const activeRow = isProfileEdit ? profileData : currentRow;
  const isEdit = !!activeRow;
  const isForced = isProfileEdit && !auth?.profileUpdated;

  const EDITABLE_FIELDS = isDistrictAdmin ? ["email", "mobile", "isactive"] : ["firstname", "middlename", "lastname", "email", "mobile", "password", "confirmpassword", "isactive"] as const;

  const READONLY_FIELDS_FOR_DISTRICT_ADMIN = [
    "username",
    "firstname",
    "middlename",
    "lastname",
    "password",
    "confirmpassword",
  ] as const;


  type EditableField = (typeof EDITABLE_FIELDS)[number];

  const buildUpdatePayload = (
    data: UserForm,
    dirtyFields: Partial<Record<EditableField, boolean>>
  ) => {
    const payload: Partial<UserForm> = {};

    EDITABLE_FIELDS.forEach((field) => {
      if (dirtyFields[field]) {
        payload[field] = data[field];
      }
    });

    // If password is empty, don't send it
    if (!payload.password) {
      delete payload.password;
      delete payload.confirmpassword;
    }

    return payload;
  };


  const form = useForm<UserForm>({
    resolver: zodResolver(formSchema),
    defaultValues: isEdit
      ? {
        ...activeRow,
        password: "",
        confirmpassword: "",
        isEdit,
      }
      : {
        district: "",
        tehsil: "",
        village: "",
        username: "",
        firstname: "",
        middlename: "",
        lastname: "",
        email: "",
        role: "",
        mobile: "",
        password: "",
        confirmpassword: "",
        isactive: true,
        isEdit,
      },
  });

  useEffect(() => {
    if (isEdit && activeRow) {
      form.reset({
        ...activeRow,
        password: "",
        confirmpassword: "",
        isactive: activeRow.isactive ?? true,
        isEdit,
      });
    }
  }, [isEdit, activeRow, form]);


  // const onSubmit = (values: UserForm) => {
  //   form.reset();
  //   showSubmittedData(values);
  //   onOpenChange(false);
  // };

  const isPasswordTouched = !!form.formState.dirtyFields.password;

  const [districts, setDistricts] = useState([]);

  const [tehsils, setTehsils] = useState([]);

  const [villages, setVillage] = useState([]);

  const [selectedRole, setSelectedRole] = useState("");


  const fetchDistricts = async () => {
    try {
      const response = await axiosPrivate.post("/api/v1/get-districts");
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data))
        //   console.log(result)
        setDistricts(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch districts:", error);
    }
  };

  useEffect(() => {

    fetchDistricts();
  }, []);

  const fetchTehsil = async (districtId: string) => {
    try {
      const param = {
        district: districtId
      }
      const response = await axiosPrivate.post("/api/v1/get-tehsil-by-district", await e(param));
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data))
        //   console.log(result)
        setTehsils(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchVillage = async (tehsilId: string) => {
    const selectedRole = isEdit ? activeRow?.role : form.getValues("role");
    const getDistrictId = () =>
      isEdit ? activeRow?.districtid : form.getValues("district");
    const userId = isEdit ? activeRow?.id : null;

    try {
      const param = {
        district: getDistrictId(),
        tehsil: tehsilId,
        edit: isEdit,
        userId: userId
      }

      // console.log('param', param)
      let apiURL = selectedRole === "PATWARI" ? "/api/v1/get-village-by-tehsil" : "/api/v1/get-village-by-tehsil-multi";
      const response = await axiosPrivate.post(apiURL, await e(param));
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data))
        // console.log('village', result)
        setVillage(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Village:", error);
    }
  };

  // console.log('currentRow', currentRow)

  // console.log('form errors', form.formState.errors);

  const saveUser = async (data: UserForm) => {
    try {
      let payload: any;
      let url: string;

      if (isEdit) {
        payload = buildUpdatePayload(
          data,
          form.formState.dirtyFields as any
        );

        const isEditNaibTehsildar =
          activeRow?.role?.includes("NAIB_TEHSILDAR");

        if (isEditNaibTehsildar) {
          const newVillageIds = normalizeVillage(data.village).map(Number);
          const oldVillageIds = activeRow?.villageid
            ? activeRow.villageid.split(",").map(Number)
            : [];


          if (newVillageIds.length === 0) {
            toast.error("At least one village is required for Naib Tehsildar.");
            return;
          }

          const hasVillageChanged = !areSameIds(
            oldVillageIds,
            newVillageIds
          );

          if (hasVillageChanged) {
            payload.village = newVillageIds;
          }
        }

        // console.log('currentRow', currentRow)
        // console.log('payload', payload)
        if (Object.keys(payload).length === 0) {
          if (isProfileEdit) {
            toast.success("Profile updated successfully.");
            form.reset();
            onOpenChange(false);
            return;
          }
          toast.info("No changes to update.");
          return;
        }
        payload.id = activeRow!.id;
        url = "/api/v1/update-profile";
      } else {
        payload = {
          ...data,
          village: normalizeVillage(data.village),
          role: [data.role],
        };
        url = "/api/auth/signup";
      }

      // console.log('payload', payload)

      const response = await axiosPrivate.post(
        url,
        await e(payload),
        {
          headers: { "Content-Type": "text/plain" },
          withCredentials: true,
        }
      );
      if (response.data && response.data.message) {
        toast.success(JSON.parse(await d(response.data.message)) || "Success");
        if (isForced) {
          setAuth((prev: AuthType) => ({ ...prev, profileUpdated: true }));
        }
        form.reset();
        onOpenChange(false);
      } else {
        toast.error("Something went wrong. Please try again.");
      }
    } catch (error: any) {
      const status = error?.response?.status;
      const message = error?.response?.data;

      if (status === 429) {
        toast.error(message);
      } else if (status === 409) {
        toast.error(JSON.parse(await d(message?.message)));
      } else {
        toast.error("Something went wrong. Please try again.");
      }
    }
  };

  const handleSpecialCharacters = (event: { target: { value: any; }; }) => {
    const value = event.target.value;
    event.target.value = value.replace(/[^a-zA-Z0-9_@. ]/g, '');
  };

  const normalizeVillage = (
    village: string | string[]
  ): string[] => {
    if (Array.isArray(village)) return village;
    if (village.trim().length === 0) return [];
    return [village];
  };

  const areSameIds = (a: number[], b: number[]) => {
    if (a.length !== b.length) return false;

    const setA = new Set(a);
    for (const id of b) {
      if (!setA.has(id)) return false;
    }
    return true;
  };


  useEffect(() => {
    if (isEdit && activeRow?.role?.includes("NAIB_TEHSILDAR")) {
      // 1. Fetch all villages for the tehsil
      fetchVillage(activeRow?.tehsilid?.toString());

      // 2. Preload ONLY valid village IDs
      const villageIds =
        typeof activeRow?.villageid === "string"
          ? activeRow.villageid
            .split(",")
            .map((id: string) => id.trim())
            .filter(
              (id: string) =>
                id &&
                id !== "NA" &&
                id.toLowerCase() !== "null"
            )
          : [];
      form.setValue("village", villageIds);
    }
  }, [isEdit, activeRow]);




  return (
    // <Dialog
    //   open={open}
    //   onOpenChange={(state) => {
        
    //     form.reset();
    //     onOpenChange(state);
    //   }}
    // >
    //   <DialogContent className="sm:max-w-lg">
    <Dialog
      open={open}
      onOpenChange={(state) => {
        if (isProfileEdit) return;
        form.reset();
        onOpenChange(state);
      }}
    >
      <DialogContent 
        className="sm:max-w-lg"
        onInteractOutside={(e) => {
          if (isProfileEdit) e.preventDefault();
        }}
        onEscapeKeyDown={(e) => {
          if (isProfileEdit) e.preventDefault();
        }}
        showCloseButton={!isProfileEdit}
      >
        <DialogHeader className="text-left">
          {/* <DialogTitle>{isEdit ? "Edit User" : "Add New User"}</DialogTitle>
          <DialogDescription>
            {isEdit ? "Update the user here." : "Add new user here."}
            {isEdit && isDistrictAdmin && (
              <p className="text-red-500 mt-2">Note: You can only edit the status, email, mobile number and assign/reassign villages for a user.</p>
            )}
          </DialogDescription> */}
          <DialogTitle>
            {isForced ? "Complete Your Profile" : isEdit ? "Edit User" : "Add New User"}
          </DialogTitle>
          <DialogDescription>
            {isForced
              ? "Please update your profile information before continuing. This is required only once."
              : isEdit
              ? "Update the user here."
              : "Add new user here."}
            {isEdit && !isForced && isDistrictAdmin && (
              <p className="text-red-500 mt-2">Note: You can only edit the status, email, mobile number and assign/reassign villages for a user.</p>
            )}
          </DialogDescription>
        </DialogHeader>

        <div className="w-full overflow-y-auto py-1 pr-4">
          <Form {...form}>
            <form
              id="user-form"
              onSubmit={form.handleSubmit(saveUser)}
              className="space-y-4 p-2 sm:p-4"  // Adjust padding for mobile screens
            >
              {/* Role Dropdown */}
              {!isEdit && (
                <FormField
                  control={form.control}
                  name="role"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">Role</FormLabel>
                      <FormControl>
                        <SelectDropdown
                          defaultValue={field.value}
                          onValueChange={(val) => {
                            field.onChange(val);
                            setSelectedRole(val);
                          }}
                          placeholder="Select a role"
                          className="col-span-4 w-auto"
                          items={filteredUserTypes.map(({ label, value }) => ({ label, value }))}
                        />
                      </FormControl>
                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}

              {/* Conditional Dropdowns (District, Tehsil, Village) */}
              {!isEdit && (selectedRole === "DISTRICT_ADMIN" || selectedRole === "TEHSILDAR" || selectedRole === "NAIB_TEHSILDAR" || selectedRole === "PATWARI" || selectedRole === "GIRDAWAR" || selectedRole === "SDM") && (
                <FormField
                  control={form.control}
                  name="district"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">District</FormLabel>
                      <FormControl >
                        <Select
                          onValueChange={(value) => {
                            field.onChange(value);
                            fetchTehsil(value);
                            setTehsils([]);
                            setVillage([]);
                          }}
                          defaultValue={field.value}
                        >
                          <FormControl>
                            <SelectTrigger className="col-span-4 w-auto">
                              <SelectValue placeholder="Select District" />
                            </SelectTrigger>
                          </FormControl>
                          <SelectContent>
                            {districts?.map((district, index) => (
                              <SelectItem key={index} value={district.distId.toString()}>
                                {district.distNameE} / {district.distNameU}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </FormControl>
                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}

              {!isEdit && (selectedRole === "TEHSILDAR" || selectedRole === "NAIB_TEHSILDAR" || selectedRole === "PATWARI" || selectedRole === "GIRDAWAR" || selectedRole === "SDM") && (
                <FormField
                  control={form.control}
                  name="tehsil"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">Tehsil</FormLabel>
                      <FormControl>
                        <Select
                          onValueChange={(value) => {
                            field.onChange(value);
                            fetchVillage(value);
                            setVillage([]);
                          }}
                          defaultValue={field.value}
                        >
                          <FormControl>
                            <SelectTrigger className="col-span-4 w-auto">
                              <SelectValue placeholder="Select Tehsil" />
                            </SelectTrigger>
                          </FormControl>
                          <SelectContent>
                            {tehsils?.map((tehsil, index) => (
                              <SelectItem key={index} value={tehsil.tehId.toString()}>
                                {tehsil.tehNameE} / {tehsil.tehNameU}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </FormControl>
                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}

              {!isEdit && (selectedRole === "PATWARI" || selectedRole === "GIRDAWAR") && (
                <FormField
                  control={form.control}
                  name="village"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">Village</FormLabel>
                      <FormControl>
                        <Select onValueChange={(value) => field.onChange(value)} defaultValue={field.value}>
                          <FormControl>
                            <SelectTrigger className="col-span-4 w-auto">
                              <SelectValue placeholder="Select Village" />
                            </SelectTrigger>
                          </FormControl>
                          <SelectContent>
                            {villages?.map((vill, index) => (
                              <SelectItem key={index} value={vill.villId.toString()}>
                                {vill.villNameE} / {vill.villNameU}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      </FormControl>
                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}

              {/* Multi-Select Villages for NT */}
              {!isEdit && selectedRole === "NAIB_TEHSILDAR" && (
                <FormField
                  control={form.control}
                  name="village"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">
                        Village
                      </FormLabel>

                      <FormControl>
                        <div className="col-span-4">
                          <MultiSelect
                            values={villages.map((v) => ({
                              key: v.villId.toString(),
                              value: `${v.villNameE} / ${v.villNameU}`,
                            }))}
                            value={Array.isArray(field.value) ? field.value : []}
                            onChange={field.onChange}
                            placeholder="Select villages"
                          />
                        </div>
                      </FormControl>

                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}

              {/* Other Fields */}
              {[
                { name: "username", placeholder: "user_name", editable: false },
                { name: "firstname", placeholder: "John", editable: true },
                { name: "middlename", placeholder: "Middle Name", editable: true },
                { name: "lastname", placeholder: "Doe", editable: true },
                { name: "email", placeholder: "john.doe@gmail.com", editable: true },
                { name: "mobile", placeholder: "9874563215", editable: true, maxLength: 10 },
              ].map(({ name, placeholder, editable, maxLength }, idx) => {
                if (isEdit && !editable) return null;

                return (
                  <FormField
                    key={idx}
                    control={form.control}
                    name={name as keyof UserForm}
                    render={({ field }) => (
                      <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2">
                        <FormLabel className="col-span-2 text-right">
                          {name.charAt(0).toUpperCase() + name.slice(1)}
                        </FormLabel>
                        <FormControl>
                          <Input
                            placeholder={placeholder}
                            className={`col-span-4 ${isEdit &&
                              isDistrictAdmin &&
                              READONLY_FIELDS_FOR_DISTRICT_ADMIN.includes(name as any)
                              ? "bg-gray-100 cursor-not-allowed"
                              : ""
                              }`}

                            maxLength={maxLength}
                            autoComplete="off"
                            {...field}
                            readOnly={
                              isEdit &&
                              isDistrictAdmin &&
                              READONLY_FIELDS_FOR_DISTRICT_ADMIN.includes(name as any)
                            }
                            onChange={(e) => {
                              if (
                                isEdit &&
                                isDistrictAdmin &&
                                READONLY_FIELDS_FOR_DISTRICT_ADMIN.includes(name as any)
                              ) {
                                return; // 🔒 hard stop
                              }
                              handleSpecialCharacters(e);
                              field.onChange(e);
                            }}
                          />
                        </FormControl>
                        <FormMessage className="col-span-4 col-start-3" />
                      </FormItem>
                    )}
                  />
                );
              })}

              {/* Multi-Select Villages for NT - Edit Mode */}
              {isEdit && currentRow?.role?.includes("NAIB_TEHSILDAR") && (
                <FormField
                  control={form.control}
                  name="village"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">
                        Village
                      </FormLabel>

                      <FormControl>
                        <div className="col-span-4">
                          <MultiSelect
                            values={villages.map((v) => ({
                              key: v.villId.toString(),
                              value: `${v.villNameE} / ${v.villNameU}`,
                            }))}
                            value={Array.isArray(field.value) ? field.value : []}
                            onChange={field.onChange}
                            placeholder="Select villages"
                          />
                        </div>
                      </FormControl>

                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}

              {/* User Active / Inactive Toggle */}
              {/*{isEdit && (*/}
              {isEdit && !isForced && (
                <FormField
                  control={form.control}
                  name="isactive"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                      <FormLabel className="col-span-2 text-right">
                        Status
                      </FormLabel>

                      <FormControl>
                        <div className="col-span-4 flex items-center gap-3">
                          <Switch
                            checked={field.value}
                            onCheckedChange={field.onChange}
                          />
                          <span className="text-sm font-medium">
                            {field.value ? "Active" : "Inactive"}
                          </span>
                        </div>
                      </FormControl>

                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}



              {!(isEdit && isDistrictAdmin) && !isProfileEdit &&  !isForced && (
                <>
                  {/* Password Fields */}
                  {[
                    { name: "password", placeholder: "e.g., S3cur3P@ssw0rd" },
                    { name: "confirmpassword", placeholder: "e.g., S3cur3P@ssw0rd", disabled: !isPasswordTouched },
                  ].map(({ name, placeholder, disabled }, idx) => (
                    <FormField
                      key={idx}
                      control={form.control}
                      name={name}
                      render={({ field }) => (
                        <FormItem className="grid grid-cols-6 items-center gap-x-4 gap-y-2 sm:gap-y-4">
                          <FormLabel className="col-span-2 text-right">{name.charAt(0).toUpperCase() + name.slice(1)}</FormLabel>
                          <FormControl>
                            <PasswordInput
                              placeholder={placeholder}
                              disabled={disabled}
                              className="col-span-4"
                              {...field}
                            />
                          </FormControl>
                          <FormMessage className="col-span-4 col-start-3" />
                        </FormItem>
                      )}
                    />
                  ))}
                </>
              )}


              <DialogFooter>
                <Button type="submit" form="user-form" className="w-full sm:w-auto">
                  {isEdit ? "Update User" : "Add User"}
                </Button>
              </DialogFooter>
            </form>
          </Form>
        </div>
      </DialogContent>
    </Dialog>

  );
}
