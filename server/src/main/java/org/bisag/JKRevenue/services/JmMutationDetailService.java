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
