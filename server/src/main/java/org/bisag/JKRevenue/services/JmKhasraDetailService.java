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
import com.fasterxml.jackson.databind.node.ObjectNode;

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
    JmMutationDetailRepository jmMutationDetailRepository;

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
        JsonNode mutationDetail = jamabandi.path("mutationDetail");
        JsonNode soilType = jamabandi.path("soilType");

        // System.out.println("khasraId "+khasraId);

        String khasraId = khasra.path("khasra_id").asText();
        String khewatId = khewat.path("khewat_id").asText();
        String khataId = khata.path("kh_khata_id").asText();
        String mutId = mutation.path("mut_id").asText();
        String soilId = soilType.path("soil_id").asText();

        String status = jamabandi.path("action").asText();
        String remark = jamabandi.path("remark").asText();

        try {
            // Fetch entities
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
            JmKhewatDetail jmKhewat = jmKhewatDetailService.findByKhewatId(khewatId);
            JmKhewatKhata jmKhata = jmKhewatKhataService.findByKhKhataId(khataId);
            // JkMutation jkMut = jkMutationRepository.findByMutId(mutId);
            // JkSoilTyp jkSoilTyp = jkSoilTypRepository.findBySoilId(soilId);
            List<JmMutationDetail> jkMutDet = jmMutationDetailRepository.findByKhasraId(khasraId);
            JmSoilDetail jmSoilDet = jmSoilDetailRepository.findByKhasraId(khasraId);

            // Update fields in one place
            jmKhasra.setKhasraNo(khasra.path("khasra_no").asText());
            jmKhasra.setAreaKanal(new BigDecimal(khasra.path("area_kanal").asText("0")));
            jmKhasra.setAreaMarla(new BigDecimal(khasra.path("area_marla").asText("0")));
            jmKhasra.setStatus(status);

            jmKhewat.setKhewatNo(khewat.path("khewat_no").asText());
            jmKhewat.setOwnerStr(khewat.path("owner_str").asText());

            jmKhata.setKhataNo(khata.path("khata_no").asText());
            jmKhata.setKastStr(khata.path("kast_str").asText());

            // jkMut.setMutTypeU(mutation.path("mut_type_u").asText());

            List<JmMutationDetail> updatedMutType = new ArrayList<>();
            for (JmMutationDetail jmMDet : jkMutDet) {
                jmMDet.setMutType(mutId);
                updatedMutType.add(jmMDet);
            }

            List<JmMutationDetail> updatedList = new ArrayList<>();
            List<String> mutNumbers = new ArrayList<>();
            for (JsonNode mtDet : mutationDetail) {
                String id = mtDet.path("mutdtl_id").asText(); // adjust type if it's String
                JmMutationDetail jmMutDet = mutationDetailRepository.findByMutdtlId(id);

                if (jmMutDet != null) {
                    String mutNo = mtDet.path("mut_no").asText(); // use asText() not toString()
                    jmMutDet.setMutNo(mutNo);

                    updatedList.add(jmMutDet);
                    mutNumbers.add(mutNo);
                }
            }

            // build comma-separated string
            String mutString = String.join(",", mutNumbers);

            // System.out.println("Comma separated mut_no values: " + mutString);
            // jkSoilTyp.setSoilNameU(soilType.path("soil_name_u").asText());
            jmSoilDet.setSoilTypId(soilId);

            // Create history records (using helper method)
            if (status.equals("Updated"))
                jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khasraId),
                        0L));

            ObjectMapper mapper = new ObjectMapper();
            ObjectNode hisJson = mapper.createObjectNode();

            hisJson.put("khasraId", khasraId);
            hisJson.put("khewat_no", khewat.path("khewat_no").asText());
            hisJson.put("old_khewat_no", jmKhewat.getKhewatNo());
            // hisJson.put("taraf_patti_nm", status);
            hisJson.put("owner_str", khewat.path("owner_str").asText());
            hisJson.put("khata_no", khata.path("khata_no").asText());
            hisJson.put("kast_str", khata.path("kast_str").asText());
            hisJson.put("khasra_no", khasra.path("khasra_no").asText());
            hisJson.put("old_khasra_no", jmKhasra.getKhasraNo());
            // hisJson.put("khet_name", status);
            hisJson.put("area_kanal", khasra.path("area_kanal").asText("0"));
            hisJson.put("area_marla", khasra.path("area_marla").asText("0"));
            hisJson.put("qism_zameen", soilType.path("soil_name_u").asText());
            hisJson.put("soil_typ_id_list", soilId);
            // hisJson.put("irrigation_source", status);
            // hisJson.put("irr_typ_id_list", status);
            hisJson.put("mutation_no_list", mutString);
            hisJson.put("mutation_type_list", mutation.path("mut_type_u").asText());
            hisJson.put("khewatId", khewatId);
            hisJson.put("khataId", khataId);
            hisJson.put("status", status);
            hisJson.put("remark", remark);
            hisJson.put("updatedBy", user.getId());

            jamabandiHistoryRepository.save(createHistoryFromJson(hisJson,
                    user.getId()));

            // Detach entities so they are not auto-updated in main table
            entityManager.detach(jmKhasra);
            entityManager.detach(jmKhewat);
            entityManager.detach(jmKhata);
            // entityManager.detach(updatedList);
            // entityManager.detach(updatedMutType);

            jmKhasraDetailRepository.save(jmKhasra);
            jmKhewatDetailRepository.save(jmKhewat);
            jmKhewatKhataRepository.save(jmKhata);
            jmSoilDetailRepository.save(jmSoilDet);
            mutationDetailRepository.saveAll(updatedList);
            mutationDetailRepository.saveAll(updatedMutType);

            // jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khasraId),
            // user.getId()));

            jamabandiData.put("statusCode", "1");
            jamabandiData.put("message", "Jamabandi updated successfully");
        } catch (Exception ex) {
            ex.printStackTrace();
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

            System.out.println("khasraId  " + khasraId);
            Map<String, Object> mutation = new HashMap<>();
            if (!mutDetail.isEmpty()) {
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
