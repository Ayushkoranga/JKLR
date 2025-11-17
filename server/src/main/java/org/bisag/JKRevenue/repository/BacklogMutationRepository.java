package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BacklogMutationRepository extends JpaRepository<BacklogMutation,Long> {

      @Query(value = """
                        SELECT
                        COUNT(*) AS total_count
                        FROM jm_backlog_mutation where (:villages is null or village_id in (:villages))
                    """, nativeQuery = true)
    Map<String, Object> getMutationCount(List<Long> villages);

}
