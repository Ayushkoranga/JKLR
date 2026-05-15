import { type ColumnDef, type Row } from "@tanstack/react-table";

import { DataTableColumnHeader } from "./data-table-column-header";

import JamabandiActions from "./jamabandiDetail";
import HighlightedWords from "./hightlited-word";
import InsertJamabandi from "../mutation/component/InsertJamabandi";
import VillageLock from "../hierarchyLocking/VillageLock";
import TehsilLock from "../hierarchyLocking/TehsilLock";
import DistrictLock from "../hierarchyLocking/DistrictLock";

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
  history_owner_str: string;
  history_kast_str: string;
  showOwner: string;
  khewat_remark: string;
  khata_remark: string;
  khasra_remark: string;
  soil_details: [];
  isKhataTotalRow: boolean;
  showKhata: string;
  isKhewatTotalRow: string;
  totalMarla: string;
  totalKanal: string
};

function getRemarksForRow(row: Jamabandi) {
  const parts: string[] = [];

  if (row.showOwner && row.khewat_remark) {
    parts.push(row.khewat_remark);
  }


  if (row.showKhata && row.khata_remark) {
    parts.push(row.khata_remark);
  }

  if (row.khasra_remark) {
    parts.push(row.khasra_remark);
  }

  // join with separator only between existing items
  return parts;
}


type ActionItem = {
  updatedDate: string;
  updatedBy: string;
  role: "Maker" | "Checker" | "Approver";
  village: string;
  tehsil: string;
};

function parseActionList(actionList?: string): Record<string, ActionItem | null> {
  if (!actionList) return { Maker: null, Checker: null, Approver: null };

  try {
    const list: ActionItem[] = JSON.parse(actionList);

    return {
      Maker: list.find(i => i.role === "Maker") ?? null,
      Checker: list.find(i => i.role === "Checker") ?? null,
      Approver: list.find(i => i.role === "Approver") ?? null,
    };
  } catch {
    return { Maker: null, Checker: null, Approver: null };
  }
}


function formatDateTime(value?: string) {
  if (!value) return "";

  return new Date(value).toLocaleString("en-IN", {
    dateStyle: "medium",
    timeStyle: "short",
  });
}
export const jamabandiColumnsWithSelect = (
  role?: string,
  selectedJamabandiIds: string[] = [],
  villageStatus?: string
): ColumnDef<Jamabandi>[] => {

  const baseColumns = jamabandiColumns(villageStatus);

  if (
    role !== "ROLE_TEHSILDAR" &&
    role !== "ROLE_NAIB_TEHSILDAR" &&
    role !== "ROLE_DISTRICT_ADMIN"
  ) {
    return baseColumns;
  }

  return [
    ...baseColumns.slice(0, 1),
    {
      header: " ",
      columns: [
        {
          header: "Select",
          columns: [
            {
              id: "freeze_select",
              cell: ({ row }: { row: { original: Jamabandi } }) => {
                const { original } = row;

                if (original.isKhataTotalRow || original.isKhewatTotalRow) {
                  return null;
                }

                let canSelect = false;

                if (role === "ROLE_TEHSILDAR") {
                  canSelect = original.status === "JAMABANDI_VERIFIED";
                } else if (role === "ROLE_NAIB_TEHSILDAR") {
                  canSelect =
                    original.status === "JAMABANDI_RESUBMITTED" ||
                    original.status === "JAMABANDI_EDITED" ||
                    original.status === "JAMABANDI_UNDER_VERIFICATION";
                } else if (role === "ROLE_DISTRICT_ADMIN") {
                  canSelect = original.status === "JAMABANDI_APPROVED";
                }

                // 🔥 Apply village lock condition here
                if (villageStatus == "FINALIZED") {
                  canSelect = false;
                }

                return (
                  <input
                    type="checkbox"
                    data-jamabandi-id={original.id}
                    className="h-4 w-4 cursor-pointer"
                    disabled={!canSelect}
                    checked={selectedJamabandiIds.includes(original.id)}
                    onChange={() => { }}
                  />
                );
              },
              size: 40,
            },
          ],
        },
      ],
    },
    ...baseColumns.slice(1),
  ];
};



