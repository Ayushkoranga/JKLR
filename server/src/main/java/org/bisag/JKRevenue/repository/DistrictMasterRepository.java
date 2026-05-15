package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DistrictMasterRepository extends JpaRepository<DistrictMasters, Long> {

    List<DistrictMasters> findAllByOrderByDistNameEAsc();

    @Query(value = """
                      select
            distinct(jt.dist_id) as id,
             jt.dist_name_e,
             jt.district_status,
             jc.esign,
             split_part(split_part(jc.esign, 'updatedBy: ', 2), ',', 1) AS updatedBy,
             split_part(split_part(jc.esign, 'updatedDate: ', 2), ',', 1) AS updatedDate,
             split_part(split_part(jc.esign, 'village: ', 2), ',', 1) AS village,
             split_part(split_part(jc.esign, 'tehsil: ', 2), ',', 1) AS tehsil
             from vw_jk_district_tehsil_village jt
             LEFT JOIN jamabandi_certification jc
                ON jt.dist_id = jc.district_id
              AND jc.created_at = (
                    SELECT MAX(jc2.created_at)
                    FROM jamabandi_certification jc2
                    WHERE jc2.district_id = jt.dist_id
                )
             WHERE (0=:distId or jt.dist_id=:distId)
             order by dist_name_e
                 """, nativeQuery = true)
    Page<Map<String, Object>> getDistrictList(Long distId, PageRequest pageable);

    @Query(value = """
             select
                         distinct dist_name_e,
            district_status as status,

            CASE
                WHEN district_status = 'LOCKED' THEN 'YES'
                WHEN district_status = 'FINALIZED' THEN 'YES'
                WHEN district_status = 'DRAFT' THEN 'NO'
                ELSE 'NO'
            END AS locked,

            CASE
                WHEN district_status = 'FINALIZED' THEN 'YES'
                WHEN district_status = 'LOCKED' THEN 'NO'
                WHEN district_status = 'DRAFT' THEN 'NO'
                ELSE 'NO'
            END AS finalized
            FROM vw_jk_district_tehsil_village
            where (:distId = 0 OR dist_id = :distId)
            order by dist_name_e
                    """, nativeQuery = true)
    Page<Map<String, Object>> getDistrictLockReport(Long distId, PageRequest pageable);

}
