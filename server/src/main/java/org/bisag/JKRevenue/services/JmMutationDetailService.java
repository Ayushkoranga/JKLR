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

    // public Map<String, String> insertMutationDtlRecord(BacklogMutation mutation,
    // User user, String khasraId) {
    public Map<String, String> insertMutationDtlRecord(String mutNo, String mutId, String khasraId) {
        Map<String, String> khasraMap = new HashMap<>();

        try {
            // JsonNode mutationDtlNode = json.path("mutation");

            JmMutationDetail jmMutationDetail = JmMutationDetail.builder()
                    .khasraId(khasraId)
                    .mutNo(mutNo)
                    .mutType(mutId)
                    .build();

            //jmMutationDetailRepository.save(jmMutationDetail);
            jmMutationDetailRepository.saveAndFlush(jmMutationDetail);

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
                // insertMutationDtlRecord(mutation, user, khasraId);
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
