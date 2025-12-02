package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MutationSoilDetailRepository extends JpaRepository<MutationSoilDetail,Long> {

    List<MutationSoilDetail> findByMutationId(Long mutationId);

    @Query(value="""
            select soil_type_id as "soilId", area_marla as "marla", area_kanal as "kanal", area_sqft_marabba as "marabbaFoot" from mutation_soil_detail where mutation_id=:mutationId
            """,
        nativeQuery = true)
    List<Map<String,Object>> findMutationByMutationId(Long mutationId);

}
