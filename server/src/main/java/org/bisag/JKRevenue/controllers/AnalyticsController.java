package org.bisag.JKRevenue.controllers;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.LineChartPoint;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.services.JmKhasraDetailService;
import org.bisag.JKRevenue.services.KhasraDetailDashboardService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    UserService userService;
    JmKhasraDetailService jmKhasraDetailService;

     @Autowired
	KhasraDetailDashboardService khasraDetailDashboardService;

    public AnalyticsController(UserService userService, JmKhasraDetailService jmKhasraDetailService) {
        this.userService = userService;
        this.jmKhasraDetailService = jmKhasraDetailService;
    }


    @GetMapping("/line-views")
    public List<LineChartPoint> getLineChartData() {
        return List.of(
                new LineChartPoint("2024-04-01", 222, 150),
                new LineChartPoint("2024-04-02", 97, 180)
        // fetch from DB in real use
        );
    }

    @PostMapping("/get-district-level-counts")
	public ResponseEntity<String> getDistrictLevelCounts() throws Exception {
		try {
			Map<String, Object> res = jmKhasraDetailService.getDistrictLevelCounts();
            System.out.println("District Level Counts: " + res);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			 ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting district data"));
		}
	}

    @PostMapping("/get-tehsil-level-counts")
    public ResponseEntity<String> getTehsilLevelCounts(@RequestBody String d) {
        try {
            Long districtId = null;
            if (d != null && !d.isBlank()) {
                JsonNode jsonData = Json.deserialize(JsonNode.class, d);

                if (jsonData.has("districtId") && !jsonData.get("districtId").isNull()) {
                    districtId = jsonData.get("districtId").asLong();
                }
            }
            Map<String, Object> res = jmKhasraDetailService.getTehsilLevelCounts(districtId);
            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Error getting tehsil data");
        }
    }


    @PostMapping("/get-village-level-counts")
    public ResponseEntity<String> getVillageLevelCounts(@RequestBody String d) {
        try {
            Long districtId = null;
            Long tehsilId = null;
            if (d != null && !d.isBlank()) {
                JsonNode jsonData = Json.deserialize(JsonNode.class, d);
                if (jsonData.has("districtId") && !jsonData.get("districtId").isNull()) {
                    districtId = jsonData.get("districtId").asLong();
                }
                if (jsonData.has("tehsilId") && !jsonData.get("tehsilId").isNull()) {
                    tehsilId = jsonData.get("tehsilId").asLong();
                }
            }
            Map<String, Object> res =  jmKhasraDetailService.getVillageLevelCounts(districtId, tehsilId);
            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Error getting village data");
        }
    }


    @PostMapping("/mis")
    public ResponseEntity<String> getMISReport(@RequestBody String d) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, d);
            String reportType = json.get("reportType").asText();
            JsonNode filters = json.get("filters");
            Long districtId = (filters != null && filters.has("districtId") && !filters.get("districtId").isNull())
                    ? filters.get("districtId").asLong()
                    : null;
            Long tehsilId = (filters != null && filters.has("tehsilId") && !filters.get("tehsilId").isNull())
                    ? filters.get("tehsilId").asLong()
                    : null;

            JsonNode pagination = json.get("pagination");
            int pageIndex = pagination.get("pageIndex").asInt();
            int pageSize  = pagination.get("pageSize").asInt();

            Map<String, Object> res = jmKhasraDetailService.getMISReport(reportType, districtId, tehsilId, pageIndex, pageSize);
            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Error fetching MIS report");
        }
    }

    @PostMapping("/get-dist-teh-vill-report-count")
	public ResponseEntity<String> getDistTehVillCountReport(@RequestBody(required = false) String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			List<Map<String, Object>> data = khasraDetailDashboardService.getDistTehVillCountReport(jsonData);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

    @PostMapping("/get-detailed-analytic-report")
	public ResponseEntity<String> getDetailedAnalyticReport(@RequestBody(required = false) String d,HttpServletResponse response) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			System.out.println("JSON: " + jsonData);
			Map<String, Object> data = khasraDetailDashboardService.getDetailedAnalyticReport(jsonData,response);
            if (response.isCommitted()) {
                // Excel already written → DO NOT return JSON
                return null;
            }
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

    @PostMapping("/get-error-report")
	public ResponseEntity<String> getErrorReport(@RequestBody(required = false) String d,HttpServletResponse response) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			System.out.println("JSONData: " + jsonData);
			Map<String, Object> data = khasraDetailDashboardService.getErrorReport(jsonData,response);
            if (response.isCommitted()) {
                // Excel already written → DO NOT return JSON
                return null;
            }
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

    @PostMapping("/get-progress-overview-report")
	public ResponseEntity<String> getProgressOverViewReport(@RequestBody(required = false) String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
		//	System.out.println("JSON: " + jsonData);
			Map<String, Object> data = khasraDetailDashboardService.getProgressOverViewReport(jsonData);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

}
