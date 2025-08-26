package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.DTO.JamabandiSummaryDto;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JmMutationBacklogRepository extends JpaRepository<BacklogMutation, Long> {

    @Query(value = """
                                 SELECT
            id,
            area_kanal
            FROM jm_khasra_detail khasra
             WHERE  khasra.village_id in (:villId)
            AND (
                :searchText IS NULL OR :searchText = '' OR
                LOWER(CAST(khasra.khasra_id AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))
                )

              ORDER BY khewat.khewat_no ASC, khasra.khasra_no

                                            """, nativeQuery = true)
    Page<JamabandiSummaryDto> findAllBacklogMutation(
            @Param("searchText") String searchText, Long villId,
            Pageable pageable);

}
