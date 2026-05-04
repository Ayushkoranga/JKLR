package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Optional;

import org.bisag.JKRevenue.models.SoilMutationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface SoilMutationTypeRepository extends JpaRepository<SoilMutationType, Long> {

    Optional<SoilMutationType> findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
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
