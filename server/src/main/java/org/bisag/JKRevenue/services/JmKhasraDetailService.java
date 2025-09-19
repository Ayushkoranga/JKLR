package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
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
import org.bisag.JKRevenue.utils.TransliterationUtil;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jakarta.persistence.EntityManager;

@Service
public class JmKhasraDetailService {

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    TransliterationUtil transliterationUtil;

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

    // public Map<String, Object> getJamabandi(JsonNode json, User user) {
    // Map<String, Object> response = new HashMap<>();
    // // System.out.println("json "+json);
    // try {
    // int page = json.has("page") ? json.get("page").asInt() : 0;
    // int size = json.has("size") ? json.get("size").asInt() : 10;
    // int draw = json.has("draw") ? json.get("draw").asInt() : 1;
    // String search = json.has("search") ? json.get("search").asText() : "";
    // // String status = json.has("status") ? json.get("status").asText() : "";
    // Long villId = json.get("selectedData").get("village").asLong();
    // // Long villId= 5686L;

    // Set<Role> roles = user.getRoles();
    // ERole userRole = null;

    // for (Role r : roles) {
    // userRole = r.getName();
    // if (userRole.equals(ERole.ROLE_PATWARI)) {
    // villId = user.getVillageId();
    // }
    // }

    // String sortDirection = json.get("sortDirection").asText();
    // String sortField = json.get("sortField").asText();
    // PageRequest pageable = PageRequest.of(page, size,
    // Sort.by(Sort.Direction.fromString(sortDirection), sortField));
    // // boolean checkEmpty = status.isBlank();

    // Page<JamabandiSummaryDto> result =
    // jmKhasraDetailRepository.findAllJamabandi(search, villId, pageable);

    // boolean isMasterAdmin = userRole.equals(ERole.ROLE_MASTER_ADMIN);
    // Map<String, Object> output = null;
    // if (isMasterAdmin) {
    // Map<String, Object> forTransliteration = Map.of(
    // "data", objectMapper.convertValue(result.getContent(), List.class));
    // output = transliterationUtil.transliterationJson(forTransliteration);
    // // System.out.println("OUTPUT: " + output.get("afterData"));
    // }

    // response.put("draw", draw);
    // // response.put("data", result.getContent());
    // response.put("data", isMasterAdmin ? output.get("afterData") :
    // result.getContent());
    // response.put("recordsTotal", result.getTotalElements());
    // response.put("recordsFiltered", result.getTotalElements());
    // response.put("statusCode", "1");

    // } catch (Exception e) {
    // response.put("statusCode", "0");
    // response.put("result", response);
    // e.printStackTrace();
    // }
    // return response;
    // }

    public Map<String, Object> getJamabandi(JsonNode json, User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            Long villId = json.get("selectedData").get("village").asLong();
            JsonNode langNode = json.path("selectedData").path("lang");
            String lang = (langNode.isMissingNode() || langNode.asText().isEmpty()) ? "en_in" : langNode.asText();
            // System.out.println("lang : " + lang);
            String convertTo = "ur_in";
            boolean transrev = "en_in".equals(lang) ? true : false;
            // boolean transrev = json.has("transRev") ? json.get("transRev").asBoolean() :
            // true;

            Set<Role> roles = user.getRoles();
            ERole userRole = null;

            for (Role r : roles) {
                userRole = r.getName();
                if (userRole.equals(ERole.ROLE_PATWARI)) {
                    villId = user.getVillageId();
                }
            }

            PageRequest pageable = PageRequest.of(page, size, Sort.unsorted());

            Page<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search, villId, pageable);

            boolean isMasterAdmin = userRole.equals(ERole.ROLE_MASTER_ADMIN);

            List<Map<String, Object>> modified = new ArrayList<>();
            // if (isMasterAdmin) {
            List<Map<String, Object>> map = objectMapper.convertValue(result.getContent(),
                    new TypeReference<List<Map<String, Object>>>() {
                    });
            modified = processTransliteration(map, convertTo, transrev);
            // }

            response.put("draw", draw);
            // response.put("data", isMasterAdmin ? modified : result.getContent());
            response.put("data", modified);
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

