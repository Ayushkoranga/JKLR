package org.bisag.JKRevenue.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JKQaom;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.bisag.JKRevenue.repository.JKQaomRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.bisag.JKRevenue.repository.NewOwnersRepository;
import org.bisag.JKRevenue.utils.TransliterationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class JmKhewatDetailService {

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    @Autowired
    JmKhewatKhataRepository jmKhewatKhataRepository;

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    @Autowired
    TransliterationUtil transliterationUtil;

    @Autowired
    NewOwnersRepository newOwnersRepository;

    @Autowired
    JKQaomRepository jkQaomRepository;

    public JmKhewatDetail findByKhewatId(String khewatId) {
        try {
            // get all districts from the database
            JmKhewatDetail khewatData = jmKhewatDetailRepository.findByKhewatId(khewatId);
            return khewatData;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<Map<String, Object>> getKhewatByVillage(Long villageID) {
        try {
            List<Map<String, Object>> khewatDtls = jmKhewatDetailRepository.getKhewatByVillage(villageID);
            return khewatDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Tehsil");
        }
    }

    public List<Map<String, Object>> getKhewatdataByKhewatId(Long villageId, JsonNode khewatNode) {
        try {
            // System.out.println("lang : " + lang);
            String convertTo = "ur_in";
            boolean transrev = true;

            List<String> khewatIds = new ArrayList<>();
            if (khewatNode != null && khewatNode.isArray()) {
                for (JsonNode node : khewatNode) {
                    khewatIds.add(node.asText());
                }
            }
            // System.out.println("khewatIds: " + khewatIds);
            List<Map<String, Object>> khataDtls = jmKhewatDetailRepository.getKhewatDataByKhewatId(villageId,
                    khewatIds);

            // System.out.println("khataDtls "+khataDtls);
            List<Map<String, Object>> modified = new ArrayList<>();
            modified = transliterationUtil.processTransliteration(khataDtls, convertTo, transrev);
            return modified;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

    // public Map<String, String> updateKhewat(JsonNode json, User user) {
    // Map<String, String> khKhataMap = new HashMap<>();

    // try {
    // String convertTo = "ur_in";
    // boolean transrev = true;
    // List<Map<String,Object>> data=new ArrayList<>();
    // Map<String,Object> data2=new HashMap<>();

    // JsonNode khKhataNode = json.path("mutation");

    // JmKhewatDetail khewatData=
    // findByKhewatId(khKhataNode.path("khewat_id").asText());
    // // System.out.println("jmKhata "+jmKhata.getKastStr());

    // data2.put("owner_str", khewatData.getOwnerStr());
    // data.add(data2);

    // List<Map<String,Object>> modified = processTransliteration(data, convertTo,
    // transrev);

    // // System.out.println(modified.get(0).get("owner_str"));
    // String newOwner=khKhataNode.path("new_owners").asText();
    // String egKastStr=modified.get(0).get("owner_str").toString()+", "+newOwner;

    // // System.out.println("owegKastStr "+egKastStr);
    // khewatData.setOwnerStr(egKastStr);

    // String remark="Original Owner: " +khKhataNode.path("owner_str").asText()+"
    // Inherited To: "+newOwner+" Mutation Date:
    // "+khKhataNode.path("mutation_date").asText();
    // khewatData.setKhewatRemark(remark);
    // jmKhewatDetailRepository.save(khewatData);

    // khKhataMap.put("statusCode", "1");
    // khKhataMap.put("khewat_no", khewatData.getKhewatNo());
    // khKhataMap.put("message", "Khata Created Successfully!");

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(),
    // ex);
    // }

    // return khKhataMap;
    // }

    public Map<String, String> updateKhewat(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {
            // String convertTo = "ur_in";
            // boolean transrev = true;
            // List<Map<String, Object>> data = new ArrayList<>();
            // Map<String, Object> data2 = new HashMap<>();

            List<NewOwners> newOwn = newOwnersRepository.findByMutationId(mutation.getId());

            //added check to handle case when no new owners are found for the mutation 18-03-2026
            if (newOwn == null || newOwn.isEmpty()) {
                Map<String, String> res = new HashMap<>();
                res.put("statusCode", "0");
                res.put("message", "No new owners found for mutationId: " + mutation.getId());
                return res;
            }

            //String share = newOwn.get(0).getShare();

            List<String> idList = Arrays.stream(mutation.getOldKhewatId().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

            List<JmKhewatDetail> khewatDataList = new ArrayList<>();
            for (String khewatIds : idList) {
                JmKhewatDetail khewatData = findByKhewatId(khewatIds);


                // check to handle case when khewat data is missing for the given id 18-03-2026
                if (khewatData == null || khewatData.getOwnerStr() == null) {
                    System.out.println("Khewat data missing for id: " + khewatIds);
                    continue;
                }

                // data2.put("owner_str", khewatData.getOwnerStr());
                // data.add(data2);
                // List<Map<String, Object>> modified =
                // transliterationUtil.processTransliteration(data, convertTo,
                // transrev);

               // String newOwner = mutation.getNewOwners();
                String selectedOwner = mutation.getOwnerSelectedStr().trim();
                // String oldOwner = selectedOwner.split("\\d")[0].trim();
                String oldOwner = selectedOwner;
                String remark = mutation.getRemarks();

                // get only name from the string

                String result = Arrays.stream(khewatData.getOwnerStr().split("[,]"))
                        .map(String::trim)
                        .filter(s -> s.toLowerCase().contains(oldOwner))
                        .findFirst()
                        .orElse(null);

                if(result!=null){
                    // extract area from the owner sub-string
                    Map<String, Double> ow = extractLand(result);

                    // divide the area according to share
                   // Map<String, Object> finalArea = divideLandByShare(ow, share);
                   // String totalArea = finalArea.get("kanal") + " kanal " + finalArea.get("marla") + " marla "+ finalArea.get("marabbaFoot") + " marabba foot";

                    StringBuilder finalNewOwnerArea = new StringBuilder();

                    for (NewOwners newOw : newOwn) {
                        JKQaom qoam = jkQaomRepository.findByQaomId(newOw.getQaomId());

                        String name = newOw.getName();
                        String relation = newOw.getRelation();
                        String parentAge = newOw.getParentAge();
                        String caste = qoam.getQaomNameE();
                        String address = newOw.getAddress();
                        String share = newOw.getShare();

                        Map<String, Object> finalArea = divideLandByShare(ow, share);
                        String totalArea = finalArea.get("kanal") + " kanal " + finalArea.get("marla") + " marla "+ finalArea.get("marabbaFoot") + " marabba foot";
                       // System.out.println("totalArea " + totalArea);

                        String owner = name + " " + totalArea + " " + relation + " " + parentAge + " " + caste + " "
                                + address;

                       // System.out.println("owner " + owner);

                        if (finalNewOwnerArea.length() > 0) {
                            finalNewOwnerArea.append(", ");
                        }
                        finalNewOwnerArea.append(owner);
                    }

                //   String result = finalNewOwnerArea.toString();

                //  System.out.println("khewatData.getOwnerStr()    " + khewatData.getOwnerStr());

                    String updatedOwnerStr = normalize(khewatData.getOwnerStr()).replaceAll(normalize(result),normalize(finalNewOwnerArea.toString()));

                 // System.out.println("updatedOwnerStr   " + updatedOwnerStr);
                    // String updatedOwnerStr=mutation.getUpdatedOwnerStr();
                    // String egKastStr = modified.get(0).get("owner_str").toString() + ", " +
                    // newOwner;
                    // String
                    // modifiedOwner=modified.get(0).get("owner_str").toString().replace(oldOwner,
                    // newOwner);
                    // System.out.println("finalNewOwnerArea " + normalize(finalNewOwnerArea));
                    // System.out.println("oldOwner :"+khewatData.getOwnerStr());
                    // String updatedOwnerStr=
                    // normalize(khewatData.getOwnerStr()).replaceAll(normalize(oldOwner),
                    // normalize(newOwner));
                    khewatData.setOwnerStr(updatedOwnerStr);
                    khewatData.setKhewatRemark(remark);
                    khewatDataList.add(khewatData);
                } else {
                    continue;
                }
            }

            if (khewatDataList.isEmpty()) {
                khKhataMap.put("statusCode", "0");
                khKhataMap.put("message", "No matching owner found in any khewat");
                return khKhataMap;
            }

          jmKhewatDetailRepository.saveAll(khewatDataList);

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("khewat_no", khewatDataList.get(0).getKhewatNo());
            khKhataMap.put("message", "Inheritance done Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

    // public static Map<String, Long> extractLand(String text) {
    //     Map<String, Long> result = new HashMap<>();

    //     System.out.println("text  "+text);
    //     //Pattern pattern = Pattern.compile("(\\d+)\\s+kanal\\s+(\\d+)\\s+(marla|marala)\\s+(\\d+)\\s+marabba");
    //     Pattern pattern = Pattern.compile(
    //         "(?:(\\d+)\\s+kanal)?\\s*" +
    //         "(?:(\\d+)\\s+(marla|marala|marlas|maralas))?\\s*" +
    //         "(?:(\\d+)\\s+marabba(?:\\s+foot)?)?",
    //         Pattern.CASE_INSENSITIVE
    //     );
    //     Matcher matcher = pattern.matcher(text);

    //     // if (matcher.find()) {
    //     //     result.put("kanal", Long.parseLong(matcher.group(1)));
    //     //     result.put("marla", Long.parseLong(matcher.group(2)));
    //     //     result.put("marabbaFoot", Long.parseLong(matcher.group(4)));
    //     // }
    //     if (matcher.find()) {
    //         result.put("kanal", matcher.group(1) != null ? Long.parseLong(matcher.group(1)) : 0L);
    //         result.put("marla", matcher.group(2) != null ? Long.parseLong(matcher.group(2)) : 0L);
    //         result.put("marabbaFoot", matcher.group(4) != null ? Long.parseLong(matcher.group(4)) : 0L);
    //     }
    //     // if (matcher.find()) {
    //     //     result.put("kanal", Long.parseLong(matcher.group(1)));
    //     //     result.put("marla", matcher.group(2) != null ? Long.parseLong(matcher.group(2)) : 0L);
    //     //     result.put("marabbaFoot", matcher.group(4) != null ? Long.parseLong(matcher.group(4)) : 0L);
    //     // }

    //     System.out.println("result  "+result);
    //     return result;
    // }

//   public static Map<String, Long> extractLand(String text) {
//         Map<String, Long> result = new HashMap<>();
//         result.put("kanal", 0L);
//         result.put("marla", 0L);
//         result.put("marabbaFoot", 0L);

//         Pattern pattern = Pattern.compile(
//             "(\\d+)\\s*(kanal|kanals|marla|marala|marlas|maralas|marabba(?:\\s+foot)?)",
//             Pattern.CASE_INSENSITIVE
//         );

//         Matcher matcher = pattern.matcher(text);

//         while (matcher.find()) {
//             long value = Long.parseLong(matcher.group(1));
//             String unit = matcher.group(2).toLowerCase();

//             if (unit.contains("kanal") || unit.contains("kanals")) {
//                 result.put("kanal", value);
//             } else if (unit.contains("marla") || unit.contains("marala") ||unit.contains("maralas") || unit.contains("marlas")) {
//                 result.put("marla", value);
//             } else if (unit.contains("marabba")) {
//                 result.put("marabbaFoot", value);
//             }
//                }

//         return result;
//      }

public static Map<String, Double> extractLand(String text) {
    Map<String, Double> result = new HashMap<>();
    result.put("kanal", 0.0);
    result.put("marla", 0.0);
    result.put("marabbaFoot", 0.0);

    Pattern pattern = Pattern.compile(
        "(\\d+(?:\\.\\d+)?)\\s*(kanal|kanals|marla|marala|marlas|maralas|marabba(?:\\s+foot)?)",
        Pattern.CASE_INSENSITIVE
    );

    Matcher matcher = pattern.matcher(text);

    while (matcher.find()) {
        double value = Double.parseDouble(matcher.group(1));
        String unit = matcher.group(2).toLowerCase();

         if (unit.contains("kanal") || unit.contains("kanals")) {
            result.put("kanal", result.get("kanal") + value);
            } else if (unit.contains("marla") || unit.contains("marala") ||unit.contains("maralas") || unit.contains("marlas")) {
            result.put("marla", result.get("marla") + value);
        } else if (unit.contains("marabba")) {
            result.put("marabbaFoot", result.get("marabbaFoot") + value);
        }
    }

    return result;
}
    private static Map<String, Object> divideLandByShare(Map<String, Double> area, String share) {
    
        double kanal = area.getOrDefault("kanal", 0.0);
        double marla = area.getOrDefault("marla", 0.0);
        double foot = area.getOrDefault("marabbaFoot", 0.0);

        Long MARLA_PER_KANAL = 20L;
        Long FOOT_PER_MARLA = 272L;

        Long numerator = Long.parseLong(share.split("/")[0].trim());
        Long denominator = Long.parseLong(share.split("/")[1].trim());

        double totalFoot = (kanal * MARLA_PER_KANAL * FOOT_PER_MARLA) + (marla * FOOT_PER_MARLA) + foot;
        double dividedFoot = (totalFoot * numerator) / denominator;

        long newKanal = (long) (dividedFoot / (MARLA_PER_KANAL * FOOT_PER_MARLA));
        dividedFoot %= (MARLA_PER_KANAL * FOOT_PER_MARLA);

        long newMarla = (long) (dividedFoot / FOOT_PER_MARLA);
        double newFoot = dividedFoot % FOOT_PER_MARLA;
        double newFootMarabba = Math.round(newFoot * 1000.0) / 1000.0;


        Map<String, Object> result = new HashMap<>();
        result.put("kanal", newKanal);
        result.put("marla", newMarla);
        result.put("marabbaFoot", newFootMarabba);

        return result;
    }

    private String normalize(String input) {
        if (input == null)
            return null;

        return input
                .replaceAll("\\s+", " ") // remove extra spaces + newlines
                .trim()
                .toLowerCase(); // ignore case
    }

    // public Map<String, String> updateOwnerInKhewat(JsonNode json, User user) {
    // Map<String, String> khKhataMap = new HashMap<>();

    // try {

    // JsonNode khKhataNode = json.path("mutation");

    // if(!khKhataNode.path("updation_string").asText().equals("Kast_str")){
    // JmKhewatDetail khewatData=
    // findByKhewatId(khKhataNode.path("old_khewat_id").asText());
    // // System.out.println("owegKastStr "+egKastStr);
    // khewatData.setOwnerStr(khKhataNode.path("updated_owner_str").asText());
    // khewatData.setUpdateDate(LocalDateTime.now());
    // khewatData.setUpdateBy(user.getId().toString());
    // jmKhewatDetailRepository.save(khewatData);

    // khKhataMap.put("statusCode", "1");
    // khKhataMap.put("khewat_no", khewatData.getKhewatNo());
    // khKhataMap.put("message", "Khata Created Successfully!");
    // }

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(),
    // ex);
    // }

    // return khKhataMap;
    // }

    public Map<String, String> updateOwnerInKhewat(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {

            // String convertTo = "ur_in";
            // boolean transrev = true;
            // List<Map<String, Object>> data = new ArrayList<>();
            // Map<String, Object> data2 = new HashMap<>();

            // if (!mutation.getUpdateString().equals("Kast_str")) {
            JmKhewatDetail khewatData = findByKhewatId(mutation.getOldKhewatId());

            // data2.put("owner_str", khewatData.getOwnerStr());
            // data.add(data2);

            // List<Map<String, Object>> modified =
            // transliterationUtil.processTransliteration(data, convertTo,
            // transrev);

            // System.out.println("modified "+modified.get(0).get("owner_str").toString());
            // System.out.println("updatedOwer "+mutation.getUpdatedOwnerStr());
            String updatedOwnerStr = updateOwnerDetails(khewatData.getOwnerStr(), mutation.getUpdatedOwnerStr());
            // System.out.println("updatedOwnerStr " + updatedOwnerStr);
            khewatData.setOwnerStr(updatedOwnerStr);
            khewatData.setUpdateDate(LocalDateTime.now());
            khewatData.setUpdateBy(user.getId().toString());
            jmKhewatDetailRepository.save(khewatData);

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("khewat_no", khewatData.getKhewatNo());
            khKhataMap.put("message", "Khata Created Successfully!");
            // }

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

    public static String updateOwnerDetails(String original, String edited) {
        // Normalize both strings: convert "marala" → "marla"
        original = normalizeMarla(original);
        edited = normalizeMarla(edited);

        Map<String, String> editedMap = parseLandMeasurements(edited);
        String updatedText = original;

        for (Map.Entry<String, String> entry : editedMap.entrySet()) {
            String name = entry.getKey();
            String newMeasure = entry.getValue();

            // Match name + numeric land pattern
            // Pattern p = Pattern.compile(
            //         "(" + Pattern.quote(name) + "\\s+)" +
            //                 "(-?\\d+\\s*kanal\\s*-?\\d+\\s*marla\\s*-?\\d+\\s*marabba\\s*foot)",
            //         Pattern.CASE_INSENSITIVE);

          Pattern p = Pattern.compile(
    "(" + Pattern.quote(name) + "\\s+)" +
    "(-?\\d+\\s*(kanal|kanals)\\s*" +
    "-?\\d+\\s*(marla|marlas|marala|maralas)\\s*" +
    "-?\\d+\\s*(marabba)\\s*" +
    "(foot|feet))",
    Pattern.CASE_INSENSITIVE
);

            Matcher m = p.matcher(updatedText);
            StringBuffer sb = new StringBuffer();

            while (m.find()) {
                m.appendReplacement(sb, m.group(1) + newMeasure);
            }
            m.appendTail(sb);
            updatedText = sb.toString();
        }

        return updatedText;
    }

    private static Map<String, String> parseLandMeasurements(String input) {
        Map<String, String> map = new LinkedHashMap<>();

        // Pattern pattern = Pattern.compile(
        //         "([a-zA-Z -]+?)\\s+" +
        //                 "(-?\\d+\\s*kanal\\s*-?\\d+\\s*marla\\s*-?\\d+\\s*marabba\\s*foot)",
        //         Pattern.CASE_INSENSITIVE);

     Pattern pattern = Pattern.compile(
    "([a-zA-Z -]+?)\\s+" +
    "(-?\\d+\\s*(kanal|kanals)\\s*" +
    "-?\\d+\\s*(marla|marlas|marala)\\s*" +
    "-?\\d+\\s*marabba\\s*" +
    "(foot|feet))",
    Pattern.CASE_INSENSITIVE
);
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            String name = matcher.group(1).trim().toLowerCase();
            String measure = matcher.group(2).trim();
            map.put(name, measure);
        }
        return map;
    }

    private static String normalizeMarla(String text) {
        // Replace all forms of "marala" (case-insensitive) with "marla"
        return text.replaceAll("(?i)marala", "marla");
    }

    // public List<KhewatDto> getPaginatedJamabandi(JsonNode json) {

    // int page = json.has("page") ? json.get("page").asInt() : 0;
    // int size = json.has("size") ? json.get("size").asInt() : 10;
    // int draw = json.has("draw") ? json.get("draw").asInt() : 1;
    // String search = json.has("search") ? json.get("search").asText() : "";
    // // String status = json.has("status") ? json.get("status").asText() : "";
    // // String khasraId = json.get("khasraId").asText();
    // Long villId= 3006L;
    // String sortDirection = json.get("sortDirection").asText();
    // String sortField = json.get("sortField").asText();
    // PageRequest pageable = PageRequest.of(page, size,
    // Sort.by(Sort.Direction.fromString(sortDirection), sortField));
    // // List<Object[]> rows =
    // jmKhewatDetailRepository.findAllFlatJamabandi(search, villId, pageable);
    // // List<Object[]> rows =
    // jmKhewatDetailRepository.findAllFlatJamabandi(villId);

    // List<JmKhewatDetail> khewats =
    // jmKhewatDetailRepository.findAllByVillageId(villId);

    // List<KhewatDto> result = new ArrayList<>();

    // for (JmKhewatDetail kh : khewats) {
    // KhewatDto khewatDto = new KhewatDto();
    // khewatDto.setKhewatNo(kh.getKhewatNo());
    // khewatDto.setOldKhewatNo(kh.getOldKhewatNo());
    // khewatDto.setOwnerStr(kh.getOwnerStr());
    // khewatDto.setTarafPattiNm(kh.getTarafPattiNm());

    // // Fetch khatas for this khewat
    // List<JmKhewatKhata> khatas =
    // jmKhewatKhataRepository.findAllByKhewatId(kh.getKhewatId());
    // for (JmKhewatKhata kha : khatas) {
    // KhataDto khataDto = new KhataDto();
    // khataDto.setKhataNo(kha.getKhataNo());
    // khataDto.setKastStr(kha.getKastStr());

    // // Fetch khasras for this khata
    // List<JmKhasraDetail> khasras =
    // jmKhasraDetailRepository.findAllByKhKhataId(kha.getKhKhataId());
    // for (JmKhasraDetail khas : khasras) {

    // // System.out.println("khasraId "+khas.getKhasraId()+" khasra_no
    // "+khas.getKhasraNo());

    // KhasraDto khasraDto = new KhasraDto();
    // khasraDto.setKhasraNo(khas.getKhasraNo());
    // khasraDto.setOldKhasraNo(khas.getOldKhasraNo());
    // khasraDto.setKhetName(khas.getKhetName());
    // khasraDto.setAreaKanal(khas.getAreaKanal());
    // khasraDto.setAreaMarla(khas.getAreaMarla());

    // khataDto.getKhasras().add(khasraDto);
    // }
    // khewatDto.getKhatas().add(khataDto);
    // }
    // result.add(khewatDto);
    // }

    // return result;

    // }
}
