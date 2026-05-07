package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.TehsilMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TehsilMasterRepository extends JpaRepository<TehsilMaster, Long> {

  // List<TehsilMaster> findByDistId(long distId);

  List<TehsilMaster> findByDistIdOrderByTehNameEAsc(long distId);

  @Query(value = """
          select
      jt.vill_id as id,
      jt.teh_name_e,
       jt.vill_name_e,
      jt.teh_is_locked,
	    jt.dist_is_locked,
      jt.village_status,
	jc.esign,
       split_part(split_part(jc.esign, 'updatedBy: ', 2), ',', 1) AS updatedBy,
       split_part(split_part(jc.esign, 'updatedDate: ', 2), ',', 1) AS updatedDate,
      split_part(split_part(jc.esign, 'village: ', 2), ',', 1) AS village,
      split_part(split_part(jc.esign, 'tehsil: ', 2), ',', 1) AS tehsil
      from vw_jk_district_tehsil_village jt
      LEFT JOIN jamabandi_certification jc
         ON jt.vill_id = jc.village_id
       AND jc.created_at = (
             SELECT MAX(jc2.created_at)
             FROM jamabandi_certification jc2
             WHERE jc2.village_id = jt.vill_id
         )
      where dist_id=:districtId
      order by vill_name_e

                  """, nativeQuery = true)
  List<Map<String, Object>> getTehsilsByDistrictId(Long districtId);

  @Query(value = """
       SELECT bool_and(is_locked=true) AS all_locked
                    FROM jk_tehsil where dist_id=:districtId;
      """, nativeQuery = true)
  boolean isAllTehsilsLockedInDistrict(Long districtId);

}
