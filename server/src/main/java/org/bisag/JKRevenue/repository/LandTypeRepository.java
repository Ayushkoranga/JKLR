package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.LandType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface LandTypeRepository extends JpaRepository<LandType, Long> {

    List<LandType> findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
        Long villageId,
        String khewatId,
        String khataId,
        String khasraId
    );

    @Modifying
    @Transactional
    void deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(Long villageId, String khewatId, String khataId,
            String khasraId);

}
