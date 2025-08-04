import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
  DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { useState } from "react";

export default function CreateAnnouncementDialog() {
  const [open, setOpen] = useState(false);

  return (
    <Dialog open={open} onOpenChange={setOpen}>
      <DialogTrigger asChild>
        <Button onClick={() => setOpen(true)}>Create Announcement</Button>
      </DialogTrigger>
      <DialogContent className="sm:max-w-[600px]">
        <DialogHeader>
          <DialogTitle>Create Announcement</DialogTitle>
        </DialogHeader>
        <div className="space-y-4 py-2">
          {/* To */}
          <div className="space-y-1">
            <Label htmlFor="to">To</Label>
            <Select>
              <SelectTrigger className="w-full">
                <SelectValue placeholder="Select audience" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All</SelectItem>
                <SelectItem value="public">Public</SelectItem>
                <SelectItem value="department">Specific Department</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {/* Valid Till */}
          <div className="space-y-1">
            <Label htmlFor="valid-till">Announcement Valid Till</Label>
            <Input id="valid-till" type="datetime-local" />
          </div>

          {/* Attach Document */}
          <div className="space-y-1">
            <Label htmlFor="document">Attach Document (optional)</Label>
            <Input id="document" type="file" />
          </div>

          {/* Announcement Description */}
          <div className="space-y-1">
            <Label htmlFor="announcement">Announcement</Label>
            <Textarea
              id="announcement"
              placeholder="Write your announcement here..."
            />
          </div>
        </div>

        <DialogFooter className="mt-4">
          <Button type="submit">Create</Button>
          <Button variant="outline" onClick={() => setOpen(false)}>
            Cancel
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
