-- district wise

SELECT
    v.dist_name_e                                   AS district_name,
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
        WHEN k.status IN ('JAMABANDI_EDITED', 'JAMABANDI_RESUBMITTED', 'JAMABANDI_UNDER_VERIFICATION') 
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
FROM jm_khasra_detail k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.village_id
WHERE k.status IS NOT NULL
GROUP BY v.dist_name_e
ORDER BY v.dist_name_e


-- tehsil wise

SELECT
	v.dist_name_e                               AS district_name,
    v.teh_name_e                                    AS tehsil_name,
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
FROM jm_khasra_detail k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.village_id
WHERE k.status IS NOT NULL
GROUP BY v.teh_name_e,dist_name_e
ORDER BY v.teh_name_e;

-- village wise
SELECT
    v.vill_name_e                                   AS village_name,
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
FROM jm_khasra_detail k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.village_id
WHERE k.status IS NOT NULL
GROUP BY v.vill_name_e
ORDER BY v.vill_name_e;


CREATE INDEX IF NOT EXISTS idx_khasra_status ON jm_khasra_detail(status);
CREATE INDEX IF NOT EXISTS idx_khasra_village ON jm_khasra_detail(village_id)


--district,tehsil and village all included

SELECT
	v.dist_name_e                                   AS district_name,
    v.teh_name_e                                   AS tehsil_name,
    v.vill_name_e                                   AS village_name,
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
        WHEN k.status !='JAMABANDI_SUBMITTED' 
        THEN k.khasra_id 
    END)                                            AS total_khasras_edited,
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
        WHEN k.status <> 'JAMABANDI_APPROVED' 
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
    END)                                            AS total_approved
FROM jm_khasra_detail k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.village_id
WHERE k.status IS NOT NULL
GROUP BY v.vill_name_e,v.dist_name_e,v.teh_name_e
ORDER BY v.vill_name_e;



-- final query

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
        WHEN k.status !='JAMABANDI_SUBMITTED'
        THEN k.khasra_id 
    END)                                            AS total_khasras_edited,
	 COUNT(DISTINCT CASE 
        WHEN k.status in ('JAMABANDI_SUBMITTED') 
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
FROM jm_khasra_detail k
LEFT JOIN jm_khewat_detail kd
       ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
       ON kh.kh_khata_id = k.kh_khata_id
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = k.village_id
WHERE k.status IS NOT NULL
GROUP BY v.vill_name_e,v.dist_name_e,v.teh_name_e
ORDER BY v.vill_name_e;