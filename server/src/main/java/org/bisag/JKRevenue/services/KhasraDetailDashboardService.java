package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.repository.KhasraDetailDashboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class KhasraDetailDashboardService {

    @Autowired
    KhasraDetailDashboardRepository khasraDetailDashboardRepository;

    @Autowired
    ExportService exportService;

    public List<Map<String, Object>> getDistTehVillCountReport(JsonNode jsonData) {
       try {

        Long distId= jsonData.path("param").path("distId").asLong(0);
        Long tehId=jsonData.path("param").path("tehId").asLong(0);
        Long villId=jsonData.path("param").path("villId").asLong(0);

       System.out.println("distId "+distId+" tehId "+tehId+" villId "+villId);

       List<Map<String,Object>> data= khasraDetailDashboardRepository.getDistTehVillCountReport(distId,tehId,villId);
       return data;
       } catch (Exception e) {
        throw new RuntimeException("Error getting data");
    }
    }

    public Map<String, Object> getDetailedAnalyticReport(JsonNode json, HttpServletResponse httpResponse) {
       try {
        Map<String, Object> response = new HashMap<>();

            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";
            String reportType = json.has("reportType") ? json.get("reportType").asText() : "";

              // String sortDirection = json.get("sortDirection").asText();
            // String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size);
            Page<Map<String,Object>> result;

            if(!reportKey.isEmpty()){
                System.out.println("reportKey "+reportKey);
                List<Map<String,Object>>filterData;
                System.out.println("filters   "+json.has("filters"));

                String filters = json.has("filters") ? json.get("filter").get("reportType").asText() : "";
                if(filters.equals("DISTRICT")){
                    filterData= khasraDetailDashboardRepository.getDistrictAnalyticReport("",null).getContent();
                  }else if(filters.equals("TEHSIL")){
                    filterData= khasraDetailDashboardRepository.getTehsilAnalyticReport("",null).getContent();
                   }else{
                    filterData= khasraDetailDashboardRepository.getVillageAnalyticReport("",null).getContent();
                   }
                exportService.export(json,filterData, httpResponse);
                response.put("statusCode", "2");
                return response;
            }
          
       if(reportType.equals("DISTRICT")){
        result= khasraDetailDashboardRepository.getDistrictAnalyticReport(search,pageable);
      }else if(reportType.equals("TEHSIL")){
        result= khasraDetailDashboardRepository.getTehsilAnalyticReport(search,pageable);
       }else{
        result= khasraDetailDashboardRepository.getVillageAnalyticReport(search,pageable);
       }

       response.put("draw", draw);
       response.put("data", result.getContent());
       response.put("recordsTotal", result.getTotalElements());
       response.put("recordsFiltered", result.getTotalElements());
       response.put("statusCode", "1");
       return response;
       } catch (Exception e) {
        throw new RuntimeException("Error getting data"+e);
       }
    }

}
