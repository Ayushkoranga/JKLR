package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MutationSoilDetailRepository extends JpaRepository<MutationSoilDetail,Long> {

    List<MutationSoilDetail> findByMutationId(Long id);

}
