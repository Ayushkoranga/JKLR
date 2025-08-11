package org.bisag.JKRevenue.services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JmKhasraDetailService {

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    @Autowired
    JkVillageService jkVillageService;

 public Map<String, Object> getJamabandi(JsonNode json,User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
          //  String status = json.has("status") ? json.get("status").asText() : "";
            Long villId= json.get("selectedData").get("village").asLong();
          System.out.println("villId  "+villId);
           //  Long villId= 5686L;

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));
         //   boolean checkEmpty = status.isBlank();

            Set<Role> roles = user.getRoles();
            ERole userRole = null;
            List<Long> villages =  new ArrayList<>();
           
            for(Role r:roles){
                 userRole=r.getName();  
                  if(userRole.equals(ERole.ROLE_TEHSILDAR)){
             villages=jkVillageService.getVillageListByTehsil(user.getTehsilId());
            }
            }

            Page<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search,villages,villId,pageable);

        
            response.put("draw", draw);
            response.put("data", result.getContent());
            response.put("recordsTotal", result.getTotalElements());
            response.put("recordsFiltered", result.getTotalElements());
            response.put("statusCode", "1");

        } catch (Exception e) {
            response.put("statusCode", "0");
            response.put("result", response);
            e.printStackTrace();
        }
        return response;
    }



 public Map<String, Object> getJamabandiCount(User user) {
        try {
          Set<Role> roles = user.getRoles();
            ERole userRole = null;
            List<Long> villages =  new ArrayList<>();
           
            for(Role r:roles){
                 userRole=r.getName();  
                  if(userRole.equals(ERole.ROLE_TEHSILDAR)){
             villages=jkVillageService.getVillageListByTehsil(user.getTehsilId());
            }
            }
           Map<String, Object> jamabandiCount =jmKhasraDetailRepository.findJamabandiCount(villages);
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }


}