export const jamabandiColumns = (villageStatus?: string): ColumnDef<Jamabandi>[] => [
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
    header: " ",
    columns: [
      {
        header: "Action",
        columns: [
          {
            id: "actions",
            header: () => <div className="font-medium"></div>,
            cell: ({ row }) =>
              <JamabandiActions
                record={row.original}
                villageStatus={villageStatus}
              />
          },
        ],
      },
    ],
  },

  {
    header: " ", // Top-level group
    columns: [
      {
        header: "Status", // Second-level group
        columns: [
          {
            accessorKey: "status",
            header: "",
            cell: ({ row }) => {
              const status = row.original.status;
              if (!status) return "";
              const rowStatus = status.toUpperCase();
              switch (rowStatus) {
                case "JAMABANDI_APPROVED":
                  return "Freezed";
                case "JAMABANDI_REOPENED":
                  return "Unfreezed";
                case "JAMABANDI_EDITED":
                  return "Edited";
                case "JAMABANDI_SUBMITTED":
                  return "Pending";
                case "JAMABANDI_VERIFIED":
                  return "Verified";
                case "JAMABANDI_RESUBMITTED":
                  return "Re-submitted";
                case "JAMABANDI_REJECTED":
                  return "Rejected"; 
                case "JAMABANDI_CLARIFICATION_REQUIRED":
                  return "Sent For Clarification";
                case "JAMABANDI_UNDER_VERIFICATION":
                  return "Verification Pending";
                case "MUTATION_SUBMITTED":
                  return "Mutated";
                default:
                  return "";
              }
            }
          },
        ],
      },
    ],
  },

  {
    header: "١٢",
    columns: [
      {
        header: "Remarks",
        columns: [
          {
            id: "remarks",
            cell: ({ row }) => {
              const remarks = getRemarksForRow(row.original);
              if (remarks.length === 0) return null;

              return (
                <div className="px-2 py-1 text-left text-sm space-y-1">
                  {remarks.map((text, idx) => (
                    <div key={idx}>
                      {/* Remark text */}
                      <div className="leading-tight">{text}</div>

                      {/* Separator BELOW the remark (except last) */}
                      {idx < remarks.length - 1 && (
                        <div className="my-1 font-bold text-gray-700">
                          ─────────────
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              );
            },
          },
        ],
      },
    ],
  }

  ,

  {
    header: "١١",
    columns: [
      {
        header: "Reference Mutation Type",
        columns: [
          {
            accessorKey: "mutation_type_list",
            header: "Type",
            // cell: ({ row, table }) => {

            //   const currentValue = row.original.mutation_type_list;
            //   const oldValue = row.original.history_mutation_type_list; // 👈 from jmHis in SQL

            //   return (
            //     <div
            //       className="px-2 py-1 text-left align-middle"
            //     >
            //       {oldValue ? (
            //         <HighlightedWords oldText={oldValue} newText={currentValue} />
            //       ) : (
            //         <span >{currentValue}</span>
            //       )}
            //     </div>
            //   );
            // },
          },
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
    header: "٩",  // Top-level group
    columns: [
      {
        header: "Rent Paid By Tenant",  // Second-level group
        columns: [
          {
            header: "Mall",
            accessorKey: "laggan_mall",
          },
          {
            header: "Siva",
            accessorKey: "laggan_siva",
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
          // Qism Zameen
          {
            accessorKey: "qism_zameen",
            header: "Qism Zameen",
            cell: ({ row }) => {
              const soils = row.original.soil_details || [];
              const isKhataTotalRow = row.original.isKhataTotalRow;
              const isKhewatTotalRow = row.original.isKhewatTotalRow;
              //  console.log('isKhataTotalRow  ',isKhataTotalRow)
              return (
                <div>
                  {soils.map((soil, index) => (
                    <div
                      key={index}
                      className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""}`}
                      style={{ whiteSpace: "nowrap" }}
                    >
                      {soil.qism_zameen}
                    </div>
                  ))}


                  {/* total area */}
                  <div className={isKhataTotalRow ? "font-bold pt-2 text-blue-600" : (isKhewatTotalRow ? "font-bold text-green-600" : "font-bold pt-2")} style={{ whiteSpace: "nowrap" }}>
                    <span>{isKhataTotalRow ? "Total Area For Khata" : (isKhewatTotalRow ? "Total Area For Khewat" : "Total Area For Khasra")}</span>
                  </div>
                </div>
              );
            },
            size: 200,
            minSize: 100,
            maxSize: 1000,
          },

          // Marla
          {
            id: "marla",
            header: "Marla",
            cell: ({ row }) => {
              const soils = row.original.soil_details || [];
              const totals = row.original.totalMarla || 0;
              const isKhataTotalRow = row.original.isKhataTotalRow;
              const isKhewatTotalRow = row.original.isKhewatTotalRow;
              return (
                <div>
                  {soils.map((soil, index) => (
                    <div
                      key={index}
                      className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""}`}
                      style={{ whiteSpace: "nowrap" }}
                    >
                      {soil.area_marla}
                    </div>
                  ))}

                  {/* <div className="border-b border-gray-300"></div> */}

                  {/* Sum of all marlas for this khasra */}
                  <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
                    <span className={isKhataTotalRow ? "font-bold pt-2 text-blue-600" : (isKhewatTotalRow ? "font-bold text-green-600" : "font-bold pt-2")}>{totals}</span>
                  </div>
                </div>
              );
            },
            size: 100,
            minSize: 80,
            maxSize: 400,
          },

          // Kanal
          {
            id: "kanal",
            header: "Kanal",
            cell: ({ row }) => {
              const soils = row.original.soil_details || [];
              const totals = row.original.totalKanal || 0;
              const isKhataTotalRow = row.original.isKhataTotalRow;
              const isKhewatTotalRow = row.original.isKhewatTotalRow;
              return (
                <div>
                  {soils.map((soil, index) => (
                    <div
                      key={index}
                      className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""}`}
                      style={{ whiteSpace: "nowrap" }}
                    >
                      {soil.area_kanal}
                    </div>
                  ))}
                  {/* <div className={"border-b border-gray-300"}></div> */}
                  {/* Totals for this khasra */}
                  <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
                    <span className={isKhataTotalRow ? "font-bold pt-2 text-blue-600" : (isKhewatTotalRow ? "font-bold text-green-600" : "font-bold pt-2")}>{totals}</span>
                  </div>
                </div>
              );
            },
            size: 100,
            minSize: 80,
            maxSize: 400,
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
          {
            accessorKey: "khasra_no", header: "New",
            // cell: ({ row, table }) => {

            //   const currentValue = row.original.khasra_no;
            //   const oldValue = row.original.history_khasra_no; // 👈 from jmHis in SQL

            //   return (
            //     <div
            //       className="px-2 py-1 text-left align-middle"
            //     >
            //       {oldValue ? (
            //         <HighlightedWords oldText={oldValue} newText={currentValue} />
            //       ) : (
            //         <span >{currentValue}</span>
            //       )}
            //     </div>
            //   );
            // },
          },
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
            id: "Cultivator",
            header: "",
            cell: ({ row, table }) => {
              const allRows = table.getRowModel().rows;
              const currentIndex = row.index;
              const currentValue = row.original.kast_str;
              const oldValue = row.original.history_kast_str;
              const status = row.original.status;

              const highlightJsonObject = [{
                oldValue: oldValue,
                currentValue: currentValue,
                status: status,
                khasraID: row.original.id
              }]

              // count how many consecutive rows share the same owner_str
              let rowSpan = 1;
              for (let i = currentIndex + 1; i < allRows.length; i++) {
                if (allRows[i].original.kast_str === currentValue) {
                  rowSpan++;
                } else {
                  break;
                }
              }

              // skip rendering if previous row already has same owner_str
              if (
                currentIndex > 0 &&
                allRows[currentIndex - 1].original.kast_str === currentValue
              ) {
                return null; // don't render <td>
              }

              // render once with rowspan

              return (
                <div
                  className="px-2 py-1 align-middle text-left whitespace-pre-wrap"
                  dir="ltr"
                  style={{ gridRow: `span ${rowSpan}` }}
                >
                  {oldValue ? (
                    // <HighlightedWords oldText={oldValue} newText={currentValue} status={status} />
                    <HighlightedWords jsonObj={highlightJsonObject} />
                  ) : (
                    <span>{currentValue}</span>
                  )}
                </div>

              );
            },
          },
        ],
      },
    ],
  },

  {
    header: "٤", // Top-level group header
    columns: [
      {
        header: "Owner Name", // Second-level group
        columns: [
          {
            id: "owner_str_display",
            header: "",
            cell: ({ row }) => {
              if (!row.original.showOwner) return null; // show only once per khewat

              const currentValue = row.original.owner_str;
              const oldValue = row.original.history_owner_str;
              const status = row.original.status;

              const highlightJsonObject = [{
                oldValue: oldValue,
                currentValue: currentValue,
                status: status,
                khasraID: row.original.id
              }];

              return (
                <div
                  className="px-2 py-1 align-middle text-left whitespace-pre-wrap"
                  dir="ltr"
                >
                  {oldValue ? (
                    <HighlightedWords jsonObj={highlightJsonObject} />
                  ) : (
                    <span
                      className={
                        row.original.isSummary
                          ? "font-bold text-blue-600"
                          : "font-normal"
                      }
                    >
                      {currentValue}
                    </span>
                  )}
                </div>

              );
            },
          },
        ],
      },
    ],
  }


  ,

  {
    header: "٣", // Top-level group
    columns: [
      {
        header: "Name Of Patti With Name Numberdar", // Second-level group
        columns: [
          {
            id: "taraf_patti_nm",
            header: "",
            cell: ({ row }) => {
              if (!row.original.showOwner) return null; // show only once per khewat
              return (
                <div className="px-2 py-1 text-left align-middle">

                  <span>
                    {row.original.taraf_patti_nm}
                  </span>

                </div>

              );
            }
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
            cell: ({ row, table }) => {
              const allRows = table.getRowModel().rows;
              const currentIndex = row.index;
              const currentValue = row.original.khata_no;
              //  const oldValue = row.original.history_khata_no; 

              // count how many consecutive rows share the same khata_no
              let rowSpan = 1;
              for (let i = currentIndex + 1; i < allRows.length; i++) {
                if (allRows[i].original.khata_no === currentValue) {
                  rowSpan++;
                } else {
                  break;
                }
              }

              // skip rendering if previous row already has same khata_no
              if (
                currentIndex > 0 &&
                allRows[currentIndex - 1].original.khata_no === currentValue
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
                    {/* {oldValue ? (
                      <HighlightedWords oldText={oldValue} newText={currentValue} />
                    ) : (
                      <span>{currentValue}</span>
                    )} */}
                    {currentValue &&
                      <span className="underline block">{currentValue}</span>

                    }

                    {row.original.old_khata_no && (
                      <span className="text-red-500 block">
                        {row.original.old_khata_no}
                      </span>
                    )}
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
    header: " ",
    columns: [
      {
        header: "Action Taken By",
        columns: [
          {
            accessorKey: "action_list",
            header: "",
            cell: ({ row }) => {
              const actions = parseActionList(row.original.action_list);

              return (
                <div className="space-y-1 text-sm leading-tight">
                  {actions.Maker && (
                    <div>
                      <span className="font-semibold">Data Entered by:</span>{" "}
                      {actions.Maker.updatedBy},{" "}
                      <span className="italic">{actions.Maker.village}</span>,{" "}
                      <span className="text-muted-foreground">
                        {formatDateTime(actions.Maker.updatedDate)}
                      </span>
                    </div>
                  )}

                  {actions.Checker && (
                    <div>
                      <span className="font-semibold">Data Verified by:</span>{" "}
                      {actions.Checker.updatedBy},{" "}
                      <span className="italic">{actions.Checker.tehsil}</span>,{" "}
                      <span className="text-muted-foreground">
                        {formatDateTime(actions.Checker.updatedDate)}
                      </span>
                    </div>
                  )}

                  {actions.Approver && (
                    <div>
                      <span className="font-semibold">Data Approved by:</span>{" "}
                      {actions.Approver.updatedBy},{" "}
                      <span className="italic">{actions.Approver.tehsil}</span>,{" "}
                      <span className="text-muted-foreground">
                        {formatDateTime(actions.Approver.updatedDate)}
                      </span>
                    </div>
                  )}
                </div>
              );
            },
          },
        ],
      },
    ],
  }

];


// export const jamabandiColumns: ColumnDef<Jamabandi>[] = [
//   // {
//   //     accessorKey: "sno",
//   //     header: ({ column }) => (
//   //         <DataTableColumnHeader column={column} title="S.No." />
//   //     ),
//   //     cell: ({ row, table }) => {
//   //         const pageIndex = table.getState().pagination.pageIndex; // current page
//   //         const pageSize = table.getState().pagination.pageSize;
//   //         return row.index + 1 + pageIndex * pageSize;
//   //     },
//   //     // enableSorting: false, // disable sorting for serial number
//   //     // enableColumnFilter: false,
//   // },

//   {
//     accessorKey: "id",
//     header: ({ column }) => (
//       <DataTableColumnHeader column={column} title="ID" />
//     ),
//   },

//   {
//     header: " ",
//     columns: [
//       {
//         header: "Select",
//         columns: [
//           {
//             id: "freeze_select",
//             cell: ({ row }) => {
//               const status = row.original.status;
//               if (status !== "JAMABANDI_APPROVED") {
//                 return null;
//               }

//               return (
//                 <input
//                   type="checkbox"
//                   data-jamabandi-id={row.original.id}
//                   className="h-4 w-4 cursor-pointer"
//                 />
//               );
//             },
//             size: 40,
//           },
//         ],
//       },
//     ],
//   },
//   {
//     header: " ",
//     columns: [
//       {
//         header: "Action",
//         columns: [
//           {
//             id: "actions",
//             header: () => <div className="font-medium"></div>,
//             cell: ({ row }) => <JamabandiActions record={row.original} />,
//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: " ", // Top-level group
//     columns: [
//       {
//         header: "Status", // Second-level group
//         columns: [
//           {
//             accessorKey: "status",
//             header: "",
//             cell: ({ row }) => {
//               const status = row.original.status;
//               if (!status) return "";
//               const rowStatus = status.toUpperCase();
//               switch (rowStatus) {
//                 case "JAMABANDI_APPROVED":
//                   return "Freezed";
//                 case "JAMABANDI_REOPENED":
//                   return "Unfreezed";
//                 case "JAMABANDI_EDITED":
//                   return "Edited";
//                 case "JAMABANDI_SUBMITTED":
//                   return "Pending";
//                 case "JAMABANDI_VERIFIED":
//                   return "Verified";
//                 case "JAMABANDI_RESUBMITTED":
//                   return "Re-submitted";
//                 case "JAMABANDI_REJECTED":
//                   return "Rejected";
//                 case "JAMABANDI_CLARIFICATION_REQUIRED":
//                   return "Sent For Clarification";
//                 case "JAMABANDI_UNDER_VERIFICATION":
//                   return "Verification Pending";
//                 case "MUTATION_SUBMITTED":
//                   return "Mutated";
//                 default:
//                   return "";
//               }
//             }
//           },
//         ],
//       },
//     ],
//   },

// {
//   header: "١٢",
//   columns: [
//     {
//       header: "Remarks",
//       columns: [
//         {
//           id: "remarks",
//           cell: ({ row }) => {
//             const remarks = getRemarksForRow(row.original);
//             if (remarks.length === 0) return null;

//             return (
//               <div className="px-2 py-1 text-left text-sm space-y-1">
//                 {remarks.map((text, idx) => (
//                   <div key={idx}>
//                     {/* Remark text */}
//                     <div className="leading-tight">{text}</div>

//                     {/* Separator BELOW the remark (except last) */}
//                     {idx < remarks.length - 1 && (
//                       <div className="my-1 font-bold text-gray-700">
//                         ─────────────
//                       </div>
//                     )}
//                   </div>
//                 ))}
//               </div>
//             );
//           },
//         },
//       ],
//     },
//   ],
// }

// ,

//   {
//     header: "١١",
//     columns: [
//       {
//         header: "Reference Mutation Type",
//         columns: [
//           {
//             accessorKey: "mutation_type_list",
//             header: "Type",
//             // cell: ({ row, table }) => {

//             //   const currentValue = row.original.mutation_type_list;
//             //   const oldValue = row.original.history_mutation_type_list; // 👈 from jmHis in SQL

//             //   return (
//             //     <div
//             //       className="px-2 py-1 text-left align-middle"
//             //     >
//             //       {oldValue ? (
//             //         <HighlightedWords oldText={oldValue} newText={currentValue} />
//             //       ) : (
//             //         <span >{currentValue}</span>
//             //       )}
//             //     </div>
//             //   );
//             // },
//           },
//           { accessorKey: "mutation_no_list", header: "Number" },
//         ],
//       },
//     ],
//   },

//   {
//     header: "١٠", // Top-level group
//     columns: [
//       {
//         header: "Demand & Assets", // Second-level group
//         columns: [
//           {
//             id: "demand&Assets", // Actual data field
//             cell: () => "",
//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: "٩", // Top-level group
//     columns: [
//       {
//         header: "Rent Paid By Tenant", // Second-level group
//         columns: [
//           {
//             id: "demand&rentPaidByTenant", // Actual data field
//             cell: () => "",
//           },
//         ],
//       },
//     ],
//   },


//   {
//     header: "٨",
//     columns: [
//       {
//         header: "Area With Type",
//         columns: [
//           // Qism Zameen
//           {
//             accessorKey: "qism_zameen",
//             header: "Qism Zameen",
//             cell: ({ row }) => {
//               const soils = row.original.soil_details || [];
//               const isKhataTotalRow = row.original.isKhataTotalRow;
//               const isKhewatTotalRow = row.original.isKhewatTotalRow;
//               //  console.log('isKhataTotalRow  ',isKhataTotalRow)
//               return (
//                 <div>
//                   {soils.map((soil, index) => (
//                     <div
//                       key={index}
//                       className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""}`}
//                       style={{ whiteSpace: "nowrap" }}
//                     >
//                       {soil.qism_zameen}
//                     </div>
//                   ))}


//                   {/* total area */}
//                   <div className={isKhataTotalRow ? "font-bold pt-2 text-blue-600" : (isKhewatTotalRow ? "font-bold text-green-600" : "font-bold pt-2")} style={{ whiteSpace: "nowrap" }}>
//                     <span>{isKhataTotalRow ? "Total Area For Khata" : (isKhewatTotalRow ? "Total Area For Khewat" : "Total Area For Khasra")}</span>
//                   </div>
//                 </div>
//               );
//             },
//             size: 200,
//             minSize: 100,
//             maxSize: 1000,
//           },

//           // Marla
//           {
//             id: "marla",
//             header: "Marla",
//             cell: ({ row }) => {
//               const soils = row.original.soil_details || [];
//               const totals = row.original.totalMarla || 0;
//               const isKhataTotalRow = row.original.isKhataTotalRow;
//               const isKhewatTotalRow = row.original.isKhewatTotalRow;
//               return (
//                 <div>
//                   {soils.map((soil, index) => (
//                     <div
//                       key={index}
//                       className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""}`}
//                       style={{ whiteSpace: "nowrap" }}
//                     >
//                       {soil.area_marla}
//                     </div>
//                   ))}

//                   {/* <div className="border-b border-gray-300"></div> */}

//                   {/* Sum of all marlas for this khasra */}
//                   <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
//                     <span className={isKhataTotalRow ? "font-bold pt-2 text-blue-600" : (isKhewatTotalRow ? "font-bold text-green-600" : "font-bold pt-2")}>{totals}</span>
//                   </div>
//                 </div>
//               );
//             },
//             size: 100,
//             minSize: 80,
//             maxSize: 400,
//           },

//           // Kanal
//           {
//             id: "kanal",
//             header: "Kanal",
//             cell: ({ row }) => {
//               const soils = row.original.soil_details || [];
//               const totals = row.original.totalKanal || 0;
//               const isKhataTotalRow = row.original.isKhataTotalRow;
//               const isKhewatTotalRow = row.original.isKhewatTotalRow;
//               return (
//                 <div>
//                   {soils.map((soil, index) => (
//                     <div
//                       key={index}
//                       className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""}`}
//                       style={{ whiteSpace: "nowrap" }}
//                     >
//                       {soil.area_kanal}
//                     </div>
//                   ))}
//                   {/* <div className={"border-b border-gray-300"}></div> */}
//                   {/* Totals for this khasra */}
//                   <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
//                     <span className={isKhataTotalRow ? "font-bold pt-2 text-blue-600" : (isKhewatTotalRow ? "font-bold text-green-600" : "font-bold pt-2")}>{totals}</span>
//                   </div>
//                 </div>
//               );
//             },
//             size: 100,
//             minSize: 80,
//             maxSize: 400,
//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: "٧",
//     columns: [
//       {
//         header: "Khasra No. & Field Name",
//         columns: [
//           {
//             accessorKey: "khasra_no", header: "New",
//             // cell: ({ row, table }) => {

//             //   const currentValue = row.original.khasra_no;
//             //   const oldValue = row.original.history_khasra_no; // 👈 from jmHis in SQL

//             //   return (
//             //     <div
//             //       className="px-2 py-1 text-left align-middle"
//             //     >
//             //       {oldValue ? (
//             //         <HighlightedWords oldText={oldValue} newText={currentValue} />
//             //       ) : (
//             //         <span >{currentValue}</span>
//             //       )}
//             //     </div>
//             //   );
//             // },
//           },
//           { accessorKey: "old_khasra_no", header: "Old" },
//         ],
//       },
//     ],
//   },

//   {
//     header: "٦", // Top-level group
//     columns: [
//       {
//         header: "Irrigation Source", // Second-level group
//         columns: [
//           {
//             accessorKey: "irrigation_source",
//             header: "",
//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: "٥", // Top-level group
//     columns: [
//       {
//         header: "Cultivator Name", // Second-level group
//         columns: [
//           {
//             id: "Cultivator",
//             header: "",
//             cell: ({ row, table }) => {
//               const allRows = table.getRowModel().rows;
//               const currentIndex = row.index;
//               const currentValue = row.original.kast_str;
//               const oldValue = row.original.history_kast_str;
//               const status = row.original.status;

//               const highlightJsonObject = [{
//                 oldValue: oldValue,
//                 currentValue: currentValue,
//                 status: status,
//                 khasraID: row.original.id
//               }]

//               // count how many consecutive rows share the same owner_str
//               let rowSpan = 1;
//               for (let i = currentIndex + 1; i < allRows.length; i++) {
//                 if (allRows[i].original.kast_str === currentValue) {
//                   rowSpan++;
//                 } else {
//                   break;
//                 }
//               }

//               // skip rendering if previous row already has same owner_str
//               if (
//                 currentIndex > 0 &&
//                 allRows[currentIndex - 1].original.kast_str === currentValue
//               ) {
//                 return null; // don't render <td>
//               }

//               // render once with rowspan

//               return (
//                 <div
//                 className="px-2 py-1 align-middle text-left whitespace-pre-wrap"
//                 dir="ltr"
//                 style={{ gridRow: `span ${rowSpan}` }}
//               >
//                 {oldValue ? (
//                   // <HighlightedWords oldText={oldValue} newText={currentValue} status={status} />
//                   <HighlightedWords jsonObj={highlightJsonObject} />
//                 ) : (
//                   <span>{currentValue}</span>
//                 )}
//               </div>

//               );
//             },
//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: "٤", // Top-level group header
//     columns: [
//       {
//         header: "Owner Name", // Second-level group
//         columns: [
//           {
//             id: "owner_str_display",
//             header: "",
//             cell: ({ row }) => {
//               if (!row.original.showOwner) return null; // show only once per khewat

//               const currentValue = row.original.owner_str;
//               const oldValue = row.original.history_owner_str;
//               const status = row.original.status;

//               const highlightJsonObject = [{
//                 oldValue: oldValue,
//                 currentValue: currentValue,
//                 status: status,
//                 khasraID: row.original.id
//               }];

//               return (
//                 <div
//                 className="px-2 py-1 align-middle text-left whitespace-pre-wrap"
//                 dir="ltr"
//               >
//                 {oldValue ? (
//                   <HighlightedWords jsonObj={highlightJsonObject} />
//                 ) : (
//                   <span
//                     className={
//                       row.original.isSummary
//                         ? "font-bold text-blue-600"
//                         : "font-normal"
//                     }
//                   >
//                     {currentValue}
//                   </span>
//                 )}
//               </div>

//               );
//             },
//           },
//         ],
//       },
//     ],
//   }


//   ,

//   {
//     header: "٣", // Top-level group
//     columns: [
//       {
//         header: "Name Of Patti With Name Numberdar", // Second-level group
//         columns: [
//           {
//             id: "taraf_patti_nm",
//             header: "",
//             cell: ({ row }) => {
//               if (!row.original.showOwner) return null; // show only once per khewat
//               return (
//                 <div className="px-2 py-1 text-left align-middle">

//                   <span>
//                     {row.original.taraf_patti_nm}
//                   </span>

//                 </div>

//               );
//             }
//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: "٢", // Top-level group
//     columns: [
//       {
//         header: "Khata No", // Second-level group
//         columns: [
//           {
//             accessorKey: "khata_no",
//             header: "",
//             cell: ({ row, table }) => {
//               const allRows = table.getRowModel().rows;
//               const currentIndex = row.index;
//               const currentValue = row.original.khata_no;
//               //  const oldValue = row.original.history_khata_no; 

//               // count how many consecutive rows share the same khata_no
//               let rowSpan = 1;
//               for (let i = currentIndex + 1; i < allRows.length; i++) {
//                 if (allRows[i].original.khata_no === currentValue) {
//                   rowSpan++;
//                 } else {
//                   break;
//                 }
//               }

//               // skip rendering if previous row already has same khata_no
//               if (
//                 currentIndex > 0 &&
//                 allRows[currentIndex - 1].original.khata_no === currentValue
//               ) {
//                 return null; // don't render <td>
//               }

//               // render once with rowspan
//               return (
//                 <div
//                   className="px-2 py-1 text-left align-middle"
//                   style={{ gridRow: `span ${rowSpan}` }}
//                 >
//                   <div
//                     className={
//                       row.original.isSummary ? "font-bold text-blue-600" : ""
//                     }
//                   >
//                     {/* {oldValue ? (
//                       <HighlightedWords oldText={oldValue} newText={currentValue} />
//                     ) : (
//                       <span>{currentValue}</span>
//                     )} */}
//                     {currentValue &&
//                     <span className="underline block">{currentValue}</span>

//             }

//                     {row.original.old_khata_no && (
//                     <span className="text-red-500 block">
//                       {row.original.old_khata_no}
//                     </span>
//                   )}
//                   </div>
//                 </div>
//               );
//             },

//           },
//         ],
//       },
//     ],
//   },

//   {
//     header: "١", // Top-level group header
//     columns: [
//       {
//         header: "Khewat No", // Second-level header
//         columns: [
//           {
//             id: "khewat_no_display",
//             header: "", // Third-level (actual column header)
//             cell: ({ row, table }) => {
//               const allRows = table.getRowModel().rows;
//               const currentIndex = row.index;
//               const currentValue = row.original.khewat_no;

//               // count how many consecutive rows share the same khewat_no
//               let rowSpan = 1;
//               for (let i = currentIndex + 1; i < allRows.length; i++) {
//                 if (allRows[i].original.khewat_no === currentValue) {
//                   rowSpan++;
//                 } else {
//                   break;
//                 }
//               }

//               // skip rendering if previous row already has same khewat_no
//               if (
//                 currentIndex > 0 &&
//                 allRows[currentIndex - 1].original.khewat_no === currentValue
//               ) {
//                 return null; // don't render <td>
//               }

//               // render once with rowspan
//               return (
//                 <>
//                   {currentValue && (
//                     <span className="underline block">{currentValue}</span>
//                   )}
//                   {row.original.old_khewat_no && (
//                     <span className="text-red-500 block">
//                       {row.original.old_khewat_no}
//                     </span>
//                   )}
//                 </>
//               );
//             },
//           },
//         ],
//       },
//     ],
//   },



//  {
//   header: " ",
//   columns: [
//     {
//       header: "Action Taken By",
//       columns: [
//         {
//           accessorKey: "action_list",
//           header: "",
//           cell: ({ row }) => {
//             const actions = parseActionList(row.original.action_list);

//             return (
//               <div className="space-y-1 text-sm leading-tight">
//                 {actions.Maker && (
//                   <div>
//                     <span className="font-semibold">Data Entered by:</span>{" "}
//                     {actions.Maker.updatedBy},{" "}
//                     <span className="italic">{actions.Maker.village}</span>,{" "}
//                     <span className="text-muted-foreground">
//                       {formatDateTime(actions.Maker.updatedDate)}
//                     </span>
//                   </div>
//                 )}

//                 {actions.Checker && (
//                   <div>
//                     <span className="font-semibold">Data Verified by:</span>{" "}
//                     {actions.Checker.updatedBy},{" "}
//                     <span className="italic">{actions.Checker.tehsil}</span>,{" "}
//                     <span className="text-muted-foreground">
//                       {formatDateTime(actions.Checker.updatedDate)}
//                     </span>
//                   </div>
//                 )}

//                 {actions.Approver && (
//                   <div>
//                     <span className="font-semibold">Data Approved by:</span>{" "}
//                     {actions.Approver.updatedBy},{" "}
//                     <span className="italic">{actions.Approver.tehsil}</span>,{" "}
//                     <span className="text-muted-foreground">
//                       {formatDateTime(actions.Approver.updatedDate)}
//                     </span>
//                   </div>
//                 )}
//               </div>
//             );
//           },
//         },
//       ],
//     },
//   ],
// }

// ];





// For Backlog Mutation DataTable
export type BacklogMutation = {
  id: number,
  districtID: number,
  districtName: string,
  tehsilID: number,
  tehsilName: string,
  villageID: number,
  villageName: string,
  oldKhewatNo: string,
  oldKhataNo: string,
  newKhataNo: string,
  oldKhasraNo: string,
  newKhasraNo: string,
  mutationNo: string,
  mutationType: string,
  mutationDate: string,
  remarks: string,
  ownerName: string,
  soil_details?: {
    areaKanal: number;
    areaMarla: number;
    qismZameen: string;
  }[];
  status: string,
  mutationNature: string,
  totalMarla?: number,
  totalKanal?: number,
};

export const backlogMutationColumns: ColumnDef<BacklogMutation>[] = [
  // export const backlogMutationColumns = (onEdit: (record: any) => void) : ColumnDef<BacklogMutation>[] => [

  // {
  //     accessorKey: "id",
  //     header: ({ column }) => (
  //       <DataTableColumnHeader column={column} title="ID" />
  //     ),
  //   },
  { accessorKey: "id", header: "ID" },

  {
    id: "actions",
    header: () => <div className="font-medium">Action</div>,
    cell: ({ row }) => {
      const status = row.original.status;
      const mutationNature = row.original.mutationNature;
      // if (mutationNature == "TRANSACTIONAL") {
      return (
        <InsertJamabandi
          mutationId={row.original.id}
          districtId={row.original.districtID.toString()}
          tehsilId={row.original.tehsilID.toString()}
          villageId={row.original.villageID.toString()}
          status={status}
          mutationNature={mutationNature}
          mutationRecord={row.original}
        // onEdit={onEdit}
        />
      )

    }

  },

  // {
  //   accessorKey: "oldKhewatNo",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Khewat No" />
  //   ),
  // },
  { accessorKey: "oldKhewatNo", header: "Khewat No" },
  // {
  //   accessorKey: "oldKhataNo",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Khata No" />
  //   ),
  // },
  { accessorKey: "oldKhataNo", header: "Khata No" },
  //  {
  //   accessorKey: "oldKhasraNo",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Khasra No" />
  //   ),
  // },
  { accessorKey: "oldKhasraNo", header: "Khasra No" },

  // {
  //   accessorKey: "newKhataNo",
  //   id: "newKhataDisplay",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="New Khata" />
  //   )

  // },

  { accessorKey: "newKhataNo", header: "New Khata" },


  // {
  //   accessorKey: "newKhasraNo",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="New Khasra" />
  //   ),
  // },

  { accessorKey: "newKhasraNo", header: "New Khasra" },


  //  {
  //   accessorKey: "newOwners",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Buyer Details" />
  //   ),
  // },
  { accessorKey: "newOwners", header: "Buyer Details" },



  {
    header: "Area",
    columns: [
      {
        accessorKey: "soilType",
        header: "Qism Zameen",
        cell: ({ row }) => {
          //  console.log(row.original)
          const soils = row.original.soil_details || [];

          //   console.log(soils)

          return (
            <div>
              {soils.map((soil, index) => (
                <div
                  key={index}
                  className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""
                    }`}
                  style={{ whiteSpace: "nowrap" }}
                >
                  {soil.qismZameen}
                </div>
              ))}

              {/* ✅ only khasra total */}
              <div className="font-bold pt-2" style={{ whiteSpace: "nowrap" }}>
                <span>Total</span>
              </div>
            </div>
          );
        },
        size: 200,
      },

      {
        id: "marla",
        header: "Marla",
        cell: ({ row }) => {
          const soils = row.original.soil_details || [];
          const totals = row.original.totalMarla ?? 0;

          return (
            <div>
              {soils.map((soil, index) => (
                <div
                  key={index}
                  className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""
                    }`}
                  style={{ whiteSpace: "nowrap" }}
                >
                  {soil.areaMarla}
                </div>
              ))}

              <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
                <span>{totals}</span>
              </div>
            </div>
          );
        },
        size: 100,
      },

      {
        id: "kanal",
        header: "Kanal",
        cell: ({ row }) => {
          const soils = row.original.soil_details || [];
          const totals = row.original.totalKanal ?? 0;

          return (
            <div>
              {soils.map((soil, index) => (
                <div
                  key={index}
                  className={`py-1 ${index < soils.length - 1 ? "border-b border-gray-300" : ""
                    }`}
                  style={{ whiteSpace: "nowrap" }}
                >
                  {soil.areaKanal}
                </div>
              ))}

              <div className="pt-2 font-bold" style={{ whiteSpace: "nowrap" }}>
                <span>{totals}</span>
              </div>
            </div>
          );
        },
        size: 100,
      },
    ],
  },

  //   {
  //   accessorKey: "mutationDate",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Mutation Date" />
  //   ),
  // },

  { accessorKey: "mutationDate", header: "Mutation Date" },


  // {
  //   accessorKey: "mutationNo",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Mutation No" />
  //   ),
  // },
  { accessorKey: "mutationNo", header: "Mutation No" },

  // {
  //   accessorKey: "mutationType",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Mutation Type" />
  //   ),
  // },

  { accessorKey: "mutationType", header: "Mutation Type" },



  // {
  //   header: "Action Taken By",
  //   columns: [
  {
    accessorKey: "action_list",
    header: "Action Taken By",
    cell: ({ row }) => {
      const actions = parseActionList(row.original.action_list);

      return (
        <div className="space-y-1 text-sm leading-tight">
          {actions.Maker && (
            <div>
              <span className="font-semibold">Data Entered by:</span>{" "}
              {actions.Maker.updatedBy},{" "}
              <span className="italic">{actions.Maker.village}</span>,{" "}
              <span className="text-muted-foreground">
                {formatDateTime(actions.Maker.updatedDate)}
              </span>
            </div>
          )}

          {actions.Checker && (
            <div>
              <span className="font-semibold">Data Verified by:</span>{" "}
              {actions.Checker.updatedBy},{" "}
              <span className="italic">{actions.Checker.tehsil}</span>,{" "}
              <span className="text-muted-foreground">
                {formatDateTime(actions.Checker.updatedDate)}
              </span>
            </div>
          )}

          {actions.Approver && (
            <div>
              <span className="font-semibold">Data Approved by:</span>{" "}
              {actions.Approver.updatedBy},{" "}
              <span className="italic">{actions.Approver.tehsil}</span>,{" "}
              <span className="text-muted-foreground">
                {formatDateTime(actions.Approver.updatedDate)}
              </span>
            </div>
          )}
        </div>
      );
    },
  },
  //   ],
  // },

  //    {
  //   accessorKey: "remarks",
  //   header: ({ column }) => (
  //     <DataTableColumnHeader column={column} title="Remarks" />
  //   ),
  // },

  { accessorKey: "remarks", header: "Remarks" },


  {
    accessorKey: "status",
    header: "Status",
    cell: ({ row }) => {
      const status = row.original.status;
      //  console.log(status)
      if (!status) return "";
      const rowStatus = status.toUpperCase();
      switch (rowStatus) {
        case "MUTATION_APPROVED":
          return "Approved";
        case "MUTATION_EDITED":
          return "Edited";
        case "MUTATION_SUBMITTED":
          return "Submitted";
        case "MUTATION_VERIFIED":
          return "Verified";
        case "MUTATION_RESUBMITTED":
          return "Re-submitted";
        case "MUTATION_REJECTED":
          return "Rejected";
        case "MUTATION_CLARIFICATION_REQUIRED":
          return "Sent For Clarification";
        case "MUTATION_UNDER_VERIFICATION":
          return "Verification Pending";
        default:
          return "";
      }
    }
  }

];


// export type LockedVillages = {
//   id: number,
//   villNameE: string,
//   status: string,
//   updatedby: string,
//   updateddate: string,
//   village: string,
//   tehsil:string

// };

export type LockedVillages = {
  id: number,
  dist_name_e:string,
  teh_name_e: string,
  vill_name_e:string,
  tehsil_status: string,
  village_status: string,
  updatedby: string,
  updateddate: string,
  village: string,
  tehsil:string
};

export const lockedVillageColumns: ColumnDef<LockedVillages>[] = [
  // export const backlogMutationColumns = (onEdit: (record: any) => void) : ColumnDef<BacklogMutation>[] => [

  // {
  //     accessorKey: "id",
  //     header: ({ column }) => (
  //       <DataTableColumnHeader column={column} title="ID" />
  //     ),
  //   },
  { accessorKey: "id", header: "ID" },

  {
    id: "actions",
    header: () => <div className="font-medium">Action</div>,
    cell: ({ row }) => {
      const status = row.original.village_status;
      const tehsilStatus = row.original.tehsil_status;
      // console.log(distStatus)
      // if (mutationNature == "TRANSACTIONAL") {
      return (
        <VillageLock
          villageId={row.original.id.toString()}
          status={status}
          tehsilStatus={tehsilStatus}
        />
      )

    }

  },

  { accessorKey: "dist_name_e", header: "District Name" },
  { accessorKey: "teh_name_e", header: "Tehsil Name" },

  { accessorKey: "vill_name_e", header: "Village Name" },

  {
    accessorKey: "village_status",
    header: "Status",
    cell: ({ row }) => {
      const status = row.original.village_status;
      //  console.log(status)
      if (!status) return "";
      const rowStatus = status.toUpperCase();
      switch (rowStatus) {
        case "READY_FOR_LOCK":
          return "Village Lock Request Placed.";
        case "DRAFT":
          return "Pending For Locking";
        case "LOCKED":
          return "Village Locked";
        case "FINALIZED":
          return "Final Jamabandi";

          case "UNLOCKED":
            return "Village Unlocked";

        default:
          return "";
      }
    }
  },
 {
  id: "actionTaken",
  header: "Action Taken By",
  cell: ({ row }: any) => {
    const data = row.original;

    const locations = [
      data.village !== "NA" ? data.village : null,
      data.tehsil !== "NA" ? data.tehsil : null,
      data.district !== "NA" ? data.district : null,
    ].filter(Boolean);

    return (
      <div className="space-y-1 text-sm leading-tight">
        {data.updatedby && (
          <div>
            {data.updatedby}
            
            {locations.length > 0 && (
              <>
                {", "}
                <span className="italic">
                  {locations.join(", ")}
                </span>
              </>
            )}

            {", "}
            <span className="text-muted-foreground">
              {data.updateddate}
            </span>
          </div>
        )}
      </div>
    );
  },
}

];


export type LockedTehsil = {
  id: number,
  teh_name_e:string,
  tehsil_status: string,
  district_status: string,
  updatedby: string,
  updateddate: string,
  village: string,
  tehsil:string,
  district:string
};

export const lockedTehsilColumns: ColumnDef<LockedTehsil>[] = [

  { accessorKey: "id", header: "ID" },

   {
    id: "actions",
    header: () => <div className="font-medium">Action</div>,
    cell: ({ row }) => {
      const tehStatus = row.original.tehsil_status;
      const distStatus = row.original.district_status;
      return (
        <TehsilLock
            tehsilId={row.original.id.toString()}
            tehsilStatus={tehStatus}
            districtStatus={distStatus}
                     />
      )

    }

  },

  // { accessorKey: "dist_name_e", header: "District Name" },

    { accessorKey: "teh_name_e", header: "Tehsil Name" },

  {
    accessorKey: "status",
    header: "Status",
    cell: ({ row }) => {
      const tehsilStatus = row.original.tehsil_status;
      //  console.log(status)
     if(tehsilStatus=="FINALIZED"){
      return "FINALIZED";
     }else if(tehsilStatus=="LOCKED"){
      return "LOCKED";
     }else{
      return "UNLOCKED";
     }
    }
  },

  {
  id: "actionTaken",
  header: "Action Taken By",
  cell: ({ row }: any) => {
    const data = row.original;

    const locations = [
      data.tehsil !== "NA" ? data.tehsil : null,
      data.district !== "NA" ? data.district : null,
    ].filter(Boolean);

    return (
      <div className="space-y-1 text-sm leading-tight">
        {data.updatedby && (
          <div>
            {data.updatedby}
            
            {locations.length > 0 && (
              <>
                {", "}
                <span className="italic">
                  {locations.join(", ")}
                </span>
              </>
            )}

            {", "}
            <span className="text-muted-foreground">
              {data.updateddate}
            </span>
          </div>
        )}
      </div>
    );
  },
}

];


export type LockedDistrict = {
  id: number,
  dist_name_e:string,
  district_status: string,
  updatedby: string,
  updateddate: string,
  village: string,
  tehsil:string,
  district:string
};

export const lockedDistrictColumns: ColumnDef<LockedDistrict>[] = [
 
  { accessorKey: "id", header: "ID" },


   {
    id: "actions",
    header: () => <div className="font-medium">Action</div>,
    cell: ({ row }) => {
      const distStatus = row.original.district_status;
      // if (mutationNature == "TRANSACTIONAL") {
      return (
        <DistrictLock
            districtId={row.original.id.toString()}
            districtStatus={distStatus}
                     />
      )

    }

  },

  { accessorKey: "dist_name_e", header: "District Name" },

  {
    accessorKey: "status",
    header: "Status",
    cell: ({ row }) => {
      const distStatus = row.original.district_status;
      //  console.log(status)
     if(distStatus=="FINALIZED"){
      return "FINALIZED";
     }else if(distStatus=="LOCKED"){
      return "LOCKED";
     }else{
      return "UNLOCKED";
     }
    }
  },

  {
  id: "actionTaken",
  header: "Action Taken By",
  cell: ({ row }: any) => {
    const data = row.original;

    const locations = [
      data.tehsil !== "NA" ? data.tehsil : null,
      data.district !== "NA" ? data.district : null,
    ].filter(Boolean);

    return (
      <div className="space-y-1 text-sm leading-tight">
        {data.updatedby && (
          <div>
            {data.updatedby}
            
            {locations.length > 0 && (
              <>
                {", "}
                <span className="italic">
                  {locations.join(", ")}
                </span>
              </>
            )}

            {", "}
            <span className="text-muted-foreground">
              {data.updateddate}
            </span>
          </div>
        )}
      </div>
    );
  },
}

];