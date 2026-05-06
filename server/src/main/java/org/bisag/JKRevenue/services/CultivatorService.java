// package org.bisag.JKRevenue.services;

// import java.math.BigDecimal;
// import java.util.List;

// import org.bisag.JKRevenue.DTO.CultivatorDetailsDto;
// import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
// import org.bisag.JKRevenue.models.CultivatorDetail;
// import org.bisag.JKRevenue.models.CultivatorMapping;
// import org.bisag.JKRevenue.models.CultivatorMaster;
// import org.bisag.JKRevenue.models.LandParcelDetail;
// import org.bisag.JKRevenue.repository.CultivatorMappingRepository;
// import org.bisag.JKRevenue.repository.CultivatorMasterRepository;
// import org.bisag.JKRevenue.repository.LandParcelRepository;
// import org.springframework.stereotype.Service;

// import jakarta.transaction.Transactional;
// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class CultivatorService {

//     private final CultivatorMasterRepository cultivatorMasterRepository;
//     private final CultivatorMappingRepository cultivatorMappingRepository;
//     private final LandParcelRepository landParcelRepository;

//     // @Transactional
//     // public String saveCultivators(KhewatModificationSaveRequest request) {
//     //     List<CultivatorDetailDto> data = request.getCultivators();
//     //     if (data == null) data = List.of();

//     //     String khewatId = data.isEmpty() ? null : data.get(0).getKhewatId();
//     //     String khataId  = data.isEmpty() ? null : data.get(0).getKhataId();
//     //     Long villageId  = data.isEmpty() ? null : data.get(0).getVillageId();

//     //     List<Long> incomingIds = data.stream()
//     //         .filter(dto -> dto.getId() != null)
//     //         .map(CultivatorDetailDto::getId)
//     //         .toList();

//     //     if (khewatId != null && villageId != null && khataId != null) {
//     //         List<CultivatorDetail> existing = cultivatorDetailRepository
//     //             .findByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);

//     //         List<Long> toDelete = existing.stream()
//     //             .map(CultivatorDetail::getId)
//     //             .filter(id -> !incomingIds.contains(id))
//     //             .toList();

//     //         if (!toDelete.isEmpty()) {
//     //             cultivatorDetailRepository.deleteAllById(toDelete);
//     //         }
//     //     }

//     //     for (CultivatorDetailDto dto : data) {
//     //         CultivatorDetail c = dto.getId() != null
//     //             ? cultivatorDetailRepository.findById(dto.getId()).orElse(new CultivatorDetail())
//     //             : new CultivatorDetail();

//     //         c.setKhewatId(dto.getKhewatId());
//     //         c.setDistrictId(dto.getDistrictId());
//     //         c.setTehsilId(dto.getTehsilId());
//     //         c.setVillageId(dto.getVillageId());
//     //         c.setKhataId(dto.getKhataId());
//     //         c.setName(dto.getName());
//     //         c.setRelation(dto.getRelation());
//     //         c.setOtherRelation(dto.getOtherRelation());
//     //         c.setParentage(dto.getParentage());
//     //         c.setAddress(dto.getAddress());
//     //         c.setShare(dto.getShare());
//     //         c.setCasteId(dto.getCasteId());
//     //         c.setAreaKanal(dto.getAreaKanal() != null ? BigDecimal.valueOf(dto.getAreaKanal()) : BigDecimal.ZERO);
//     //         c.setAreaMarla(dto.getAreaMarla() != null ? BigDecimal.valueOf(dto.getAreaMarla()) : BigDecimal.ZERO);
//     //         c.setMarabbaFoot(dto.getMarabbaFoot() != null ? BigDecimal.valueOf(dto.getMarabbaFoot()) : BigDecimal.ZERO);
//     //         c.setLandType(dto.getLandType());
//     //         c.setLandSubType(dto.getLandSubType());

//     //         cultivatorDetailRepository.save(c);
//     //     }
//     //     return "Cultivators saved successfully";
//     // }

//     @Transactional
//     public String saveCultivators(KhewatModificationSaveRequest request) {

//         List<CultivatorDetailsDto> data = request.getCultivators();
//         if (data == null) data = List.of();

//         for (CultivatorDetailsDto dto : data) {

