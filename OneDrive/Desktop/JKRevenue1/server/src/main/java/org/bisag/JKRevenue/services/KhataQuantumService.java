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
        public void saveCultivators(KhewatModificationSaveRequest request, String currentUser) {
                long serviceStart = System.nanoTime();
                List<CultivatorDetailsDto> cultivators = request.getCultivators();

                if (cultivators == null || cultivators.isEmpty()) {
                        System.out.println("[TIMING] saveCultivators: No cultivators in request. Duration: 0 ms");
                        return;
                }

                // STEP 0 → sync delete (independent of status/createdBy)
                Long villageId = cultivators.get(0).getVillageId();
                String khewatId = cultivators.get(0).getKhewatId();
                String khataId = cultivators.get(0).getKhataId();

                long startFindExisting = System.nanoTime();
                List<KhataQuantum> existing = khataQuantumRepository
                                .findByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);
                long endFindExisting = System.nanoTime();
                System.out.println("[TIMING] saveCultivators: findByVillageIdAndKhewatIdAndKhataId took " + (endFindExisting - startFindExisting) / 1_000_000.0 + " ms. Found: " + existing.size());

                List<Long> incomingQuantumIds = cultivators.stream()
                                .map(CultivatorDetailsDto::getQuantumId)
                                .filter(id -> id != null)
                                .toList();

                List<Long> deleteIds = existing.stream()
                                .map(KhataQuantum::getId)
                                .filter(id -> !incomingQuantumIds.contains(id))
                                .toList();

                if (!deleteIds.isEmpty()) {
                        long startDelete = System.nanoTime();
                        khataQuantumRepository.deleteByIdIn(deleteIds);
                        long endDelete = System.nanoTime();
                        System.out.println("[TIMING] saveCultivators: deleteByIdIn took " + (endDelete - startDelete) / 1_000_000.0 + " ms for " + deleteIds.size() + " records");
                }

                // STEP 1 → save/update
                int index = 1;
                for (CultivatorDetailsDto dto : cultivators) {
                        long loopStart = System.nanoTime();
                        System.out.println("[TIMING]   saveCultivators: Processing cultivator " + index + "/" + cultivators.size());

                        OwnerCultivatorMaster master = ownerCultivatorService.findOrCreate(dto);

                        long startQuantumLookup = System.nanoTime();
                        KhataQuantum quantum = null;

                        if (dto.getQuantumId() != null) {
                                quantum = khataQuantumRepository.findById(dto.getQuantumId()).orElse(null);
                        }

                        if (quantum == null) {
                                quantum = khataQuantumRepository
                                                .findByOwnerCultivatorIdAndVillageIdAndKhewatIdAndKhataId(
                                                                master.getId(),
                                                                dto.getVillageId(),
                                                                dto.getKhewatId(),
                                                                dto.getKhataId())
                                                .orElse(null);
                        }
                        long endQuantumLookup = System.nanoTime();
                        System.out.println("[TIMING]   saveCultivators: quantum lookup took " + (endQuantumLookup - startQuantumLookup) / 1_000_000.0 + " ms");

                        if (quantum == null) {
                                quantum = new KhataQuantum();
                        }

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

                        long startQuantumSave = System.nanoTime();
                        khataQuantumRepository.save(quantum);
                        long endQuantumSave = System.nanoTime();
                        System.out.println("[TIMING]   saveCultivators: quantum save took " + (endQuantumSave - startQuantumSave) / 1_000_000.0 + " ms");

                        long loopEnd = System.nanoTime();
                        System.out.println("[TIMING]   saveCultivators: Finished cultivator " + index + " loop iteration in " + (loopEnd - loopStart) / 1_000_000.0 + " ms");
                        index++;
                }
                long serviceEnd = System.nanoTime();
                System.out.println("[TIMING] saveCultivators: Completed total saveCultivators in " + (serviceEnd - serviceStart) / 1_000_000.0 + " ms");
        }

        public List<CultivatorDetailsDto> getCultivators(
                        Long villageId,
                        String khewatId,
                        String khataId,
                        String currentUser,
                        boolean isView) {

                List<Map<String, Object>> list = khataQuantumRepository.getCultivators(
                                villageId,
                                khewatId,
                                khataId,
                                currentUser,
                                isView);

                return list.stream().map(row -> {

                        CultivatorDetailsDto dto = new CultivatorDetailsDto();

                        dto.setQuantumId(
                                        row.get("quantumId") != null
                                                        ? ((Number) row.get("quantumId")).longValue()
                                                        : null);

                        dto.setId(
                                        row.get("id") != null
                                                        ? ((Number) row.get("id")).longValue()
                                                        : null);

                        dto.setName(
                                        row.get("name") != null
                                                        ? row.get("name").toString()
                                                        : null);

                        dto.setRelation(
                                        row.get("relation") != null
                                                        ? row.get("relation").toString()
                                                        : null);

                        dto.setOtherRelation(
                                        row.get("otherRelation") != null
                                                        ? row.get("otherRelation").toString()
                                                        : null);

                        dto.setParentage(
                                        row.get("parentage") != null
                                                        ? row.get("parentage").toString()
                                                        : null);

                        dto.setCasteId(
                                        row.get("casteId") != null
                                                        ? ((Number) row.get("casteId")).longValue()
                                                        : null);

                        dto.setAddress(
                                        row.get("address") != null
                                                        ? row.get("address").toString()
                                                        : null);

                        dto.setDistrictId(
                                        row.get("districtId") != null
                                                        ? ((Number) row.get("districtId")).longValue()
                                                        : null);

                        dto.setTehsilId(
                                        row.get("tehsilId") != null
                                                        ? ((Number) row.get("tehsilId")).longValue()
                                                        : null);

                        dto.setVillageId(
                                        row.get("villageId") != null
                                                        ? ((Number) row.get("villageId")).longValue()
                                                        : null);

                        dto.setKhewatId(
                                        row.get("khewatId") != null
                                                        ? row.get("khewatId").toString()
                                                        : null);

                        dto.setKhataId(
                                        row.get("khataId") != null
                                                        ? row.get("khataId").toString()
                                                        : null);

                        dto.setShare(
                                        row.get("share") != null
                                                        ? row.get("share").toString()
                                                        : null);

                        dto.setAreaKanal(
                                        row.get("areaKanal") != null
                                                        ? new BigDecimal(row.get("areaKanal").toString())
                                                        : null);

                        dto.setAreaMarla(
                                        row.get("areaMarla") != null
                                                        ? new BigDecimal(row.get("areaMarla").toString())
                                                        : null);

                        dto.setMarabbaFoot(
                                        row.get("marabbaFoot") != null
                                                        ? new BigDecimal(row.get("marabbaFoot").toString())
                                                        : null);

                        dto.setLandType(
                                        row.get("landType") != null
                                                        ? ((Number) row.get("landType")).longValue()
                                                        : null);

                        dto.setLandSubType(
                                        row.get("landSubType") != null
                                                        ? ((Number) row.get("landSubType")).longValue()
                                                        : null);

                        return dto;

                }).toList();
        }

}
