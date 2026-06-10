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
    public void saveOwners(KhewatModificationSaveRequest request, String currentUser) {
        long serviceStart = System.nanoTime();
        List<OwnerDetailsDto> owners = request.getOwners();

        if (owners == null || owners.isEmpty()) {
            System.out.println("[TIMING] saveOwners: No owners in request. Duration: 0 ms");
            return;
        }

        // STEP 0 → sync delete (independent of status/createdBy)
        Long villageId = owners.get(0).getVillageId();
        String khewatId = owners.get(0).getKhewatId();

        long startFindExisting = System.nanoTime();
        List<KhewatQuantum> existing = khewatQuantumRepository.findByVillageIdAndKhewatId(villageId, khewatId);
        long endFindExisting = System.nanoTime();
        System.out.println("[TIMING] saveOwners: findByVillageIdAndKhewatId took " + (endFindExisting - startFindExisting) / 1_000_000.0 + " ms. Found: " + existing.size());

        List<Long> incomingQuantumIds = owners.stream()
                .map(OwnerDetailsDto::getQuantumId)
                .filter(id -> id != null)
                .toList();

        List<Long> deleteIds = existing.stream()
                .map(KhewatQuantum::getId)
                .filter(id -> !incomingQuantumIds.contains(id))
                .toList();

        if (!deleteIds.isEmpty()) {
            long startDelete = System.nanoTime();
            khewatQuantumRepository.deleteByIdIn(deleteIds);
            long endDelete = System.nanoTime();
            System.out.println("[TIMING] saveOwners: deleteByIdIn took " + (endDelete - startDelete) / 1_000_000.0 + " ms for " + deleteIds.size() + " records");
        }

        int index = 1;
        for (OwnerDetailsDto dto : owners) {
            long loopStart = System.nanoTime();
            System.out.println("[TIMING]   saveOwners: Processing owner " + index + "/" + owners.size());

            // STEP 1 → master
            OwnerCultivatorMaster master =
                    ownerCultivatorService.findOrCreate(dto);

            // STEP 2 → quantum
            long startQuantumLookup = System.nanoTime();
            KhewatQuantum quantum = null;
            
            if (dto.getQuantumId() != null) {
                quantum = khewatQuantumRepository.findById(dto.getQuantumId()).orElse(null);
            }
            
            if (quantum == null) {
                quantum = khewatQuantumRepository
                        .findByOwnerCultivatorIdAndVillageIdAndKhewatId(
                                master.getId(),
                                dto.getVillageId(),
                                dto.getKhewatId())
                        .orElse(null);
            }
            long endQuantumLookup = System.nanoTime();
            System.out.println("[TIMING]   saveOwners: quantum lookup took " + (endQuantumLookup - startQuantumLookup) / 1_000_000.0 + " ms");

            if (quantum == null) {
                quantum = new KhewatQuantum();
            }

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

            long startQuantumSave = System.nanoTime();
            khewatQuantumRepository.save(quantum);
            long endQuantumSave = System.nanoTime();
            System.out.println("[TIMING]   saveOwners: quantum save took " + (endQuantumSave - startQuantumSave) / 1_000_000.0 + " ms");

            long loopEnd = System.nanoTime();
            System.out.println("[TIMING]   saveOwners: Finished owner " + index + " loop iteration in " + (loopEnd - loopStart) / 1_000_000.0 + " ms");
            index++;
        }
        long serviceEnd = System.nanoTime();
        System.out.println("[TIMING] saveOwners: Completed total saveOwners in " + (serviceEnd - serviceStart) / 1_000_000.0 + " ms");
    }


    public List<OwnerDetailsDto> getOwners(
                Long villageId,
                String khewatId,
                String currentUser,
                boolean isView
        ) {

        List<Map<String, Object>> list =
                khewatQuantumRepository.getOwners(
                        villageId,
                        khewatId,
                        currentUser,
                        isView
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
