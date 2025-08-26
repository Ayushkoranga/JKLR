package org.bisag.JKRevenue.services;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.bisag.JKRevenue.DTO.BacklogMutationDto;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.MutationStatus;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.repository.JmMutationBacklogRepository;
import org.bisag.JKRevenue.repository.JmMutationDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JmMutationDetailService {

    @Autowired
    JmMutationBacklogRepository jmMutationBacklogRepository;

    public Map<String, String> insertBacklogMutation(JsonNode json, User user) {
        Map<String, String> mutationMap = new HashMap<>();

        try {
            JsonNode mutationNode = json.path("mutation");

            BacklogMutation backlogMutation = BacklogMutation.builder()
                    .khataNo(mutationNode.path("khata_no").asText())
                    .khewatNo(mutationNode.path("khewat_no").asText())
                    .khasraNo(mutationNode.path("khasra_no").asText())
                    .mutationNumber(mutationNode.path("mutation_number").asText())
                    .mutationType(mutationNode.path("mutation_type").asText())
                    .mutationDate(LocalDate.parse(mutationNode.path("mutation_date").asText()))
                    .remarks(mutationNode.path("remarks").asText())
                    .ownerName(mutationNode.path("owner_name").asText())
                    .areaKanal(Long.parseLong(mutationNode.path("area_kanal").asText("0")))
                    .areaMarla(Long.parseLong(mutationNode.path("area_marla").asText("0")))
                    .newKhasraNo(mutationNode.path("new_khasra_no").asText())
                    .oldKhasraNo(mutationNode.path("khasra_no").asText()) // or use another field if needed
                    .patwariName(mutationNode.path("patwari_name").asText())
                    .soilType(mutationNode.path("soil_type").asText())
                    .districtId(Long.parseLong(mutationNode.path("district_id").asText()))
                    .tehsilId(Long.parseLong(mutationNode.path("tehsil_id").asText()))
                    .villageId(Long.parseLong(mutationNode.path("village_id").asText()))
                    .status(MutationStatus.MUTATION_SUBMITTED) // or any default or derived status
                    .updatedById(user.getId())
                    .isDeleted(false)
                    .build();

            // Save to DB
            jmMutationBacklogRepository.save(backlogMutation);

            mutationMap.put("statusCode", "1");
            mutationMap.put("message", "Mutation Saved Successfully!");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving mutation: " + ex.getMessage(), ex);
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
            // String status = json.has("status") ? json.get("status").asText() : "";
            Long villId = json.get("selectedData").get("village").asLong();
            // Long villId= 5686L;

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));
            // boolean checkEmpty = status.isBlank();

            // Set<Role> roles = user.getRoles();
            // ERole userRole = null;
            // List<Long> villages = new ArrayList<>();

            // for(Role r:roles){
            // userRole=r.getName();
            // if(userRole.equals(ERole.ROLE_TEHSILDAR)){
            // villages=jkVillageService.getVillageListByTehsil(user.getTehsilId());
            // }
            // }

            Page<BacklogMutationDto> result = jmMutationBacklogRepository.findAllBacklogMutation(search, villId,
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

}
