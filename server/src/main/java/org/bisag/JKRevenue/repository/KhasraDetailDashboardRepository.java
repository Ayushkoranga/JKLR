package org.bisag.JKRevenue.repository;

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

    FROM khasra_detail_dashboard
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

    @Query(
        value = """
            SELECT
                k.dist_name_e AS district_name,
                COUNT(DISTINCT kd.khewat_id) AS total_khewats,
                COUNT(DISTINCT CASE
                    WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION')
                    THEN kd.khewat_id
                END) AS total_khewats_edited,
                COUNT(DISTINCT kh.kh_khata_id) AS total_khatas,
                COUNT(DISTINCT CASE
                    WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION')
                    THEN kh.kh_khata_id
                END) AS total_khatas_edited,
                COUNT(DISTINCT k.khasra_id) AS total_khasras,
                COUNT(DISTINCT CASE
                    WHEN k.status = 'JAMABANDI_EDITED'
                    THEN k.khasra_id
                END) AS total_khasras_edited,
                COUNT(DISTINCT CASE
                    WHEN k.status = 'JAMABANDI_UNDER_VERIFICATION'
                    THEN k.khasra_id
                END) AS total_khasras_directly_submitted,
                COUNT(CASE
                    WHEN k.status IN ('JAMABANDI_EDITED','JAMABANDI_RESUBMITTED','JAMABANDI_UNDER_VERIFICATION')
                    THEN 1
                END) AS khasra_pending_checker,
                COUNT(CASE
                    WHEN k.status = 'JAMABANDI_VERIFIED'
                    THEN 1
                END) AS khasra_pending_approver,
                COUNT(CASE
                    WHEN k.status NOT IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION')
                    THEN 1
                END) AS total_pending,
                COUNT(CASE
                    WHEN k.status = 'JAMABANDI_REJECTED'
                    THEN 1
                END) AS total_rejected,
                COUNT(CASE
                    WHEN k.status = 'JAMABANDI_RESUBMITTED'
                    THEN 1
                END) AS total_resubmitted,
                COUNT(CASE
                    WHEN k.status = 'JAMABANDI_APPROVED'
                    THEN 1
                END) AS total_approved_freezed
            FROM khasra_detail_dashboard k
            LEFT JOIN jm_khewat_detail kd ON kd.khewat_id = k.khewat_id
            LEFT JOIN jm_khewat_khata kh ON kh.kh_khata_id = k.kh_khata_id
            WHERE k.dist_id is not null
            GROUP BY k.dist_name_e
            ORDER BY k.dist_name_e
            """,
       
        nativeQuery = true
    )    
    Page<Map<String, Object>> getDistrictAnalyticReport(String search, PageRequest pageable);

    @Query(value="""
            SELECT
	k.dist_name_e                               AS district_name,
    k.teh_name_e                                    AS tehsil_name,
    COUNT(DISTINCT kd.khewat_id)                    AS total_khewats,
    COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') 
        THEN kd.khewat_id 
    END)                                            AS total_khewats_edited,
    COUNT(DISTINCT kh.kh_khata_id)                  AS total_khatas,
    COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') 
        THEN kh.kh_khata_id 
    END)                                            AS total_khatas_edited,
    COUNT(DISTINCT k.khasra_id)                     AS total_khasras,
   COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_EDITED') 
        THEN k.khasra_id 
    END)                                            AS total_khasras_edited,
	 COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_UNDER_VERIFICATION') 
        THEN k.khasra_id 
    END)                                            AS total_khasras_directly_submitted,
    COUNT(CASE 
        WHEN k.status IN (
            'JAMABANDI_EDITED',
            'JAMABANDI_RESUBMITTED',
            'JAMABANDI_UNDER_VERIFICATION'
        )
        THEN 1 
    END)                                            AS khasra_pending_checker,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_VERIFIED' 
        THEN 1 
    END)                                            AS khasra_pending_approver,
    COUNT(CASE 
        WHEN k.status NOT IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') 
        THEN 1 
    END)                                            AS total_pending,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_REJECTED' 
        THEN 1 
    END)                                            AS total_rejected,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_RESUBMITTED' 
        THEN 1 
    END)                                            AS total_resubmitted,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_APPROVED' 
        THEN 1 
    END)                                            AS total_approved_freezed
FROM khasra_detail_dashboard k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
WHERE k.dist_id is not null
GROUP BY k.teh_name_e,k.dist_name_e
ORDER BY k.teh_name_e
            """,
        nativeQuery = true)
    Page<Map<String, Object>> getTehsilAnalyticReport(String search, PageRequest pageable);

@Query(value = """
        SELECT
       k.dist_name_e                               AS district_name,
    k.teh_name_e                                    AS tehsil_name,
    k.vill_name_e                                   AS village_name,
    COUNT(DISTINCT kd.khewat_id)                    AS total_khewats,
    COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') 
        THEN kd.khewat_id 
    END)                                            AS total_khewats_edited,
    COUNT(DISTINCT kh.kh_khata_id)                  AS total_khatas,
    COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') 
        THEN kh.kh_khata_id 
    END)                                            AS total_khatas_edited,
    COUNT(DISTINCT k.khasra_id)                     AS total_khasras,
    COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_EDITED') 
        THEN k.khasra_id 
    END)                                            AS total_khasras_edited,
	 COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_UNDER_VERIFICATION') 
        THEN k.khasra_id 
    END)                                            AS total_khasras_directly_submitted,
    COUNT(CASE 
        WHEN k.status IN (
            'JAMABANDI_EDITED',
            'JAMABANDI_RESUBMITTED',
            'JAMABANDI_UNDER_VERIFICATION'
        )
        THEN 1 
    END)                                            AS khasra_pending_checker,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_VERIFIED' 
        THEN 1 
    END)                                            AS khasra_pending_approver,
    COUNT(CASE 
        WHEN k.status NOT IN ('JAMABANDI_EDITED','JAMABANDI_UNDER_VERIFICATION') 
        THEN 1 
    END)                                            AS total_pending,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_REJECTED' 
        THEN 1 
    END)                                            AS total_rejected,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_RESUBMITTED' 
        THEN 1 
    END)                                            AS total_resubmitted,
    COUNT(CASE 
        WHEN k.status = 'JAMABANDI_APPROVED' 
        THEN 1 
    END)                                            AS total_approved_freezed
FROM khasra_detail_dashboard k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
WHERE k.status IS NOT NULL
GROUP BY k.vill_name_e,k.teh_name_e,k.dist_name_e
ORDER BY k.vill_name_e
        """,
    nativeQuery = true)
    Page<Map<String, Object>> getVillageAnalyticReport(String search, PageRequest pageable);

}
