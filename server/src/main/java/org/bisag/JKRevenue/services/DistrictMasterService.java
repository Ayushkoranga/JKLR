package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
import org.bisag.JKRevenue.repository.TehsilMasterRepository;
import org.bisag.JKRevenue.repository.VillageMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class DistrictMasterService {

  @Autowired
  DistrictMasterRepository districtMasterRepository;

  @Autowired
  TehsilMasterRepository tehsilMasterRepository;

  @Autowired
  VillageMasterRepository villageMasterRepository;

  @Autowired
  ExportService exportService;

  public List<DistrictMasters> getDsirticts() {
    try {
      // get all districts from the database
      List<DistrictMasters> districts = districtMasterRepository.findAllByOrderByDistNameEAsc();
      return districts;
    } catch (Exception ex) {
      throw new RuntimeException("Error getting districts" + ex);
    }
  }

  public DistrictMasters getDistrictByDistrictId(Long districtId) {
    try {
      return districtMasterRepository.findById(districtId).get();

    } catch (Exception ex) {
      throw new RuntimeException("Error getting districts" + ex);
    }
  }

  public Map<String, Object> getDsitrictList(JsonNode json) {
    try {

      System.out.println("jsonData  " + json);
      Map<String, Object> response = new HashMap<>();

      int page = json.has("page") ? json.get("page").asInt() : 0;
      int size = json.has("size") ? json.get("size").asInt() : 10;
      int draw = json.has("draw") ? json.get("draw").asInt() : 1;
      String search = json.has("search") ? json.get("search").asText() : "";

      // Set<Role> roles = user.getRoles();

      // ERole userRole = roles.stream().findFirst().orElse(null).getName();

      // System.out.println("json "+json);
      Long requestedDistrictId = json.get("selectedData").has("district")
          ? json.path("selectedData").path("district").asLong()
          : 0;
      // Long requestedTehsilId = json.get("selectedData").has("tehsil") ?
      // json.path("selectedData").path("tehsil").asLong() : 0;
      // Long requestedVillageId = json.get("selectedData").has("village") ?
      // json.path("selectedData").path("village").asLong() : 0;

      // System.out.println("villages: " + villages);
      // System.out.println("userRole: " + userRole);
      // // System.out.println("requestedVillageId: " + requestedVillageId);
      // System.out.println("requestedTehsilId: " + requestedTehsilId);
      // System.out.println("requestedDistrictId:"+requestedDistrictId);

      // System.out.println("villId "+villId+" requestedDistrictId
      // "+requestedDistrictId+" tehsil "+tehsil);

      String sortDirection = json.get("sortDirection").asText();
      String sortField = json.get("sortField").asText();
      PageRequest pageable = PageRequest.of(page, size,
          Sort.by(Sort.Direction.fromString(sortDirection), sortField));

      // System.out.println("requestedDistrictId "+requestedDistrictId+"
      // requestedTehsilId "+requestedTehsilId+" villages "+villages+"statusesSize
      // "+statusesSize);

      // Page<BacklogMutationDto> result =
      // jmMutationBacklogRepository.findAllBacklogMutation(search, villId,pageable);
      Page<Map<String, Object>> result = districtMasterRepository.getDistrictList(
          requestedDistrictId,
          pageable);

      response.put("draw", draw);
      response.put("data", result.getContent());
      response.put("recordsTotal", result.getTotalElements());
      response.put("recordsFiltered", result.getTotalElements());
      response.put("statusCode", "1");
      return response;
    } catch (Exception ex) {
      throw new RuntimeException("Error getting villages by Tehsil", ex);
    }
  }

  public Map<String, Object> getLockReport(JsonNode json, HttpServletResponse response) {

    try {
      Map<String, Object> responseMap = new HashMap<>();

      int page = json.has("page") ? json.get("page").asInt() : 0;
      int size = json.has("size") ? json.get("size").asInt() : 10;
      int draw = json.has("draw") ? json.get("draw").asInt() : 1;

      String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";
      // String reportType = json.has("reportType") ? json.get("reportType").asText()
      // : "";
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

      if (!reportKey.isEmpty()) {
        List<Map<String, Object>> exportData;

        switch (reportType) {
          case "TEHSIL":
          exportData = tehsilMasterRepository.getTehsilLockReport(distId, tehId,
          null).getContent();
          break;
          case "VILLAGE":
          exportData = villageMasterRepository.getVillageLockReport(distId, tehId,
          villId, null).getContent();
          break;
          default:
            exportData = districtMasterRepository.getDistrictLockReport(distId, null).getContent();
        }
        // System.out.println("Exporting data for reportType: " + reportType + ",
        // records: " + exportData.size());
        // System.out.println("Export Data: " + exportData);
        exportService.export(json, exportData, response);
        return null;
      }

      PageRequest pageable = PageRequest.of(page, size);
      Page<Map<String, Object>> result;

      switch (reportType) {

        case "TEHSIL":
        result = tehsilMasterRepository.getTehsilLockReport(distId, tehId, pageable);
        break;

        case "VILLAGE":
        result = villageMasterRepository.getVillageLockReport(distId, tehId, villId,
        pageable);
        break;

        default:
          result = districtMasterRepository.getDistrictLockReport(distId, pageable);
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
