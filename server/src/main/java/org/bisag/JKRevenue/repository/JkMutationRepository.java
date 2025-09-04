package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JkMutationRepository extends JpaRepository <JkMutation,String>{

    JkMutation findByMutId(String mutType);

    @Query(value = """
            select mut_type_u,mut_type_e,mut_id from jk_mutation where mut_id=:mutType
            """,
            nativeQuery = true)
    Map<String, Object> getDataByMutId(String mutType);

    @Query(value = """
            select mut_id  ,mut_type_u, mut_type_e from jk_mutation
            """,
            nativeQuery = true)
    List<Map<String, Object>> getAllMutations();

}
