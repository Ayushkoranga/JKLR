package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.repository.TehsilMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class TehsilMasterService {

    @Autowired
    TehsilMasterRepository tehsilMasterRepository;

    public List<TehsilMaster> getTehsilByDistrict(long distId) {
       
    try {
           
            List<TehsilMaster> tehsil =tehsilMasterRepository.findByDistIdOrderByTehNameEAsc(distId);
            return tehsil;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
  }

    public TehsilMaster getTehsilBYTehsilId(Long tehsilId) {
        try {
           
            return tehsilMasterRepository.findById(tehsilId).get();
        
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
    }

    public Map<String,Object> getAllTehsilByDistrictId(JsonNode json) {
         try {

        // System.out.println("jsonData  "+json);
        Map<String, Object> response = new HashMap<>();

         int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";

           //  System.out.println("json "+json);
             Long requestedDistrictId = json.get("selectedData").has("district") ? json.path("selectedData").path("district").asLong() : 0;
             Long requestedTehsilId = json.get("selectedData").has("tehsil") ? json.path("selectedData").path("tehsil").asLong() : 0;
           //  Long requestedVillageId = json.get("selectedData").has("village") ? json.path("selectedData").path("village").asLong() : 0;         

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

            Page<Map<String, Object>> result = tehsilMasterRepository.getTehsilsByDistrictId(
                    search,
                    requestedDistrictId,
                    requestedTehsilId,
                    pageable);

                    response.put("draw", draw);
                    response.put("data", result.getContent());
                    response.put("recordsTotal", result.getTotalElements());
                    response.put("recordsFiltered", result.getTotalElements());
                    response.put("statusCode", "1");

                    // System.out.println("response   "+response);
            return response;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages by Tehsil", ex);
        }
    }

    public boolean isAllTehsilsLockedInDistrict(Long districtId) {
         try {
           
            return tehsilMasterRepository.isAllTehsilsLockedInDistrict(districtId);
        
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
    }

}