    private List<Map<String, Object>> processTransliteration(List<Map<String, Object>> rows, String convertTo,
            boolean transrev) {

        return rows.stream()
                .map(row -> {
                    Map<String, Object> map = objectMapper.convertValue(row, new TypeReference<Map<String, Object>>() {
                    });

                    String owner = map.get("owner_str") == null ? "" : map.get("owner_str").toString();
                    String cultivator = map.get("kast_str") == null ? "" : map.get("kast_str").toString();
                    String hisOwner = map.get("history_owner_str") == null ? ""
                            : map.get("history_owner_str").toString();
                    String hisCultivator = map.get("history_kast_str") == null ? ""
                            : map.get("history_kast_str").toString();

                    // Transliterate each field safely
                    map.put("owner_str", getSafeTransliteration(owner, convertTo, transrev));
                    map.put("kast_str", getSafeTransliteration(cultivator, convertTo, transrev));
                    map.put("history_owner_str", getSafeTransliteration(hisOwner, convertTo, transrev));
                    map.put("history_kast_str", getSafeTransliteration(hisCultivator, convertTo, transrev));

                    return map;
                })
                .collect(Collectors.toList());
    }

    private String getSafeTransliteration(String text, String lang, boolean transrev) {
        if (text == null || text.isBlank()) {
            return text;
        }
        try {
            Map<String, Object> result = transliterationUtil.transliterationText(text, lang, transrev);
            String afterData = result.get("afterData") == null ? text : result.get("afterData").toString();

            // If API response is quoted JSON string, unquote it safely
            if (afterData.startsWith("\"") && afterData.endsWith("\"")) {
                return new ObjectMapper().readValue(afterData, String.class);
            }

            return afterData;

        } catch (Exception e) {
            e.printStackTrace();
            return text; // fallback to original if anything fails
        }
    }

