package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MutationSoilDetailRepository extends JpaRepository<MutationSoilDetail,Long> {

    List<MutationSoilDetail> findByMutationId(Long mutationId);

    @Query(value="""
            select msd.soil_type_id as "soilId", msd.area_marla as "marla", msd.area_kanal as "kanal", msd.area_sqft_marabba as "marabbaFoot" , jkst.soil_name_e as "soilName",jm_soil_detail_id as "soilDetId"
 from mutation_soil_detail msd
 inner join jk_soil_typ jkst on msd.soil_type_id=jkst.soil_id
 where msd.mutation_id=:mutationId
            """,
        nativeQuery = true)
    List<Map<String,Object>> findMutationByMutationId(Long mutationId);

    void deleteByMutationId(Long id);

}
