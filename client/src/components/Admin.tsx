import { Header } from "./header/Header";
import { Main } from "./layout/main";
import { TopNav } from "./layout/top-nav";
import { NotificationDropdown } from "./notifications/NotificationDropdown";
import { ProfileDropdown } from "./profile-dropdown";
import { Search } from "./search";
import { ThemeSwitch } from "./theme-switch";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import CreateAnnouncementDialog from "./notifications/CreateAnnouncementDialog";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";

import { useGenericDialog } from "./admin/users/components/server-side/GenericDialogProvider";
import { IconMailPlus, IconUserPlus } from "@tabler/icons-react";
import {
  Select,
  SelectTrigger,
  SelectValue,
  SelectContent,
  SelectItem
} from "@/components/ui/select";

import { useEffect, useState } from "react";
import { axiosPrivate } from "@/axios/axios";
import { d, e } from "./utils/crypto";

import type { ColumnFiltersState, SortingState } from "@tanstack/react-table"
import { jamabandiColumns, type Jamabandi } from "./admin/jamabandi/columns";
import { DataTable } from "./admin/jamabandi/data-table";


interface ServerData<T> {
    data: T[];
    total: number;
    filteredTotal: number;
}


async function getJamabandi({
    pageIndex,
    pageSize,
    sorting,
    filters,
    selectedData,
    globalFilter,
}: {
    pageIndex: number;
    pageSize: number;
    sorting: SortingState;
    filters: ColumnFiltersState;
    selectedData:{
      district:string,
      tehsil:string,
      village:string
    }
    globalFilter: string;
}): Promise<ServerData<Jamabandi>> {
    const params = {
        page: pageIndex,
        size: pageSize,
        sortField: sorting[0]?.id || "id",
        sortDirection: sorting[0]?.desc ? "DESC" : "ASC",
        search: globalFilter || "",
       status: filters.find((f) => f.id === "status")?.value || "",
     //   filters:filters,
     selectedData,
        draw: 1,
    };

    const res = await axiosPrivate.post(`/api/v1/get-jamabandi`, await e(params));
    const parsed = JSON.parse(await d(res.data))
    // console.log('paresed-data ', parsed)
    return {
        data: parsed.data,
        total: parsed.recordsTotal,
        filteredTotal: parsed.recordsFiltered,
    };
};


const topNav = [
  {
    title: "Overview",
    href: "dashboard/overview",
    isActive: true,
    disabled: false,
  },
  {
    title: "Customers",
    href: "dashboard/customers",
    isActive: false,
    disabled: true,
  },
  {
    title: "Products",
    href: "dashboard/products",
    isActive: false,
    disabled: true,
  },
  {
    title: "Settings",
    href: "dashboard/settings",
    isActive: false,
    disabled: true,
  },
];



