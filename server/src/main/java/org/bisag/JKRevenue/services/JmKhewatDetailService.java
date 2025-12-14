package org.bisag.JKRevenue.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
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

   
    public List<Map<String, Object>> getKhewatdataByKhewatId(Long villageId,String khewatId) {
        try {
            // System.out.println("lang : " + lang);
            String convertTo = "ur_in";
            boolean transrev = true;
            List<Map<String, Object>> khataDtls = jmKhewatDetailRepository.getKhewatDataByKhewatId(villageId, khewatId);

                        List<Map<String, Object>> modified = new ArrayList<>();

                    //       List<Map<String, Object>> map = objectMapper.convertValue(khataDtls,
                    // new TypeReference<List<Map<String, Object>>>() {
                    // });
            modified = processTransliteration(khataDtls, convertTo, transrev);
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

   

    //  public Map<String, String> updateKhewat(JsonNode json, User user) {
    //     Map<String, String> khKhataMap = new HashMap<>();

    //     try {
    //         String convertTo = "ur_in";
    //         boolean transrev = true;
    //         List<Map<String,Object>> data=new ArrayList<>();
    //         Map<String,Object> data2=new HashMap<>();

    //         JsonNode khKhataNode = json.path("mutation");

    //         JmKhewatDetail khewatData= findByKhewatId(khKhataNode.path("khewat_id").asText());
    //         //  System.out.println("jmKhata  "+jmKhata.getKastStr());
        
          
    //        data2.put("owner_str", khewatData.getOwnerStr());
    //        data.add(data2);

    //       List<Map<String,Object>> modified = processTransliteration(data, convertTo, transrev);

    //      //  System.out.println(modified.get(0).get("owner_str"));
    //        String newOwner=khKhataNode.path("new_owners").asText();
    //        String egKastStr=modified.get(0).get("owner_str").toString()+", "+newOwner;
           
    //      //  System.out.println("owegKastStr  "+egKastStr);
    //        khewatData.setOwnerStr(egKastStr);

    //        String remark="Original Owner: " +khKhataNode.path("owner_str").asText()+"  Inherited To: "+newOwner+"  Mutation Date: "+khKhataNode.path("mutation_date").asText();
    //        khewatData.setKhewatRemark(remark);
    //         jmKhewatDetailRepository.save(khewatData);

    //         khKhataMap.put("statusCode", "1");
    //         khKhataMap.put("khewat_no", khewatData.getKhewatNo());
    //         khKhataMap.put("message", "Khata Created Successfully!");

    //     } catch (Exception ex) {
    //         ex.printStackTrace();
    //         throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
    //     }

    //     return khKhataMap;
    // }


     public Map<String, String> updateKhewat(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {
            String convertTo = "ur_in";
            boolean transrev = true;
            List<Map<String,Object>> data=new ArrayList<>();
            Map<String,Object> data2=new HashMap<>();

            JmKhewatDetail khewatData= findByKhewatId(mutation.getOldKhewatId());
            //  System.out.println("jmKhata  "+jmKhata.getKastStr());
          
           data2.put("owner_str", khewatData.getOwnerStr());
           data.add(data2);

          List<Map<String,Object>> modified = processTransliteration(data, convertTo, transrev);

         //  System.out.println(modified.get(0).get("owner_str"));
           String newOwner=mutation.getNewOwners();
           String egKastStr=modified.get(0).get("owner_str").toString()+", "+newOwner;
           
      //    System.out.println("owegKastStr  "+egKastStr);
           khewatData.setOwnerStr(egKastStr);
            //  khewatData.setOwnerStr(mutation.getUpdatedOwnerStr());
          String remark="Original Owner: " +mutation.getOwnerSelectedStr()+"  Inherited To: "+newOwner+"  Mutation Date: "+mutation.getMutationDate();
           khewatData.setKhewatRemark(remark);
        //khewatData.setKhewatRemark(mutation.getRemarks());
        jmKhewatDetailRepository.save(khewatData);

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("khewat_no", khewatData.getKhewatNo());
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }



    //  public Map<String, String> updateOwnerInKhewat(JsonNode json, User user) {
    //     Map<String, String> khKhataMap = new HashMap<>();

    //     try {
          
    //         JsonNode khKhataNode = json.path("mutation");
            
    //         if(!khKhataNode.path("updation_string").asText().equals("Kast_str")){
    //         JmKhewatDetail khewatData= findByKhewatId(khKhataNode.path("old_khewat_id").asText());
    //      //  System.out.println("owegKastStr  "+egKastStr);
    //        khewatData.setOwnerStr(khKhataNode.path("updated_owner_str").asText());
    //        khewatData.setUpdateDate(LocalDateTime.now());
    //        khewatData.setUpdateBy(user.getId().toString());
    //        jmKhewatDetailRepository.save(khewatData);

    //         khKhataMap.put("statusCode", "1");
    //         khKhataMap.put("khewat_no", khewatData.getKhewatNo());
    //         khKhataMap.put("message", "Khata Created Successfully!");
    //         }

    //     } catch (Exception ex) {
    //         ex.printStackTrace();
    //         throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
    //     }

    //     return khKhataMap;
    // }


     public Map<String, String> updateOwnerInKhewat(BacklogMutation mutation, User user) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {

            String convertTo = "ur_in";
            boolean transrev = true;
            List<Map<String,Object>> data=new ArrayList<>();
            Map<String,Object> data2=new HashMap<>();
 
            if(!mutation.getUpdateString().equals("Kast_str")){
            JmKhewatDetail khewatData= findByKhewatId(mutation.getOldKhewatId());

            data2.put("owner_str", khewatData.getOwnerStr());
            data.add(data2);

          List<Map<String,Object>> modified = processTransliteration(data, convertTo, transrev);

        //  System.out.println("modified "+modified.get(0).get("owner_str").toString());
         // System.out.println("updatedOwer "+mutation.getUpdatedOwnerStr());
           String updatedOwnerStr=updateOwnerDetails(modified.get(0).get("owner_str").toString(),mutation.getUpdatedOwnerStr());
           //System.out.println("updatedOwnerStr  "+updatedOwnerStr);
           khewatData.setOwnerStr(updatedOwnerStr);
           khewatData.setUpdateDate(LocalDateTime.now());
           khewatData.setUpdateBy(user.getId().toString());
           jmKhewatDetailRepository.save(khewatData);

            khKhataMap.put("statusCode", "1");
            khKhataMap.put("khewat_no", khewatData.getKhewatNo());
            khKhataMap.put("message", "Khata Created Successfully!");
            }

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
            Pattern p = Pattern.compile(
                "(" + Pattern.quote(name) + "\\s+)(\\d+\\s*kanal\\s*\\d+\\s*marla\\s*\\d+\\s*marabba\\s*foot)",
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

        Pattern pattern = Pattern.compile(
            "([a-zA-Z ]+?)\\s+(\\d+\\s*kanal\\s*\\d+\\s*marla\\s*\\d+\\s*marabba\\s*foot)",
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
