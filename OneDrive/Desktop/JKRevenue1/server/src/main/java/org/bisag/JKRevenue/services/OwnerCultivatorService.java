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
        long startLookup = System.nanoTime();
        var opt = ownerCultivatorMasterRepository
            .findByNameAndRelationAndOtherRelationAndParentageAndCasteIdAndAddress(
                dto.getName(),
                dto.getRelation(),
                dto.getOtherRelation(),
                dto.getParentage(),
                dto.getCasteId(),
                dto.getAddress()
            );
        long endLookup = System.nanoTime();
        System.out.println("[TIMING] OwnerCultivatorMasterRepository lookup took " + (endLookup - startLookup) / 1_000_000.0 + " ms");

        return opt.orElseGet(() -> {
            OwnerCultivatorMaster entity = new OwnerCultivatorMaster();

            entity.setName(dto.getName());
            entity.setRelation(dto.getRelation());
            entity.setOtherRelation(dto.getOtherRelation());
            entity.setParentage(dto.getParentage());
            entity.setCasteId(dto.getCasteId());
            entity.setAddress(dto.getAddress());

            long startSave = System.nanoTime();
            OwnerCultivatorMaster saved = ownerCultivatorMasterRepository.save(entity);
            long endSave = System.nanoTime();
            System.out.println("[TIMING] OwnerCultivatorMasterRepository save (INSERT) took " + (endSave - startSave) / 1_000_000.0 + " ms");
            return saved;
        });
    }

}
