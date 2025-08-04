import DocumentTitle from '../DocumentTitle'

import { useEffect, useRef, useState } from "react";
import { useFieldArray, useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import {
    Form,
    FormField,
    FormControl,
    FormDescription,
    FormItem,
    FormLabel,
    FormMessage,
} from "@/components/ui/form";

import {
    Select,
    SelectContent,
    SelectGroup,
    SelectItem,
    SelectTrigger,
    SelectValue,
} from "@/components/ui/select"

import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Checkbox } from "@/components/ui/checkbox";
import { Button } from "@/components/ui/button";
import { Label } from '../ui/label';
import useAuth from '@/hooks/useAuth';
import type { AuthType } from '@/context/AuthProvider';
import { toast } from 'sonner';
import { axiosPrivate } from '@/axios/axios';
import { d, e } from '../utils/crypto';
import { X } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const imageFileTypes = ["image/jpeg", "image/jpg", "image/png"];

const educationLevels = [
    "10th",
    "12th",
    "Graduation",
    "Post Graduation",
    "M.Phil",
    "NET",
    "Ph.D.",
    "Other",
] as const;

const educationEntrySchema = z.object({
    level: z.enum(educationLevels),
    examination: z.string().min(1, "Examination name is required"),
    board: z.string().min(1, "Board/University is required"),
    yearOfPassing: z.coerce.number().min(1900).max(new Date().getFullYear()),
    subjects: z.string().min(1),
    percentage: z.coerce.number().min(33).max(100),
    grade: z.string().min(1),
    documentPath: z
        .custom<File>((file) => file instanceof File && file.size > 0, {
            message: "Document is required",
        })
        .refine((file) => file.type === "application/pdf", {
            message: "Only PDF allowed",
        }),
});

const formSchema = z.object({
    candidateType: z.enum(["fresh", "employed"]),
    name: z.string().min(1),
    photo: z
        .custom<File>((file) => file instanceof File && file.size > 0, {
            message: "Photo is required",
        })
        .refine((file) => imageFileTypes.includes(file.type), {
            message: "Only JPG, JPEG, or PNG files are allowed",
        })
        .refine((file) => file.size <= 100 * 1024, {
            message: "Photo must be less than or equal to 100KB",
        }),

    signature: z
        .instanceof(File)
        .refine((file) => file.size > 0, {
            message: "Signature is required",
        })
        .refine((file) => imageFileTypes.includes(file.type), {
            message: "Only JPG, JPEG, or PNG files are allowed",
        })
        .refine((file) => file.size <= 100 * 1024, {
            message: "Signature must be less than or equal to 100KB",
        }),
    dob: z
        .string()
        .refine((value) => {
            const dob = new Date(value);
            const today = new Date();

            // Move 18 years back from today
            const ageLimit = new Date(
                today.getFullYear() - 18,
                today.getMonth(),
                today.getDate()
            );

            return dob <= ageLimit;
        }, {
            message: "You must be at least 18 years old",
        }),
    parentName: z.string(),
    marksheet: z
        .instanceof(File)
        .refine((file) => file.size > 0, {
            message: "Marksheet file is required",
        }).refine((file) => file.type === "application/pdf", {
            message: "Only PDF files are allowed",
        })
        .refine((file) => file.size <= 2 * 1024 * 1024, {
            message: "File size must be less than or equal to 2MB",
        }),
    address: z.string().min(1),
    state: z.string(),
    district: z.string(),
    city: z.string(),
    pincode: z.string().min(6).max(6),
    sameAsCurrent: z.boolean(),
    permanentAddress: z.string(),
    permanentState: z.string(),
    permanentDistrict: z.string(),
    permanentCity: z.string(),
    permanentPincode: z.string(),
    mobile: z
        .string()
        .length(10, { message: "Mobile number must be exactly 10 digits" })
        .regex(/^[0-9]{10}$/, { message: "Mobile number must contain only digits" }),

    altMobile: z
        .string()
        .length(10, { message: "Alternate mobile must be exactly 10 digits" })
        .regex(/^[0-9]{10}$/, { message: "Alternate mobile must contain only digits" }),
    email: z.string().email(),
    category: z.enum(["general", "sc", "st", "obc"]),
    ews: z.boolean().optional(),
    ph: z.boolean().optional(),
    experience: z.string().optional(),
    experienceDoc: z.instanceof(File).optional(),
    declaration: z.union([z.literal(true), z.literal(false)]),

    departmentNoc: z.any().optional(),
    strengthOrder: z.any().optional(),

    education: z
        .array(educationEntrySchema)
        .refine(
            (entries) =>
                ["10th", "12th", "Graduation"].every((required) =>
                    entries.some((entry) => entry.level === required)
                ),
            {
                message: "10th, 12th, and Graduation details are mandatory",
                path: ["education"],
            }
        ),
}).superRefine((data, ctx) => {
    if (data.candidateType === "employed") {
        if (!data.departmentNoc) {
            ctx.addIssue({
                path: ["departmentNoc"],
                code: z.ZodIssueCode.custom,
                message: "Department NOC is required",
            });
        }
        if (!data.strengthOrder) {
            ctx.addIssue({
                path: ["strengthOrder"],
                code: z.ZodIssueCode.custom,
                message: "Strength Order is required",
            });
        }
    }
});

