SELECT jkd.dist_id, jkd.dist_name_e, jkt.teh_id, jkt.teh_name_e, jkv.vill_id, jkv.vill_name_e
FROM jk_district jkd 
INNER JOIN jk_tehsil jkt ON jkd.dist_id = jkt.dist_id
INNER JOIN jk_village jkv ON jkt.teh_id = jkv.teh_id
ORDER BY jkd.dist_name_e, jkt.teh_name_e, jkv.vill_name_e


ALTER TABLE jm_soil_detail ALTER COLUMN soil_typ_id TYPE VARCHAR(100)
ALTER TABLE jm_backlog_mutation DROP CONSTRAINT jm_backlog_mutation_status_check;


SELECT 
    column_name,
    data_type,
    character_maximum_length
FROM 
    information_schema.columns
WHERE 
    table_name = 'jm_soil_detail'
    AND column_name = 'soil_typ_id';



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
WHERE khasra.village_id = 3858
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


-- update khewat status query
select * from jm_backlog_mutation where village_id in (SELECT village_id
FROM jm_backlog_mutation
WHERE village_id IN (
    SELECT vill_id 
    FROM vw_jk_district_tehsil_village 
    WHERE dist_id = 1
)
GROUP BY village_id
HAVING COUNT(*) = COUNT(CASE WHEN status != 'MUTATION_APPROVED' THEN 1 END)
order by village_id
);

update jm_khewat_detail set status='MUTATION_UNDER_PROCESS' where village_id in (SELECT village_id
FROM jm_backlog_mutation
WHERE village_id IN (
    SELECT vill_id 
    FROM vw_jk_district_tehsil_village 
    WHERE dist_id = 1
)
GROUP BY village_id
HAVING COUNT(*) = COUNT(CASE WHEN status != 'MUTATION_APPROVED' THEN 1 END)
order by village_id
)


--nikhil 07042026 for dynamic remark as per mutation type


ALTER TABLE jk_mutation
ADD COLUMN seller character varying(255),
ADD COLUMN sellers character varying(255),
ADD COLUMN buyer character varying(255),
ADD COLUMN buyers character varying(255);

 

-- SALE DEED
UPDATE public.jk_mutation
	SET  seller='VENDOR', sellers='VENDORS', buyer='VENDEE', buyers='VENDEES'
	WHERE mut_id='M000000076';
	
-- GIFT DEED
UPDATE public.jk_mutation
	SET  seller='DONOR', sellers='DONORS', buyer='DONEE', buyers='DONEES'
	WHERE mut_id='M000000041';

-- EXCHANGE
UPDATE public.jk_mutation
	SET  seller='TRANSFEROR', sellers='TRANSFERORS', buyer='TRANSFEREE', buyers='TRANSFEREES'
	WHERE mut_id='M000000030';

-- FAMILY SETTLEMENT
UPDATE public.jk_mutation
	SET  seller='SETTLOR', buyer='SETTLEE'  
	WHERE mut_id='M000000038';


-- SEC 4 
UPDATE public.jk_mutation
	SET  seller='FORMER OWNER', sellers='FORMER OWNERS', buyer='PROSPECTIVE OWNER', buyers='PROSPECTIVE OWNERS'
	WHERE mut_id='M000000088';

-- SEC 8
UPDATE public.jk_mutation
	SET  seller='PROSPECTIVE OWNER', sellers='PROSPECTIVE OWNERS', buyer='PERFECT OWNER', buyers='PERFECT OWNERS'
	WHERE mut_id='M000000093';

-- ALLOTMENT
UPDATE public.jk_mutation
	SET  seller='ALLOTTER', buyer='ALLOTTEE'  
	WHERE mut_id='M000000007';


-- MORTGAGE
UPDATE public.jk_mutation
	SET  seller='MORTGAGOR', buyer='MORTGAGEE'  
	WHERE mut_id='M000000064';







--nikhil 01042026  sequence generator for khata and khewat

--created sequence for jmkhewatkhataid SR prefix

CREATE SEQUENCE IF NOT EXISTS jm_khewat_khata_seq
    START WITH 272198 -- Set this to the next value after the current max kh_khata_id in jm_khewat_khata
    INCREMENT BY 1
    NO MAXVALUE
    NO MINVALUE
    NO CYCLE;


SELECT setval('jm_khewat_khata_seq', 272209, true);


--for finding the latest record starting from different prefix like (SR, DI, etc)

SELECT 
    SUBSTRING(kh_khata_id FROM 1 FOR 2) AS prefix,
    COUNT(*) AS total_records,
    MAX(CAST(SUBSTRING(kh_khata_id FROM 3) AS BIGINT)) AS max_numeric_value
FROM jm_khewat_khata
GROUP BY prefix;


-- to check the current value and starting value in the sequence 

SELECT 
    sequencename,
    start_value,
    last_value,
    increment_by
