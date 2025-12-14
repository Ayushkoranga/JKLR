package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.repository.BacklogMutationRepository;
import org.bisag.JKRevenue.repository.JamabandiHistoryRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.bisag.JKRevenue.utils.TransliterationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class JmKhewatKhataService {

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    TransliterationUtil transliterationUtil;

    @Autowired
    JmKhewatKhataRepository khewatKhataRepository;

    @Autowired
    JmKhewatKhataRepository jmKhewatKhataRepository;

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    @Autowired
    JamabandiHistoryRepository jamabandiHistoryRepository;

    @Autowired
    BacklogMutationRepository backlogMutationRepository;

    public JmKhewatKhata findByKhKhataId(String khataId) {
        try {
            // get all districts from the database
            JmKhewatKhata khewatKhata = khewatKhataRepository.findByKhKhataId(khataId);
            return khewatKhata;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<JmKhewatKhata> findAllByKhewatId(String khewatId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAllByKhewatId'");
    }

    public List<Map<String, Object>> getKhataByKhewatByVillage(Long villageID, String khewatId) {
        try {
            List<Map<String, Object>> khataDtls = jmKhewatKhataRepository.getKhewatByVillage(villageID, khewatId);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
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

    private JamabandiHistory createHistoryFromJson(JsonNode json, Long userId, String status, String remark,
            String updatedByName) {
        JamabandiHistory history = new JamabandiHistory();
        history.fromJson(json, userId, status, remark, updatedByName);
        return history;
    }

    // public Map<String, String> insertKhewatKhataRecord(JsonNode json, User user) {
    //     Map<String, String> khKhataMap = new HashMap<>();

    //     try {

    //         JsonNode khKhataNode = json.path("mutation");

    //         List<JamabandiHistory> existingHistory = jamabandiHistoryRepository
    //                 .findByKhasraId(khKhataNode.path("old_khasra_id").asText());
    //         if (existingHistory.isEmpty()) {
    //             jamabandiHistoryRepository
    //                     .save(createHistoryFromJson(getJamabandiByKhasraId(khKhataNode.path("old_khasra_id").asText()),
    //                             0L, "", "", ""));
    //         }

    //         String khewatPeriod = jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
    //                 khKhataNode.path("old_khewat_id").asText(),
    //                 new BigDecimal(khKhataNode.path("village_id").asText("0"))).get(0).getKhewatPeriod();

    //         JmKhewatKhata jmKhewatKhata = JmKhewatKhata.builder()
    //                 .khewatId(khKhataNode.path("old_khewat_id").asText())
    //                 .khataNo(khKhataNode.path("new_khata_no").asText())
    //                 .oldKhataNo(khKhataNode.path("old_khata_no").asText())
    //                 .kastStr(khKhataNode.path("new_owners").asText())
    //                 .createBy(user.getId().toString())
    //                 .createDate(Timestamp.from(Instant.now()))
    //                 .updateBy(user.getId().toString())
    //                 .khewatPeriod(khewatPeriod)
    //                 .villageId(new BigDecimal(khKhataNode.path("village_id").asText("0")))
    //                 .build();

    //         // System.out.println("jmKhewatKhata "+jmKhewatKhata);

    //        JmKhewatKhata saveKhata= jmKhewatKhataRepository.save(jmKhewatKhata);

    //         // update old khata
    //         if(saveKhata!=null && !khKhataNode.path("updation_string").asText().equals("Owner_str")){

    //         Optional<JmKhewatKhata> origKhata = jmKhewatKhataRepository.findById(khKhataNode.path("old_khata_id").asText());

    //         origKhata.get().setKastStr(khKhataNode.path("updated_kast_str").asText());
    //         origKhata.get().setUpdateBy(user.getId().toString());
    //         origKhata.get().setUpdateDate(Timestamp.from(Instant.now()));
    //         jmKhewatKhataRepository.save(origKhata.get());

    //         // System.out.println("origKhata "+origKhata);
    //     }

    //         khKhataMap.put("statusCode", "1");
    //         khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
    //         khKhataMap.put("message", "Khata Created Successfully!");

    //     } catch (Exception ex) {
    //         ex.printStackTrace();
    //         throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
    //     }

    //     return khKhataMap;
    // }


    public Map<String, String> insertKhewatKhataRecord(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {

          //  JsonNode khKhataNode = json.path("mutation");

            // List<JamabandiHistory> existingHistory = jamabandiHistoryRepository
            //         .findByKhasraId(khKhataNode.path("old_khasra_id").asText());
            // if (existingHistory.isEmpty()) {
            //     jamabandiHistoryRepository
            //             .save(createHistoryFromJson(getJamabandiByKhasraId(khKhataNode.path("old_khasra_id").asText()),
            //                     0L, "", "", ""));
            // }

             String convertTo = "ur_in";
           boolean transrev = true;
           List<Map<String, Object>> data = new ArrayList<>();
           Map<String, Object> data2 = new HashMap<>();

          
            String OldKhewatId=mutation.getOldKhewatId();
            String oldKhataId=mutation.getOldKhataId();
            String khewatPeriod = jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
                    OldKhewatId,
                    new BigDecimal(mutation.getVillageId())).get(0).getKhewatPeriod();

            JmKhewatKhata jmKhewatKhata = JmKhewatKhata.builder()
                    .khewatId(OldKhewatId)
                    .khataNo(mutation.getNewKhataNo())
                    .oldKhataNo(mutation.getOldKhataNo())
                    .kastStr(mutation.getNewOwners())
                    .createBy(user.getId().toString())
                    .createDate(Timestamp.from(Instant.now()))
                    .updateBy(user.getId().toString())
                    .khewatPeriod(khewatPeriod)
                    .villageId(new BigDecimal(mutation.getVillageId()))
                    .build();

            // System.out.println("jmKhewatKhata "+jmKhewatKhata);

           JmKhewatKhata saveKhata= jmKhewatKhataRepository.save(jmKhewatKhata);

            // update old khata
            if(saveKhata!=null && !mutation.getUpdateString().equals("Owner_str")){

            JmKhewatKhata origKhata = jmKhewatKhataRepository.findById(oldKhataId).get();

            data2.put("kast_str", origKhata.getKastStr());
            data.add(data2);

            List<Map<String, Object>> modified = processTransliteration(data, convertTo, transrev);

            String updatedKastStr= updateShares(modified.get(0).get("kast_str").toString(),mutation.getUpdatedKastStr());
           // System.out.println("updatedKastStr "+updatedKastStr);

            origKhata.setKastStr(updatedKastStr);
            origKhata.setUpdateBy(user.getId().toString());
            origKhata.setUpdateDate(Timestamp.from(Instant.now()));
            jmKhewatKhataRepository.save(origKhata);

            // System.out.println("origKhata "+origKhata);
        }

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

     public static String updateShares(String original, String edited) {
        Map<String, String> editedMap = parseShares(edited);
        List<String> updatedParts = new ArrayList<>();

        for (Map.Entry<String, String> entry : parseShares(original).entrySet()) {
            String name = entry.getKey();
            String oldShare = entry.getValue();
            String newShare = editedMap.getOrDefault(name, oldShare);
            updatedParts.add(name + " " + newShare);
        }

        return String.join(", ", updatedParts) + " hissa daran";
    }

    private static Map<String, String> parseShares(String input) {
        Map<String, String> map = new LinkedHashMap<>();
        Pattern pattern = Pattern.compile("([^,\\d]+?)\\s+(\\d+/\\d+)");
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            String name = matcher.group(1).trim().toLowerCase();
            String share = matcher.group(2).trim();
            map.put(name, share);
        }
        return map;
    }


    public List<Map<String, Object>> getKhewatKhatadataByKhewatId(Long villageId, String khewatId) {
        try {
            // System.out.println("lang : " + lang);
            String convertTo = "ur_in";
            boolean transrev = true;
            List<Map<String, Object>> khataDtls = jmKhewatKhataRepository.getKhewatKhatadataByKhewatId(villageId,
                    khewatId);

            ObjectMapper mapper = new ObjectMapper();

            String kastJsonString = (String) khataDtls.get(0).get("kastjson");

            List<Map<String, Object>> kastList2 = mapper.readValue(
                    kastJsonString,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> modified = new ArrayList<>();

            List<Map<String, Object>> map = objectMapper.convertValue(kastList2,
                    new TypeReference<List<Map<String, Object>>>() {
                    });
            modified = processTransliteration(map, convertTo, transrev);

            return modified;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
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

    public List<Map<String, Object>> getKhataByKhataId(Long villageId, String khataId) {
        try {
            // System.out.println("lang : " + lang);
            String convertTo = "ur_in";
            boolean transrev = true;
            List<Map<String, Object>> khataDtls = jmKhewatKhataRepository.getKhataByKhataId(villageId,
                    khataId);

            ObjectMapper mapper = new ObjectMapper();

            String kastJsonString = (String) khataDtls.get(0).get("kastjson");
            // System.out.println("khataDtls "+kastJsonString);

            List<Map<String, Object>> kastList2 = mapper.readValue(
                    kastJsonString,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            // System.out.println("kastList2 "+kastList2);

            List<Map<String, Object>> modified = new ArrayList<>();

            // for(Map<String, Object> khData : kastList2){
            List<Map<String, Object>> map = objectMapper.convertValue(kastList2,
                    new TypeReference<List<Map<String, Object>>>() {
                    });
            modified = processTransliteration(map, convertTo, transrev);

            return modified;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

    // public Map<String, String> updateKhata(JsonNode json, User user) {
    //     Map<String, String> khKhataMap = new HashMap<>();

    //     try {
    //         String convertTo = "ur_in";
    //         boolean transrev = true;
    //         List<Map<String, Object>> data = new ArrayList<>();
    //         Map<String, Object> data2 = new HashMap<>();

    //         JsonNode khKhataNode = json.path("mutation");
    //         // System.out.println("khata   "+khKhataNode.path("old_khasra_id").asText());
    //         // List<JamabandiHistory> existingHistory = jamabandiHistoryRepository.findByKhasraId(khKhataNode.path("old_khasra_id").asText());
    //         // if (existingHistory.isEmpty()) {
    //         //     jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khKhataNode.path("old_khasra_id").asText()),0L, "", "", ""));
    //         // }
    //         JmKhewatKhata jmKhata = findByKhKhataId(khKhataNode.path("khata_id").asText());
    //         data2.put("kast_str", jmKhata.getKastStr());
    //         data.add(data2);

    //         List<Map<String, Object>> modified = processTransliteration(data, convertTo, transrev);

    //     //    System.out.println(modified.get(0).get("kast_str"));
    //         String newOwner = khKhataNode.path("new_owners").asText();
    //         String egKastStr = modified.get(0).get("kast_str").toString() + ", " + newOwner;
    //         String remark = "Original Owner: " + khKhataNode.path("kast_str").asText() + "  Inherited To: " + newOwner
    //                 + "  Mutation Date: " + khKhataNode.path("mutation_date").asText();
    //         // System.out.println("egKastStr "+egKastStr);
    //         jmKhata.setKastStr(egKastStr);
    //         jmKhata.setKhataRemarks(remark);
    //         jmKhewatKhataRepository.save(jmKhata);

    //         khKhataMap.put("statusCode", "1");
    //         // khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
    //         khKhataMap.put("message", "Khata Created Successfully!");

    //     } catch (Exception ex) {
    //         ex.printStackTrace();
    //         throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
    //     }

    //     return khKhataMap;
    // }

    public Map<String, String> updateKhata(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {
           String convertTo = "ur_in";
           boolean transrev = true;
           List<Map<String, Object>> data = new ArrayList<>();
           Map<String, Object> data2 = new HashMap<>();

           
            JmKhewatKhata jmKhata = findByKhKhataId(mutation.getOldKhataId());
           data2.put("kast_str", jmKhata.getKastStr());
           data.add(data2);

           List<Map<String, Object>> modified = processTransliteration(data, convertTo, transrev);

          // System.out.println(modified.get(0).get("kast_str"));
           String newOwner = mutation.getNewOwners();
           String egKastStr = modified.get(0).get("kast_str").toString() + ", " + newOwner;
           String remark = "Original Owner: " + mutation.getKastSelectedStr() + "  Inherited To: " + newOwner+ "  Mutation Date: " + mutation.getMutationDate();
         //   System.out.println("egKastStr "+egKastStr);
            jmKhata.setKastStr(egKastStr);
            jmKhata.setKhataRemarks(remark);
          //  jmKhata.setKastStr(mutation.getUpdatedKastStr());
          //  jmKhata.setKhataRemarks(mutation.getRemarks());
            jmKhewatKhataRepository.save(jmKhata);

            khKhataMap.put("statusCode", "1");
            // khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

    public Long getMaxKhata(Long villId) {
        try {
            Long maxKhata=0L;
            Long khataDtls = backlogMutationRepository.getMaxKhata(villId);
            if(khataDtls!=null){
               maxKhata= khataDtls;
            }else{
              maxKhata = jmKhewatKhataRepository.getMaxKhata(villId);
            }
           
            return maxKhata;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

}
