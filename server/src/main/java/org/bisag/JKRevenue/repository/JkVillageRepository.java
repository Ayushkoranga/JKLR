package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

//     @Query(value = """
//         SELECT 
//     jv.vill_id AS id,
//     jv.vill_name_e AS "villNameE",
//     jv.status,
//     split_part(split_part(jc.esign, 'updatedBy: ', 2), ',', 1) AS updatedBy,
//     split_part(split_part(jc.esign, 'updatedDate: ', 2), ',', 1) AS updatedDate,
// 	split_part(split_part(jc.esign, 'village: ', 2), ',', 1) AS village,
//     split_part(split_part(jc.esign, 'tehsil: ', 2), ',', 1) AS tehsil

// FROM jk_village jv
// LEFT JOIN jamabandi_certification jc 
//     ON jv.vill_id = jc.Village_id
//     AND jc.created_at = (
//         SELECT MAX(jc2.created_at)
//         FROM jamabandi_certification jc2
//         WHERE jc2.Village_id = jv.vill_id
//     )
// WHERE jv.teh_id = :tesilId;
//         """, nativeQuery = true)
@Query(value="""
        select
        jt.vill_id as id,
        jt.dist_name_e,
        jt.teh_name_e,
        jt.vill_name_e,
        jt.teh_is_locked,
        jt.village_status,
      jc.esign,
      jt.locked_status,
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
        WHERE (0=:distId or jt.dist_id=:distId) and (0=:tehId or jt.teh_id=:tehId) and (0=:villId or jt.vill_id=:villId)
        order by vill_name_e
        """,
    nativeQuery=true)
   Page<Map<String, Object>> getLockedVillagesByTehsil(String search, Long distId, Long tehId, Long villId, PageRequest pageable);

    @Query(value="""
                    SELECT bool_and(status = 'FINALIZED') AS all_locked
                      FROM jk_village where teh_id=:tehsilId;
                    """,
                nativeQuery = true)
    boolean isAllVillagesFinalized(Long tehsilId);

     @Query(value="""
                    SELECT  * 
                      FROM jk_village where vill_id=:villageId;
                    """,
                nativeQuery = true)
    VillageMaster isVillageLocked(Long villageId);


}
