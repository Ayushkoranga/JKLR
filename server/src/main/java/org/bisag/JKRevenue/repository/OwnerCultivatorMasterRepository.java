package org.bisag.JKRevenue.repository;

import java.util.Optional;

import org.bisag.JKRevenue.models.OwnerCultivatorMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnerCultivatorMasterRepository
        extends JpaRepository<OwnerCultivatorMaster, Long> {

    Optional<OwnerCultivatorMaster>
    findByNameAndRelationAndOtherRelationAndParentageAndCasteIdAndAddress(
            String name,
            String relation,
            String otherRelation,
            String parentage,
            Long casteId,
            String address
    );
}