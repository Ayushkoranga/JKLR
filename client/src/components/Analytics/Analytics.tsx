import { CloudSun, Moon, Sun } from "lucide-react";
import { Main } from "../layout/main";
import { InnerHeader } from "../layout/structure/InnerHeader";
import useAuth from "@/hooks/useAuth";
import type { AuthType } from "@/context/AuthProvider";
import { ChartBarDefault } from "./Charts/ChartBarDefault";
import { ChartPieInteractive } from "./Charts/ChartPieInteractive";
import "./analytics.scss";
import { ChartLineInteractive } from "./Charts/ChartLineInteractive";
import { ChartBarHorizontal } from "./Charts/ChartBarHorizontal";
import { fetchLineChartData, type LineChartPoint } from "./services/analytics.api";
import { useEffect, useState } from "react";

export default function Analytics() {

    const [data, setData] = useState<LineChartPoint[]>([])
    useEffect(() => {
        fetchLineChartData().then(setData)
    }, [])


    const { auth } = useAuth() as { auth: AuthType };

    const getGreetingWithName = (name?: string) => {
        const hour = new Date().getHours();

        let icon;
        let greetingText;

        if (hour < 12) {
            icon = <Sun className="text-yellow-400" size={24} />;
            greetingText = "Good Morning";
        } else if (hour < 18) {
            icon = <CloudSun className="text-blue-400" size={24} />;
            greetingText = "Good Afternoon";
        } else {
            icon = <Moon className="text-indigo-500" size={24} />;
            greetingText = "Good Evening";
        }

        return (
            <span className="flex items-center space-x-2">
                {icon}
                <span>
                    {greetingText}, {name}
                </span>
            </span>
        );
    };

    return (
        <>
            <section>
                <InnerHeader />
                <Main>
                    <div className="mb-2 flex items-center justify-between space-y-2">
                        <h1 className="text-2xl font-bold tracking-tight mb-4">
                            {getGreetingWithName(auth?.name)}
                        </h1>

                    </div>
                    <div className="bento-grid">

                        {/* Top – Full Width Line Chart */}
                        <div className="bento-item bar-full">
                            <ChartLineInteractive title="Dashboard Traffic"
                                description="Last 30 days"
                                data={data} />
                        </div>

                        {/* Top Left – Large Bar */}
                        <div className="bento-item bar-wide">
                            <ChartBarDefault />
                        </div>

                        {/* Top Right – Two Pie Charts */}
                        <div className="bento-item bar-small gap-2">
                            <ChartPieInteractive />
                            <ChartBarHorizontal />
                        </div>

                        {/* Middle – Full Width Bar */}
                        <div className="bento-item bar-full">
                            <ChartBarDefault />
                        </div>

                        {/* Bottom Row */}
                        <div className="bento-item bar-small">
                            <ChartBarDefault />
                        </div>

                        <div className="bento-item bar-wide">
                            <ChartBarDefault />
                        </div>

                    </div>




                </Main>
            </section>
        </>
    );
}
