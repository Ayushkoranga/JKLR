package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.List;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.OwnerDetailsDto;
import org.bisag.JKRevenue.models.OwnerDetail;
import org.bisag.JKRevenue.repository.OwnerDetailRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OwnerDetailService {

    private final OwnerDetailRepository ownerDetailRepository;

    public String saveOwners(KhewatModificationSaveRequest request) {

        List<OwnerDetailsDto> ownerData = request.getOwners();

        if (ownerData == null || ownerData.isEmpty()) {
            return "No owners data provided";
        }

        List<OwnerDetail> owners = ownerData.stream().map(dto -> {
            OwnerDetail o = new OwnerDetail();

            o.setKhewatId(dto.getKhewatId());
            o.setDistrictId(dto.getDistrictId());
            o.setTehsilId(dto.getTehsilId());
            o.setVillageId(dto.getVillageId());

            o.setOwnerName(dto.getOwnerName());
            o.setRelation(dto.getRelation());
            o.setOtherRelation(dto.getOtherRelation());
            o.setParentage(dto.getParentage());
            o.setCasteName(dto.getCasteName());
            o.setAddress(dto.getAddress());

            o.setAreaKanal(dto.getAreaKanal() != null ? BigDecimal.valueOf(dto.getAreaKanal()) : BigDecimal.ZERO);
            o.setAreaMarla(dto.getAreaMarla() != null ? BigDecimal.valueOf(dto.getAreaMarla()) : BigDecimal.ZERO);
            o.setMarabbaFoot(dto.getMarabbaFoot() != null ? BigDecimal.valueOf(dto.getMarabbaFoot()) : BigDecimal.ZERO);

            return o;

        }).toList();

        ownerDetailRepository.saveAll(owners);

        return "Owners saved successfully";
    }

    public List<OwnerDetailsDto> getOwners(Long villageId, String khewatId) {

        List<OwnerDetail> list = ownerDetailRepository
                .findByVillageIdAndKhewatId(villageId, khewatId);

        return list.stream().map(o -> {
            OwnerDetailsDto dto = new OwnerDetailsDto();

            dto.setKhewatId(o.getKhewatId());
            dto.setDistrictId(o.getDistrictId());
            dto.setTehsilId(o.getTehsilId());
            dto.setVillageId(o.getVillageId());

            dto.setOwnerName(o.getOwnerName());
            dto.setRelation(o.getRelation());
            dto.setOtherRelation(o.getOtherRelation());
            dto.setParentage(o.getParentage());
            dto.setCasteName(o.getCasteName());
            dto.setAddress(o.getAddress());

            dto.setAreaKanal(o.getAreaKanal() != null ? o.getAreaKanal().intValue() : 0);
            dto.setAreaMarla(o.getAreaMarla() != null ? o.getAreaMarla().intValue() : 0);
            dto.setMarabbaFoot(o.getMarabbaFoot() != null ? o.getMarabbaFoot().intValue() : 0);

            return dto;
        }).toList();
    }


}
