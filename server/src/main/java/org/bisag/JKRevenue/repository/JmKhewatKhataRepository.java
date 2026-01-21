package org.bisag.JKRevenue.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmKhewatKhataRepository extends JpaRepository<JmKhewatKhata, String> {

    JmKhewatKhata findByKhKhataId(String khataId);

    List<JmKhewatKhata> findAllByKhewatId(String khewatId);

    @Query(value = """
            select kh_khata_id, khata_no,kast_str,khata_remarks,laggan_mall,laggan_siva from jm_khewat_khata where kh_khata_id=:khKhataId
            """, nativeQuery = true)
    List<Map<String, Object>> getDataByKhKhataId(String khKhataId);

    @Query(value = """
            SELECT khata_no AS khatano, kh_khata_id AS khataid FROM jm_khewat_khata where village_id=:villId AND khewat_id=:khewatId ORDER BY NULLIF(regexp_replace(khata_no, '[^0-9]', '', 'g'), '')::numeric
            """, nativeQuery = true)
    List<Map<String, Object>> getKhewatByVillage(Long villId, String khewatId);

    @Query(value = """
            SELECT EXISTS (SELECT 1 FROM jm_khewat_khata  WHERE village_id =:villageId and trim(khata_no)=:KhataNo)
            """, nativeQuery = true)
    boolean checkKhataInVillage(BigDecimal villageId, String KhataNo);

    @Query(value = """
                              SELECT
                COALESCE(
                    json_agg(
                        DISTINCT jsonb_build_object(
                            'kh_khata_id', kh_khata_id,
                            'kast_str', kast_str
                        )
                    ) FILTER (WHERE kast_str IS NOT NULL),
                    '[]'
                ) AS kastJson
            FROM jm_khewat_khata
            WHERE khewat_id =:khewatId
                                """, nativeQuery = true)
    List<Map<String, Object>> getKhewatKhatadataByKhewatId(Long villageId, String khewatId);

    @Query(value = """
                    SELECT
            COALESCE(
            json_agg(
              DISTINCT jsonb_build_object(
                  'kh_khata_id', kh_khata_id,
                  'kast_str', kast_str
              )
            ) FILTER (WHERE kast_str IS NOT NULL),
            '[]'
            ) AS kastJson
            FROM jm_khewat_khata
            WHERE kh_khata_id =:khataId
                      """, nativeQuery = true)
    List<Map<String, Object>> getKhataByKhataId(Long villageId, String khataId);

    @Query(value = """
                          SELECT MAX(NULLIF(split_part(khata_no, '/', 1), '')::numeric) AS max_khata
            FROM jm_khewat_khata
            WHERE village_id =:villageId
                          """, nativeQuery = true)
    Long getMaxKhata(long villageId);


    // @Query(value = """
    //     SELECT
    //         kh_khata_id AS "khKhataId",
    //         khata_no AS "khataNo",
    //         old_khata_no AS "oldKhataNo",
    //         khata_remarks AS "khataRemarks",
    //         create_by AS "createBy",
    //         kast_str AS "kastStr",
    //         laggan_mall AS "lagganMall",
    //         laggan_siva AS "lagganSiva"
    //     FROM jm_khewat_khata
    //     WHERE village_id = :villageId
    //     AND khewat_id = :khewatId
    //     ORDER BY NULLIF(regexp_replace(khata_no, '[^0-9]', '', 'g'), '')::numeric
    //     LIMIT :limit OFFSET :offset
    //     """, nativeQuery = true)
    // List<Map<String, Object>> getKhataByKhewatPaginated(
    //         @Param("villageId") Long villageId,
    //         @Param("khewatId") String khewatId,
    //         @Param("limit") int limit,
    //         @Param("offset") int offset
    // );

    @Query(value = """
        SELECT
            kh_khata_id AS "khKhataId",
            khata_no AS "khataNo",
            old_khata_no AS "oldKhataNo",
            khata_remarks AS "khataRemarks",
            create_by AS "createBy",
            kast_str AS "kastStr",
            laggan_mall AS "lagganMall",
            laggan_siva AS "lagganSiva"
        FROM jm_khewat_khata
        WHERE village_id = :villageId
        AND khewat_id = :khewatId
        AND COALESCE(sft_delete, 1) = 1
        ORDER BY NULLIF(regexp_replace(khata_no, '[^0-9]', '', 'g'), '')::numeric
        LIMIT :limit OFFSET :offset
        """, nativeQuery = true)
    List<Map<String, Object>> getKhataByKhewatPaginated(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId,
            @Param("limit") int limit,
            @Param("offset") int offset
    );


    // @Query(value = """
    //     SELECT COUNT(*)
    //     FROM jm_khewat_khata
    //     WHERE village_id = :villageId
    //     AND khewat_id = :khewatId
    //         """, nativeQuery = true)
    // Long countKhataByKhewat(
    //             @Param("villageId") Long villageId,
    //             @Param("khewatId") String khewatId
    //     );
    @Query(value = """
        SELECT COUNT(*)
        FROM jm_khewat_khata
        WHERE village_id = :villageId
        AND khewat_id = :khewatId
        AND COALESCE(sft_delete, 1) = 1
        """, nativeQuery = true)
    Long countKhataByKhewat(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId
    );


    @Query(value= """
            SELECT kh_khata_id  FROM jm_khewat_khata
            WHERE kh_khata_id LIKE 'DI%'
            ORDER BY SUBSTRING(kh_khata_id, 3)::BIGINT DESC
            LIMIT 1;
                  """, nativeQuery=true)
    String findMaxKhataId();


    @Query(value = """
    SELECT EXISTS (
        SELECT 1
        FROM jm_khewat_khata
        WHERE village_id = :villageId
        AND khewat_id = :khewatId
        AND trim(khata_no) = trim(:khataNo)
    )
    """, nativeQuery = true)
    boolean checkKhataInKhewat(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId,
            @Param("khataNo") String khataNo
    );


    // @Modifying
    // @Query(value = """
    //     DELETE FROM jm_khewat_khata
    //     WHERE village_id = :villageId
    //     AND khewat_id = :khewatId
    //     """, nativeQuery = true)
    // void deleteByVillageIdAndKhewatId(
    //         @Param("villageId") BigDecimal villageId,
    //         @Param("khewatId") String khewatId
    // );

    @Modifying
    @Query(value = """
        UPDATE jm_khewat_khata
        SET sft_delete = 0
        WHERE village_id = :villageId
        AND khewat_id = :khewatId
        """, nativeQuery = true)
    void deleteByVillageIdAndKhewatId(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId
    );


    // @Modifying
    // @Query(value = """
    //     DELETE FROM jm_khewat_khata
    //     WHERE village_id = :villageId
    //     AND khewat_id = :khewatId
    //     AND kh_khata_id = :khataId
    //     """, nativeQuery = true)
    // void deleteByVillageIdAndKhewatIdAndKhataId(
    //         @Param("villageId") BigDecimal villageId,
    //         @Param("khewatId") String khewatId,
    //         @Param("khataId") String khataId
    // );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        UPDATE jm_khewat_khata
        SET sft_delete = 0
        WHERE village_id = :villageId
        AND khewat_id = :khewatId
        AND kh_khata_id = :khataId
        """, nativeQuery = true)
    void deleteByVillageIdAndKhewatIdAndKhataId(
            @Param("villageId") BigDecimal villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId
    );


}