FROM pg_sequences
WHERE sequencename = 'jm_khewat_khata_seq';


--**  dynamic sequence value setting for jmkhewatkhataid SR prefix
DO $$
DECLARE
    next_val BIGINT;
BEGIN
    SELECT COALESCE(MAX(CAST(SUBSTRING(kh_khata_id FROM 3) AS BIGINT)), 0) + 1
    INTO next_val
    FROM jm_khewat_khata
    WHERE kh_khata_id LIKE 'SR%';

    EXECUTE format(
        'CREATE SEQUENCE IF NOT EXISTS jm_khewat_khata_seq START WITH %s INCREMENT BY 1 NO MAXVALUE NO MINVALUE NO CYCLE',
        next_val
    );
END $$;


--for khasraId nikhil 09042026
-- find the maximum numeric value assigned for khasra_id starting with DI
SELECT 
    SUBSTRING(khasra_id FROM 1 FOR 2) AS prefix,
    COUNT(*) AS total_records,
    MAX(CAST(SUBSTRING(khasra_id FROM 3) AS BIGINT)) AS max_numeric_value
FROM jm_khasra_detail
GROUP BY prefix;

-- khasra_id sequencer creation

create sequence if not exists jm_khasra_detail_seq 
start with 6557391
increment by 1
no maxvalue
no minvalue
no cycle


select * from pg_sequences where sequencename='jm_khasra_detail_seq'

SELECT setval('jm_khasra_detail_seq', 6557391, true);

--** dynamic sequence value setting for khasra_id DI prefix
DO $$
DECLARE
    next_val BIGINT;
BEGIN
    SELECT COALESCE(MAX(CAST(SUBSTRING(khasra_id FROM 3) AS BIGINT)), 0) + 1
    INTO next_val
    FROM jm_khasra_detail
    WHERE khasra_id LIKE 'DI%';

    EXECUTE format(
        'CREATE SEQUENCE IF NOT EXISTS jm_khasra_detail_seq START WITH %s INCREMENT BY 1 NO MAXVALUE NO MINVALUE NO CYCLE',
        next_val
    );
END $$;


-- for mutation detail

SELECT 
    SUBSTRING(mutdtl_id FROM 1 FOR 2) AS prefix,
    COUNT(*) AS total_records,
    MAX(CAST(SUBSTRING(mutdtl_id FROM 3) AS BIGINT)) AS max_numeric_value
FROM jm_mutation_detail
GROUP BY prefix;

CREATE SEQUENCE IF NOT EXISTS jm_mutation_detail_seq
    START WITH 3078004
    INCREMENT BY 1
    NO MAXVALUE
    NO MINVALUE
    NO CYCLE;

SELECT setval('jm_mutation_detail_seq', 3078004, true);

--** dynamic sequence value setting for mutdtl_id DI prefix
DO $$
DECLARE
    next_val BIGINT;
BEGIN
    SELECT COALESCE(MAX(CAST(SUBSTRING(mutdtl_id FROM 3) AS BIGINT)), 0) + 1
    INTO next_val
    FROM jm_mutation_detail
    WHERE mutdtl_id LIKE 'DI%';

    EXECUTE format(
        'CREATE SEQUENCE IF NOT EXISTS jm_mutation_detail_seq START WITH %s INCREMENT BY 1 NO MAXVALUE NO MINVALUE NO CYCLE',
        next_val
    );
END $$;



-- for soil detail

SELECT 
    SUBSTRING(soil_id FROM 1 FOR 2) AS prefix,
    COUNT(*) AS total_records,
    MAX(CAST(SUBSTRING(soil_id FROM 3) AS BIGINT)) AS max_numeric_value
FROM jm_soil_detail
GROUP BY prefix;


CREATE SEQUENCE IF NOT EXISTS jm_soil_detail_seq
    START WITH 8810430
    INCREMENT BY 1
    NO MAXVALUE
    NO MINVALUE
    NO CYCLE;


SELECT setval('jm_soil_detail_seq', 8810430, true);

--** dynamic sequence value setting for soil_id DI prefix
DO $$
DECLARE
    next_val BIGINT;
BEGIN
    SELECT COALESCE(MAX(CAST(SUBSTRING(soil_id FROM 3) AS BIGINT)), 0) + 1
    INTO next_val
    FROM jm_soil_detail
    WHERE soil_id LIKE 'DI%';

    EXECUTE format(
        'CREATE SEQUENCE IF NOT EXISTS jm_soil_detail_seq START WITH %s INCREMENT BY 1 NO MAXVALUE NO MINVALUE NO CYCLE',
        next_val
    );
END $$;

--update khewat status by village

update jm_khewat_detail set status='' where village_id in (
	SELECT village_id
FROM jm_khasra_detail
WHERE village_id in (SELECT vill_id
FROM vw_jk_district_tehsil_village
WHERE dist_id = 22) and sft_delete=1
GROUP BY village_id
HAVING COUNT(*) = COUNT(CASE WHEN status = 'JAMABANDI_APPROVED' THEN 1 END)
order by village_id
	)
