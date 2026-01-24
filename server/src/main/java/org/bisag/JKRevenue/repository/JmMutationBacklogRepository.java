package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.DTO.BacklogMutationDto;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmMutationBacklogRepository extends JpaRepository<BacklogMutation, Long> {

    @Query(value = """
                          SELECT
                bkmut.id,
                bkmut.district_id,
                jkd.dist_name_e,
                bkmut.tehsil_id,
                jkt.teh_name_e,
                bkmut.village_id,
                jkv.vill_name_e,
                bkmut.old_khewat_no,
                bkmut.old_khata_no,
                bkmut.new_khata_no,
                bkmut.old_khasra_no,
                bkmut.new_khasra_no,
                bkmut.mutation_number,
                bkmut.mutation_type,
                bkmut.mutation_date,
                bkmut.remarks,
                bkmut.updated_owner_str,
                bkmut.patwari_name,             
                COALESCE(string_agg(DISTINCT soiltyp.soil_name_e::text, ', '), '') AS soil_type , 
				COALESCE(string_agg(DISTINCT sdetail.area_kanal::text, ', '), '') AS area_kanal ,   
				COALESCE(string_agg(DISTINCT sdetail.area_marla::text, ', '), '') AS area_marla ,    
				COALESCE(string_agg(DISTINCT sdetail.area_sqft_marabba::text, ', '), '') AS area_sqft_marabba,   
                bkmut.status,
                bkmut.officer_remark,
                bkmut.mutation_nature,
                
                bkmut.update_string,
                bkmut.kast_selected_str,
                bkmut.owner_selected_str,
                bkmut.old_khewat_id,
                bkmut.new_khewat_no,
                bkmut.new_khewat_id,
                bkmut.old_khata_id,
                bkmut.new_khata_id,
                bkmut.old_khasra_id,
                bkmut.new_khasra_id,
                bkmut.old_khasra_area_kanal,
                bkmut.old_khasra_area_marla,
                COALESCE(SUM(sdetail.area_marla), 0) AS sum_area_marla,
                COALESCE(SUM(sdetail.area_kanal), 0) AS sum_area_kanal,
                COALESCE(jmkd.is_area_exceed,false) AS isAreaExceed
            FROM jm_backlog_mutation bkmut
            LEFT JOIN jk_district jkd ON bkmut.district_id = jkd.dist_id
            LEFT JOIN jk_tehsil jkt ON bkmut.tehsil_id = jkt.teh_id
            LEFT JOIN jk_village jkv ON bkmut.village_id = jkv.vill_id
            LEFT JOIN mutation_soil_detail sdetail ON bkmut.id = sdetail.mutation_id
            LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_type_id = soiltyp.soil_id
            LEFT JOIN jm_khasra_detail jmkd ON jmkd.khasra_id=bkmut.old_khasra_id
            WHERE bkmut.village_id IN (:villId) AND jmkd.sft_delete= 1
                              AND (
                                  :searchText IS NULL OR :searchText = '' OR
                                  LOWER(CAST(id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))
                              )
             GROUP BY
             bkmut.id,
             jkd.dist_name_e,
             jkt.teh_name_e,
             jkv.vill_name_e,
             jmkd.is_area_exceed
                            ORDER BY id DESC
                        """, nativeQuery = true)
    Page<BacklogMutationDto> findAllBacklogMutation(
            @Param("searchText") String searchText,
            @Param("villId") Long villId,
            Pageable pageable);

}
