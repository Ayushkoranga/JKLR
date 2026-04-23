package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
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

            c.setName(dto.getName());
            c.setRelation(dto.getRelation());
            c.setOtherRelation(dto.getOtherRelation());
            c.setParentage(dto.getParentage());
            c.setAddress(dto.getAddress());

            c.setShare(dto.getShare());
            return c;

        }).toList();

        cultivatorDetailRepository.saveAll(list);

        return "Cultivators saved successfully";
    }
    
}
