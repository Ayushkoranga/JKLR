package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.List;

import org.bisag.JKRevenue.DTO.CultivatorDetailDto;
import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.models.CultivatorDetail;
import org.bisag.JKRevenue.repository.CultivatorDetailRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CultivatorService {

    private final CultivatorDetailRepository cultivatorDetailRepository;

    // public String saveCultivators(KhewatModificationSaveRequest request) {

    //     List<CultivatorDetailDto> data = request.getCultivators();

    //     if (data == null || data.isEmpty()) {
    //         return "No cultivator data provided";
    //     }

    //     List<CultivatorDetail> list = data.stream().map(dto -> {

    //         CultivatorDetail c = new CultivatorDetail();

    //         c.setKhewatId(dto.getKhewatId());
    //         c.setDistrictId(dto.getDistrictId());
    //         c.setTehsilId(dto.getTehsilId());
    //         c.setVillageId(dto.getVillageId());
    //         c.setKhataId(dto.getKhataId());

    //         c.setName(dto.getName());
    //         c.setRelation(dto.getRelation());
    //         c.setOtherRelation(dto.getOtherRelation());
    //         c.setParentage(dto.getParentage());
    //         c.setAddress(dto.getAddress());
    //         c.setShare(dto.getShare());
    //         c.setCasteId(dto.getCasteId());

    //         return c;

    //     }).toList();

    //     cultivatorDetailRepository.saveAll(list);

    //     return "Cultivators saved successfully";
    // }

    @Transactional
    public String saveCultivators(KhewatModificationSaveRequest request) {
        List<CultivatorDetailDto> data = request.getCultivators();
        if (data == null) data = List.of();

        String khewatId = data.isEmpty() ? null : data.get(0).getKhewatId();
        String khataId  = data.isEmpty() ? null : data.get(0).getKhataId();
        Long villageId  = data.isEmpty() ? null : data.get(0).getVillageId();

        List<Long> incomingIds = data.stream()
            .filter(dto -> dto.getId() != null)
            .map(CultivatorDetailDto::getId)
            .toList();

        if (khewatId != null && villageId != null && khataId != null) {
            List<CultivatorDetail> existing = cultivatorDetailRepository
                .findByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);

            List<Long> toDelete = existing.stream()
                .map(CultivatorDetail::getId)
                .filter(id -> !incomingIds.contains(id))
                .toList();

            if (!toDelete.isEmpty()) {
                cultivatorDetailRepository.deleteAllById(toDelete);
            }
        }

        for (CultivatorDetailDto dto : data) {
            CultivatorDetail c = dto.getId() != null
                ? cultivatorDetailRepository.findById(dto.getId()).orElse(new CultivatorDetail())
                : new CultivatorDetail();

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
            c.setCasteId(dto.getCasteId());
            c.setAreaKanal(dto.getAreaKanal() != null ? BigDecimal.valueOf(dto.getAreaKanal()) : BigDecimal.ZERO);
            c.setAreaMarla(dto.getAreaMarla() != null ? BigDecimal.valueOf(dto.getAreaMarla()) : BigDecimal.ZERO);
            c.setMarabbaFoot(dto.getMarabbaFoot() != null ? BigDecimal.valueOf(dto.getMarabbaFoot()) : BigDecimal.ZERO);
            c.setLandType(dto.getLandType());
            c.setLandSubType(dto.getLandSubType());

            cultivatorDetailRepository.save(c);
        }

        return "Cultivators saved successfully";
    }


    // public List<CultivatorDetailDto> getCultivators(Long villageId, String khewatId, String khataId) {

    //     List<CultivatorDetail> list =
    //         cultivatorDetailRepository.findByVillageIdAndKhewatIdAndKhataId(
    //             villageId, khewatId, khataId
    //         );

    //     return list.stream().map(c -> {
    //         CultivatorDetailDto dto = new CultivatorDetailDto();

    //         dto.setId(c.getId());
    //         dto.setVillageId(c.getVillageId());
    //         dto.setDistrictId(c.getDistrictId());
    //         dto.setTehsilId(c.getTehsilId());
    //         dto.setKhewatId(c.getKhewatId());
    //         dto.setKhataId(c.getKhataId());

    //         dto.setName(c.getName());
    //         dto.setRelation(c.getRelation());
    //         dto.setOtherRelation(c.getOtherRelation());
    //         dto.setParentage(c.getParentage());
    //         dto.setAddress(c.getAddress());
    //         dto.setShare(c.getShare());
    //         dto.setCasteId(c.getCasteId());

    //         return dto;
    //     }).toList();
    // }

    public List<CultivatorDetailDto> getCultivators(Long villageId, String khewatId, String khataId) {

        List<CultivatorDetail> list = cultivatorDetailRepository.findByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);

        return list.stream().map(c -> {
            CultivatorDetailDto dto = new CultivatorDetailDto();

            dto.setId(c.getId());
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
            dto.setCasteId(c.getCasteId());

            dto.setAreaKanal(
                c.getAreaKanal() != null ? c.getAreaKanal().doubleValue() : 0
            );

            dto.setAreaMarla(
                c.getAreaMarla() != null ? c.getAreaMarla().doubleValue() : 0
            );

            dto.setMarabbaFoot(
                c.getMarabbaFoot() != null ? c.getMarabbaFoot().doubleValue() : 0
            );

            dto.setLandType(c.getLandType());
            dto.setLandSubType(c.getLandSubType());

            return dto;
        }).toList();
    }
    
}
