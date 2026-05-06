package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.MutationDto;
import org.bisag.JKRevenue.DTO.SoilDto;
import org.bisag.JKRevenue.DTO.SoilMutationTypeDto;
import org.bisag.JKRevenue.models.SoilMutationType;
import org.bisag.JKRevenue.repository.JmMutationDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.bisag.JKRevenue.repository.SoilMutationTypeRepository;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.fasterxml.jackson.core.type.TypeReference;


@Service
@RequiredArgsConstructor
public class SoilMutationTypeService {

    private final SoilMutationTypeRepository soilMutationTypeRepository;

    private final JmSoilDetailRepository jmSoilDetailRepository;

    private final JmMutationDetailRepository jmMutationDetailRepository;

    @Transactional
    public void saveSoilAndMutationTypes(KhewatModificationSaveRequest request) throws Exception {

        List<SoilMutationTypeDto> list = request.getLandTypes();
        if (list == null || list.isEmpty()) return;

        SoilMutationTypeDto dto = list.get(0);
        ObjectMapper mapper = new ObjectMapper();

        String soilJson = mapper.writeValueAsString(dto.getSoilDetails());
        String mutationJson = mapper.writeValueAsString(dto.getMutationDetails());

        SoilMutationType entity = soilMutationTypeRepository
            .findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                dto.getVillageId(),
                dto.getKhewatId(),
                dto.getKhataId(),
                dto.getKhasraId()
            )
            .orElse(new SoilMutationType());

        entity.setDistrictId(dto.getDistrictId());
        entity.setTehsilId(dto.getTehsilId());
        entity.setVillageId(dto.getVillageId());
        entity.setKhewatId(dto.getKhewatId());
        entity.setKhataId(dto.getKhataId());
        entity.setKhasraId(dto.getKhasraId());
        entity.setOwnershipType(dto.getOwnershipType());
        entity.setAcquisitionType(dto.getAcquisitionType());

        entity.setSoilDetails(soilJson);
        entity.setMutationDetails(mutationJson);

        soilMutationTypeRepository.save(entity);
    }

    public List<SoilMutationTypeDto> getLandTypes(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    ) throws Exception {

        Optional<SoilMutationType> optional = soilMutationTypeRepository
            .findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                villageId, khewatId, khataId, khasraId
            );

        if (optional.isEmpty()) return List.of();
        SoilMutationType entity = optional.get();
        ObjectMapper mapper = new ObjectMapper();
        SoilMutationTypeDto dto = new SoilMutationTypeDto();

        dto.setDistrictId(entity.getDistrictId());
        dto.setTehsilId(entity.getTehsilId());
        dto.setVillageId(entity.getVillageId());
        dto.setKhewatId(entity.getKhewatId());
        dto.setKhataId(entity.getKhataId());
        dto.setKhasraId(entity.getKhasraId());

        dto.setOwnershipType(entity.getOwnershipType());
        dto.setAcquisitionType(entity.getAcquisitionType());

        if (entity.getSoilDetails() != null) {
            dto.setSoilDetails(
                mapper.readValue(
                    entity.getSoilDetails(),
                    new TypeReference<List<SoilDto>>() {}
                )
            );
        }

        if (entity.getMutationDetails() != null) {
            dto.setMutationDetails(
                mapper.readValue(
                    entity.getMutationDetails(),
                    new TypeReference<List<MutationDto>>() {}
                )
            );
        }
        return List.of(dto);
    }

    public Map<String, Object> getKhasraSoilMutationDetails(String khasraId) {
        List<Map<String, Object>> soil = jmSoilDetailRepository.getSoilDataByKhasraId(khasraId);
        List<Map<String, Object>> mutation = jmMutationDetailRepository.getDataByKhasraId(khasraId);
        Map<String, Object> response = new HashMap<>();
        response.put("soilDetails", soil);
        response.put("mutationDetails", mutation);

        return response;
    }
}