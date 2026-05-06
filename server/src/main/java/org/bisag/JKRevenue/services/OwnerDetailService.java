// package org.bisag.JKRevenue.services;

// import java.math.BigDecimal;
// import java.util.List;

// import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
// import org.bisag.JKRevenue.DTO.OwnerDetailsDto;
// import org.bisag.JKRevenue.models.LandParcelDetail;
// import org.bisag.JKRevenue.models.OwnerMapping;
// import org.bisag.JKRevenue.models.OwnerMaster;
// import org.bisag.JKRevenue.repository.LandParcelRepository;
// import org.bisag.JKRevenue.repository.OwnerMappingRepository;
// import org.bisag.JKRevenue.repository.OwnerMasterRepository;
// import org.springframework.stereotype.Service;

// import jakarta.transaction.Transactional;
// import lombok.RequiredArgsConstructor;

// @Service
// @RequiredArgsConstructor
// public class OwnerDetailService {

//     private final OwnerMasterRepository ownerMasterRepository;
//     private final OwnerMappingRepository ownerMappingRepository;
//     private final LandParcelRepository landParcelRepository;


//     // @Transactional
//     // public String saveOwners(KhewatModificationSaveRequest request) {
//     //     List<OwnerDetailsDto> ownerData = request.getOwners();
//     //     if (ownerData == null) ownerData = List.of();

//     //     String khewatId = ownerData.isEmpty() ? null : ownerData.get(0).getKhewatId();
//     //     Long villageId  = ownerData.isEmpty() ? null : ownerData.get(0).getVillageId();

//     //     List<Long> incomingIds = ownerData.stream()
//     //         .filter(dto -> dto.getId() != null)
//     //         .map(OwnerDetailsDto::getId)
//     //         .toList();

//     //     if (khewatId != null && villageId != null) {
//     //         List<OwnerDetail> existing = ownerDetailRepository
//     //             .findByVillageIdAndKhewatId(villageId, khewatId);

//     //         List<Long> toDelete = existing.stream()
//     //             .map(OwnerDetail::getId)
//     //             .filter(id -> !incomingIds.contains(id))
//     //             .toList();

//     //         if (!toDelete.isEmpty()) {
//     //             ownerDetailRepository.deleteAllById(toDelete);
//     //         }
//     //     }

//     //     for (OwnerDetailsDto dto : ownerData) {
//     //         OwnerDetail o = dto.getId() != null
//     //             ? ownerDetailRepository.findById(dto.getId()).orElse(new OwnerDetail())
//     //             : new OwnerDetail();

//     //         o.setKhewatId(dto.getKhewatId());
//     //         o.setDistrictId(dto.getDistrictId());
//     //         o.setTehsilId(dto.getTehsilId());
//     //         o.setVillageId(dto.getVillageId());
//     //         o.setOwnerName(dto.getOwnerName());
//     //         o.setRelation(dto.getRelation());
//     //         o.setOtherRelation(dto.getOtherRelation());
//     //         o.setParentage(dto.getParentage());
//     //         o.setCasteId(dto.getCasteId());
//     //         o.setAddress(dto.getAddress());
//     //         o.setAreaKanal(dto.getAreaKanal() != null ? BigDecimal.valueOf(dto.getAreaKanal()) : BigDecimal.ZERO);
//     //         o.setAreaMarla(dto.getAreaMarla() != null ? BigDecimal.valueOf(dto.getAreaMarla()) : BigDecimal.ZERO);
//     //         o.setMarabbaFoot(dto.getMarabbaFoot() != null ? BigDecimal.valueOf(dto.getMarabbaFoot()) : BigDecimal.ZERO);
//     //         o.setLandType(dto.getLandType());
//     //         o.setLandSubType(dto.getLandSubType());

//     //         ownerDetailRepository.save(o);
//     //     }
//     //     return "Owners saved successfully";
//     // }

//     @Transactional
//     public String saveOwners(KhewatModificationSaveRequest request) {

