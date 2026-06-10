package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.TehsilMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TehsilMasterRepository extends JpaRepository<TehsilMaster, Long> {

  // List<TehsilMaster> findByDistId(long distId);

  List<TehsilMaster> findByDistIdOrderByTehNameEAsc(long distId);

  @Query(value = """
          select
      distinct (jt.teh_id) as id,
      jt.teh_name_e,
      jt.tehsil_status,
      jt.district_status,
      split_part(split_part(jc.esign, 'updatedBy: ', 2), ',', 1) AS updatedBy,
      split_part(split_part(jc.esign, 'updatedDate: ', 2), ',', 1) AS updatedDate,
      split_part(split_part(jc.esign, 'village: ', 2), ',', 1) AS village,
      split_part(split_part(jc.esign, 'tehsil: ', 2), ',', 1) AS tehsil
      from vw_jk_district_tehsil_village jt
      LEFT JOIN jamabandi_certification jc
         ON jt.teh_id = jc.tehsil_id
       AND jc.created_at = (
             SELECT MAX(jc2.created_at)
             FROM jamabandi_certification jc2
             WHERE jc2.tehsil_id = jt.teh_id
         )
        WHERE (0=:distId or jt.dist_id=:distId) and (0=:tehId or jt.teh_id=:tehId)
      order by teh_name_e

                  """, nativeQuery = true)
   Page<Map<String, Object>>  getTehsilsByDistrictId(String search, Long distId, Long tehId, PageRequest pageable);

  @Query(value = """
       SELECT bool_and(status='FINALIZED') AS all_locked
                    FROM jk_tehsil where dist_id=:districtId;
      """, nativeQuery = true)
  boolean isAllTehsilsLockedInDistrict(Long districtId);

  @Query(value = """
  
    select
            distinct teh_name_e,
            dist_name_e,
            tehsil_status as status,

            CASE
                WHEN tehsil_status = 'LOCKED' THEN 'YES'
                WHEN tehsil_status = 'FINALIZED' THEN 'YES'
                WHEN tehsil_status = 'DRAFT' THEN 'NO'
                ELSE 'NO'
            END AS locked,

            CASE
                WHEN tehsil_status = 'FINALIZED' THEN 'YES'
                WHEN tehsil_status = 'LOCKED' THEN 'NO'
                WHEN tehsil_status = 'DRAFT' THEN 'NO'
                ELSE 'NO'
            END AS finalized
            FROM vw_jk_district_tehsil_village
            where (:distId = 0 OR dist_id = :distId)
            AND (:tehId = 0 OR teh_id = :tehId)
            order by teh_name_e
      
      """,
    nativeQuery = true  )
  Page<Map<String, Object>> getTehsilLockReport(Long distId, Long tehId, PageRequest pageable);

}
