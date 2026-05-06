package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.CultivatorDetailsDto;
import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.models.KhataQuantum;
import org.bisag.JKRevenue.models.OwnerCultivatorMaster;
import org.bisag.JKRevenue.repository.KhataQuantumRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class KhataQuantumService {

    private final KhataQuantumRepository khataQuantumRepository;

    private final OwnerCultivatorService ownerCultivatorService;

    @Transactional
    public void saveCultivators(KhewatModificationSaveRequest request) {

        List<CultivatorDetailsDto> cultivators =
                request.getCultivators();

        if (cultivators == null || cultivators.isEmpty()) {
            return;
        }

        // STEP 0 → sync delete

        Long villageId = cultivators.get(0).getVillageId();

        String khewatId = cultivators.get(0).getKhewatId();

        String khataId = cultivators.get(0).getKhataId();

        List<KhataQuantum> existingQuantums =
                khataQuantumRepository
                        .findByVillageIdAndKhewatIdAndKhataId(
                                villageId,
                                khewatId,
                                khataId
                        );

        List<Long> incomingQuantumIds = cultivators.stream()
                .map(CultivatorDetailsDto::getQuantumId)
                .filter(id -> id != null)
                .toList();

        List<Long> deleteIds = existingQuantums.stream()
                .map(KhataQuantum::getId)
                .filter(id -> !incomingQuantumIds.contains(id))
                .toList();

        if (!deleteIds.isEmpty()) {
            khataQuantumRepository.deleteByIdIn(deleteIds);
        }

        // STEP 1 → save/update

        for (CultivatorDetailsDto dto : cultivators) {

            OwnerCultivatorMaster master =
                    ownerCultivatorService.findOrCreate(dto);

            KhataQuantum quantum = khataQuantumRepository
                    .findByOwnerCultivatorIdAndVillageIdAndKhewatIdAndKhataId(
                            master.getId(),
                            dto.getVillageId(),
                            dto.getKhewatId(),
                            dto.getKhataId()
                    )
                    .orElse(new KhataQuantum());

            quantum.setOwnerCultivatorId(master.getId());

            quantum.setDistrictId(dto.getDistrictId());
            quantum.setTehsilId(dto.getTehsilId());

            quantum.setVillageId(dto.getVillageId());

            quantum.setKhewatId(dto.getKhewatId());
            quantum.setKhataId(dto.getKhataId());

            quantum.setShare(dto.getShare());

            quantum.setAreaKanal(dto.getAreaKanal());
            quantum.setAreaMarla(dto.getAreaMarla());
            quantum.setMarabbaFoot(dto.getMarabbaFoot());

            quantum.setLandType(dto.getLandType());
            quantum.setLandSubType(dto.getLandSubType());

            khataQuantumRepository.save(quantum);
        }
    }

    public List<CultivatorDetailsDto> getCultivators(
        Long villageId,
        String khewatId,
        String khataId
    ) {

        List<Map<String, Object>> list =
                khataQuantumRepository.getCultivators(
                        villageId,
                        khewatId,
                        khataId
                );

        return list.stream().map(row -> {

            CultivatorDetailsDto dto =
                    new CultivatorDetailsDto();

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

            dto.setKhataId(
                    row.get("khataId") != null
                            ? row.get("khataId").toString()
                            : null
            );

            dto.setShare(
                    row.get("share") != null
                            ? row.get("share").toString()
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

            dto.setLandSubType(
                    row.get("landSubType") != null
                            ? ((Number) row.get("landSubType")).longValue()
                            : null
            );

            return dto;

        }).toList();
    }
    
}
