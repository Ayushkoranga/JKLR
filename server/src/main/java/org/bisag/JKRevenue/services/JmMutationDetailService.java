package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.BacklogMutationDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.models.jamabandi.JmMutationDetail;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.DeductedSoilArea;
import org.bisag.JKRevenue.models.mutation.MutationCultivators;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.bisag.JKRevenue.repository.DeductedSoilAreaRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.bisag.JKRevenue.repository.JmMutationBacklogRepository;
import org.bisag.JKRevenue.repository.JmMutationDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.bisag.JKRevenue.repository.MutationCultivatorsRepository;
import org.bisag.JKRevenue.repository.MutationSoilDetailRepository;
import org.bisag.JKRevenue.repository.NewOwnersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.micrometer.common.lang.NonNull;

@Service
public class JmMutationDetailService {

    @Autowired
    JmMutationBacklogRepository jmMutationBacklogRepository;

    @Autowired
    JmMutationDetailRepository jmMutationDetailRepository;

    @Autowired
    JmKhewatDetailRepository jmKhewatDetailRepository;

    @Autowired
    MutationSoilDetailRepository mutationSoilDetailRepository;

    @Autowired
    DeductedSoilAreaRepository deductedSoilAreaRepository;

    @Autowired
    NewOwnersRepository newOwnersRepository;

    @Autowired
    JmSoilDetailRepository jmSoilDetailRepository;

    @Autowired
    MutationCultivatorsRepository mutationCultivatorsRepository;

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    // public Map<String, String> insertMutationDtlRecord(JsonNode json, User user,
    // String khasraId) {
    // Map<String, String> khasraMap = new HashMap<>();

    // try {
    // JsonNode mutationDtlNode = json.path("mutation");

    // JmMutationDetail jmMutationDetail = JmMutationDetail.builder()
    // .khasraId(khasraId)
    // .mutNo(mutationDtlNode.path("mutation_number").asText())
    // .mutType(mutationDtlNode.path("mut_type_id").asText())
    // .build();

    // jmMutationDetailRepository.save(jmMutationDetail);

    // khasraMap.put("message", "Mutation detail Created Successfully!");
    // khasraMap.put("mutDtlId", jmMutationDetail.getMutdtlId());
    // khasraMap.put("statusCode", "1");

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving Mutation detail: " +
    // ex.getMessage(), ex);
    // }

    // return khasraMap;
    // }

   // public Map<String, String> insertMutationDtlRecord(BacklogMutation mutation, User user,  String khasraId) {
    public Map<String, String> insertMutationDtlRecord(String mutNo, String mutId,  String khasraId) {
        Map<String, String> khasraMap = new HashMap<>();

        try {
            // JsonNode mutationDtlNode = json.path("mutation");

            JmMutationDetail jmMutationDetail = JmMutationDetail.builder()
                    .khasraId(khasraId)
                    .mutNo(mutNo)
                    .mutType(mutId)
                    .build();

            jmMutationDetailRepository.save(jmMutationDetail);

            khasraMap.put("message", "Mutation detail Created Successfully!");
            khasraMap.put("mutDtlId", jmMutationDetail.getMutdtlId());
            khasraMap.put("statusCode", "1");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving Mutation detail: " + ex.getMessage(), ex);
        }

        return khasraMap;
    }

    // public Map<String, String> insertBacklogMutation(JsonNode json, User user,
    // String newKhKhataId,
    // String newKhasraId, Map<String, String> soilRes, String mutDtlId) {
    // Map<String, String> mutationMap = new HashMap<>();

    // String newOwner = json.path("mutation").path("new_owners").asText();
    // String remark = "Seller Owners: " + newOwner;

    // BigDecimal kanal = new BigDecimal(soilRes.get("finalKanal").toString());
    // BigDecimal marla = new BigDecimal(soilRes.get("finalMarla").toString());
    // BigDecimal marabba = new BigDecimal(soilRes.get("finalMarabba").toString());

    // String updatingString =
    // json.path("mutation").path("updation_string").asText();

    // // System.out.println("kanal : " + soilRes.get("finalKanal"));

    // try {
    // JsonNode mutationNode = json.path("mutation");

