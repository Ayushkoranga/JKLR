package org.bisag.JKRevenue.controllers;

import java.util.List;

import org.bisag.JKRevenue.DTO.LineChartPoint;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @GetMapping("/line-views")
    public List<LineChartPoint> getLineChartData() {
        return List.of(
                new LineChartPoint("2024-04-01", 222, 150),
                new LineChartPoint("2024-04-02", 97, 180)
        // fetch from DB in real use
        );
    }
}
