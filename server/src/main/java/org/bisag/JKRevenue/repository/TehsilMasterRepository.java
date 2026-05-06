package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.TehsilMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TehsilMasterRepository extends JpaRepository<TehsilMaster,Long> {

  //  List<TehsilMaster> findByDistId(long distId);

    List<TehsilMaster> findByDistIdOrderByTehNameEAsc(long distId);

    @Query(value="""
        select teh_id as id,teh_name_e,is_locked,status from jk_tehsil where dist_id=:districtId order by teh_name_e
        """,
        nativeQuery=true)
    List<Map<String,Object>> getTehsilsByDistrictId(Long districtId);

    @Query(value="""
         SELECT bool_and(is_locked=true) AS all_locked
                      FROM jk_tehsil where dist_id=:districtId;
        """,nativeQuery = true)
    boolean isAllTehsilsLockedInDistrict(Long districtId);

}
