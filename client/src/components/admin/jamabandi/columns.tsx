
import { type ColumnDef } from "@tanstack/react-table"

import { MoreHorizontal } from "lucide-react"



import { Button } from "@/components/ui/button"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { DataTableColumnHeader } from "./data-table-column-header"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { useState } from "react"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { axiosPrivate } from "@/axios/axios"
import { d, e } from "@/components/utils/crypto"

export type Jamabandi = {
  id: string
  khewat_no: string
  old_khewat_no: string
  taraf_patti_nm: string
  owner_str: string
  khata_no: string
  kast_str: string
  khasra_no: string
  old_khasra_no: string | null
  khet_name: string | null
  area_kanal: number
  area_marla: number
  qism_zameen: string
  soil_typ_id_list: string
  irrigation_source: string | null
  irr_typ_id_list: string | null
  mutation_no_list: string
  mutation_type_list: string
}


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

  //   {
  //     id: "remarks",
  //     header: ({ column }) => (
  //         <DataTableColumnHeader column={column} title="Remarks" />
  //     ),
  //     cell: () => {
  //         return "";
  //     },
  // },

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
          { accessorKey: "area_marla", header: "Marla" },
          { accessorKey: "area_kanal", header: "Kanal" },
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
            accessorKey: "irrigation_source", header: "",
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
            accessorKey: "kast_str", header: "",

          },
        ],
      },
    ],
  },



  {
    header: "٤", // Top-level group
    columns: [
      {
        header: "Owners Name", // Second-level group
        columns: [
          {
            accessorKey: "owner_str", header: "",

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
            accessorKey: "taraf_patti_nm", header: "",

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
            accessorKey: "khata_no", header: "",

          },
        ],
      },
    ],
  },



  {
    header: "١", // Top-level group
    columns: [
      {
        header: "Khewat No", // Second-level group
        columns: [
          {
            accessorKey: "khewat_no", header: "",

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
              const record = row.original
              const [open, setOpen] = useState(false) // dialog state
              const [formData, setFormData] = useState({
                ...record,
                remark: "",
                status:""
              });


              // When opening, copy fresh data
              const handleOpen = () => {
                setFormData({
                  ...record,
                  remark: "",
                  status:""
                });
                setOpen(true);
                setIsEditable(false);
                setIsButtonDisabled(false)

              };

              const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
                const { name, value } = e.target;
                setFormData(prev => ({ ...prev, [name]: value }));

                // console.log(formData);
              };

              const [isEditable, setIsEditable] = useState(false);
              const [isButtonDisabled, setIsButtonDisabled] = useState(false);

              const handleEditClick = () => {
                setIsEditable(true);
                setIsButtonDisabled(true)
              }


              const updateJamabandi = async (updatedData: typeof formData) => {
                  try {

                       const param = {
                        jamabandi: updatedData
                         }

                    const response = await axiosPrivate.post("/api/v1/update-jamabandi", await e(param));
                    if (response?.status === 200) {
              
                      const result = JSON.parse(await d(response.data))
                     
                     // console.log(result);
                      alert(result?.message)
                     // window.location.reload();
                    }
                  } catch (error) {
                    console.error("Failed: ", error);
                  }
                };
              

                const handleSave = (action: string) => {
                  setFormData(prev => ({
                    ...prev,
                    status: action 
                  }));
                
                //  console.log("Action:", action);
                //  console.log("Saving data:", { ...formData, status: action });
                
                  updateJamabandi({ ...formData, status: action });
                };
                


              return (
                <>
                  {/* Actions Menu */}
                  <DropdownMenu>
                    <DropdownMenuTrigger asChild>
                      <Button variant="ghost" className="h-8 w-8 p-0">
                        <span className="sr-only">Open menu</span>
                        <MoreHorizontal className="h-4 w-4" />
                      </Button>
                    </DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                      <DropdownMenuLabel>Actions</DropdownMenuLabel>
                      <DropdownMenuItem onClick={handleOpen}>
                        View Detail
                      </DropdownMenuItem>
                    </DropdownMenuContent>
                  </DropdownMenu>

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
                          <Input name="khewat_no" value={formData.khewat_no} onChange={handleChange} disabled={!isEditable} />
                          <Input name="khasra_no" value={formData.khasra_no} onChange={handleChange} disabled={!isEditable} />
                          <Input name="khata_no" value={formData.khata_no} onChange={handleChange} disabled={!isEditable} />
                          <Input name="area_kanal" value={formData.area_kanal} onChange={handleChange} disabled={!isEditable} />
                          <Input name="area_marla" value={formData.area_marla} onChange={handleChange} disabled={!isEditable} />
                          <Input name="mutation_no_list" value={formData.mutation_no_list} onChange={handleChange} disabled={!isEditable} />
                          <Input name="mutation_type_list" value={formData.mutation_type_list} onChange={handleChange} disabled={!isEditable} />
                          <Input name="qism_zameen" value={formData.qism_zameen} onChange={handleChange} disabled={!isEditable} />
                          <Input name="owner_str" value={formData.owner_str} onChange={handleChange} disabled={!isEditable} />
                          <Input name="kast_str" value={formData.kast_str} onChange={handleChange} disabled={!isEditable} />
                        </div>

                        <Textarea
                          name="remark"
                          value={formData.remark || ""}
                          onChange={handleChange}
                          placeholder="Enter additional notes..."
                        />

                        <div className="flex justify-end gap-2 pt-4">
                          <Button type="button" variant="outline" disabled={isButtonDisabled} onClick={() => handleSave("Approved")}>
                            Approve
                          </Button>
                          <Button
                            type="button"
                            variant="outline"
                            disabled={isButtonDisabled} onClick={() => handleSave("Rejected")}
                          >
                            Reject
                          </Button>
                          {/* <Button type="button" onClick={handleEditClick}>Edit</Button> */}
                          {!isEditable ? (
                            <Button type="button" onClick={handleEditClick}>
                              Edit
                            </Button>
                          ) : (
                            <Button type="button" onClick={() => handleSave("Updated")}>
                              Save
                            </Button>
                          )}
                        </div>
                      </form>
                    </DialogContent>
                  </Dialog>
                </>
              );
            }
          },
        ],
      },
    ],
  }
]