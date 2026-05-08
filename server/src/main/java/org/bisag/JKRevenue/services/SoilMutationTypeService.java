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
    public void saveSoilAndMutationTypes(KhewatModificationSaveRequest request) {

        List<SoilMutationTypeDto> list = request.getLandTypes();
        if (list == null || list.isEmpty()) {
            return;
        }
        SoilMutationTypeDto dto = list.get(0);
        JmKhasraDetail khasraDetail =
        jmKhasraDetailRepository.findByKhasraId(
                dto.getKhasraId()
        );

        if (khasraDetail != null) {

            khasraDetail.setOwnershipType(
                    dto.getOwnershipType()
            );

            khasraDetail.setAcquisitionType(
                    dto.getAcquisitionType()
            );
            jmKhasraDetailRepository.save(khasraDetail);
        }

        // delete old soil records
        soilTypeRepository.deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                dto.getVillageId(),
                dto.getKhewatId(),
                dto.getKhataId(),
                dto.getKhasraId()
        );

        // delete old mutation records
        mutationTypeRepository.deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                dto.getVillageId(),
                dto.getKhewatId(),
                dto.getKhataId(),
                dto.getKhasraId()
        );

        // save soil rows
        if (dto.getSoilDetails() != null) {

            for (SoilDto soilDto : dto.getSoilDetails()) {
                SoilType soil = new SoilType();
                soil.setDistrictId(dto.getDistrictId());
                soil.setTehsilId(dto.getTehsilId());
                soil.setVillageId(dto.getVillageId());
                soil.setKhewatId(dto.getKhewatId());
                soil.setKhataId(dto.getKhataId());
                soil.setKhasraId(dto.getKhasraId());
                soil.setSoilTypeId(
                    soilDto.getSoil_id()
                );
                soil.setAreaKanal(
                        soilDto.getArea_kanal() != null
                                ? soilDto.getArea_kanal().doubleValue()
                                : 0
                );

                soil.setAreaMarla(
                        soilDto.getArea_marla() != null
                                ? soilDto.getArea_marla().doubleValue()
                                : 0
                );

                soil.setMarabbaFoot(
                        soilDto.getMarabbaFoot() != null
                                ? soilDto.getMarabbaFoot().doubleValue()
                                : 0
                );

                soilTypeRepository.save(soil);
            }
        }

        // save mutation rows
        if (dto.getMutationDetails() != null) {

            for (MutationDto mutationDto : dto.getMutationDetails()) {
                MutationType mutation = new MutationType();
                mutation.setDistrictId(dto.getDistrictId());
                mutation.setTehsilId(dto.getTehsilId());
                mutation.setVillageId(dto.getVillageId());
                mutation.setKhewatId(dto.getKhewatId());
                mutation.setKhataId(dto.getKhataId());
                mutation.setKhasraId(dto.getKhasraId());
                mutation.setMutationTypeId(
                    mutationDto.getMut_type()
                );
                mutation.setMutationNo(
                        mutationDto.getMut_no()
                );

                mutationTypeRepository.save(mutation);
            }
        }
    }

    public List<SoilMutationTypeDto> getLandTypes(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    ) {

        List<SoilType> soilList =
                soilTypeRepository.findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                        villageId,
                        khewatId,
                        khataId,
                        khasraId
                );

        List<MutationType> mutationList =
                mutationTypeRepository.findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                        villageId,
                        khewatId,
                        khataId,
                        khasraId
                );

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

        // map soil details
        List<SoilDto> soilDtos = soilList.stream().map(soil -> {
            SoilDto soilDto = new SoilDto();
            soilDto.setSoil_id(
                    String.valueOf(soil.getSoilTypeId())
            );
            soilDto.setArea_kanal(
                    soil.getAreaKanal() != null
                            ? soil.getAreaKanal().intValue()
                            : 0
            );

            soilDto.setArea_marla(
                    soil.getAreaMarla()
            );

            soilDto.setMarabbaFoot(
                    soil.getMarabbaFoot() != null
                            ? soil.getMarabbaFoot().intValue()
                            : 0
            );
            return soilDto;
        }).toList();

        dto.setSoilDetails(soilDtos);

        // map mutation details
        List<MutationDto> mutationDtos = mutationList.stream().map(mutation -> {
            MutationDto mutationDto = new MutationDto();
            mutationDto.setMut_type(
                    String.valueOf(mutation.getMutationTypeId())
            );
            mutationDto.setMut_no(
                    mutation.getMutationNo()
            );
            return mutationDto;
        }).toList();

        dto.setMutationDetails(mutationDtos);
        JmKhasraDetail khasraDetail =
        jmKhasraDetailRepository.findByKhasraId(
                khasraId
        );
        if (khasraDetail != null) {
            dto.setOwnershipType(
                    khasraDetail.getOwnershipType()
            );
            dto.setAcquisitionType(
                    khasraDetail.getAcquisitionType()
            );
        }
        return List.of(dto);
    }

    public List<Map<String, Object>> getAgristackData(Long villageId, String khewatId, String khataId, String khasraId ) {
        System.out.println("Fetching agristack data for villageId: " + villageId + ", khewatId: " + khewatId + ", khataId: " + khataId + ", khasraId: " + khasraId);
       // System.out.println("Fetching agristack data for villageId: " + soilTypeRepository.getAgristackData( villageId, khewatId, khataId, khasraId));    
        return soilTypeRepository.getAgristackData( villageId, khewatId, khataId, khasraId);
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
                String khasraId
        ) {
        List<Map<String, Object>> rows = soilTypeRepository.getSoilMutationCrossJoin(
                villageId, khewatId, khataId, khasraId
        );

        return rows.stream().map(row -> {
                SoilMutationFlatRowDto dto = new SoilMutationFlatRowDto();
                dto.setKhewatNo(row.get("khewat_no") != null ? row.get("khewat_no").toString() : "-");
                dto.setKhataNo(row.get("khata_no") != null ? row.get("khata_no").toString() : "-");
                dto.setKhasraNo(row.get("khasra_no") != null ? row.get("khasra_no").toString() : "-");
                dto.setSoilName(row.get("soil_name_e") != null ? row.get("soil_name_e").toString() : "-");
                dto.setAreaKanal(row.get("area_kanal") != null
                        ? ((Number) row.get("area_kanal")).intValue() : 0);
                dto.setAreaMarla(row.get("area_marla") != null
                        ? ((Number) row.get("area_marla")).doubleValue() : 0.0);
                dto.setMarabbaFoot(row.get("marabba_foot") != null
                        ? ((Number) row.get("marabba_foot")).intValue() : 0);
                dto.setMutationType(row.get("mut_type_e") != null ? row.get("mut_type_e").toString() : "-");
                dto.setMutationNo(row.get("mutation_no") != null ? row.get("mutation_no").toString() : "-");
                return dto;
        }).collect(java.util.stream.Collectors.toList());
        }
}