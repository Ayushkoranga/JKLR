package org.bisag.JKRevenue.services;

import java.text.SimpleDateFormat;
import java.util.Date;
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

      Long distId = jsonData.path("param").path("distId").asLong(0);
      Long tehId = jsonData.path("param").path("tehId").asLong(0);
      Long villId = jsonData.path("param").path("villId").asLong(0);

      // System.out.println("distId " + distId + " tehId " + tehId + " villId " +
      // villId);

      List<Map<String, Object>> data = khasraDetailDashboardRepository.getDistTehVillCountReport(distId, tehId, villId);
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

      Long distId = json.has("filters") ? json.get("filters").get("distId").asLong() : 0;
      Long tehId = json.has("filters") ? json.get("filters").get("tehId").asLong() : 0;
      Long villId = json.has("filters") ? json.get("filters").get("villId").asLong() : 0;
    
      String fromOnDate =  json.get("filters").get("fromOnDate")!=null ? json.get("filters").get("fromOnDate").asText():"";
      String toDate =  json.get("filters").get("toDate")!=null ? json.get("filters").get("toDate").asText():"";

    //  System.out.println("fromOnDate  "+fromOnDate);
    //  Date fromOnDate = null;
       SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // strict parsing
     Date fromOnSelectedDate=null;
     Date toSelectedDate=null;
      if (!fromOnDate.isEmpty()) {
       fromOnSelectedDate= sdf.parse(fromOnDate);
      }
    
      if (!toDate.isEmpty()) {
       toSelectedDate= sdf.parse(toDate);
      }

     //  System.out.println("fronOnSelectedDate  "+fromOnSelectedDate+"  toSelectedDate "+toSelectedDate);

      // System.out.println("distId " + distId + " tehId " + tehId + " villId " +
      // villId);

      // String sortDirection = json.get("sortDirection").asText();
      // String sortField = json.get("sortField").asText();
      PageRequest pageable = PageRequest.of(page, size);
      Page<Map<String, Object>> result;

      if (!reportKey.isEmpty()) {
        List<Map<String, Object>> filterData;

        String filters = json.has("filters") ? json.get("filters").get("reportType").asText() : "";
        if (filters.equals("DISTRICT")) {
           filterData = khasraDetailDashboardRepository.getDistrictAnalyticReport("", null, distId,fromOnSelectedDate,toSelectedDate).getContent();
          // filterData = khasraDetailDashboardRepository.getDistrictAnalyticReport("", null, distId).getContent();
        } else if (filters.equals("TEHSIL")) {
          filterData = khasraDetailDashboardRepository.getTehsilAnalyticReport("", null, distId, tehId,fromOnSelectedDate,toSelectedDate).getContent();
        } else {
          filterData = khasraDetailDashboardRepository.getVillageAnalyticReport("", null, distId, tehId, villId,fromOnSelectedDate,toSelectedDate)
              .getContent();
        }
        exportService.export(json, filterData, httpResponse);
        return null;
      }


      if (reportType.equals("DISTRICT")) {
        //  result = khasraDetailDashboardRepository.getDistrictAnalyticReport(search, pageable, 1L,fromOnSelectedDate,toSelectedDate);
        result = khasraDetailDashboardRepository.getDistrictAnalyticReport(search, pageable, distId,fromOnSelectedDate,toSelectedDate);
      } else if (reportType.equals("TEHSIL")) {
        result = khasraDetailDashboardRepository.getTehsilAnalyticReport(search, pageable, distId, tehId,fromOnSelectedDate,toSelectedDate);
      } else {
        result = khasraDetailDashboardRepository.getVillageAnalyticReport(search, pageable, distId, tehId, villId,fromOnSelectedDate,toSelectedDate);
      }

      response.put("draw", draw);
      response.put("data", result.getContent());
      response.put("recordsTotal", result.getTotalElements());
      response.put("recordsFiltered", result.getTotalElements());
      response.put("statusCode", "1");
      return response;
    } catch (Exception e) {
      throw new RuntimeException("Error getting data" + e);
    }
  }

  public Map<String, Object> getErrorReport(JsonNode json, HttpServletResponse httpResponse) {
    try {
      Map<String, Object> response = new HashMap<>();

      int page = json.has("page") ? json.get("page").asInt() : 0;
      int size = json.has("size") ? json.get("size").asInt() : 10;
      int draw = json.has("draw") ? json.get("draw").asInt() : 1;
      String search = json.has("search") ? json.get("search").asText() : "";
      String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";
      // String reportType = json.has("reportType") ? json.get("reportType").asText()
      // : "";
      Long distId = json.has("filters") ? json.get("filters").get("distId").asLong() : 0;
      Long tehId = json.has("filters") ? json.get("filters").get("tehId").asLong() : 0;
      Long villId = json.has("filters") ? json.get("filters").get("villId").asLong() : 0;
      Long masterError = json.has("filters") ? json.get("filters").get("masterError").asLong() : 0;
      Long subError = json.has("filters") ? json.get("filters").get("subError").asLong() : 0;

        String fromOnDate =  json.get("filters").get("fromOnDate")!=null ? json.get("filters").get("fromOnDate").asText():"";
      String toDate =  json.get("filters").get("toDate")!=null ? json.get("filters").get("toDate").asText():"";

      // System.out.println("fromOnDate  "+fromOnDate);
    //  Date fromOnDate = null;
       SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false); // strict parsing
     Date fromOnSelectedDate=null;
     Date toSelectedDate=null;
      if (!fromOnDate.isEmpty()) {
       fromOnSelectedDate= sdf.parse(fromOnDate);
      }
    
      if (!toDate.isEmpty()) {
       toSelectedDate= sdf.parse(toDate);
      }


      // String sortDirection = json.get("sortDirection").asText();
      // String sortField = json.get("sortField").asText();
      PageRequest pageable = PageRequest.of(page, size);

      if (!reportKey.isEmpty()) {

        List<Map<String, Object>> filterData = khasraDetailDashboardRepository.getErrorReport("", null, distId, tehId, villId, masterError, subError,fromOnSelectedDate,toSelectedDate).getContent();

        // System.out.println("filterData "+filterData);
        exportService.export(json, filterData, httpResponse);
        return null;
      }

      Page<Map<String, Object>> result = khasraDetailDashboardRepository.getErrorReport(search, pageable, distId, tehId,
          villId, masterError, subError,fromOnSelectedDate,toSelectedDate);

      response.put("draw", draw);
      response.put("data", result.getContent());
      response.put("recordsTotal", result.getTotalElements());
      response.put("recordsFiltered", result.getTotalElements());
      response.put("statusCode", "1");
      return response;
    } catch (Exception e) {
      throw new RuntimeException("Error getting data" + e);
    }

  }

  public Map<String, Object> getProgressOverViewReport(JsonNode jsonData) {
    try {

      Long distId = jsonData.path("param").path("distId").asLong(0);
      Long tehId = jsonData.path("param").path("tehId").asLong(0);
      Long villId = jsonData.path("param").path("villId").asLong(0);

      // System.out.println("distId " + distId + " tehId " + tehId + " villId " +
      // villId);

      Map<String, Object> data = khasraDetailDashboardRepository.getProgressOverViewReport(distId, tehId, villId);
      return data;
    } catch (Exception e) {
      throw new RuntimeException("Error getting data");
    }
  }



  public List<Map<String, Object>> getAllFirRecords() {
    try {

      List<Map<String, Object>> data = khasraDetailDashboardRepository.getFirList();
      return data;
    } catch (Exception e) {
      throw new RuntimeException("Error getting data");
    }
  }

}
