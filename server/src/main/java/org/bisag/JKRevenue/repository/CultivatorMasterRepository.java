package org.bisag.JKRevenue.repository;

import java.util.Optional;

import org.bisag.JKRevenue.models.CultivatorMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CultivatorMasterRepository extends JpaRepository<CultivatorMaster, Long> {

    Optional<CultivatorMaster> findByCultivatorNameAndParentageAndCasteId(
        String cultivatorName,
        String parentage,
        Long casteId
    );
}
