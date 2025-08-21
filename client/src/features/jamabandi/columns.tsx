import { type ColumnDef } from "@tanstack/react-table";

import { MoreHorizontal } from "lucide-react";

import { Button } from "@/components/ui/button";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { DataTableColumnHeader } from "./data-table-column-header";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { useState } from "react";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "@/components/utils/crypto";
import JamabandiHistory from "./jamabandi-history";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";

export type Jamabandi = {
  id: string;
  khewat_no: string;
  old_khewat_no: string;
  taraf_patti_nm: string;
  owner_str: string;
  khata_no: string;
  kast_str: string;
  khasra_no: string;
  old_khasra_no: string | null;
  khet_name: string | null;
  area_kanal: number;
  area_marla: number;
  qism_zameen: string;
  soil_typ_id_list: string;
  irrigation_source: string | null;
  irr_typ_id_list: string | null;
  mutation_no_list: string;
  mutation_type_list: string;
  status: string;
  isSummary: boolean;
};

export const jamabandiColumns: ColumnDef<Jamabandi>[] = [
  // {
  //     accessorKey: "sno",
  //     header: ({ column }) => (
  //         <DataTableColumnHeader column={column} title="S.No." />
  //     ),
  //     cell: ({ row, table }) => {
  //         const pageIndex = table.getState().pagination.pageIndex; // current page
  //         const pageSize = table.getState().pagination.pageSize;
  //         return row.index + 1 + pageIndex * pageSize;
  //     },
  //     // enableSorting: false, // disable sorting for serial number
  //     // enableColumnFilter: false,
  // },

  {
    accessorKey: "id",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="ID" />
    ),
  },

  {
    header: "١٢", // Top-level group
    columns: [
      {
        header: "Remarks", // Second-level group
        columns: [
          {
            id: "remarks", // Actual data field
            cell: () => "",
          },
        ],
      },
    ],
  },

  {
    header: "١١",
    columns: [
      {
        header: "Reference Mutation Type",
        columns: [
          { accessorKey: "mutation_type_list", header: "Type" },
          { accessorKey: "mutation_no_list", header: "Number" },
        ],
      },
    ],
  },

  {
    header: "١٠", // Top-level group
    columns: [
      {
        header: "Demand & Assets", // Second-level group
        columns: [
          {
            id: "demand&Assets", // Actual data field
            cell: () => "",
          },
        ],
      },
    ],
  },

  {
    header: "٩", // Top-level group
    columns: [
      {
        header: "Rent Paid By Tenant", // Second-level group
        columns: [
          {
            id: "demand&rentPaidByTenant", // Actual data field
            cell: () => "",
          },
        ],
      },
    ],
  },

  {
    header: "٨",
    columns: [
      {
        header: "Area With Type",
        columns: [
          { accessorKey: "qism_zameen", header: "Qism Zameen" },
          // { accessorKey: "area_marla", header: "Marla" },
          {
            accessorKey: "area_marla",
            header: "Marla",
            cell: ({ row }) => {
              if (row.original.isSummary) {
                return (
                  <div className="font-bold text-blue-600">
                    {row.original.area_marla}
                  </div>
                );
              }
              return row.original.area_marla;
            },
          },
          {
            accessorKey: "area_kanal",
            header: "Kanal",
            cell: ({ row }) => {
              if (row.original.isSummary) {
                return (
                  <div className="font-bold text-blue-600">
                    {row.original.area_kanal}
                  </div>
                );
              }
              return row.original.area_kanal;
            },
          },
        ],
      },
    ],
  },

  {
    header: "٧",
    columns: [
      {
        header: "Khasra No. & Field Name",
        columns: [
          { accessorKey: "khasra_no", header: "New" },
          { accessorKey: "old_khasra_no", header: "Old" },
        ],
      },
    ],
  },

  {
    header: "٦", // Top-level group
    columns: [
      {
        header: "Irrigation Source", // Second-level group
        columns: [
          {
            accessorKey: "irrigation_source",
            header: "",
          },
        ],
      },
    ],
  },

  {
    header: "٥", // Top-level group
    columns: [
      {
        header: "Cultivator Name", // Second-level group
        columns: [
          {
            accessorKey: "kast_str",
            header: "",
          },
        ],
      },
    ],
  },

  {
    header: "٤", // Top-level group header
    columns: [
      {
        header: "Owners Name", // Second-level header
        columns: [
          {
            id: "owner_str_display",
            header: "", // Third-level (actual column header)
            cell: ({ row, table }) => {
              const allRows = table.getRowModel().rows;
              const currentIndex = row.index;
              const currentValue = row.original.owner_str;

              // count how many consecutive rows share the same owner_str
              let rowSpan = 1;
              for (let i = currentIndex + 1; i < allRows.length; i++) {
                if (allRows[i].original.owner_str === currentValue) {
                  rowSpan++;
                } else {
                  break;
                }
              }

              // skip rendering if previous row already has same owner_str
              if (
                currentIndex > 0 &&
                allRows[currentIndex - 1].original.owner_str === currentValue
              ) {
                return null; // don't render <td>
              }

              // render once with rowspan

              return (
                <div
                  className="px-2 py-1 text-left align-middle"
                  style={{ gridRow: `span ${rowSpan}` }}
                >
                  <div
                    className={
                      row.original.isSummary ? "font-bold text-blue-600" : ""
                    }
                  >
                    {currentValue || "Total Area"}
                  </div>
                </div>
              );
            },
          },
        ],
      },
    ],
  },

  {
    header: "٣", // Top-level group
    columns: [
      {
        header: "Name Of Patti With Name Numberdar", // Second-level group
        columns: [
          {
            accessorKey: "taraf_patti_nm",
            header: "",
          },
        ],
      },
    ],
  },

  {
    header: "٢", // Top-level group
    columns: [
      {
        header: "Khata No", // Second-level group
        columns: [
          {
            accessorKey: "khata_no",
            header: "",
          },
        ],
      },
    ],
  },

  {
    header: "١", // Top-level group header
    columns: [
      {
        header: "Khewat No", // Second-level header
        columns: [
          {
            id: "khewat_no_display",
            header: "", // Third-level (actual column header)
            cell: ({ row, table }) => {
              const allRows = table.getRowModel().rows;
              const currentIndex = row.index;
              const currentValue = row.original.khewat_no;

              // count how many consecutive rows share the same khewat_no
              let rowSpan = 1;
              for (let i = currentIndex + 1; i < allRows.length; i++) {
                if (allRows[i].original.khewat_no === currentValue) {
                  rowSpan++;
                } else {
                  break;
                }
              }

              // skip rendering if previous row already has same khewat_no
              if (
                currentIndex > 0 &&
                allRows[currentIndex - 1].original.khewat_no === currentValue
              ) {
                return null; // don't render <td>
              }

              // render once with rowspan
              return (
                <>
                  {currentValue && (
                    <span className="underline block">{currentValue}</span>
                  )}
                  {row.original.old_khewat_no && (
                    <span className="text-red-500 block">
                      {row.original.old_khewat_no}
                    </span>
                  )}
                </>
              );
            },
          },
        ],
      },
    ],
  },

  {
    header: " ", // Top-level group
    columns: [
      {
        header: "Action", // Second-level group
        columns: [
          {
            id: "actions",
            header: () => <div className="font-medium"></div>,
            cell: ({ row }) => {
              const record = row.original;
              const [open, setOpen] = useState(false); // dialog state
              const [formData, setFormData] = useState({
                ...record,
                remark: "",
                action: "",
              });

              const { auth } = useAuth() as { auth: AuthType };
              const roles = auth?.roles ?? [];
              const isTehsildar = roles.includes("ROLE_TEHSILDAR");

              const [historyId, setHistoryId] = useState<string | null>(null);

              // When opening, copy fresh data
              const handleOpen = (value: string) => {
                if (value === "Details") {
                  setFormData({
                    ...record,
                    remark: "",
                    action: "",
                  });
                  setOpen(true);
                  setIsEditable(false);
                  setIsButtonDisabled(false);
                  setHistoryId(null); // ensure history is not shown
                } else {
                  // console.log(record.id);
                  setHistoryId(record.id);
                }
              };

              const handleChange = (
                e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
              ) => {
                const { name, value } = e.target;
                setFormData((prev) => ({ ...prev, [name]: value }));

                // console.log(formData);
              };

              const [isEditable, setIsEditable] = useState(false);
              const [isButtonDisabled, setIsButtonDisabled] = useState(false);

              const handleEditClick = () => {
                setIsEditable(true);
                setIsButtonDisabled(true);
              };

              const [errors, setErrors] = useState<{ [key: string]: string }>(
                {}
              );

              const validateForm = () => {
                let newErrors: { [key: string]: string } = {};

                const kanalValue = Number(formData.area_kanal);
                const marlaValue = Number(formData.area_marla);

                if (!formData.khewat_no?.trim())
                  newErrors.khewat_no = "Khewat No is required";
                if (!formData.khasra_no?.trim())
                  newErrors.khasra_no = "Khasra No is required";
                if (!formData.khata_no?.trim())
                  newErrors.khata_no = "Khata No is required";
                if (
                  !formData.area_kanal ||
                  isNaN(kanalValue) ||
                  kanalValue < 0
                ) {
                  newErrors.area_kanal =
                    "Area (Kanal) must be a positive number";
                }

                if (
                  !formData.area_marla ||
                  isNaN(marlaValue) ||
                  marlaValue < 0
                ) {
                  newErrors.area_marla =
                    "Area (Marla) must be a positive number";
                }
                if (!formData.mutation_no_list?.trim())
                  newErrors.mutation_no_list = "Mutation No List is required";
                if (!formData.mutation_type_list?.trim())
                  newErrors.mutation_type_list =
                    "Mutation Type List is required";
                if (!formData.qism_zameen?.trim())
                  newErrors.qism_zameen = "Qism Zameen is required";
                if (!formData.owner_str?.trim())
                  newErrors.owner_str = "Owner is required";
                if (!formData.kast_str?.trim())
                  newErrors.kast_str = "Cultivator is required";
                if (!formData.remark?.trim())
                  newErrors.remark = "Remark is required";

                setErrors(newErrors);
                return Object.keys(newErrors).length === 0;
              };

              const updateJamabandi = async (updatedData: typeof formData) => {
                try {
                  const param = {
                    jamabandi: updatedData,
                  };

                  const response = await axiosPrivate.post(
                    "/api/v1/update-jamabandi",
                    await e(param)
                  );
                  if (response?.status === 200) {
                    const result = JSON.parse(await d(response.data));

                    // console.log(result);
                    alert(result?.message);
                    window.location.reload();
                  }
                } catch (error) {
                  console.error("Failed: ", error);
                }
              };

              const handleSave = (action: string) => {
                if (action == "Updated") {
                  if (!validateForm()) {
                    alert("Please fix the errors before saving.");
                    return;
                  }
                }

                setFormData((prev) => ({ ...prev, action: action }));
                updateJamabandi({ ...formData, action: action });
              };

              //console.log("status:", formData.status, "isTehsildar:", isTehsildar,"  khsra  ",formData.id);

              return (
                <>
                  {/* Actions Menu */}

                  {!row.original.isSummary && (
                    <DropdownMenu>
                      <DropdownMenuTrigger asChild>
                        <Button variant="ghost" className="h-8 w-8 p-0">
                          <span className="sr-only">Open menu</span>
                          <MoreHorizontal className="h-4 w-4" />
                        </Button>
                      </DropdownMenuTrigger>
                      <DropdownMenuContent align="end">
                        {/* <DropdownMenuLabel>Actions</DropdownMenuLabel> */}
                        {/* <Input name="khewat_no" value={formData.status}/> */}

                        {row.original.status !== "Approved" &&
                          row.original.status !== "Rejected" &&
                          isTehsildar && (
                            <DropdownMenuItem
                              onClick={() => handleOpen("Details")}
                            >
                              View Detail
                            </DropdownMenuItem>
                          )}

                        <DropdownMenuItem onClick={() => handleOpen("History")}>
                          History
                        </DropdownMenuItem>
                      </DropdownMenuContent>
                    </DropdownMenu>
                  )}
                  {/* Dialog box */}
                  <Dialog open={open} onOpenChange={setOpen}>
                    <DialogContent className="sm:max-w-[90vw]">
                      <DialogHeader>
                        <DialogTitle>Record Details</DialogTitle>
                        <DialogDescription>
                          Khasra ID: {record.id}
                        </DialogDescription>
                      </DialogHeader>

                      <form className="space-y-4">
                        <div className="grid grid-cols-2 gap-4">
                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Khewat No
                            </label>
                            <Input
                              name="khewat_no"
                              value={formData.khewat_no}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.khewat_no && (
                              <p className="text-red-500 text-xs">
                                {errors.khewat_no}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Khasra No
                            </label>
                            <Input
                              name="khasra_no"
                              value={formData.khasra_no}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.khasra_no && (
                              <p className="text-red-500 text-xs">
                                {errors.khasra_no}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Khata No
                            </label>
                            <Input
                              name="khata_no"
                              value={formData.khata_no}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.khata_no && (
                              <p className="text-red-500 text-xs">
                                {errors.khata_no}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Area (Kanal)
                            </label>
                            <Input
                              name="area_kanal"
                              value={formData.area_kanal}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.area_kanal && (
                              <p className="text-red-500 text-xs">
                                {errors.area_kanal}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Area (Marla)
                            </label>
                            <Input
                              name="area_marla"
                              value={formData.area_marla}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.area_marla && (
                              <p className="text-red-500 text-xs">
                                {errors.area_marla}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Mutation No List
                            </label>
                            <Input
                              name="mutation_no_list"
                              value={formData.mutation_no_list}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.mutation_no_list && (
                              <p className="text-red-500 text-xs">
                                {errors.mutation_no_list}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Mutation Type List
                            </label>
                            <Input
                              name="mutation_type_list"
                              value={formData.mutation_type_list}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.mutation_type_list && (
                              <p className="text-red-500 text-xs">
                                {errors.mutation_type_list}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Qism Zameen
                            </label>
                            <Input
                              name="qism_zameen"
                              value={formData.qism_zameen}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.qism_zameen && (
                              <p className="text-red-500 text-xs">
                                {errors.qism_zameen}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Owner
                            </label>
                            <Input
                              name="owner_str"
                              value={formData.owner_str}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.owner_str && (
                              <p className="text-red-500 text-xs">
                                {errors.owner_str}
                              </p>
                            )}
                          </div>

                          <div>
                            <label className="block text-sm font-medium text-gray-700 mb-1">
                              Cultivator
                            </label>
                            <Input
                              name="kast_str"
                              value={formData.kast_str}
                              onChange={handleChange}
                              disabled={!isEditable}
                            />
                            {errors.kast_str && (
                              <p className="text-red-500 text-xs">
                                {errors.kast_str}
                              </p>
                            )}
                          </div>
                        </div>

                        <Textarea
                          name="remark"
                          value={formData.remark || ""}
                          onChange={handleChange}
                          placeholder="Enter additional notes..."
                        />
                        {errors.remark && (
                          <p className="text-red-500 text-xs">
                            {errors.remark}
                          </p>
                        )}

                        <div className="flex justify-center gap-2 pt-4">
                          <Button
                            type="button"
                            variant="outline"
                            disabled={isButtonDisabled}
                            onClick={() => handleSave("Approved")}
                          >
                            Approve
                          </Button>
                          <Button
                            type="button"
                            variant="outline"
                            disabled={isButtonDisabled}
                            onClick={() => handleSave("Rejected")}
                          >
                            Reject
                          </Button>
                          {/* <Button type="button" onClick={handleEditClick}>Edit</Button> */}

                          {(formData.status == "" ||
                            formData.status == null) && (
                            <Button
                              type="button"
                              onClick={
                                isEditable
                                  ? () => handleSave("Updated")
                                  : handleEditClick
                              }
                            >
                              {isEditable ? "Save" : "Edit"}
                            </Button>
                          )}
                        </div>
                      </form>
                    </DialogContent>
                  </Dialog>

                  {/* {historyId && <JamabandiHistory khasraId={historyId} jamabandiColumns={jamabandiHistoryColumns} />} */}

                  <Dialog
                    open={!!historyId}
                    onOpenChange={() => setHistoryId(null)}
                  >
                    <DialogContent className="sm:max-w-[90vw] max-h-[90vh] flex flex-col">
                      <DialogHeader>
                        <DialogTitle>Record History</DialogTitle>
                        <DialogDescription>Jamabandi History</DialogDescription>
                      </DialogHeader>

                      <JamabandiHistory
                        khasraId={historyId!}
                        jamabandiColumns={jamabandiHistoryColumns}
                      />
                    </DialogContent>
                  </Dialog>
                </>
              );
            },
          },
        ],
      },
    ],
  },
];

const jamabandiHistoryColumns: ColumnDef<Jamabandi>[] = [
  {
    accessorKey: "sno",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="S.No." />
    ),
    cell: ({ row, table }) => {
      const pageIndex = table.getState().pagination.pageIndex; // current page
      const pageSize = table.getState().pagination.pageSize;
      return row.index + 1 + pageIndex * pageSize;
    },
    // enableSorting: false, // disable sorting for serial number
    // enableColumnFilter: false,
  },

  {
    accessorKey: "id",
    header: ({ column }) => (
      <DataTableColumnHeader column={column} title="ID" />
    ),
  },

  {
    accessorKey: "mutation_type_list",
    header: "Mutation Type",
  },

  {
    accessorKey: "mutation_no_list",
    header: "Mutation Number",
  },

  {
    accessorKey: "qism_zameen",
    header: "Qism Zameen",
  },

  {
    accessorKey: "area_marla",
    header: "Area(Marla)",
  },

  {
    accessorKey: "area_kanal",
    header: "Area(Kanal)",
  },

  {
    accessorKey: "khasra_no",
    header: "Khasra No",
  },
  {
    accessorKey: "kast_str",
    header: "Cultivator Name",
  },
  {
    accessorKey: "owner_str",
    header: "Owner Name",
  },
  {
    accessorKey: "khata_no",
    header: "Khata No.",
  },
  {
    accessorKey: "khewat_no",
    header: "Khewat No.",
  },

  {
    accessorKey: "name",
    header: "Updated By.",
  },
  {
    accessorKey: "updatedDate",
    header: "Updated On",
  },
  {
    accessorKey: "remark",
    header: "Remark",
  },

  {
    accessorKey: "status",
    header: "Status",
  },
];
