"use client"

import * as React from "react"
import { CartesianGrid, Line, LineChart, XAxis } from "recharts"
import {
    Card,
    CardContent,
    CardDescription,
    CardHeader,
    CardTitle,
} from "@/components/ui/card"
import {
    ChartContainer,
    ChartTooltip,
    ChartTooltipContent,
    type ChartConfig,
} from "@/components/ui/chart"

type LineChartPoint = {
    date: string
    desktop: number
    mobile: number
}

type ChartLineProps = {
    title: string
    description?: string
    data: LineChartPoint[]
}

const chartConfig = {
    desktop: { label: "Desktop", color: "var(--chart-1)" },
    mobile: { label: "Mobile", color: "var(--chart-2)" },
} satisfies ChartConfig

export function ChartLineInteractive({
    title,
    description,
    data,
}: ChartLineProps) {
    const [activeChart, setActiveChart] =
        React.useState<"desktop" | "mobile">("desktop")

    const total = React.useMemo(
        () => ({
            desktop: data.reduce((sum, d) => sum + d.desktop, 0),
            mobile: data.reduce((sum, d) => sum + d.mobile, 0),
        }),
        [data]
    )

    return (
        <Card>
            <CardHeader className="flex flex-col sm:flex-row items-stretch border-b p-0">
                <div className="flex flex-1 flex-col justify-center px-6 py-4">
                    <CardTitle>{title}</CardTitle>
                    {description && (
                        <CardDescription>{description}</CardDescription>
                    )}
                </div>

                <div className="flex">
                    {(["desktop", "mobile"] as const).map((key) => (
                        <button
                            key={key}
                            data-active={activeChart === key}
                            className="data-[active=true]:bg-muted/50 flex flex-1 flex-col gap-1 border-l px-6 py-4 text-left"
                            onClick={() => setActiveChart(key)}
                        >
                            <span className="text-xs text-muted-foreground">
                                {chartConfig[key].label}
                            </span>
                            <span className="text-lg font-bold">
                                {total[key].toLocaleString()}
                            </span>
                        </button>
                    ))}
                </div>
            </CardHeader>

            <CardContent className="p-6">
                <ChartContainer config={chartConfig} className="h-[260px] w-full">
                    <LineChart data={data} margin={{ left: 12, right: 12 }}>
                        <CartesianGrid vertical={false} />

                        <XAxis
                            dataKey="date"
                            tickLine={false}
                            axisLine={false}
                            tickFormatter={(v) =>
                                new Date(v).toLocaleDateString("en-US", {
                                    month: "short",
                                    day: "numeric",
                                })
                            }
                        />

                        <ChartTooltip
                            content={
                                <ChartTooltipContent
                                    labelFormatter={(v) =>
                                        new Date(v).toLocaleDateString("en-US", {
                                            month: "short",
                                            day: "numeric",
                                            year: "numeric",
                                        })
                                    }
                                />
                            }
                        />

                        <Line
                            dataKey={activeChart}
                            type="monotone"
                            stroke={`var(--color-${activeChart})`}
                            strokeWidth={2}
                            dot={false}
                        />
                    </LineChart>
                </ChartContainer>
            </CardContent>
        </Card>
    )
}
