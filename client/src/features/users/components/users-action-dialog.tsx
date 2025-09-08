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
import { userTypes } from "../data/data";
import { type User } from "../data/schema";
import axios, { axiosPrivate } from "@/axios/axios";
import { useEffect, useState } from "react";
import { d, e } from "@/components/utils/crypto";
import { toast } from "sonner";

const formSchema = z
  .object({
    district: z.string().min(1, "District is required."),
    tehsil: z.string().min(1, "Tehsil is required."),
    village: z.string(),
    username: z.string().min(1, "Username is required."),
    firstname: z.string().min(1, "First Name is required."),
    middlename: z.string(),
    lastname: z.string().min(1, "Last Name is required."),
    mobile: z.string().min(1, "Mobile number is required.").max(10),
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
    const { isEdit, password, confirmpassword, role, village } = data;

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

    // ✅ Village required for Patwari
    if (role === "patwari" && village.trim().length === 0) {
      ctx.addIssue({
        path: ["village"],
        code: z.ZodIssueCode.custom,
        message: "Village is required for Patwari.",
      });
    }
  });


type UserForm = z.infer<typeof formSchema>;

interface Props {
  currentRow?: User;
  open: boolean;
  onOpenChange: (open: boolean) => void;
}

//const errRef = useRef<HTMLParagraphElement>(null);


export function UsersActionDialog({ currentRow, open, onOpenChange }: Props) {
  const isEdit = !!currentRow;
  const form = useForm<UserForm>({
    resolver: zodResolver(formSchema),
    defaultValues: isEdit
      ? {
        ...currentRow,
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
        isEdit,
      },
  });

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

  const fetchTehsil = async (disrictId: string) => {
    try {
      const param = {
        district: disrictId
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
    try {
      const param = {
        tehsil: tehsilId
      }

      // console.log(param)
      const response = await axiosPrivate.post("/api/v1/get-village-by-tehsil", await e(param));
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data))
        // console.log('village', result)
        setVillage(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Village:", error);
    }
  };

  const saveUser = async (data: UserForm) => {

    //alert("sdsdsadasd")
    const formData = {
      ...data,
      role: [data.role],  // ✅ overwrite role with an array
    };

    try {

      // console.log(formData)
      const response = await axios.post("/api/auth/signup",
        await e(JSON.stringify(formData)),
        {
          headers: { "Content-Type": "text/plain" },
          withCredentials: true,
        }
      );

      // reset(); // Reset form fields after successful registration
      toast.success(JSON.parse(await d(response?.data.message)));
      form.reset();
      onOpenChange(false);

    } catch (err: any) {
      if (!err?.response) {
        toast.error("No Server Response");
      } else if (err?.response?.status === 409) {
        toast.error("Username is already in use!");
      } else {
        toast.error("Registration Failed");
      }
      // errRef.current?.focus();
    }
  };



  return (
    <Dialog
      open={open}
      onOpenChange={(state) => {
        form.reset();
        onOpenChange(state);
      }}
    >
      <DialogContent className="sm:max-w-lg">
        <DialogHeader className="text-left">
          <DialogTitle>{isEdit ? "Edit User" : "Add New User"}</DialogTitle>
          <DialogDescription>
            {isEdit ? "Update the user here. " : "Add new user here. "}
          </DialogDescription>
        </DialogHeader>
        <div className="-mr-4 h-[26.25rem] w-full overflow-y-auto py-1 pr-4">
          <Form {...form}>
            <form
              id="user-form"
              onSubmit={form.handleSubmit(saveUser)}
              className="space-y-4 p-0.5"
            >

              {/* Role dropdown */}

              <FormField
                control={form.control}
                name="role"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">Role</FormLabel>
                    <SelectDropdown
                      defaultValue={field.value}
                      onValueChange={(val) => {
                        field.onChange(val);   // ✅ call it
                        setSelectedRole(val);  // optional local state
                      }}
                      placeholder="Select a role"
                      className="col-span-4"
                      items={userTypes.map(({ label, value }) => ({
                        label,
                        value,
                      }))}
                    />
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />

              {/* District dropdown */}
              <FormField
                control={form.control}
                name="district"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      District
                    </FormLabel>
                    <Select onValueChange={(value) => {
                      field.onChange(value);      // ✅ Update form value
                      fetchTehsil(value);
                      setTehsils([]);
                      setVillage([]);
                    }} defaultValue={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select District" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {districts?.map((district, index) => (
                          <SelectItem key={index} value={district.distId.toString()}>{district.distNameE} / {district.distNameU}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />

              {/* tehsil dropdown */}
              <FormField
                control={form.control}
                name="tehsil"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Tehsil
                    </FormLabel>

                    <Select onValueChange={(value) => {
                      field.onChange(value);      // ✅ Update form value
                      fetchVillage(value);
                      setVillage([]);

                    }} defaultValue={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select Tehsil" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {tehsils?.map((tehsil, index) => (
                          <SelectItem key={index} value={tehsil.tehId.toString()}>{tehsil.tehNameE} / {tehsil.tehNameU}</SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />

              {/* Village dropdown when role is Patwari */}

              {selectedRole === "PATWARI" && (
                <FormField
                  control={form.control}
                  name="village"
                  render={({ field }) => (
                    <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                      <FormLabel className="col-span-2 text-right">Village</FormLabel>
                      <Select onValueChange={(value) => {
                        field.onChange(value);      // ✅ Update form value
                      }} defaultValue={field.value}>
                        <FormControl>
                          <SelectTrigger>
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
                      <FormMessage className="col-span-4 col-start-3" />
                    </FormItem>
                  )}
                />
              )}




              <FormField
                control={form.control}
                name="username"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      User Name
                    </FormLabel>
                    <FormControl>
                      <Input
                        placeholder="teh_tehsil"
                        className="col-span-4"
                        autoComplete="off"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />



              <FormField
                control={form.control}
                name="firstname"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      First Name
                    </FormLabel>
                    <FormControl>
                      <Input
                        placeholder="John"
                        className="col-span-4"
                        autoComplete="off"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />


              <FormField
                control={form.control}
                name="middlename"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Middle Name
                    </FormLabel>
                    <FormControl>
                      <Input
                        placeholder="teh_tehsil"
                        className="col-span-4"
                        autoComplete="off"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="lastname"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Last Name
                    </FormLabel>
                    <FormControl>
                      <Input
                        placeholder="Doe"
                        className="col-span-4"
                        autoComplete="off"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="email"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Email
                    </FormLabel>
                    <FormControl>
                      <Input
                        placeholder="john.doe@gmail.com"
                        className="col-span-4"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="mobile"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Mobile Number
                    </FormLabel>
                    <FormControl>
                      <Input
                        placeholder="9874563215"
                        className="col-span-4"
                        maxLength={10}
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />




              <FormField
                control={form.control}
                name="password"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Password
                    </FormLabel>
                    <FormControl>
                      <PasswordInput
                        placeholder="e.g., S3cur3P@ssw0rd"
                        className="col-span-4"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="confirmpassword"
                render={({ field }) => (
                  <FormItem className="grid grid-cols-6 items-center space-y-0 gap-x-4 gap-y-1">
                    <FormLabel className="col-span-2 text-right">
                      Confirm Password
                    </FormLabel>
                    <FormControl>
                      <PasswordInput
                        disabled={!isPasswordTouched}
                        placeholder="e.g., S3cur3P@ssw0rd"
                        className="col-span-4"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage className="col-span-4 col-start-3" />
                  </FormItem>
                )}
              />
            </form>
          </Form>
        </div>
        <DialogFooter>
          <Button type="submit" form="user-form">
            Add User
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