//         List<Long> deletedIds = request.getDeletedOwnerIds();
//         if (deletedIds != null && !deletedIds.isEmpty()) {
//             // 1. delete land first (child)
//             landParcelRepository.deleteByOwnerMappingIdIn(deletedIds);
//             // 2. delete mapping
//             ownerMappingRepository.deleteByIdIn(deletedIds);
//         }

//         List<OwnerDetailsDto> ownerData = request.getOwners();
//         if (ownerData == null) ownerData = List.of();

//         for (OwnerDetailsDto dto : ownerData) {

//             // ✅ STEP 1: Find or Create OwnerMaster
//             OwnerMaster owner = ownerMasterRepository
//                 .findByOwnerNameAndParentageAndCasteId(
//                     dto.getOwnerName(),
//                     dto.getParentage(),
//                     dto.getCasteId()
//                 )
//                 .orElseGet(() -> {
//                     OwnerMaster newOwner = new OwnerMaster();
//                     newOwner.setOwnerName(dto.getOwnerName());
//                     newOwner.setRelation(dto.getRelation());
//                     newOwner.setOtherRelation(dto.getOtherRelation());
//                     newOwner.setParentage(dto.getParentage());
//                     newOwner.setCasteId(dto.getCasteId());
//                     newOwner.setAddress(dto.getAddress());
//                     return ownerMasterRepository.save(newOwner);
//                 });


//             // ✅ STEP 2: Create Mapping
//             OwnerMapping mapping = ownerMappingRepository
//                 .findByOwnerIdAndVillageIdAndKhewatId(
//                     owner.getId(),
//                     dto.getVillageId(),
//                     dto.getKhewatId()
//                 )
//                 .orElseGet(() -> {
//                     OwnerMapping m = new OwnerMapping();
//                     m.setOwnerId(owner.getId());
//                     m.setDistrictId(dto.getDistrictId());
//                     m.setTehsilId(dto.getTehsilId());
//                     m.setVillageId(dto.getVillageId());
//                     m.setKhewatId(dto.getKhewatId());
//                     return ownerMappingRepository.save(m);
//                 });


//             // ✅ STEP 3: Save Land
//             landParcelRepository.deleteByOwnerMappingId(mapping.getId());

//             LandParcelDetail land = new LandParcelDetail();

//             land.setOwnerMappingId(mapping.getId());
//             land.setAreaKanal(dto.getAreaKanal() != null
//                     ? BigDecimal.valueOf(dto.getAreaKanal())
//                     : BigDecimal.ZERO);

//             land.setAreaMarla(dto.getAreaMarla() != null
//                     ? BigDecimal.valueOf(dto.getAreaMarla())
//                     : BigDecimal.ZERO);

//             land.setMarabbaFoot(dto.getMarabbaFoot() != null
//                     ? BigDecimal.valueOf(dto.getMarabbaFoot())
//                     : BigDecimal.ZERO);

//             land.setLandType(dto.getLandType());
//             land.setLandSubType(dto.getLandSubType());

//             landParcelRepository.save(land);
//         }

//         return "Owners saved successfully";
//     }

//     // public List<OwnerDetailsDto> getOwners(Long villageId, String khewatId) {

//     //     List<OwnerDetail> list = ownerDetailRepository
//     //             .findByVillageIdAndKhewatId(villageId, khewatId);

//     //     return list.stream().map(o -> {
//     //         OwnerDetailsDto dto = new OwnerDetailsDto();
//     //         dto.setId(o.getId());

//     //         dto.setKhewatId(o.getKhewatId());
//     //         dto.setDistrictId(o.getDistrictId());
//     //         dto.setTehsilId(o.getTehsilId());
//     //         dto.setVillageId(o.getVillageId());

//     //         dto.setOwnerName(o.getOwnerName());
//     //         dto.setRelation(o.getRelation());
//     //         dto.setOtherRelation(o.getOtherRelation());
//     //         dto.setParentage(o.getParentage());
//     //         dto.setCasteId(o.getCasteId());
//     //         dto.setAddress(o.getAddress());

//     //         dto.setAreaKanal(o.getAreaKanal() != null ? o.getAreaKanal().intValue() : 0);
//     //         dto.setAreaMarla(o.getAreaMarla() != null ? o.getAreaMarla().intValue() : 0);
//     //         dto.setMarabbaFoot(o.getMarabbaFoot() != null ? o.getMarabbaFoot().intValue() : 0);

