package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Optional;

import org.bisag.JKRevenue.models.OwnerMapping;
import org.bisag.JKRevenue.models.OwnerMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnerMappingRepository extends JpaRepository<OwnerMapping, Long> {

    List<OwnerMapping> findByVillageIdAndKhewatId(Long villageId, String khewatId);

    Optional<OwnerMapping> findByOwnerIdAndVillageIdAndKhewatId(
        Long ownerId,
        Long villageId,
        String khewatId
    );

    void deleteByIdIn(List<Long> ids);
}