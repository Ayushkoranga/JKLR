package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmKhasraDetailRepository extends JpaRepository<JmKhasraDetail, String> {

    @Query(value = """
                      SELECT
                      	ks.khasra_id as id,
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

            LEFT JOIN LATERAL (
                SELECT
                    string_agg(DISTINCT st.soil_name_u, ', ') AS qism_zameen,
                    string_agg(DISTINCT sd.soil_typ_id::text, ', ') AS soil_typ_id_list
                FROM jm_soil_detail sd
                JOIN jk_soil_typ st ON sd.soil_typ_id = st.soil_id
                WHERE sd.khasra_id = ks.khasra_id
            ) s ON TRUE

            LEFT JOIN LATERAL (
                SELECT
                    string_agg(DISTINCT it.irr_name_u, ', ') AS irrigation_source,
                    string_agg(DISTINCT ig.irr_typ_id::text, ', ') AS irr_typ_id_list
                FROM jm_irrigation_detail ig
                JOIN jk_irrigation_typ it ON ig.irr_typ_id = it.irr_id
                WHERE ig.khasra_id = ks.khasra_id
            ) i ON TRUE

            LEFT JOIN LATERAL (
                SELECT
                    string_agg(DISTINCT md.mut_no::text, ', ') AS mutation_no_list,
                    string_agg(DISTINCT mt.mut_type_u, ', ') AS mutation_type_list
                FROM jm_mutation_detail md
                JOIN jk_mutation mt ON md.mut_type = mt.mut_id
                WHERE md.khasra_id = ks.khasra_id
            ) m ON TRUE

            where (:villages IS NULL OR ks.village_id IN (:villages))

                        AND (
                :searchText IS NULL OR :searchText = '' OR
                LOWER(CAST(ks.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) 

                 )

                            """, nativeQuery = true)
    Page<JamabandiSummaryDto> findAllJamabandi(
            @Param("searchText") String searchText, @Param("villages") List<Long> villages,
            Pageable pageable);

    @Query(value = """
                      SELECT
                     count(*)
            FROM jm_khasra_detail ks
            JOIN jm_khewat_detail k ON ks.khewat_id = k.khewat_id
            JOIN jm_khewat_khata h ON ks.kh_khata_id = h.kh_khata_id

            LEFT JOIN LATERAL (
                SELECT
                    string_agg(DISTINCT st.soil_name_u, ', ') AS qism_zameen,
                    string_agg(DISTINCT sd.soil_typ_id::text, ', ') AS soil_typ_id_list
                FROM jm_soil_detail sd
                JOIN jk_soil_typ st ON sd.soil_typ_id = st.soil_id
                WHERE sd.khasra_id = ks.khasra_id
            ) s ON TRUE

            LEFT JOIN LATERAL (
                SELECT
                    string_agg(DISTINCT it.irr_name_u, ', ') AS irrigation_source,
                    string_agg(DISTINCT ig.irr_typ_id::text, ', ') AS irr_typ_id_list
                FROM jm_irrigation_detail ig
                JOIN jk_irrigation_typ it ON ig.irr_typ_id = it.irr_id
                WHERE ig.khasra_id = ks.khasra_id
            ) i ON TRUE

            LEFT JOIN LATERAL (
                SELECT
                    string_agg(DISTINCT md.mut_no::text, ', ') AS mutation_no_list,
                    string_agg(DISTINCT mt.mut_type_u, ', ') AS mutation_type_list
                FROM jm_mutation_detail md
                JOIN jk_mutation mt ON md.mut_type = mt.mut_id
                WHERE md.khasra_id = ks.khasra_id
            ) m ON TRUE

            where (:villages IS NULL OR ks.village_id IN (:villages))

                            """, nativeQuery = true)
    Map<String, Object> findJamabandiCount(List<Long> villages);

}
