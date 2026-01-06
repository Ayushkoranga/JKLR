package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
import org.bisag.JKRevenue.reports.ExportColumn;
import org.bisag.JKRevenue.reports.JamabandiExportSchema;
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
import org.bisag.JKRevenue.utils.Json;
import org.bisag.JKRevenue.utils.TransliterationUtil;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.poi.ss.formula.functions.T;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;


import com.itextpdf.text.Document;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfWriter;

import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.Element;

import java.util.function.Function;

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

    @Autowired
    JmMutationDetailService jmMutationDetailService;
 
    @Autowired
    ExportService exportService;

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

    public Map<String, Object> getJamabandi(JsonNode json, User user, HttpServletResponse httpResponse) {
        Map<String, Object> response = new HashMap<>();
        try {

            // System.out.println("json " + json);
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";

            String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";

            Long villId;
            String khewatId= null;
            String khataId=null;
            String khasraId=null;
            JsonNode langNode = null;
            if (!reportKey.isEmpty()) {
                villId = json.get("filters").get("village").asLong();
            } else {
                JsonNode selectedData = json.path("selectedData");
                villId   = selectedData.path("village").asLong();
                khewatId = selectedData.path("khewat").asText(null);
                khataId  = selectedData.path("khata").asText(null);
                khasraId = selectedData.path("khasra").asText(null);
                langNode = selectedData.path("lang");
            }
            
            String lang = (langNode == null || langNode.isMissingNode() || langNode.asText().isEmpty())
                            ? "en_in"
                            : langNode.asText();
            //String lang = (langNode.isMissingNode() || langNode.asText().isEmpty()) ? "en_in" : langNode.asText();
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
            
            if (!reportKey.isEmpty()) {
                List<JamabandiSummaryDto> filterData = jmKhasraDetailRepository.exportJamabandiByVillage("", villId, null,
                    null, null);
                List<Map<String, Object>> result = objectMapper.convertValue( filterData, new TypeReference<List<Map<String, Object>>>() {} );

                List<Map<String, Object>> processed = groupByKhasraAndKhataBackend(result);
                System.out.println(processed.size() + " processed size");
                exportService.export(json, processed, httpResponse);
                return null;
            }

            List<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search, villId, khewatId, khataId, khasraId);
            boolean isMasterAdmin = userRole.equals(ERole.ROLE_MASTER_ADMIN);

            List<Map<String, Object>> modified = new ArrayList<>();
            // if (isMasterAdmin) {
            List<Map<String, Object>> map = objectMapper.convertValue(result,
                    new TypeReference<List<Map<String, Object>>>() {
                    });
            modified = transliterationUtil.processTransliteration(map, convertTo, transrev);
            // }

            response.put("draw", draw);
            // response.put("data", isMasterAdmin ? modified : result.getContent());
            response.put("data", modified);
            response.put("recordsTotal", result.size());
            response.put("recordsFiltered", result.size());
            response.put("statusCode", "1");

        } catch (Exception e) {
            boolean isExport =
                json != null &&
                json.has("reportKey") &&
                !json.get("reportKey").asText().isEmpty();

            response.put("statusCode", "0");
            if (!isExport) {
                response.put("result", response);
            } else {
                response.put("message", "Export failed");
            }
            e.printStackTrace();
        }
        return response;
    }


    // before adding export functionality --nikhil -05012026
    // public Map<String, Object> getJamabandi(JsonNode json, User user) {
    //     Map<String, Object> response = new HashMap<>();
    //     try {

    //         // System.out.println("json " + json);
    //         int page = json.has("page") ? json.get("page").asInt() : 0;
    //         int size = json.has("size") ? json.get("size").asInt() : 10;
    //         int draw = json.has("draw") ? json.get("draw").asInt() : 1;
    //         String search = json.has("search") ? json.get("search").asText() : "";

    //         Long villId = json.get("selectedData").get("village").asLong();
    //         String khewatId = json.get("selectedData").get("khewat").asText();
    //         String khataId = json.get("selectedData").get("khata").asText();
    //         String khasraId = json.get("selectedData").get("khasra").asText();
    //         JsonNode langNode = json.path("selectedData").path("lang");
    //         String lang = (langNode.isMissingNode() || langNode.asText().isEmpty()) ? "en_in" : langNode.asText();
    //         // System.out.println("lang : " + lang);
    //         String convertTo = "ur_in";
    //         boolean transrev = "en_in".equals(lang) ? true : false;
    //         // boolean transrev = json.has("transRev") ? json.get("transRev").asBoolean() :
    //         // true;

    //         Set<Role> roles = user.getRoles();
    //         ERole userRole = null;

    //         for (Role r : roles) {
    //             userRole = r.getName();
    //             if (userRole.equals(ERole.ROLE_PATWARI)) {
    //                 villId = user.getVillageId();
    //             }
    //         }

    //         PageRequest pageable = PageRequest.of(page, size, Sort.unsorted());

    //         List<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search, villId, khewatId,
    //                 khataId, khasraId);

    //         boolean isMasterAdmin = userRole.equals(ERole.ROLE_MASTER_ADMIN);

    //         List<Map<String, Object>> modified = new ArrayList<>();
    //         // if (isMasterAdmin) {
    //         List<Map<String, Object>> map = objectMapper.convertValue(result,
    //                 new TypeReference<List<Map<String, Object>>>() {
    //                 });
    //         modified = transliterationUtil.processTransliteration(map, convertTo, transrev);
    //         // }

    //         response.put("draw", draw);
    //         // response.put("data", isMasterAdmin ? modified : result.getContent());
    //         response.put("data", modified);
    //         response.put("recordsTotal", result.size());
    //         response.put("recordsFiltered", result.size());
    //         response.put("statusCode", "1");

    //     } catch (Exception e) {
    //         response.put("statusCode", "0");
    //         response.put("result", response);
    //         System.out.println(e);
    //        // e.printStackTrace();
    //     }
    //     return response;
    // }

    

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
            Long masterError = jamabandi.path("selectedMasterError").asLong();
            Long subError = jamabandi.path("selectedSubError").asLong();
            String errorDesc=jamabandi.path("errorDescription").asText();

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
                jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), 0L, "", "", ""));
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
                jmKhasra.setMasterErrorId(firstHistory.get(0).getMasterErrorId());
                jmKhasra.setSubErrorId(firstHistory.get(0).getSubErrorId());
                jmKhasra.setErrorDescription(firstHistory.get(0).getErrorDescription());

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
                if(!mutationJson.isEmpty()){
                    for (JsonNode mtDet : mutationJson) {
                        JmMutationDetail jmMutDet = mutationDetailRepository.findByMutdtlId(mtDet.path("mutdtl_id").asText());
                        if (jmMutDet != null) {
                            jmMutDet.setMutNo(mtDet.path("mut_no").asText());
                            jmMutDet.setMutType(mtDet.path("mut_type").asText());
                            updatedMutations.add(jmMutDet);
    
                            mutNumbers.add(mtDet.path("mut_no").asText());
                            mutTypeList.add(mtDet.path("mut_type_e").asText());
                        }
                    }
                }else{
                  //  System.out.println("inside delete mutation");
                  //  mutNumbers.add("");
                   // mutTypeList.add("");
                    mutationDetailRepository.deleteByKhasraId(khasraId);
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
                jmKhasra.setMasterErrorId(masterError);
                jmKhasra.setSubErrorId(subError);
                jmKhasra.setErrorDescription(errorDesc);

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
                JsonNode  mutationNode = jamabandi.path("selectedMutationType");
              //  System.out.println("mutationNode  "+mutationNode);
                if(!mutationNode.isEmpty()){
                for (JsonNode mtDet : mutationNode) {
                    JmMutationDetail jmMutDet = mutationDetailRepository.findByMutdtlId(mtDet.path("mutdtl_id").asText());
                    if (jmMutDet != null) {
                        jmMutDet.setMutNo(mtDet.path("mut_no").asText());
                        jmMutDet.setMutType(mtDet.path("mut_type").asText());
                        updatedMutations.add(jmMutDet);

                        mutNumbers.add(mtDet.path("mut_no").asText());
                        mutTypeList.add(mtDet.path("mut_type_e").asText());
                    }else{
                        jmMutationDetailService.insertMutationDtlRecord(mtDet.path("mut_no").asText(), mtDet.path("mut_type").asText(), khasraId);
                    }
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
                jamabandiHistoryRepository.save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), user.getId(), status, remark,user.getName()));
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

            khata = transliterationUtil.processTransliteration(khata, "ur_in", true);
            khewat = transliterationUtil.processTransliteration(khewat, "ur_in", true);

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


    public Map<String, Object> getJamabandiByStatus(JsonNode json, User user) {

        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.path("page").asInt(0);
            int size = json.path("size").asInt(10);
            int draw = json.path("draw").asInt(1);

            // ---------------- STATUS (single or array) ----------------
            List<String> statuses = new ArrayList<>();
            JsonNode statusNode = json.path("selectedData").path("status");

            if (statusNode.isArray()) {
                for (JsonNode s : statusNode) {
                    statuses.add(s.asText());
                }
            } else {
                statuses.add(statusNode.asText());
            }

            // ---------------- REQUESTED VILLAGE (FROM UI) ----------------
            Long requestedDistrictId = json.path("selectedData").path("district").asLong(0);
            Long requestedTehsilId   = json.path("selectedData").path("tehsil").asLong(0);
            Long requestedVillageId = json.path("selectedData").path("village").asLong(0);


            // ---------------- RESOLVE VILLAGES BY ROLE ----------------
            List<Long> villages = resolveVillages( user, requestedDistrictId, requestedTehsilId, requestedVillageId);
            boolean filterByVillage = !villages.isEmpty();

            // ---------------- LANGUAGE ----------------
            JsonNode langNode = json.path("selectedData").path("lang");
            String lang = (langNode.isMissingNode() || langNode.asText().isEmpty())
                    ? "en_in"
                    : langNode.asText();

            String convertTo = "ur_in";
            boolean transrev = "en_in".equals(lang);

            // ---------------- FETCH DATA ----------------
            List<JamabandiSummaryDto> result =
                    jmKhasraDetailRepository.findAllJamabandiByStatus(villages, statuses, filterByVillage);

            // ---------------- TRANSLITERATION ----------------
            List<Map<String, Object>> map = objectMapper.convertValue(result, new TypeReference<List<Map<String, Object>>>() {});

            List<Map<String, Object>> modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            // ---------------- RESPONSE ----------------
            response.put("draw", draw);
            response.put("data", modified);
            response.put("recordsTotal", result.size());
            response.put("recordsFiltered", result.size());
            response.put("statusCode", "1");

        } catch (Exception e) {
            e.printStackTrace();
            response.put("statusCode", "0");
            response.put("message", "Error fetching jamabandi by status");
        }

        return response;
    }


    private List<Long> resolveVillages(
        User user,
        Long districtId,
        Long tehsilId,
        Long villageId
    ) {

        if (hasRole(user, ERole.ROLE_PATWARI)) {
            return List.of(user.getVillageId());
        }

        if (hasRole(user, ERole.ROLE_TEHSILDAR) || hasRole(user, ERole.ROLE_NAIB_TEHSILDAR)) {
            if (villageId != null && villageId > 0) {
                return List.of(villageId);
            }
            return jkVillageService.getVillageListByTehsil(user.getTehsilId());
        }

        if (hasRole(user, ERole.ROLE_MASTER_ADMIN )|| (hasRole(user, ERole.ROLE_SUPER_ADMIN))) {
            if (villageId != null && villageId > 0) {
                return List.of(villageId);
            }
            if (tehsilId != null && tehsilId > 0) {
                return jkVillageService.getVillageListByTehsil(tehsilId);
            }
            if (districtId != null && districtId > 0) {
                return jkVillageService.getVillageListByDistrict(districtId);
            }
            return Collections.emptyList();
        }
        return Collections.emptyList();
    }


    private boolean hasRole(User user, ERole role) {
        return user.getRoles()
                .stream()
                .anyMatch(r -> r.getName() == role);
    }


    // excel and pdf download -NIKHIL 17122025
    public byte[] exportJamabandiExcel(JsonNode json, User user) {
        List<JamabandiSummaryDto> data = getFilteredData(json, user);
        JsonNode langNode = json.path("selectedData").path("lang");
        String lang = (langNode.isMissingNode() || langNode.asText().isEmpty()) ? "en_in" : langNode.asText();
        String convertTo = "ur_in";
        boolean transrev = "en_in".equals(lang) ? true : false;
        List<Map<String, Object>> map = objectMapper.convertValue(data,
                new TypeReference<List<Map<String, Object>>>() {
                });
        List<Map<String, Object>>  modified = transliterationUtil.processTransliteration(map, convertTo, transrev);
        return generateExcel(modified);
    }

    public byte[] exportJamabandiPdf(JsonNode json, User user) {
        List<JamabandiSummaryDto> data = getFilteredData(json, user);
        JsonNode langNode = json.path("selectedData").path("lang");
        String lang = (langNode.isMissingNode() || langNode.asText().isEmpty())
                ? "en_in"
                : langNode.asText();
        String convertTo = "ur_in";
        boolean transrev = "en_in".equals(lang);
        List<Map<String, Object>> map = objectMapper.convertValue(data, new TypeReference<>() {});
        List<Map<String, Object>> modified = transliterationUtil.processTransliteration(map, convertTo, transrev);
        return generatePdf(modified);
    }


    private List<JamabandiSummaryDto> getFilteredData(JsonNode json, User user) {
        List<String> statuses = new ArrayList<>();
        JsonNode statusNode = json.path("status");

        if (statusNode.isArray()) {
            for (JsonNode s : statusNode) {
                statuses.add(s.asText());
            }
        } else {
            statuses.add(statusNode.asText());
        }

        JsonNode selectedData = json.path("selectedData");

        Long districtId = selectedData.path("district").asLong(0);
        Long tehsilId   = selectedData.path("tehsil").asLong(0);
        Long villageId  = selectedData.path("village").asLong(0);

        List<Long> villages = resolveVillages( user, districtId, tehsilId, villageId);
        boolean filterByVillage = !villages.isEmpty();
        return jmKhasraDetailRepository.findAllJamabandiByStatus(villages, statuses,filterByVillage);
    }

    private byte[] generateExcel(List<Map<String, Object>> data) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Jamabandi Report");
            int totalColumns = createExcelHeaders(sheet, workbook, JamabandiExportSchema.COLUMNS);

            // 2️⃣ Data cell style
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setVerticalAlignment(VerticalAlignment.TOP);

            int rowIndex = 3; // DATA starts after headers

            // 3️⃣ Write data rows
            for ( Map<String, Object> dto : data) {
                Row row = sheet.createRow(rowIndex++);
                int colIndex = 0;
                for (ExportColumn<Map<String, Object>> col : JamabandiExportSchema.COLUMNS) {
                    Cell cell = row.createCell(colIndex++);
                    String value = col.valueGetter().apply(dto);
                    cell.setCellValue(value == null ? "" : value);
                    cell.setCellStyle(dataStyle);
                }
            }

            // 4️⃣ Auto-size columns
            for (int i = 0; i < totalColumns; i++) {
                sheet.autoSizeColumn(i);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Excel export failed", e);
        }
    }


    private <T> void mergeSameHeaders(
        Sheet sheet,
        List<ExportColumn<T>> columns,
        int rowIndex,
        Function<ExportColumn<T>, String> extractor
    ) {
        int start = 0;

        while (start < columns.size()) {
            String value = extractor.apply(columns.get(start));
            int end = start;

            while (end + 1 < columns.size()
                    && Objects.equals(
                        extractor.apply(columns.get(end + 1)),
                        value
                    )) {
                end++;
            }

            if (end > start && value != null && !value.isBlank()) {
                sheet.addMergedRegion(
                    new CellRangeAddress(rowIndex, rowIndex, start, end)
                );
            }
            start = end + 1;
        }
    }

    private <T> void mergeVerticalIfBottomEmpty(Sheet sheet, List<ExportColumn<T>> columns) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).bottomHeader() == null || columns.get(i).bottomHeader().isBlank()) {
                sheet.addMergedRegion(
                    new CellRangeAddress(1, 2, i, i)
                );
            }
        }
    }


    private <T> int createExcelHeaders(
    Sheet sheet,
    Workbook workbook,
    List<ExportColumn<T>> columns
    ) {
        Row topRow = sheet.createRow(0);
        Row midRow = sheet.createRow(1);
        Row bottomRow = sheet.createRow(2);

        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        int colIndex = 0;
        for (ExportColumn<T> col : columns) {

            Cell topCell = topRow.createCell(colIndex);
            topCell.setCellValue(col.topHeader());
            topCell.setCellStyle(headerStyle);

            Cell midCell = midRow.createCell(colIndex);
            midCell.setCellValue(col.midHeader());
            midCell.setCellStyle(headerStyle);

            Cell bottomCell = bottomRow.createCell(colIndex);
            bottomCell.setCellValue(col.bottomHeader());
            bottomCell.setCellStyle(headerStyle);

            colIndex++;
        }

        mergeSameHeaders(sheet, columns, 0, ExportColumn::topHeader);
        mergeSameHeaders(sheet, columns, 1, ExportColumn::midHeader);
        mergeVerticalIfBottomEmpty(sheet, columns);

        return colIndex;
    }



    private void addPdfHeaders(
    PdfPTable table,
    List<ExportColumn<Map<String, Object>>> columns
    ) {

        com.itextpdf.text.Font headerFont = arabicHeaderFont();

        // ---------- TOP HEADER ----------
        Map<String, Long> topGroups = columns.stream()
                .collect(Collectors.groupingBy(
                        ExportColumn::topHeader,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        for (Map.Entry<String, Long> entry : topGroups.entrySet()) {
            PdfPCell cell = new PdfPCell(
                new Phrase(safe(entry.getKey()), headerFont)
            );
            cell.setColspan(entry.getValue().intValue());
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(4f);
            cell.setNoWrap(true);
            table.addCell(cell);
        }

        // ---------- MID HEADER ----------
        Map<String, Long> midGroups = columns.stream()
                .collect(Collectors.groupingBy(
                        ExportColumn::midHeader,
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        for (Map.Entry<String, Long> entry : midGroups.entrySet()) {
            PdfPCell cell = new PdfPCell(
                new Phrase(safe(entry.getKey()), headerFont)
            );
            cell.setColspan(entry.getValue().intValue());
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // ---------- BOTTOM HEADER ----------
        for (ExportColumn<Map<String, Object>> col : columns) {
            PdfPCell cell = new PdfPCell(
                new Phrase(safe(col.bottomHeader()), headerFont)
            );
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
    }


    private String safe(String v) {
        return v == null ? "" : v;
    }


    private byte[] generatePdf(List<Map<String, Object>> data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, out);
            document.open();

            if (data == null || data.isEmpty()) {
                document.add(new Paragraph("No records found for selected filters."));
                document.close();
                return out.toByteArray();
            }

            int columnCount = JamabandiExportSchema.COLUMNS.size();
            PdfPTable table = new PdfPTable(columnCount);
            table.setWidthPercentage(100);

            float[] widths = new float[columnCount];
            Arrays.fill(widths, 1f);
            table.setWidths(widths);

            // Headers
            addPdfHeaders(table, JamabandiExportSchema.COLUMNS);
            table.setHeaderRows(3);

            // Data rows
            for (Map<String, Object> row : data) {
                for (ExportColumn<Map<String, Object>> col : JamabandiExportSchema.COLUMNS) {
                    String value = col.valueGetter().apply(row);
                    PdfPCell cell = new PdfPCell(
                            new Phrase(value == null ? "" : value)
                    );
                    table.addCell(cell);
                }
            }

            document.add(table);   // ✅ This creates the page
            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("PDF export failed", e);
        }
    }

    private static com.itextpdf.text.Font arabicHeaderFont;
    private synchronized com.itextpdf.text.Font arabicHeaderFont() {

        if (arabicHeaderFont != null) {
            return arabicHeaderFont;
        }

        try {
            InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("fonts/NotoNaskhArabic-Regular.ttf");

            if (is == null) {
                throw new IllegalStateException("Arabic font not found in classpath");
            }

            byte[] fontBytes = is.readAllBytes();

            BaseFont bf = BaseFont.createFont(
                "NotoNaskhArabic-Regular.ttf",
                BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED,
                true,
                fontBytes,
                null
            );

            arabicHeaderFont = new com.itextpdf.text.Font(
                bf, 12, com.itextpdf.text.Font.BOLD
            );

            return arabicHeaderFont;

        } catch (Exception e) {
            throw new RuntimeException("Unable to load Arabic font", e);
        }
    }

    public Map<String, Object> getDistrictLevelCounts() {
        return jmKhasraDetailRepository.getDistrictLevelCounts();
    }


    public Map<String, Object> getTehsilLevelCounts(Long districtId) {
        return jmKhasraDetailRepository.getTehsilLevelCounts(districtId);
    }


    public Map<String, Object> getVillageLevelCounts(Long districtId, Long tehsilId) {
        return jmKhasraDetailRepository.getVillageLevelCounts(districtId, tehsilId);
    }


    public Map<String, Object> getMISReport(
            String reportType,
            Long districtId,
            Long tehsilId,
            int pageIndex,
            int pageSize) {

        int offset = pageIndex * pageSize;
        Map<String, Object> res = new HashMap<>();

        switch (reportType) {

            case "DISTRICT":
                res.put("rows", jmKhasraDetailRepository.getDistrictMISReport(pageSize, offset));
                res.put("total", jmKhasraDetailRepository.getDistrictMISReportCount());
                break;

            case "TEHSIL":
                res.put("rows", jmKhasraDetailRepository.getTehsilMISReport(districtId, pageSize, offset));
                res.put("total", jmKhasraDetailRepository.getTehsilMISReportCount(districtId));
                break;

            case "VILLAGE":
                res.put("rows", jmKhasraDetailRepository.getVillageMISReport(districtId, tehsilId, pageSize, offset));
                res.put("total", jmKhasraDetailRepository.getVillageMISReportCount(districtId, tehsilId));
                break;

            default:
                throw new IllegalArgumentException("Invalid reportType");
        }

        return res;
    }



    private static Map<String, Double> normalizeArea(double kanal, double marla) {
        if (marla >= 20) {
            kanal = kanal + Math.floor(marla / 20);
            marla = marla % 20;
        }
        Map<String, Double> res = new HashMap<>();
        res.put("kanal", kanal);
        res.put("marla", marla);
        return res;
    }


    public List<Map<String, Object>> groupByKhasraAndKhataBackend(
        List<Map<String, Object>> data
    ) {

        List<Map<String, Object>> result = new ArrayList<>();

        Set<String> seenOwners = new HashSet<>();
        Set<String> seenKhata = new HashSet<>();

        List<Map<String, Object>> khataRows = new ArrayList<>();

        double khewatKanalTotal = 0;
        double khewatMarlaTotal = 0;

        String currentKhewatNo = null;

        for (int i = 0; i < data.size(); i++) {

            Map<String, Object> row = data.get(i);
            Map<String, Object> next = (i + 1 < data.size()) ? data.get(i + 1) : null;

            currentKhewatNo = String.valueOf(row.get("khewat_no"));

            double kanal = row.get("area_kanal") == null ? 0
                    : Double.parseDouble(row.get("area_kanal").toString());

            double marla = row.get("area_marla") == null ? 0
                    : Double.parseDouble(row.get("area_marla").toString());

            Map<String, Double> normalized = normalizeArea(kanal, marla);
            kanal = normalized.get("kanal");
            marla = normalized.get("marla");

            // ===================== Khasra merge =====================
            Map<String, Object> existing = null;
            for (Map<String, Object> r : khataRows) {
                if (Objects.equals(r.get("khasra_no"), row.get("khasra_no"))) {
                    existing = r;
                    break;
                }
            }

            if (existing != null) {

                List<Map<String, Object>> soilDetails =
                        (List<Map<String, Object>>) existing.get("soil_details");

                Map<String, Object> soil = new HashMap<>();
                soil.put("qism_zameen", row.get("qism_zameen"));
                soil.put("area_kanal", kanal);
                soil.put("area_marla", marla);
                soilDetails.add(soil);

                double totalKanal = (double) existing.get("totalKanal") + kanal;
                double totalMarla = (double) existing.get("totalMarla") + marla;

                Map<String, Double> norm = normalizeArea(totalKanal, totalMarla);
                existing.put("totalKanal", norm.get("kanal"));
                existing.put("totalMarla", norm.get("marla"));

            } else {

                String ownerKey = row.get("khewat_no") + "_" + row.get("owner_str");
                boolean showOwner = !seenOwners.contains(ownerKey);
                if (showOwner) seenOwners.add(ownerKey);

                String khataKey = String.valueOf(row.get("khata_no"));
                boolean showKhata = !seenKhata.contains(khataKey);
                if (showKhata) seenKhata.add(khataKey);

                Map<String, Object> newRow = new HashMap<>(row);

                List<Map<String, Object>> soilDetails = new ArrayList<>();
                Map<String, Object> soil = new HashMap<>();
                soil.put("qism_zameen", row.get("qism_zameen"));
                soil.put("area_kanal", kanal);
                soil.put("area_marla", marla);
                soilDetails.add(soil);

                newRow.put("soil_details", soilDetails);
                newRow.put("totalKanal", kanal);
                newRow.put("totalMarla", marla);
                newRow.put("showOwner", showOwner);
                newRow.put("showKhata", showKhata);

                khataRows.add(newRow);
            }

            // ===================== Khewat totals =====================
            khewatKanalTotal += kanal;
            khewatMarlaTotal += marla;

            boolean khataChange = next == null
                    || !Objects.equals(row.get("khataId"), next.get("khataId"));

            boolean khewatChange = next == null
                    || !Objects.equals(row.get("khewat_no"), next.get("khewat_no"));

            // ===================== Push Khata total =====================
            if (khataChange) {

                double sumKanal = 0;
                double sumMarla = 0;

                for (Map<String, Object> r : khataRows) {
                    sumKanal += (double) r.get("totalKanal");
                    sumMarla += (double) r.get("totalMarla");
                }

                Map<String, Double> norm = normalizeArea(sumKanal, sumMarla);

                result.addAll(khataRows);

                Map<String, Object> khataTotalRow = new HashMap<>();
                khataTotalRow.put("isKhataTotalRow", true);
                khataTotalRow.put("khasra_no", "Total Area For Khata");
                khataTotalRow.put("totalKanal", norm.get("kanal"));
                khataTotalRow.put("totalMarla", norm.get("marla"));
                khataTotalRow.put("soil_details", Collections.emptyList());
                khataTotalRow.put("fullRow", true);

                result.add(khataTotalRow);
                khataRows.clear();
            }

            // ===================== Push Khewat total =====================
            if (khewatChange) {
                Map<String, Double> norm = normalizeArea(
                    khewatKanalTotal,
                    khewatMarlaTotal
                );

                Map<String, Object> khewatTotalRow = new HashMap<>();
                khewatTotalRow.put("isKhewatTotalRow", true);
                khewatTotalRow.put("khewat_no", currentKhewatNo);
                khewatTotalRow.put("khasra_no", "Total Area For Khewat");
                khewatTotalRow.put("totalKanal", norm.get("kanal"));
                khewatTotalRow.put("totalMarla", norm.get("marla"));
                khewatTotalRow.put("soil_details", Collections.emptyList());
                khewatTotalRow.put("fullRow", true);
                result.add(khewatTotalRow);
                khewatKanalTotal = 0;
                khewatMarlaTotal = 0;
            }
        }

        return result;
    }




}
