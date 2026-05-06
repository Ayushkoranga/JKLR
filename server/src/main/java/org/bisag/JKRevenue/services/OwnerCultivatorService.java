package org.bisag.JKRevenue.services;

import org.bisag.JKRevenue.DTO.PersonDetailsDto;
import org.bisag.JKRevenue.models.OwnerCultivatorMaster;
import org.bisag.JKRevenue.repository.OwnerCultivatorMasterRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OwnerCultivatorService {
    
    private final OwnerCultivatorMasterRepository ownerCultivatorMasterRepository;

    public OwnerCultivatorMaster findOrCreate(PersonDetailsDto dto) {

        return ownerCultivatorMasterRepository
            .findByNameAndRelationAndOtherRelationAndParentageAndCasteIdAndAddress(
                dto.getName(),
                dto.getRelation(),
                dto.getOtherRelation(),
                dto.getParentage(),
                dto.getCasteId(),
                dto.getAddress()
            )
            .orElseGet(() -> {

                OwnerCultivatorMaster entity = new OwnerCultivatorMaster();

                entity.setName(dto.getName());
                entity.setRelation(dto.getRelation());
                entity.setOtherRelation(dto.getOtherRelation());
                entity.setParentage(dto.getParentage());
                entity.setCasteId(dto.getCasteId());
                entity.setAddress(dto.getAddress());

                return ownerCultivatorMasterRepository.save(entity);
            });
    }

}
