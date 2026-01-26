TRUNCATE TABLE users, roles RESTART IDENTITY CASCADE;
TRUNCATE TABLE userhistory RESTART IDENTITY CASCADE;
TRUNCATE TABLE user_audit_trail RESTART IDENTITY CASCADE;
ALTER TABLE roles DROP CONSTRAINT roles_name_check;
DROP MATERIALIZED VIEW jm_khasra_summary_mv;

INSERT INTO roles (name)
VALUES ('ROLE_MASTER_ADMIN'), ('ROLE_SUPER_ADMIN'), ('ROLE_DISTRICT_ADMIN'), ('ROLE_TEHSILDAR'), ('ROLE_NAIB_TEHSILDAR'), ('ROLE_PATWARI'), ('ROLE_USER'), ('ROLE_GIRDAWAR'), ('ROLE_JKRP'), ('ROLE_NGDRS');

CREATE INDEX IF NOT EXISTS idx_users_district_id ON users(district_id);
CREATE INDEX IF NOT EXISTS idx_users_tehsil_id ON users(tehsil_id);
CREATE INDEX IF NOT EXISTS idx_users_village_id ON users(village_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX IF NOT EXISTS idx_user_roles_role_id ON user_roles(role_id);

CREATE INDEX IF NOT EXISTS idx_khasra_kh_khata_id ON jm_khasra_detail(kh_khata_id);
CREATE INDEX IF NOT EXISTS idx_soiltyp_soil_id ON jk_soil_typ(soil_id);
CREATE INDEX IF NOT EXISTS idx_irrig_typ_id ON jk_irrigation_typ(irr_id);
CREATE INDEX IF NOT EXISTS idx_muttype_id ON jk_mutation(mut_id);
CREATE INDEX IF NOT EXISTS idx_khewat_khasra ON jm_khasra_detail(khewat_id, khasra_no);
CREATE INDEX IF NOT EXISTS idx_jm_khasra_detail_khewat_id ON jm_khasra_detail (khewat_id);
CREATE INDEX IF NOT EXISTS idx_jm_khasra_detail_kh_khata_id ON jm_khasra_detail (kh_khata_id);
CREATE INDEX IF NOT EXISTS idx_jm_khasra_detail_status ON jm_khasra_detail (status);
CREATE INDEX IF NOT EXISTS idx_soil_khasra ON jm_soil_detail(khasra_id);
CREATE INDEX IF NOT EXISTS idx_irrig_khasra ON jm_irrigation_detail(khasra_id);
CREATE INDEX IF NOT EXISTS idx_mut_khasra ON jm_mutation_detail(khasra_id);
CREATE INDEX IF NOT EXISTS idx_khasra_khewat ON jm_khasra_detail(khewat_id);
CREATE INDEX IF NOT EXISTS idx_khasra_khata ON jm_khasra_detail(kh_khata_id);


-- View for users table
CREATE VIEW registrations AS (
SELECT
	u.id,
	u.firstname,
	u.middlename,
	u.lastname,
    u.name,
    u.username,
    u.email,
	u.masked_email AS maskedemail,
    u.mobile,
    COALESCE(jkd.dist_name_e, 'NA') AS district,
	jkd.dist_id AS district_id,
    COALESCE(jkt.teh_name_e, 'NA') AS tehsil,
	jkt.teh_id AS tehsil_id,
    COALESCE(jkv.vill_name_e, 'NA') AS village,
	jkv.vill_id AS village_id,
    REPLACE(SUBSTRING(r.name FROM 6), '_', ' ') AS role,
    u.createdon,
    u.updatedon,
	u.isactive,
	u.is_dashboard_visible AS isdashboardvisible,
	u.user_scope AS userscope,
	u.uuid
FROM 
    users u
JOIN 
    user_roles ur ON u.id = ur.user_id
JOIN 
    roles r ON ur.role_id = r.id
LEFT JOIN 
    jk_district jkd ON u.district_id = jkd.dist_id
LEFT JOIN 
    jk_tehsil jkt ON u.tehsil_id = jkt.teh_id
LEFT JOIN 
    jk_village jkv ON u.village_id = jkv.vill_id
ORDER BY 
    jkd.dist_name_e, jkt.teh_name_e, jkv.vill_name_e
);

-- View for district_tehsil_village master table
CREATE OR REPLACE VIEW public.vw_jk_district_tehsil_village
 AS
 SELECT jkd.dist_id,
    jkd.dist_name_e,
    jkt.teh_id,
    jkt.teh_name_e,
    jkv.vill_id,
    jkv.vill_name_e,
    jkv.vill_name_u
   FROM jk_district jkd
     JOIN jk_tehsil jkt ON jkd.dist_id = jkt.dist_id
     JOIN jk_village jkv ON jkt.teh_id::numeric = jkv.teh_id;
ALTER TABLE public.vw_jk_district_tehsil_village
    OWNER TO postgres;


-- set status JAMABANDI_SUBMITTED in jm_khasra_detail
UPDATE jm_khasra_detail SET status = 'JAMABANDI_SUBMITTED';

-- Entry of legacy jamabandi record in jamabandi history table
INSERT INTO jamabandi_history (
    khasra_id,
    khewat_no,
    old_khewat_no,
    taraf_patti_nm,
    owner_str,
    khata_no,
    kast_str,
    khasra_no,
    old_khasra_no,
    khet_name,
    area_kanal,
    area_marla,
    qism_zameen,
    soil_typ_id_list,
    irrigation_source,
    irr_typ_id_list,
    mutation_no_list,
    mutation_type_list,
    khewat_id,
    khata_id,
    status,
	remark,
	updated_by,
	updated_date
)
SELECT
    khasra.khasra_id,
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
    string_agg(DISTINCT soiltyp.soil_name_e::text, ', ') AS qism_zameen,
    string_agg(DISTINCT sdetail.soil_typ_id::text, ', ') AS soil_typ_id_list,
    string_agg(DISTINCT irrtype.irr_name_e, ', ') AS irrigation_source,
    string_agg(DISTINCT irrig.irr_typ_id::text, ', ') AS irr_typ_id_list,
    string_agg(DISTINCT mutdtl.mut_no::text, ', ') AS mutation_no_list,
    string_agg(DISTINCT muttype.mut_type_e, ', ') AS mutation_type_list,
    khasra.khewat_id,
    khata.kh_khata_id,
    khasra.status,
	'LEGACY_JAMABANDI' AS remark,
	0 AS updated_by,
	NOW() AS updated_date
FROM jm_khasra_detail khasra
LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
LEFT JOIN jm_irrigation_detail irrig ON khasra.khasra_id = irrig.khasra_id
LEFT JOIN jk_irrigation_typ irrtype ON irrig.irr_typ_id = irrtype.irr_id
LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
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
ORDER BY khewat.khewat_no ASC, khasra.khasra_no;

alter table if exists jm_khasra_detail add column is_area_exceed boolean;

UPDATE jm_khasra_detail SET is_area_exceed = false;


-- CREATED VIEW FOR SUPERADMIN DASHBOARD 

CREATE VIEW vw_jamabandi_village_base AS
SELECT
    v.dist_id,
    v.dist_name_e,
    v.teh_id,
    v.teh_name_e,
    v.vill_id,
    v.vill_name_e,

    COUNT(DISTINCT kd.khewat_id) AS total_khewats,
    COUNT(DISTINCT CASE WHEN k.status = 'JAMABANDI_EDITED' THEN kd.khewat_id END) AS edited_khewats,

    COUNT(DISTINCT kh.kh_khata_id) AS total_khatas,
    COUNT(DISTINCT CASE WHEN k.status = 'JAMABANDI_EDITED' THEN kh.kh_khata_id END) AS edited_khatas,

    COUNT(DISTINCT k.khasra_id) AS total_khasras,
    COUNT(DISTINCT CASE WHEN k.status = 'JAMABANDI_EDITED' THEN k.khasra_id END) AS edited_khasras,

    COUNT(*) FILTER (
        WHERE k.status IN (
            'JAMABANDI_EDITED',
            'JAMABANDI_RESUBMITTED',
            'JAMABANDI_UNDER_VERIFICATION'
        )
    ) AS pending_checker,

    COUNT(*) FILTER (WHERE k.status = 'JAMABANDI_VERIFIED') AS pending_approver,

    COUNT(*) FILTER (
        WHERE k.status IN (
            'JAMABANDI_EDITED',
            'JAMABANDI_RESUBMITTED',
            'JAMABANDI_UNDER_VERIFICATION',
            'JAMABANDI_VERIFIED'
        )
    ) AS total_pending,

    COUNT(*) FILTER (WHERE k.status = 'JAMABANDI_RESUBMITTED') AS total_resubmitted,
    COUNT(*) FILTER (WHERE k.status = 'JAMABANDI_APPROVED') AS total_approved_freezed,
    COUNT(*) FILTER (WHERE k.status = 'JAMABANDI_REJECTED') AS total_rejected,
    COUNT(*) FILTER (WHERE k.status = 'JAMABANDI_SUBMITTED') AS total_submitted

FROM jm_khasra_detail k
JOIN vw_jk_district_tehsil_village v
  ON v.vill_id = k.village_id
LEFT JOIN jm_khewat_detail kd
  ON kd.khewat_id = k.khewat_id
LEFT JOIN jm_khewat_khata kh
  ON kh.kh_khata_id = k.kh_khata_id
WHERE k.status IS NOT NULL
GROUP BY
    v.dist_id, v.dist_name_e,
    v.teh_id, v.teh_name_e,
    v.vill_id, v.vill_name_e;
