package org.bisag.JKRevenue.repository;

import java.util.List;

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
                bkmut.tehsil_id,
                bkmut.village_id,
                bkmut.old_khewat_no,
                bkmut.old_khata_no,
				bkmut.old_khasra_no,
                bkmut.new_khata_no,            
                bkmut.new_khasra_no,
				bkmut.new_owners,
				COALESCE(sdetail.area_kanal::text, '') AS area_kanal,
                COALESCE(sdetail.area_marla::text, '') AS area_marla,
                COALESCE(soiltyp.soil_name_e, '') AS qism_zameen,
				bkmut.mutation_date,
                bkmut.mutation_number,
                bkmut.mutation_type,             
                bkmut.remarks,
                bkmut.updated_owner_str,
                bkmut.patwari_name,             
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
                COALESCE(jmkd.is_area_exceed,false) AS isAreaExceed,
                  COALESCE(
             (
                            SELECT json_agg(
                                json_build_object(
                                    'updatedDate', h.updated_date,
                                    'updatedBy', h.updated_by_name,
                                    'role', CASE
                                            WHEN reg.role ='PATWARI' THEN 'Maker'
                                            WHEN reg.role = 'NAIB TEHSILDAR' THEN 'Checker'
                                            WHEN reg.role = 'TEHSILDAR' THEN 'Approver'
                                            ELSE 'Unknown'
                                            END,
                                    'village',reg.village,
                                    'tehsil',reg.tehsil
                                )
                                ORDER BY h.id
                            )
                            FROM jamabandi_history h
                            LEFT JOIN registrations reg ON reg.id = h.updated_by
                            WHERE h.mutation_id = bkmut.id
                            AND h.status IN (
                                'MUTATION_SUBMITTED',
                                'MUTATION_VERIFIED',
                                'MUTATION_APPROVED'
                            )
                            AND h.submission_type='MUTATION'    
                        ),
                        '[]'::json
                    ) AS action_list
            FROM jm_backlog_mutation bkmut
            LEFT JOIN jk_district jkd ON bkmut.district_id = jkd.dist_id
            LEFT JOIN jk_tehsil jkt ON bkmut.tehsil_id = jkt.teh_id
            LEFT JOIN jk_village jkv ON bkmut.village_id = jkv.vill_id
            LEFT JOIN mutation_soil_detail sdetail ON bkmut.id = sdetail.mutation_id
            LEFT JOIN jk_soil_typ soiltyp ON sdetail.soil_type_id = soiltyp.soil_id
            LEFT JOIN jm_khasra_detail jmkd ON jmkd.khasra_id=bkmut.old_khasra_id
                        WHERE
                                (0=:district OR bkmut.district_id in (:district))
                            AND (0=:tehsil OR bkmut.tehsil_id = :tehsil)
                            AND (:villId IS NULL OR bkmut.village_id IN (:villId))
                            AND (:statusesSize = 0 OR bkmut.status IN (:statuses))
                          
                            
             GROUP BY
             bkmut.id,
             jkd.dist_name_e,
             jkt.teh_name_e,
             jkv.vill_name_e,
             jmkd.is_area_exceed,
			 sdetail.area_kanal,
			 sdetail.area_marla,
			 soiltyp.soil_name_e
                            ORDER BY id DESC
                        """,
                        countQuery = """
                            SELECT COUNT(*)
                            FROM jm_backlog_mutation bkmut
                            WHERE
                                (0=:district OR bkmut.district_id in (:district))
                            AND (0=:tehsil OR bkmut.tehsil_id = :tehsil)
                            AND (:villId IS NULL OR bkmut.village_id IN (:villId))
                            AND (:statusesSize = 0 OR bkmut.status IN (:statuses))
                        """,
                        nativeQuery = true)
    Page<BacklogMutationDto> findAllBacklogMutation(
            @Param("searchText") String searchText,
            @Param("district") Long district,
            @Param("tehsil") Long tehsil,
            @Param("villId") List<Long> villId,
            @Param("statuses") List<String> statuses,
            @Param("statusesSize") int statusesSize,
            Pageable pageable);

}
