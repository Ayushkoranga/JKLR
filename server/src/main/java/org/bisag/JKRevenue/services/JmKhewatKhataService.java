package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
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
            // System.out.println("data for khata "+khataDtls);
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

    // private JamabandiHistory createHistoryFromJson(JsonNode json, Long userId,
    // String status, String remark,
    // String updatedByName) {
    // JamabandiHistory history = new JamabandiHistory();
    // history.fromJson(json, userId, status, remark, updatedByName);
    // return history;
    // }

    // public Map<String, String> insertKhewatKhataRecord(JsonNode json, User user)
    // {
    // Map<String, String> khKhataMap = new HashMap<>();

    // try {

    // JsonNode khKhataNode = json.path("mutation");

    // List<JamabandiHistory> existingHistory = jamabandiHistoryRepository
    // .findByKhasraId(khKhataNode.path("old_khasra_id").asText());
    // if (existingHistory.isEmpty()) {
    // jamabandiHistoryRepository
    // .save(createHistoryFromJson(getJamabandiByKhasraId(khKhataNode.path("old_khasra_id").asText()),
    // 0L, "", "", ""));
    // }

    // String khewatPeriod =
    // jmKhewatDetailRepository.findKhewatPeriodByKhewatIdAndVillageId(
    // khKhataNode.path("old_khewat_id").asText(),
    // new
    // BigDecimal(khKhataNode.path("village_id").asText("0"))).get(0).getKhewatPeriod();

    // JmKhewatKhata jmKhewatKhata = JmKhewatKhata.builder()
    // .khewatId(khKhataNode.path("old_khewat_id").asText())
    // .khataNo(khKhataNode.path("new_khata_no").asText())
    // .oldKhataNo(khKhataNode.path("old_khata_no").asText())
    // .kastStr(khKhataNode.path("new_owners").asText())
    // .createBy(user.getId().toString())
    // .createDate(Timestamp.from(Instant.now()))
    // .updateBy(user.getId().toString())
    // .khewatPeriod(khewatPeriod)
    // .villageId(new BigDecimal(khKhataNode.path("village_id").asText("0")))
    // .build();

    // // System.out.println("jmKhewatKhata "+jmKhewatKhata);

    // JmKhewatKhata saveKhata= jmKhewatKhataRepository.save(jmKhewatKhata);

    // // update old khata
    // if(saveKhata!=null &&
    // !khKhataNode.path("updation_string").asText().equals("Owner_str")){

    // Optional<JmKhewatKhata> origKhata =
    // jmKhewatKhataRepository.findById(khKhataNode.path("old_khata_id").asText());

    // origKhata.get().setKastStr(khKhataNode.path("updated_kast_str").asText());
    // origKhata.get().setUpdateBy(user.getId().toString());
    // origKhata.get().setUpdateDate(Timestamp.from(Instant.now()));
    // jmKhewatKhataRepository.save(origKhata.get());

    // // System.out.println("origKhata "+origKhata);
    // }

    // khKhataMap.put("statusCode", "1");
    // khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
    // khKhataMap.put("message", "Khata Created Successfully!");

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(),
    // ex);
    // }

    // return khKhataMap;
    // }

    public Map<String, String> insertKhewatKhataRecord(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {

            // JsonNode khKhataNode = json.path("mutation");

            // List<JamabandiHistory> existingHistory = jamabandiHistoryRepository
            // .findByKhasraId(khKhataNode.path("old_khasra_id").asText());
            // if (existingHistory.isEmpty()) {
            // jamabandiHistoryRepository
            // .save(createHistoryFromJson(getJamabandiByKhasraId(khKhataNode.path("old_khasra_id").asText()),
            // 0L, "", "", ""));
            // }

            // String convertTo = "ur_in";
            // boolean transrev = true;
            // List<Map<String, Object>> data = new ArrayList<>();
            // Map<String, Object> data2 = new HashMap<>();

            String OldKhewatId = mutation.getOldKhewatId();
            String oldKhataId = mutation.getOldKhataId();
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
                    .sftDelete((short) 1)
                    .villageId(new BigDecimal(mutation.getVillageId()))
                    .build();

            // System.out.println("jmKhewatKhata "+jmKhewatKhata);

            JmKhewatKhata saveKhata = jmKhewatKhataRepository.save(jmKhewatKhata);

            // update old khata
            if (saveKhata != null && !mutation.getUpdateString().equals("Owner_str")) {

                JmKhewatKhata origKhata = jmKhewatKhataRepository.findById(oldKhataId).get();

                // data2.put("kast_str", origKhata.getKastStr());
                // data.add(data2);

                // List<Map<String, Object>> modified =
                // transliterationUtil.processTransliteration(data, convertTo, transrev);

                // System.out.println("origKhata.getKastStr() "+origKhata.getKastStr());
                // System.out.println("mutation.getUpdatedKastStr()
                // "+mutation.getUpdatedKastStr());
                String updatedKastStr = updateShares(origKhata.getKastStr(), mutation.getUpdatedKastStr());
                // System.out.println("updatedKastStr "+updatedKastStr);

                origKhata.setKastStr(updatedKastStr);
                origKhata.setUpdateBy(user.getId().toString());
                origKhata.setUpdateDate(Timestamp.from(Instant.now()));
                // origKhata.setKhataRemarks(mutation.getRemarks());
                jmKhewatKhataRepository.save(origKhata);

                // System.out.println("origKhata "+origKhata);
            }

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("newKhKhataId", saveKhata.getKhKhataId());
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

    // public static String updateShares(String original, String edited) {
    //     Map<String, String> editedMap = parseShares(edited);
    //     List<String> updatedParts = new ArrayList<>();

    //     for (Map.Entry<String, String> entry : parseShares(original).entrySet()) {
    //         String name = entry.getKey();
    //         String oldShare = entry.getValue();
    //         String newShare = editedMap.getOrDefault(name, oldShare);
    //         updatedParts.add(name + " " + newShare);
    //     }

    //     return String.join(", ", updatedParts) + " hissa daran";
    // }

       public static String updateShares(String original, String edited) {

    Map<String, String> editedMap = parseShares(edited);
    String updated = original;

    for (Map.Entry<String, String> entry : editedMap.entrySet()) {

        String name = entry.getKey();
        String newShare = entry.getValue();

        // escape name for regex
        String safeName = Pattern.quote(name);

        Pattern pattern = Pattern.compile("(" + safeName + "\\s*)(\\d+/\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(updated);

        if (matcher.find()) {
            updated = matcher.replaceFirst(matcher.group(1) + newShare);
        }
    }

    return updated;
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
            modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            return modified;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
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
            modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            return modified;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

    // public Map<String, String> updateKhata(JsonNode json, User user) {
    // Map<String, String> khKhataMap = new HashMap<>();

    // try {
    // String convertTo = "ur_in";
    // boolean transrev = true;
    // List<Map<String, Object>> data = new ArrayList<>();
    // Map<String, Object> data2 = new HashMap<>();

    // JsonNode khKhataNode = json.path("mutation");
    // // System.out.println("khata "+khKhataNode.path("old_khasra_id").asText());
    // // List<JamabandiHistory> existingHistory =
    // jamabandiHistoryRepository.findByKhasraId(khKhataNode.path("old_khasra_id").asText());
    // // if (existingHistory.isEmpty()) {
    // //
    // jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khKhataNode.path("old_khasra_id").asText()),0L,
    // "", "", ""));
    // // }
    // JmKhewatKhata jmKhata =
    // findByKhKhataId(khKhataNode.path("khata_id").asText());
    // data2.put("kast_str", jmKhata.getKastStr());
    // data.add(data2);

    // List<Map<String, Object>> modified = processTransliteration(data, convertTo,
    // transrev);

    // // System.out.println(modified.get(0).get("kast_str"));
    // String newOwner = khKhataNode.path("new_owners").asText();
    // String egKastStr = modified.get(0).get("kast_str").toString() + ", " +
    // newOwner;
    // String remark = "Original Owner: " + khKhataNode.path("kast_str").asText() +
    // " Inherited To: " + newOwner
    // + " Mutation Date: " + khKhataNode.path("mutation_date").asText();
    // // System.out.println("egKastStr "+egKastStr);
    // jmKhata.setKastStr(egKastStr);
    // jmKhata.setKhataRemarks(remark);
    // jmKhewatKhataRepository.save(jmKhata);

    // khKhataMap.put("statusCode", "1");
    // // khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
    // khKhataMap.put("message", "Khata Created Successfully!");

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(),
    // ex);
    // }

    // return khKhataMap;
    // }

    public Map<String, String> updateKhata(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {
            // String convertTo = "ur_in";
            // boolean transrev = true;
            // List<Map<String, Object>> data = new ArrayList<>();
            // Map<String, Object> data2 = new HashMap<>();

            // JmKhewatKhata jmKhata = findByKhKhataId(mutation.getOldKhataId());
            // data2.put("kast_str", jmKhata.getKastStr());
            // data.add(data2);
            List<String> idList = Arrays.stream(mutation.getOldKhataId().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

            List<JmKhewatKhata> khataDataList = new ArrayList<>();
            for (String khewatKhataIds : idList) {
                JmKhewatKhata khewatKhataData = findByKhKhataId(khewatKhataIds);

                // System.out.println("khewatData : " + khewatKhataData);

                String newOwner = mutation.getNewOwners();
                String selectedKastStr = mutation.getKastSelectedStr().trim();
                String oldKastStr = selectedKastStr.split("\\d")[0].trim();
                String remark = mutation.getRemarks();

                // get only name from the string
                String result = Arrays.stream(khewatKhataData.getKastStr().split("[,]"))
                        .map(String::trim)
                        .filter(s -> s.toLowerCase().contains(oldKastStr))
                        .findFirst()
                        .orElse(null);

                if (result != null) {
                    String updatedKastStr = normalize(khewatKhataData.getKastStr()).replaceAll(normalize(result),
                            normalize(newOwner));

                    khewatKhataData.setKastStr(updatedKastStr);
                    khewatKhataData.setKhataRemarks(remark);

                    khataDataList.add(khewatKhataData);
                }

            }
            // List<Map<String, Object>> modified
            // =transliterationUtil.processTransliteration(data, convertTo, transrev);

            // System.out.println(modified.get(0).get("kast_str"));
            // String newOwner = mutation.getNewOwners();
            // String oldKastStr = mutation.getKastSelectedStr();
            // String egKastStr = modified.get(0).get("kast_str").toString() + ", " +
            // newOwner;
            // String remark = "Original Owner: " + mutation.getKastSelectedStr() + "
            // Inherited To: " + newOwner+ " Mutation Date: " + mutation.getMutationDate();
            // String remark = mutation.getRemarks();
            // System.out.println("oldKast :"+jmKhata.getKastStr());

            // String updatedKastStr = mutation.getUpdatedKastStr();
            // String updatedKastStr =
            // modified.get(0).get("kast_str").toString().replace(oldKastStr, newOwner);
            // String updatedKastStr =
            // normalize(jmKhata.getKastStr()).replaceAll(normalize(oldKastStr),
            // normalize(newOwner));
            // System.out.println("egKastStr "+egKastStr);
            // jmKhata.setKastStr(updatedKastStr);
            // jmKhata.setKhataRemarks(remark);
            // jmKhata.setKastStr(mutation.getUpdatedKastStr());
            // jmKhata.setKhataRemarks(mutation.getRemarks());
            jmKhewatKhataRepository.saveAll(khataDataList);

            // System.out.println("newOwner :"+updatedKastStr);
            khKhataMap.put("statusCode", "1");
            // khKhataMap.put("newKhKhataId", jmKhewatKhata.getKhKhataId());
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

    private String normalize(String input) {
        if (input == null)
            return null;

        return input
                .replaceAll("\\s+", " ") // remove extra spaces + newlines
                .trim()
                .toLowerCase(); // ignore case
    }

    public Long getMaxKhata(Long villId) {
        try {
            Long maxKhata = 0L;
            Long khataDtls = backlogMutationRepository.getMaxKhata(villId);
            if (khataDtls != null) {
                maxKhata = khataDtls;
            } else {
                maxKhata = jmKhewatKhataRepository.getMaxKhata(villId);
            }

            return maxKhata;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

    public List<Map<String, Object>> getkhatasOfMultipleKhewats(long villageID, JsonNode khewatNode) {
        try {
            List<String> khewatIds = new ArrayList<>();
            if (khewatNode != null && khewatNode.isArray()) {
                for (JsonNode node : khewatNode) {
                    khewatIds.add(node.asText());
                }
            }
            // System.out.println("khewatIds "+khewatIds);
            List<Map<String, Object>> khataDtls = jmKhewatKhataRepository.getkhatasOfMultipleKhewats(villageID,
                    khewatIds);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

}