    // BacklogMutation backlogMutation = BacklogMutation.builder()
    // .oldKhewatNo(mutationNode.path("old_khewat_no").asText())
    // .oldKhewatId(mutationNode.path("old_khewat_id").asText())
    // .oldKhataNo(mutationNode.path("old_khata_no").asText())
    // .oldKhataId(mutationNode.path("old_khata_id").asText())
    // .newKhataId(newKhKhataId)
    // .newKhataNo(mutationNode.path("new_khata_no").asText())
    // .oldKhasraNo(mutationNode.path("old_khasra_no").asText())
    // .oldKhasraId(mutationNode.path("old_khasra_id").asText())
    // .newKhasraId(newKhasraId)
    // .newKhasraNo(mutationNode.path("new_khasra_no").asText())
    // .mutationNumber(mutationNode.path("mutation_number").asText())
    // .mutationType(mutationNode.path("mutation_type").asText())
    // .mutDtlId(mutDtlId)
    // .mutationDate(LocalDate.parse(mutationNode.path("mutation_date").asText()))
    // // .remarks(mutationNode.path("remarks").asText())
    // .remarks(remark)
    // .ownerName(mutationNode.path("owner_name").asText())
    // .areaKanal(kanal)
    // .areaMarla(marla)
    // .areaSqftMarabba(marabba)
    // .patwariName(mutationNode.path("patwari_name").asText())
    // .soilType(mutationNode.path("soil_type").asText())
    // // .soilId(soilId)
    // .districtId(mutationNode.path("district_id").asLong())
    // .tehsilId(mutationNode.path("tehsil_id").asLong())
    // .villageId(mutationNode.path("village_id").asLong())
    // .status(MutationStatus.MUTATION_SUBMITTED)
    // .mutationNature("TRANSACTIONAL")
    // .updateString(updatingString)
    // .createdById(user.getId())
    // .updatedById(user.getId())
    // .isDeleted(false)
    // .build();

    // jmMutationBacklogRepository.save(backlogMutation);

    // mutationMap.put("statusCode", "1");
    // mutationMap.put("message", "Backlog Mutation Saved Successfully!");
    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving backlog mutation: " +
    // ex.getMessage(), ex);
    // }

    // return mutationMap;
    // }

    // original save method
    public Map<String, String> insertBacklogMutation(JsonNode json, User user) {
        Map<String, String> mutationMap = new HashMap<>();

        try {

            // System.out.println("kanal : " + soilRes.get("finalKanal"));
            JsonNode mutationNode = json.path("mutation");
            String newOwner = mutationNode.path("new_owners").asText();
            String remark = "Seller Owners: " + newOwner;

            String updatingString = mutationNode.path("updation_string").asText();
            JsonNode NewSoilArea = mutationNode.path("new_soil_area");
            boolean isCalculationExceedKhasra = mutationNode.path("is_calculation_exceed_khasra").asBoolean();

            String mutNature = mutationNode.path("mutation_nature").asText();
            String officerRemark = mutationNode.path("officer_remark").asText();

           // JsonNode oldKhasraArea = mutationNode.path("old_khasra_area");
          //  BigDecimal oldKhasraKanal = new BigDecimal(oldKhasraArea.path("kanal").asText("0"));
           // BigDecimal oldKhasraMarla = new BigDecimal(oldKhasraArea.path("marla").asText("0"));

          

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
                    .newKhataNo(mutationNode.path("new_khata_no").asText())
                    .oldKhasraNo(mutationNode.path("old_khasra_no").asText())
                    .oldKhasraId(mutationNode.path("old_khasra_id").asText())
                    // .newKhasraId(newKhasraId)
                    .newKhasraNo(mutationNode.path("new_khasra_no").asText())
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
                  //  .oldKhasraAreaKanal(oldKhasraKanal)
                  //  .oldKhasraAareaMarla(oldKhasraMarla)
                    // .oldKhasraAreaSqftMarabba(new
                    // BigDecimal(oldKhasraArea.path("kanal").asText()))
                    .newOwners(mutationNode.path("new_owners").asText())
                    .patwariName(mutationNode.path("patwari_name").asText())
                    .soilType(mutationNode.path("soil_type").asText())
                    // .soilId(soilId)
                    .districtId(mutationNode.path("district_id").asLong())
                    .tehsilId(mutationNode.path("tehsil_id").asLong())
                    .villageId(mutationNode.path("village_id").asLong())
                    .status(MutationStatus.valueOf(mutationNode.path("status").asText()))
                    .mutationNature(mutNature)
                    .updateString(updatingString)
                    .createdById(user.getId())
                    .updatedById(user.getId())
                    .isDeleted(false)
                    .isAreaExceed(isCalculationExceedKhasra)
                    .build();

            BacklogMutation jmMutDet = jmMutationBacklogRepository.save(backlogMutation);

              JmKhewatDetail jmKhDt = jmKhewatDetailRepository.findById(mutationNode.path("old_khewat_id").asText()).get();
            // JmKhewatDetail jmKhewtObj =
            // jmKhewatDetailRepository.findById(existing.getOldKhewatId()).get();
            jmKhDt.setStatus(String.valueOf(MutationStatus.MUTATION_UNDER_PROCESS));
            jmKhewatDetailRepository.save(jmKhDt);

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
                            .mutationId(jmMutDet.getId())
                            .build();

                    // saveSoilDetail = jmSoilDetailRepository.save(newSoilAreaData);
                    newSoilDet.add(newSoilAreaData);

                }
            }

