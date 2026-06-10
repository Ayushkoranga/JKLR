import axios from "@/axios/axios";


export type LineChartPoint = {
    date: string;
    desktop: number;
    mobile: number;
};

export const fetchLineChartData = async (): Promise<LineChartPoint[]> => {
    const { data } = await axios.get("/api/auth/line-views");
    return data;
};