//             // ✅ STEP 1: Find or Create CultivatorMaster
//             CultivatorMaster cultivator = cultivatorMasterRepository
//                 .findByCultivatorNameAndParentageAndCasteId(
//                     dto.getName(),
//                     dto.getParentage(),
//                     dto.getCasteId()
//                 )
//                 .orElseGet(() -> {
//                     CultivatorMaster c = new CultivatorMaster();
//                     c.setCultivatorName(dto.getName());
//                     c.setRelation(dto.getRelation());
//                     c.setOtherRelation(dto.getOtherRelation());
//                     c.setParentage(dto.getParentage());
//                     c.setCasteId(dto.getCasteId());
//                     c.setAddress(dto.getAddress());
//                     return cultivatorMasterRepository.save(c);
//                 });

//             // ✅ STEP 2: Mapping (NO DUPLICATE)
//             CultivatorMapping mapping = cultivatorMappingRepository
//                 .findByCultivatorIdAndVillageIdAndKhewatIdAndKhataId(
//                     cultivator.getId(),
//                     dto.getVillageId(),
//                     dto.getKhewatId(),
//                     dto.getKhataId()
//                 )
//                 .orElseGet(() -> {
//                     CultivatorMapping m = new CultivatorMapping();
//                     m.setCultivatorId(cultivator.getId());
//                     m.setDistrictId(dto.getDistrictId());
//                     m.setTehsilId(dto.getTehsilId());
//                     m.setVillageId(dto.getVillageId());
//                     m.setKhewatId(dto.getKhewatId());
//                     m.setKhataId(dto.getKhataId());
//                     return cultivatorMappingRepository.save(m);
//                 });

//             // ✅ STEP 3: Delete old land
//             landParcelRepository.deleteByCultivatorMappingId(mapping.getId());

//             // ✅ STEP 4: Save new land
//             LandParcelDetail land = new LandParcelDetail();

//             land.setCultivatorMappingId(mapping.getId());

//             land.setAreaKanal(dto.getAreaKanal() != null
//                     ? BigDecimal.valueOf(dto.getAreaKanal())
//                     : BigDecimal.ZERO);

//             land.setAreaMarla(dto.getAreaMarla() != null
//                     ? BigDecimal.valueOf(dto.getAreaMarla())
//                     : BigDecimal.ZERO);

//             land.setMarabbaFoot(dto.getMarabbaFoot() != null
//                     ? BigDecimal.valueOf(dto.getMarabbaFoot())
//                     : BigDecimal.ZERO);

//             land.setShare(dto.getShare()); // ⚠️ ONLY cultivator has share

//             land.setLandType(dto.getLandType());
//             land.setLandSubType(dto.getLandSubType());

//             landParcelRepository.save(land);
//         }

//         return "Cultivators saved successfully";
//     }


//     // public List<CultivatorDetailDto> getCultivators(Long villageId, String khewatId, String khataId) {

//     //     List<CultivatorDetail> list = cultivatorDetailRepository.findByVillageIdAndKhewatIdAndKhataId(villageId, khewatId, khataId);

//     //     return list.stream().map(c -> {
//     //         CultivatorDetailDto dto = new CultivatorDetailDto();

//     //         dto.setId(c.getId());
//     //         dto.setVillageId(c.getVillageId());
//     //         dto.setDistrictId(c.getDistrictId());
//     //         dto.setTehsilId(c.getTehsilId());
//     //         dto.setKhewatId(c.getKhewatId());
//     //         dto.setKhataId(c.getKhataId());

//     //         dto.setName(c.getName());
//     //         dto.setRelation(c.getRelation());
//     //         dto.setOtherRelation(c.getOtherRelation());
//     //         dto.setParentage(c.getParentage());
//     //         dto.setAddress(c.getAddress());
//     //         dto.setShare(c.getShare());
//     //         dto.setCasteId(c.getCasteId());

//     //         dto.setAreaKanal(c.getAreaKanal() != null ? c.getAreaKanal().doubleValue() : 0);
//     //         dto.setAreaMarla(c.getAreaMarla() != null ? c.getAreaMarla().doubleValue() : 0);
//     //         dto.setMarabbaFoot(c.getMarabbaFoot() != null ? c.getMarabbaFoot().doubleValue() : 0);
//     //         dto.setLandType(c.getLandType());
//     //         dto.setLandSubType(c.getLandSubType());

