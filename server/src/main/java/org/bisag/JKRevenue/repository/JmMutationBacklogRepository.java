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
                bkmut.area_kanal,
                bkmut.area_marla,
                bkmut.patwari_name,             
                COALESCE(string_agg(DISTINCT soiltyp.soil_name_e::text, ', '), '') AS soil_type ,    -- ✅ optional: soil names
                bkmut.status,
                bkmut.officer_remark
            FROM jm_backlog_mutation bkmut
            LEFT JOIN jk_district jkd ON bkmut.district_id = jkd.dist_id
            LEFT JOIN jk_tehsil jkt ON bkmut.tehsil_id = jkt.teh_id
            LEFT JOIN jk_village jkv ON bkmut.village_id = jkv.vill_id
            LEFT JOIN jm_soil_detail sdetail ON bkmut.new_khasra_id = sdetail.khasra_id
            LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_typ_id = soiltyp.soil_id
            WHERE bkmut.village_id IN (:villId)
                              AND (
                                  :searchText IS NULL OR :searchText = '' OR
                                  LOWER(CAST(id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))
                              )
             GROUP BY
             bkmut.id,
             jkd.dist_name_e,
             jkt.teh_name_e,
             jkv.vill_name_e
                            ORDER BY id DESC
                        """, nativeQuery = true)
    Page<BacklogMutationDto> findAllBacklogMutation(
            @Param("searchText") String searchText,
            @Param("villId") Long villId,
            Pageable pageable);

}
