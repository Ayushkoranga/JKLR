package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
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
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.repository.JamabandiHistoryRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class JmKhasraDetailService {

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    @Autowired
    JkVillageService jkVillageService;

    @Autowired
    JmKhewatDetailService jmKhewatDetailService;

    @Autowired
    JmKhewatKhataService jmKhewatKhataService;

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    @Autowired
    JmKhewatKhataRepository jmKhewatKhataRepository;

    @Autowired
    JamabandiHistoryRepository jamabandiHistoryRepository;
    

 public Map<String, Object> getJamabandi(JsonNode json) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
          //  String status = json.has("status") ? json.get("status").asText() : "";
            Long villId= json.get("selectedData").get("village").asLong();
           //  Long villId= 5686L;

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));
         //   boolean checkEmpty = status.isBlank();

            // Set<Role> roles = user.getRoles();
            // ERole userRole = null;
            // List<Long> villages =  new ArrayList<>();
           
            // for(Role r:roles){
            //      userRole=r.getName();  
            //       if(userRole.equals(ERole.ROLE_TEHSILDAR)){
            //  villages=jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // }
            // }

            Page<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search,villId,pageable);

        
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


    public JsonNode getJamabandiByKhasraId(String khasraId) {
        try {
         
            JamabandiSummaryDto jamabandiByKhasra =jmKhasraDetailRepository.findJamabandiByKhasraId(khasraId);
              ObjectMapper mapper = new ObjectMapper();
            JsonNode jamabandiNode = mapper.valueToTree(jamabandiByKhasra);
            System.out.println("jamabandiByKhasra  "+jamabandiNode);
            return jamabandiNode;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }



 public Map<String, String> updateJamabandi(JsonNode json, User user) {
   
    Map<String, String> jamabandiData =new HashMap<>();

    try {
          

        JsonNode jamabandi=json.get("jamabandi");

        String khasraId=jamabandi.get("id").asText();
        String khewatId=jamabandi.get("khewatId").asText();
        String khataId=jamabandi.get("khataId").asText();
        String status=jamabandi.get("status").asText();

        getJamabandiByKhasraId(khasraId);
        JmKhasraDetail jmKhasra=jmKhasraDetailRepository.findByKhasraId(khasraId);
        JmKhewatDetail jmKhewat=jmKhewatDetailService.findByKhewatId(khewatId);
        JmKhewatKhata  jmKhata=jmKhewatKhataService.findByKhKhataId(khataId);

        BigDecimal kanal = new BigDecimal(jamabandi.get("area_kanal").asText());
        BigDecimal marla = new BigDecimal(jamabandi.get("area_marla").asText());


        jmKhasra.setKhasraNo(jamabandi.get("khasra_no").asText());
        jmKhasra.setAreaKanal(kanal);
        jmKhasra.setAreaMarla(marla);
        jmKhasra.setStatus(status);
      
        jmKhewat.setKhewatNo(jamabandi.get("khewat_no").asText());
        jmKhewat.setOwnerStr(jamabandi.get("owner_str").asText());

        jmKhata.setKhataNo(jamabandi.get("khewat_no").asText());
        jmKhata.setKastStr(jamabandi.get("kast_str").asText());

        JamabandiHistory history1 = new JamabandiHistory();
        history1.fromJson(getJamabandiByKhasraId(khasraId),user.getId());
        jamabandiHistoryRepository.save(history1);

       JamabandiHistory history = new JamabandiHistory();
       history.fromJson(jamabandi,user.getId());
       jamabandiHistoryRepository.save(history);

       // jmKhasraDetailRepository.save(jmKhasra);
       // jmKhewatDetailRepository.save(jmKhewat);
       // jmKhewatKhataRepository.save(jmKhata);

      //  System.out.println("jmKhasra  "+jmKhasra+" jmKhewat"+jmKhewat+"  jmKhata "+jmKhata);
           jamabandiData.put("statusCode", "1");
           jamabandiData.put("message", "Jamabandi updated successfully");

            return jamabandiData;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
 }


}
