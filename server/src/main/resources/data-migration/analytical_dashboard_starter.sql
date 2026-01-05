
CREATE TABLE khasra_detail_dashboard (
    khasra_id        text PRIMARY KEY,
    khewat_id        text,
    kh_khata_id      text,
    status           text,
    update_date      timestamp,
    dist_id          numeric,
    dist_name_e      text,
    teh_id           numeric,
    teh_name_e       text,
    vill_id          numeric,
    vill_name_e      text,
    master_error_id  numeric,
    sub_error_id     numeric
);


INSERT INTO khasra_detail_dashboard
SELECT
    jkd.khasra_id,
    jkd.khewat_id,
    jkd.kh_khata_id,
    jkd.status,
    jkd.update_date,

    v.dist_id,
    v.dist_name_e,
    v.teh_id,
    v.teh_name_e,
    v.vill_id,
    v.vill_name_e,

    jkd.master_error_id,
    jkd.sub_error_id
FROM jm_khasra_detail jkd
LEFT JOIN vw_jk_district_tehsil_village v
       ON v.vill_id = jkd.village_id;

CREATE OR REPLACE FUNCTION sync_khasra_dashboard()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO khasra_detail_dashboard (
        khasra_id,
        khewat_id,
        kh_khata_id,
        status,
        update_date,
        dist_id,
        dist_name_e,
        teh_id,
        teh_name_e,
        vill_id,
        vill_name_e,
        master_error_id,
        sub_error_id
    )
    SELECT
        NEW.khasra_id,
        NEW.khewat_id,
        NEW.kh_khata_id,
        NEW.status,
        NEW.update_date,
        v.dist_id,
        v.dist_name_e,
        v.teh_id,
        v.teh_name_e,
        v.vill_id,
        v.vill_name_e,
        NEW.master_error_id,
        NEW.sub_error_id
    FROM vw_jk_district_tehsil_village v
    WHERE v.vill_id = NEW.village_id

    ON CONFLICT (khasra_id)
    DO UPDATE SET
        khewat_id       = EXCLUDED.khewat_id,
        kh_khata_id     = EXCLUDED.kh_khata_id,
        status          = EXCLUDED.status,
        update_date     = EXCLUDED.update_date,
        dist_id         = EXCLUDED.dist_id,
        dist_name_e     = EXCLUDED.dist_name_e,
        teh_id          = EXCLUDED.teh_id,
        teh_name_e      = EXCLUDED.teh_name_e,
        vill_id         = EXCLUDED.vill_id,
        vill_name_e     = EXCLUDED.vill_name_e,
        master_error_id = EXCLUDED.master_error_id,
        sub_error_id    = EXCLUDED.sub_error_id;

    RETURN NEW;
END;
$$;


CREATE TRIGGER trg_sync_khasra_dashboard
AFTER INSERT OR UPDATE ON jm_khasra_detail
FOR EACH ROW
EXECUTE FUNCTION sync_khasra_dashboard();

CREATE INDEX CONCURRENTLY idx_khasra_All
ON khasra_detail_dashboard (dist_id,teh_id,vill_id, status,khewat_id,kh_khata_id,khasra_id,master_error_id,sub_error_id);

