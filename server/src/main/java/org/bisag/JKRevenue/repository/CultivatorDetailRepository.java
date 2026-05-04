package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.CultivatorDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CultivatorDetailRepository extends JpaRepository<CultivatorDetail, Long>{

    // List<CultivatorDetail> findByVillageIdAndKhewatIdAndKhataId(
    //     Long villageId,
    //     String khewatId,
    //     String khataId
    // );

    @Query("""
        SELECT c FROM CultivatorDetail c
        WHERE c.villageId = :villageId
        AND (:khewatId IS NULL OR c.khewatId = :khewatId)
        AND (:khataId IS NULL OR c.khataId = :khataId)
    """)
    List<CultivatorDetail> findByVillageIdAndKhewatIdAndKhataId(
        Long villageId,
        String khewatId,
        String khataId
    );
    
}