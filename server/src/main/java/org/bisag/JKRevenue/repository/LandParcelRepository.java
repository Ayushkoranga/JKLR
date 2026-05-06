package org.bisag.JKRevenue.repository;

import java.util.Collection;
import java.util.List;

import org.bisag.JKRevenue.DTO.CultivatorDetailsDto;
import org.bisag.JKRevenue.models.LandParcelDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LandParcelRepository extends JpaRepository<LandParcelDetail, Long> {

    void deleteByOwnerMappingId(Long ownerMappingId);

    void deleteByCultivatorMappingId(Long cultivatorMappingId);

    List<LandParcelDetail> findByOwnerMappingId(Long ownerMappingId);

    List<LandParcelDetail> findByCultivatorMappingId(Long cultivatorMappingId);

    void deleteByOwnerMappingIdIn(List<Long> mappingIds);
}