and status not in ('MUTATION_UNDER_PROCESS','')

--update khewat status by khewat_id
update jm_khewat_detail set status='' where khewat_id in (
	SELECT khewat_id
FROM jm_khasra_detail
WHERE village_id IN (
    SELECT vill_id
    FROM vw_jk_district_tehsil_village
    WHERE dist_id = 21
)
AND sft_delete = 1
GROUP BY khewat_id
HAVING 
    COUNT(*) = COUNT(CASE WHEN status = 'JAMABANDI_APPROVED' THEN 1 END)
ORDER BY khewat_id
	)
and status not in ('MUTATION_UNDER_PROCESS','')

update jm_khewat_detail set status='' where khewat_id in (select regexp_split_to_table(old_khewat_id, ',') AS split_id from jm_backlog_mutation where status='MUTATION_APPROVED');
update jm_khewat_detail set status='MUTATION_UNDER_PROCESS' where khewat_id in (select regexp_split_to_table(old_khewat_id, ',') AS split_id from jm_backlog_mutation where status!='MUTATION_APPROVED');

create index idx_khewat_status
on jm_khewat_detail (status)


-- Nikhil 04052026 for new owner module

INSERT INTO land_type (land_type_name) VALUES
('State Land'),
('Private land including shamilat sec 5 quantum'),
('Nazool'),
('Custodian'),
('Waqf'),
('Shamilat'),
('Common Land');


INSERT INTO land_sub_type (land_sub_type_name) VALUES
('Unallocated'),
('Transferred to Department');


INSERT INTO acquisition_type (acquisition_type_name) VALUES
('Inheritance'),
('Sale'),
('Not Found'),
('Others')



INSERT INTO ownership_type (ownership_type_name) VALUES
('Single'),
('Joint')

UPDATE jk_mutation
SET aquisition_type = 'Inheritance'
WHERE mut_id = 'M000000119';

UPDATE jk_mutation
SET acquisition_type = 'Sale'
WHERE mut_id in('M000000076', 'M000000077','M000000078');

UPDATE jk_mutation
SET acquisition_type = 'Others'
WHERE mut_id not in('M000000076', 'M000000077','M000000078','M000000119');

--04/05/2026 jamabandi lock module

update jk_village set status='DRAFT';
update jk_tehsil set status='DRAFT';
update jk_district set status='DRAFT'

DROP VIEW vw_jk_district_tehsil_village CASCADE;

CREATE OR REPLACE VIEW public.vw_jk_district_tehsil_village
 AS
 SELECT jkd.dist_id,
    jkd.dist_name_e,
	jkd.status as district_status,
    jkt.teh_id,
    jkt.teh_name_e,
	jkt.status as tehsil_status,
    jkv.vill_id,
    jkv.vill_name_e,
    jkv.vill_name_u,
	jkv.status as village_status
	
   FROM jk_district jkd
     JOIN jk_tehsil jkt ON jkd.dist_id = jkt.dist_id
     JOIN jk_village jkv ON jkt.teh_id::numeric = jkv.teh_id;
--after creating vw_jk_district_tehsil_village view create registrations view also


-- Nikhil 04052026 for new owner module

INSERT INTO land_type (land_type_name) VALUES
('State Land'),
('Private land including shamilat sec 5 quantum'),
('Nazool'),
('Custodian'),
('Waqf'),
('Shamilat'),
('Common Land');


INSERT INTO land_sub_type (land_sub_type_name) VALUES
('Unallocated'),
('Transferred to Department');


INSERT INTO ownership_type (ownership_type_name) VALUES
('Single'),
('Joint')

UPDATE jk_mutation
SET acquisition_type = 'Inheritance'
WHERE mut_id = 'M000000119';

UPDATE jk_mutation
SET acquisition_type = 'Sale'
WHERE mut_id in('M000000076', 'M000000077','M000000078');

UPDATE jk_mutation
SET acquisition_type = 'Others'
WHERE mut_id not in('M000000076', 'M000000077','M000000078','M000000119');

--13/05/2026 for jamabandi history remark update
update jamabandi_history set remark = null WHERE status='JAMABANDI_UPDATED_AFTER_MUTATION' 
ALTER TABLE users
ADD COLUMN profile_updated BOOLEAN DEFAULT FALSE;

--delete incorrect data
delete from jm_backlog_mutation where id in (206517,206109);
delete from deducted_soil_area where mutation_id in (206517,206109);
delete from new_owners where mutation_id in (206517,206109);
delete from mutation_cultivators where mutation_id in (206517,206109);
delete from mutation_soil_detail where mutation_id in (206517,206109);
delete from jamabandi_history where mutation_id in (206517,206109);
delete from new_owners_multiply_factor where mutation_id in (206517,206109);
