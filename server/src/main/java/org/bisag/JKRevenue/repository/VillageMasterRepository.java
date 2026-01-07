package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.DTO.VillageOption;
import org.bisag.JKRevenue.models.VillageMaster;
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
            AND v.vill_id IN (
                  SELECT unnest(u.village_id)
                  FROM users u
                  JOIN user_roles ur ON u.id = ur.user_id
                  JOIN roles r ON r.id = ur.role_id
                  WHERE r.name IN ('ROLE_NAIB_TEHSILDAR', 'ROLE_GIRDAWAR')
                    AND u.id = :userId
            )
          ORDER BY v.vill_name_e ASC
      """, nativeQuery = true)
  List<VillageOption> findAssignedVillagesForNaibTehsildarOrGirdawar(
      @Param("districtId") long districtId,
      @Param("tehsilId") long tehsilId,
      @Param("userId") long userId);

}
