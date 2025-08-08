-- Main filtering path
CREATE INDEX idx_village_teh_id ON jk_village(teh_id);
CREATE INDEX idx_khasra_village_id ON jm_khasra_detail(village_id);

-- Join paths
CREATE INDEX idx_khasra_khewat_id ON jm_khasra_detail(khewat_id);
CREATE INDEX idx_khasra_khata_id ON jm_khasra_detail(kh_khata_id);
CREATE INDEX idx_sdetail_khasra_id ON jm_soil_detail(khasra_id);
CREATE INDEX idx_irrig_khasra_id ON jm_irrigation_detail(khasra_id);
CREATE INDEX idx_mutdtl_khasra_id ON jm_mutation_detail(khasra_id);

-- Lookup tables
CREATE INDEX idx_sdetail_soil_typ_id ON jm_soil_detail(soil_typ_id);
CREATE INDEX idx_irrig_irr_typ_id ON jm_irrigation_detail(irr_typ_id);
CREATE INDEX idx_mutdtl_mut_type ON jm_mutation_detail(mut_type);


-- Khasra joins
CREATE INDEX idx_khasra_kh_khata_id ON jm_khasra_detail(kh_khata_id);

-- Soil joins
CREATE INDEX idx_soiltyp_soil_id ON jk_soil_typ(soil_id);

-- Irrigation joins
CREATE INDEX idx_irrig_typ_id ON jk_irrigation_typ(irr_id);

-- Mutation joins
CREATE INDEX idx_muttype_id ON jk_mutation(mut_id);

-- Useful for ORDER BY
CREATE INDEX idx_khewat_khasra ON jm_khasra_detail(khewat_id, khasra_no);

CREATE INDEX ON jm_khasra_detail (khewat_id);
CREATE INDEX ON jm_khasra_detail (kh_khata_id);
CREATE INDEX IF NOT EXISTS idx_soil_khasra_id ON jm_soil_detail(khasra_id);
CREATE INDEX IF NOT EXISTS idx_irr_khasra_id ON jm_irrigation_detail(khasra_id);
CREATE INDEX IF NOT EXISTS idx_mut_khasra_id ON jm_mutation_detail(khasra_id);


-- Jamabandi Summary
SELECT 
    k.khewat_no,
    k.old_khewat_no,
    h.khata_no,
    k.taraf_patti_nm,
    k.owner_str,
    h.kast_str,
    ks.khasra_no,
    ks.old_khasra_no,
    ks.khet_name,
    ks.area_kanal,
    ks.area_marla,
    s.qism_zameen,
    s.soil_typ_id_list,
    i.irrigation_source,
    i.irr_typ_id_list,
    m.mutation_no_list,
    m.mutation_type_list
FROM jm_khasra_detail ks
JOIN jm_khewat_detail k ON ks.khewat_id = k.khewat_id
JOIN jm_khewat_khata h ON ks.kh_khata_id = h.kh_khata_id

-- Soil aggregation
LEFT JOIN LATERAL (
    SELECT 
        string_agg(DISTINCT st.soil_name_u, ', ') AS qism_zameen,
        string_agg(DISTINCT sd.soil_typ_id::text, ', ') AS soil_typ_id_list
    FROM jm_soil_detail sd
    JOIN jk_soil_typ st ON sd.soil_typ_id = st.soil_id
    WHERE sd.khasra_id = ks.khasra_id
) s ON TRUE

-- Irrigation aggregation
LEFT JOIN LATERAL (
    SELECT 
        string_agg(DISTINCT it.irr_name_u, ', ') AS irrigation_source,
        string_agg(DISTINCT ig.irr_typ_id::text, ', ') AS irr_typ_id_list
    FROM jm_irrigation_detail ig
    JOIN jk_irrigation_typ it ON ig.irr_typ_id = it.irr_id
    WHERE ig.khasra_id = ks.khasra_id
) i ON TRUE

-- Mutation aggregation
LEFT JOIN LATERAL (
    SELECT 
        string_agg(DISTINCT md.mut_no::text, ', ') AS mutation_no_list,
        string_agg(DISTINCT mt.mut_type_u, ', ') AS mutation_type_list
    FROM jm_mutation_detail md
    JOIN jk_mutation mt ON md.mut_type = mt.mut_id
    WHERE md.khasra_id = ks.khasra_id
) m ON TRUE

ORDER BY k.khewat_no ASC, ks.khasra_no
LIMIT 10;
