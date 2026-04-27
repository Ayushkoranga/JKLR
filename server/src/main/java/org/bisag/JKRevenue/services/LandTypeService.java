package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.LandTypeDto;
import org.bisag.JKRevenue.models.LandType;
import org.bisag.JKRevenue.repository.LandTypeRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LandTypeService {

    private final LandTypeRepository landTypeRepository;

    // public void saveLandTypes(KhewatModificationSaveRequest request) {
    //     List<LandTypeDto> landDtos = request.getLandTypes();

    //     if (landDtos == null || landDtos.isEmpty()) {
    //         return;
    //     }

    //     List<LandType> list = landDtos.stream()
    //         .flatMap(dto -> dto.getLandTypes().stream().map(type -> {

    //             LandType land = new LandType();

    //             land.setDistrictId(dto.getDistrictId());
    //             land.setTehsilId(dto.getTehsilId());
    //             land.setVillageId(dto.getVillageId());
    //             land.setKhewatId(dto.getKhewatId());

    //             land.setKhataId(dto.getKhataId());
    //             land.setKhasraId(dto.getKhasraId());

    //             land.setLandTypes(type);
    //             land.setLandSubType(dto.getLandSubType());

    //             return land;

    //         }))
    //         .toList();

    //     landTypeRepository.saveAll(list);
    // }

    @Transactional
    public void saveLandTypes(KhewatModificationSaveRequest request) {
        List<LandTypeDto> landDtos = request.getLandTypes();
        if (landDtos == null || landDtos.isEmpty()) return;

        LandTypeDto dto = landDtos.get(0);

        // Delete all existing for this khasra, then re-insert
        landTypeRepository.deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
            dto.getVillageId(), dto.getKhewatId(), dto.getKhataId(), dto.getKhasraId()
        );

        if (dto.getLandTypes() == null || dto.getLandTypes().isEmpty()) return;

        List<LandType> list = dto.getLandTypes().stream().map(type -> {
            LandType land = new LandType();
            land.setDistrictId(dto.getDistrictId());
            land.setTehsilId(dto.getTehsilId());
            land.setVillageId(dto.getVillageId());
            land.setKhewatId(dto.getKhewatId());
            land.setKhataId(dto.getKhataId());
            land.setKhasraId(dto.getKhasraId());
            land.setLandTypes(type);
            land.setLandSubType(dto.getLandSubType());
            return land;
        }).toList();

        landTypeRepository.saveAll(list);
    }

    public List<LandTypeDto> getLandTypes(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    ) {

        List<LandType> list = landTypeRepository
            .findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
                villageId, khewatId, khataId, khasraId
            );

        // group into single DTO
        if (list.isEmpty()) return List.of();

        LandTypeDto dto = new LandTypeDto();

        LandType first = list.get(0);

        dto.setDistrictId(first.getDistrictId());
        dto.setTehsilId(first.getTehsilId());
        dto.setVillageId(first.getVillageId());
        dto.setKhewatId(first.getKhewatId());
        dto.setKhataId(first.getKhataId());
        dto.setKhasraId(first.getKhasraId());

        dto.setLandTypes(
            list.stream().map(LandType::getLandTypes).toList()
        );

        dto.setLandSubType(first.getLandSubType());

        return List.of(dto);
    }


    
}