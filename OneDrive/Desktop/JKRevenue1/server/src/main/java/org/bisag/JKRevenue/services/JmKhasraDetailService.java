package org.bisag.JKRevenue.services;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.AssignedVillage;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.enums.JamabandiStatus;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.jamabandi.JmMutationDetail;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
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
import org.bisag.JKRevenue.utils.TransliterationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;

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

    @Autowired
    JmSoilDetailService jmSoilDetailService;

    @SuppressWarnings("null")
    public static List<Long> getVillageIdsForUser(User user, JsonNode json) {
        Role role = user.getRoles().stream().findFirst().orElse(null);

        return switch (role != null ? role.getName() : null) {
            case ERole.ROLE_NAIB_TEHSILDAR,
                    ERole.ROLE_GIRDAWAR,
                    ERole.ROLE_PATWARI ->
                user.getAssignedVillages()
                        .stream()
                        .map(AssignedVillage::getVillageId)
                        .toList();
            default -> List.of(json.get("filters").get("village").asLong());
        };
    }

    private void handleJamabandiExport(JsonNode json, User user, HttpServletResponse response) throws Exception {
        if (!json.has("filters") || !json.get("filters").has("village")) {
            throw new IllegalArgumentException("Village is required for Jamabandi export");
        }
        // System.out.println("Handling Jamabandi export...");
        Long villageId = json.get("filters").get("village").asLong();
        for (Role r : user.getRoles()) {
            if (r.getName().equals(ERole.ROLE_PATWARI)) {
                villageId = user.getAssignedVillages().stream()
                        .map(AssignedVillage::getVillageId)
                        .collect(Collectors.toList()).get(0);
                break;
            }
        }
        // System.out.println("villageId: " + villageId);
        List<JamabandiSummaryDto> rawRows = jmKhasraDetailRepository.exportJamabandiByVillage("", villageId, null, null,
                null, user.getUsername());
        List<Map<String, Object>> exportRows = exportService.buildJamabandiExportMaps(rawRows);
        Map<String, Object> counts = jmKhasraDetailRepository.getVillageKhewatKhataKhasraCount(villageId);
        List<Map<String, Object>> soilSummary = jmSoilDetailRepository.getSoilSummaryByVillage(villageId);
        Map<String, Object> exportContext = new HashMap<>();
        exportContext.put("villageId", villageId);
        exportContext.put("soilSummary", soilSummary);
        exportContext.put("totalKhewat", counts.get("total_khewat"));
        exportContext.put("totalKhata", counts.get("total_khata"));
        exportContext.put("totalKhasra", counts.get("total_khasra"));
        exportService.export(json, exportRows, response, exportContext);
    }

    private boolean isExportRequest(JsonNode json) {
        return json != null
                && json.has("reportKey")
                && !json.get("reportKey").asText().isEmpty();
    }

    public Map<String, Object> getJamabandi(JsonNode json, User user, HttpServletResponse httpResponse) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (isExportRequest(json)) {
                // System.out.println("Export request detected(inside
                // jmKhasraDetailService)...");
                handleJamabandiExport(json, user, httpResponse);
                return null;
            }

            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";

            JsonNode selectedData = json.path("selectedData");

            String khewatId = selectedData.path("khewat").asText(null);
            String khataId = selectedData.path("khata").asText(null);
            String khasraId = selectedData.path("khasra").asText(null);

            JsonNode langNode = selectedData.path("lang");

            String lang = (langNode == null || langNode.isMissingNode() || langNode.asText().isEmpty())
                    ? "en_in"
                    : langNode.asText();

            String convertTo = "ur_in";
            boolean transrev = "en_in".equals(lang);

            // List<Long> villId = new ArrayList<>();

            // // role handling
            // for (Role r : user.getRoles()) {
            // if (r.getName().equals(ERole.ROLE_PATWARI)) {
            // villId = getVillageIdsForUser(user, json);
            // break;
            // }
            // }

            List<JamabandiSummaryDto> result = jmKhasraDetailRepository.findAllJamabandi(search, khewatId,
                    khataId, khasraId, user.getUsername());
            List<Map<String, Object>> map = objectMapper.convertValue(
                    result,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            // response
            response.put("draw", draw);
            response.put("data", modified);
            response.put("recordsTotal", result.size());
            response.put("recordsFiltered", result.size());
            response.put("statusCode", "1");
        } catch (Exception e) {
            boolean isExport = isExportRequest(json);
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

    public Map<String, Object> getJamabandiCount(User user, JsonNode json) {
        try {

            Set<Role> roles = user.getRoles();
            ERole userRole = roles.stream().findFirst().orElse(null).getName();
            List<Long> villages = new ArrayList<>();

            Long requestedDistrictId = json.path("districtId").asLong(0);
            Long requestedTehsilId = json.path("tehsilId").asLong(0);
            Long requestedVillageId = json.path("villageId").asLong(0);

            // for (Role r : roles) {
            // // Long requestedDistrictId = json.path("districtId").asLong(0);
            // // Long requestedTehsilId = json.path("tehsilId").asLong(0);
            // // Long requestedVillageId = json.path("villageId").asLong(0);
            // userRole = r.getName();
            // if (userRole.equals(ERole.ROLE_TEHSILDAR) ||
            // userRole.equals(ERole.ROLE_NAIB_TEHSILDAR)) {
            // villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // } else if (userRole.equals(ERole.ROLE_PATWARI)) {
            // villages = Collections.singletonList(user.getVillageId());
            // }
            // else if(userRole.equals(ERole.ROLE_DISTRICT_ADMIN)){

            // if(requestedTehsilId!=0 && requestedVillageId==0){
            // villages = jkVillageService.getVillageListByTehsil(requestedTehsilId);
            // System.out.println("requestedTehsilId "+user.getTehsilId());

            // }
            // else if(requestedVillageId!=0){
            // System.out.println("requestedVillageId "+requestedVillageId);
            // villages = List.of(requestedVillageId);
            // }

            // }
            // }

            if (requestedDistrictId != 0 && requestedTehsilId == 0 && requestedVillageId == 0) {
                villages = jkVillageService.getVillageListByDistrict(requestedDistrictId);
            } else if (requestedTehsilId != 0 && requestedVillageId == 0) {
                if (userRole.equals(ERole.ROLE_NAIB_TEHSILDAR) || userRole.equals(ERole.ROLE_GIRDAWAR)) {
                    villages = user.getAssignedVillages().stream()
                            .map(AssignedVillage::getVillageId)
                            .collect(Collectors.toList());
                } else {
                    villages = jkVillageService.getVillageListByTehsil(requestedTehsilId);
                }
            } else if (requestedVillageId != 0) {
                villages = List.of(requestedVillageId);
            }

            // System.out.println("roles " +
            // roles.stream().map(Role::getName).collect(Collectors.toList()));
            // System.out.println("villages " + villages);

            Map<String, Object> jamabandiCount = jmKhasraDetailRepository.findJamabandiCount(villages);
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

    public JsonNode getJamabandiByKhasraId(String khasraId) {
        try {
            JamabandiSummaryDto jamabandiByKhasra = jmKhasraDetailRepository.findJamabandiByKhasraId(khasraId);
            // System.out.println("QUERY OUTPUT: " + jamabandiByKhasra);
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jamabandiNode = mapper.valueToTree(jamabandiByKhasra);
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
            String errorDesc = jamabandi.path("errorDescription").asText();
            String lagganMall = jamabandi.path("lagganMall").asText();
            String lagganSiva = jamabandi.path("lagganSiva").asText();
            String khewatRemark = jamabandi.path("khewatRemark").asText();
            String khataRemark = jamabandi.path("khataRemark").asText();
            String khasraRemark = jamabandi.path("khasraRemark").asText();

            // Fetch entities
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
            JmKhewatDetail jmKhewat = jmKhewatDetailService.findByKhewatId(khewatId);
            JmKhewatKhata jmKhata = jmKhewatKhataService.findByKhKhataId(khataId);
            // List<JmMutationDetail> khasraMutations =
            // jmMutationDetailRepository.findByKhasraId(khasraId);

            // User userData = userRepository.findById(user.getId()).get();

            List<JmMutationDetail> updatedMutations = new ArrayList<>();
            List<String> mutNumbers = new ArrayList<>();
            List<String> mutTypeList = new ArrayList<>();

            List<String> soilTypes = new ArrayList<>();
            List<JmSoilDetail> updatedSoilDet = new ArrayList<>();

            // ✅ Save history before any update (if not exists)
            List<JamabandiHistory> existingHistory = jamabandiHistoryRepository.findByKhasraId(khasraId);
            if (existingHistory.isEmpty()) {
                jamabandiHistoryRepository
                        .save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), "", "", user, "JAMABANDI"));
            }

            // Decide if rollback or normal update
            if ("JAMABANDI_REJECTED".equals(status)) {

                jamabandiHistoryRepository.save(
                        createHistoryFromJson(getJamabandiByKhasraId(khasraId), status, remark, user, "JAMABANDI"));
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
                jmKhasra.setKhasraRemark(firstHistory.get(0).getKhasraRemark());

                // rollback Khewat
                jmKhewat.setKhewatNo(firstHistory.get(0).getKhewat_no());
                jmKhewat.setOldKhewatNo(firstHistory.get(0).getOld_khewat_no());
                jmKhewat.setOwnerStr(firstHistory.get(0).getOwner_str());
                jmKhewat.setTarafPattiNm(firstHistory.get(0).getTaraf_patti_nm());
                jmKhewat.setKhewatRemark(firstHistory.get(0).getKhewatRemark());
                // jmKhewat.setKhewatRemark(remark);

                // rollback Khata
                jmKhata.setKhataNo(firstHistory.get(0).getKhata_no());
                jmKhata.setOldKhataNo(firstHistory.get(0).getOld_khata_no());
                jmKhata.setKastStr(firstHistory.get(0).getKast_str());
                jmKhata.setKhataRemarks(firstHistory.get(0).getKhataRemarks());
                jmKhata.setLagganMall(firstHistory.get(0).getLagganMall());
                jmKhata.setLagganSiva(firstHistory.get(0).getLagganSiva());

                // rollback mutations
                if (!mutationJson.isEmpty()) {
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
                } else {
                    // mutNumbers.add("");
                    // mutTypeList.add("");
                    mutationDetailRepository.deleteByKhasraId(khasraId);
                }

                // rollback soils
                if (!soilJson.isEmpty()) {
                    for (JsonNode slDt : soilJson) {
                        Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository
                                .findById(slDt.get("soildetid").asText());
                        if (jmSoilDet.isPresent()) {
                            BigDecimal kanal = new BigDecimal(slDt.path("area_kanal").asText("0"));
                            BigDecimal marla = new BigDecimal(slDt.path("area_marla").asText("0"));
                            BigDecimal totalSqFt = kanal.multiply(new BigDecimal("20")).add(marla)
                                    .multiply(new BigDecimal("272"));
                            BigDecimal marabbaSqft = new BigDecimal(slDt.path("marabbaFoot").asText("0"));

                            jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                            jmSoilDet.get().setAreaKanal(kanal);
                            jmSoilDet.get().setAreaMarla(marla);
                            jmSoilDet.get().setAreaSqft(totalSqFt);
                            jmSoilDet.get().setAreaSqftMarabba(marabbaSqft);

                            updatedSoilDet.add(jmSoilDet.get());

                            Optional<JkSoilTyp> jkSoilTyp = jkSoilTypRepository.findById(slDt.get("soil_id").asText());
                            soilTypes.add(jkSoilTyp.get().getSoilNameE());
                        }
                    }
                } else {
                    jmSoilDetailRepository.deleteByKhasraId(khasraId);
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
                jmKhasra.setKhasraRemark(khasraRemark);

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
                jmKhewat.setStatus(String.valueOf(JamabandiStatus.JAMABANDI_UNDER_PROCESS));
                jmKhewat.setKhewatRemark(khewatRemark);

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
                jmKhata.setKhataRemarks(khataRemark);

                if (lagganMall != null && !lagganMall.isEmpty()) {
                    jmKhata.setLagganMall(new BigDecimal(lagganMall));
                }

                if (lagganSiva != null && !lagganSiva.isEmpty()) {
                    jmKhata.setLagganSiva(new BigDecimal(lagganSiva));
                }

                // Update mutations
                JsonNode mutationNode = jamabandi.path("selectedMutationType");
                if (!mutationNode.isEmpty()) {
                    for (JsonNode mtDet : mutationNode) {
                        JmMutationDetail jmMutDet = mutationDetailRepository
                                .findByMutdtlId(mtDet.path("mutdtl_id").asText());
                        if (jmMutDet != null) {
                            jmMutDet.setMutNo(mtDet.path("mut_no").asText());
                            jmMutDet.setMutType(mtDet.path("mut_type").asText());
                            updatedMutations.add(jmMutDet);

                            mutNumbers.add(mtDet.path("mut_no").asText());
                            mutTypeList.add(mtDet.path("mut_type_e").asText());
                        } else {
                            jmMutationDetailService.insertMutationDtlRecord(mtDet.path("mut_no").asText(),
                                    mtDet.path("mut_type").asText(), khasraId);
                        }
                    }
                }

                // Update soils
                JsonNode soilNode = jamabandi.path("selectedSoilType");
                if (!soilNode.isEmpty()) {
                    for (JsonNode slDt : soilNode) {
                        if (slDt.get("soildetid") != null) {
                            Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository
                                    .findById(slDt.get("soildetid").asText());
                            if (jmSoilDet.isPresent()) {

                                // System.out.println("slDt: " + slDt);
                                BigDecimal kanal = new BigDecimal(slDt.path("area_kanal").asText("0"));
                                BigDecimal marla = new BigDecimal(slDt.path("area_marla").asText("0"));

                                BigDecimal totalSqFt = kanal.multiply(new BigDecimal("20")).add(marla)
                                        .multiply(new BigDecimal("272"));
                                BigDecimal marabbaSqft = new BigDecimal(slDt.get("marabbaFoot").asText("0"));

                                // System.out.println("marla: " + marla);
                                // if (slDt.has("marabbaFoot") && !slDt.get("marabbaFoot").asText().isEmpty()) {
                                // marabbaSqft = new BigDecimal(slDt.get("marabbaFoot").asText());
                                // } else if (slDt.has("area_sqft_marabba") &&
                                // !slDt.get("area_sqft_marabba").asText().isEmpty()) {
                                // marabbaSqft = new BigDecimal(slDt.get("area_sqft_marabba").asText());
                                // }

                                jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                                jmSoilDet.get().setAreaKanal(kanal);
                                jmSoilDet.get().setAreaMarla(marla);
                                jmSoilDet.get().setAreaSqft(totalSqFt);
                                jmSoilDet.get().setAreaSqftMarabba(marabbaSqft);

                                updatedSoilDet.add(jmSoilDet.get());

                                Optional<JkSoilTyp> jkSoilTyp = jkSoilTypRepository
                                        .findById(slDt.get("soil_id").asText());
                                soilTypes.add(jkSoilTyp.get().getSoilNameE());
                            }
                        } else {
                            jmSoilDetailService.insertJamabandiSoilRecord(slDt, user, khasraId,
                                    jmKhasra.getVillageId());
                        }
                    }
                }

            }

            // Save entities
            JmKhasraDetail savedJmKhasra = jmKhasraDetailRepository.save(jmKhasra);
            jmKhewatDetailRepository.save(jmKhewat);
            jmKhewatKhataRepository.save(jmKhata);
            mutationDetailRepository.saveAll(updatedMutations);
            jmSoilDetailRepository.saveAll(updatedSoilDet);

            boolean isAllKhewatApproved = jmKhasraDetailRepository
                    .isAllKhasraApprovedInKhewat(savedJmKhasra.getKhewatId());
            if (isAllKhewatApproved) {
                JmKhewatDetail finalKhewat = jmKhewatDetailRepository.findByKhewatId(savedJmKhasra.getKhewatId());
                finalKhewat.setStatus("");
                jmKhewatDetailRepository.save(finalKhewat);
            }

            // Recalculate totals
            List<JmSoilDetail> jmSoDet = jmSoilDetailRepository.findByKhasraId(khasraId);
            BigDecimal totalKanal = jmSoDet.stream().map(JmSoilDetail::getAreaKanal).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalMarla = jmSoDet.stream().map(JmSoilDetail::getAreaMarla).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalMarabba = jmSoDet.stream().map(JmSoilDetail::getAreaSqftMarabba).filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            jmKhasra.setAreaKanal(totalKanal);
            jmKhasra.setAreaMarla(totalMarla);
            jmKhasra.setAreaSqftMarabba(totalMarabba);
            jmKhasraDetailRepository.save(jmKhasra);

            if (!"JAMABANDI_REJECTED".equals(status)) {
                jamabandiHistoryRepository
                        .save(createHistoryFromJson(getJamabandiByKhasraId(khasraId), status, remark, user,
                                "JAMABANDI"));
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

    private JamabandiHistory createHistoryFromJson(JsonNode json, String status, String remark, User userData,
            String submissionType) {
        JamabandiHistory history = new JamabandiHistory();
        history.fromJson(json, status, remark, userData, submissionType);
        return history;
    }

    // public Map<String, Object> getHistoryByKhasra(JsonNode json) {
    // Map<String, Object> response = new HashMap<>();
    // try {
    // int page = json.has("page") ? json.get("page").asInt() : 0;
    // int size = json.has("size") ? json.get("size").asInt() : 10;
    // int draw = json.has("draw") ? json.get("draw").asInt() : 1;
    // String search = json.has("search") ? json.get("search").asText() : "";
    // // String status = json.has("status") ? json.get("status").asText() : "";
    // String khasraId = json.get("khasraId").asText();
    // // Long villId= 5686L;
    // String sortDirection = json.get("sortDirection").asText();
    // String sortField = json.get("sortField").asText();
    // PageRequest pageable = PageRequest.of(page, size,
    // Sort.by(Sort.Direction.fromString(sortDirection), sortField));

    // String lang="en_in";
    // String convertTo = "ur_in";
    // boolean transrev = "en_in".equals(lang);

    // Page<JamabandiHistoryDto> result =
    // jamabandiHistoryRepository.findHistoryByKhasraId(search, khasraId, pageable);

    // List<Map<String, Object>> map = objectMapper.convertValue(
    // result.getContent(),
    // new TypeReference<List<Map<String, Object>>>() {
    // });
    // List<Map<String, Object>> modified =
    // transliterationUtil.processTransliteration(map, convertTo, transrev);

    // response.put("draw", draw);
    // response.put("data", modified);
    // //response.put("data", result.getContent());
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

    // Helper method to convert status codes to readable format
    private String convertStatusToReadable(String status) {
        if (status == null || status.isEmpty()) {
            return "";
        }

        switch (status.toUpperCase()) {
            case "JAMABANDI_APPROVED":
                return "Freezed";
            case "JAMABANDI_REOPENED":
                return "Unfreezed";
            case "JAMABANDI_EDITED":
                return "Edited";
            case "JAMABANDI_SUBMITTED":
                return "Pending";
            case "JAMABANDI_VERIFIED":
                return "Verified";
            case "JAMABANDI_RESUBMITTED":
                return "Re-submitted";
            case "JAMABANDI_REJECTED":
                return "Rejected";
            case "JAMABANDI_CLARIFICATION_REQUIRED":
                return "Sent For Clarification";
            case "JAMABANDI_UNDER_VERIFICATION":
                return "Verification Pending";
            case "MUTATION_SUBMITTED":
                return "Mutated";
            default:
                return "";
        }
    }

    // public Map<String, Object> getHistoryByKhasra(JsonNode json,
    // HttpServletResponse response) {
    // Map<String, Object> responseMap = new HashMap<>();
    // try {
    // String reportKey = json.has("reportKey") ? json.get("reportKey").asText() :
    // "";

    // int page = json.has("page") ? json.get("page").asInt() : 0;
    // int size = json.has("size") ? json.get("size").asInt() : 10;
    // int draw = json.has("draw") ? json.get("draw").asInt() : 1;
    // String search = json.has("search") ? json.get("search").asText() : "";

    // String khasraId;
    // if (json.has("filters") && json.get("filters").has("khasraId")) {
    // khasraId = json.get("filters").get("khasraId").asText();
    // } else {
    // khasraId = json.has("khasraId") ? json.get("khasraId").asText() : "";
    // }

    // if (khasraId == null || khasraId.isEmpty()) {
    // responseMap.put("statusCode", "0");
    // responseMap.put("message", "Khasra ID required");
    // return responseMap;
    // }

    // String sortDirection = json.has("sortDirection") ?
    // json.get("sortDirection").asText() : "DESC";
    // String sortField = json.has("sortField") ? json.get("sortField").asText() :
    // "updatedDate";

    // String lang = "en_in";
    // String convertTo = "ur_in";
    // boolean transrev = "en_in".equals(lang);

    // if (!reportKey.isEmpty()) {
    // PageRequest exportPageable = PageRequest.of(0, Integer.MAX_VALUE,
    // Sort.by(Sort.Direction.fromString(sortDirection), sortField));

    // Page<JamabandiHistoryDto> exportResult = jamabandiHistoryRepository
    // .findHistoryByKhasraId(search, khasraId, exportPageable);

    // List<Map<String, Object>> exportMap = objectMapper.convertValue(
    // exportResult.getContent(),
    // new TypeReference<List<Map<String, Object>>>() {}
    // );

    // List<Map<String, Object>> exportData =
    // transliterationUtil.processTransliteration(exportMap, convertTo, transrev);

    // for (int i = 0; i < exportData.size(); i++) {
    // Map<String, Object> row = exportData.get(i);
    // String status = row.get("status") != null ? row.get("status").toString() :
    // "";
    // row.put("status", convertStatusToReadable(status));
    // }

    // exportService.export(json, exportData, response);
    // return null;
    // }

    // PageRequest pageable = PageRequest.of(page, size,
    // Sort.by(Sort.Direction.fromString(sortDirection), sortField));

    // Page<JamabandiHistoryDto> result = jamabandiHistoryRepository
    // .findHistoryByKhasraId(search, khasraId, pageable);

    // List<Map<String, Object>> map = objectMapper.convertValue(
    // result.getContent(),
    // new TypeReference<List<Map<String, Object>>>() {}
    // );

    // List<Map<String, Object>> modified = transliterationUtil
    // .processTransliteration(map, convertTo, transrev);

    // responseMap.put("draw", draw);
    // responseMap.put("data", modified);
    // responseMap.put("recordsTotal", result.getTotalElements());
    // responseMap.put("recordsFiltered", result.getTotalElements());
    // responseMap.put("statusCode", "1");
    // } catch (Exception e) {
    // e.printStackTrace();
    // responseMap.put("statusCode", "0");
    // responseMap.put("message", "Error fetching history: " + e.getMessage());
    // }

    // return responseMap;
    // }

    public Map<String, Object> getHistoryByKhasra(JsonNode json, HttpServletResponse response) {
        Map<String, Object> responseMap = new HashMap<>();
        try {
            String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";

            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";

            String khasraId;
            if (json.has("filters") && json.get("filters").has("khasraId")) {
                khasraId = json.get("filters").get("khasraId").asText();
            } else {
                khasraId = json.has("khasraId") ? json.get("khasraId").asText() : "";
            }

            if (khasraId == null || khasraId.isEmpty()) {
                responseMap.put("statusCode", "0");
                responseMap.put("message", "Khasra ID required");
                return responseMap;
            }

            String sortDirection = json.has("sortDirection") ? json.get("sortDirection").asText() : "DESC";
            String sortField = json.has("sortField") ? json.get("sortField").asText() : "updatedDate";

            String lang = "en_in";
            String convertTo = "ur_in";
            boolean transrev = "en_in".equals(lang);

            if (!reportKey.isEmpty()) {
                PageRequest exportPageable = PageRequest.of(0, Integer.MAX_VALUE,
                        Sort.by(Sort.Direction.fromString(sortDirection), sortField));

                Page<JamabandiHistoryDto> exportResult = jamabandiHistoryRepository.findHistoryByKhasraId(search,
                        khasraId, exportPageable);

                List<Map<String, Object>> exportMap = objectMapper.convertValue(exportResult.getContent(),
                        new TypeReference<List<Map<String, Object>>>() {
                        });

                List<Map<String, Object>> exportData = transliterationUtil
                        .processTransliteration(exportMap, convertTo, transrev);

                // Convert status to readable format for export (both Excel and PDF)
                for (int i = 0; i < exportData.size(); i++) {
                    Map<String, Object> row = exportData.get(i);

                    String status = row.get("status") != null ? row.get("status").toString() : "";
                    row.put("status", convertStatusToReadable(status));
                }

                exportService.export(json, exportData, response);
                return null;
            }

            // Normal table request - with pagination
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

            Page<JamabandiHistoryDto> result = jamabandiHistoryRepository.findHistoryByKhasraId(search, khasraId,
                    pageable);

            List<Map<String, Object>> map = objectMapper.convertValue(result.getContent(),
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            responseMap.put("draw", draw);
            responseMap.put("data", modified);
            responseMap.put("recordsTotal", result.getTotalElements());
            responseMap.put("recordsFiltered", result.getTotalElements());
            responseMap.put("statusCode", "1");

        } catch (Exception e) {
            e.printStackTrace();
            responseMap.put("statusCode", "0");
            responseMap.put("message", "Error fetching history: " + e.getMessage());
        }

        return responseMap;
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

            // String newOwner = mutation.getNewOwners();
            // String remark = "Seller Owners: " + newOwner;

            String remark = mutation.getRemarks();
            // List<MutationSoilDetail>
            // mutSilDet=mutationSoilDetailRepository.findByMutationId(mutation.getId());

            // List<JmSoilDetail> newSoilDet = new ArrayList<>();
            // for (MutationSoilDetail newSlDt : mutSilDet) {

            // if (newSlDt!=null) {
            // BigDecimal newKanal = newSlDt.getAreaKanal();
            // BigDecimal newMarla = newSlDt.getAreaMarla();
            // BigDecimal newMarabba = newSlDt.getAreaSqftMarabba();

            // BigDecimal newTotalSqFt = newKanal.multiply(new BigDecimal("20"))
            // .add(newMarla)
            // .multiply(new BigDecimal("272"));

            // JmSoilDetail newSoilAreaData = JmSoilDetail.builder()
            // .soilTypId(newSlDt.getSoilTypId())
            // .areaKanal(newKanal)
            // .areaMarla(newMarla)
            // .areaSqft(newTotalSqFt)
            // .areaSqftMarabba(newMarabba)
            // .villId(new BigDecimal(villId))
            // .build();

            // jmSoilDetailRepository.save(newSoilAreaData);
            // //newSoilDet.add(newSoilAreaData);

            // }
            // }

            JmKhasraDetail jmKhasraDetail = JmKhasraDetail.builder()
                    .khewatId(khewatId)
                    .khKhataId(newKhKahataID)
                    .khasraNo(mutation.getNewKhasraNo())
                    // .oldKhasraNo(mutation.getOldKhasraNo())
                    // .areaKanal(new BigDecimal(khasraNode.path("area_kanal").asText("0")))
                    // .areaMarla(new BigDecimal(khasraNode.path("area_marla").asText("0")))
                    .createBy(user.getId().toString())
                    .updateBy(user.getId().toString())
                    .khewatPeriod(khewatPeriod)
                    .khasraRemark(remark)
                    .villageId(new BigDecimal(villId))
                    .status("JAMABANDI_SUBMITTED")
                    .sftDelete((short) 1)
                    .build();

            JmKhasraDetail saveKhasra = jmKhasraDetailRepository.save(jmKhasraDetail);

            // System.out.println("origKhasra "+origKhasra);
            khasraMap.put("message", "Khasra Created Successfully!");
            khasraMap.put("newKhKhataId", newKhKahataID);
            khasraMap.put("newKhasraId", saveKhasra.getKhasraId());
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

            Long maxKhasra = 0L;
            Long mutDet = backlogMutationRepository.getMaxKhasra(villId);
            if (mutDet != null) {
                maxKhasra = mutDet;
            } else {
                maxKhasra = jmKhasraDetailRepository.getMaxKhasra(villId);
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

    public Map<String, Object> getJamabandiByStatus(JsonNode json, User user, HttpServletResponse httpResponse) {
        Map<String, Object> response = new HashMap<>();
        try {

            Set<Role> roles = user.getRoles();
            ERole userRole = roles.stream().findFirst().orElse(null).getName();

            if (isExportRequest(json)) {
                handleJamabandiExport(json, user, httpResponse);
                return null;
            }
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";

            JsonNode selectedData = json.path("selectedData");
            JsonNode statusNode = selectedData.path("status");
            List<String> statusList = new ArrayList<>();
            if (statusNode.isArray() && !statusNode.isEmpty()) {
                for (JsonNode status : statusNode) {
                    statusList.add(status.asText());
                }
            }

            List<Long> villages = new ArrayList<>();
            String khewatId = selectedData.path("khewat").asText(null);
            String khataId = selectedData.path("khata").asText(null);
            String khasraId = selectedData.path("khasra").asText(null);
            JsonNode langNode = selectedData.path("lang");

            String lang = (langNode == null || langNode.isMissingNode() || langNode.asText().isEmpty())
                    ? "en_in"
                    : langNode.asText();

            String convertTo = "ur_in";
            boolean transrev = "en_in".equals(lang);

            // role handling

            // for (Role r : user.getRoles()) {
            // if (r.getName().equals(ERole.ROLE_TEHSILDAR)) {
            // villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // break;
            // } else if (r.getName().equals(ERole.ROLE_NAIB_TEHSILDAR) ||
            // r.getName().equals(ERole.ROLE_GIRDAWAR)
            // || r.getName().equals(ERole.ROLE_PATWARI)) {
            // villages = getVillageIdsForUser(user, json);
            // break;
            // }
            // }

            Long selectedVillageId = selectedData.path("village").asLong(0);
            Long selectedTehsilId = selectedData.path("tehsil").asLong(0);
            Long selectedDistrictId = selectedData.path("district").asLong(0);

            if (selectedVillageId > 0) {
                villages = Collections.singletonList(selectedVillageId);
            } else if (selectedTehsilId > 0) {
                if (userRole.equals(ERole.ROLE_NAIB_TEHSILDAR) || userRole.equals(ERole.ROLE_GIRDAWAR)) {
                    villages = user.getAssignedVillages().stream()
                            .map(AssignedVillage::getVillageId)
                            .collect(Collectors.toList());
                } else {
                    villages = jkVillageService.getVillageListByTehsil(selectedTehsilId);
                }
            } else if (selectedDistrictId > 0) {
                villages = jkVillageService.getVillageListByDistrict(selectedDistrictId);
            } else {
                villages = List.of();
            }

            // System.out.println("villages: " + villages);

            // System.out.println("statusList: " + statusList + ", villages: " + villages +
            // ", khewatId: " + khewatId + ", khataId: " + khataId + ", khasraId: " +
            // khasraId);
            PageRequest pageable = PageRequest.of(page, size);
            Page<JamabandiSummaryDto> pageResult = jmKhasraDetailRepository.findAllJamabandiByStatus(
                    statusList, villages,
                    khewatId, khataId,
                    khasraId, search,
                    user.getUsername(),
                    pageable);

            List<Map<String, Object>> map = objectMapper.convertValue(
                    pageResult.getContent(),
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            response.put("draw", draw);
            response.put("data", modified);
            response.put("recordsTotal", pageResult.getTotalElements());
            response.put("recordsFiltered", pageResult.getTotalElements());
            response.put("statusCode", "1");

        } catch (

        Exception e) {
            boolean isExport = isExportRequest(json);
            response.put("statusCode", "0");
            if (!isExport) {
                response.put("result", response);
            } else {
                response.put("message", "Export failed");
            }
            // e.printStackTrace();
        }
        return response;
    }

    // private List<Long> resolveVillages(
    // User user,
    // Long districtId,
    // Long tehsilId,
    // Long villageId) {

    // if (hasRole(user, ERole.ROLE_PATWARI)) {
    // return List.of(user.getVillageId());
    // }

    // if (hasRole(user, ERole.ROLE_TEHSILDAR) || hasRole(user,
    // ERole.ROLE_NAIB_TEHSILDAR)) {
    // if (villageId != null && villageId > 0) {
    // return List.of(villageId);
    // }
    // return jkVillageService.getVillageListByTehsil(user.getTehsilId());
    // }

    // if (hasRole(user, ERole.ROLE_MASTER_ADMIN) || (hasRole(user,
    // ERole.ROLE_SUPER_ADMIN))) {
    // if (villageId != null && villageId > 0) {
    // return List.of(villageId);
    // }
    // if (tehsilId != null && tehsilId > 0) {
    // return jkVillageService.getVillageListByTehsil(tehsilId);
    // }
    // if (districtId != null && districtId > 0) {
    // return jkVillageService.getVillageListByDistrict(districtId);
    // }
    // return Collections.emptyList();
    // }
    // return Collections.emptyList();
    // }

    // private boolean hasRole(User user, ERole role) {
    // return user.getRoles()
    // .stream()
    // .anyMatch(r -> r.getName() == role);
    // }

    // private byte[] generateExcel(List<Map<String, Object>> data) {
    // try (Workbook workbook = new XSSFWorkbook()) {
    // Sheet sheet = workbook.createSheet("Jamabandi Report");
    // int totalColumns = createExcelHeaders(sheet, workbook,
    // JamabandiExportSchema.COLUMNS);

    // // 2️⃣ Data cell style
    // CellStyle dataStyle = workbook.createCellStyle();
    // dataStyle.setBorderBottom(BorderStyle.THIN);
    // dataStyle.setBorderTop(BorderStyle.THIN);
    // dataStyle.setBorderLeft(BorderStyle.THIN);
    // dataStyle.setBorderRight(BorderStyle.THIN);
    // dataStyle.setVerticalAlignment(VerticalAlignment.TOP);

    // int rowIndex = 3; // DATA starts after headers

    // // 3️⃣ Write data rows
    // for (Map<String, Object> dto : data) {
    // Row row = sheet.createRow(rowIndex++);
    // int colIndex = 0;
    // for (ExportColumn<Map<String, Object>> col : JamabandiExportSchema.COLUMNS) {
    // Cell cell = row.createCell(colIndex++);
    // String value = col.valueGetter().apply(dto);
    // cell.setCellValue(value == null ? "" : value);
    // cell.setCellStyle(dataStyle);
    // }
    // }

    // // 4️⃣ Auto-size columns
    // for (int i = 0; i < totalColumns; i++) {
    // sheet.autoSizeColumn(i);
    // }
    // ByteArrayOutputStream out = new ByteArrayOutputStream();
    // workbook.write(out);
    // return out.toByteArray();
    // } catch (Exception e) {
    // throw new RuntimeException("Excel export failed", e);
    // }
    // }

    private <T> void mergeSameHeaders(
            Sheet sheet,
            List<ExportColumn<T>> columns,
            int rowIndex,
            Function<ExportColumn<T>, String> extractor) {
        int start = 0;

        while (start < columns.size()) {
            String value = extractor.apply(columns.get(start));
            int end = start;

            while (end + 1 < columns.size()
                    && Objects.equals(
                            extractor.apply(columns.get(end + 1)),
                            value)) {
                end++;
            }

            if (end > start && value != null && !value.isBlank()) {
                sheet.addMergedRegion(
                        new CellRangeAddress(rowIndex, rowIndex, start, end));
            }
            start = end + 1;
        }
    }

    private <T> void mergeVerticalIfBottomEmpty(Sheet sheet, List<ExportColumn<T>> columns) {
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).bottomHeader() == null || columns.get(i).bottomHeader().isBlank()) {
                sheet.addMergedRegion(
                        new CellRangeAddress(1, 2, i, i));
            }
        }
    }

    private <T> int createExcelHeaders(
            Sheet sheet,
            Workbook workbook,
            List<ExportColumn<T>> columns) {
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
            List<ExportColumn<Map<String, Object>>> columns) {

        com.itextpdf.text.Font headerFont = arabicHeaderFont();

        // ---------- TOP HEADER ----------
        Map<String, Long> topGroups = columns.stream()
                .collect(Collectors.groupingBy(
                        ExportColumn::topHeader,
                        LinkedHashMap::new,
                        Collectors.counting()));

        for (Map.Entry<String, Long> entry : topGroups.entrySet()) {
            PdfPCell cell = new PdfPCell(
                    new Phrase(safe(entry.getKey()), headerFont));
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
                        Collectors.counting()));

        for (Map.Entry<String, Long> entry : midGroups.entrySet()) {
            PdfPCell cell = new PdfPCell(
                    new Phrase(safe(entry.getKey()), headerFont));
            cell.setColspan(entry.getValue().intValue());
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        // ---------- BOTTOM HEADER ----------
        for (ExportColumn<Map<String, Object>> col : columns) {
            PdfPCell cell = new PdfPCell(
                    new Phrase(safe(col.bottomHeader()), headerFont));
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
                            new Phrase(value == null ? "" : value));
                    table.addCell(cell);
                }
            }

            document.add(table); // ✅ This creates the page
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
                    null);

            arabicHeaderFont = new com.itextpdf.text.Font(
                    bf, 12, com.itextpdf.text.Font.BOLD);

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

    // public Map<String, Object> getMISReport(
    // String reportType,
    // Long districtId,
    // Long tehsilId,
    // int pageIndex,
    // int pageSize) {

    // int offset = pageIndex * pageSize;
    // Map<String, Object> res = new HashMap<>();

    // switch (reportType) {

    // case "DISTRICT":
    // res.put("rows", jmKhasraDetailRepository.getDistrictMISReport(pageSize,
    // offset));
    // res.put("total", jmKhasraDetailRepository.getDistrictMISReportCount());
    // break;

    // case "TEHSIL":
    // res.put("rows", jmKhasraDetailRepository.getTehsilMISReport(districtId,
    // pageSize, offset));
    // res.put("total",
    // jmKhasraDetailRepository.getTehsilMISReportCount(districtId));
    // break;

    // case "VILLAGE":
    // res.put("rows", jmKhasraDetailRepository.getVillageMISReport(districtId,
    // tehsilId, pageSize, offset));
    // res.put("total",
    // jmKhasraDetailRepository.getVillageMISReportCount(districtId, tehsilId));
    // break;

    // default:
    // throw new IllegalArgumentException("Invalid reportType");
    // }

    // return res;
    // }

    public boolean getIsVillageFreezed(long villId) {
        return jmKhasraDetailRepository.getIsVillageFreezed(villId);
    }

    public void updateJamabandiStatus(JsonNode json, User user) {
        JsonNode jamabandiIds = json.path("jamabandiIds");
        String role = json.path("role").asText();

        if (jamabandiIds.isMissingNode() || !jamabandiIds.isArray()) {
            throw new IllegalArgumentException("Invalid jamabandiIds");
        }

        // Define allowed statuses per role
        Set<String> allowedStatuses;
        if ("ROLE_TEHSILDAR".equals(role)) {
            allowedStatuses = Set.of("JAMABANDI_VERIFIED");
        } else if ("ROLE_NAIB_TEHSILDAR".equals(role)) {
            allowedStatuses = Set.of("JAMABANDI_EDITED", "JAMABANDI_RESUBMITTED", "JAMABANDI_UNDER_VERIFICATION");
        } else if ("ROLE_DISTRICT_ADMIN".equals(role)) {
            allowedStatuses = Set.of("JAMABANDI_APPROVED");
        } else {
            throw new IllegalArgumentException("Unauthorized role: " + role);
        }

        for (JsonNode idNode : jamabandiIds) {
            String khasraId = idNode.asText();
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
            String khewatId = jmKhasra.getKhewatId();

            if (jmKhasra == null) {
                continue;
            }

            String currentStatus = jmKhasra.getStatus();
            if (!allowedStatuses.contains(currentStatus)) {
                continue;
            }

            String newStatus;
            String remark;

            if ("ROLE_TEHSILDAR".equals(role)) {
                // if ("JAMABANDI_VERIFIED".equals(currentStatus)) {
                newStatus = "JAMABANDI_APPROVED";
                remark = "Jamabandi approved by Tehsildar";
                // } else if ("JAMABANDI_APPROVED".equals(currentStatus)) {
                // newStatus = "JAMABANDI_REOPENED";
                // remark = "Jamabandi re-opened at Patwari by Tehsildar";
                // } else {
                // continue;
                // }
            } else if ("ROLE_NAIB_TEHSILDAR".equals(role)) {
                newStatus = "JAMABANDI_VERIFIED";
                remark = "Jamabandi verified by Naib Tehsildar";
            } else if ("ROLE_DISTRICT_ADMIN".equals(role)) {
                JmKhewatDetail jmKhewatDetail = jmKhewatDetailRepository.findById(khewatId).get();
                newStatus = "JAMABANDI_REOPENED";
                String khewatStatus = "JAMABANDI_UNDER_PROCESS";
                jmKhewatDetail.setStatus(khewatStatus);
                jmKhewatDetailRepository.save(jmKhewatDetail);
                remark = "Jamabandi re-opened at Patwari by District Admin";
            } else {
                continue;
            }

            jamabandiHistoryRepository.save(
                    createHistoryFromJson(getJamabandiByKhasraId(khasraId), newStatus, remark, user, "JAMABANDI"));
            jmKhasra.setStatus(newStatus);
            jmKhasraDetailRepository.save(jmKhasra);

            if("ROLE_TEHSILDAR".equals(role)){
               boolean isAllKhewatApproved = jmKhasraDetailRepository.isAllKhasraApprovedInKhewat(khewatId);
                if (isAllKhewatApproved) {
                    JmKhewatDetail finalKhewat = jmKhewatDetailRepository.findByKhewatId(khewatId);
                    finalKhewat.setStatus("");
                    jmKhewatDetailRepository.save(finalKhewat);
                }
            }
        }
    }

    public List<Map<String, Object>> getJamabandiForIntegration(String khasraId) {
        try {
            return jmKhasraDetailRepository.findJamabandiForIntegration(khasraId);
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Failed to fetch Jamabandi data for khasraId = " + khasraId, ex);
        }
    }

    public List<Map<String, Object>> getJamabandiForIntegration(
            Long districtId,
            Long tehsilId,
            Long villageId,
            String khasraNo) {

        try {
            if (khasraNo == null || khasraNo.isBlank()) {
                return Collections.emptyList();
            }

            List<String> khasraNoList = Arrays.stream(khasraNo.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            return jmKhasraDetailRepository.findJamabandiForIntegration(
                    districtId,
                    tehsilId,
                    villageId,
                    khasraNoList);

        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Failed to fetch Jamabandi data for khasraNo = " + khasraNo, ex);
        }
    }

    // public Map<String, Object> getAuditLogs(JsonNode json, User user) {

    // Map<String, Object> response = new HashMap<>();
    // System.out.println("getAuditLogs called with json: " + json.toString());

    // try {

    // JsonNode selectedData = json.path("selectedData");

    // String khewatId = selectedData.path("khewat").asText(null);
    // String khataId = selectedData.path("khata").asText(null);
    // String khasraId = selectedData.path("khasra").asText(null);

    // if(khewatId == null || khewatId.isEmpty()){
    // response.put("statusCode","0");
    // response.put("message","Khewat required");
    // return response;
    // }
    // JsonNode langNode = selectedData.path("lang");

    // String lang = (langNode == null || langNode.isMissingNode() ||
    // langNode.asText().isEmpty())
    // ? "en_in"
    // : langNode.asText();

    // String convertTo = "ur_in";
    // boolean transrev = "en_in".equals(lang);

    // List<Map<String,Object>> result =
    // jmKhasraDetailRepository.getAuditLogs(khewatId, khataId, khasraId);
    // List<Map<String, Object>> map = objectMapper.convertValue(
    // result,
    // new TypeReference<List<Map<String, Object>>>() {
    // });

    // List<Map<String, Object>> modified =
    // transliterationUtil.processTransliteration(map, convertTo, transrev);

    // response.put("data", modified);
    // response.put("statusCode","1");

    // } catch(Exception e){
    // e.printStackTrace();
    // response.put("statusCode","0");
    // response.put("message","Error fetching audit logs");
    // }

    // return response;
    // }

    public Map<String, Object> getAuditLogs(JsonNode json, User user, HttpServletResponse response) {

        Map<String, Object> responseMap = new HashMap<>();
        // System.out.println("getAuditLogs called with json: " + json.toString());

        try {
            String reportKey = json.has("reportKey") ? json.get("reportKey").asText() : "";
            JsonNode selectedData;
            if (json.has("filters") && json.get("filters").has("selectedData")) {
                selectedData = json.get("filters").get("selectedData");
            } else {
                selectedData = json.path("selectedData");
            }

            String khewatId = selectedData.path("khewat").asText(null);
            String khataId = selectedData.path("khata").asText(null);
            String khasraId = selectedData.path("khasra").asText(null);

            // Validate khewat
            if (khewatId == null || khewatId.isEmpty()) {
                responseMap.put("statusCode", "0");
                responseMap.put("message", "Khewat required");
                return responseMap;
            }

            JsonNode langNode = selectedData.path("lang");
            String lang = (langNode == null || langNode.isMissingNode() || langNode.asText().isEmpty())
                    ? "en_in"
                    : langNode.asText();

            String convertTo = "ur_in";
            boolean transrev = "en_in".equals(lang);

            List<Map<String, Object>> result = jmKhasraDetailRepository.getAuditLogs(khewatId, khataId, khasraId);

            List<Map<String, Object>> map = objectMapper.convertValue(
                    result,
                    new TypeReference<List<Map<String, Object>>>() {
                    });

            List<Map<String, Object>> modified = transliterationUtil.processTransliteration(map, convertTo, transrev);

            if (!reportKey.isEmpty()) {
                // System.out.println("Exporting Change logs data, records: " +
                // modified.size());
                // System.out.println("Export Data: " + modified);
                exportService.export(json, modified, response);
                return null;
            }

            responseMap.put("data", modified);
            responseMap.put("recordsTotal", modified.size());
            responseMap.put("recordsFiltered", modified.size());
            responseMap.put("statusCode", "1");

        } catch (Exception e) {
            e.printStackTrace();
            responseMap.put("statusCode", "0");
            responseMap.put("message", "Error fetching change logs");
        }

        return responseMap;
    }

    public void assignLandType(JsonNode json, User user) {
        JsonNode khasraIds = json.path("khasraIds");
        String landType = json.path("landType").asText();

        if (khasraIds.isMissingNode() || !khasraIds.isArray()) {
            throw new IllegalArgumentException("Invalid khasraIds");
        }

        if (landType == null || landType.isBlank()) {
            throw new IllegalArgumentException("Land type is required");
        }

        System.out.println("Assigning land type '" + landType + "' to khasraIds: " + khasraIds.toString());

        for (JsonNode idNode : khasraIds) {
            String khasraId = idNode.asText();
            JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);

            if (jmKhasra == null) {
                continue;
            }

            jmKhasra.setLandType(landType);
            jmKhasraDetailRepository.save(jmKhasra);
        }
    }

    public Map<String, Object> getKhasraSoilMutationDetails(String khasraId) {

        // Soil (with join query)
        List<Map<String, Object>> soil =
            jmSoilDetailRepository.getSoilDataByKhasraId(khasraId);

        // Mutation (already joined)
        List<Map<String, Object>> mutation =
            jmMutationDetailRepository.getDataByKhasraId(khasraId);

        Map<String, Object> response = new HashMap<>();
        response.put("soilDetails", soil);
        response.put("mutationDetails", mutation);

        return response;
    }
}