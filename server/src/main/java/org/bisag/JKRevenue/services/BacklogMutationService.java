package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.DeductedSoilArea;
import org.bisag.JKRevenue.models.mutation.MutationCultivators;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.bisag.JKRevenue.repository.BacklogMutationRepository;
import org.bisag.JKRevenue.repository.DeductedSoilAreaRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.MutationCultivatorsRepository;
import org.bisag.JKRevenue.repository.MutationSoilDetailRepository;
import org.bisag.JKRevenue.repository.NewOwnersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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

    public Map<String, Object> getMutationCount(User user) {
        try {
            Set<Role> roles = user.getRoles();
            ERole userRole = null;
            List<Long> villages = new ArrayList<>();

            for (Role r : roles) {
                userRole = r.getName();
                if (userRole.equals(ERole.ROLE_TEHSILDAR)) {
                    villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
                } else if (userRole.equals(ERole.ROLE_NAIB_TEHSILDAR) || userRole.equals(ERole.ROLE_GIRDAWAR)
                        || userRole.equals(ERole.ROLE_PATWARI)) {
                    Long[] villId = user.getVillageId();
                    villages = Arrays.stream(villId).collect(Collectors.toList());
                    // villages = Collections.singletonList(user.getVillageId());
                }
            }
            Map<String, Object> jamabandiCount = backlogMutationRepository.getMutationCount(villages);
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
            List<Map<String, Object>> cultivators = mutationCultivatorsRepository
                    .findCultivatorsByMutationId(mutationId);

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

    @Transactional
    public Map<String, String> editMutation(JsonNode json, User user) {
        Map<String, String> mutationMap = new HashMap<>();

        try {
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

          
         
            // JmKhewatDetail jmKhewtObj = jmKhewatDetailRepository.findById(existing.getOldKhewatId()).get();

            // if(!String.valueOf(MutationStatus.MUTATION_APPROVED).equals(status) && !String.valueOf(MutationStatus.MUTATION_REJECTED).equals(status)){
            //     jmKhewtObj.setStatus(String.valueOf(MutationStatus.MUTATION_UNDER_PROCESS));
            // } else {
            //     jmKhewtObj.setStatus("");
            // }

            // jmKhewatDetailRepository.save(jmKhewtObj);

            if (!"MUTATION_SUBMITTED".equals(status) && !"MUTATION_EDITED".equals(status)) {
                // System.out.println("status "+status);
                existing.setOfficerRemarks(officerRemark);
                existing.setStatus(MutationStatus.valueOf(status));
                existing.setUpdatedById(user.getId());
                existing.setUpdatedOn(LocalDateTime.now());
                mutationMap.put("statusCode", "1");
                mutationMap.put("message", "Mutation Updated");
                return mutationMap;
            }

            String mutNature = mutationNode.path("mutation_nature").asText();
            String newOwner = mutationNode.path("new_owners").asText();
            String remark = "Seller Owners: " + newOwner;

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

            backlogMutationRepository.save(existing);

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
                            .mutationId(existing.getId())
                            .build();

                    newSoilDet.add(newSoilAreaData);
                }
            }

            mutationSoilDetailRepository.saveAll(newSoilDet);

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

            deductedSoilAreaRepository.saveAll(dedArea);

            // --- Re-insert New Owners ---
            String newOwnerObjectsJson = mutationNode.path("new_owner_objects").asText();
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
                newOwn.setMutationId(existing.getId());
                newOwnersArray.add(newOwn);
            }

            newOwnersRepository.saveAll(newOwnersArray);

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
                culArr.add(muCu);
            }

            mutationCultivatorsRepository.saveAll(culArr);

            boolean isAllKhewatApproved = backlogMutationRepository.isAllKhasraApprovedInKhewat(existing.getOldKhewatId());
            if(isAllKhewatApproved){
               JmKhewatDetail finalKhewat = jmKhewatDetailRepository.findByKhewatId(existing.getOldKhewatId());
               finalKhewat.setStatus("");
               jmKhewatDetailRepository.save(finalKhewat);
            }

            // --- Response ---
            mutationMap.put("statusCode", "1");
            mutationMap.put("mutationId", existing.getId().toString(0));
            mutationMap.put("message", "Backlog Mutation Updated Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error updating backlog mutation: " + ex.getMessage(), ex);
        }

        return mutationMap;
    }

}
