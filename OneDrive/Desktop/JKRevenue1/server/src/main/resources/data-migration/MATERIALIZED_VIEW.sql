-- CREATE MATERIALIZED VIEW FOR REGISTRATIONS
CREATE MATERIALIZED VIEW IF NOT EXISTS public.registrations
TABLESPACE pg_default
AS

WITH district_map AS (
    SELECT DISTINCT
        dist_id,
        dist_name_e
    FROM vw_jk_district_tehsil_village
),

district_tehsil_map AS (
    SELECT DISTINCT
        dist_id,
        teh_id,
        dist_name_e,
        teh_name_e
    FROM vw_jk_district_tehsil_village
),

user_village AS (
    SELECT
        av.user_id,
        string_agg(DISTINCT v.vill_name_e::text, ', ') AS village,
        string_agg(DISTINCT av.village_id::text, ', ') AS village_id
    FROM assigned_villages av
    LEFT JOIN vw_jk_district_tehsil_village v
        ON v.vill_id = av.village_id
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

    COALESCE(dm.dist_name_e, dtm.dist_name_e, 'NA') AS district,
    u.district_id,

    COALESCE(dtm.teh_name_e, 'NA') AS tehsil,
    u.tehsil_id,

    COALESCE(uv.village, 'NA') AS village,
    COALESCE(uv.village_id, 'NA') AS village_id,

    REPLACE(SUBSTRING(r.name FROM 6), '_', ' ') AS role,
    r.name AS role_code,

    u.user_scope AS userscope,
    u.isactive,
    u.is_dashboard_visible AS isdashboardvisible,
    u.profile_updated AS isprofileupdated,
    u.uuid,
    u.createdon,
    u.updatedon

FROM users u

JOIN user_roles ur
    ON u.id = ur.user_id

JOIN roles r
    ON ur.role_id = r.id

-- SAFE DISTRICT JOIN (no duplication risk)
LEFT JOIN district_map dm
    ON u.district_id = dm.dist_id
   AND r.name = 'ROLE_DISTRICT_ADMIN'

-- NORMAL TEHSIL JOIN
LEFT JOIN district_tehsil_map dtm
    ON u.district_id = dtm.dist_id
   AND u.tehsil_id = dtm.teh_id
   AND r.name <> 'ROLE_DISTRICT_ADMIN'

LEFT JOIN user_village uv
    ON u.id = uv.user_id

WITH DATA;

ALTER TABLE public.registrations OWNER TO postgres;


-- =========================================================
-- 🔑 PRIMARY KEY (required for concurrent refresh)
-- =========================================================
CREATE UNIQUE INDEX IF NOT EXISTS ux_registrations_id
ON public.registrations (id);

-- =========================================================
-- ⚡ CORE FILTERING (reduced & optimized)
-- =========================================================
CREATE INDEX IF NOT EXISTS idx_registrations_role
ON public.registrations (role_code);

CREATE INDEX IF NOT EXISTS idx_registrations_district_tehsil_role
ON public.registrations (district_id, tehsil_id, role_code);

CREATE INDEX IF NOT EXISTS idx_registrations_active_role
ON public.registrations (isactive, role_code);

-- =========================================================
-- 🔎 SEARCH INDEXES (TRIGRAM)
-- =========================================================
CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_registrations_name_trgm
ON public.registrations USING gin (name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_registrations_username_trgm
ON public.registrations USING gin (username gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_registrations_email_trgm
ON public.registrations USING gin (email gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_registrations_mobile_trgm
ON public.registrations USING gin (mobile gin_trgm_ops);

-- =========================================================
-- 📅 SORTING OPTIMIZATION
-- =========================================================
CREATE INDEX IF NOT EXISTS idx_registrations_createdon
ON public.registrations (createdon DESC);

CREATE INDEX IF NOT EXISTS idx_registrations_updatedon
ON public.registrations (updatedon DESC);

-- =========================================================
-- 📊 DASHBOARD FILTER OPTIMIZATION
-- =========================================================
CREATE INDEX IF NOT EXISTS idx_registrations_dashboard
ON public.registrations (role_code, district_id)
WHERE isdashboardvisible = true;

ANALYZE public.registrations;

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