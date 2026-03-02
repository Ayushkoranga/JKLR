import { Button } from "@/components/ui/button";
import { Eye } from "lucide-react";

interface AuditActionCellProps {
  record: any;
  onViewClick: (record: any) => void;
}

export const AuditActions = ({ record, onViewClick }: AuditActionCellProps) => {
  return (
    <Button
      variant="ghost"
      size="sm"
      onClick={() => onViewClick(record)}
      className="h-8 px-2"
    >
      <Eye className="h-4 w-4 mr-1" />
      View
    </Button>
  );
};