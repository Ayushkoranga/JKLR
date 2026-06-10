package org.bisag.JKRevenue.repository;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.KhasraDetailDashboard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface KhasraDetailDashboardRepository extends JpaRepository<KhasraDetailDashboard,String>{

    @Query(value = """
       SELECT
    level_name,

    COUNT(*) AS total_count,

    COUNT(
        CASE WHEN initiated_flag = 1 THEN 1 END
    ) AS total_initiated,

    COUNT(
        CASE WHEN non_approved_count = 0 THEN 1 END
    ) AS total_freezed

FROM (
    SELECT
        CASE
            WHEN GROUPING(dist_id) = 0 THEN 'DISTRICT'
            WHEN GROUPING(teh_id)  = 0 THEN 'TEHSIL'
            WHEN GROUPING(vill_id) = 0 THEN 'VILLAGE'
        END AS level_name,

        dist_id,
        teh_id,
        vill_id,

        MAX(
            CASE
                WHEN status <> 'JAMABANDI_SUBMITTED' THEN 1
                ELSE 0
            END
        ) AS initiated_flag,

        SUM(
            CASE
                WHEN status <> 'JAMABANDI_APPROVED' THEN 1
                ELSE 0
            END
        ) AS non_approved_count

    FROM vw_khasra_with_totals
    WHERE dist_id IS NOT NULL and (0=:distId or dist_id=:distId) and (0=:tehId or teh_id=:tehId) and (0=:villId or vill_id=:villId)
    GROUP BY GROUPING SETS (
        (dist_id),
        (teh_id),
        (vill_id)
    )
) x
GROUP BY level_name
ORDER BY level_name
     """, nativeQuery = true)
    List<Map<String, Object>> getDistTehVillCountReport(Long distId, Long tehId, Long villId);

//     @Query(
//         value = """
//             SELECT
// 	v.dist_name_e                                   AS district_name,
//     COUNT(DISTINCT kd.khewat_id)                    AS total_khewats,
//     COUNT(DISTINCT CASE 
//         WHEN k.status !='JAMABANDI_SUBMITTED' 
//         THEN kd.khewat_id 
//     END)                                            AS total_khewats_edited,
//     COUNT(DISTINCT kh.kh_khata_id)                  AS total_khatas,
//     COUNT(DISTINCT CASE 
//         WHEN k.status !='JAMABANDI_SUBMITTED' 
//         THEN kh.kh_khata_id 
//     END)                                            AS total_khatas_edited,
//     COUNT(DISTINCT k.khasra_id)                     AS total_khasras,
//     COUNT(DISTINCT CASE 
//          WHEN k.status not in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED','JAMABANDI_CLARIFICATION_REQUIRED')
//         THEN k.khasra_id 
//     END)                                            AS total_khasras_edited,
	
// 	COUNT(DISTINCT CASE 
//         WHEN k.status in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED','JAMABANDI_CLARIFICATION_REQUIRED') 
//         THEN k.khasra_id 
//     END)                                            AS total_khasras_pending_maker,
   
//     COUNT(CASE 
//         WHEN k.status IN ('JAMABANDI_APPROVED','JAMABANDI_VERIFIED','JAMABANDI_REJECTED')  
//         THEN 1 
//     END)                                            AS khasra_checked_by_checker,
//     COUNT(CASE 
//         WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION','JAMABANDI_RESUBMITTED') 
//         THEN 1 
//     END)                                            AS total_pending_checker,
// 	COUNT(CASE 
//         WHEN k.status = 'JAMABANDI_APPROVED' 
//         THEN 1 
//     END)                                            AS total_approved_by_approver,
// 	 COUNT(CASE 
//         WHEN k.status = 'JAMABANDI_VERIFIED' 
//         THEN 1 
//     END)                                            AS total_pending_approver,
//     COUNT(CASE 
//         WHEN k.status = 'JAMABANDI_CLARIFICATION_REQUIRED' 
//         THEN 1 
//     END)                                            AS total_sought_clarification_by_checker,
//     COUNT(CASE 
//         WHEN k.status = 'JAMABANDI_RESUBMITTED' 
//         THEN 1 
//     END)                                            AS total_resubmitted_by_maker,
// 	 COUNT(CASE 
//         WHEN k.status <> 'JAMABANDI_APPROVED' 
//         THEN 1 
//     END)                                            AS total_pending,
// 	 COUNT(CASE 
//         WHEN k.status = 'JAMABANDI_REJECTED' 
//         THEN 1 
//     END)                                            AS total_rejected
// FROM vw_khasra_with_totals k
// LEFT JOIN jm_khewat_detail kd
//        ON kd.khewat_id = k.khewat_id
// LEFT JOIN jm_khewat_khata kh
//        ON kh.kh_khata_id = k.kh_khata_id
// LEFT JOIN vw_jk_district_tehsil_village v
//        ON v.vill_id = k.vill_id
// WHERE k.dist_id is not null and (0=:distId or k.dist_id=:distId)
// GROUP BY v.dist_name_e
// ORDER BY v.dist_name_e;
//             """,
       
//         nativeQuery = true
//     )    
//     Page<Map<String, Object>> getDistrictAnalyticReport(String search, PageRequest pageable, Long distId, Date fromOnSelectedDate, Date toSelectedDate);


     @Query(value = """
                        SELECT
            	v.dist_name_e                                   AS district_name,
                COUNT(DISTINCT kd.khewat_id)                    AS total_khewats,
                COUNT(DISTINCT CASE
                    WHEN k.status !='JAMABANDI_SUBMITTED'
                    THEN kd.khewat_id
                END)                                            AS total_khewats_edited,
                COUNT(DISTINCT kh.kh_khata_id)                  AS total_khatas,
                COUNT(DISTINCT CASE
                    WHEN k.status !='JAMABANDI_SUBMITTED'
                    THEN kh.kh_khata_id
                END)                                            AS total_khatas_edited,
                COUNT(DISTINCT k.khasra_id)                     AS total_khasras,
                COUNT(DISTINCT CASE
                    WHEN k.status not in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED')
                    THEN k.khasra_id
                END)                                            AS total_khasras_edited,

            	COUNT(DISTINCT CASE
                    WHEN k.status in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED')
                    THEN k.khasra_id
                END)                                            AS total_khasras_pending_maker,

                COUNT(CASE
                    WHEN k.status IN ('JAMABANDI_APPROVED','JAMABANDI_VERIFIED','JAMABANDI_REJECTED')
                    THEN 1
                END)                                            AS khasra_checked_by_checker,
                COUNT(CASE
                    WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION','JAMABANDI_RESUBMITTED')
                    THEN 1
                END)                                            AS total_pending_checker,
            	COUNT(CASE
                    WHEN k.status = 'JAMABANDI_APPROVED'
                    THEN 1
                END)                                            AS total_approved_by_approver,
            	 COUNT(CASE
                    WHEN k.status = 'JAMABANDI_VERIFIED'
                    THEN 1
                END)                                            AS total_pending_approver,
                COUNT(CASE
                    WHEN k.status = 'JAMABANDI_CLARIFICATION_REQUIRED'
                    THEN 1
                END)                                            AS total_sought_clarification_by_checker,
                COUNT(CASE
                    WHEN k.status = 'JAMABANDI_RESUBMITTED'
                    THEN 1
                END)                                            AS total_resubmitted_by_maker,
            	 COUNT(CASE
                    WHEN k.status <> 'JAMABANDI_APPROVED'
                    THEN 1
                END)                                            AS total_pending,
            	 COUNT(CASE
                    WHEN k.status = 'JAMABANDI_REJECTED'
                    THEN 1
                END)                                            AS total_rejected
            FROM vw_khasra_with_totals k
            LEFT JOIN jm_khewat_detail kd
                   ON kd.khewat_id = k.khewat_id
            LEFT JOIN jm_khewat_khata kh
                   ON kh.kh_khata_id = k.kh_khata_id
            LEFT JOIN vw_jk_district_tehsil_village v
                   ON v.vill_id = k.vill_id
            WHERE k.dist_id IS NOT NULL
              AND (:distId = 0 OR k.dist_id = :distId)
          AND (
    CAST(:fromOnSelectedDate AS DATE) IS NULL

    OR (
        CAST(:toSelectedDate AS DATE) IS NULL
        AND k.update_date::DATE = CAST(:fromOnSelectedDate AS DATE)
    )

    OR (
        CAST(:toSelectedDate AS DATE) IS NOT NULL
        AND k.update_date >= CAST(:fromOnSelectedDate AS DATE)
        AND k.update_date < CAST(:toSelectedDate AS DATE) + INTERVAL '1 day'
    )
)

            GROUP BY v.dist_name_e
            ORDER BY v.dist_name_e;
                        """,

            nativeQuery = true)
    Page<Map<String, Object>> getDistrictAnalyticReport(String search, PageRequest pageable, Long distId,
            Date fromOnSelectedDate, Date toSelectedDate);

    @Query(value="""
              SELECT
	v.dist_name_e                                   AS district_name,
    v.teh_name_e                                   AS tehsil_name,
    COUNT(DISTINCT kd.khewat_id)                    AS total_khewats,
    COUNT(DISTINCT CASE 
        WHEN k.status !='JAMABANDI_SUBMITTED' 
        THEN kd.khewat_id 
    END)                                            AS total_khewats_edited,
    COUNT(DISTINCT kh.kh_khata_id)                  AS total_khatas,
    COUNT(DISTINCT CASE 
        WHEN k.status !='JAMABANDI_SUBMITTED' 
        THEN kh.kh_khata_id 
    END)                                            AS total_khatas_edited,
    COUNT(DISTINCT k.khasra_id)                     AS total_khasras,
    COUNT(DISTINCT CASE 
        WHEN k.status not in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED','JAMABANDI_CLARIFICATION_REQUIRED')
        THEN k.khasra_id 
    END)                                            AS total_khasras_edited,
	
	COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED','JAMABANDI_CLARIFICATION_REQUIRED') 
        THEN k.khasra_id 
    END)                                            AS total_khasras_pending_maker,
   
    COUNT(CASE 
        WHEN k.status IN ('JAMABANDI_APPROVED','JAMABANDI_VERIFIED','JAMABANDI_REJECTED')  
        THEN 1 
    END)                                            AS khasra_checked_by_checker,
    COUNT(CASE 
        WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION','JAMABANDI_RESUBMITTED') 
        THEN 1 
    END)                                            AS total_pending_checker,
	COUNT(CASE 
        WHEN k.status = 'JAMABANDI_APPROVED' 
        THEN 1 
    END)                                            AS total_approved_by_approver,
	 COUNT(CASE 
        WHEN k.status = 'JAMABANDI_VERIFIED' 
        THEN 1 
    END)                                            AS total_pending_approver,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_CLARIFICATION_REQUIRED' 
        THEN 1 
    END)                                            AS total_sought_clarification_by_checker,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_RESUBMITTED' 
        THEN 1 
    END)                                            AS total_resubmitted_by_maker,
	 COUNT(CASE 
        WHEN k.status <> 'JAMABANDI_APPROVED' 
        THEN 1 
    END)                                            AS total_pending,
	 COUNT(CASE 
        WHEN k.status = 'JAMABANDI_REJECTED' 
        THEN 1 
    END)                                            AS total_rejected
FROM vw_khasra_with_totals k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.vill_id
WHERE k.dist_id is not null and (0=:distId or k.dist_id=:distId) and (0=:tehId or k.teh_id=:tehId)
  AND (
    CAST(:fromOnSelectedDate AS DATE) IS NULL

    OR (
        CAST(:toSelectedDate AS DATE) IS NULL
        AND k.update_date::DATE = CAST(:fromOnSelectedDate AS DATE)
    )

    OR (
        CAST(:toSelectedDate AS DATE) IS NOT NULL
        AND k.update_date >= CAST(:fromOnSelectedDate AS DATE)
        AND k.update_date < CAST(:toSelectedDate AS DATE) + INTERVAL '1 day'
    )
)

GROUP BY v.dist_name_e,v.teh_name_e
            """,
        nativeQuery = true)
    Page<Map<String, Object>> getTehsilAnalyticReport(String search, PageRequest pageable, Long distId, Long tehId, Date fromOnSelectedDate, Date toSelectedDate);

@Query(value = """
        SELECT
	v.dist_name_e                                   AS district_name,
    v.teh_name_e                                   AS tehsil_name,
    v.vill_name_e                                   AS village_name,
    COUNT(DISTINCT kd.khewat_id)                    AS total_khewats,
    COUNT(DISTINCT CASE 
        WHEN k.status !='JAMABANDI_SUBMITTED' 
        THEN kd.khewat_id 
    END)                                            AS total_khewats_edited,
    COUNT(DISTINCT kh.kh_khata_id)                  AS total_khatas,
    COUNT(DISTINCT CASE 
        WHEN k.status !='JAMABANDI_SUBMITTED' 
        THEN kh.kh_khata_id 
    END)                                            AS total_khatas_edited,
    COUNT(DISTINCT k.khasra_id)                     AS total_khasras,
    COUNT(DISTINCT CASE 
        WHEN k.status not in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED','JAMABANDI_CLARIFICATION_REQUIRED')
        THEN k.khasra_id 
    END)                                            AS total_khasras_edited,
	
	COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_SUBMITTED','JAMABANDI_REJECTED','JAMABANDI_REOPENED','JAMABANDI_CLARIFICATION_REQUIRED') 
        THEN k.khasra_id 
    END)                                            AS total_khasras_pending_maker,
   
    COUNT(CASE 
        WHEN k.status IN ('JAMABANDI_APPROVED','JAMABANDI_VERIFIED','JAMABANDI_REJECTED')  
        THEN 1 
    END)                                            AS khasra_checked_by_checker,
    COUNT(CASE 
        WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION','JAMABANDI_RESUBMITTED') 
        THEN 1 
    END)                                            AS total_pending_checker,
	COUNT(CASE 
        WHEN k.status = 'JAMABANDI_APPROVED' 
        THEN 1 
    END)                                            AS total_approved_by_approver,
	 COUNT(CASE 
        WHEN k.status = 'JAMABANDI_VERIFIED' 
        THEN 1 
    END)                                            AS total_pending_approver,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_CLARIFICATION_REQUIRED' 
        THEN 1 
    END)                                            AS total_sought_clarification_by_checker,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_RESUBMITTED' 
        THEN 1 
    END)                                            AS total_resubmitted_by_maker,
	 COUNT(CASE 
        WHEN k.status <> 'JAMABANDI_APPROVED' 
        THEN 1 
    END)                                            AS total_pending,
	 COUNT(CASE 
        WHEN k.status = 'JAMABANDI_REJECTED' 
        THEN 1 
    END)                                            AS total_rejected
FROM vw_khasra_with_totals k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.vill_id
WHERE k.dist_id is not null and (0=:distId or k.dist_id=:distId) and (0=:tehId or k.teh_id=:tehId) and (0=:villId or k.vill_id=:villId)
  AND (
    CAST(:fromOnSelectedDate AS DATE) IS NULL

    OR (
        CAST(:toSelectedDate AS DATE) IS NULL
        AND k.update_date::DATE = CAST(:fromOnSelectedDate AS DATE)
    )

    OR (
        CAST(:toSelectedDate AS DATE) IS NOT NULL
        AND k.update_date >= CAST(:fromOnSelectedDate AS DATE)
        AND k.update_date < CAST(:toSelectedDate AS DATE) + INTERVAL '1 day'
    )
)

GROUP BY v.vill_name_e,v.dist_name_e,v.teh_name_e
ORDER BY v.vill_name_e;
        """,
    nativeQuery = true)
    Page<Map<String, Object>> getVillageAnalyticReport(String search, PageRequest pageable, Long distId, Long tehId, Long villId, Date fromOnSelectedDate, Date toSelectedDate);

    @Query(value = """
       SELECT
    k.dist_name_e  AS district_name,
    k.teh_name_e   AS tehsil_name,
    k.vill_name_e  AS village_name,

    COUNT(*) AS total_errors,

    COUNT(*) FILTER (
        WHERE k.master_error_id = 1 AND k.sub_error_id = 1
    ) AS total_land_revenue_quasi_errors,

    COUNT(*) FILTER (
        WHERE k.master_error_id = 1 AND k.sub_error_id = 2
    ) AS total_land_revenue_non_quasi_errors,

    COUNT(*) FILTER (
        WHERE k.master_error_id = 2 AND k.sub_error_id = 1
    ) AS total_grievance_quasi_errors,

    COUNT(*) FILTER (
        WHERE k.master_error_id = 2 AND k.sub_error_id = 2
    ) AS total_grievance_non_quasi_errors,

    COUNT(*) FILTER (
        WHERE k.master_error_id = 3
    ) AS total_no_errors,

    COUNT(*) FILTER (
        WHERE k.master_error_id = 4
    ) AS total_other_errors

FROM vw_khasra_with_totals k
WHERE k.master_error_id is not null and (0=:distId or k.dist_id=:distId) and (0=:tehId or k.teh_id=:tehId) and (0=:villId or k.vill_id=:villId) and (0=:masterError or k.master_error_id=:masterError) and (0=:subError or k.sub_error_id=:subError)
 AND (
    CAST(:fromOnSelectedDate AS DATE) IS NULL

    OR (
        CAST(:toSelectedDate AS DATE) IS NULL
        AND k.update_date::DATE = CAST(:fromOnSelectedDate AS DATE)
    )

    OR (
        CAST(:toSelectedDate AS DATE) IS NOT NULL
        AND k.update_date >= CAST(:fromOnSelectedDate AS DATE)
        AND k.update_date < CAST(:toSelectedDate AS DATE) + INTERVAL '1 day'
    )
)
GROUP BY
    k.dist_name_e,
    k.teh_name_e,
    k.vill_name_e
ORDER BY
    k.vill_name_e
        """,
    nativeQuery = true)
    Page<Map<String, Object>> getErrorReport(String search, PageRequest pageable, Long distId, Long tehId, Long villId, Long masterError, Long subError, Date fromOnSelectedDate, Date toSelectedDate);

    @Query(value = """
            SELECT
    COUNT(DISTINCT kd.khewat_id)      AS "totalKhewats",
    COUNT(DISTINCT kh.kh_khata_id)    AS "totalKhatas",
    COUNT(DISTINCT k.khasra_id)       AS "totalKhasras",

    COUNT(DISTINCT k.khasra_id)
        FILTER (WHERE k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION'))
        AS "totalKhasrasEdited",

    COUNT(DISTINCT k.khasra_id)
        FILTER (WHERE k.status IN (
            'JAMABANDI_EDITED',
            'JAMABANDI_RESUBMITTED',
            'JAMABANDI_UNDER_VERIFICATION'
        ))
        AS "khasraPendingChecker",

    COUNT(DISTINCT k.khasra_id)
        FILTER (WHERE k.status = 'JAMABANDI_VERIFIED')
        AS "khasraPendingApprover",

    COUNT(DISTINCT k.khasra_id)
        FILTER (WHERE k.status = 'JAMABANDI_REJECTED')
        AS "totalRejected",

    COUNT(DISTINCT k.khasra_id)
        FILTER (WHERE k.status = 'JAMABANDI_RESUBMITTED')
        AS "totalResubmitted",

    COUNT(DISTINCT k.khasra_id)
        FILTER (WHERE k.status = 'JAMABANDI_APPROVED')
        AS "totalApprovedFreezed"

FROM vw_khasra_with_totals k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
WHERE k.dist_id IS NOT NULL and (0=:distId or k.dist_id=:distId) and (0=:tehId or k.teh_id=:tehId) and (0=:villId or k.vill_id=:villId)
            """,
        nativeQuery = true)
    Map<String, Object> getProgressOverViewReport(Long distId, Long tehId, Long villId);

    @Query(value="""
            select * from fir_records where is_english=0 order by id
            """,
        nativeQuery = true)
    List<Map<String,Object>> getFirList();
}
