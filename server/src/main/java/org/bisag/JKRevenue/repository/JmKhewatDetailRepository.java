package org.bisag.JKRevenue.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmKhewatDetailRepository extends JpaRepository<JmKhewatDetail, String> {

      JmKhewatDetail findByKhewatId(String khewatId);

      @Query(value = """
                  SELECT

                     khewat.khewat_no,
                     khewat.old_khewat_no,
                     khewat.owner_str,
                     khewat.taraf_patti_nm,
                     khata.khata_no,
                     khata.kast_str,
                     khasra.khasra_no,
                     khasra.old_khasra_no,
                     khasra.khet_name,
                     khasra.area_kanal,
                     khasra.area_marla,
                     string_agg(DISTINCT soiltyp.soil_name_u, ', ') AS qism_zameen,
                     string_agg(DISTINCT irrtype.irr_name_u, ', ') AS irrigation_source,
                     string_agg(DISTINCT mutdtl.mut_no::text, ', ') AS mutation_no_list,
                     string_agg(DISTINCT muttype.mut_type_u, ', ') AS mutation_type_list,
                      khasra.khasra_id as id
                  FROM jm_khasra_detail khasra
                  LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                  LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                  LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                  LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                  LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                  LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                  LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                  LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                  WHERE khasra.village_id IN (:villId) AND khasra.sft_delete=1
                  GROUP BY
                     khewat.khewat_no,
                     khewat.old_khewat_no,
                     khewat.owner_str,
                     khewat.taraf_patti_nm,
                     khata.khata_no,
                     khata.kast_str,
                     khasra.khasra_no,
                     khasra.old_khasra_no,
                     khasra.khet_name,
                     khasra.area_kanal,
                     khasra.area_marla,
                     khasra.khasra_id
                  ORDER BY khewat.khewat_no, khata.khata_no, khasra.khasra_no
                  """, nativeQuery = true)
      // List<Object[]> findAllFlatJamabandi(@Param("searchText") String searchText,
      // @Param("villId") Long villId,
      // Pageable pageable);

      List<Object[]> findAllFlatJamabandi(@Param("villId") Long villId);

      List<JmKhewatDetail> findAllByVillageId(Long villId);

      @Query(value = """
                  select khewat_no,owner_str,khewat_id,taraf_patti_nm,khewat_remark from jm_khewat_detail where khewat_id=:khewatId and sft_delete=1
                  """, nativeQuery = true)
      List<Map<String, Object>> getDataByKhewatId(String khewatId);

      @Query(value = """
                  SELECT khewat_no AS khewatNo, khewat_id AS khewatID, khewat_period AS khewatPeriod, khewat_remark AS khewatRemark, owner_str AS ownerStr, taraf_patti_nm AS tarafPattiNm FROM jm_khewat_detail where village_id=:villId and sft_delete=1 ORDER BY  NULLIF(regexp_replace(khewat_no, '[^0-9]', '', 'g'), '')::numeric
                  """, nativeQuery = true)
      List<Map<String, Object>> getKhewatByVillage(Long villId);

      // List<JmKhewatDetail> findByKhewatIdAndVillageId(String khewatId, BigDecimal
      // villId);

      List<JmKhewatDetail> findKhewatPeriodByKhewatIdAndVillageId(String khewatId, BigDecimal villageId);

      @Query(value = """
                  SELECT EXISTS (select 1 from jm_khewat_detail where trim(khewat_no)=:khewatNo and village_id=:villageId and sft_delete=1)
                                      """, nativeQuery = true)
      boolean checkExistingKhewatInVillage(BigDecimal villageId, String khewatNo);

      @Query(value = """
                  SELECT owner_str AS owner_str,status as khewat_status FROM jm_khewat_detail where village_id=:villageId AND khewat_id in (:khewatIds) and sft_delete=1
                  """, nativeQuery = true)
      List<Map<String, Object>> getKhewatDataByKhewatId(Long villageId, List<String> khewatIds);

      @Query(value = """
                  SELECT khewat_id  FROM jm_khewat_detail
                  WHERE khewat_id LIKE 'DI%'
                  ORDER BY SUBSTRING(khewat_id, 3)::BIGINT DESC
                  LIMIT 1;
                        """, nativeQuery = true)
      String findMaxKhewatId();

      boolean existsByVillageIdAndKhewatNo(BigDecimal villageId, String khewatNo);

      // @Query(value = """
      // SELECT
      // khewat_no AS "khewatNo",
      // old_khewat_no AS "oldKhewatNo",
      // khewat_id AS "khewatID",
      // khewat_period AS "khewatPeriod",
      // khewat_remark AS "khewatRemark",
      // owner_str AS "ownerStr",
      // taraf_patti_nm AS "tarafPattiNm"
      // FROM jm_khewat_detail
      // WHERE village_id = :villId
      // ORDER BY NULLIF(regexp_replace(khewat_no, '[^0-9]', '', 'g'), '')::numeric
      // LIMIT :limit OFFSET :offset
      // """, nativeQuery = true)
      // List<Map<String, Object>> getKhewatByVillagePaginated(Long villId, int limit,
      // int offset);

      // @Query(value = """
      // SELECT COUNT(*)
      // FROM jm_khewat_detail
      // WHERE village_id = :villId
      // """, nativeQuery = true)
      // long countKhewatByVillage(Long villId);

      @Query(value = """
                  SELECT
                        khewat_no AS "khewatNo",
                        old_khewat_no AS "oldKhewatNo",
                        khewat_id AS "khewatID",
                        khewat_period AS "khewatPeriod",
                        khewat_remark AS "khewatRemark",
                        owner_str AS "ownerStr",
                        taraf_patti_nm AS "tarafPattiNm"
                  FROM jm_khewat_detail
                  WHERE village_id = :villId
                  AND COALESCE(sft_delete, 1) = 1
                  ORDER BY NULLIF(regexp_replace(khewat_no, '[^0-9]', '', 'g'), '')::numeric
                  LIMIT :limit OFFSET :offset
                  """, nativeQuery = true)
      List<Map<String, Object>> getKhewatByVillagePaginated(
                  @Param("villId") Long villId,
                  @Param("limit") int limit,
                  @Param("offset") int offset);

      @Query(value = """
                  SELECT COUNT(*)
                  FROM jm_khewat_detail
                  WHERE village_id = :villId
                  AND COALESCE(sft_delete, 1) = 1
                  """, nativeQuery = true)
      long countKhewatByVillage(@Param("villId") Long villId);

      @Modifying
      @Query(value = """
                  UPDATE jm_khewat_detail
                  SET sft_delete = 0
                  WHERE village_id = :villageId
                  AND khewat_id = :khewatId
                  """, nativeQuery = true)
      void deleteByVillageIdAndKhewatId(
                  @Param("villageId") BigDecimal villageId,
                  @Param("khewatId") String khewatId);

}