    public Map<String, Object> getJamabandiCount(User user) {
        try {
            Set<Role> roles = user.getRoles();
            ERole userRole = null;
            List<Long> villages = new ArrayList<>();

            for (Role r : roles) {
                userRole = r.getName();
                if (userRole.equals(ERole.ROLE_TEHSILDAR) || userRole.equals(ERole.ROLE_NAIB_TEHSILDAR)) {
                    villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
                } else if (userRole.equals(ERole.ROLE_PATWARI)) {
                    villages = Collections.singletonList(user.getVillageId());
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
            System.out.println("jamabandiByKhasra " + jamabandiNode);
            return jamabandiNode;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting data");
        }
    }

    public Map<String, String> updateJamabandi(JsonNode json, User user) {
        Map<String, String> jamabandiData = new HashMap<>();

        // System.out.println("jason " + json);
        try {
            JsonNode jamabandi = json.path("jamabandi");

            // Extract common fields (avoid repeated .path() calls)
            String khasraId = jamabandi.path("khasraId").asText();
            String khewatId = jamabandi.path("khewatId").asText();
            String khataId = jamabandi.path("khataId").asText();
            String mutId = jamabandi.path("selectedMutationType").asText();
            // String soilId = jamabandi.path("selectedSoilType").asText();

            String status = jamabandi.path("action").asText();
            String remark = jamabandi.path("remark").asText();

          
            // Fetch entities once
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
            JmKhewatDetail jmKhewat = jmKhewatDetailService.findByKhewatId(khewatId);
            JmKhewatKhata jmKhata = jmKhewatKhataService.findByKhKhataId(khataId);
            List<JmMutationDetail> khasraMutations = jmMutationDetailRepository.findByKhasraId(khasraId);
            // JmSoilDetail jmSoilDet = jmSoilDetailRepository.findByKhasraId(khasraId);

            // ✅ Update Khasra
            if (!jmKhasra.getKhasraNo().trim().equals(jamabandi.path("khasraNo").asText().trim()))
                jmKhasra.setOldKhasraNo(jmKhasra.getKhasraNo());

            jmKhasra.setKhasraNo(jamabandi.path("khasraNo").asText());
            jmKhasra.setStatus(status);

            // ✅ Update Khewat
            if (!jmKhewat.getOldKhewatNo().trim().equals(jamabandi.path("khewatNo").asText().trim()))
                jmKhewat.setOldKhewatNo(jmKhewat.getKhewatNo());
            jmKhewat.setKhewatNo(jamabandi.path("khewatNo").asText());
            jmKhewat.setOwnerStr(jamabandi.path("ownerStr").asText());

            // ✅ Update Khata
            if (!jmKhata.getKhataNo().trim().equals(jamabandi.path("khataNo").asText().trim()))
                jmKhata.setOldKhataNo(jmKhata.getKhataNo());
            jmKhata.setKhataNo(jamabandi.path("khataNo").asText());
            jmKhata.setKastStr(jamabandi.path("kastStr").asText());

            // ✅ Update existing mutations (set type)
            khasraMutations.forEach(mut -> mut.setMutType(mutId));

            // ✅ Update mutation details & collect numbers
            List<String> mutNumbers = new ArrayList<>();
            List<JmMutationDetail> updatedMutations = new ArrayList<>();
            for (JsonNode mtDet : jamabandi.path("mutationDetails")) {
                JmMutationDetail jmMutDet = mutationDetailRepository.findByMutdtlId(mtDet.path("mutdtl_id").asText());
                if (jmMutDet != null) {
                    String mutNo = mtDet.path("mut_no").asText();
                    jmMutDet.setMutNo(mutNo);
                    updatedMutations.add(jmMutDet);
                    mutNumbers.add(mutNo);
                }
            }

          //  System.out.println("mutt   "+jamabandi.path("mutationDetails"));

            String mutJson = new ObjectMapper().writeValueAsString(jamabandi.path("mutationDetails"));

            // ✅ Update Soil
            List<String> soilTypes = new ArrayList<>();
            List<JmSoilDetail> updatedSoilDet = new ArrayList<>();
            for (JsonNode slDt : jamabandi.path("selectedSoilType")) {

                Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository.findById(slDt.get("soildetid").asText());

                if (jmSoilDet != null) {

                    BigDecimal kanal = new BigDecimal(slDt.path("area_kanal").asText("0"));
                    BigDecimal marla = new BigDecimal(slDt.path("area_marla").asText("0"));

                    // Convert everything to Marla first (1 Kanal = 20 Marla)
                    BigDecimal totalMarla = kanal.multiply(new BigDecimal("20")).add(marla);

                    // Convert Marla to Sq Ft (1 Marla = 272.25 sq ft)
                    BigDecimal marlaToSqFt = new BigDecimal("272.25");
                    BigDecimal totalSqFt = totalMarla.multiply(marlaToSqFt);

                    // System.out.println("Total Kanal + Marla in Sq Ft: " + kanal);

                    jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                    jmSoilDet.get().setAreaKanal(kanal);
                    jmSoilDet.get().setAreaMarla(marla);
                    jmSoilDet.get().setAreaSqft(totalSqFt);

                    updatedSoilDet.add(jmSoilDet.get());

                    Optional<JkSoilTyp> jkSoilTyp = jkSoilTypRepository.findById(slDt.get("soil_id").asText());
                    soilTypes.add(jkSoilTyp.get().getSoilNameE());

                }

            }

            String soilJson = new ObjectMapper().writeValueAsString(jamabandi.path("selectedSoilType"));

            // System.out.println("soilJson "+soilJson);

            // ✅ Save History (before update if there is no record in history)
            List<JamabandiHistory> jmHis =
            jamabandiHistoryRepository.findByKhasraId(khasraId);
            if (jmHis.isEmpty()) {
            jamabandiHistoryRepository.save(
            createHistoryFromJson(getJamabandiByKhasraId(khasraId), 0L));
            }

            // ✅ Save all entities
            jmKhewatDetailRepository.save(jmKhewat);
            jmKhewatKhataRepository.save(jmKhata);
            //jmSoilDetailRepository.save(jmSoilDet);
            mutationDetailRepository.saveAll(updatedMutations);
            mutationDetailRepository.saveAll(khasraMutations);
            jmSoilDetailRepository.saveAll(updatedSoilDet);

            List<JmSoilDetail> jmSoDet = jmSoilDetailRepository.findByKhasraId(khasraId);
            BigDecimal totalKanal = jmSoDet.stream()
                    .map(JmSoilDetail::getAreaKanal)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalMarla = jmSoDet.stream()
                    .map(JmSoilDetail::getAreaMarla)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            jmKhasra.setAreaKanal(totalKanal);
            jmKhasra.setAreaMarla(totalMarla);
             jmKhasraDetailRepository.save(jmKhasra);

            Optional<JkMutation> jkMutDtl = jkMutationRepository.findById(mutId);
            ObjectNode hisJson = new ObjectMapper().createObjectNode()
                    .put("id", khasraId)
                    .put("khewat_no", jamabandi.path("khewatNo").asText())
                    .put("old_khewat_no", jmKhewat.getKhewatNo())
                    .put("owner_str", jamabandi.path("ownerStr").asText())
                    .put("khata_no", jamabandi.path("khataNo").asText())
                    .put("old_khata_no", jmKhata.getKhataNo())
                    .put("kast_str", jamabandi.path("kastStr").asText())
                    .put("khasra_no", jamabandi.path("khasraNo").asText())
                    .put("old_khasra_no", jmKhasra.getKhasraNo())
                    .put("area_kanal", totalKanal)
                    .put("area_marla", totalMarla)
                    .put("qism_zameen", String.join(",", soilTypes))
                    //.put("soil_typ_id_list", soilId)
                    .put("mutdtl_id", mutId)
                    .put("mutation_no_list", String.join(",", mutNumbers))
                    .put("mutation_type_list", !jkMutDtl.isEmpty() ? jkMutDtl.get().getMutTypeE() : "")
                    .put("khewatId", khewatId)
                    .put("khataId", khataId)
                    .put("action", status)
                    .put("remark", remark)
                    .put("soilJson", soilJson)
                    .put("mutJson", mutJson)
                    .put("updatedBy", user.getId());

            jamabandiHistoryRepository.save(createHistoryFromJson(hisJson,
            user.getId()));

               if (status.equals("JAMABANDI_REJECTED")) {
            setOriginalState(khasraId, khewatId, khataId, status);
             }

            // System.out.println("kanalSum " + totalKanal + " marlaSum " + totalMarla);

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

    private void setOriginalState(String khasraId, String khewatId, String khataId, String status)
            throws JsonMappingException, JsonProcessingException {
        Map<String, Object> jamabandiData = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        List<JamabandiHistory> firstHistory = jamabandiHistoryRepository.findFirstEntryByKhasrId(khasraId);

        JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
        JmKhewatDetail jmKhewat = jmKhewatDetailService.findByKhewatId(khewatId);
        JmKhewatKhata jmKhata = jmKhewatKhataService.findByKhKhataId(khataId);
        List<JmMutationDetail> khasraMutations = jmMutationDetailRepository.findByKhasraId(khasraId);
        // fetch the last history record for this khasra

        // rollback khasra
        jmKhasra.setKhasraNo(firstHistory.get(0).getKhasra_no());
        jmKhasra.setOldKhasraNo(firstHistory.get(0).getOld_khasra_no());
        // jmKhasra.setAreaKanal(firstHistory.get(0).getArea_kanal());
        // jmKhasra.setAreaMarla(firstHistory.getAreaMarla());
        jmKhasra.setStatus(status);

        // rollback khewat
        jmKhewat.setKhewatNo(firstHistory.get(0).getKhewat_no());
        jmKhewat.setOldKhewatNo(firstHistory.get(0).getOld_khewat_no());
        jmKhewat.setOwnerStr(firstHistory.get(0).getOwner_str());

        // rollback khata
        jmKhata.setKhataNo(firstHistory.get(0).getKhata_no());
        jmKhata.setOldKhataNo(firstHistory.get(0).getOld_khata_no());
        jmKhata.setKastStr(firstHistory.get(0).getKast_str());

        // rollback mutations (if you stored them in history)
        JsonNode mutationJson = mapper.readTree(firstHistory.get(0).getMutJson());

        List<JmMutationDetail> updatedMutations = new ArrayList<>();
        for (JsonNode mtDet : mutationJson) {
            JmMutationDetail jmMutDet = mutationDetailRepository.findByMutdtlId(mtDet.path("mutdtl_id").asText());
            if (jmMutDet != null) {
                String mutNo = mtDet.path("mut_no").asText();
                jmMutDet.setMutNo(mutNo);
                updatedMutations.add(jmMutDet);

            }
        }

      // System.out.println("updatedMutations  " + updatedMutations);

        // rollback soils (if you stored them in history)
        JsonNode soilJson = mapper.readTree(firstHistory.get(0).getSoilJson());
        List<JmSoilDetail> updatedSoilDet = new ArrayList<>();
        for (JsonNode slDt : soilJson) {

            Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository.findById(slDt.get("soildetid").asText());

            if (jmSoilDet != null) {

                BigDecimal kanal = new BigDecimal(slDt.path("area_kanal").asText("0"));
                BigDecimal marla = new BigDecimal(slDt.path("area_marla").asText("0"));

                // Convert everything to Marla first (1 Kanal = 20 Marla)
                BigDecimal totalMarla = kanal.multiply(new BigDecimal("20")).add(marla);

                // Convert Marla to Sq Ft (1 Marla = 272.25 sq ft)
                BigDecimal marlaToSqFt = new BigDecimal("272.25");
                BigDecimal totalSqFt = totalMarla.multiply(marlaToSqFt);

                // System.out.println("Total Kanal + Marla in Sq Ft: " + kanal);

                jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                jmSoilDet.get().setAreaKanal(kanal);
                jmSoilDet.get().setAreaMarla(marla);
                jmSoilDet.get().setAreaSqft(totalSqFt);

                updatedSoilDet.add(jmSoilDet.get());

            }
        }

      //  System.out.println("updatedSoilDet  " + updatedSoilDet);

        // save rolled back state
        jmKhasraDetailRepository.save(jmKhasra);
        jmKhewatDetailRepository.save(jmKhewat);
        jmKhewatKhataRepository.save(jmKhata);
        mutationDetailRepository.saveAll(updatedMutations);
        mutationDetailRepository.saveAll(khasraMutations);
        jmSoilDetailRepository.saveAll(updatedSoilDet);

        jamabandiData.put("statusCode", "1");
        jamabandiData.put("message", "Jamabandi rolled back to original state after rejection");

      //  return jamabandiData;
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

    public Map<String, Object> getJamabandiByKhasra(JsonNode json) {
        try {

            String khasraId = json.get("param").get("khasraId").asText();
            // String soilTypeId = json.get("param").get("soilTypeId").asText();

            Map<String, Object> jamabandi = new HashMap<>();
            Map<String, Object> khasra = jmKhasraDetailRepository.getDataByKhasraId(khasraId);
            List<Map<String, Object>> khewat = jmKhewatDetailRepository
                    .getDataByKhewatId(khasra.get("khewat_id").toString());
            List<Map<String, Object>> khata = jmKhewatKhataRepository
                    .getDataByKhKhataId(khasra.get("kh_khata_id").toString());
            List<JamabandiHistoryDto> clarification = jamabandiHistoryRepository.getClarificationByKhasraId(khasraId);
            List<Map<String, Object>> mutDetail = mutationDetailRepository.getDataByKhasraId(khasraId);

            // System.out.println("khasraId " + khasraId);
            Map<String, Object> mutation = new HashMap<>();
            if (!mutDetail.isEmpty()) {
                mutation = jkMutationRepository.getDataByMutId(mutDetail.get(0).get("mut_type").toString());
            }

            khata = processTransliteration(khata, "ur_in", true);
            khewat = processTransliteration(khewat, "ur_in", true);

            List<Map<String, Object>> soilType = jkSoilTypRepository.getSoilType(khasraId);

            jamabandi.put("khasra", khasra);
            jamabandi.put("khewat", khewat.get(0));
            jamabandi.put("khata", khata.get(0));
            jamabandi.put("mutationDetail", mutDetail);
            jamabandi.put("mutation", mutation);
            // jamabandi.put("soilDetail", soilDetail);
            jamabandi.put("soilType", soilType);
            jamabandi.put("clarification", clarification);
            // System.out.println("jamabandiByKhasra "+jamabandiNode);
            return jamabandi;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting data");
        }
    }

    public List<Map<String, Object>> getKhasraByKhataByVillage(Long villageID, String khasraId) {
        try {
            List<Map<String, Object>> khataDtls = jmKhasraDetailRepository.getKhasraByVillage(villageID, khasraId);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khasra");
        }
    }

    public Map<String, String> insertKhasraRecord(JsonNode json, User user, String newKhKahataID) {
        Map<String, String> khasraMap = new HashMap<>();

        try {
            JsonNode khasraNode = json.path("mutation");

            String khewatPeriod = jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
                    khasraNode.path("old_khewat_id").asText(),
                    new BigDecimal(khasraNode.path("village_id").asText("0"))).get(0).getKhewatPeriod();

            JmKhasraDetail jmKhasraDetail = JmKhasraDetail.builder()
                    .khewatId(khasraNode.path("old_khewat_id").asText())
                    .khKhataId(newKhKahataID)
                    .khasraNo(khasraNode.path("new_khasra_no").asText())
                    .oldKhasraNo(khasraNode.path("old_khasra_no").asText())
                    .areaKanal(new BigDecimal(khasraNode.path("area_kanal").asText("0")))
                    .areaMarla(new BigDecimal(khasraNode.path("area_marla").asText("0")))
                    .createBy(user.getId().toString())
                    .updateBy(user.getId().toString())
                    .khewatPeriod(khewatPeriod)
                    .villageId(new BigDecimal(khasraNode.path("village_id").asText("0")))
                    .status("JAMABANDI_SUBMITTED")
                    .build();

            jmKhasraDetailRepository.save(jmKhasraDetail);

            khasraMap.put("message", "Khasra Created Successfully!");
            khasraMap.put("newKhKhataId", newKhKahataID);
            khasraMap.put("newKhasraId", jmKhasraDetail.getKhasraId());
            khasraMap.put("statusCode", "1");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khasra: " + ex.getMessage(), ex);
        }

        return khasraMap;
    }

}
