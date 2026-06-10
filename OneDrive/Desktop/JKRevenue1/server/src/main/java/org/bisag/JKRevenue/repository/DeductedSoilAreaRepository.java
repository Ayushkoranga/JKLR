package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.mutation.DeductedSoilArea;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeductedSoilAreaRepository extends JpaRepository<DeductedSoilArea,Long>{

    List<DeductedSoilArea> findByMutationId(Long mutationId);

    void deleteByMutationId(Long id);

}