            mutationSoilDetailRepository.saveAll(newSoilDet);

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

                  //  JmSoilDetail jmSoil = jmSoilDetailRepository.findBySoilId(indDeduct.path("soilId").asText());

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

            // System.out.println("dedArea " + dedArea);
            deductedSoilAreaRepository.saveAll(dedArea);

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

                newOwnersArray.add(newOwn);

            }
            newOwnersRepository.saveAll(newOwnersArray);

            JsonNode mutCultivatorsObjectsJson = mutationNode.path("cultivators_object");
            // System.out.println("mutCultivatorsObjectsJson "+ mutCultivatorsObjectsJson);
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
                culArr.add(muCu);
            }

            // System.out.println("culArr "+culArr);
            mutationCultivatorsRepository.saveAll(culArr);
            // System.out.println("ownList " + newOwnersArray);

          if(isCalculationExceedKhasra){

            JmKhasraDetail jmKhasra =  jmKhasraDetailRepository.findById(mutationNode.path("old_khasra_id").asText()).get();
            System.out.println("oldKhasra  "+jmKhasra);

            jmKhasra.setAreaExceed(isCalculationExceedKhasra);
            jmKhasraDetailRepository.save(jmKhasra);

          }

            mutationMap.put("statusCode", "1");
            mutationMap.put("mutationId", jmMutDet.getId().toString(0));
            mutationMap.put("message", "Backlog Mutation Saved Successfully!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving backlog mutation: " + ex.getMessage(), ex);
        }

        return mutationMap;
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

    public Map<String, Object> getBacklogMutation(JsonNode json) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            Long villId = json.get("selectedData").get("village").asLong();
            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

            Page<BacklogMutationDto> result = jmMutationBacklogRepository.findAllBacklogMutation(search, villId,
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

    // public Map<String, String> getMutationByKhasra(JsonNode json, User user,
    // String khasraId) {
    // Map<String, String> khKhataMap = new HashMap<>();

    // try {

    // JsonNode khasraNode = json.path("mutation");

    // List<JmMutationDetail> jmMutData =
    // jmMutationDetailRepository.findByKhasraId(khasraId);
    // // System.out.println("jmKhata "+jmKhata.getKastStr());

    // if (jmMutData.size() > 0) {
    // List<JmMutationDetail> newMut = new ArrayList<>();
    // for (JmMutationDetail jmMut : jmMutData) {
    // jmMut.setMutType(khasraNode.path("mut_type_id").asText());
    // jmMut.setMutNo(khasraNode.path("mutation_number").asText());
    // newMut.add(jmMut);
    // }
    // jmMutationDetailRepository.saveAll(newMut);
    // } else {
    // insertMutationDtlRecord(json, user, khasraId);
    // }

    // // System.out.println("newMut "+newMut);
    // khKhataMap.put("statusCode", "1");
    // khKhataMap.put("message", "Khata Created Successfully!");

    // } catch (Exception ex) {
    // ex.printStackTrace();
    // throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(),
    // ex);
    // }

    // return khKhataMap;
    // }

    public Map<String, String> getMutationByKhasra(BacklogMutation mutation, User user, String khasraId) {
        Map<String, String> khKhataMap = new HashMap<>();

        try {

            List<JmMutationDetail> jmMutData = jmMutationDetailRepository.findByKhasraId(khasraId);
            // System.out.println("jmKhata "+jmKhata.getKastStr());

            if (jmMutData.size() > 0) {
                List<JmMutationDetail> newMut = new ArrayList<>();
                for (JmMutationDetail jmMut : jmMutData) {
                    jmMut.setMutType(mutation.getMutationTypeId());
                    jmMut.setMutNo(mutation.getMutationNumber());
                    newMut.add(jmMut);
                }
                jmMutationDetailRepository.saveAll(newMut);
            } else {
              //  insertMutationDtlRecord(mutation, user, khasraId);
              insertMutationDtlRecord(mutation.getMutationNature(), mutation.getMutationTypeId(), khasraId);

            }

            // System.out.println("newMut "+newMut);
            khKhataMap.put("statusCode", "1");
            khKhataMap.put("message", "Khata Created Successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving khewat khata: " + ex.getMessage(), ex);
        }

        return khKhataMap;
    }

}
