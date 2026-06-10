package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.MutationCultivators;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MutationCultivatorsRepository extends JpaRepository<MutationCultivators,Long> {

    @Query(value="""
            select name,edited_share as share,original_share as "originalShare",is_edited as "isEdit",area_kanal,area_marla,area_sqft_marabba as "marabba_foot",suffix, exclude_cultivator as "excludeCultivator" from mutation_cultivators where mutation_id=:mutationId
            """,
        nativeQuery=true)
    List<Map<String, Object>> findCultivatorsByMutationId(Long mutationId);

    void deleteByMutationId(Long id);

}
