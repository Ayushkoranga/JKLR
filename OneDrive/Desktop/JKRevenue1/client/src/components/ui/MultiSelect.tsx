/**
 * Author: Rajat Gaur
 * Date: 2025-01-02
 * Version: 1.0
 * Description: MultiSelect using shadcn Select
 */

import { Check } from "lucide-react";
import { useMemo } from "react";
import {
    Select,
    SelectContent,
    SelectTrigger,
} from "./select";
import { cn } from "@/lib/utils";

interface ISelectProps {
    values: {
        key: string;
        value: string;
    }[];
    value: string[];
    onChange: (value: string[]) => void;
    placeholder?: string;
}

const MAX_VISIBLE = 2;

const MultiSelect = ({
    values,
    value,
    onChange,
    placeholder = "Select values",
}: ISelectProps) => {

    const selectedMap = useMemo(
        () => new Map(values.map(v => [v.key, v.value])),
        [values]
    );

    const toggle = (key: string) => {
        onChange(
            value.includes(key)
                ? value.filter(v => v !== key)
                : [...value, key]
        );
    };

    return (
        <Select>
            <SelectTrigger className="w-full">
                <div className="flex items-center gap-2 w-full overflow-hidden">
                    {value.length === 0 && (
                        <span className="text-muted-foreground truncate">
                            {placeholder}
                        </span>
                    )}

                    {value.slice(0, MAX_VISIBLE).map(v => (
                        <span
                            key={v}
                            className="bg-muted px-2 py-0.5 rounded text-xs truncate"
                        >
                            {selectedMap.get(v)}
                        </span>
                    ))}

                    {value.length > MAX_VISIBLE && (
                        <span className="text-xs text-muted-foreground whitespace-nowrap">
                            +{value.length - MAX_VISIBLE} more
                        </span>
                    )}
                </div>
            </SelectTrigger>

            <SelectContent>
                {values.map(item => {
                    const checked = value.includes(item.key);

                    return (
                        <div
                            key={item.key}
                            onClick={(e) => {
                                e.preventDefault();
                                toggle(item.key);
                            }}
                            className={cn(
                                "flex items-center gap-2 px-3 py-2 cursor-pointer text-sm select-none",
                                checked
                                    ? "bg-accent text-accent-foreground"
                                    : "hover:bg-muted"
                            )}
                        >
                            <span className="h-4 w-4 flex items-center justify-center border rounded">
                                {checked && <Check className="h-3 w-3" />}
                            </span>

                            <span className="truncate">{item.value}</span>
                        </div>
                    );
                })}
            </SelectContent>
        </Select>
    );
};

export default MultiSelect;