//     //         return dto;
//     //     }).toList();
//     // }
    

//     // public List<CultivatorDetailDto> getCultivators(Long villageId, String khewatId, String khataId) {

//     //     List<CultivatorDetail> list =
//     //             cultivatorDetailRepository.findByVillageIdAndKhewatIdAndKhataId(
//     //                     villageId, khewatId, khataId
//     //             );

//     //     return list.stream().map(c -> {
//     //         CultivatorDetailDto dto = new CultivatorDetailDto();

//     //         dto.setId(c.getId());
//     //         dto.setVillageId(c.getVillageId());
//     //         dto.setDistrictId(c.getDistrictId());
//     //         dto.setTehsilId(c.getTehsilId());
//     //         dto.setKhewatId(c.getKhewatId());
//     //         dto.setKhataId(c.getKhataId());

//     //         dto.setName(c.getName());
//     //         dto.setRelation(c.getRelation());
//     //         dto.setOtherRelation(c.getOtherRelation());
//     //         dto.setParentage(c.getParentage());
//     //         dto.setAddress(c.getAddress());
//     //         dto.setShare(c.getShare());
//     //         dto.setCasteId(c.getCasteId());

//     //         dto.setAreaKanal(c.getAreaKanal() != null ? c.getAreaKanal().doubleValue() : 0);
//     //         dto.setAreaMarla(c.getAreaMarla() != null ? c.getAreaMarla().doubleValue() : 0);
//     //         dto.setMarabbaFoot(c.getMarabbaFoot() != null ? c.getMarabbaFoot().doubleValue() : 0);

//     //         dto.setLandType(c.getLandType());
//     //         dto.setLandSubType(c.getLandSubType());

//     //         return dto;
//     //     }).toList();
//     // }

//     public List<CultivatorDetailsDto> getCultivators(
//         Long villageId,
//         String khewatId,
//         String khataId
//     ) {

//         List<CultivatorMapping> mappings;

//         if (khewatId == null || khewatId.isBlank()) {
//             mappings = cultivatorMappingRepository.findAll()
//                 .stream()
//                 .filter(m -> m.getVillageId().equals(villageId))
//                 .toList();
//         } else {
//             mappings = cultivatorMappingRepository
//                 .findByVillageIdAndKhewatIdAndKhataId(
//                     villageId,
//                     khewatId,
//                     khataId
//                 );
//         }

//         return mappings.stream().map(mapping -> {

//             CultivatorMaster cultivator = cultivatorMasterRepository
//                 .findById(mapping.getCultivatorId())
//                 .orElse(null);

//             LandParcelDetail land = landParcelRepository
//                 .findByCultivatorMappingId(mapping.getId())
//                 .stream()
//                 .findFirst()
//                 .orElse(null);

//             CultivatorDetailsDto dto = new CultivatorDetailsDto();

//             // 🔹 mapping data
//             dto.setId(mapping.getId());
//             dto.setKhewatId(mapping.getKhewatId());
//             dto.setKhataId(mapping.getKhataId());
//             dto.setDistrictId(mapping.getDistrictId());
//             dto.setTehsilId(mapping.getTehsilId());
//             dto.setVillageId(mapping.getVillageId());

//             // 🔹 master data
//             if (cultivator != null) {
//                 dto.setName(cultivator.getName());
//                 dto.setRelation(cultivator.getRelation());
//                 dto.setOtherRelation(cultivator.getOtherRelation());
//                 dto.setParentage(cultivator.getParentage());
//                 dto.setCasteId(cultivator.getCasteId());
//                 dto.setAddress(cultivator.getAddress());
//             }

//             // 🔹 land data
//             if (land != null) {
//                 dto.setAreaKanal(land.getAreaKanal() != null ? land.getAreaKanal().doubleValue() : 0);
//                 dto.setAreaMarla(land.getAreaMarla() != null ? land.getAreaMarla().doubleValue() : 0);
//                 dto.setMarabbaFoot(land.getMarabbaFoot() != null ? land.getMarabbaFoot().doubleValue() : 0);

//                 dto.setShare(land.getShare()); // ⚠️ important

//                 dto.setLandType(land.getLandType());
//                 dto.setLandSubType(land.getLandSubType());
//             }

//             return dto;

//         }).toList();
//     }
    
// }
