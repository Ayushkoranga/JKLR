package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmKhasraDetailRepository extends JpaRepository<JmKhasraDetail, String> {

    @Query(value = """
                                 SELECT
            khasra.khewat_id AS id,
            khewat.khewat_no,
            khewat.old_khewat_no,
            khewat.taraf_patti_nm,
            khewat.owner_str,
            khata.khata_no,
            khata.kast_str,
            khasra.khasra_no,
            khasra.old_khasra_no,
            khasra.khet_name,
            khasra.area_kanal,
            khasra.area_marla,
            string_agg(DISTINCT soiltyp.soil_name_u, ', ') AS qism_zameen,
            string_agg(DISTINCT sdetail.soil_typ_id::text, ', ') AS soil_typ_id_list,
            string_agg(DISTINCT irrtype.irr_name_u, ', ') AS irrigation_source,
            string_agg(DISTINCT irrig.irr_typ_id::text, ', ') AS irr_typ_id_list,
            string_agg(DISTINCT mutdtl.mut_no::text, ', ') AS mutation_no_list,
            string_agg(DISTINCT muttype.mut_type_u, ', ') AS mutation_type_list
            FROM jm_khasra_detail khasra
            LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
            LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
            LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
            LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
            LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
            LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
            LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
            LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
            WHERE  (:villages IS NULL OR khasra.village_id IN (:villages))
                            AND khasra.village_id=:villId

                                        AND (
                                :searchText IS NULL OR :searchText = '' OR
                                LOWER(CAST(khasra.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))

                                 )

                                  GROUP BY
                                   khasra.khewat_id,
              khewat.khewat_no,
              khewat.old_khewat_no,
              khata.khata_no,
              khewat.taraf_patti_nm,
              khewat.owner_str,
              khata.kast_str,
              khasra.khasra_no,
              khasra.old_khasra_no,
              khasra.khet_name,
              khasra.area_kanal,
              khasra.area_marla
            ORDER BY khewat.khewat_no ASC, khasra.khasra_no

                                            """, nativeQuery = true)
    Page<JamabandiSummaryDto> findAllJamabandi(
            @Param("searchText") String searchText, @Param("villages") List<Long> villages, Long villId,
            Pageable pageable);

    @Query(value = """
                                 SELECT
            count(*)

              FROM jm_khasra_detail khasra
              LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
              LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
              LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
              LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
              LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
              LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
              LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
              LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
              WHERE  (:villages IS NULL OR khasra.village_id IN (:villages))
                              AND khasra.village_id=:villId

                                          AND (
                                  :searchText IS NULL OR :searchText = '' OR
                                  LOWER(CAST(khasra.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))

                                   )

                                    GROUP BY
                                     khasra.khewat_id,
                khewat.khewat_no,
                khewat.old_khewat_no,
                khata.khata_no,
                khewat.taraf_patti_nm,
                khewat.owner_str,
                khata.kast_str,
                khasra.khasra_no,
                khasra.old_khasra_no,
                khasra.khet_name,
                khasra.area_kanal,
                khasra.area_marla

                                      """, nativeQuery = true)
    Map<String, Object> findJamabandiCount(List<Long> villages);

}
