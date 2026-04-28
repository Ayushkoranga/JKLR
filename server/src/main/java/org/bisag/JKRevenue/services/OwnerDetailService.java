package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.List;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.OwnerDetailsDto;
import org.bisag.JKRevenue.models.OwnerDetail;
import org.bisag.JKRevenue.repository.OwnerDetailRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OwnerDetailService {

    private final OwnerDetailRepository ownerDetailRepository;

    // public String saveOwners(KhewatModificationSaveRequest request) {

    //     List<OwnerDetailsDto> ownerData = request.getOwners();

    //     if (ownerData == null || ownerData.isEmpty()) {
    //         return "No owners data provided";
    //     }

    //     List<OwnerDetail> owners = ownerData.stream().map(dto -> {
    //         OwnerDetail o = new OwnerDetail();

    //         o.setKhewatId(dto.getKhewatId());
    //         o.setDistrictId(dto.getDistrictId());
    //         o.setTehsilId(dto.getTehsilId());
    //         o.setVillageId(dto.getVillageId());

    //         o.setOwnerName(dto.getOwnerName());
    //         o.setRelation(dto.getRelation());
    //         o.setOtherRelation(dto.getOtherRelation());
    //         o.setParentage(dto.getParentage());
    //         o.setCasteId(dto.getCasteId());
    //         o.setAddress(dto.getAddress());

    //         o.setAreaKanal(dto.getAreaKanal() != null ? BigDecimal.valueOf(dto.getAreaKanal()) : BigDecimal.ZERO);
    //         o.setAreaMarla(dto.getAreaMarla() != null ? BigDecimal.valueOf(dto.getAreaMarla()) : BigDecimal.ZERO);
    //         o.setMarabbaFoot(dto.getMarabbaFoot() != null ? BigDecimal.valueOf(dto.getMarabbaFoot()) : BigDecimal.ZERO);

    //         return o;
    //     }).toList();

    //     ownerDetailRepository.saveAll(owners);

    //     return "Owners saved successfully";
    // }

    @Transactional
    public String saveOwners(KhewatModificationSaveRequest request) {
        List<OwnerDetailsDto> ownerData = request.getOwners();
        if (ownerData == null) ownerData = List.of();

        // Get first owner to extract khewat/village keys
        String khewatId = ownerData.isEmpty() ? null : ownerData.get(0).getKhewatId();
        Long villageId  = ownerData.isEmpty() ? null : ownerData.get(0).getVillageId();

        // IDs coming from frontend (existing records)
        List<Long> incomingIds = ownerData.stream()
            .filter(dto -> dto.getId() != null)
            .map(OwnerDetailsDto::getId)
            .toList();

        // Delete records not present in incoming list
        if (khewatId != null && villageId != null) {
            List<OwnerDetail> existing = ownerDetailRepository
                .findByVillageIdAndKhewatId(villageId, khewatId);

            List<Long> toDelete = existing.stream()
                .map(OwnerDetail::getId)
                .filter(id -> !incomingIds.contains(id))
                .toList();

            if (!toDelete.isEmpty()) {
                ownerDetailRepository.deleteAllById(toDelete);
            }
        }

        // Upsert each record
        for (OwnerDetailsDto dto : ownerData) {
            OwnerDetail o = dto.getId() != null
                ? ownerDetailRepository.findById(dto.getId()).orElse(new OwnerDetail())
                : new OwnerDetail();

            o.setKhewatId(dto.getKhewatId());
            o.setDistrictId(dto.getDistrictId());
            o.setTehsilId(dto.getTehsilId());
            o.setVillageId(dto.getVillageId());
            o.setOwnerName(dto.getOwnerName());
            o.setRelation(dto.getRelation());
            o.setOtherRelation(dto.getOtherRelation());
            o.setParentage(dto.getParentage());
            o.setCasteId(dto.getCasteId());
            o.setAddress(dto.getAddress());
            o.setAreaKanal(dto.getAreaKanal() != null ? BigDecimal.valueOf(dto.getAreaKanal()) : BigDecimal.ZERO);
            o.setAreaMarla(dto.getAreaMarla() != null ? BigDecimal.valueOf(dto.getAreaMarla()) : BigDecimal.ZERO);
            o.setMarabbaFoot(dto.getMarabbaFoot() != null ? BigDecimal.valueOf(dto.getMarabbaFoot()) : BigDecimal.ZERO);
            o.setLandType(dto.getLandType());
            o.setLandSubType(dto.getLandSubType());

            ownerDetailRepository.save(o);
        }

        return "Owners saved successfully";
    }

    public List<OwnerDetailsDto> getOwners(Long villageId, String khewatId) {

        List<OwnerDetail> list = ownerDetailRepository
                .findByVillageIdAndKhewatId(villageId, khewatId);

        return list.stream().map(o -> {
            OwnerDetailsDto dto = new OwnerDetailsDto();
            dto.setId(o.getId());

            dto.setKhewatId(o.getKhewatId());
            dto.setDistrictId(o.getDistrictId());
            dto.setTehsilId(o.getTehsilId());
            dto.setVillageId(o.getVillageId());

            dto.setOwnerName(o.getOwnerName());
            dto.setRelation(o.getRelation());
            dto.setOtherRelation(o.getOtherRelation());
            dto.setParentage(o.getParentage());
            dto.setCasteId(o.getCasteId());
            dto.setAddress(o.getAddress());

            dto.setAreaKanal(o.getAreaKanal() != null ? o.getAreaKanal().intValue() : 0);
            dto.setAreaMarla(o.getAreaMarla() != null ? o.getAreaMarla().intValue() : 0);
            dto.setMarabbaFoot(o.getMarabbaFoot() != null ? o.getMarabbaFoot().intValue() : 0);

            dto.setLandType(o.getLandType());
            dto.setLandSubType(o.getLandSubType());

            return dto;
        }).toList();
    }


}
