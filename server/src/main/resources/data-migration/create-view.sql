-- View for users table
CREATE VIEW registrations AS (
SELECT 
    u.name,
    u.username,
    u.email,
    u.mobile,
    COALESCE(jkd.dist_name_e, 'NA') AS district,
    COALESCE(jkt.teh_name_e, 'NA') AS tehsil,
    COALESCE(jkv.vill_name_e, 'NA') AS village,
    REPLACE(SUBSTRING(r.name FROM 6), '_', ' ') AS role,
    u.createdon,
    u.updatedon,
    u.id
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
