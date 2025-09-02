SELECT jkd.dist_id, jkd.dist_name_e, jkt.teh_id, jkt.teh_name_e, jkv.vill_id, jkv.vill_name_e
FROM jk_district jkd 
INNER JOIN jk_tehsil jkt ON jkd.dist_id = jkt.dist_id
INNER JOIN jk_village jkv ON jkt.teh_id = jkv.teh_id
ORDER BY jkd.dist_name_e, jkt.teh_name_e, jkv.vill_name_e


ALTER TABLE jm_soil_detail ALTER COLUMN soil_typ_id TYPE VARCHAR(100)

SELECT 
    column_name,
    data_type,
    character_maximum_length
FROM 
    information_schema.columns
WHERE 
    table_name = 'jm_soil_detail'
    AND column_name = 'soil_typ_id';