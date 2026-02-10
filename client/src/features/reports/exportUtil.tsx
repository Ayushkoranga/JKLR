import { axiosPrivate } from "@/axios/axios";
import { Button } from "@/components/ui/button";
import { e } from "@/components/utils/crypto";

// export type ExportColumn = {
      
//     accessorKey: string; // must match backend map key
//     header: string;  // header text
//   };
  
  export type ExportRequest = {
    reportKey: string;     // identifies query on backend
    columns?: any;
    filters: Record<string, any>;
    format: "EXCEL" | "PDF";
    apiEndPoint:string
  };

  type ExportButtonProps = {
    reportKey: string;
    columns?: any;
    filters: Record<string, any>;
    format: "EXCEL" | "PDF";
    apiEndPoint:string
  };
  
  export const ExportButton = ({
    reportKey,
    columns,
    filters,
    format,
    apiEndPoint,
  }: ExportButtonProps) => {
    const handleExport = async () => {

      //const params =  { reportKey, columns, filters, format }
      const params: any = {
        reportKey,
        filters,
        format,
      };

      if (columns) {
        params.columns = columns;
      }

     // alert(JSON.stringify(params));

      const res = await axiosPrivate.post(
        apiEndPoint,
        await e(params),
        { responseType: "blob" }
      );
  
      const mime =
        format === "EXCEL"
          ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
          : "application/pdf";
  
      const blob = new Blob([res.data], { type: mime });
      const url = window.URL.createObjectURL(blob);
  
      const a = document.createElement("a");
      a.href = url;
      a.download = `${reportKey}.${format === "EXCEL" ? "xlsx" : "pdf"}`;
      a.click();
  
      window.URL.revokeObjectURL(url);
    };
  
    return (
      <Button
        variant="outline"
        size="sm"
        onClick={handleExport}
        className="flex items-center gap-2"
      >        Export {format}
      </Button>
    );
  };
  