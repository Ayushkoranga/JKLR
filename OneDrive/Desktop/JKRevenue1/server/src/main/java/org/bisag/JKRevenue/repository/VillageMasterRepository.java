package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.VillageOption;
import org.bisag.JKRevenue.models.VillageMaster;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VillageMasterRepository extends JpaRepository<VillageMaster, Long> {

  List<VillageMaster> findByTehId(long tehsil);

  List<VillageMaster> findByTehIdOrderByVillNameEAsc(long tehsil);

  @Query(value = """
      SELECT v.vill_id, v.vill_name_e, v.vill_name_u
      FROM vw_jk_district_tehsil_village v
      WHERE v.dist_id = :districtId
        AND v.teh_id = :tehsilId
        AND (
              /* CREATE MODE */
              (:isEdit = false AND v.vill_id NOT IN (
                  SELECT av.village_id
                  FROM assigned_villages av
                  JOIN users u ON u.id = av.user_id
                  JOIN user_roles ur ON ur.user_id = u.id
                  JOIN roles r ON r.id = ur.role_id
                  WHERE r.name IN ('ROLE_NAIB_TEHSILDAR', 'ROLE_GIRDAWAR')
              ))
              OR
              /* EDIT MODE */
              (:isEdit = true AND v.vill_id NOT IN (
                  SELECT av.village_id
                  FROM assigned_villages av
                  JOIN users u ON u.id = av.user_id
                  JOIN user_roles ur ON ur.user_id = u.id
                  JOIN roles r ON r.id = ur.role_id
                  WHERE r.name IN ('ROLE_NAIB_TEHSILDAR', 'ROLE_GIRDAWAR')
                    AND u.id <> :userId
              ))
        )
      ORDER BY v.vill_name_e ASC
      """, nativeQuery = true)
  List<VillageOption> findVillagesForNaibTehsildar(
      @Param("districtId") long districtId,
      @Param("tehsilId") long tehsilId,
      @Param("isEdit") boolean isEdit,
      @Param("userId") Long userId);

  @Query(value = """
          SELECT v.vill_id, v.vill_name_e, v.vill_name_u
          FROM vw_jk_district_tehsil_village v
          WHERE v.dist_id = :districtId
            AND v.teh_id = :tehsilId
            AND EXISTS (
                  SELECT 1
                  FROM assigned_villages av
                  JOIN user_roles ur ON av.user_id = ur.user_id
                  JOIN roles r ON r.id = ur.role_id
                  WHERE av.village_id = v.vill_id
                    AND r.name IN ('ROLE_NAIB_TEHSILDAR', 'ROLE_GIRDAWAR')
                    AND av.user_id = :userId
            )
          ORDER BY v.vill_name_e ASC
      """, nativeQuery = true)
  List<VillageOption> findAssignedVillagesForNaibTehsildarOrGirdawar(
      @Param("districtId") long districtId,
      @Param("tehsilId") long tehsilId,
      @Param("userId") long userId);

  @Query(value = """

      select
            vill_name_e,
            teh_name_e,
            dist_name_e,
            village_status as status,

            CASE
                WHEN village_status = 'LOCKED' THEN 'YES'
                WHEN village_status = 'FINALIZED' THEN 'YES'
                WHEN village_status = 'DRAFT' THEN 'NO'
                ELSE 'NO'
            END AS locked,

            CASE
                WHEN village_status = 'FINALIZED' THEN 'YES'
                WHEN village_status = 'LOCKED' THEN 'NO'
                WHEN village_status = 'DRAFT' THEN 'NO'
                ELSE 'NO'
            END AS finalized
            FROM vw_jk_district_tehsil_village
            where (:distId = 0 OR dist_id = :distId)
          AND (:tehId = 0 OR teh_id = :tehId)
          AND (:villId = 0 OR vill_id = :villId)
            order by vill_name_e
         """, nativeQuery = true)
  Page<Map<String, Object>> getVillageLockReport(Long distId, Long tehId, Long villId, PageRequest pageable);

}
