package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Optional;

import org.bisag.JKRevenue.models.CultivatorMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CultivatorMappingRepository extends JpaRepository<CultivatorMapping, Long> {

    List<CultivatorMapping> findByVillageIdAndKhewatIdAndKhataId(
        Long villageId,
        String khewatId,
        String khataId
    );

    Optional<CultivatorMapping> findByCultivatorIdAndVillageIdAndKhewatIdAndKhataId(Long cultivatorId, Long villageId,
            String khewatId, String khataId);
}