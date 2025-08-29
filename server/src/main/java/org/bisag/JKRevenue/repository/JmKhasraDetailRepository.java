package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmKhasraDetailRepository extends JpaRepository<JmKhasraDetail, String> {

        @Query(value = """
                                                                SELECT
                                           khasra.khasra_id as id,
                                           khewat.khewat_no,
                                           khewat.old_khewat_no,
                                           khewat.taraf_patti_nm,
                                           khewat.owner_str,
                                           khata.khata_no,
                                           khata.kast_str,
                                           khasra.khasra_no,
                                           khasra.old_khasra_no,
                                           khasra.khet_name,
                                           sdetail.area_kanal,
                                           sdetail.area_marla,
                                           soiltyp.soil_name_u AS qism_zameen,
                                           string_agg(DISTINCT sdetail.soil_typ_id::text, ', ') AS soil_typ_id_list,
                                           string_agg(DISTINCT irrtype.irr_name_u, ', ') AS irrigation_source,
                                           string_agg(DISTINCT irrig.irr_typ_id::text, ', ') AS irr_typ_id_list,
                                           string_agg(DISTINCT mutdtl.mut_no::text, ', ') AS mutation_no_list,
                                           string_agg(DISTINCT muttype.mut_type_u, ', ') AS mutation_type_list,
                                           khasra.khewat_id as khewatId,
                                           khata.kh_khata_id as khataId,
                                           khasra.status,
                                           sdetail.soil_typ_id
                                           FROM jm_khasra_detail khasra
                                           LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                                           LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                                           LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                                           LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                                           LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                                           LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                                           LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                                           LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                                            WHERE  khasra.khasra_id='DI0000006196197'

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
                                             sdetail.area_kanal,
                                             sdetail.area_marla,
                                             khasra.khasra_id,
                                             khata.kh_khata_id,
                                             soiltyp.soil_name_u,
                                              sdetail.soil_typ_id
                                             ORDER BY khewat.khewat_no ASC,khata.khata_no, khasra.khasra_no

                                                                           """, nativeQuery = true)
        Page<JamabandiSummaryDto> findAllJamabandi(
                        @Param("searchText") String searchText, Long villId,
                        Pageable pageable);

        @Query(value = """
                        SELECT
                        COUNT(*) AS total_count,
                        COUNT(CASE WHEN status = 'Updated' THEN 1 END) AS Updated_count,
                        COUNT(CASE WHEN status = 'Approved' THEN 1 END) AS Approved_count,
                        COUNT(CASE WHEN status = 'Rejected' THEN 1 END) AS Rejected_count
                        FROM jm_khasra_detail where (:villages is null or village_id in (:villages))

                                                              """, nativeQuery = true)
        Map<String, Object> findJamabandiCount(List<Long> villages);

        JmKhasraDetail findByKhasraId(String khasraId);

        @Query(value = """
                                        SELECT
                        khasra.khasra_id as id,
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
                        string_agg(DISTINCT muttype.mut_type_u, ', ') AS mutation_type_list,
                        khasra.khewat_id as khewatId,
                        khata.kh_khata_id as khataId,
                        khasra.status
                        FROM jm_khasra_detail khasra
                        LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                        LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                        LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                        LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                        LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                        LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                        LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                        LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                        WHERE  khasra.khasra_id=:khasraId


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
                        khasra.area_marla,
                        khasra.khasra_id,
                        khata.kh_khata_id
                        ORDER BY khewat.khewat_no ASC, khasra.khasra_no

                                                   """, nativeQuery = true)
        JamabandiSummaryDto findJamabandiByKhasraId(String khasraId);

        @Query(value = """
                        select jh.khasra_id as khasraId,
                        jh.khewat_no as khewat_no,
                        jh.owner_str as owner_str,
                        jh.khata_no as khata_no,
                        jh.kast_str as kast_str,
                        jh.khasra_no as khasra_no,
                        jh.area_kanal as area_kanal,
                        jh.area_marla as area_marla,
                        jh.qism_zameen as qism_zameen,
                        jh.mutation_no_list as mutation_no_list,
                        jh.mutation_type_list as mutation_type_list,
                        jh.status as status,
                        jh.updated_date as updatedDate,
                        jh.remark as remark,
                        u.name as name
                        from jamabandi_history jh
                        left join users u on u.id=jh.updated_by
                        where khasra_id=:khasraId

                                                                           """, nativeQuery = true)
        Page<JamabandiHistoryDto> findHistoryByKhasraId(String search, String khasraId, PageRequest pageable);

        List<JmKhasraDetail> findAllByKhKhataId(String khKhataId);

        @Query(value = """
                        select khasra_id , khasra_no , area_kanal, area_marla,khewat_id,kh_khata_id,status  from jm_khasra_detail where khasra_id=:khasraId
                        """,
                        nativeQuery = true)
        Map<String,Object> getDataByKhasraId(String khasraId);
                       

        @Query(value = """
                        SELECT khasra_no AS khasrano, khasra_id AS khasraid FROM jm_khasra_detail where village_id=:villId AND kh_khata_id=:khasraId ORDER BY khasraid ASC
                        """, nativeQuery = true)
        List<Map<String, Object>> getKhasraByVillage(Long villId, String khasraId);

}
