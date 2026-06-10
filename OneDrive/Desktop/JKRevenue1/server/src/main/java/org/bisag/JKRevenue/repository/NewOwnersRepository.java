package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NewOwnersRepository extends JpaRepository<NewOwners,Long>{

    // List<NewOwners> findByMutationId(Long mutationId);

    @Query(value="""
            select no.address , no.name , no.parent_age as "parentage", no.relation, no.share,no.other_relation as "otherRelation",no.qaom_id as "caste_id" ,qa.qaom_name_e as "caste_name",
            no.area_kanal,no.area_marla,no.area_sqft_marabba as "marabba_foot"
            from new_owners no
            left join jk_qaom qa on qa.qaom_id=no.qaom_id where mutation_id=:mutationId
            """,
        nativeQuery = true)
    List<Map<String, Object>> findNewOwnersByMutationId(Long mutationId);

    void deleteByMutationId(Long id);

    List<NewOwners> findByMutationId(Long id);

}
