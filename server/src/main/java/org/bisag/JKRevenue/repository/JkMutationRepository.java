package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JkMutationRepository extends JpaRepository <JkMutation,String>{

    JkMutation findByMutId(String mutType);

    @Query(value = """
            select mut_type_u,mut_type_e,mut_id from jk_mutation where mut_id=:mutType
            """,
            nativeQuery = true)
    Map<String, Object> getDataByMutId(String mutType);

    @Query(value = """
            select mut_id  ,mut_type_u, mut_type_e from jk_mutation
            """,
            nativeQuery = true)
    List<Map<String, Object>> getAllMutations();


      /* =========================================================
       DISTRICT LEVEL
       ========================================================= */

    @Query(value = """
        SELECT
            v.dist_name_e AS district_name,

            COUNT(*) AS total_mutation,

            COUNT(CASE WHEN m.status IN ('MUTATION_REJECTED','MUTATION_CLARIFICATION_REQUIRED') THEN 1 END) AS pending_at_maker,

            COUNT(CASE WHEN m.status IN ('MUTATION_VERIFIED','MUTATION_APPROVED','MUTATION_REJECTED') THEN 1 END) AS checked_by_checker,

            COUNT(CASE WHEN m.status IN ('MUTATION_SUBMITTED','MUTATION_RESUBMITTED') THEN 1 END) AS pending_at_checker,

            COUNT(CASE WHEN m.status = 'MUTATION_APPROVED' THEN 1 END) AS approved_by_approver,

            COUNT(CASE WHEN m.status = 'MUTATION_VERIFIED' THEN 1 END) AS pending_at_approver,

            COUNT(CASE WHEN m.status = 'MUTATION_CLARIFICATION_REQUIRED' THEN 1 END) AS sought_clarification,

            COUNT(CASE WHEN m.status = 'MUTATION_RESUBMITTED' THEN 1 END) AS resubmitted_by_maker,

            COUNT(CASE WHEN m.status <> 'MUTATION_APPROVED' THEN 1 END) AS total_pending,

            COUNT(CASE WHEN m.status = 'MUTATION_REJECTED' THEN 1 END) AS total_rejected
        FROM jm_backlog_mutation m
        LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = m.village_id

        WHERE m.is_deleted = false
          AND (:distId = 0 OR m.district_id = :distId)

        GROUP BY v.dist_name_e
        ORDER BY v.dist_name_e
        """,
        countQuery = """
        SELECT COUNT(DISTINCT v.dist_name_e)
        FROM jm_backlog_mutation m
        LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = m.village_id
        WHERE m.is_deleted = false
          AND (:distId = 0 OR m.district_id = :distId)
        """,
        nativeQuery = true)
    Page<Map<String, Object>> getDistrictMutationAnalytics(
            @Param("distId") Long distId,
            PageRequest pageable
    );


    /* =========================================================
       TEHSIL LEVEL
       ========================================================= */

    @Query(value = """
        SELECT
            v.dist_name_e AS district_name,
            v.teh_name_e AS tehsil_name,

             COUNT(*) AS total_mutation,

            COUNT(CASE WHEN m.status IN ('MUTATION_REJECTED','MUTATION_CLARIFICATION_REQUIRED') THEN 1 END) AS pending_at_maker,

            COUNT(CASE WHEN m.status IN ('MUTATION_VERIFIED','MUTATION_APPROVED','MUTATION_REJECTED') THEN 1 END) AS checked_by_checker,

            COUNT(CASE WHEN m.status IN ('MUTATION_SUBMITTED','MUTATION_RESUBMITTED') THEN 1 END) AS pending_at_checker,

            COUNT(CASE WHEN m.status = 'MUTATION_APPROVED' THEN 1 END) AS approved_by_approver,

            COUNT(CASE WHEN m.status = 'MUTATION_VERIFIED' THEN 1 END) AS pending_at_approver,

            COUNT(CASE WHEN m.status = 'MUTATION_CLARIFICATION_REQUIRED' THEN 1 END) AS sought_clarification,

            COUNT(CASE WHEN m.status = 'MUTATION_RESUBMITTED' THEN 1 END) AS resubmitted_by_maker,

            COUNT(CASE WHEN m.status <> 'MUTATION_APPROVED' THEN 1 END) AS total_pending,

            COUNT(CASE WHEN m.status = 'MUTATION_REJECTED' THEN 1 END) AS total_rejected

        FROM jm_backlog_mutation m
        LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = m.village_id

        WHERE m.is_deleted = false
          AND (:distId = 0 OR m.district_id = :distId)
          AND (:tehId = 0 OR m.tehsil_id = :tehId)

        GROUP BY v.dist_name_e, v.teh_name_e
        ORDER BY v.teh_name_e
        """,
        countQuery = """
        SELECT COUNT(DISTINCT (v.dist_name_e, v.teh_name_e))
        FROM jm_backlog_mutation m
        LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = m.village_id
        WHERE m.is_deleted = false
          AND (:distId = 0 OR m.district_id = :distId)
          AND (:tehId = 0 OR m.tehsil_id = :tehId)
        """,
        nativeQuery = true)
    Page<Map<String, Object>> getTehsilMutationAnalytics(
            @Param("distId") Long distId,
            @Param("tehId") Long tehId,
            PageRequest pageable
    );


    /* =========================================================
       VILLAGE LEVEL
       ========================================================= */

    @Query(value = """
        SELECT
            v.dist_name_e AS district_name,
            v.teh_name_e AS tehsil_name,
            v.vill_name_e AS village_name,

             COUNT(*) AS total_mutation,

            COUNT(CASE WHEN m.status IN ('MUTATION_REJECTED','MUTATION_CLARIFICATION_REQUIRED') THEN 1 END) AS pending_at_maker,

            COUNT(CASE WHEN m.status IN ('MUTATION_VERIFIED','MUTATION_APPROVED','MUTATION_REJECTED') THEN 1 END) AS checked_by_checker,

            COUNT(CASE WHEN m.status IN ('MUTATION_SUBMITTED','MUTATION_RESUBMITTED') THEN 1 END) AS pending_at_checker,

            COUNT(CASE WHEN m.status = 'MUTATION_APPROVED' THEN 1 END) AS approved_by_approver,

            COUNT(CASE WHEN m.status = 'MUTATION_VERIFIED' THEN 1 END) AS pending_at_approver,

            COUNT(CASE WHEN m.status = 'MUTATION_CLARIFICATION_REQUIRED' THEN 1 END) AS sought_clarification,

            COUNT(CASE WHEN m.status = 'MUTATION_RESUBMITTED' THEN 1 END) AS resubmitted_by_maker,

            COUNT(CASE WHEN m.status <> 'MUTATION_APPROVED' THEN 1 END) AS total_pending,

            COUNT(CASE WHEN m.status = 'MUTATION_REJECTED' THEN 1 END) AS total_rejected

        FROM jm_backlog_mutation m
        LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = m.village_id

        WHERE m.is_deleted = false
          AND (:distId = 0 OR m.district_id = :distId)
          AND (:tehId = 0 OR m.tehsil_id = :tehId)
          AND (:villId = 0 OR m.village_id = :villId)

        GROUP BY v.dist_name_e, v.teh_name_e, v.vill_name_e
        ORDER BY v.vill_name_e
        """,
        countQuery = """
        SELECT COUNT(DISTINCT (v.dist_name_e, v.teh_name_e, v.vill_name_e))
        FROM jm_backlog_mutation m
        LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = m.village_id
        WHERE m.is_deleted = false
          AND (:distId = 0 OR m.district_id = :distId)
          AND (:tehId = 0 OR m.tehsil_id = :tehId)
          AND (:villId = 0 OR m.village_id = :villId)
        """,
        nativeQuery = true)
    Page<Map<String, Object>> getVillageMutationAnalytics(
            @Param("distId") Long distId,
            @Param("tehId") Long tehId,
            @Param("villId") Long villId,
            PageRequest pageable
    );

}
