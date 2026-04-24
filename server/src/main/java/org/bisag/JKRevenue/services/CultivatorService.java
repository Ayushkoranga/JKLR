package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.DTO.CultivatorDetailDto;
import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.models.CultivatorDetail;
import org.bisag.JKRevenue.repository.CultivatorDetailRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CultivatorService {

    private final CultivatorDetailRepository cultivatorDetailRepository;

    public String saveCultivators(KhewatModificationSaveRequest request) {

        List<CultivatorDetailDto> data = request.getCultivators();

        if (data == null || data.isEmpty()) {
            return "No cultivator data provided";
        }

        List<CultivatorDetail> list = data.stream().map(dto -> {

            CultivatorDetail c = new CultivatorDetail();

            c.setKhewatId(dto.getKhewatId());
            c.setDistrictId(dto.getDistrictId());
            c.setTehsilId(dto.getTehsilId());
            c.setVillageId(dto.getVillageId());
            c.setKhataId(dto.getKhataId());

            c.setName(dto.getName());
            c.setRelation(dto.getRelation());
            c.setOtherRelation(dto.getOtherRelation());
            c.setParentage(dto.getParentage());
            c.setAddress(dto.getAddress());
            c.setShare(dto.getShare());
            c.setCasteName(dto.getCasteName());

            return c;

        }).toList();

        cultivatorDetailRepository.saveAll(list);

        return "Cultivators saved successfully";
    }


    public List<CultivatorDetailDto> getCultivators(Long villageId, String khewatId, String khataId) {

        List<CultivatorDetail> list =
            cultivatorDetailRepository.findByVillageIdAndKhewatIdAndKhataId(
                villageId, khewatId, khataId
            );

        return list.stream().map(c -> {
            CultivatorDetailDto dto = new CultivatorDetailDto();

            dto.setVillageId(c.getVillageId());
            dto.setDistrictId(c.getDistrictId());
            dto.setTehsilId(c.getTehsilId());
            dto.setKhewatId(c.getKhewatId());
            dto.setKhataId(c.getKhataId());

            dto.setName(c.getName());
            dto.setRelation(c.getRelation());
            dto.setOtherRelation(c.getOtherRelation());
            dto.setParentage(c.getParentage());
            dto.setAddress(c.getAddress());
            dto.setShare(c.getShare());
            dto.setCasteName(c.getCasteName());

            return dto;
        }).toList();
    }
    
}
