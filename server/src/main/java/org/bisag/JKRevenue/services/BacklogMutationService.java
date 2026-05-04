package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.DTO.BacklogMutationDto;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.AssignedVillage;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.DeductedSoilArea;
import org.bisag.JKRevenue.models.mutation.MutationCultivators;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.bisag.JKRevenue.repository.BacklogMutationRepository;
import org.bisag.JKRevenue.repository.DeductedSoilAreaRepository;
import org.bisag.JKRevenue.repository.JamabandiHistoryRepository;
import org.bisag.JKRevenue.repository.JkMutationRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmMutationBacklogRepository;
import org.bisag.JKRevenue.repository.MutationCultivatorsRepository;
import org.bisag.JKRevenue.repository.MutationSoilDetailRepository;
import org.bisag.JKRevenue.repository.NewOwnersRepository;
import org.bisag.JKRevenue.security.ratelimit.RateLimited;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Service
public class BacklogMutationService {

 
    @Autowired
    BacklogMutationRepository backlogMutationRepository;

    @Autowired
    JkVillageService jkVillageService;

    @Autowired
    NewOwnersRepository newOwnersRepository;

    @Autowired
    MutationSoilDetailRepository mutationSoilDetailRepository;

    @Autowired
    DeductedSoilAreaRepository deductedSoilAreaRepository;

    @Autowired
    MutationCultivatorsRepository mutationCultivatorsRepository;

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    @Autowired
    JmMutationBacklogRepository jmMutationBacklogRepository;

    @Autowired
    JamabandiHistoryRepository jamabandiHistoryRepository;

    @Autowired
    JkMutationRepository jkMutationRepository;

     

