package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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


}
