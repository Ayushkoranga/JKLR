package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.LandTypeDto;
import org.bisag.JKRevenue.models.LandType;
import org.bisag.JKRevenue.repository.LandTypeRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LandTypeService {

    private final LandTypeRepository landTypeRepository;

    public void saveLandTypes(KhewatModificationSaveRequest request) {
        List<LandTypeDto> landDtos = request.getLandTypes();

        if (landDtos == null || landDtos.isEmpty()) {
            return;
        }

        List<LandType> list = landDtos.stream()
            .flatMap(dto -> dto.getLandTypes().stream().map(type -> {

                LandType land = new LandType();

                land.setDistrictId(dto.getDistrictId());
                land.setTehsilId(dto.getTehsilId());
                land.setVillageId(dto.getVillageId());
                land.setKhewatId(dto.getKhewatId());

                land.setKhataId(dto.getKhataId());
                land.setKhasraId(dto.getKhasraId());

                land.setLandTypes(type);

                return land;

            }))
            .toList();

        landTypeRepository.saveAll(list);
    }


    
}