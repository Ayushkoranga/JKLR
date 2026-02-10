-- CREATE MATERIALIZED VIEW FOR REGISTRATIONS
CREATE MATERIALIZED VIEW public.registrations AS
WITH district_tehsil AS (
    SELECT dist_id, teh_id, dist_name_e, teh_name_e
    FROM vw_jk_district_tehsil_village
),
user_village AS (
    SELECT av.user_id, 
           string_agg(DISTINCT v.vill_name_e, ', ') AS village, 
           string_agg(DISTINCT av.village_id::text, ', ') AS village_id
    FROM assigned_villages av
    LEFT JOIN vw_jk_district_tehsil_village v ON v.vill_id = av.village_id
    GROUP BY av.user_id
)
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
    COALESCE(dt.dist_name_e, 'NA') AS district,
    u.district_id,
    COALESCE(dt.teh_name_e, 'NA') AS tehsil,
    u.tehsil_id,
    COALESCE(uv.village, 'NA') AS village,
    COALESCE(uv.village_id, 'NA') AS village_id,
    replace(SUBSTRING(r.name FROM 6), '_', ' ') AS role,
    r.name AS role_code,
    u.createdon,
    u.updatedon,
    u.isactive,
    u.is_dashboard_visible AS isdashboardvisible,
    u.user_scope AS userscope,
    u.uuid
FROM 
    users u
INNER JOIN user_roles ur ON u.id = ur.user_id
INNER JOIN roles r ON ur.role_id = r.id
LEFT JOIN district_tehsil dt ON u.district_id = dt.dist_id AND u.tehsil_id = dt.teh_id
LEFT JOIN user_village uv ON u.id = uv.user_id
GROUP BY 
    u.id, u.firstname, u.middlename, u.lastname, u.name, u.username, u.email, 
    u.masked_email, u.mobile, u.district_id, u.tehsil_id, r.name, 
    u.createdon, u.updatedon, u.isactive, u.is_dashboard_visible, u.user_scope, 
    u.uuid, dt.dist_name_e, dt.teh_name_e, uv.village, uv.village_id;

-- CREATE INDEXES FOR MATERIALIZED VIEW REGISTRATIONS
CREATE INDEX IF NOT EXISTS idx_registrations_id ON public.registrations (id);
CREATE INDEX IF NOT EXISTS idx_registrations_district_id ON public.registrations (district_id);
CREATE INDEX IF NOT EXISTS idx_registrations_tehsil_id ON public.registrations (tehsil_id);
CREATE INDEX IF NOT EXISTS idx_registrations_village_id ON public.registrations (village_id);
CREATE INDEX IF NOT EXISTS idx_registrations_role_code ON public.registrations (role_code);
CREATE INDEX IF NOT EXISTS idx_registrations_multi_checker_id_district_tehsil ON public.registrations (id, district_id, tehsil_id);
CREATE INDEX IF NOT EXISTS idx_registrations_name ON registrations(name);
CREATE INDEX IF NOT EXISTS idx_registrations_username ON registrations(username);
CREATE INDEX IF NOT EXISTS idx_registrations_email ON registrations(email);
CREATE INDEX IF NOT EXISTS idx_registrations_mobile ON registrations(mobile);
CREATE INDEX IF NOT EXISTS idx_registrations_createdon ON registrations(createdon);
CREATE INDEX IF NOT EXISTS idx_registrations_updatedon ON registrations(updatedon);
CREATE INDEX IF NOT EXISTS idx_registrations_isactive ON registrations(isactive);
CREATE INDEX IF NOT EXISTS idx_registrations_isdashboardvisible ON registrations(isdashboardvisible);
CREATE INDEX IF NOT EXISTS idx_registrations_userscope ON registrations(userscope);
CREATE INDEX IF NOT EXISTS idx_registrations_uuid ON registrations(uuid);

-- CREATE FUNCTION FOR REFRESHING MATERIALIZED VIEW REGISTRATIONS
CREATE OR REPLACE FUNCTION refresh_registrations_mv()
RETURNS trigger AS $$
BEGIN
    -- Prevent recursive refresh
    IF pg_trigger_depth() > 1 THEN
        RETURN NULL;
    END IF;

    REFRESH MATERIALIZED VIEW public.registrations;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- CREATE TRIGGER FOR TRIGGERING THE FUNCTION FOR REFRESHING MATERIALIZED VIEW REGISTRATIONS [users table]
CREATE TRIGGER trg_users_refresh_registrations_mv
AFTER INSERT OR UPDATE OR DELETE
ON users
FOR EACH STATEMENT
EXECUTE FUNCTION refresh_registrations_mv();

-- CREATE TRIGGER FOR TRIGGERING THE FUNCTION FOR REFRESHING MATERIALIZED VIEW REGISTRATIONS [assigned_villages table]
CREATE TRIGGER trg_users_refresh_registrations_mv
AFTER INSERT OR UPDATE OR DELETE
ON assigned_villages
FOR EACH STATEMENT
EXECUTE FUNCTION refresh_registrations_mv();