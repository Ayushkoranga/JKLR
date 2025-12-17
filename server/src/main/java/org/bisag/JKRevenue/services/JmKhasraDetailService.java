package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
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
import org.bisag.JKRevenue.models.enums.JamabandiStatus;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.jamabandi.JmMutationDetail;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.bisag.JKRevenue.repository.BacklogMutationRepository;
import org.bisag.JKRevenue.repository.JamabandiHistoryRepository;
import org.bisag.JKRevenue.repository.JkMutationRepository;
import org.bisag.JKRevenue.repository.JkSoilTypRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.bisag.JKRevenue.repository.JmMutationDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.bisag.JKRevenue.repository.MutationSoilDetailRepository;
import org.bisag.JKRevenue.repository.UserRepository;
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

    @Autowired
    UserRepository userRepository;

     @Autowired
    MutationSoilDetailRepository mutationSoilDetailRepository;

    @Autowired
    BacklogMutationRepository backlogMutationRepository;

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

            // System.out.println("json " + json);
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";

            Long villId = json.get("selectedData").get("village").asLong();
            String khewatId = json.get("selectedData").get("khewat").asText();
            String khataId = json.get("selectedData").get("khata").asText();
            String khasraId = json.get("selectedData").get("khasra").asText();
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

            List<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search, villId, khewatId,
                    khataId, khasraId);

            boolean isMasterAdmin = userRole.equals(ERole.ROLE_MASTER_ADMIN);

            List<Map<String, Object>> modified = new ArrayList<>();
            // if (isMasterAdmin) {
            List<Map<String, Object>> map = objectMapper.convertValue(result,
                    new TypeReference<List<Map<String, Object>>>() {
                    });
            modified = processTransliteration(map, convertTo, transrev);
            // }

            response.put("draw", draw);
            // response.put("data", isMasterAdmin ? modified : result.getContent());
            response.put("data", modified);
            response.put("recordsTotal", result.size());
            response.put("recordsFiltered", result.size());
            response.put("statusCode", "1");

        } catch (Exception e) {
            response.put("statusCode", "0");
            response.put("result", response);
            System.out.println(e);
           // e.printStackTrace();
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
                    String patti = map.get("taraf_patti_nm") == null ? ""
                            : map.get("taraf_patti_nm").toString();

                    // Transliterate each field safely
                    map.put("owner_str", getSafeTransliteration(owner, convertTo, transrev));
                    map.put("kast_str", getSafeTransliteration(cultivator, convertTo, transrev));
                    map.put("history_owner_str", getSafeTransliteration(hisOwner, convertTo, transrev));
                    map.put("history_kast_str", getSafeTransliteration(hisCultivator, convertTo, transrev));
                    map.put("taraf_patti_nm", getSafeTransliteration(patti, convertTo, transrev));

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
            // System.out.println("jamabandiByKhasra " + jamabandiNode);
            return jamabandiNode;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting data");
        }
    }

    public Map<String, String> updateOrRollbackJamabandi(JsonNode json, User user) {
        Map<String, String> jamabandiData = new HashMap<>();
        ObjectMapper mapper = new ObjectMapper();

        try {
            JsonNode jamabandi = json.path("jamabandi");

            String khasraId = jamabandi.path("khasraId").asText();
            String khewatId = jamabandi.path("khewatId").asText();
            String khataId = jamabandi.path("khataId").asText();
            String status = jamabandi.path("action").asText();
            String remark = jamabandi.path("remark").asText();

            // Fetch entities
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
            JmKhewatDetail jmKhewat = jmKhewatDetailService.findByKhewatId(khewatId);
            JmKhewatKhata jmKhata = jmKhewatKhataService.findByKhKhataId(khataId);
            // List<JmMutationDetail> khasraMutations =
            // jmMutationDetailRepository.findByKhasraId(khasraId);

         //   User userData = userRepository.findById(user.getId()).get();

            List<JmMutationDetail> updatedMutations = new ArrayList<>();
            List<String> mutNumbers = new ArrayList<>();
            List<String> mutTypeList = new ArrayList<>();

            List<String> soilTypes = new ArrayList<>();
            List<JmSoilDetail> updatedSoilDet = new ArrayList<>();

            // ✅ Save history before any update (if not exists)
            List<JamabandiHistory> existingHistory = jamabandiHistoryRepository.findByKhasraId(khasraId);
            if (existingHistory.isEmpty()) {
                jamabandiHistoryRepository
                        .save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), 0L, "", "", ""));
            }

            // Decide if rollback or normal update
            if ("JAMABANDI_REJECTED".equals(status)) {

                jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), user.getId(),status, remark, user.getName()));
                // Rollback from first history
                List<JamabandiHistory> firstHistory = jamabandiHistoryRepository.findFirstEntryByKhasrId(khasraId);
                JsonNode mutationJson = mapper.readTree(firstHistory.get(0).getMutJson());
                JsonNode soilJson = mapper.readTree(firstHistory.get(0).getSoilJson());

                // rollback Khasra
                jmKhasra.setKhasraNo(firstHistory.get(0).getKhasra_no());
                jmKhasra.setOldKhasraNo(firstHistory.get(0).getOld_khasra_no());
                jmKhasra.setStatus(status);

                // rollback Khewat
                jmKhewat.setKhewatNo(firstHistory.get(0).getKhewat_no());
                jmKhewat.setOldKhewatNo(firstHistory.get(0).getOld_khewat_no());
                jmKhewat.setOwnerStr(firstHistory.get(0).getOwner_str());
                jmKhewat.setTarafPattiNm(firstHistory.get(0).getTaraf_patti_nm());
              //  jmKhewat.setKhewatRemark(remark);
                jmKhewat.setStatus("");

                // rollback Khata
                jmKhata.setKhataNo(firstHistory.get(0).getKhata_no());
                jmKhata.setOldKhataNo(firstHistory.get(0).getOld_khata_no());
                jmKhata.setKastStr(firstHistory.get(0).getKast_str());

                // rollback mutations
                for (JsonNode mtDet : mutationJson) {
                    JmMutationDetail jmMutDet = mutationDetailRepository
                            .findByMutdtlId(mtDet.path("mutdtl_id").asText());
                    if (jmMutDet != null) {
                        jmMutDet.setMutNo(mtDet.path("mut_no").asText());
                        jmMutDet.setMutType(mtDet.path("mut_type").asText());
                        updatedMutations.add(jmMutDet);

                        mutNumbers.add(mtDet.path("mut_no").asText());
                        mutTypeList.add(mtDet.path("mut_type_e").asText());
                    }
                }

                // rollback soils
                for (JsonNode slDt : soilJson) {
                    Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository.findById(slDt.get("soildetid").asText());
                    if (jmSoilDet.isPresent()) {
                        BigDecimal kanal = new BigDecimal(slDt.path("area_kanal").asText("0"));
                        BigDecimal marla = new BigDecimal(slDt.path("area_marla").asText("0"));
                        BigDecimal totalSqFt = kanal.multiply(new BigDecimal("20")).add(marla)
                                .multiply(new BigDecimal("272"));

                        jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                        jmSoilDet.get().setAreaKanal(kanal);
                        jmSoilDet.get().setAreaMarla(marla);
                        jmSoilDet.get().setAreaSqft(totalSqFt);

                        updatedSoilDet.add(jmSoilDet.get());

                        Optional<JkSoilTyp> jkSoilTyp = jkSoilTypRepository.findById(slDt.get("soil_id").asText());
                        soilTypes.add(jkSoilTyp.get().getSoilNameE());
                    }
                }

            } else {

                if (!jmKhasra.getKhasraNo().trim().equals(jamabandi.path("khasraNo").asText().trim())) {
                    boolean isKhasraExist = jmKhasraDetailRepository.checkKhasraInVillage(jmKhasra.getVillageId(),
                            jamabandi.path("khasraNo").asText().trim());
                    if (isKhasraExist) {
                        jamabandiData.put("statusCode", "2");
                        jamabandiData.put("message", "Khasra no already Exist in this village");
                        return jamabandiData;
                    }
                    jmKhasra.setOldKhasraNo(jmKhasra.getKhasraNo());
                }

                jmKhasra.setKhasraNo(jamabandi.path("khasraNo").asText());
                jmKhasra.setStatus(status);

                if (!jmKhewat.getKhewatNo().trim().equals(jamabandi.path("khewatNo").asText().trim())) {

                    boolean isKhewatExist = jmKhewatDetailRepository.checkExistingKhewatInVillage(
                            jmKhewat.getVillageId(), jamabandi.path("khewatNo").asText().trim());
                    if (isKhewatExist) {
                        jamabandiData.put("statusCode", "2");
                        jamabandiData.put("message", "Khewat no. already Exist in this village");
                        return jamabandiData;
                    }

                    jmKhewat.setOldKhewatNo(jmKhewat.getKhewatNo());
                }

                jmKhewat.setKhewatNo(jamabandi.path("khewatNo").asText());
                jmKhewat.setOwnerStr(jamabandi.path("ownerStr").asText());
                jmKhewat.setTarafPattiNm(jamabandi.path("patti").asText());
              //  jmKhewat.setKhewatRemark(remark);
                String khewatStatus=status!="JAMABANDI_APPROVED" ? String.valueOf(JamabandiStatus.JAMABANDI_UNDER_PROCESS) : "";  
                jmKhewat.setStatus(khewatStatus);

                if (!jmKhata.getKhataNo().trim().equals(jamabandi.path("khataNo").asText().trim())) {
                    boolean isKhataExist = jmKhewatKhataRepository.checkKhataInVillage(jmKhata.getVillageId(),
                            jamabandi.path("khataNo").asText().trim());
                    if (isKhataExist) {
                        jamabandiData.put("statusCode", "2");
                        jamabandiData.put("message", "Khata no. already Exist in this village");
                        return jamabandiData;
                    }
                    jmKhata.setOldKhataNo(jmKhata.getKhataNo());
                }

                jmKhata.setKhataNo(jamabandi.path("khataNo").asText());
                jmKhata.setKastStr(jamabandi.path("kastStr").asText());

                // Update mutations
                for (JsonNode mtDet : jamabandi.path("selectedMutationType")) {
                    JmMutationDetail jmMutDet = mutationDetailRepository
                            .findByMutdtlId(mtDet.path("mutdtl_id").asText());
                    if (jmMutDet != null) {
                        jmMutDet.setMutNo(mtDet.path("mut_no").asText());
                        jmMutDet.setMutType(mtDet.path("mut_type").asText());
                        updatedMutations.add(jmMutDet);

                        mutNumbers.add(mtDet.path("mut_no").asText());
                        mutTypeList.add(mtDet.path("mut_type_e").asText());
                    }
                }

                // Update soils
                for (JsonNode slDt : jamabandi.path("selectedSoilType")) {
                    Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository.findById(slDt.get("soildetid").asText());
                    if (jmSoilDet.isPresent()) {
                        BigDecimal kanal = new BigDecimal(slDt.path("area_kanal").asText("0"));
                        BigDecimal marla = new BigDecimal(slDt.path("area_marla").asText("0"));
                        BigDecimal totalSqFt = kanal.multiply(new BigDecimal("20")).add(marla)
                                .multiply(new BigDecimal("272"));

                        jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                        jmSoilDet.get().setAreaKanal(kanal);
                        jmSoilDet.get().setAreaMarla(marla);
                        jmSoilDet.get().setAreaSqft(totalSqFt);

                        updatedSoilDet.add(jmSoilDet.get());

                        Optional<JkSoilTyp> jkSoilTyp = jkSoilTypRepository.findById(slDt.get("soil_id").asText());
                        soilTypes.add(jkSoilTyp.get().getSoilNameE());
                    }
                }
            }

            // Save entities
            jmKhasraDetailRepository.save(jmKhasra);
            jmKhewatDetailRepository.save(jmKhewat);
            jmKhewatKhataRepository.save(jmKhata);
            mutationDetailRepository.saveAll(updatedMutations);
            jmSoilDetailRepository.saveAll(updatedSoilDet);

            // Recalculate totals
            List<JmSoilDetail> jmSoDet = jmSoilDetailRepository.findByKhasraId(khasraId);
            BigDecimal totalKanal = jmSoDet.stream().map(JmSoilDetail::getAreaKanal).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalMarla = jmSoDet.stream().map(JmSoilDetail::getAreaMarla).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            jmKhasra.setAreaKanal(totalKanal);
            jmKhasra.setAreaMarla(totalMarla);
            jmKhasraDetailRepository.save(jmKhasra);

            if (!"JAMABANDI_REJECTED".equals(status)) {
                jamabandiHistoryRepository
                        .save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), user.getId(), status, remark,
                                user.getName()));
            }
            // ✅ Save history after update/rollback
            // if(!"JAMABANDI_REJECTED".equals(status)){
            // ObjectNode historyJson = new ObjectMapper().createObjectNode()
            // .put("id", khasraId)
            // .put("khewat_no", jmKhewat.getKhewatNo())
            // .put("old_khewat_no", jmKhewat.getOldKhewatNo())
            // .put("owner_str", jmKhewat.getOwnerStr())
            // .put("khata_no", jmKhata.getKhataNo())
            // .put("old_khata_no", jmKhata.getOldKhataNo())
            // .put("kast_str", jmKhata.getKastStr())
            // .put("khasra_no", jmKhasra.getKhasraNo())
            // .put("old_khasra_no", jmKhasra.getOldKhasraNo())
            // .put("area_kanal", totalKanal)
            // .put("area_marla", totalMarla)
            // .put("khewatId", khewatId)
            // .put("khataId", khataId)
            // .put("action", status)
            // .put("remark", remark)
            // .put("qism_zameen", String.join(",", soilTypes))
            // //.put("soil_typ_id_list", soilId)
            // //.put("mutdtl_id", mutId)
            // .put("mutation_no_list", String.join(",", mutNumbers))
            // .put("mutation_type_list", String.join(",", mutTypeList));
            // // .put("updatedBy", user.getId());

            // // Save mutations & soil JSON in history
            // String mutJson =
            // mapper.writeValueAsString(jamabandi.path("selectedMutationType"));
            // String soilJson =
            // mapper.writeValueAsString(jamabandi.path("selectedSoilType"));
            // historyJson.put("mutJson", mutJson);
            // historyJson.put("soilJson", soilJson);

            // jamabandiHistoryRepository.save(createHistoryFromJson(historyJson,
            // user.getId()));
            // }
            jamabandiData.put("statusCode", "1");
            jamabandiData.put("message", "Jamabandi updated successfully");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error updating/rolling back jamabandi: " + ex.getMessage(), ex);
        }

        return jamabandiData;
    }

    private JamabandiHistory createHistoryFromJson(JsonNode json, Long userId, String status, String remark,
            String updatedByName) {
        JamabandiHistory history = new JamabandiHistory();
        history.fromJson(json, userId, status, remark, updatedByName);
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

            Page<JamabandiHistoryDto> result = jamabandiHistoryRepository.findHistoryByKhasraId(search, khasraId,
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

    // public Map<String, String> insertKhasraRecord(JsonNode json, User user,
    // String newKhKahataID) {
    // Map<String, String> khasraMap = new HashMap<>();

    // try {
    // JsonNode khasraNode = json.path("mutation");

    // String khewatPeriod =
    // jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
    // khasraNode.path("old_khewat_id").asText(),
    // new
    // BigDecimal(khasraNode.path("village_id").asText("0"))).get(0).getKhewatPeriod();

    // String newOwner = khasraNode.path("new_owners").asText();
    // String remark = "Seller Owners: " + newOwner;

    // JmKhasraDetail jmKhasraDetail = JmKhasraDetail.builder()
    // .khewatId(khasraNode.path("old_khewat_id").asText())
    // .khKhataId(newKhKahataID)
    // .khasraNo(khasraNode.path("new_khasra_no").asText())
    // .oldKhasraNo(khasraNode.path("old_khasra_no").asText())
    // .areaKanal(new BigDecimal(khasraNode.path("area_kanal").asText("0")))
    // .areaMarla(new BigDecimal(khasraNode.path("area_marla").asText("0")))
    // .createBy(user.getId().toString())
    // .updateBy(user.getId().toString())
    // .khewatPeriod(khewatPeriod)
    // .khasraRemark(remark)
    // .villageId(new BigDecimal(khasraNode.path("village_id").asText("0")))
    // .status("MUTATION_SUBMITTED")
    // .build();

    // jmKhasraDetailRepository.save(jmKhasraDetail);

    // // update old khasra
    // // Optional<JmKhasraDetail> origKhasra =
    // jmKhasraDetailRepository.findById(khasraNode.path("old_khasra_id").asText());

    // // BigDecimal remainingKanal = new
    // BigDecimal(khasraNode.path("remaining_kanal").asText());
    // // BigDecimal remainingMarla = new
    // BigDecimal(khasraNode.path("remaining_marla").asText());

    // // String first = khasraNode.path("new_khasra_no").asText().split("/")[0];
    // // String newKhasra = String.valueOf(Integer.parseInt(first) + 1);
    // // String updatedKhasra = newKhasra.trim() + "/" +
    // khasraNode.path("old_khasra_no").asText().trim();

    // // origKhasra.get().setKhasraNo(updatedKhasra);
    // // origKhasra.get().setAreaKanal(remainingKanal);
    // // origKhasra.get().setAreaMarla(remainingMarla);
    // // origKhasra.get().setUpdateDate(Calendar.getInstance().getTime());
    // // origKhasra.get().setUpdateBy(user.getId().toString());
    // // jmKhasraDetailRepository.save(origKhasra.get());

    // // System.out.println("origKhasra "+origKhasra);
    // khasraMap.put("message", "Khasra Created Successfully!");
    // khasraMap.put("newKhKhataId", newKhKahataID);
    // khasraMap.put("newKhasraId", jmKhasraDetail.getKhasraId());
    // khasraMap.put("statusCode", "1");

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving khasra: " + ex.getMessage(), ex);
    // }

    // return khasraMap;
    // }

    public Map<String, String> insertKhasraRecord(BacklogMutation mutation, User user, String newKhKahataID) {
        Map<String, String> khasraMap = new HashMap<>();

        try {
            // JsonNode khasraNode = json.path("mutation");

            String khewatId = mutation.getOldKhewatId();
            Long villId = mutation.getVillageId();

            String khewatPeriod = jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
                    khewatId,
                    new BigDecimal(villId)).get(0).getKhewatPeriod();

            String newOwner = mutation.getNewOwners();
            String remark = "Seller Owners: " + newOwner;

            // List<MutationSoilDetail> mutSilDet=mutationSoilDetailRepository.findByMutationId(mutation.getId());

            // List<JmSoilDetail> newSoilDet = new ArrayList<>();
            // for (MutationSoilDetail newSlDt : mutSilDet) {

            //     if (newSlDt!=null) {
            //         BigDecimal newKanal = newSlDt.getAreaKanal();
            //         BigDecimal newMarla = newSlDt.getAreaMarla();
            //         BigDecimal newMarabba = newSlDt.getAreaSqftMarabba();

            //         BigDecimal newTotalSqFt = newKanal.multiply(new BigDecimal("20"))
            //                 .add(newMarla)
            //                 .multiply(new BigDecimal("272"));

            //         JmSoilDetail newSoilAreaData = JmSoilDetail.builder()
            //                 .soilTypId(newSlDt.getSoilTypId())
            //                 .areaKanal(newKanal)
            //                 .areaMarla(newMarla)
            //                 .areaSqft(newTotalSqFt)
            //                 .areaSqftMarabba(newMarabba)
            //                 .villId(new BigDecimal(villId))
            //                 .build();

            //          jmSoilDetailRepository.save(newSoilAreaData);
            //         //newSoilDet.add(newSoilAreaData);

            //     }
            // }

            JmKhasraDetail jmKhasraDetail = JmKhasraDetail.builder()
                    .khewatId(khewatId)
                    .khKhataId(newKhKahataID)
                    .khasraNo(mutation.getNewKhasraNo())
                    .oldKhasraNo(mutation.getOldKhasraNo())
                  // .areaKanal(new BigDecimal(khasraNode.path("area_kanal").asText("0")))
                   //.areaMarla(new BigDecimal(khasraNode.path("area_marla").asText("0")))
                    .createBy(user.getId().toString())
                    .updateBy(user.getId().toString())
                    .khewatPeriod(khewatPeriod)
                    .khasraRemark(remark)
                    .villageId(new BigDecimal(villId))
                    .status("MUTATION_SUBMITTED")
                    .build();

            jmKhasraDetailRepository.save(jmKhasraDetail);

            // System.out.println("origKhasra "+origKhasra);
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

    public List<Map<String, Object>> getDataByKhewatId(String khewatId, String KhataId) {
        try {
            List<Map<String, Object>> khasraDtls = jmKhasraDetailRepository.getDataByKhewatId(khewatId, KhataId);
            return khasraDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khasra");
        }
    }

    public Long getMaxKhasra(Long villId) {
        try {
           
            Long maxKhasra=0L;
            Long mutDet= backlogMutationRepository.getMaxKhasra(villId);
            System.out.println("mutDet "+mutDet);
            if(mutDet!=null){
             maxKhasra=mutDet;
            }else{
               maxKhasra=jmKhasraDetailRepository.getMaxKhasra(villId);
            }

            return maxKhasra;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khasra");
        }
    }

    public JmKhasraDetail getKhasraKhasraId(String khasraId) {
        try {
            JmKhasraDetail data = jmKhasraDetailRepository.findByKhasraId(khasraId);
            return data;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khasra");
        }
    }

}
