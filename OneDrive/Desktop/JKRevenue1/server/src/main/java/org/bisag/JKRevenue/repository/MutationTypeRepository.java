package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.MutationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MutationTypeRepository extends JpaRepository<MutationType, Long> {

    List<MutationType> findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    );




    void deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    );
}