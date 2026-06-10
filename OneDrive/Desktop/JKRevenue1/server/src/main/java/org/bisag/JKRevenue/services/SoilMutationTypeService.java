package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.MutationDto;
import org.bisag.JKRevenue.DTO.SoilDto;
import org.bisag.JKRevenue.DTO.SoilMutationFlatRowDto;
import org.bisag.JKRevenue.DTO.SoilMutationTypeDto;
import org.bisag.JKRevenue.models.MutationType;
import org.bisag.JKRevenue.models.SoilType;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmMutationDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.bisag.JKRevenue.repository.MutationTypeRepository;
import org.bisag.JKRevenue.repository.SoilTypeRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SoilMutationTypeService {

        private final SoilTypeRepository soilTypeRepository;
        private final MutationTypeRepository mutationTypeRepository;
        private final JmSoilDetailRepository jmSoilDetailRepository;
        private final JmMutationDetailRepository jmMutationDetailRepository;
        private final JmKhasraDetailRepository jmKhasraDetailRepository;

        @Transactional
        public void saveSoilAndMutationTypes(KhewatModificationSaveRequest request, String currentUser) {
                long serviceStart = System.nanoTime();
                String status = request.getStatus() != null ? request.getStatus() : "SUBMITTED";

                List<SoilMutationTypeDto> list = request.getLandTypes();
                if ("SUBMITTED".equals(status)) {
                        if (list == null || list.isEmpty()) {
                                throw new RuntimeException("Soil Type and Mutation Type are mandatory for final save.");
                        }
                        SoilMutationTypeDto dto = list.get(0);
                        if (dto.getSoilDetails() == null || dto.getSoilDetails().isEmpty()) {
                                throw new RuntimeException("Soil Type is mandatory for final save.");
                        }
                        if (dto.getMutationDetails() == null || dto.getMutationDetails().isEmpty()) {
                                throw new RuntimeException("Mutation Type is mandatory for final save.");
                        }
                }

                if (list == null || list.isEmpty()) {
                        System.out.println("[TIMING] saveSoilAndMutationTypes: No land types in request. Duration: 0 ms");
                        return;
                }
                SoilMutationTypeDto dto = list.get(0);
                
                long startKhasraFind = System.nanoTime();
                JmKhasraDetail khasraDetail = jmKhasraDetailRepository.findByKhasraId(
                                dto.getKhasraId());
                long endKhasraFind = System.nanoTime();
                System.out.println("[TIMING] saveSoilAndMutationTypes: findByKhasraId took " + (endKhasraFind - startKhasraFind) / 1_000_000.0 + " ms");

                if (khasraDetail != null) {
                        khasraDetail.setOwnershipType(
                                        dto.getOwnershipType());

                        khasraDetail.setAcquisitionType(
                                        dto.getAcquisitionType());
                        khasraDetail.setModificationStatus(status);
                        if ("DRAFT".equals(status) || khasraDetail.getModificationCreatedBy() == null) {
                                khasraDetail.setModificationCreatedBy(currentUser);
                        }
                        long startKhasraSave = System.nanoTime();
                        jmKhasraDetailRepository.save(khasraDetail);
                        long endKhasraSave = System.nanoTime();
                        System.out.println("[TIMING] saveSoilAndMutationTypes: khasraDetail save took " + (endKhasraSave - startKhasraSave) / 1_000_000.0 + " ms");
                }

                // Delete logic
                long startDeletes = System.nanoTime();
                soilTypeRepository.deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                                dto.getVillageId(), dto.getKhewatId(), dto.getKhataId(), dto.getKhasraId());
                mutationTypeRepository.deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                                dto.getVillageId(), dto.getKhewatId(), dto.getKhataId(), dto.getKhasraId());
                long endDeletes = System.nanoTime();
                System.out.println("[TIMING] saveSoilAndMutationTypes: delete existing soil and mutation took " + (endDeletes - startDeletes) / 1_000_000.0 + " ms");

                // save soil rows
                if (dto.getSoilDetails() != null) {
                        long startSoilLoop = System.nanoTime();
                        int soilIndex = 1;
                        for (SoilDto soilDto : dto.getSoilDetails()) {
                                SoilType soil = new SoilType();
                                soil.setDistrictId(dto.getDistrictId());
                                soil.setTehsilId(dto.getTehsilId());
                                soil.setVillageId(dto.getVillageId());
                                soil.setKhewatId(dto.getKhewatId());
                                soil.setKhataId(dto.getKhataId());
                                soil.setKhasraId(dto.getKhasraId());
                                soil.setSoilTypeId(
                                                soilDto.getSoil_id());
                                soil.setAreaKanal(
                                                soilDto.getArea_kanal() != null
                                                                ? soilDto.getArea_kanal().doubleValue()
                                                                : 0);

                                soil.setAreaMarla(
                                                soilDto.getArea_marla() != null
                                                                ? soilDto.getArea_marla().doubleValue()
                                                                : 0);

                                soil.setMarabbaFoot(
                                                soilDto.getMarabbaFoot() != null
                                                                ? soilDto.getMarabbaFoot().doubleValue()
                                                                : 0);

                                if (soil.getCreatedBy() == null) {
                                        soil.setCreatedBy(currentUser);
                                }

                                long startSoilSave = System.nanoTime();
                                soilTypeRepository.save(soil);
                                long endSoilSave = System.nanoTime();
                                System.out.println("[TIMING]   saveSoilAndMutationTypes: save soil " + soilIndex + "/" + dto.getSoilDetails().size() + " took " + (endSoilSave - startSoilSave) / 1_000_000.0 + " ms");
                                soilIndex++;
                        }
                        long endSoilLoop = System.nanoTime();
                        System.out.println("[TIMING] saveSoilAndMutationTypes: Total soil loop save took " + (endSoilLoop - startSoilLoop) / 1_000_000.0 + " ms");
                }

                // save mutation rows
                if (dto.getMutationDetails() != null) {
                        long startMutationLoop = System.nanoTime();
                        int mutIndex = 1;
                        for (MutationDto mutationDto : dto.getMutationDetails()) {
                                MutationType mutation = new MutationType();
                                mutation.setDistrictId(dto.getDistrictId());
                                mutation.setTehsilId(dto.getTehsilId());
                                mutation.setVillageId(dto.getVillageId());
                                mutation.setKhewatId(dto.getKhewatId());
                                mutation.setKhataId(dto.getKhataId());
                                mutation.setKhasraId(dto.getKhasraId());
                                mutation.setMutationTypeId(
                                                mutationDto.getMut_type());
                                mutation.setMutationNo(
                                                mutationDto.getMut_no());

                                if (mutation.getCreatedBy() == null) {
                                        mutation.setCreatedBy(currentUser);
                                }

                                long startMutationSave = System.nanoTime();
                                mutationTypeRepository.save(mutation);
                                long endMutationSave = System.nanoTime();
                                System.out.println("[TIMING]   saveSoilAndMutationTypes: save mutation " + mutIndex + "/" + dto.getMutationDetails().size() + " took " + (endMutationSave - startMutationSave) / 1_000_000.0 + " ms");
                                mutIndex++;
                        }
                        long endMutationLoop = System.nanoTime();
                        System.out.println("[TIMING] saveSoilAndMutationTypes: Total mutation loop save took " + (endMutationLoop - startMutationLoop) / 1_000_000.0 + " ms");
                }
                long serviceEnd = System.nanoTime();
                System.out.println("[TIMING] saveSoilAndMutationTypes: Completed total saveSoilAndMutationTypes in " + (serviceEnd - serviceStart) / 1_000_000.0 + " ms");
        }

        public List<SoilMutationTypeDto> getLandTypes(
                        Long villageId,
                        String khewatId,
                        String khataId,
                        String khasraId,
                        String currentUser) {

                JmKhasraDetail khasraDetail = jmKhasraDetailRepository.findByKhasraId(khasraId);
                // If it's a draft created by someone else, isolate it (return empty list)!
                if (khasraDetail != null && "DRAFT".equals(khasraDetail.getModificationStatus()) &&
                                !currentUser.equals(khasraDetail.getModificationCreatedBy())) {
                        return List.of();
                }

                List<SoilType> soilList = soilTypeRepository.findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                                villageId, khewatId, khataId, khasraId);

                List<MutationType> mutationList = mutationTypeRepository
                                .findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                                                villageId, khewatId, khataId, khasraId);

                if (soilList.isEmpty() && mutationList.isEmpty()) {
                        return List.of();
                }

                SoilMutationTypeDto dto = new SoilMutationTypeDto();
                // set common fields from first available row
                if (!soilList.isEmpty()) {
                        SoilType soil = soilList.get(0);
                        dto.setDistrictId(soil.getDistrictId());
                        dto.setTehsilId(soil.getTehsilId());
                        dto.setVillageId(soil.getVillageId());
                        dto.setKhewatId(soil.getKhewatId());
                        dto.setKhataId(soil.getKhataId());
                        dto.setKhasraId(soil.getKhasraId());
                } else {
                        MutationType mutation = mutationList.get(0);
                        dto.setDistrictId(mutation.getDistrictId());
                        dto.setTehsilId(mutation.getTehsilId());
                        dto.setVillageId(mutation.getVillageId());
                        dto.setKhewatId(mutation.getKhewatId());
                        dto.setKhataId(mutation.getKhataId());
                        dto.setKhasraId(mutation.getKhasraId());
                }

                if (khasraDetail != null) {
                        dto.setStatus(khasraDetail.getModificationStatus());
                        dto.setOwnershipType(khasraDetail.getOwnershipType());
                        dto.setAcquisitionType(khasraDetail.getAcquisitionType());
                } else {
                        dto.setStatus("SUBMITTED");
                }

                // map soil details
                List<SoilDto> soilDtos = soilList.stream().map(soil -> {
                        SoilDto soilDto = new SoilDto();
                        soilDto.setSoil_id(
                                        String.valueOf(soil.getSoilTypeId()));
                        soilDto.setArea_kanal(
                                        soil.getAreaKanal() != null
                                                        ? soil.getAreaKanal().intValue()
                                                        : 0);

                        soilDto.setArea_marla(
                                        soil.getAreaMarla());

                        soilDto.setMarabbaFoot(
                                        soil.getMarabbaFoot() != null
                                                        ? soil.getMarabbaFoot().intValue()
                                                        : 0);
                        return soilDto;
                }).toList();

                dto.setSoilDetails(soilDtos);

                // map mutation details
                List<MutationDto> mutationDtos = mutationList.stream().map(mutation -> {
                        MutationDto mutationDto = new MutationDto();
                        mutationDto.setMut_type(
                                        String.valueOf(mutation.getMutationTypeId()));
                        mutationDto.setMut_no(
                                        mutation.getMutationNo());
                        return mutationDto;
                }).toList();

                dto.setMutationDetails(mutationDtos);
                return List.of(dto);
        }

        public List<Map<String, Object>> getAgristackData(Long villageId, String khewatId, String khataId,
                        String khasraId) {
                System.out.println("Fetching agristack data for villageId: " + villageId + ", khewatId: " + khewatId
                                + ", khataId: " + khataId + ", khasraId: " + khasraId);
                // System.out.println("Fetching agristack data for villageId: " +
                // soilTypeRepository.getAgristackData( villageId, khewatId, khataId,
                // khasraId));
                return soilTypeRepository.getAgristackData(villageId, khewatId, khataId, khasraId);
        }

        public Map<String, Object> getKhasraSoilMutationDetails(String khasraId) {
                List<Map<String, Object>> soil = jmSoilDetailRepository.getSoilDataByKhasraId(khasraId);
                List<Map<String, Object>> mutation = jmMutationDetailRepository.getDataByKhasraId(khasraId);
                Map<String, Object> response = new HashMap<>();
                response.put("soilDetails", soil);
                response.put("mutationDetails", mutation);

                return response;
        }

        public List<SoilMutationFlatRowDto> getLandTypesFlat(
                        Long villageId,
                        String khewatId,
                        String khataId,
                        String khasraId,
                        String currentUser) {
                List<Map<String, Object>> rows = soilTypeRepository.getSoilMutationCrossJoin(
                                villageId, khewatId, khataId, khasraId, currentUser);

                return rows.stream().map(row -> {
                        SoilMutationFlatRowDto dto = new SoilMutationFlatRowDto();
                        dto.setKhewatNo(row.get("khewat_no") != null ? row.get("khewat_no").toString() : "-");
                        dto.setKhataNo(row.get("khata_no") != null ? row.get("khata_no").toString() : "-");
                        dto.setKhasraNo(row.get("khasra_no") != null ? row.get("khasra_no").toString() : "-");
                        dto.setSoilName(row.get("soil_name_e") != null ? row.get("soil_name_e").toString() : "-");
                        dto.setAreaKanal(row.get("area_kanal") != null
                                        ? ((Number) row.get("area_kanal")).intValue()
                                        : 0);
                        dto.setAreaMarla(row.get("area_marla") != null
                                        ? ((Number) row.get("area_marla")).doubleValue()
                                        : 0.0);
                        dto.setMarabbaFoot(row.get("marabba_foot") != null
                                        ? ((Number) row.get("marabba_foot")).intValue()
                                        : 0);
                        dto.setMutationType(row.get("mut_type_e") != null ? row.get("mut_type_e").toString() : "-");
                        dto.setMutationNo(row.get("mutation_no") != null ? row.get("mutation_no").toString() : "-");
                        return dto;
                }).collect(java.util.stream.Collectors.toList());
        }
}