    public Map<String, Object> getMutationCount(User user, JsonNode json) {
        try {
           Set<Role> roles = user.getRoles();
            ERole userRole = roles.stream().findFirst().orElse(null).getName();
            List<Long> villages = new ArrayList<>();

            Long requestedDistrictId = json.path("districtId").asLong(0);
            Long requestedTehsilId = json.path("tehsilId").asLong(0);
            villages.add(json.path("villageId").asLong(0));
            // if (userRole.equals(ERole.ROLE_TEHSILDAR)) {
            //     villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // } else 
                  if(json.path("villageId").asLong(0)==0){
                    villages=List.of();
                }
                
                if ((userRole.equals(ERole.ROLE_NAIB_TEHSILDAR) || userRole.equals(ERole.ROLE_GIRDAWAR)) &&  json.path("villageId").asLong(0) == 0) {
                villages = JmKhasraDetailService.getVillageIdsForUser(user, null);
                requestedDistrictId=0L;
                requestedTehsilId=0L;
                }

            Map<String, Object> jamabandiCount = backlogMutationRepository.getMutationCount(requestedDistrictId,requestedTehsilId,villages);
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

    public BacklogMutation getMutationById(Long mutationId) {
        try {

            BacklogMutation jamabandiCount = backlogMutationRepository.findById(mutationId).get();
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

    public Map<String, Object> getBacklogMutationById(Long mutationId) {
        try {

            Map<String, Object> mutationRecord = new HashMap<>();

            BacklogMutation mutData = backlogMutationRepository.findById(mutationId).get();
            List<Map<String, Object>> newOwner = newOwnersRepository.findNewOwnersByMutationId(mutationId);
            List<Map<String, Object>> mutSoilDet = mutationSoilDetailRepository.findMutationByMutationId(mutationId);
            List<DeductedSoilArea> dedSoilArea = deductedSoilAreaRepository.findByMutationId(mutationId);
            List<Map<String, Object>> cultivators = mutationCultivatorsRepository.findCultivatorsByMutationId(mutationId);

            mutationRecord.put("mutData", mutData);
            mutationRecord.put("newOwner", newOwner);
            mutationRecord.put("mutSoilDet", mutSoilDet);
            mutationRecord.put("dedSoilArea", dedSoilArea);
            mutationRecord.put("mutCultivators", cultivators);

            return mutationRecord;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

	public void processAndSaveJamabandiHistory(JsonNode json, User user) {
        try {
            Long mutationId = json.path("mutation").path("mutation_id").asLong();

            Optional<BacklogMutation> existingOpt = backlogMutationRepository.findById(mutationId);
            if (existingOpt.isEmpty()) {
                throw new RuntimeException("Mutation not found for ID: " + mutationId);
            }

            BacklogMutation existing = existingOpt.get();
            String updaString = existing.getUpdateString();
            List<String> khasraIds = new ArrayList<>();

            if ("Owner_str".equals(updaString) || "Both".equals(updaString)) {
                List<String> khewatList = Arrays.stream(existing.getOldKhewatId().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());

                if (!khewatList.isEmpty()) {
                    khasraIds.addAll(jmKhasraDetailRepository.findKhasraByKhewatIds(khewatList));
                }
            } else {
                List<String> khataList = Arrays.stream(existing.getOldKhataId().split(","))
                    .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
                if (!khataList.isEmpty()) {
                    khasraIds.addAll(jmKhasraDetailRepository.findKhasraByKhataIds(khataList));
                }
            }

            if (khasraIds.isEmpty()) {
                throw new RuntimeException("No khasra found");
            }

            khasraIds = khasraIds.stream().distinct().collect(Collectors.toList());

            ObjectMapper mapper = new ObjectMapper();
            for (String khasraId : khasraIds) {
                JamabandiSummaryDto data = jmKhasraDetailRepository.findJamabandiByKhasraId(khasraId);
                
                if (data == null) continue;
                JsonNode jamabandiJson = mapper.valueToTree(data);
                //System.out.println("jamabandiJson "+jamabandiJson);
                ((ObjectNode) jamabandiJson).put("mutationId", mutationId);
                List<JamabandiHistory> existingHistory = jamabandiHistoryRepository.findByKhasraIdAndSubmissionType(khasraId, "MUTATION_JAMABANDI_HISTORY");
                if (existingHistory.isEmpty()) {
                     jamabandiHistoryRepository.save(
                            createHistoryFromJson(jamabandiJson, "JAMABANDI_UPDATED_AFTER_MUTATION", "Jamabandi updated after mutation", user, "MUTATION_JAMABANDI_HISTORY")
                    );
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error processing jamabandi history");
        }
    }

    @Transactional
    public Map<String, String> editMutation(JsonNode json, User user) {
        Map<String, String> mutationMap = new HashMap<>();

        try {

            ObjectMapper mapper = new ObjectMapper();
            Long mutationId = json.path("mutation").path("mutation_id").asLong();
            Optional<BacklogMutation> existingOpt = backlogMutationRepository.findById(mutationId);

            String status = json.path("mutation").path("status").asText();

            if (existingOpt.isEmpty()) {
                mutationMap.put("statusCode", "0");
                mutationMap.put("message", "Mutation not found for ID: " + mutationId);
                return mutationMap;
            }

            BacklogMutation existing = existingOpt.get();
            JsonNode mutationNode = json.path("mutation");

            String officerRemark = mutationNode.path("officer_remark").asText();

            if (!"MUTATION_SUBMITTED".equals(status) && !"MUTATION_RESUBMITTED".equals(status)) {
                // System.out.println("status "+status);
                existing.setOfficerRemarks(officerRemark);
                existing.setStatus(MutationStatus.valueOf(status));
                existing.setUpdatedById(user.getId());
                existing.setUpdatedOn(LocalDateTime.now());
                BacklogMutation savedBacklogMutation = backlogMutationRepository.save(existing);

                if ("MUTATION_APPROVED".equals(status)) {
                    List<String> idList = Arrays.stream(savedBacklogMutation.getOldKhewatId().split(","))
                            .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());

                    for (String khewatId : idList) {
                        boolean isAllKhewatApproved = backlogMutationRepository.isAllKhasraApprovedInKhewat(khewatId);
                        // System.out.println("isAllKhewatApproved : " + isAllKhewatApproved);
                        if (isAllKhewatApproved) {
                            JmKhewatDetail finalKhewat = jmKhewatDetailRepository.findByKhewatId(khewatId);
                            finalKhewat.setStatus("");
                            jmKhewatDetailRepository.save(finalKhewat);

                        }
                    }

                }

                ObjectMapper objectMapper = new ObjectMapper();
                ObjectNode jsonNode = objectMapper.createObjectNode();
                jsonNode.put("mutationId", mutationId);
                jamabandiHistoryRepository
                        .save(createHistoryFromJson(jsonNode, status, officerRemark, user, "MUTATION"));
                mutationMap.put("statusCode", "1");
                mutationMap.put("message", "Mutation Updated");
                return mutationMap;
            }

            String mutNature = mutationNode.path("mutation_nature").asText();
            String newOwner = mutationNode.path("new_owners").asText();
            String seller = mutationNode.path("seller").asText();
            String buyer = mutationNode.path("buyer").asText();

            String mutTypeId = mutationNode.path("mut_type_id").asText();
            String sellerRemark="Seller";
            String buyerRemark="Buyer";

            Map<String, Object> sellerBuyerRemarks = jkMutationRepository.getSellerBuyerRemarksByMutId(mutTypeId);

            if (sellerBuyerRemarks != null) {
                int sellerCount = seller != null && !seller.trim().isEmpty() 
                        ? (int) Arrays.stream(seller.split(",")).filter(s -> !s.trim().isEmpty()).count(): 0;

                int buyerCount = buyer != null && !buyer.trim().isEmpty()
                        ? (int) Arrays.stream(buyer.split(",")).filter(s -> !s.trim().isEmpty()).count() : 0;

                String sellersVal = (String) sellerBuyerRemarks.get("sellers");
                String sellerValue = (sellerCount > 1 && sellersVal != null && !sellersVal.trim().isEmpty())
                        ? sellersVal
                        : (String) sellerBuyerRemarks.get("seller");

                if (sellerValue != null) {
                    sellerRemark = sellerValue;
                }

                String buyersVal = (String) sellerBuyerRemarks.get("buyers");
                String buyerValue = (buyerCount > 1 && buyersVal != null && !buyersVal.trim().isEmpty())
                        ? buyersVal
                        : (String) sellerBuyerRemarks.get("buyer");
 
                if (buyerValue != null) {
                    buyerRemark = buyerValue;
                }
            }

            String remark = "";
            if (mutNature.equals("INHERITANCE")) {
                remark = "Inheritance Of Deceased: " + seller + "; Legal Heir: " + buyer;
            } else if (mutNature.equals("TRANSACTIONAL")) {
                remark = sellerRemark + ": " + seller + "; " + buyerRemark + ": " + buyer;
                //remark = "Seller: " + seller + "; Buyer: " + buyer;
            }

            // String remark = "";
            // if (mutNature.equals("INHERITANCE")) {
            //     remark = "Inheritance Of Deceased: " + seller + "; Legal Heir: " + buyer;
            // } else if (mutNature.equals("TRANSACTIONAL")) {
            //     remark = "Seller: " + seller + "; Buyer: " + buyer;
            // }
             

            JsonNode oldKhasraArea = mutationNode.path("old_khasra_area");
            boolean isCalculationExceedKhasra = mutationNode.path("is_calculation_exceed_khasra").asBoolean();

            // Update core fields
            existing.setOwnerSelectedStr(mutationNode.path("owner_selected_str").asText());
            existing.setKastSelectedStr(mutationNode.path("kast_selected_str").asText());
            existing.setOldKhewatId(mutationNode.path("old_khewat_id").asText());
            existing.setOldKhataId(mutationNode.path("old_khata_id").asText());
            existing.setOldKhasraId(mutationNode.path("old_khasra_id").asText());
            existing.setOldKhewatNo(mutationNode.path("old_khewat_no").asText());
            existing.setOldKhataNo(mutationNode.path("old_khata_no").asText());
            existing.setOldKhasraNo(mutationNode.path("old_khasra_no").asText());
            existing.setNewKhataNo(mutationNode.path("new_khata_no").asText());
            existing.setNewKhasraNo(mutationNode.path("new_khasra_no").asText());
            existing.setMutationNumber(mutationNode.path("mutation_number").asText());
            existing.setMutationType(mutationNode.path("mutation_type").asText());
            existing.setMutationTypeId(mutationNode.path("mut_type_id").asText());
            existing.setMutationDate(LocalDate.parse(mutationNode.path("mutation_date").asText()));
            existing.setRemarks(remark);
            existing.setOldKhasraAreaKanal(new BigDecimal(oldKhasraArea.path("kanal").asText("0")));
            existing.setOldKhasraAareaMarla(new BigDecimal(oldKhasraArea.path("marla").asText("0")));
            existing.setOfficerRemarks(officerRemark);
            existing.setStatus(MutationStatus.valueOf(status));
            existing.setUpdatedOwnerStr(mutationNode.path("updated_owner_str").asText());
            existing.setUpdatedKastStr(mutationNode.path("updated_kast_str").asText());
            existing.setNewOwners(newOwner);
            existing.setPatwariName(mutationNode.path("patwari_name").asText());
            existing.setSoilType(mutationNode.path("soil_type").asText());
            existing.setMutationNature(mutNature);
            existing.setUpdateString(mutationNode.path("updation_string").asText());
            existing.setUpdatedById(user.getId());
            existing.setUpdatedOn(LocalDateTime.now());
            existing.setAreaExceed(isCalculationExceedKhasra);

            // System.out.println("existing.getId() "+existing.getId());
            // --- Delete existing child records before re-inserting ---
            mutationSoilDetailRepository.deleteByMutationId(existing.getId());
            deductedSoilAreaRepository.deleteByMutationId(existing.getId());
            newOwnersRepository.deleteByMutationId(existing.getId());
            mutationCultivatorsRepository.deleteByMutationId(existing.getId());

            // --- Re-insert New Soil Details ---
            JsonNode NewSoilArea = mutationNode.path("new_soil_area");
            List<MutationSoilDetail> newSoilDet = new ArrayList<>();

            for (JsonNode newSlDt : NewSoilArea) {
                if (!newSlDt.isEmpty()) {
                    BigDecimal newKanal = new BigDecimal(newSlDt.path("kanal").asText("0"));
                    BigDecimal newMarla = new BigDecimal(newSlDt.path("marla").asText("0"));
                    BigDecimal newMarabba = new BigDecimal(newSlDt.path("marabbaFoot").asText("0"));

                    BigDecimal newTotalSqFt = newKanal.multiply(new BigDecimal("20"))
                            .add(newMarla)
                            .multiply(new BigDecimal("272"));

                    MutationSoilDetail newSoilAreaData = MutationSoilDetail.builder()
                            .soilTypeId(newSlDt.path("soilId").asText())
                            .areaKanal(newKanal)
                            .areaMarla(newMarla)
                            .areaSqft(newTotalSqFt)
                            .areaSqftMarabba(newMarabba)
                            .villId(new BigDecimal(mutationNode.path("village_id").asText("0")))
                            .jmSoilDetailId(newSlDt.path("soilDetId").asText())
                            .mutationId(existing.getId())
                            .build();

                    newSoilDet.add(newSoilAreaData);
                }
            }

            // --- Re-insert Deducted Soil Details ---
            JsonNode individuaDeduction = mutationNode.path("individual_deductions");
            List<DeductedSoilArea> dedArea = new ArrayList<>();

            for (JsonNode indDeduct : individuaDeduction) {
                if (!indDeduct.isEmpty()) {
                    BigDecimal dedKanal = new BigDecimal(indDeduct.path("ded_kanal").asText("0"));
                    BigDecimal dedMarla = new BigDecimal(indDeduct.path("ded_marla").asText("0"));
                    BigDecimal dedMarabba = new BigDecimal(indDeduct.path("ded_foot").asText("0"));
                    String dedFromOwner = indDeduct.path("ownerId").asText();
                    String afterDedFromOwner = indDeduct.path("deductedStr").asText();

                    BigDecimal dedTotalSqFt = dedKanal.multiply(new BigDecimal("20"))
                            .add(dedMarla)
                            .multiply(new BigDecimal("272"));

                    DeductedSoilArea dedSoilAreaData = DeductedSoilArea.builder()
                            .jmSoilDetailId(indDeduct.path("soilId").asText())
                            .areaKanal(dedKanal)
                            .areaMarla(dedMarla)
                            .areaSqft(dedTotalSqFt)
                            .areaSqftMarabba(dedMarabba)
                            .deductionFromOwner(dedFromOwner)
                            .afterDeductionFromOwner(afterDedFromOwner)
                            .soilTypeId(indDeduct.path("soil_type_id").asText())
                            .soilTypeName(indDeduct.path("soil_type_name").asText())
                            .villId(new BigDecimal(mutationNode.path("village_id").asText("0")))
                            .mutationId(existing.getId())
                            .build();

                    dedArea.add(dedSoilAreaData);
                }
            }

            // --- Re-insert New Owners ---
            String newOwnerObjectsJson = mutationNode.path("new_owner_objects").asText();
            JsonNode NewOwnersList = mapper.readValue(newOwnerObjectsJson, new TypeReference<JsonNode>() {
            });
            List<NewOwners> newOwnersArray = new ArrayList<>();

            for (JsonNode ownList : NewOwnersList) {
                NewOwners newOwn = new NewOwners();
                newOwn.setName(ownList.path("name").asText());
                newOwn.setAddress(ownList.path("address").asText());
                newOwn.setOtherRelation(ownList.path("other_relation").asText());
                newOwn.setParentAge(ownList.path("parentage").asText());
                newOwn.setRelation(ownList.path("relation").asText());
                newOwn.setShare(ownList.path("share").asText());
                newOwn.setQaomId(ownList.path("caste_id").asText());
                newOwn.setMutationId(existing.getId());
                newOwn.setAreaKanal(new BigDecimal(ownList.path("area_kanal").asText("0")));
                newOwn.setAreaMarla(new BigDecimal(ownList.path("area_marla").asText("0")));
                newOwn.setAreaSqftMarabba(new BigDecimal(ownList.path("marabba_foot").asText("0")));
                newOwnersArray.add(newOwn);
            }

            // --- Re-insert Cultivators ---
            JsonNode mutCultivatorsObjectsJson = mutationNode.path("cultivators_object");
            List<MutationCultivators> culArr = new ArrayList<>();

            for (JsonNode cul : mutCultivatorsObjectsJson) {
                MutationCultivators muCu = new MutationCultivators();
                muCu.setMutationId(existing.getId());
                muCu.setName(cul.path("name").asText());
                muCu.setOriginalShare(cul.path("originalShare").asText().trim());
                muCu.setEditedShare(cul.path("editedShare").asText().trim());
                muCu.setEdited(cul.path("isEdited").asBoolean());
                muCu.setAreaKanal(new BigDecimal(cul.path("area_kanal").asText("0")));
                muCu.setAreaMarla(new BigDecimal(cul.path("area_marla").asText("0")));
                muCu.setAreaSqftMarabba(new BigDecimal(cul.path("marabba_foot").asText("0")));
                muCu.setSuffix(cul.path("suffix").asText().trim());
                muCu.setExcludeCultivator(cul.path("excludeCultivator").asBoolean(false));
                culArr.add(muCu);
            }

            BacklogMutation savedBacklogMutation = backlogMutationRepository.save(existing);
            if (savedBacklogMutation != null) {
                mutationSoilDetailRepository.saveAll(newSoilDet);
                deductedSoilAreaRepository.saveAll(dedArea);
                newOwnersRepository.saveAll(newOwnersArray);
                mutationCultivatorsRepository.saveAll(culArr);
            }

            ObjectMapper objectMapper = new ObjectMapper();
            ObjectNode jsonNode = objectMapper.createObjectNode();
            jsonNode.put("mutationId", mutationId);
            jamabandiHistoryRepository.save(createHistoryFromJson(jsonNode, status, officerRemark, user, "MUTATION"));

            mutationMap.put("statusCode", "1");
            mutationMap.put("mutationId", savedBacklogMutation.getId().toString(0));
            mutationMap.put("message", "Backlog Mutation Updated Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error updating backlog mutation: " + ex.getMessage(), ex);
        }

        return mutationMap;
    }

    // original save method
    public Map<String, String> insertBacklogMutation(JsonNode json, User user) {
        Map<String, String> mutationMap = new HashMap<>();

        try {

            // System.out.println("kanal : " + soilRes.get("finalKanal"));
            JsonNode mutationNode = json.path("mutation");
            //System.out.println("mutationNode " + mutationNode);

            String updatingString = mutationNode.path("updation_string").asText();
            JsonNode NewSoilArea = mutationNode.path("new_soil_area");
            boolean isCalculationExceedKhasra = mutationNode.path("is_calculation_exceed_khasra").asBoolean();
            String status = mutationNode.path("status").asText();

            String mutNature = mutationNode.path("mutation_nature").asText();
            String officerRemark = mutationNode.path("officer_remark").asText();
            String seller = mutationNode.path("seller").asText();
            String buyer = mutationNode.path("buyer").asText();

            String mutTypeId = mutationNode.path("mut_type_id").asText();
            String sellerRemark="Seller";
            String buyerRemark="Buyer";

            Map<String, Object> sellerBuyerRemarks = jkMutationRepository.getSellerBuyerRemarksByMutId(mutTypeId);

            if (sellerBuyerRemarks != null) {
                int sellerCount = seller != null && !seller.trim().isEmpty() 
                        ? (int) Arrays.stream(seller.split(",")).filter(s -> !s.trim().isEmpty()).count(): 0;

                int buyerCount = buyer != null && !buyer.trim().isEmpty()
                        ? (int) Arrays.stream(buyer.split(",")).filter(s -> !s.trim().isEmpty()).count() : 0;

                String sellersVal = (String) sellerBuyerRemarks.get("sellers");
                String sellerValue = (sellerCount > 1 && sellersVal != null && !sellersVal.trim().isEmpty())
                        ? sellersVal
                        : (String) sellerBuyerRemarks.get("seller");

                if (sellerValue != null) {
                    sellerRemark = sellerValue;
                }

                String buyersVal = (String) sellerBuyerRemarks.get("buyers");
                String buyerValue = (buyerCount > 1 && buyersVal != null && !buyersVal.trim().isEmpty())
                        ? buyersVal
                        : (String) sellerBuyerRemarks.get("buyer");
 
                if (buyerValue != null) {
                    buyerRemark = buyerValue;
                }
            }

            String remark = "";
            if (mutNature.equals("INHERITANCE")) {
                remark = "Inheritance Of Deceased: " + seller + "; Legal Heir: " + buyer;
            } else if (mutNature.equals("TRANSACTIONAL")) {
                remark = sellerRemark + ": " + seller + "; " + buyerRemark + ": " + buyer;
                //remark = "Seller: " + seller + "; Buyer: " + buyer;
            }

            String newKhataNo=mutationNode.path("new_khata_no").asText();
            String newKhasraNo=mutationNode.path("new_khasra_no").asText();

            if (newKhasraNo != null && newKhasraNo.startsWith("/")) {
            throw new RuntimeException("Khasra number cannot start with '/'");
        }
            if (newKhataNo != null && newKhataNo.startsWith("/")) {
                throw new RuntimeException("Khata number cannot start with '/'");
            }
            BacklogMutation backlogMutation = BacklogMutation.builder()
            // .oldKhewatNo(mutNature=="TRANSACTIONAL" ?
            // mutationNode.path("old_khewat_no").asText():jmKhDt.getKhewatNo())
            .oldKhewatNo(mutationNode.path("old_khewat_no").asText())
            .ownerSelectedStr(mutationNode.path("owner_selected_str").asText())
            .kastSelectedStr(mutationNode.path("kast_selected_str").asText())
            .oldKhewatId(mutationNode.path("old_khewat_id").asText())
            .oldKhataNo(mutationNode.path("old_khata_no").asText())
            .oldKhataId(mutationNode.path("old_khata_id").asText())
            // .newKhataId(newKhKhataId)
            .newKhataNo(newKhataNo)
            .oldKhasraNo(mutationNode.path("old_khasra_no").asText())
            .oldKhasraId(mutationNode.path("old_khasra_id").asText())
            // .newKhasraId(newKhasraId)
            .newKhasraNo(newKhasraNo)
            .mutationNumber(mutationNode.path("mutation_number").asText())
            .mutationType(mutationNode.path("mutation_type").asText())
            .mutationTypeId(mutationNode.path("mut_type_id").asText())
            // .mutDtlId(mutDtlId)
            .mutationDate(LocalDate.parse(mutationNode.path("mutation_date").asText()))
            // .remarks(mutationNode.path("remarks").asText())
            .remarks(remark)
            .officerRemarks(officerRemark)
            .updatedOwnerStr(mutationNode.path("updated_owner_str").asText())
            .updatedKastStr(mutationNode.path("updated_kast_str").asText())

            .newOwners(mutationNode.path("new_owners").asText())
            .patwariName(mutationNode.path("patwari_name").asText())
            .soilType(mutationNode.path("soil_type").asText())
            // .soilId(soilId)
            .districtId(mutationNode.path("district_id").asLong())
            .tehsilId(mutationNode.path("tehsil_id").asLong())
            .villageId(mutationNode.path("village_id").asLong())
            .status(MutationStatus.valueOf(status))
            .mutationNature(mutNature)
            .updateString(updatingString)
            .createdById(user.getId())
            .updatedById(user.getId())
            .isDeleted(false)
            .isAreaExceed(isCalculationExceedKhasra)
            .build();

            BacklogMutation jmMutDet = jmMutationBacklogRepository.save(backlogMutation);

            List<String> idList = Arrays.stream(mutationNode.path("old_khewat_id").asText().split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

            // System.out.println("old khewat id : " + idList.size());

            for (String khewatId : idList) {
                JmKhewatDetail jmKhDt = jmKhewatDetailRepository.findById(khewatId).get();
                jmKhDt.setStatus(String.valueOf(MutationStatus.MUTATION_UNDER_PROCESS));
                jmKhewatDetailRepository.save(jmKhDt);
            }

            BigDecimal sumNewKanal = BigDecimal.ZERO;
            BigDecimal sumNewMarla = BigDecimal.ZERO;
            BigDecimal sumNewMarabba = BigDecimal.ZERO;

            List<MutationSoilDetail> newSoilDet = new ArrayList<>();
            for (JsonNode newSlDt : NewSoilArea) {

                if (!newSlDt.isEmpty()) {
                    BigDecimal newKanal = new BigDecimal(newSlDt.path("kanal").asText("0"));
                    BigDecimal newMarla = new BigDecimal(newSlDt.path("marla").asText("0"));
                    BigDecimal newMarabba = new BigDecimal(newSlDt.path("marabbaFoot").asText("0"));

                    BigDecimal newTotalSqFt = newKanal.multiply(new BigDecimal("20"))
                            .add(newMarla)
                            .multiply(new BigDecimal("272"));

                    sumNewKanal = sumNewKanal.add(newKanal);
                    sumNewMarla = sumNewMarla.add(newMarla);
                    sumNewMarabba = sumNewMarabba.add(newMarabba);

                    MutationSoilDetail newSoilAreaData = MutationSoilDetail.builder()
                            .soilTypeId(newSlDt.path("soilId").asText())
                            .areaKanal(newKanal)
                            .areaMarla(newMarla)
                            .areaSqft(newTotalSqFt)
                            .areaSqftMarabba(newMarabba)
                            .villId(new BigDecimal(mutationNode.path("village_id").asText("0")))
                            .jmSoilDetailId(newSlDt.path("soilDetId").asText())
                            .mutationId(jmMutDet.getId())
                            .build();

                    // saveSoilDetail = jmSoilDetailRepository.save(newSoilAreaData);
                    newSoilDet.add(newSoilAreaData);

                }
            }

            JsonNode individuaDeduction = mutationNode.path("individual_deductions");

            List<DeductedSoilArea> dedArea = new ArrayList<>();

            for (JsonNode indDeduct : individuaDeduction) {

                if (!indDeduct.isEmpty()) {
                    BigDecimal dedKanal = new BigDecimal(indDeduct.path("ded_kanal").asText("0"));
                    BigDecimal dedMarla = new BigDecimal(indDeduct.path("ded_marla").asText("0"));
                    BigDecimal dedMarabba = new BigDecimal(indDeduct.path("ded_foot").asText("0"));

                    String dedFromOwner = indDeduct.path("ownerId").asText();
                    String afterDedFromOwner = indDeduct.path("deductedStr").asText();

                    BigDecimal dedTotalSqFt = dedKanal.multiply(new BigDecimal("20"))
                            .add(dedMarla)
                            .multiply(new BigDecimal("272"));

                    // JmSoilDetail jmSoil =
                    // jmSoilDetailRepository.findBySoilId(indDeduct.path("soilId").asText());

                    DeductedSoilArea dedSoilAreaData = DeductedSoilArea.builder()
                            .jmSoilDetailId(indDeduct.path("soilId").asText())
                            .areaKanal(dedKanal)
                            .areaMarla(dedMarla)
                            .areaSqft(dedTotalSqFt)
                            .areaSqftMarabba(dedMarabba)
                            .deductionFromOwner(dedFromOwner)
                            .afterDeductionFromOwner(afterDedFromOwner)
                            .soilTypeId(indDeduct.path("soil_type_id").asText())
                            .soilTypeName(indDeduct.path("soil_type_name").asText())
                            .villId(new BigDecimal(mutationNode.path("village_id").asText("0")))
                            .mutationId(jmMutDet.getId())
                            .build();

                    // saveSoilDetail = jmSoilDetailRepository.save(newSoilAreaData);
                    dedArea.add(dedSoilAreaData);

                }
            }

            String newOwnerObjectsJson = json.path("mutation").path("new_owner_objects").asText();
            ObjectMapper mapper = new ObjectMapper();
            JsonNode NewOwnersList = mapper.readValue(newOwnerObjectsJson, new TypeReference<JsonNode>() {
            });

            List<NewOwners> newOwnersArray = new ArrayList<>();
            for (JsonNode ownList : NewOwnersList) {
                NewOwners newOwn = new NewOwners();
                newOwn.setName(ownList.path("name").asText());
                newOwn.setAddress(ownList.path("address").asText());
                newOwn.setOtherRelation(ownList.path("other_relation").asText());
                newOwn.setParentAge(ownList.path("parentage").asText());
                newOwn.setRelation(ownList.path("relation").asText());
                newOwn.setShare(ownList.path("share").asText());
                newOwn.setMutationId(jmMutDet.getId());
                newOwn.setQaomId(ownList.path("caste_id").asText());
                newOwn.setAreaKanal(new BigDecimal(ownList.path("area_kanal").asText("0")));
                newOwn.setAreaMarla(new BigDecimal(ownList.path("area_marla").asText("0")));
                newOwn.setAreaSqftMarabba(new BigDecimal(ownList.path("marabba_foot").asText("0")));

                newOwnersArray.add(newOwn);

            }

            JsonNode mutCultivatorsObjectsJson = mutationNode.path("cultivators_object");
            // System.out.println("mutCultivatorsObjectsJson " + mutCultivatorsObjectsJson);
            // JsonNode mutCultivatorsObjectsList =
            // mapper.readValue(mutCultivatorsObjectsJson, new TypeReference<JsonNode>()
            // {});

            List<MutationCultivators> culArr = new ArrayList<>();
            for (JsonNode cul : mutCultivatorsObjectsJson) {
                MutationCultivators muCu = new MutationCultivators();
                muCu.setMutationId(jmMutDet.getId());
                muCu.setName(cul.path("name").asText().trim());
                muCu.setOriginalShare(cul.path("originalShare").asText().trim());
                muCu.setEditedShare(cul.path("editedShare").asText().trim());
                muCu.setEdited(cul.path("isEdited").asBoolean());
                muCu.setAreaKanal(new BigDecimal(cul.path("area_kanal").asText("0")));
                muCu.setAreaMarla(new BigDecimal(cul.path("area_marla").asText("0")));
                muCu.setAreaSqftMarabba(new BigDecimal(cul.path("marabba_foot").asText("0")));
                muCu.setSuffix(cul.path("suffix").asText().trim());
                muCu.setExcludeCultivator(cul.path("excludeCultivator").asBoolean(false));
                culArr.add(muCu);
            }

            // System.out.println("culArr " + culArr);
            mutationSoilDetailRepository.saveAll(newSoilDet);
            deductedSoilAreaRepository.saveAll(dedArea);
            newOwnersRepository.saveAll(newOwnersArray);
            mutationCultivatorsRepository.saveAll(culArr);
            // System.out.println("ownList " + newOwnersArray);

            if (isCalculationExceedKhasra) {

                JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findById(mutationNode.path("old_khasra_id").asText())
                        .get();
                // System.out.println("oldKhasra " + jmKhasra);

                jmKhasra.setAreaExceed(isCalculationExceedKhasra);
                jmKhasraDetailRepository.save(jmKhasra);

            }

            ObjectMapper objectMapper = new ObjectMapper();
            ObjectNode jsonNode = objectMapper.createObjectNode();
            jsonNode.put("mutationId", jmMutDet.getId());
            jamabandiHistoryRepository.save(createHistoryFromJson(jsonNode, status, officerRemark, user, "MUTATION"));

            mutationMap.put("statusCode", "1");
            mutationMap.put("mutationId", jmMutDet.getId().toString(0));
            mutationMap.put("message", "Backlog Mutation Saved Successfully!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving backlog mutation: " + ex.getMessage(), ex);
        }

        return mutationMap;
    }

    private JamabandiHistory createHistoryFromJson(JsonNode json, String status, String remark, User userData,
            String submissionType) {
        JamabandiHistory history = new JamabandiHistory();
        history.fromJson(json, status, remark, userData, submissionType);
        return history;
    }

    public Map<String, String> insertInheritanceMutation(JsonNode json, User user) {
        Map<String, String> mutationMap = new HashMap<>();

        try {
            JsonNode mutationNode = json.path("mutation");

            JmKhewatDetail jmKhDt = jmKhewatDetailRepository.findByKhewatId(mutationNode.path("khewat_id").asText());

            String updatingString = json.path("mutation").path("updation_string").asText();
            String str = updatingString.equals("Owner_str") ? mutationNode.path("owner_str").asText()
                    : mutationNode.path("kast_str").asText();

            String newOwner = mutationNode.path("new_owners").asText();
            String remark = "Original Owner: " + str + "  Inherited To: " + newOwner
                    + "  Mutation Date: " + mutationNode.path("mutation_date").asText();

            BacklogMutation backlogMutation = BacklogMutation.builder()
                    .oldKhewatId(mutationNode.path("khewat_id").asText())
                    .oldKhewatNo(jmKhDt.getKhewatNo())
                    .oldKhataNo(mutationNode.path("khata_no").asText())
                    .oldKhataId(mutationNode.path("khata_id").asText())
                    .mutationNumber(mutationNode.path("mutation_number").asText())
                    .mutationType(mutationNode.path("mutation_type").asText())
                    .mutDtlId(mutationNode.path("mut_type_id").asText())
                    .mutationDate(LocalDate.parse(mutationNode.path("mutation_date").asText()))
                    .remarks(remark)
                    // .ownerName(mutationNode.path("owner_name").asText())
                    .newOwners(mutationNode.path("new_owners").asText())
                    .patwariName(mutationNode.path("patwari_name").asText())
                    .districtId(mutationNode.path("district_id").asLong())
                    .tehsilId(mutationNode.path("tehsil_id").asLong())
                    .villageId(mutationNode.path("village_id").asLong())
                    .status(MutationStatus.MUTATION_SUBMITTED)
                    .mutationNature("INHERITANCE")
                    .updateString(updatingString)
                    .createdById(user.getId())
                    .updatedById(user.getId())
                    .isDeleted(false)
                    .build();

            jmMutationBacklogRepository.save(backlogMutation);

            // System.out.println("backlogMutation "+backlogMutation);

            mutationMap.put("statusCode", "1");
            mutationMap.put("message", "Backlog Mutation Saved Successfully!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving backlog mutation: " + ex.getMessage(), ex);
        }

        return mutationMap;
    }

    public Map<String, Object> getBacklogMutation(JsonNode json, User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
          
                       Set<Role> roles = user.getRoles();

                        ERole userRole = roles.stream().findFirst().orElse(null).getName();

             List<Long> villages = new ArrayList<>();
           //  System.out.println("json "+json);
             Long requestedDistrictId = json.get("selectedData").has("district") ? json.path("selectedData").path("district").asLong() : 0;
             Long requestedTehsilId = json.get("selectedData").has("tehsil") ? json.path("selectedData").path("tehsil").asLong() : 0;
            //  Long requestedVillageId = json.get("selectedData").has("village") ? json.path("selectedData").path("village").asLong() : 0;

        //    Long requestedDistrictId = json.path("districtId").asLong(0);
        //     Long requestedTehsilId = json.path("tehsilId").asLong(0);
            villages.add(json.path("selectedData").path("village").asLong(0));
            // if (userRole.equals(ERole.ROLE_TEHSILDAR)) {
            //     villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // } else 
                  if(json.path("selectedData").path("village").asLong(0)==0){
                    villages=List.of();
                }
                
                if ((userRole.equals(ERole.ROLE_NAIB_TEHSILDAR) || userRole.equals(ERole.ROLE_GIRDAWAR)) &&  json.path("selectedData").path("village").asLong(0) == 0) {
                villages = JmKhasraDetailService.getVillageIdsForUser(user, null);
                requestedDistrictId=0L;
                requestedTehsilId=0L;
                }

              

            //   System.out.println("villages: " + villages);
            //   System.out.println("userRole: " + userRole);
            // //   System.out.println("requestedVillageId: " + requestedVillageId);
            //   System.out.println("requestedTehsilId: " + requestedTehsilId);
            //   System.out.println("requestedDistrictId:"+requestedDistrictId);

            // System.out.println("villId "+villId+" requestedDistrictId "+requestedDistrictId+" tehsil "+tehsil);

            JsonNode statusNode = json.get("selectedData").get("status");
            List<String> statuses = new ArrayList<>();

            if (statusNode != null && statusNode.isArray()) {
                statusNode.forEach(s -> statuses.add(s.asText()));
            }
            int statusesSize = statuses.size();

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

          // System.out.println("requestedDistrictId "+requestedDistrictId+" requestedTehsilId "+requestedTehsilId+" villages "+villages+"statusesSize "+statusesSize);

            // Page<BacklogMutationDto> result =
            // jmMutationBacklogRepository.findAllBacklogMutation(search, villId,pageable);
            Page<BacklogMutationDto> result = jmMutationBacklogRepository.findAllBacklogMutation(
                    search,
                    requestedDistrictId,
                    requestedTehsilId,
                    villages,
                    statuses,
                    statusesSize,
                    pageable);

            // System.out.println("result "+result.getContent());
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

    public Map<String, Object> updateBacklogMutation(BacklogMutation mutation, String khKhataId, String khasraId) {

        Map<String, Object> khasraMap = new HashMap<>();
        try {

           // System.out.println("mutation "+mutation+" khKhataId "+khKhataId+" khasraId "+khasraId);
            var mutId = mutation.getId();

            BacklogMutation updateMutation = jmMutationBacklogRepository.findById(mutId).get();
            updateMutation.setNewKhataId(khKhataId);
            updateMutation.setNewKhasraId(khasraId);
            BacklogMutation saveMutation = jmMutationBacklogRepository.save(updateMutation);

        //    System.out.println("saveMutation "+saveMutation);
            khasraMap.put("message", "mutation updated Successfully!");
            khasraMap.put("mutationId", saveMutation.getId().toString());
            khasraMap.put("statusCode", "1");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khasra: " + ex.getMessage(), ex);
        }

        return khasraMap;
    }

    public boolean getApprovedMutationByKhewatId(String khewatId) {
        try {

            // System.out.println("khewatId "+khewatId);
            boolean isAllKhasraApproved = backlogMutationRepository.isAllKhasraApprovedInKhewat(khewatId);

            return isAllKhasraApproved;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Something went wrong: " + ex.getMessage(), ex);
        }

    }

       public boolean isAllMutationApprovedInVillage(Long villageId) {
        try {

            // System.out.println("khewatId "+khewatId);
            boolean isAllKhasraApproved = backlogMutationRepository.isAllMutationApprovedInVillage(villageId);

            return isAllKhasraApproved;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Something went wrong: " + ex.getMessage(), ex);
        }

    }


    @Transactional
    public Map<String, Object> deleteBacklogMutationById(Long mutationId) {
        try {
            Map<String, Object> response = new HashMap<>();

            BacklogMutation mutData = backlogMutationRepository.findById(mutationId)
                    .orElseThrow(() -> new RuntimeException("Mutation not found with id: " + mutationId));

          //  System.out.println("Attempting to delete mutation with ID: " + mutationId + " and status: " + mutData.getStatus());

            // Only allow deletion if status is MUTATION_REJECTED or MUTATION_CLARIFICATION_REQUIRED

            if (!EnumSet.of(MutationStatus.MUTATION_REJECTED,MutationStatus.MUTATION_CLARIFICATION_REQUIRED).contains(mutData.getStatus())){
                response.put("success", false);
                response.put("message", "Only REJECTED and SEEK CLARIFICATION mutations can be deleted. Current status: " + mutData.getStatus());
                return response;
            }
            // if ((mutData.getStatus() != MutationStatus.MUTATION_REJECTED && mutData.getStatus() != MutationStatus.MUTATION_CLARIFICATION_REQUIRED)) {
            //     response.put("success", false);
            //     response.put("message", "Only REJECTED and SEEK CLARIFICATION mutations can be deleted. Current status: " + mutData.getStatus());
            //     return response;
            // }

            newOwnersRepository.deleteByMutationId(mutationId);
            if (!"INHERITANCE".equals(mutData.getMutationNature())) {
                mutationSoilDetailRepository.deleteByMutationId(mutationId);
                deductedSoilAreaRepository.deleteByMutationId(mutationId);
                mutationCultivatorsRepository.deleteByMutationId(mutationId);
            }
            // Delete the parent mutation record
            backlogMutationRepository.deleteById(mutationId);
            jamabandiHistoryRepository.deleteByMutationId(mutationId);

            response.put("success", true);
            response.put("message", "Mutation deleted successfully");
            return response;

        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Error deleting mutation data: " + ex.getMessage());
        }
    }

}
