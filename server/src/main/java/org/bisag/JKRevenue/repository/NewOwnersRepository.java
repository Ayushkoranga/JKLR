package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface NewOwnersRepository extends JpaRepository<NewOwners,Long>{

    // List<NewOwners> findByMutationId(Long mutationId);

    @Query(value="""
            select address , name , parent_age as "parentage", relation, share,other_relation as "otherRelation",qaom_id as "caste_id"  from new_owners where mutation_id=:mutationId
            """,
        nativeQuery = true)
    List<Map<String, Object>> findNewOwnersByMutationId(Long mutationId);

    void deleteByMutationId(Long id);

}
