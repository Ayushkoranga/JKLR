package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class DistrictMasterService {

    @Autowired
    DistrictMasterRepository districtMasterRepository;

 
  public List<DistrictMasters> getDsirticts() {
    try {
            // get all districts from the database
            List<DistrictMasters> districts =districtMasterRepository.findAllByOrderByDistNameEAsc();
            return districts;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts"+ex);
        }
  }


  public DistrictMasters getDistrictByDistrictId(Long districtId) {
   try {
           return districtMasterRepository.findById(districtId).get();
           
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts"+ex);
        }
  }


  public Map<String,Object> getDsitrictList(JsonNode json) {
    try {

        System.out.println("jsonData  "+json);
        Map<String, Object> response = new HashMap<>();

         int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
          
                    //   Set<Role> roles = user.getRoles();

                     //   ERole userRole = roles.stream().findFirst().orElse(null).getName();

           //  System.out.println("json "+json);
             Long requestedDistrictId = json.get("selectedData").has("district") ? json.path("selectedData").path("district").asLong() : 0;
            //  Long requestedTehsilId = json.get("selectedData").has("tehsil") ? json.path("selectedData").path("tehsil").asLong() : 0;
            //  Long requestedVillageId = json.get("selectedData").has("village") ? json.path("selectedData").path("village").asLong() : 0;
  

            //   System.out.println("villages: " + villages);
            //   System.out.println("userRole: " + userRole);
            // //   System.out.println("requestedVillageId: " + requestedVillageId);
            //   System.out.println("requestedTehsilId: " + requestedTehsilId);
            //   System.out.println("requestedDistrictId:"+requestedDistrictId);

            // System.out.println("villId "+villId+" requestedDistrictId "+requestedDistrictId+" tehsil "+tehsil);

         

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

          // System.out.println("requestedDistrictId "+requestedDistrictId+" requestedTehsilId "+requestedTehsilId+" villages "+villages+"statusesSize "+statusesSize);

            // Page<BacklogMutationDto> result =
            // jmMutationBacklogRepository.findAllBacklogMutation(search, villId,pageable);
            Page<Map<String, Object>> result = districtMasterRepository.getDistrictList(
                    search,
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
}
