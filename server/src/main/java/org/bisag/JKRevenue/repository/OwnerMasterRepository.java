package org.bisag.JKRevenue.repository;

import java.util.Optional;

import org.bisag.JKRevenue.models.OwnerMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnerMasterRepository extends JpaRepository<OwnerMaster, Long> {

    Optional<OwnerMaster> findByOwnerNameAndParentageAndCasteId(
        String ownerName,
        String parentage,
        Long casteId
    );
}
