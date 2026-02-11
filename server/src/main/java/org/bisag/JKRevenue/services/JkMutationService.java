package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.bisag.JKRevenue.repository.JkMutationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class JkMutationService {

    @Autowired
    JkMutationRepository jkMutationRepository;

    @Autowired
    ExportService exportService;

    public  List<Map<String,Object>> getAllMutationType() {
        try {

            List<Map<String,Object>> mutType = jkMutationRepository.getAllMutations();
            return mutType;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
   
    }


     public Map<String, Object> getMutationAnalyticsReport(JsonNode json, HttpServletResponse response) {

        try {
            Map<String, Object> responseMap = new HashMap<>();

            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;

            String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";
            //String reportType = json.has("reportType") ? json.get("reportType").asText() : "";
            Long distId = json.has("filters") && json.get("filters").has("distId")
                    ? json.get("filters").get("distId").asLong()
                    : 0L;

            Long tehId = json.has("filters") && json.get("filters").has("tehId")
                    ? json.get("filters").get("tehId").asLong()
                    : 0L;

            Long villId = json.has("filters") && json.get("filters").has("villId")
                    ? json.get("filters").get("villId").asLong()
                    : 0L;

            String reportType = json.has("filters") && json.get("filters").has("reportType")
                ? json.get("filters").get("reportType").asText()
                : "";

            System.out.println("Report Type: " + reportType + ", DistId: " + distId + ", TehId: " + tehId + ", VillId: " + villId);

            if (!reportKey.isEmpty()) {
                List<Map<String, Object>> exportData;

                switch (reportType) {
                    case "TEHSIL":
                        exportData = jkMutationRepository
                                .getTehsilMutationAnalytics(distId, tehId, null)
                                .getContent();
                        break;
                    case "VILLAGE":
                        exportData = jkMutationRepository
                                .getVillageMutationAnalytics(distId, tehId, villId, null)
                                .getContent();
                        break;
                    default:
                        exportData = jkMutationRepository
                                .getDistrictMutationAnalytics(distId, null)
                                .getContent();
                }
                System.out.println("Exporting data for reportType: " + reportType + ", records: " + exportData.size());
                System.out.println("Export Data: " + exportData);
                exportService.export(json, exportData, response);
                return null;
            }
 
            PageRequest pageable = PageRequest.of(page, size);
            Page<Map<String, Object>> result;

            switch (reportType) {

                case "TEHSIL":
                    result = jkMutationRepository.getTehsilMutationAnalytics(distId, tehId, pageable);
                    break;

                case "VILLAGE":
                    result = jkMutationRepository.getVillageMutationAnalytics(distId, tehId, villId, pageable);
                    break;

                default:
                    result = jkMutationRepository.getDistrictMutationAnalytics(distId, pageable);
            }

            responseMap.put("draw", draw);
            responseMap.put("data", result.getContent());
            responseMap.put("recordsTotal", result.getTotalElements());
            responseMap.put("recordsFiltered", result.getTotalElements());
            responseMap.put("statusCode", "1");

            return responseMap;

        } catch (Exception e) {
            throw new RuntimeException("Error fetching mutation analytics: " + e);
        }
    }

}