type ApplicationFormData = z.infer<typeof formSchema>;

const ApplyForm = () => {

    const { auth } = useAuth() as { auth: AuthType };

    const navigate = useNavigate();

    const [states, setStates] = useState<string[]>([]);
    const [districts, setDistricts] = useState<string[]>([]);
    const [cities, setCities] = useState<string[]>([]);

    const [permanentDistricts, setPermanentDistricts] = useState<string[]>([]);
    const [permanentCities, setPermanentCities] = useState<string[]>([]);

    const form = useForm<ApplicationFormData>({
        resolver: zodResolver(formSchema),
        defaultValues: {
            candidateType: "fresh",
            name: auth?.name,
            email: auth?.email,
            mobile: auth?.mobile,
            sameAsCurrent: false,
            category: "general",
            ews: false,
            ph: false,
            state: "",
            district: "",
            city: "",
            permanentState: "",
            permanentDistrict: "",
            permanentCity: "",
            declaration: false,

        },
    });

    const { fields, append, remove } = useFieldArray({
        control: form.control,
        name: "education",
    });

    const candidateType = form.watch("candidateType");

    const watchSameAsCurrent = useWatch({
        control: form.control,
        name: "sameAsCurrent",
    });

    const selectedState = useWatch({ control: form.control, name: "state" });
    const selectedPermanentState = useWatch({ control: form.control, name: "permanentState" });

    async function fetchDistricts(state: string, addressType: string) {
        try {
            const params = await e(JSON.stringify({ state }));

            const result = await axiosPrivate.post(`/api/user/get-districts`, params);
            const response = JSON.parse(await d(result.data))
            addressType === "correspondence" ? setDistricts(response) : setPermanentDistricts(response);
        } catch (err) {
            toast.error("Something went wrong");
        }
    }
    async function fetchCities(state: string, district: string, addressType: string) {
        try {
            const params = await e(JSON.stringify({ state, district }));

            const result = await axiosPrivate.post(`/api/user/get-cities`, params);
            const response = JSON.parse(await d(result.data))
            addressType === "correspondence" ? setCities(response) : setPermanentCities(response);
        } catch (err) {
            toast.error("Something went wrong");
        }
    }

    useEffect(() => {
        const checkApplication = async () => {
            const response = await axiosPrivate.post("/api/user/post-applied");
            const result = JSON.parse(await d(response?.data));
            if (result?.status) {
                navigate("/")
            }
        };

        checkApplication();
    }, []);

    useEffect(() => {
        if (watchSameAsCurrent) {
            const subscription = form.watch((values, { name }) => {
                if (["address", "state", "district", "city", "pincode"].includes(name ?? "")) {
                    form.setValue("permanentAddress", values.address ?? "");
                    form.setValue("permanentState", values.state ?? "");
                    form.setValue("permanentDistrict", values.district ?? "");
                    form.setValue("permanentCity", values.city ?? "");
                    form.setValue("permanentPincode", values.pincode ?? "");
                }
            });

            return () => subscription.unsubscribe();
        } else {
            form.setValue("permanentAddress", "");
            form.resetField("permanentState");
            form.resetField("permanentDistrict");
            form.resetField("permanentCity");
            form.setValue("permanentPincode", "");

            setPermanentDistricts([]);
            setPermanentCities([]);
        }
    }, [watchSameAsCurrent]);

    // When permanentState is updated from sameAsCurrent copy, fetch its districts
    useEffect(() => {
        const permanentState = form.getValues("permanentState");

        if (!watchSameAsCurrent || !permanentState) return;

        const loadAndSet = async () => {
            await fetchDistricts(permanentState, "permanent");
        };

        loadAndSet();
    }, [form.watch("permanentState")]);

    const district = form.getValues("district");

    useEffect(() => {
        if (
            watchSameAsCurrent &&
            district &&
            permanentDistricts.includes(district)
        ) {
            form.setValue("permanentDistrict", district);
        }
    }, [permanentDistricts, watchSameAsCurrent]);


    // When permanentDistrict is updated from sameAsCurrent copy, fetch its cities
    useEffect(() => {
        const permanentState = form.getValues("permanentState");
        const permanentDistrict = form.getValues("permanentDistrict");

        if (!watchSameAsCurrent || !permanentState || !permanentDistrict) return;

        const loadAndSet = async () => {
            await fetchCities(permanentState, permanentDistrict, "permanent");
        };

        loadAndSet();
    }, [form.watch("permanentDistrict")]);


    const city = form.getValues("city");

    useEffect(() => {
        if (
            watchSameAsCurrent &&
            city &&
            permanentCities.includes(city)
        ) {
            form.setValue("permanentCity", city);
        }
    }, [permanentCities, watchSameAsCurrent]);

    useEffect(() => {
        form.resetField("district");
        form.resetField("city");

        setDistricts([]), setCities([])
    }, [selectedState]);

    useEffect(() => {
        form.resetField("permanentDistrict");
        form.resetField("permanentCity");

        setPermanentDistricts([]), setPermanentCities([])
    }, [selectedPermanentState]);

    useEffect(() => {
        if (watchSameAsCurrent) {
            const current = form.getValues();
            form.setValue("permanentAddress", current.address);
            form.setValue("permanentState", current.state);
            form.setValue("permanentDistrict", current.district);
            form.setValue("permanentCity", current.city);
            form.setValue("permanentPincode", current.pincode);
        }
    }, [watchSameAsCurrent]);

    useEffect(() => {
        async function fetchState() {
            try {
                const result = await axiosPrivate.get("/api/user/get-states");
                const response = JSON.parse(await d(result.data));
                setStates(response);
            } catch (error) {
                toast.error("Error fetching state");
            }
        }
        fetchState();
    }, [])

    const initialized = useRef(false);

    useEffect(() => {

        if (initialized.current) return;
        initialized.current = true;

        if (fields.length === 0) {
            append({ level: "10th", examination: "", board: "", yearOfPassing: new Date().getFullYear(), subjects: "", percentage: 0, grade: "", documentPath: new File([], "") });
            append({ level: "12th", examination: "", board: "", yearOfPassing: new Date().getFullYear(), subjects: "", percentage: 0, grade: "", documentPath: new File([], "") });
            append({ level: "Graduation", examination: "", board: "", yearOfPassing: new Date().getFullYear(), subjects: "", percentage: 0, grade: "", documentPath: new File([], "") });
        }
    }, []);


    const onSubmit = async (data: ApplicationFormData) => {

        const formData = new FormData();

        const encryptedData = await e(JSON.stringify({
            ...data,
            photo: undefined,
            signature: undefined,
            marksheet: undefined,
            experienceDoc: undefined,
            departmentNoc: undefined,
            strengthOrder: undefined,
            education: data.education.map((entry) => ({
                ...entry,
                documentPath: undefined
            }))
        }));

        formData.append("data", encryptedData); // this will be decrypted on backend

        // Files
        formData.append("photo", data.photo);
        formData.append("signature", data.signature);
        formData.append("marksheet", data.marksheet);
        if (data.departmentNoc) formData.append("departmentNoc", data.departmentNoc);
        if (data.strengthOrder) formData.append("strengthOrder", data.strengthOrder);
        if (data.experienceDoc) formData.append("experienceDoc", data.experienceDoc);

        // Education documents
        data.education.forEach((entry, index) => {
            if (entry.documentPath)
                formData.append(`educationDocument_${index}`, entry.documentPath);
        });

        try {
            await axiosPrivate.post("/api/user/apply-form", formData, {
                headers: {
                    "Content-Type": "multipart/form-data"
                }
            });

            // if successful, redirect to home page
            toast.success("Application submitted successfully");
            navigate("/");
        } catch (error) {
            toast.error("Error submitting application");
        }
    };

    return (
        <>
            <DocumentTitle title='Apply' />
            <div className="max-w-6xl mx-auto my-5 p-6 bg-white shadow-md rounded-md">
                <h2 className="text-2xl font-bold mb-4 text-gray-800">Post-Graduate Diploma in Archaeology - Session 2026</h2>
                <Form {...form}>
                    <form onSubmit={form.handleSubmit(onSubmit, (errors) => {
                        const firstErrorField = Object.keys(errors)[0];
                        const element = document.querySelector(`[name="${firstErrorField}"]`);
                        if (element) element.scrollIntoView({ behavior: "smooth" });
                    })} className="space-y-6">
                        <FormField
                            control={form.control}
                            name="candidateType"
                            render={({ field }) => (
                                <FormControl>
                                    <RadioGroup
                                        onValueChange={field.onChange}
                                        value={field.value}
                                        className="flex gap-4 accent-blue-500"
                                    >
                                        <div className="flex items-center space-x-2">
                                            <input
                                                type="radio"
                                                value="fresh"
                                                id="fresh"
                                                checked={field.value === "fresh"}
                                                onChange={() => field.onChange("fresh")}
                                            />
                                            <label htmlFor='fresh'>Fresh Candidate</label>
                                        </div>
                                        <div className="flex items-center space-x-2">
                                            <input
                                                type="radio"
                                                value="employed"
                                                id="employed"
                                                checked={field.value === "employed"}
                                                onChange={() => field.onChange("employed")}
                                            />
                                            <label htmlFor='employed'>Candidate under Employment</label>
                                        </div>
                                    </RadioGroup>
                                </FormControl>
                            )}
                        />

                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">

                            <FormField control={form.control} name="name" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Name</FormLabel>
                                    <FormControl>
                                        <Input {...field} placeholder="Name of Candidate" disabled />
                                    </FormControl>
                                    <FormMessage />
                                </FormItem>

                            )} />

                            <FormField control={form.control} name="email" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Email</FormLabel>
                                    <FormControl>
                                        <Input placeholder="Email ID" type="email" {...field} disabled />
                                    </FormControl>
                                    <FormMessage />
                                </FormItem>

                            )} />
                            <FormField control={form.control} name="mobile" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Mobile</FormLabel>
                                    <FormControl>
                                        <Input placeholder="Mobile Number" {...field} disabled />
                                    </FormControl>
                                    <FormMessage />
                                </FormItem>
                            )} />

                            <FormField control={form.control} name="altMobile" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Alternate Mobile</FormLabel>
                                    <FormControl>
                                        <Input placeholder="Alternate Mobile Number" {...field} />
                                    </FormControl>
                                    <FormMessage />
                                </FormItem>
                            )} />

                            <FormField control={form.control} name="dob" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Date of Birth</FormLabel>
                                    <FormControl>
                                        <Input type="date" {...field} />
                                    </FormControl>
                                    <FormMessage />
                                </FormItem>
                            )} />

                            <FormField control={form.control} name="parentName" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Father's / Mother's Name</FormLabel>
                                    <FormControl>
                                        <Input placeholder="Father's / Mother's Name" {...field} />
                                    </FormControl>
                                    <FormMessage />
                                </FormItem>
                            )} />

                            <FormField control={form.control} name="photo" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Upload Photo</FormLabel>
                                    <FormControl>
                                        <Input type="file" onChange={(e) => field.onChange(e.target.files?.[0] ?? null)}
                                            accept='image/png, image/jpeg, image/jpg'
                                        />
                                    </FormControl>
                                    <FormDescription className='text-gray-600 text-xs'>Size of uploaded document should not be more than 100KB.</FormDescription>
                                    <FormMessage />
                                </FormItem>
                            )} />

                            <FormField control={form.control} name="signature" render={({ field }) => (
                                <FormItem>
                                    <FormLabel>Upload Signature</FormLabel>
                                    <FormControl>
                                        <Input type="file" onChange={(e) => field.onChange(e.target.files?.[0] ?? null)}
                                            accept='image/png, image/jpeg, image/jpg'
                                        />
                                    </FormControl>
                                    <FormDescription className='text-gray-600 text-xs'>Size of uploaded document should not be more than 100KB.</FormDescription>
                                    <FormMessage />
                                </FormItem>
                            )} />

                        </div>

                        <FormField control={form.control} name="marksheet" render={({ field }) => (
                            <FormItem>
                                <FormLabel>Marksheet</FormLabel>
                                <FormControl>
                                    <Input type="file" accept=".pdf" onChange={(e) => {
                                        const file = e.target.files?.[0] ?? null;
                                        field.onChange(file);
                                        form.trigger("marksheet");

                                    }}
                                    />
                                </FormControl>
                                <FormDescription className='text-gray-600 text-xs'>Size of uploaded document should not be more than 2MB.</FormDescription>
                                <FormMessage />
                            </FormItem>
                        )} />
                        <section>
                            <h2 className="text-xl font-semibold mb-4">Correspondence Address</h2>

                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">

                                <FormField control={form.control} name="address" render={({ field }) => (
                                    <FormItem className="sm:col-span-2">
                                        <FormLabel>Address</FormLabel>
                                        <FormControl>
                                            <Textarea placeholder="Enter your present address" {...field} />
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="state" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>State</FormLabel>
                                        <FormControl>
                                            <Select
                                                value={field.value ?? ""}
                                                onValueChange={(value) => {
                                                    field.onChange(value); // Update form state
                                                    fetchDistricts(value, "correspondence"); // Fetch districts based on selected state
                                                }}>
                                                <SelectTrigger className="w-full">
                                                    <SelectValue placeholder="Select your state" />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    <SelectGroup>
                                                        {states?.map((state) => (
                                                            <SelectItem key={state} value={state}>
                                                                {state}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectGroup>
                                                </SelectContent>
                                            </Select>
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="district" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>District</FormLabel>
                                        <FormControl>
                                            <Select
                                                value={field.value ?? ""}
                                                onValueChange={(value) => {
                                                    field.onChange(value); // Update form state
                                                    fetchCities(selectedState, value, "correspondence"); // Fetch districts based on selected state
                                                }}>
                                                <SelectTrigger className="w-full">
                                                    <SelectValue placeholder="Select your district" />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    <SelectGroup>
                                                        {districts?.map((district) => (
                                                            <SelectItem key={district} value={district}>
                                                                {district}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectGroup>
                                                </SelectContent>
                                            </Select>
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="city" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>City</FormLabel>
                                        <FormControl>
                                            <Select value={field.value ?? ""}
                                                onValueChange={(value) => {
                                                    field.onChange(value); // Update form state
                                                }}>
                                                <SelectTrigger className="w-full">
                                                    <SelectValue placeholder="Select your city" />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    <SelectGroup>
                                                        {cities?.map((city) => (
                                                            <SelectItem key={city} value={city}>
                                                                {city}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectGroup>
                                                </SelectContent>
                                            </Select>
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="pincode" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>Pincode</FormLabel>
                                        <FormControl>
                                            <Input placeholder="Pincode" {...field} />
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />
                            </div>
                        </section>


                        <FormField
                            control={form.control}
                            name="sameAsCurrent"
                            render={({ field }) => (
                                <div className="flex items-center space-x-2">
                                    <Checkbox
                                        checked={field.value}
                                        onCheckedChange={field.onChange}
                                        id="sameAsCurrent"
                                        className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500'
                                    />
                                    <label htmlFor="sameAsCurrent" className="text-sm">
                                        Permanent Address same as Present Address
                                    </label>
                                </div>
                            )}
                        />
                        <section>
                            <h2 className="text-xl font-semibold mb-4">Permanent Address</h2>

                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                                <FormField control={form.control} name="permanentAddress" render={({ field }) => (
                                    <FormItem className="sm:col-span-2">
                                        <FormLabel>Address</FormLabel>
                                        <FormControl>
                                            <Textarea placeholder="Enter your permanent address" {...field} />
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="permanentState" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>State</FormLabel>
                                        <FormControl>
                                            <Select
                                                value={field.value ?? ""}
                                                onValueChange={(value) => {
                                                    field.onChange(value);
                                                    fetchDistricts(value, "permanent");
                                                }}>
                                                <SelectTrigger className="w-full">
                                                    <SelectValue placeholder="Select your state" />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    <SelectGroup>
                                                        {states?.map((state) => (
                                                            <SelectItem key={state} value={state}>
                                                                {state}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectGroup>
                                                </SelectContent>
                                            </Select>
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="permanentDistrict" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>District</FormLabel>
                                        <FormControl>
                                            <Select
                                                value={field.value ?? ""}
                                                onValueChange={(value) => {
                                                    field.onChange(value); // Update form state
                                                    fetchCities(selectedPermanentState, value, "permanent"); // Fetch districts based on selected state
                                                }}>
                                                <SelectTrigger className="w-full">
                                                    <SelectValue placeholder="Select your district" />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    <SelectGroup>
                                                        {permanentDistricts?.map((district) => (
                                                            <SelectItem key={district} value={district}>
                                                                {district}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectGroup>
                                                </SelectContent>
                                            </Select>
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="permanentCity" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>City</FormLabel>
                                        <FormControl>
                                            <Select value={field.value ?? ""}
                                                onValueChange={(value) => {
                                                    field.onChange(value); // Update form state
                                                }}>
                                                <SelectTrigger className="w-full">
                                                    <SelectValue placeholder="Select your city" />
                                                </SelectTrigger>
                                                <SelectContent>
                                                    <SelectGroup>
                                                        {permanentCities?.map((city) => (
                                                            <SelectItem key={city} value={city}>
                                                                {city}
                                                            </SelectItem>
                                                        ))}
                                                    </SelectGroup>
                                                </SelectContent>
                                            </Select>
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="permanentPincode" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>Pincode</FormLabel>
                                        <FormControl>
                                            <Input placeholder="Permanent Pincode" {...field} />
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />
                            </div>
                        </section>

                        <div className=''>
                            <FormField control={form.control} name="category" render={({ field }) => (
                                <RadioGroup
                                    onValueChange={field.onChange}
                                    value={field.value}>
                                    <div className='flex items-center space-x-4'>
                                        <div className="flex items-center space-x-2">
                                            <RadioGroupItem value="general" id="general"
                                                className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500 text-blue-500' />
                                            <Label htmlFor="general">General</Label>

                                        </div>
                                        <div className="flex items-center space-x-2">
                                            <RadioGroupItem value="sc" id="sc"
                                                className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500 text-blue-500' />
                                            <Label htmlFor="sc">SC</Label>
                                        </div>
                                        <div className="flex items-center space-x-2">
                                            <RadioGroupItem value="st" id="st"
                                                className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500 text-blue-500' />
                                            <Label htmlFor="st">ST</Label>
                                        </div>
                                        <div className="flex items-center space-x-2">
                                            <RadioGroupItem value="obc" id="obc"
                                                className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500 text-blue-500' />
                                            <Label htmlFor="obc">OBC</Label>
                                        </div>
                                    </div>
                                </RadioGroup>
                            )} />
                        </div>

                        <div className='flex items-center space-x-4'>
                            <FormField
                                control={form.control}
                                name="ews"
                                render={({ field }) => (
                                    <div className="flex items-center space-x-2">
                                        <Checkbox
                                            checked={field.value}
                                            onCheckedChange={field.onChange}
                                            id="ews"
                                            className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500'
                                        />
                                        <label htmlFor="ews" className="text-sm">
                                            EWS
                                        </label>
                                    </div>
                                )} />

                            <FormField control={form.control} name="ph" render={({ field }) => (
                                <div className="flex items-center space-x-2">
                                    <Checkbox
                                        checked={field.value}
                                        onCheckedChange={field.onChange}
                                        id="ph"
                                        className='data-[state=checked]:bg-blue-500 data-[state=checked]:border-blue-500'
                                    />
                                    <label htmlFor="ph" className="text-sm">
                                        PH / OH
                                    </label>
                                </div>
                            )} />
                        </div>
                        {/* for candidate under employment need to take two additional fields "department NOC" and "strength order" */}
                        {candidateType === "employed" && (
                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                                <FormField control={form.control} name="departmentNoc" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>Department NOC</FormLabel>
                                        <FormControl>
                                            <Input type="file" onChange={(e) => field.onChange(e.target.files?.[0])} />
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />

                                <FormField control={form.control} name="strengthOrder" render={({ field }) => (
                                    <FormItem>
                                        <FormLabel>Strength Order</FormLabel>
                                        <FormControl>
                                            <Input type="file" onChange={(e) => field.onChange(e.target.files?.[0])} />
                                        </FormControl>
                                        <FormMessage />
                                    </FormItem>
                                )} />
                            </div>
                        )}

                        {/* Academic Qualification */}
                        <section className="space-y-4">
                            <h2 className="text-xl font-semibold">Educational Qualifications</h2>

                            <table className="w-full border border-gray-300 text-sm">
                                <thead>
                                    <tr className="bg-gray-100 text-left">
                                        <th className="p-2">Level</th>
                                        <th className="p-2">Examination</th>
                                        <th className="p-2">Board</th>
                                        <th className="p-2">Year</th>
                                        <th className="p-2">Subjects</th>
                                        <th className="p-2">%</th>
                                        <th className="p-2">Grade</th>
                                        <th className="p-2">Document</th>
                                        <th className="p-2">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {fields.map((field, index) => (
                                        <tr key={field.id}>
                                            <td className="p-2">
                                                <select {...form.register(`education.${index}.level`)} className="border p-1 w-full">
                                                    {educationLevels.map((lvl) => (
                                                        <option key={lvl} value={lvl}>
                                                            {lvl}
                                                        </option>
                                                    ))}
                                                </select>
                                            </td>
                                            <td className="p-2">
                                                <Input {...form.register(`education.${index}.examination`)} />
                                                {form.formState.errors.education?.[index]?.examination && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.examination?.message}
                                                    </p>
                                                )}

                                            </td>
                                            <td className="p-2">
                                                <Input {...form.register(`education.${index}.board`)} />
                                                {form.formState.errors.education?.[index]?.board && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.board?.message}
                                                    </p>
                                                )}</td>
                                            <td className="p-2">
                                                <Input type="number" {...form.register(`education.${index}.yearOfPassing`)} />
                                                {form.formState.errors.education?.[index]?.yearOfPassing && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.yearOfPassing?.message}
                                                    </p>
                                                )}</td>
                                            <td className="p-2">
                                                <Input {...form.register(`education.${index}.subjects`)} />
                                                {form.formState.errors.education?.[index]?.subjects && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.subjects?.message}
                                                    </p>
                                                )}</td>
                                            <td className="p-2">
                                                <Input type="number" {...form.register(`education.${index}.percentage`)} />
                                                {form.formState.errors.education?.[index]?.percentage && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.percentage?.message}
                                                    </p>
                                                )}</td>
                                            <td className="p-2">
                                                <Input {...form.register(`education.${index}.grade`)} />
                                                {form.formState.errors.education?.[index]?.grade && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.grade?.message}
                                                    </p>
                                                )}</td>
                                            <td className="p-2">
                                                <Input
                                                    type="file"
                                                    accept="application/pdf"
                                                    onChange={(e) => {
                                                        const file = e.target.files?.[0] ?? null;
                                                        if (file) {
                                                            form.setValue(`education.${index}.documentPath`, file);
                                                            form.trigger(`education.${index}.documentPath`);
                                                        }
                                                    }}
                                                />
                                                {form.formState.errors.education?.[index]?.documentPath && (
                                                    <p className="text-red-500 text-xs mt-1">
                                                        {form.formState.errors.education[index]?.documentPath?.message}
                                                    </p>
                                                )}
                                            </td>
                                            <td className="p-2">
                                                <Button type="button" className='bg-red-500 hover:bg-red-600' onClick={() => remove(index)}>
                                                    <X className="h-4 w-4 text-white" />
                                                </Button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>

                            <Button
                                type="button"
                                variant="secondary"
                                onClick={() => append({
                                    level: "Other",
                                    examination: "",
                                    board: "",
                                    yearOfPassing: new Date().getFullYear(),
                                    subjects: "",
                                    percentage: 0,
                                    grade: "",
                                    documentPath: new File([], ""),
                                })}
                            >
                                Add More
                            </Button>

                            {/* {form.errors.education && (
                                <p className="text-red-500 text-sm">{form.errors.education.message as string}</p>
                            )} */}
                        </section>


                        <FormField control={form.control} name="experience" render={({ field }) => (
                            <FormItem>
                                <FormLabel>Research and/or Field Experience (optional)</FormLabel>
                                <FormControl>
                                    <Textarea placeholder="Enter your research" {...field} />
                                </FormControl>
                                <FormMessage />
                            </FormItem>
                        )} />

                        <FormField control={form.control} name="experienceDoc" render={({ field }) => (
                            <FormItem>
                                <FormLabel>Research and/or Field Experience if any</FormLabel>
                                <FormControl>
                                    <Input type="file" onChange={(e) => field.onChange(e.target.files?.[0] ?? null)}
                                    />
                                </FormControl>
                                <FormDescription className='text-gray-600 text-xs'>Size of uploaded document should not be more than 2MB.</FormDescription>
                                <FormMessage />
                            </FormItem>
                        )} />

                        <section>
                            <h2 className="text-xl font-semibold mb-4">Declaration</h2>

                            <FormField control={form.control} name="declaration" render={({ field }) => (
                                <div className="flex items-center space-x-2">
                                    <Checkbox
                                        checked={field.value}
                                        onCheckedChange={field.onChange}
                                        id="declaration"
                                    />
                                    <label htmlFor="declaration" className="text-sm">
                                        I do hereby declare that the particulars furnished by me above are correct to the best of my knowledge. I also undertake to abide by the rules and regulations of the institute.
                                    </label>
                                </div>
                            )} />
                        </section>

                        <Button type="submit" disabled={form.formState.isSubmitting}>Submit Application</Button>
                    </form>
                </Form>
            </div>
        </>
    )
}

export default ApplyForm