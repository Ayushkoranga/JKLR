package org.bisag.JKRevenue.DTO;

public record LineChartPoint(
        String date, // ISO string: 2024-04-01
        long desktop,
        long mobile) {
}
