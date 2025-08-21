package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.jamabandi.JmMutationDetail;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.repository.JamabandiHistoryRepository;
import org.bisag.JKRevenue.repository.JkMutationRepository;
import org.bisag.JKRevenue.repository.JkSoilTypRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.bisag.JKRevenue.repository.JmMutationDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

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

    @Autowired
    JmMutationDetailRepository mutationDetailRepository;

    @Autowired
    JkMutationRepository jkMutationRepository;

    @Autowired
    JmSoilDetailRepository jmSoilDetailRepository;

    @Autowired
    JkSoilTypRepository jkSoilTypRepository;

    @Autowired
    private EntityManager entityManager;

    public Map<String, Object> getJamabandi(JsonNode json) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            // String status = json.has("status") ? json.get("status").asText() : "";
            Long villId = json.get("selectedData").get("village").asLong();
            // Long villId= 5686L;

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));
            // boolean checkEmpty = status.isBlank();

            // Set<Role> roles = user.getRoles();
            // ERole userRole = null;
            // List<Long> villages = new ArrayList<>();

            // for(Role r:roles){
            // userRole=r.getName();
            // if(userRole.equals(ERole.ROLE_TEHSILDAR)){
            // villages=jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // }
            // }

            Page<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search, villId, pageable);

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
            List<Long> villages = new ArrayList<>();

            for (Role r : roles) {
                userRole = r.getName();
                if (userRole.equals(ERole.ROLE_TEHSILDAR)) {
                    villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
                }
            }
            Map<String, Object> jamabandiCount = jmKhasraDetailRepository.findJamabandiCount(villages);
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

    public JsonNode getJamabandiByKhasraId(String khasraId) {
        try {

            JamabandiSummaryDto jamabandiByKhasra = jmKhasraDetailRepository.findJamabandiByKhasraId(khasraId);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jamabandiNode = mapper.valueToTree(jamabandiByKhasra);
            // System.out.println("jamabandiByKhasra "+jamabandiNode);
            return jamabandiNode;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

    public Map<String, String> updateJamabandi(JsonNode json, User user) {
       
        System.out.println(json);
       
        Map<String, String> jamabandiData = new HashMap<>();

        JsonNode jamabandi = json.path("jamabandi");

        // String khasraId = jamabandi.path("id").asText();
        JsonNode khasra = jamabandi.path("khasra");
        JsonNode khewat = jamabandi.path("khewat");
        JsonNode khata = jamabandi.path("khata");
        JsonNode mutation = jamabandi.path("mutation");
        JsonNode mutationDetail=jamabandi.path("mutationDetail");
        JsonNode soilType=jamabandi.path("soilType");



      //  System.out.println("khasraId  "+khasraId);

        String khasraId = khasra.path("khasra_id").asText();
        String khewatId = khewat.path("khewat_id").asText();
        String khataId = khata.path("kh_khata_id").asText();
        String mutId = mutation.path("mut_id").asText();
        String soilId = soilType.path("soil_id").asText();

        String status = jamabandi.path("action").asText();

        try {
            // Fetch entities
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
            JmKhewatDetail jmKhewat = jmKhewatDetailService.findByKhewatId(khewatId);
            JmKhewatKhata jmKhata = jmKhewatKhataService.findByKhKhataId(khataId);
            JkMutation jkMut=jkMutationRepository.findByMutId(mutId);
            JkSoilTyp jkSoilTyp=jkSoilTypRepository.findBySoilId(soilId);

            // Update fields in one place
            jmKhasra.setKhasraNo(khasra.path("khasra_no").asText());
            jmKhasra.setAreaKanal(new BigDecimal(khasra.path("area_kanal").asText("0")));
            jmKhasra.setAreaMarla(new BigDecimal(khasra.path("area_marla").asText("0")));
            jmKhasra.setStatus(status);

            jmKhewat.setKhewatNo(khewat.path("khewat_no").asText());
            jmKhewat.setOwnerStr(khewat.path("owner_str").asText());

            jmKhata.setKhataNo(khata.path("khewat_no").asText());
            jmKhata.setKastStr(khata.path("kast_str").asText());


            jkMut.setMutTypeU(mutation.path("mut_type_u").asText());

            // for(JsonNode mtDet:mutationDetail){
            //     JmMutationDetail jmMutDet=mutationDetailRepository.findByMutdtlId(mtDet.path("status"));
            // }

            jkSoilTyp.setSoilNameU(soilType.path("soil_name_u").asText());

            // Create history records (using helper method)
            if (status.equals("Updated"))
                jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), 0L));

            jamabandiHistoryRepository.save(createHistoryFromJson(jamabandi, user.getId()));

            // Detach entities so they are not auto-updated in main table
            entityManager.detach(jmKhasra);
            entityManager.detach(jmKhewat);
            entityManager.detach(jmKhata);

            jmKhasraDetailRepository.save(jmKhasra);
            jmKhewatDetailRepository.save(jmKhewat);
            jmKhewatKhataRepository.save(jmKhata);

            jamabandiData.put("statusCode", "1");
            jamabandiData.put("message", "Jamabandi updated successfully");
        } catch (Exception ex) {
            throw new RuntimeException("Error updating jamabandi: " + ex.getMessage(), ex);
        }

        return jamabandiData;
    }

    private JamabandiHistory createHistoryFromJson(JsonNode json, Long userId) {
        JamabandiHistory history = new JamabandiHistory();
        history.fromJson(json, userId);
        return history;
    }

    public Map<String, Object> getHistoryByKhasra(JsonNode json) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            // String status = json.has("status") ? json.get("status").asText() : "";
            String khasraId = json.get("khasraId").asText();
            // Long villId= 5686L;
            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

            Page<JamabandiHistoryDto> result = jmKhasraDetailRepository.findHistoryByKhasraId(search, khasraId,
                    pageable);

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

    public Map<String, Object> getJamabandiByKhasra(String khasraId) {
        try {

            Map<String, Object> jamabandi = new HashMap<>();
            Map<String, Object> khasra = jmKhasraDetailRepository.getDataByKhasraId(khasraId);
            Map<String, Object> khewat = jmKhewatDetailRepository.getDataByKhewatId(khasra.get("khewat_id").toString());
            Map<String, Object> khata = jmKhewatKhataRepository
                    .getDataByKhKhataId(khasra.get("kh_khata_id").toString());
            List<Map<String, Object>> mutDetail = mutationDetailRepository.getDataByKhasraId(khasraId);

            // List<JkMutation> mtList=new ArrayList<>();
            // for(JmMutationDetail mt:mutDetail){

            // JkMutation mutation=jkMutationRepository.findByMutId(mt.getMutType());
            // mtList.add(mutation);

            // }
            Map<String, Object> mutation=new HashMap<>();
            if(!mutDetail.isEmpty()){
            mutation = jkMutationRepository.getDataByMutId(mutDetail.get(0).get("mut_type").toString());
            }
            JmSoilDetail soilDetail = jmSoilDetailRepository.findByKhasraId(khasraId);
            Map<String, Object> soilType = jkSoilTypRepository.getDataBySoilId(soilDetail.getSoilTypId());

            jamabandi.put("khasra", khasra);
            jamabandi.put("khewat", khewat);
            jamabandi.put("khata", khata);
            jamabandi.put("mutationDetail", mutDetail);
            jamabandi.put("mutation", mutation);
            // jamabandi.put("soilDetail", soilDetail);
            jamabandi.put("soilType", soilType);
            // System.out.println("jamabandiByKhasra "+jamabandiNode);
            return jamabandi;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting data");
        }
    }

}
