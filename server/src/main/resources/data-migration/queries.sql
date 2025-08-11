SELECT jkd.dist_id, jkd.dist_name_e, jkt.teh_id, jkt.teh_name_e
FROM jk_district jkd 
INNER JOIN jk_tehsil jkt ON jkd.dist_id = jkt.dist_id
ORDER BY jkd.dist_name_e, jkt.teh_name_e