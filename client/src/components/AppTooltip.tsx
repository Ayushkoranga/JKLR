import * as React from "react"
import {
    Tooltip,
    TooltipContent,
    TooltipProvider,
    TooltipTrigger,
} from "@/components/ui/tooltip"

type AppTooltipProps = {
    content: React.ReactNode
    children: React.ReactNode
    side?: "top" | "bottom" | "left" | "right"
    align?: "start" | "center" | "end"
    delayDuration?: number
}

export function AppTooltip({
    content,
    children,
    side = "top",
    align = "center",
    delayDuration = 200,
}: AppTooltipProps) {
    return (
        <TooltipProvider delayDuration={delayDuration}>
            <Tooltip>
                <TooltipTrigger asChild>
                    {children}
                </TooltipTrigger>

                <TooltipContent
                    side={side}
                    align={align}
                    className="
            bg-gray-900 text-white
            px-2 py-1 text-xs
            rounded-md shadow-md
          "
                >
                    {content}
                </TooltipContent>
            </Tooltip>
        </TooltipProvider>
    )
}