//     //         dto.setLandType(o.getLandType());
//     //         dto.setLandSubType(o.getLandSubType());

//     //         return dto;
//     //     }).toList();
//     // }

//     // public List<OwnerDetailsDto> getOwners(Long villageId, String khewatId) {

//     //     List<OwnerDetail> list;

//     //     if (khewatId == null || khewatId.isBlank()) {
//     //         list = ownerDetailRepository.findByVillageId(villageId);
//     //     } else {
//     //         list = ownerDetailRepository.findByVillageIdAndKhewatId(villageId, khewatId);
//     //     }

//     //     return list.stream().map(o -> {
//     //         OwnerDetailsDto dto = new OwnerDetailsDto();
//     //         dto.setId(o.getId());
//     //         dto.setKhewatId(o.getKhewatId());
//     //         dto.setDistrictId(o.getDistrictId());
//     //         dto.setTehsilId(o.getTehsilId());
//     //         dto.setVillageId(o.getVillageId());

//     //         dto.setOwnerName(o.getOwnerName());
//     //         dto.setRelation(o.getRelation());
//     //         dto.setOtherRelation(o.getOtherRelation());
//     //         dto.setParentage(o.getParentage());
//     //         dto.setCasteId(o.getCasteId());
//     //         dto.setAddress(o.getAddress());

//     //         dto.setAreaKanal(o.getAreaKanal() != null ? o.getAreaKanal().intValue() : 0);
//     //         dto.setAreaMarla(o.getAreaMarla() != null ? o.getAreaMarla().intValue() : 0);
//     //         dto.setMarabbaFoot(o.getMarabbaFoot() != null ? o.getMarabbaFoot().intValue() : 0);

//     //         dto.setLandType(o.getLandType());
//     //         dto.setLandSubType(o.getLandSubType());

//     //         return dto;
//     //     }).toList();
//     // }

//     public List<OwnerDetailsDto> getOwners(Long villageId, String khewatId) {

//         List<OwnerMapping> mappings;

//         if (khewatId == null || khewatId.isBlank()) {
//             mappings = ownerMappingRepository.findAll()
//                 .stream()
//                 .filter(m -> m.getVillageId().equals(villageId))
//                 .toList();
//         } else {
//             mappings = ownerMappingRepository.findByVillageIdAndKhewatId(villageId, khewatId);
//         }

//         return mappings.stream().map(mapping -> {

//             OwnerMaster owner = ownerMasterRepository
//                 .findById(mapping.getOwnerId())
//                 .orElse(null);

//             LandParcelDetail land = landParcelRepository
//                 .findByOwnerMappingId(mapping.getId())
//                 .stream()
//                 .findFirst()
//                 .orElse(null);

//             OwnerDetailsDto dto = new OwnerDetailsDto();

//             dto.setId(mapping.getId()); // now mapping id
//             dto.setKhewatId(mapping.getKhewatId());
//             dto.setDistrictId(mapping.getDistrictId());
//             dto.setTehsilId(mapping.getTehsilId());
//             dto.setVillageId(mapping.getVillageId());

//             if (owner != null) {
//                 dto.setOwnerName(owner.getOwnerName());
//                 dto.setRelation(owner.getRelation());
//                 dto.setOtherRelation(owner.getOtherRelation());
//                 dto.setParentage(owner.getParentage());
//                 dto.setCasteId(owner.getCasteId());
//                 dto.setAddress(owner.getAddress());
//             }

//             if (land != null) {
//                 dto.setAreaKanal(land.getAreaKanal() != null ? land.getAreaKanal().intValue() : 0);
//                 dto.setAreaMarla(land.getAreaMarla() != null ? land.getAreaMarla().intValue() : 0);
//                 dto.setMarabbaFoot(land.getMarabbaFoot() != null ? land.getMarabbaFoot().intValue() : 0);
//                 dto.setLandType(land.getLandType());
//                 dto.setLandSubType(land.getLandSubType());
//             }

//             return dto;

//         }).toList();
//     }


// }
