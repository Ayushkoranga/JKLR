package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JkVillageRepository extends JpaRepository<JkVillage,Long> {

    @Query(value="""
            select vill_id from jk_village where teh_id=:tehsilId
            """,
            nativeQuery = true)
    List<Long> getVillageListByTehsil(Long tehsilId);

    @Query(value="""
            select vill_id from jk_village where dist_id=:districtId
            """,
            nativeQuery = true)
    List<Long> getVillageListByDistrict(Long districtId);

    @Query(value = """
        SELECT
                v.vill_name_e,
                t.teh_name_e,
                d.dist_name_e
        FROM jk_village v
        LEFT JOIN jk_tehsil t ON t.teh_id = v.teh_id
        LEFT JOIN jk_district d ON d.dist_id = v.dist_id
        WHERE v.vill_id = :villageId
        """, nativeQuery = true)
   Object[] getVillageSummary(@Param("villageId") Long villageId);


}
