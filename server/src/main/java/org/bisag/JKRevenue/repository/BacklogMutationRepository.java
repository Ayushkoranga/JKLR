package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BacklogMutationRepository extends JpaRepository<BacklogMutation, Long> {

        @Query(value = """
                            SELECT
                            COUNT(*) AS total_count,
                            COUNT(CASE WHEN status = 'MUTATION_VERIFIED' THEN 1 END) AS Verified_count,
                            COUNT(CASE WHEN status = 'MUTATION_APPROVED' THEN 1 END) AS Approved_count,
                            COUNT(CASE WHEN status = 'MUTATION_REJECTED' THEN 1 END) AS Rejected_count,
                            COUNT(CASE WHEN status IN ('MUTATION_EDITED','JAMABANDI_UNDER_VERIFICATION') THEN 1 END) AS Edited_count,
                            COUNT(CASE WHEN status = 'MUTATION_SUBMITTED' THEN 1 END) AS Submitted_count,
                            COUNT(CASE WHEN status = 'MUTATION_RESUBMITTED' THEN 1 END) AS Resubmitted_count,
                            COUNT(CASE WHEN status = 'MUTATION_CLARIFICATION_REQUIRED' THEN 1 END) AS Clarificationrequired_count

                            FROM jm_backlog_mutation where (0=:districtId or district_id in (:districtId)) AND (0=:tehsilId or tehsil_id in (:tehsilId)) AND (:villages is null or village_id in (:villages))
                        """, nativeQuery = true)
        Map<String, Object> getMutationCount(Long districtId, Long tehsilId, List<Long> villages);

        @Query(value = """
                                            SELECT MAX( NULLIF(
                            regexp_replace(split_part(new_khasra_no, '/', 1), '[^0-9.]', '', 'g'),
                            ''
                        )::numeric) AS max_khasra
                                            FROM jm_backlog_mutation
                                            WHERE village_id =:villId and  new_khasra_no!='NA';
                                                            """, nativeQuery = true)
        Long getMaxKhasra(Long villId);

        @Query(value = """
                        SELECT MAX( NULLIF(regexp_replace(split_part(new_khata_no, '/', 1), '[^0-9]', '', 'g'),'')::numeric) AS max_khata
                        FROM jm_backlog_mutation
                        WHERE village_id =:villageId and  new_khata_no!='NA'
                                      """, nativeQuery = true)
        Long getMaxKhata(long villageId);

        @Query(value = """
                SELECT NOT EXISTS (
                 SELECT 1
                 FROM jm_backlog_mutation
                 WHERE string_to_array(old_khewat_id, ',')
                && string_to_array(:oldKhewatId, ',')
                AND status IS DISTINCT FROM 'MUTATION_APPROVED'
                );
                  """, nativeQuery = true)
        boolean isAllKhasraApprovedInKhewat(String oldKhewatId);

          @Query(value = """
            SELECT NOT EXISTS (
                 SELECT 1
                 FROM jm_backlog_mutation
                 WHERE village_id=:villageId
                AND status IS DISTINCT FROM 'MUTATION_APPROVED'
                );
                  """, nativeQuery = true)
        boolean isAllMutationApprovedInVillage(Long villageId);

}
