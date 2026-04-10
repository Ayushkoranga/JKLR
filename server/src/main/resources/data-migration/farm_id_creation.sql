-- FOR LEGACY RECORDS

-- CREATE FARMID BY DEFAULT
ALTER TABLE jm_khasra_detail
ADD COLUMN farm_id VARCHAR(14) DEFAULT 'JK' || LPAD(CAST(FLOOR(random() * 1000000000000) AS TEXT), 12, '0');

-- FIND DUPICATE FARMIDS IF ANY
SELECT farm_id, COUNT(*)
FROM jm_khasra_detail
GROUP BY farm_id
HAVING COUNT(*) > 1;

-- UPDATE DUPLICATE FARMIDS IF ANY
WITH duplicate_farm_ids AS (
    SELECT farm_id
    FROM jm_khasra_detail
    GROUP BY farm_id
    HAVING COUNT(*) > 1
)
UPDATE jm_khasra_detail
SET farm_id = 'JK' || LPAD(CAST(FLOOR(random() * 1000000000000) AS TEXT), 12, '0')
WHERE farm_id IN (SELECT farm_id FROM duplicate_farm_ids);

-- CREATE CONTRAINT ON FARMID COLUMN
ALTER TABLE jm_khasra_detail
ADD CONSTRAINT unique_farm_id UNIQUE (farm_id);

-- CREATE INDEX ON FARMID IF NOT EXISTS
CREATE INDEX IF NOT EXISTS idx_farm_id ON jm_khasra_detail(farm_id);

-- CREATE TRIGGER FUNCTION FOR GENERATING UNIQUE FARMID - FOR NEW RECORDS
CREATE OR REPLACE FUNCTION regenerate_farm_id() 
RETURNS TRIGGER AS $$
BEGIN
   LOOP
      NEW.farm_id := 'JK' || LPAD(CAST(FLOOR(random() * 1000000000000) AS TEXT), 12, '0');
      EXIT WHEN NOT EXISTS (SELECT 1 FROM jm_khasra_detail WHERE farm_id = NEW.farm_id);
   END LOOP;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- CREATE TRIGGER FOR FUTURE INSERTIONS
CREATE TRIGGER before_insert_farm_id
BEFORE INSERT ON jm_khasra_detail
FOR EACH ROW
EXECUTE FUNCTION regenerate_farm_id();


-- farm id data query
      SELECT * FROM (
                        SELECT
						vw.dist_id,
						vw.teh_id,
						vw.vill_id,
						vw.dist_name_e,
						vw.teh_name_e,
						vw.vill_name_e,
                        COALESCE(khewat.khewat_no, '') AS khewat_no,
                        COALESCE(khewat.old_khewat_no, '') AS old_khewat_no,
                        COALESCE(khewat.taraf_patti_nm, '') AS taraf_patti_nm,
                        COALESCE(khewat.owner_str, '') AS owner_str,
                        COALESCE(khewat.khewat_remark, '') AS khewat_remark,
                        COALESCE(khasra.khasra_remark, '') AS khasra_remark,
                        COALESCE(khata.khata_remarks, '') AS khata_remark,
                        COALESCE(khata.khata_no, '') AS khata_no,
                        COALESCE(khata.old_khata_no, '') AS old_khata_no,
                        COALESCE(khata.kast_str, '') AS kast_str,
                        COALESCE(khasra.khasra_no, '') AS khasra_no,
                        COALESCE(khasra.old_khasra_no, '') AS old_khasra_no,
                        COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                        COALESCE(sdetail.area_marla::text, '') AS area_marla,
                        COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
                        COALESCE(string_agg(DISTINCT sdetail.soil_typ_id::text, ', '), '') AS soil_typ_id_list,
                        COALESCE(string_agg(DISTINCT mutdtl.mut_no::text, ', '), '') AS mutation_no_list,
                        COALESCE(string_agg(DISTINCT muttype.mut_type_e, ', '), '') AS mutation_type_list,
                     
                        COALESCE(khata.laggan_mall, 0) AS laggan_mall,
                        COALESCE(khata.laggan_siva, 0) AS laggan_siva,
						khasra.farm_id
                        FROM jm_khasra_detail khasra
                        LEFT JOIN jm_khewat_detail khewat ON khasra.khewat_id = khewat.khewat_id
                        LEFT JOIN jm_khewat_khata khata ON khasra.kh_khata_id = khata.kh_khata_id
                        LEFT JOIN jm_soil_detail sdetail ON khasra.khasra_id = sdetail.khasra_id
                        LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
                        LEFT JOIN jm_mutation_detail mutdtl ON khasra.khasra_id = mutdtl.khasra_id
                        LEFT JOIN jk_mutation muttype ON mutdtl.mut_type = muttype.mut_id
						 LEFT JOIN vw_jk_district_tehsil_village vw on vw.vill_id=khasra.village_id
                       
                        WHERE  khasra.village_id in (select vill_id from vw_jk_district_tehsil_village where teh_id=238)
               

                        GROUP BY
                        khewat.khewat_no,
                        khewat.old_khewat_no,
                        khata.khata_no,
                        khewat.taraf_patti_nm,
                        khewat.owner_str,
                        khewat.khewat_remark,
                        khata.kast_str,
                        khasra.khasra_no,
                        khasra.old_khasra_no,
                        sdetail.area_kanal,
                        sdetail.area_marla,
                        khata.laggan_mall,
                        khata.laggan_siva,
                        soiltyp.soil_name_e,
                        khewat.status,
						khasra.khasra_remark,
						khata.khata_remarks,
						khata.old_khata_no,
						vw.dist_name_e,
						vw.teh_name_e,
						vw.vill_name_e,
						vw.vill_id,
						vw.dist_id,
						vw.teh_id,
						khasra.farm_id

                        ORDER BY
                        NULLIF(regexp_replace(khewat.khewat_no, '[^0-9]', '', 'g'), '')::numeric,
                        khewat.khewat_no,
                        NULLIF(regexp_replace(khata.khata_no, '[^0-9]', '', 'g'), '')::numeric,
                        khata.khata_no,
                        NULLIF(regexp_replace(khasra.khasra_no, '[^0-9]', '', 'g'), '')::numeric,
                        khasra.khasra_no
                ) q