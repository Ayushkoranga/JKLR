package org.bisag.JKRevenue.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmKhasraDetailRepository extends JpaRepository<JmKhasraDetail, String> {

    @Query(value = """
                        SELECT * FROM (
                        SELECT
                        khasra.khasra_id as id,
                        COALESCE(khewat.khewat_no, '') AS khewat_no,
                        COALESCE(khewat.old_khewat_no, '') AS old_khewat_no,
                        COALESCE(khewat.taraf_patti_nm, '') AS taraf_patti_nm,
                        COALESCE(khewat.owner_str, '') AS owner_str,
                        COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                        COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                        COALESCE(khata.khata_remarks, '') AS khata_remark,
                        COALESCE(khata.khata_no, '') AS khata_no,
                        COALESCE(khata.old_khata_no, '') AS old_khata_no,
                        COALESCE(khata.kast_str, '') AS kast_str,
                        COALESCE(khasra.khasra_no, '') AS khasra_no,
                        COALESCE(khasra.old_khasra_no, '') AS old_khasra_no,
                        COALESCE(khasra.khet_name, '') AS khet_name,
                        COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                        COALESCE(sdetail.area_marla::text, '') AS area_marla,
                        COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
                        COALESCE(string_agg(DISTINCT sdetail.soil_typ_id::text, ', '), '') AS soil_typ_id_list,
                        COALESCE(string_agg(DISTINCT irrtype.irr_name_e, ', '), '') AS irrigation_source,
                        COALESCE(string_agg(DISTINCT irrig.irr_typ_id::text, ', '), '') AS irr_typ_id_list,
                        COALESCE(string_agg(DISTINCT mutdtl.mut_no::text, ', '), '') AS mutation_no_list,
                        COALESCE(string_agg(DISTINCT muttype.mut_type_e, ', '), '') AS mutation_type_list,
                        khasra.khewat_id as khewatId,
                        khata.kh_khata_id as khataId,
                        COALESCE(khasra.status, '') AS status,
                        COALESCE(jmHis.owner_str, '') AS history_owner_str,
                        COALESCE(jmHis.kast_str, '') AS history_kast_str,
                        COALESCE(jmHis.khasra_no, '') AS history_khasra_no,
                        COALESCE(jmHis.khata_no, '') AS history_khata_no,
                        COALESCE(jmHis.khewat_no, '') AS history_khewat_no,
                        COALESCE(jmHis.area_marla::text, '') AS history_area_marla,
                        COALESCE(jmHis.area_kanal::text, '') AS history_area_kanal,
                        COALESCE(jmHis.mutation_type_list, '') AS history_mutation_type_list,
                        COALESCE(jmHis.mutation_no_list, '') AS history_mutation_no_list,
                        COALESCE(
                (
                    SELECT json_agg(
                        json_build_object(
                            'updatedDate', h.updated_date,
                            'updatedBy', h.updated_by_name,
                            'role', CASE
                                    WHEN reg.role ='PATWARI' THEN 'Maker'
                                    WHEN reg.role = 'NAIB TEHSILDAR' THEN 'Checker'
                                    WHEN reg.role = 'TEHSILDAR' THEN 'Approver'
                                    ELSE 'Unknown'
                                    END,
                            'village',reg.village,
                            'tehsil',reg.tehsil
                        )
                        ORDER BY h.id
                    )
                    FROM jamabandi_history h
                    LEFT JOIN registrations reg ON reg.id = h.updated_by
                    WHERE h.khasra_id = khasra.khasra_id
                    AND h.status IN (
                        'JAMABANDI_EDITED',
                        'JAMABANDI_VERIFIED',
                        'JAMABANDI_APPROVED',
                        'JAMABANDI_UNDER_VERIFICATION'
                    )
                    AND h.submission_type='JAMABANDI'
                ),
                '[]'::json
            ) AS action_list,
                        khewat.status as khewat_status,
                        COALESCE(khata.laggan_mall, 0) AS laggan_mall,
                        COALESCE(khata.laggan_siva, 0) AS laggan_siva
                        FROM jm_khasra_detail khasra
                        LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                        LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                        LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                        LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                        LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                        LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                        LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                        LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                        LEFT JOIN jamabandi_history jmHis
                        ON jmHis.khasra_id = khasra.khasra_id
                        AND jmHis.id = (
                        SELECT MIN(h.id)
                        FROM jamabandi_history h
                        WHERE h.khasra_id = khasra.khasra_id
                        )
                        WHERE  khasra.khewat_id=:khewatId AND khasra.sft_delete=1
                        AND (''=:khataId OR khasra.kh_khata_id=:khataId)
                        AND (''=:khasraId OR khasra.khasra_id=:khasraId)
                        AND (khasra.modification_status IS NULL OR khasra.modification_status = 'SUBMITTED')

                        AND (
                        :searchText IS NULL OR :searchText = '' OR
                        LOWER(CAST(khasra.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText))
                        )
                        GROUP BY
                        khasra.khewat_id,
                        khewat.khewat_no,
                        khewat.old_khewat_no,
                        khata.khata_no,
                        khewat.taraf_patti_nm,
                        khewat.owner_str,
                        khewat.khewat_remark,
                        khata.kast_str,
                        khasra.khasra_no,
                        khasra.old_khasra_no,
                        khasra.khet_name,
                        sdetail.area_kanal,
                        sdetail.area_marla,
                        khasra.khasra_id,
                        khata.kh_khata_id,
                        khata.laggan_mall,
                        khata.laggan_siva,
                        soiltyp.soil_name_e,
                        jmHis.owner_str,
                        jmHis.kast_str,
                        jmHis.khasra_no,
                        jmHis.khata_no,
                        jmHis.khewat_no,
                        jmHis.area_marla,
                        jmHis.area_kanal,
                        jmHis.mutation_type_list,
                        jmHis.mutation_no_list,
                        khewat.status

                        ORDER BY
                        NULLIF(regexp_replace(khewat.khewat_no, '[^0-9]', '', 'g'), '')::numeric,
                        khewat.khewat_no,
                        NULLIF(regexp_replace(khata.khata_no, '[^0-9]', '', 'g'), '')::numeric,
                        khata.khata_no,
                        NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                        khasra.khasra_no
                ) q
               """, nativeQuery = true)
    List<JamabandiSummaryDto> findAllJamabandi(
            @Param("searchText") String searchText,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraId") String khasraId,
            @Param("currentUser") String currentUser);

    @Query(value = """
            SELECT
            COUNT(*) AS total_count,
            COUNT(CASE WHEN status = 'JAMABANDI_VERIFIED' THEN 1 END) AS Verified_count,
            COUNT(CASE WHEN status = 'JAMABANDI_APPROVED' THEN 1 END) AS Approved_count,
            COUNT(CASE WHEN status = 'JAMABANDI_REJECTED' THEN 1 END) AS Rejected_count,
            COUNT(CASE WHEN status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') THEN 1 END) AS Edited_count,
            COUNT(CASE WHEN status = 'JAMABANDI_SUBMITTED' THEN 1 END) AS Submitted_count,
            COUNT(CASE WHEN status = 'JAMABANDI_RESUBMITTED' THEN 1 END) AS Resubmitted_count,
            COUNT(CASE WHEN status = 'JAMABANDI_CLARIFICATION_REQUIRED' THEN 1 END) AS Clarificationrequired_count,
            COUNT(CASE WHEN status = 'JAMABANDI_REOPENED' THEN 1 END) AS reopened

            FROM jm_khasra_detail where (:villages is null or village_id in (:villages)) AND sft_delete=1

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
                        khata.old_khata_no,
                        khata.kast_str,
                        khasra.khasra_no,
                        khasra.old_khasra_no,
                        khasra.khet_name,
                        khasra.area_kanal,
                        khasra.area_marla,
                            COALESCE(
                        json_agg(
                        DISTINCT jsonb_build_object(
                        'soil_id', sdetail.soil_typ_id,
                        'soildetid', sdetail.soil_id,
                        'area_kanal', sdetail.area_kanal,
                        'area_marla', sdetail.area_marla,
                        'area_sqft_marabba', sdetail.area_sqft_marabba
                        )
                            ) FILTER (WHERE sdetail.soil_id IS NOT NULL),
                                '[]'
                            ) AS soilJson,
                        COALESCE(
                        json_agg(
                        DISTINCT jsonb_build_object(
                        'mut_type', muttype.mut_id,
                        'mut_no', mutdtl.mut_no,
                        'mutdtl_id',mutdtl.mutdtl_id
                        )
                        ) FILTER (WHERE mutdtl.mut_no IS NOT NULL),
                        '[]'
                        ) AS mutJson,
                        string_agg(DISTINCT soiltyp.soil_name_e::text, ', ') AS qism_zameen,
                        string_agg(DISTINCT sdetail.soil_typ_id::text, ', ') AS soil_typ_id_list,
                        string_agg(DISTINCT irrtype.irr_name_e, ', ') AS irrigation_source,
                        string_agg(DISTINCT irrig.irr_typ_id::text, ', ') AS irr_typ_id_list,
                        string_agg(DISTINCT mutdtl.mut_no::text, ', ') AS mutation_no_list,
                        string_agg(DISTINCT muttype.mut_type_e, ', ') AS mutation_type_list,
                        string_agg(DISTINCT muttype.mut_id, ', ') AS mutdtl_id,
                        khasra.khewat_id as khewatId,
                        khata.kh_khata_id as khataId,
                        khasra.status,
                        khasra.master_error_id,
                        khasra.sub_error_id,
                        khasra.error_description,
                        COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                        COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                        COALESCE(khata.khata_remarks, '') AS khata_remark,
                        COALESCE(khata.laggan_mall, 0) AS laggan_mall,
                        COALESCE(khata.laggan_siva, 0) AS laggan_siva,
                        khasra.area_sqft_marabba as marabbaFoot
                        FROM jm_khasra_detail khasra
                        LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                        LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                        LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                        LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                        LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                        LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                        LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                        LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                        WHERE  khasra.khasra_id=:khasraId AND khasra.sft_delete=1

            GROUP BY
            khasra.khewat_id,
            khewat.khewat_no,
            khewat.old_khewat_no,
            khata.khata_no,
            khata.old_khata_no,
            khewat.taraf_patti_nm,
            khewat.owner_str,
            khata.kast_str,
            khasra.khasra_no,
            khasra.old_khasra_no,
            khasra.khet_name,
            khasra.area_kanal,
            khasra.area_marla,
            khasra.khasra_id,
            khata.kh_khata_id,
            khewat.khewat_remark
            ORDER BY khewat.khewat_no ASC, khasra.khasra_no
                            """, nativeQuery = true)
    JamabandiSummaryDto findJamabandiByKhasraId(String khasraId);

    List<JmKhasraDetail> findAllByKhKhataId(String khKhataId);

    @Query(value = """
            select khasra_id , khasra_no , area_kanal, area_marla,khewat_id,kh_khata_id,status,master_error_id,sub_error_id,error_description,khasra_remark  from jm_khasra_detail where khasra_id=:khasraId AND sft_delete=1
            """, nativeQuery = true)
    Map<String, Object> getDataByKhasraId(String khasraId);

    @Query(value = """
            SELECT khasra_no AS khasrano, khasra_id AS khasraid FROM jm_khasra_detail where village_id=:villId AND kh_khata_id=:khasraId AND sft_delete=1 ORDER BY khasraid ASC
            """, nativeQuery = true)
    List<Map<String, Object>> getKhasraByVillage(Long villId, String khasraId);

    @Query(value = """
            SELECT EXISTS (SELECT 1 FROM jm_khasra_detail  WHERE village_id =:villageId and trim(khasra_no)=:khasraNo AND sft_delete=1)
            """, nativeQuery = true)
    boolean checkKhasraInVillage(BigDecimal villageId, String khasraNo);

    @Query(value = """
            SELECT khasra_id FROM jm_khasra_detail WHERE khewat_id =:khewatId and (:khataId = '' or kh_khata_id=:khataId) AND sft_delete=1
             """, nativeQuery = true)
    List<Map<String, Object>> getDataByKhewatId(String khewatId, String khataId);

    @Query(value = """
                    SELECT MAX( NULLIF(
                regexp_replace(split_part(khasra_no, '/', 1), '[^0-9.]', '', 'g'),
                ''
            )::numeric) AS max_khasra
                    FROM jm_khasra_detail
                    WHERE village_id =:villId AND sft_delete=1;
                                    """, nativeQuery = true)
    Long getMaxKhasra(Long villId);

    @Query(value = """
                        SELECT * FROM (
                        SELECT
                        khasra.khasra_id as id,
                        COALESCE(khewat.khewat_no, '') AS khewat_no,
                        COALESCE(khewat.old_khewat_no, '') AS old_khewat_no,
                        COALESCE(khewat.taraf_patti_nm, '') AS taraf_patti_nm,
                        COALESCE(khewat.owner_str, '') AS owner_str,
                        COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                        COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                        COALESCE(khata.khata_remarks, '') AS khata_remark,
                        COALESCE(khata.khata_no, '') AS khata_no,
                        COALESCE(khata.old_khata_no, '') AS old_khata_no,
                        COALESCE(khata.kast_str, '') AS kast_str,
                        COALESCE(khasra.khasra_no, '') AS khasra_no,
                        COALESCE(khasra.old_khasra_no, '') AS old_khasra_no,
                        COALESCE(khasra.khet_name, '') AS khet_name,
                        COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                        COALESCE(sdetail.area_marla::text, '') AS area_marla,
                        COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
                        COALESCE(string_agg(DISTINCT sdetail.soil_typ_id::text, ', '), '') AS soil_typ_id_list,
                        COALESCE(string_agg(DISTINCT irrtype.irr_name_e, ', '), '') AS irrigation_source,
                        COALESCE(string_agg(DISTINCT irrig.irr_typ_id::text, ', '), '') AS irr_typ_id_list,
                        COALESCE(string_agg(DISTINCT mutdtl.mut_no::text, ', '), '') AS mutation_no_list,
                        COALESCE(string_agg(DISTINCT muttype.mut_type_e, ', '), '') AS mutation_type_list,
                        khasra.khewat_id as khewatId,
                        khata.kh_khata_id as khataId,
                        COALESCE(khasra.status, '') AS status,
                        COALESCE(jmHis.owner_str, '') AS history_owner_str,
                        COALESCE(jmHis.kast_str, '') AS history_kast_str,
                        COALESCE(jmHis.khasra_no, '') AS history_khasra_no,
                        COALESCE(jmHis.khata_no, '') AS history_khata_no,
                        COALESCE(jmHis.khewat_no, '') AS history_khewat_no,
                        COALESCE(jmHis.area_marla::text, '') AS history_area_marla,
                        COALESCE(jmHis.area_kanal::text, '') AS history_area_kanal,
                        COALESCE(jmHis.mutation_type_list, '') AS history_mutation_type_list,
                        COALESCE(jmHis.mutation_no_list, '') AS history_mutation_no_list,
                        COALESCE(khata.laggan_mall::text, '0') AS laggan_mall,
                        COALESCE(khata.laggan_siva::text, '0') AS laggan_siva,
                        COALESCE(
                            (
                                SELECT json_agg(
                                    json_build_object(
                                        'updatedDate', h.updated_date,
                                        'updatedBy', h.updated_by_name,
                                        'role', CASE
                                    WHEN reg.role ='PATWARI' THEN 'Maker'
                                    WHEN reg.role = 'NAIB TEHSILDAR' THEN 'Checker'
                                    WHEN reg.role = 'TEHSILDAR' THEN 'Approver'
                                    ELSE 'Unknown'
                                    END,
                                    'village',reg.village,
                                    'tehsil',reg.tehsil
                                )
                                ORDER BY h.id
                            )
                            FROM jamabandi_history h
                    LEFT JOIN registrations reg ON reg.id = h.updated_by
                    WHERE h.khasra_id = khasra.khasra_id
                    AND h.status IN (
                        'JAMABANDI_EDITED',
                        'JAMABANDI_VERIFIED',
                        'JAMABANDI_APPROVED',
                        'JAMABANDI_UNDER_VERIFICATION'
                    )
                ),
                '[]'::json
            ) AS action_list,
                        khewat.status as khewat_status,
                        khata.laggan_mall,
                        khata.laggan_siva
                        FROM jm_khasra_detail khasra
                        LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                        LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                        LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                        LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                        LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                        LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                        LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                        LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                        LEFT JOIN jamabandi_history jmHis
                        ON jmHis.khasra_id = khasra.khasra_id
                        AND jmHis.id = (
                        SELECT MIN(h.id)
                        FROM jamabandi_history h
                        WHERE h.khasra_id = khasra.khasra_id
                        )
                        WHERE
                (:status IS NULL OR khasra.status IN (:status))
            AND khasra.sft_delete=1
            AND (:villageId IS NULL OR khasra.village_id IN (:villageId))
            AND (khasra.modification_status IS NULL OR khasra.modification_status = 'SUBMITTED')


            AND ('' = :khewatId OR khasra.khewat_id = :khewatId)
            AND ('' = :khataId OR khasra.kh_khata_id = :khataId)
            AND ('' = :khasraId OR khasra.khasra_id = :khasraId)

            AND (
                :searchText IS NULL OR :searchText = '' OR
                LOWER(CAST(khasra.khasra_id AS TEXT))
                LIKE LOWER(CONCAT('%', :searchText, '%'))
            )
                        AND (
                        :searchText IS NULL OR :searchText = '' OR
                        LOWER(CAST(khasra.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText))
                        )
                        GROUP BY
                        khasra.khewat_id,
                        khewat.khewat_no,
                        khewat.old_khewat_no,
                        khata.khata_no,
                        khewat.taraf_patti_nm,
                        khewat.owner_str,
                        khewat.khewat_remark,
                        khata.kast_str,
                        khasra.khasra_no,
                        khasra.old_khasra_no,
                        khasra.khet_name,
                        sdetail.area_kanal,
                        sdetail.area_marla,
                        khasra.khasra_id,
                        khata.kh_khata_id,
                        soiltyp.soil_name_e,
                        jmHis.owner_str,
                        jmHis.kast_str,
                        jmHis.khasra_no,
                        jmHis.khata_no,
                        jmHis.khewat_no,
                        jmHis.area_marla,
                        jmHis.area_kanal,
                        jmHis.mutation_type_list,
                        jmHis.mutation_no_list,
                        khewat.status
                ) q
               """, countQuery = """
            SELECT COUNT(DISTINCT khasra.khasra_id)
            FROM jm_khasra_detail khasra
            LEFT JOIN jm_khewat_detail khewat
                ON khasra.khewat_id = khewat.khewat_id
            LEFT JOIN jm_khewat_khata khata
                ON khasra.kh_khata_id = khata.kh_khata_id
            LEFT JOIN jm_soil_detail sdetail
                ON khasra.khasra_id = sdetail.khasra_id
            LEFT JOIN jm_irrigation_detail irrig
                ON khasra.khasra_id = irrig.khasra_id
            LEFT JOIN jm_mutation_detail mutdtl
                ON khasra.khasra_id = mutdtl.khasra_id
            WHERE
            (:status IS NULL OR khasra.status IN (:status))
            AND khasra.sft_delete=1
            AND (:villageId IS NULL OR khasra.village_id IN (:villageId))
            AND (khasra.modification_status IS NULL OR khasra.modification_status = 'SUBMITTED')
            AND ('' = :khewatId OR khasra.khewat_id = :khewatId)
            AND ('' = :khataId OR khasra.kh_khata_id = :khataId)
            AND ('' = :khasraId OR khasra.khasra_id = :khasraId)

            AND (
                :searchText IS NULL OR :searchText = '' OR
                LOWER(CAST(khasra.khasra_id AS TEXT))
                LIKE LOWER(CONCAT('%', :searchText, '%'))
            )
            """, nativeQuery = true)
    Page<JamabandiSummaryDto> findAllJamabandiByStatus(
            @Param("status") List<String> statusList,
            @Param("villageId") List<Long> villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraId") String khasraId,
            @Param("searchText") String searchText,
            @Param("currentUser") String currentUser,
            PageRequest pageable);

    @Query(value = """
            WITH dist_agg AS (
                SELECT
                    dist_id,

                    SUM(COALESCE(total_submitted, 0))        AS submitted,
                    SUM(COALESCE(edited_khasras, 0))         AS edited,
                    SUM(COALESCE(pending_checker, 0))        AS checker,
                    SUM(COALESCE(pending_approver, 0))       AS approver,
                    SUM(COALESCE(total_resubmitted, 0))      AS resubmitted,
                    SUM(COALESCE(total_approved_freezed, 0)) AS approved,
                    SUM(COALESCE(total_rejected, 0))         AS rejected
                FROM vw_jamabandi_village_base
                GROUP BY dist_id
            )
            SELECT
                COUNT(*) AS total_districts,

                COUNT(*) FILTER (
                    WHERE (approved + rejected + edited + checker + approver + resubmitted) > 0
                ) AS initiated_districts,

                COUNT(*) FILTER (
                    WHERE submitted = 0
                    AND edited = 0
                    AND checker = 0
                    AND approver = 0
                    AND resubmitted = 0
                    AND (approved + rejected) > 0
                ) AS completed_districts
            FROM dist_agg
            """, nativeQuery = true)
    Map<String, Object> getDistrictLevelCounts();

    @Query(value = """
                WITH teh_agg AS (
                    SELECT
                        dist_id,
                        teh_id,

                        SUM(COALESCE(total_submitted, 0))        AS submitted,
                        SUM(COALESCE(edited_khasras, 0))         AS edited,
                        SUM(COALESCE(pending_checker, 0))        AS checker,
                        SUM(COALESCE(pending_approver, 0))       AS approver,
                        SUM(COALESCE(total_resubmitted, 0))      AS resubmitted,
                        SUM(COALESCE(total_approved_freezed, 0)) AS approved,
                        SUM(COALESCE(total_rejected, 0))         AS rejected
                    FROM vw_jamabandi_village_base
                    WHERE (:districtId IS NULL OR dist_id = :districtId)
                    GROUP BY dist_id, teh_id
                )
                SELECT
                    COUNT(*) AS total_tehsils,
                    COUNT(*) FILTER (
                        WHERE (approved + rejected + edited + checker + approver + resubmitted) > 0
                    ) AS initiated_tehsils,
                    COUNT(*) FILTER (
                        WHERE submitted = 0
                        AND edited = 0
                        AND checker = 0
                        AND approver = 0
                        AND resubmitted = 0
                        AND (approved + rejected) > 0
                    ) AS completed_tehsils
                FROM teh_agg
            """, nativeQuery = true)
    Map<String, Object> getTehsilLevelCounts(@Param("districtId") Long districtId);

    @Query(value = """
                WITH village_base AS (
                    SELECT
                        dist_id,
                        teh_id,
                        vill_id,

                        COALESCE(total_submitted, 0)        AS submitted,
                        COALESCE(edited_khasras, 0)         AS edited,
                        COALESCE(pending_checker, 0)        AS checker,
                        COALESCE(pending_approver, 0)       AS approver,
                        COALESCE(total_resubmitted, 0)      AS resubmitted,
                        COALESCE(total_approved_freezed, 0) AS approved,
                        COALESCE(total_rejected, 0)         AS rejected
                    FROM vw_jamabandi_village_base
                    WHERE (:districtId IS NULL OR dist_id = :districtId)
                    AND (:tehsilId  IS NULL OR teh_id  = :tehsilId)
                )
                SELECT
                    COUNT(*) AS total_villages,

                    COUNT(*) FILTER (
                        WHERE (approved + rejected + edited + checker + approver + resubmitted) > 0
                    ) AS initiated_villages,

                    COUNT(*) FILTER (
                        WHERE submitted = 0
                        AND edited = 0
                        AND checker = 0
                        AND approver = 0
                        AND resubmitted = 0
                        AND (approved + rejected) > 0
                    ) AS completed_villages
                FROM village_base
            """, nativeQuery = true)
    Map<String, Object> getVillageLevelCounts(
            @Param("districtId") Long districtId,
            @Param("tehsilId") Long tehsilId);

    @Query(value = """
                        SELECT NOT EXISTS (
                SELECT 1
                FROM jm_khasra_detail
                WHERE khewat_id =:khewatId AND sft_delete=1
                  AND status IS DISTINCT FROM 'JAMABANDI_APPROVED'
            )
                        """, nativeQuery = true)
    boolean isAllKhasraApprovedInKhewat(String khewatId);

    // Jamabandi Summary Query for export to excel
    @Query(value = """
                SELECT * FROM (
                    SELECT
                        khasra.khasra_id as id,
                        COALESCE(khewat.khewat_no, '') AS khewat_no,
                        COALESCE(khewat.old_khewat_no, '') AS old_khewat_no,
                        COALESCE(khewat.taraf_patti_nm, '') AS taraf_patti_nm,
                        COALESCE(khewat.owner_str, '') AS owner_str,
                        COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                        COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                        COALESCE(khata.khata_remarks, '') AS khata_remark,
                        COALESCE(khata.khata_no, '') AS khata_no,
                        COALESCE(khata.old_khata_no, '') AS old_khata_no,
                        COALESCE(khata.kast_str, '') AS kast_str,
                        COALESCE(khasra.khasra_no, '') AS khasra_no,
                        COALESCE(khasra.old_khasra_no, '') AS old_khasra_no,
                        COALESCE(khasra.khet_name, '') AS khet_name,
                        COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                        COALESCE(sdetail.area_marla::text, '') AS area_marla,
                        COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
                        COALESCE(string_agg(DISTINCT sdetail.soil_typ_id::text, ', '), '') AS soil_typ_id_list,
                        COALESCE(string_agg(DISTINCT irrtype.irr_name_e, ', '), '') AS irrigation_source,
                        COALESCE(string_agg(DISTINCT irrig.irr_typ_id::text, ', '), '') AS irr_typ_id_list,
                        COALESCE(string_agg(DISTINCT mutdtl.mut_no::text, ', '), '') AS mutation_no_list,
                        COALESCE(string_agg(DISTINCT muttype.mut_type_e, ', '), '') AS mutation_type_list,
                        khasra.khewat_id as khewatId,
                        khata.kh_khata_id as khataId,
                        COALESCE(khasra.status, '') AS status,
                        COALESCE(jmHis.owner_str, '') AS history_owner_str,
                        COALESCE(jmHis.kast_str, '') AS history_kast_str,
                        COALESCE(jmHis.khasra_no, '') AS history_khasra_no,
                        COALESCE(jmHis.khata_no, '') AS history_khata_no,
                        COALESCE(jmHis.khewat_no, '') AS history_khewat_no,
                        COALESCE(jmHis.area_marla::text, '') AS history_area_marla,
                        COALESCE(jmHis.area_kanal::text, '') AS history_area_kanal,
                        COALESCE(jmHis.mutation_type_list, '') AS history_mutation_type_list,
                        COALESCE(jmHis.mutation_no_list, '') AS history_mutation_no_list,
                        COALESCE(
                            (
                                SELECT json_agg(
                                    json_build_object(
                                        'updatedDate', h.updated_date,
                                        'updatedBy', reg.name,
                                        'role', CASE
                                            WHEN reg.role ='PATWARI' THEN 'Maker'
                                            WHEN reg.role = 'NAIB TEHSILDAR' THEN 'Checker'
                                            WHEN reg.role = 'TEHSILDAR' THEN 'Approver'
                                            ELSE 'Unknown'
                                        END,
                                        'village', reg.village,
                                        'tehsil', reg.tehsil
                                    )
                                    ORDER BY h.id
                                )
                                FROM jamabandi_history h
                                LEFT JOIN registrations reg ON reg.id = h.updated_by
                                WHERE h.khasra_id = khasra.khasra_id
                                AND h.status IN (
                                    'JAMABANDI_EDITED',
                                    'JAMABANDI_VERIFIED',
                                    'JAMABANDI_APPROVED',
                                    'JAMABANDI_UNDER_VERIFICATION'
                                )
                            ),
                            '[]'::json
                        ) AS action_list,
                        khewat.status as khewat_status
                    FROM jm_khasra_detail khasra
                    LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                    LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                    LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                    LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                    LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                    LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                    LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                    LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
                    LEFT JOIN jamabandi_history jmHis
                        ON jmHis.khasra_id = khasra.khasra_id
                        AND jmHis.id = (
                            SELECT MIN(h.id)
                            FROM jamabandi_history h
                            WHERE h.khasra_id = khasra.khasra_id
                        )
                    WHERE
                        khewat.village_id = :villId AND khasra.sft_delete=1
                        AND (:khewatId IS NULL OR :khewatId = '' OR khasra.khewat_id = :khewatId)
                        AND (:khataId  IS NULL OR :khataId  = '' OR khasra.kh_khata_id = :khataId)
                        AND (:khasraId IS NULL OR :khasraId = '' OR khasra.khasra_id = :khasraId)
                        AND (khasra.modification_status IS NULL OR khasra.modification_status = 'SUBMITTED' OR (khasra.modification_status = 'DRAFT' AND khasra.modification_created_by = :currentUser))

                        AND (
                            :searchText IS NULL OR :searchText = '' OR
                            LOWER(CAST(khasra.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText))
                        )
                    GROUP BY
                        khasra.khewat_id,
                        khewat.khewat_no,
                        khewat.old_khewat_no,
                        khata.khata_no,
                        khewat.taraf_patti_nm,
                        khewat.owner_str,
                        khewat.khewat_remark,
                        khata.kast_str,
                        khasra.khasra_no,
                        khasra.old_khasra_no,
                        khasra.khet_name,
                        sdetail.area_kanal,
                        sdetail.area_marla,
                        khasra.khasra_id,
                        khata.kh_khata_id,
                        soiltyp.soil_name_e,
                        jmHis.owner_str,
                        jmHis.kast_str,
                        jmHis.khasra_no,
                        jmHis.khata_no,
                        jmHis.khewat_no,
                        jmHis.area_marla,
                        jmHis.area_kanal,
                        jmHis.mutation_type_list,
                        jmHis.mutation_no_list,
                        khewat.status

                    ORDER BY
                        NULLIF(regexp_replace(khewat.khewat_no, '[^0-9]', '', 'g'), '')::numeric,
                        khewat.khewat_no,
                        NULLIF(regexp_replace(khata.khata_no, '[^0-9]', '', 'g'), '')::numeric,
                        khata.khata_no,
                        NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                        khasra.khasra_no
                ) q
            """, nativeQuery = true)
    List<JamabandiSummaryDto> exportJamabandiByVillage(
            @Param("searchText") String searchText,
            @Param("villId") Long villId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraId") String khasraId,
            @Param("currentUser") String currentUser);

    @Query(value = """
                     SELECT NOT EXISTS (
            SELECT 1
            FROM jm_khasra_detail
            WHERE village_id =:villId AND sft_delete=1
              AND status IS DISTINCT FROM 'JAMABANDI_APPROVED')
                    """, nativeQuery = true)
    boolean getIsVillageFreezed(long villId);

    // @Query(value = """
    // SELECT
    // khasra_id AS "khasraId",
    // khasra_no AS "khasraNo",
    // khet_name AS "khetName",
    // area_kanal AS "areaKanal",
    // area_marla AS "areaMarla",
    // khasra_remark AS "khasraRemark"
    // FROM jm_khasra_detail
    // WHERE village_id = :villageId
    // AND khewat_id = :khewatId
    // AND kh_khata_id = :khataId
    // ORDER BY NULLIF(regexp_replace(khasra_no, '[^0-9]', '', 'g'), '')::numeric
    // LIMIT :limit OFFSET :offset
    // """, nativeQuery = true)
    // List<Map<String, Object>> getKhasraByKhataPaginated(
    // @Param("villageId") Long villageId,
    // @Param("khewatId") String khewatId,
    // @Param("khataId") String khataId,
    // @Param("limit") int limit,
    // @Param("offset") int offset
    // );

    // @Query(value = """
    // SELECT
    // khasra.khasra_id AS "khasraId",
    // khasra.khasra_no AS "khasraNo",
    // khasra.khet_name AS "khetName",
    // COALESCE(soiltyp.soil_name_e, '') AS "qism_zameen",
    // COALESCE(sdetail.area_kanal::text, '0') AS "areaKanal",
    // COALESCE(sdetail.area_marla::text, '0') AS "areaMarla",
    // COALESCE(khasra.khasra_remark, '') AS "khasraRemark"
    // FROM jm_khasra_detail khasra
    // LEFT JOIN jm_soil_detail sdetail ON sdetail.khasra_id = khasra.khasra_id
    // LEFT JOIN jk_soil_typ soiltyp ON soiltyp.soil_id = sdetail.soil_typ_id
    // WHERE khasra.village_id = :villageId
    // AND khasra.khewat_id = :khewatId
    // AND khasra.kh_khata_id = :khataId
    // ORDER BY NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'),
    // '')::numeric,
    // khasra.khasra_no
    // LIMIT :limit OFFSET :offset
    // """, nativeQuery = true)
    // List<Map<String, Object>> getKhasraByKhataPaginated(
    // @Param("villageId") Long villageId,
    // @Param("khewatId") String khewatId,
    // @Param("khataId") String khataId,
    // @Param("limit") int limit,
    // @Param("offset") int offset);

    // @Query(value = """
    // SELECT
    // khasra.khasra_id AS "khasraId",
    // khasra.khasra_no AS "khasraNo",
    // khasra.khet_name AS "khetName",

    // -- Soil
    // COALESCE(soiltyp.soil_name_e, '') AS "qism_zameen",
    // COALESCE(sdetail.area_kanal::text, '0') AS "areaKanal",
    // COALESCE(sdetail.area_marla::text, '0') AS "areaMarla",

    // -- Mutation
    // COALESCE(mutdtl.mut_no, '') AS "mutNo",
    // COALESCE(mutdtl.mut_type, '') AS "mutType",
    // COALESCE(muttyp.mut_type_e, '') AS "mutTypeName"

    // FROM jm_khasra_detail khasra
    // LEFT JOIN jm_soil_detail sdetail ON sdetail.khasra_id = khasra.khasra_id
    // LEFT JOIN jk_soil_typ soiltyp ON soiltyp.soil_id = sdetail.soil_typ_id

    // LEFT JOIN jm_mutation_detail mutdtl ON mutdtl.khasra_id = khasra.khasra_id
    // LEFT JOIN jk_mutation muttyp ON muttyp.mut_id::text = mutdtl.mut_type

    // WHERE khasra.village_id = :villageId
    // AND khasra.khewat_id = :khewatId
    // AND khasra.kh_khata_id = :khataId

    // ORDER BY
    // NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
    // khasra.khasra_no
    // LIMIT :limit OFFSET :offset
    // """, nativeQuery = true)
    // List<Map<String, Object>> getKhasraByKhataPaginated(
    // @Param("villageId") Long villageId,
    // @Param("khewatId") String khewatId,
    // @Param("khataId") String khataId,
    // @Param("limit") int limit,
    // @Param("offset") int offset);

    @Query(value = """
                SELECT
                    khasra.khasra_id AS "khasraId",
                    khasra.khasra_no AS "khasraNo",
                    khasra.khet_name AS "khetName",

                    -- Soil
                    COALESCE(soiltyp.soil_name_e, '') AS "qism_zameen",
                    COALESCE(sdetail.area_kanal::text, '0') AS "areaKanal",
                    COALESCE(sdetail.area_marla::text, '0') AS "areaMarla",

                    -- Mutation
                    COALESCE(mutdtl.mut_no, '') AS "mutNo",
                    COALESCE(mutdtl.mut_type, '') AS "mutType",
                    COALESCE(muttyp.mut_type_e, '') AS "mutTypeName"

                FROM jm_khasra_detail khasra
                LEFT JOIN jm_soil_detail sdetail
                    ON sdetail.khasra_id = khasra.khasra_id
                LEFT JOIN jk_soil_typ soiltyp
                    ON soiltyp.soil_id = sdetail.soil_typ_id

                LEFT JOIN jm_mutation_detail mutdtl
                    ON mutdtl.khasra_id = khasra.khasra_id
                LEFT JOIN jk_mutation muttyp
                    ON muttyp.mut_id::text = mutdtl.mut_type

                WHERE khasra.village_id = :villageId
                AND khasra.khewat_id = :khewatId
                AND khasra.kh_khata_id = :khataId
                AND COALESCE(khasra.sft_delete, 1) = 1

                ORDER BY
                    NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                    khasra.khasra_no
                LIMIT :limit OFFSET :offset
            """, nativeQuery = true)
    List<Map<String, Object>> getKhasraByKhataPaginated(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query(value = """
                SELECT COUNT(*)
                FROM jm_khasra_detail
                WHERE village_id = :villageId
                AND khewat_id = :khewatId
                AND kh_khata_id = :khataId
                AND COALESCE(sft_delete, 1) = 1
            """, nativeQuery = true)
    Long countKhasraByKhata(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId);

    @Query(value = """
            SELECT khasra_id  FROM jm_khasra_detail
            WHERE khasra_id LIKE 'DI%'
            ORDER BY SUBSTRING(khasra_id, 3)::BIGINT DESC
            LIMIT 1;
                    """, nativeQuery = true)
    String findMaxKhasraId();

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM jm_khasra_detail
                WHERE village_id = :villageId
                AND khewat_id = :khewatId
                AND kh_khata_id = :khataId
                AND trim(khasra_no) = trim(:khasraNo)
                AND COALESCE(sft_delete, 1) = 1
            )
            """, nativeQuery = true)
    boolean checkKhasraInKhata(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraNo") String khasraNo);

    @Modifying
    @Query(value = """
            UPDATE jm_khasra_detail
            SET sft_delete = 0
            WHERE village_id = :villageId
            AND khewat_id = :khewatId
            """, nativeQuery = true)
    void deleteByVillageIdAndKhewatId(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE jm_khasra_detail
            SET sft_delete = 0
            WHERE village_id = :villageId
            AND khewat_id = :khewatId
            AND kh_khata_id = :khataId
            """, nativeQuery = true)
    void deleteByVillageIdAndKhewatIdAndKhataId(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId);

    @Query(value = """
            SELECT EXISTS(
                SELECT 1
                FROM jm_khasra_detail
                WHERE village_id = :villageId
                AND khewat_id = :khewatId
                AND kh_khata_id = :khataId
                AND khasra_id = :khasraId
                AND COALESCE(sft_delete, 1) = 1
            )
            """, nativeQuery = true)
    boolean existsKhasraForDelete(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraId") String khasraId);

    @Modifying
    @Query(value = """
            UPDATE jm_khasra_detail
            SET sft_delete = 0
            WHERE village_id = :villageId
            AND khewat_id = :khewatId
            AND kh_khata_id = :khataId
            AND khasra_id = :khasraId
            AND COALESCE(sft_delete, 1) = 1
            """, nativeQuery = true)
    int deleteKhasraSecure(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraId") String khasraId);

    @Query(value = """
                SELECT
                    kd.khasra_id AS "khasraId",
                    kd.khasra_no AS "khasraNo"
                FROM jm_khasra_detail kd
                LEFT JOIN jm_khewat_khata kk
                ON TRIM(kd.kh_khata_id) = TRIM(kk.kh_khata_id)
                AND kd.village_id  = kk.village_id
                AND kd.khewat_id   = kk.khewat_id
                WHERE kd.village_id = :villageId
                AND kd.khewat_id  = :khewatId
                AND kd.kh_khata_id IS NOT NULL
                AND TRIM(kd.kh_khata_id) <> ''
                AND kk.kh_khata_id IS NULL
                ORDER BY NULLIF(regexp_replace(kd.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                        kd.khasra_no
            """, nativeQuery = true)
    List<Map<String, Object>> getKhasraByVillageandKhewat(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId);

    @Modifying
    @Query(value = """
                UPDATE jm_khasra_detail
                SET
                    kh_khata_id = :khataId,
                    update_by = :updateBy,
                    update_date = NOW()
                WHERE village_id = :villageId
                AND khewat_id = :khewatId
                AND khasra_id IN (:khasraIds)
            """, nativeQuery = true)
    int mapKhasraToKhata(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraIds") List<String> khasraIds,
            @Param("updateBy") String updateBy);

    @Modifying
    @Query(value = """
                UPDATE jm_khasra_detail
                SET
                    khewat_id = :khewatId,
                    update_by = :updateBy,
                    update_date = NOW()
                WHERE village_id = :villageId
                AND kh_khata_id IN (:khataIds)
            """, nativeQuery = true)
    int updateKhewatIdInKhasraByKhataIds(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId,
            @Param("khataIds") List<String> khataIds,
            @Param("updateBy") String updateBy);

    @Query(value = """
                SELECT
                    COUNT(DISTINCT kd.khewat_id)   AS total_khewat,
                    COUNT(DISTINCT kd.kh_khata_id) AS total_khata,
                    COUNT(DISTINCT kd.khasra_id)   AS total_khasra
                FROM jm_khasra_detail kd
                WHERE kd.village_id = :villageId
                AND COALESCE(kd.sft_delete, 1) = 1
            """, nativeQuery = true)
    Map<String, Object> getVillageKhewatKhataKhasraCount(
            @Param("villageId") Long villageId);

    @Query(value = """
                     SELECT * FROM (
                     SELECT
                     khasra.khasra_id as id,
                     COALESCE(khewat.khewat_no, '') AS khewat_no,
                     COALESCE(khewat.old_khewat_no, '') AS old_khewat_no,
                     COALESCE(khewat.taraf_patti_nm, '') AS taraf_patti_nm,
                     COALESCE(khewat.owner_str, '') AS owner_str,
                     COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                     COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                     COALESCE(khata.khata_remarks, '') AS khata_remark,
                     COALESCE(khata.khata_no, '') AS khata_no,
                     COALESCE(khata.old_khata_no, '') AS old_khata_no,
                     COALESCE(khata.kast_str, '') AS kast_str,
                     COALESCE(khasra.khasra_no, '') AS khasra_no,
                     COALESCE(khasra.old_khasra_no, '') AS old_khasra_no,
                     COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                     COALESCE(sdetail.area_marla::text, '') AS area_marla,
                     COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
                     COALESCE(string_agg(DISTINCT sdetail.soil_typ_id::text, ', '), '') AS soil_typ_id_list,
                     COALESCE(string_agg(DISTINCT irrtype.irr_name_e, ', '), '') AS irrigation_source,
                     COALESCE(string_agg(DISTINCT irrig.irr_typ_id::text, ', '), '') AS irr_typ_id_list,
                     COALESCE(string_agg(DISTINCT mutdtl.mut_no::text, ', '), '') AS mutation_no_list,
                     COALESCE(string_agg(DISTINCT muttype.mut_type_e, ', '), '') AS mutation_type_list,
                     COALESCE(khata.laggan_mall, 0) AS laggan_mall,
                     COALESCE(khata.laggan_siva, 0) AS laggan_siva
                     FROM jm_khasra_detail khasra
                     LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                     LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                     LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                     LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                     LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                     LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                     LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                     LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id

                     WHERE khasra.sft_delete = 1 AND khasra.khasra_id = :khasraId

                     GROUP BY
                     khasra.khewat_id,
                     khewat.khewat_no,
                     khewat.old_khewat_no,
                     khata.khata_no,
                     khewat.taraf_patti_nm,
                     khewat.owner_str,
                     khewat.khewat_remark,
                     khata.kast_str,
                     khasra.khasra_no,
                     khasra.old_khasra_no,
                     sdetail.area_kanal,
                     sdetail.area_marla,
                     khasra.khasra_id,
                     khata.kh_khata_id,
                     khata.laggan_mall,
                     khata.laggan_siva,
                     soiltyp.soil_name_e

                     ORDER BY
                     NULLIF(regexp_replace(khewat.khewat_no, '[^0-9]', '', 'g'), '')::numeric,
                     khewat.khewat_no,
                     NULLIF(regexp_replace(khata.khata_no, '[^0-9]', '', 'g'), '')::numeric,
                     khata.khata_no,
                     NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                     khasra.khasra_no
             ) q
            """, nativeQuery = true)
    List<Map<String, Object>> findJamabandiForIntegration(
            String khasraId);

    @Query(value = """
            SELECT
            khasra.khasra_id as id,
            COALESCE(khewat.khewat_no, '') AS khewat_no,
            COALESCE(khewat.owner_str, '') AS owner_name,
            COALESCE(khasra.khasra_remark, '') AS remarks,
            COALESCE(khata.khata_no, '') AS khata_no,
            COALESCE(khata.kast_str, '') AS cultivator_name,
            COALESCE(khasra.khasra_no, '') AS khasra_no

            FROM jm_khasra_detail khasra
            LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
            LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id

            WHERE khasra.sft_delete = 1
            AND khasra.khewat_id = :khewatId
            AND (:khataId IS NULL OR :khataId = '' OR khasra.kh_khata_id = :khataId)
            AND (:khasraId IS NULL OR :khasraId = '' OR khasra.khasra_id = :khasraId)

            ORDER BY
            NULLIF(regexp_replace(khewat.khewat_no, '[^0-9]', '', 'g'), '')::numeric,
            khewat.khewat_no,
            NULLIF(regexp_replace(khata.khata_no, '[^0-9]', '', 'g'), '')::numeric,
            khata.khata_no,
            NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
            khasra.khasra_no
            """, nativeQuery = true)
    List<Map<String, Object>> getAuditLogs(
            String khewatId,
            String khataId,
            String khasraId);

    @Query(value = """
                SELECT khasra_id
                FROM jm_khasra_detail
                WHERE khewat_id IN (:khewatIds)
            """, nativeQuery = true)
    List<String> findKhasraByKhewatIds(@Param("khewatIds") List<String> khewatIds);

    @Query(value = """
                SELECT khasra_id
                FROM jm_khasra_detail
                WHERE kh_khata_id IN (:khataIds)
            """, nativeQuery = true)
    List<String> findKhasraByKhataIds(@Param("khataIds") List<String> khataIds);

    @Query(value = """
                     SELECT * FROM (
                     SELECT
                     khasra.khasra_id as id,
                     COALESCE(khewat.khewat_no, '') AS khewat_no,
                     COALESCE(khewat.old_khewat_no, '') AS old_khewat_no,
                     COALESCE(khewat.taraf_patti_nm, '') AS taraf_patti_nm,
                     COALESCE(khewat.owner_str, '') AS owner_str,
                     COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                     COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                     COALESCE(khata.khata_remarks, '') AS khata_remark,
                     COALESCE(khata.khata_no, '') AS khata_no,
                     COALESCE(khata.old_khata_no, '') AS old_khata_no,
                     COALESCE(khata.kast_str, '') AS kast_str,
                     COALESCE(khasra.khasra_no, '') AS khasra_no,
                     COALESCE(khasra.old_khasra_no, '') AS old_khasra_no,
                     COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                     COALESCE(sdetail.area_marla::text, '') AS area_marla,
                     COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
                     COALESCE(string_agg(DISTINCT sdetail.soil_typ_id::text, ', '), '') AS soil_typ_id_list,
                     COALESCE(string_agg(DISTINCT irrtype.irr_name_e, ', '), '') AS irrigation_source,
                     COALESCE(string_agg(DISTINCT irrig.irr_typ_id::text, ', '), '') AS irr_typ_id_list,
                     COALESCE(string_agg(DISTINCT mutdtl.mut_no::text, ', '), '') AS mutation_no_list,
                     COALESCE(string_agg(DISTINCT muttype.mut_type_e, ', '), '') AS mutation_type_list,
                     COALESCE(khata.laggan_mall, 0) AS laggan_mall,
                     COALESCE(khata.laggan_siva, 0) AS laggan_siva
                     FROM jm_khasra_detail khasra
                     LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                     LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                     LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                     LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                     LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
                     LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
                     LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                     LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id

                     WHERE khasra.sft_delete = 1
                     AND khasra.village_id = :villageId
                     AND khasra.khasra_no IN (:khasraNo)


                     GROUP BY
                     khasra.khewat_id,
                     khewat.khewat_no,
                     khewat.old_khewat_no,
                     khata.khata_no,
                     khewat.taraf_patti_nm,
                     khewat.owner_str,
                     khewat.khewat_remark,
                     khata.kast_str,
                     khasra.khasra_no,
                     khasra.old_khasra_no,
                     sdetail.area_kanal,
                     sdetail.area_marla,
                     khasra.khasra_id,
                     khata.kh_khata_id,
                     khata.laggan_mall,
                     khata.laggan_siva,
                     soiltyp.soil_name_e

                     ORDER BY
                     NULLIF(regexp_replace(khewat.khewat_no, '[^0-9]', '', 'g'), '')::numeric,
                     khewat.khewat_no,
                     NULLIF(regexp_replace(khata.khata_no, '[^0-9]', '', 'g'), '')::numeric,
                     khata.khata_no,
                     NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                     khasra.khasra_no
             ) q
            """, nativeQuery = true)
    List<Map<String, Object>> findJamabandiForIntegration(
            Long districtId,
            Long tehsilId,
            Long villageId,
            List<String> khasraNo);



}