const Admin = () => {

  type District = {
    distId: number;
    distNameE: string;
  };

  type Tehsil = {
    tehId: number;
    tehNameE: string;
  };

  type village = {
    villId: number;
    villNameE: string;
  }

  const [districts, setDistricts] = useState<District[]>([]); // list from API
  const [selectedDistrict, setSelectedDistrict] = useState<string>(""); // chosen district

  const [tehsils, setTehsils] = useState<Tehsil[]>([]);
  const [selectedTehsils, setSelectedTehsils] = useState<string>(""); // chosen tehsil

  const [villages, setVillages] = useState<village[]>([]);
  const [selectedVillage, setSelectedVillages] = useState<string>(""); // chosen village

  const [selectedData, setSelectedData] = useState({
    district: "",
    tehsil: "",
    village: ""
  })

  const { auth } = useAuth() as { auth: AuthType };

  // Access the dialog context
  const { setOpen } = useGenericDialog<unknown>()

  // Dynamic button configuration
  const buttons = [
    { label: "Invite User", icon: <IconMailPlus size={18} />, variant: "outline", action: "invite" },
    { label: "Add User", icon: <IconUserPlus size={18} />, variant: "default", action: "add" },
  ]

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

  const fetchVillages = async (tehsilId: string) => {
    try {
      const param = {
        tehsil: tehsilId
      }
      const response = await axiosPrivate.post("/api/v1/get-village-by-tehsil", await e(param));
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data))
        //   console.log(result)
        setVillages(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };

  const fetchLoggedInUser = async () => {
    try {
     
      const response = await axiosPrivate.post("/api/v1/get-loggedin-user");
      if (response?.status === 200) {

        const result = JSON.parse(await d(response.data))
           console.log(result)
           if(result.roles[0].name=="ROLE_TEHSILDAR"){

           }

            const user=result.roles[0];
           if (!user) return;
           // Example: Replace with your actual restricted role names
           const restrictedRoles = ["ROLE_TEHSILDAR"];
         
           if (restrictedRoles.includes(user.name)) {
             // Prefill for restricted user
            // const villageId = user.villageId?.toString() || "";
             const districtId = result.districtId?.toString() || "";
             const tehsilId = result.tehsilId?.toString() || "";
         
             console.log("districtId",result.districtId)
             fetchTehsil(districtId)
             fetchVillages(tehsilId);

            // setSelectedVillage(villageId);
            // setFilters([{ id: "village", value: villageId }]);
           } else {
             // Clear for other roles
             setSelectedData({
               district: "",
               tehsil: "",
               village: ""
             });
         
            // setSelectedVillage("");
             setFilters([]);
           }
       // setVillages(result); // assuming response.data is an array
      }
    } catch (error) {
      console.error("Failed to fetch Tehsil:", error);
    }
  };



  // For server-side
    const [jamabandis, setJamabandis] = useState<Jamabandi[]>([]);
    const [total, setTotal] = useState(0);

    const [pageIndex, setPageIndex] = useState(0);
    const [pageSize, setPageSize] = useState(10);
    const [sorting, setSorting] = useState<SortingState>([]);
    const [filters, setFilters] = useState<ColumnFiltersState>([]);
    const [globalFilter, setGlobalFilter] = useState("");


    // For server-side
    useEffect(() => {
      fetchLoggedInUser();
      fetchDistricts();
      if(selectedVillage){
        getJamabandi({ pageIndex, pageSize, sorting, filters, globalFilter ,selectedData})
            .then((res) => {
                setJamabandis(res.data);
                setTotal(res.total);
            })
          }
    }, [pageIndex, pageSize, sorting, filters, globalFilter]);

  return (
    <section>
      <Header>
        <TopNav links={topNav} />
        <div className="ml-auto flex items-center space-x-4">
          <Search />
          <NotificationDropdown />
          <ThemeSwitch />
          <ProfileDropdown />
        </div>
      </Header>

      <Main>
        <div className="mb-2 flex items-center justify-between space-y-2">
          <h1 className="text-2xl font-bold tracking-tight">
            Good Morning {auth?.name}{" "}
          </h1>
          <div className="flex items-center space-x-2">
            <CreateAnnouncementDialog />
          </div>
        </div>
        <Tabs
          orientation="vertical"
          defaultValue="overview"
          className="space-y-4"
        >
          <div className="w-full overflow-x-auto pb-2 text-right">
            <TabsList>
              <TabsTrigger value="overview">Overview</TabsTrigger>
              <TabsTrigger value="analytics" disabled>
                Analytics
              </TabsTrigger>
              <TabsTrigger value="reports" disabled>
                Reports
              </TabsTrigger>
              <TabsTrigger value="notifications" disabled>
                Notifications
              </TabsTrigger>
            </TabsList>
          </div>
          <TabsContent value="overview" className="space-y-4">
            <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
              <Card>
                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                  <CardTitle className="text-sm font-medium">
                    Total Revenue
                  </CardTitle>
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    className="text-muted-foreground h-4 w-4"
                  >
                    <path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
                  </svg>
                </CardHeader>
                <CardContent>
                  <div className="text-2xl font-bold">$45,231.89</div>
                  <p className="text-muted-foreground text-xs">
                    +20.1% from last month
                  </p>
                </CardContent>
              </Card>
              <Card>
                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                  <CardTitle className="text-sm font-medium">
                    Subscriptions
                  </CardTitle>
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    className="text-muted-foreground h-4 w-4"
                  >
                    <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
                    <circle cx="9" cy="7" r="4" />
                    <path d="M22 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
                  </svg>
                </CardHeader>
                <CardContent>
                  <div className="text-2xl font-bold">+2350</div>
                  <p className="text-muted-foreground text-xs">
                    +180.1% from last month
                  </p>
                </CardContent>
              </Card>
              <Card>
                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                  <CardTitle className="text-sm font-medium">Sales</CardTitle>
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    className="text-muted-foreground h-4 w-4"
                  >
                    <rect width="20" height="14" x="2" y="5" rx="2" />
                    <path d="M2 10h20" />
                  </svg>
                </CardHeader>
                <CardContent>
                  <div className="text-2xl font-bold">+12,234</div>
                  <p className="text-muted-foreground text-xs">
                    +19% from last month
                  </p>
                </CardContent>
              </Card>
              <Card>
                <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
                  <CardTitle className="text-sm font-medium">
                    Active Now
                  </CardTitle>
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    className="text-muted-foreground h-4 w-4"
                  >
                    <path d="M22 12h-4l-3 9L9 3l-3 9H2" />
                  </svg>
                </CardHeader>
                <CardContent>
                  <div className="text-2xl font-bold">+573</div>
                  <p className="text-muted-foreground text-xs">
                    +201 since last hour
                  </p>
                </CardContent>
              </Card>
            </div>
            <div className="grid grid-cols-1 gap-4">
              <Card className="col-span-1 lg:col-span-4">
                <CardContent className="pl-2">

                  <Main>
                    <div className="mb-2 flex flex-wrap items-center justify-between space-y-2">
                      <div>
                        <h2 className="text-2xl font-bold tracking-tight">Jamabandi</h2>
                        <p className="text-muted-foreground">Manage jamabandi here.</p>
                      </div>

                      {/* Right-side controls: District Dropdown + Buttons */}
                      <div className="flex items-center gap-4">
                        {/* District Selector */}
                        <Select
                          value={selectedDistrict}
                          onValueChange={(value) => {
                            setSelectedDistrict(value); // store selected district
                            // setSelectedData(previous => {
                            //   return { ...previous, district: value }
                            // })
                            fetchTehsil(value); // optional
                          }}
                        >
                          <SelectTrigger className="w-48">
                            <SelectValue placeholder="Select District" />
                          </SelectTrigger>
                          <SelectContent>
                            {districts.map((district) => (
                              <SelectItem
                                key={district.distId}
                                value={district.distId.toString()}
                              >
                                {district.distNameE}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>

                        <Select
                          value={selectedTehsils}
                          onValueChange={(value) => {
                            setSelectedTehsils(value);
                            setSelectedVillages("");
                            // store selected district
                            // setSelectedData(previous => {
                            //   return { ...previous, tehsil: value }
                            // })
                            fetchVillages(value);
                          }}
                        >
                          <SelectTrigger className="w-48">
                            <SelectValue placeholder="Select Tehsil" />
                          </SelectTrigger>
                          <SelectContent>
                            {tehsils.map((teh) => (
                              <SelectItem
                                key={teh.tehId}
                                value={teh.tehId.toString()}
                              >
                                {teh.tehNameE}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>

                        <Select
                          value={selectedVillage}
                          onValueChange={(value) => {
                            setSelectedVillages(value); // store selected village
                            setSelectedData(previous => {
                              return { ...previous, village: value }
                            })

                            setFilters((oldFilters) => {
                              // Always work with an array
                              const currentFilters = Array.isArray(oldFilters) ? oldFilters : [];
                            
                              // Remove any existing village filter
                              const withoutVillage = currentFilters.filter(f => f.id !== "village");
                            
                              // Add the new one
                              return [...withoutVillage, { id: "village", value }];
                            });
                            


                          }}
                        >
                          <SelectTrigger className="w-48">
                            <SelectValue placeholder="Select Village" />
                          </SelectTrigger>
                          <SelectContent>
                            {villages.map((vill) => (
                              <SelectItem
                                key={vill.villId}
                                value={vill.villId.toString()}
                              >
                                {vill.villNameE}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>


                      </div>
                    </div>

                    <div className="-mx-4 flex-1 overflow-auto px-4 py-1 lg:flex-row lg:space-y-0 lg:space-x-12">
                      {/* {selectedVillage && <ServerSideDataTable fetchData={fetchJamabandi} testFilter={selectedData} />} */}
                       
                                  {selectedVillage &&   <DataTable
                                          columns={jamabandiColumns}
                                          data={jamabandis}
                                          pageCount={Math.ceil(total / pageSize)}
                                          totalRows={total}
                                          state={{ sorting, columnFilters: filters, globalFilter }}
                                          onSortingChange={setSorting}
                                          onColumnFiltersChange={setFilters}
                                          onGlobalFilterChange={setGlobalFilter}
                                          manualPagination
                                          manualSorting
                                          manualFiltering
                                          pageIndex={pageIndex}
                                          pageSize={pageSize}
                                          onPaginationChange={({ pageIndex, pageSize }) => {
                                              setPageIndex(pageIndex);
                                              setPageSize(pageSize);
                                          }}
                                      />
                                        }
                                      
                                
                    </div>
                  </Main>



                </CardContent>
              </Card>
            </div>
          </TabsContent>
        </Tabs>
      </Main>
    </section>
  );
};

export default Admin;

// function useState(arg0: never[]): [any, any] {
//   throw new Error("Function not implemented.");
// }

