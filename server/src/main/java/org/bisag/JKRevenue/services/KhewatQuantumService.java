package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.OwnerDetailsDto;
import org.bisag.JKRevenue.models.KhewatQuantum;
import org.bisag.JKRevenue.models.OwnerCultivatorMaster;
import org.bisag.JKRevenue.repository.KhewatQuantumRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KhewatQuantumService {

    private final KhewatQuantumRepository khewatQuantumRepository;

    private final OwnerCultivatorService ownerCultivatorService;

    @Transactional
    public void saveOwners(KhewatModificationSaveRequest request) {

        List<OwnerDetailsDto> owners = request.getOwners();

        if (owners == null || owners.isEmpty()) {
            return;
        }
        // STEP 0 → sync delete
        Long villageId = owners.get(0).getVillageId();
        String khewatId = owners.get(0).getKhewatId();

        List<KhewatQuantum> existingQuantums =
                khewatQuantumRepository.findByVillageIdAndKhewatId(
                        villageId,
                        khewatId
                );

        List<Long> incomingQuantumIds = owners.stream()
                .map(OwnerDetailsDto::getQuantumId)
                .filter(id -> id != null)
                .toList();

        List<Long> deleteIds = existingQuantums.stream()
                .map(KhewatQuantum::getId)
                .filter(id -> !incomingQuantumIds.contains(id))
                .toList();

        if (!deleteIds.isEmpty()) {
            khewatQuantumRepository.deleteByIdIn(deleteIds);
        }

        for (OwnerDetailsDto dto : owners) {

            // STEP 1 → master
            OwnerCultivatorMaster master =
                    ownerCultivatorService.findOrCreate(dto);

            // STEP 2 → quantum
            KhewatQuantum quantum = khewatQuantumRepository
                    .findByOwnerCultivatorIdAndVillageIdAndKhewatId(
                            master.getId(),
                            dto.getVillageId(),
                            dto.getKhewatId()
                    )
                    .orElse(new KhewatQuantum());

            quantum.setOwnerCultivatorId(master.getId());

            quantum.setDistrictId(dto.getDistrictId());
            quantum.setTehsilId(dto.getTehsilId());
            quantum.setVillageId(dto.getVillageId());

            quantum.setKhewatId(dto.getKhewatId());

            quantum.setAreaKanal(dto.getAreaKanal());
            quantum.setAreaMarla(dto.getAreaMarla());
            quantum.setMarabbaFoot(dto.getMarabbaFoot());

            quantum.setLandType(dto.getLandType());
            quantum.setLandSubType(dto.getLandSubType());

            khewatQuantumRepository.save(quantum);
        }
    }


    public List<OwnerDetailsDto> getOwners(
                Long villageId,
                String khewatId
        ) {

        List<Map<String, Object>> list =
                khewatQuantumRepository.getOwners(
                        villageId,
                        khewatId
                );

        return list.stream().map(row -> {

                OwnerDetailsDto dto = new OwnerDetailsDto();

                dto.setQuantumId(
                        row.get("quantumId") != null
                                ? ((Number) row.get("quantumId")).longValue()
                                : null
                );

                dto.setId(
                        row.get("id") != null
                                ? ((Number) row.get("id")).longValue()
                                : null
                );

                dto.setName(
                        row.get("name") != null
                                ? row.get("name").toString()
                                : null
                );

                dto.setRelation(
                        row.get("relation") != null
                                ? row.get("relation").toString()
                                : null
                );

                dto.setOtherRelation(
                        row.get("otherRelation") != null
                                ? row.get("otherRelation").toString()
                                : null
                );

                dto.setParentage(
                        row.get("parentage") != null
                                ? row.get("parentage").toString()
                                : null
                );

                dto.setCasteId(
                        row.get("casteId") != null
                                ? ((Number) row.get("casteId")).longValue()
                                : null
                );

                dto.setCasteName(
                        row.get("casteName") != null
                                ? row.get("casteName").toString()
                                : null
                );

                dto.setAddress(
                        row.get("address") != null
                                ? row.get("address").toString()
                                : null
                );

                dto.setDistrictId(
                        row.get("districtId") != null
                                ? ((Number) row.get("districtId")).longValue()
                                : null
                );

                dto.setTehsilId(
                        row.get("tehsilId") != null
                                ? ((Number) row.get("tehsilId")).longValue()
                                : null
                );

                dto.setVillageId(
                        row.get("villageId") != null
                                ? ((Number) row.get("villageId")).longValue()
                                : null
                );

                dto.setKhewatId(
                        row.get("khewatId") != null
                                ? row.get("khewatId").toString()
                                : null
                );

                dto.setKhewatNo(
                        row.get("khewatNo") != null
                                ? row.get("khewatNo").toString()
                                : null
                );

                dto.setAreaKanal(
                        row.get("areaKanal") != null
                                ? new BigDecimal(row.get("areaKanal").toString())
                                : null
                );

                dto.setAreaMarla(
                        row.get("areaMarla") != null
                                ? new BigDecimal(row.get("areaMarla").toString())
                                : null
                );

                dto.setMarabbaFoot(
                        row.get("marabbaFoot") != null
                                ? new BigDecimal(row.get("marabbaFoot").toString())
                                : null
                );

                dto.setLandType(
                        row.get("landType") != null
                                ? ((Number) row.get("landType")).longValue()
                                : null
                );

                dto.setLandTypeName(
                        row.get("landTypeName") != null
                                ? row.get("landTypeName").toString()
                                : null
                );

                dto.setLandSubType(
                        row.get("landSubType") != null
                                ? ((Number) row.get("landSubType")).longValue()
                                : null
                );

                dto.setLandSubTypeName(
                        row.get("landSubTypeName") != null
                                ? row.get("landSubTypeName").toString()
                                : null
                );

                return dto;

        }).toList();
        }
    
}
