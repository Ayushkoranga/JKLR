SELECT * FROM users;


ALTER TABLE users
ALTER COLUMN village_id DROP DEFAULT;


ALTER TABLE users
ALTER COLUMN village_id
TYPE BIGINT[]
USING 
    CASE
        WHEN village_id IS NULL THEN '{}'
        ELSE ARRAY[village_id]
    END;


CREATE INDEX idx_users_village_id
ON users
USING GIN (village_id);



CREATE OR REPLACE VIEW public.registrations AS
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

    -- 🔹 Village names as array: {}, {Doda}, {Doda,Jammu}
    COALESCE(
        array_agg(DISTINCT jkv.vill_name_e ORDER BY jkv.vill_name_e)
            FILTER (WHERE jkv.vill_name_e IS NOT NULL),
        '{}'
    ) AS village,

    -- 🔹 Village IDs as array: {}, {1}, {1,2,3}
    COALESCE(
        array_agg(DISTINCT jkv.vill_id ORDER BY jkv.vill_id)
            FILTER (WHERE jkv.vill_id IS NOT NULL),
        '{}'
    ) AS village_id,

    replace(SUBSTRING(r.name FROM 6), '_', ' ') AS role,
    u.createdon,
    u.updatedon,
    u.isactive,
    u.is_dashboard_visible AS isdashboardvisible,
    u.user_scope AS userscope,
    u.uuid

FROM users u
JOIN user_roles ur ON u.id = ur.user_id
JOIN roles r ON ur.role_id = r.id

LEFT JOIN jk_district jkd ON u.district_id = jkd.dist_id
LEFT JOIN jk_tehsil jkt ON u.tehsil_id = jkt.teh_id

-- 🔥 Proper array handling
LEFT JOIN LATERAL unnest(u.village_id) AS vid(village_id) ON TRUE
LEFT JOIN jk_village jkv ON jkv.vill_id = vid.village_id

GROUP BY
    u.id,
    u.firstname,
    u.middlename,
    u.lastname,
    u.name,
    u.username,
    u.email,
    u.masked_email,
    u.mobile,
    jkd.dist_name_e,
    jkd.dist_id,
    jkt.teh_name_e,
    jkt.teh_id,
    r.name,
    u.createdon,
    u.updatedon,
    u.isactive,
    u.is_dashboard_visible,
    u.user_scope,
    u.uuid

ORDER BY
    jkd.dist_name_e,
    jkt.teh_name_e;