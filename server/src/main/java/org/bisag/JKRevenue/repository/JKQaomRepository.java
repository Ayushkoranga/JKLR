package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JKQaom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface JKQaomRepository extends JpaRepository<JKQaom, String> {
    List<JKQaom> findAll();

    @Query(value = """
        SELECT qaom_id as casteid, qaom_name_e as castename FROM jk_qaom  order by qaom_name_e
        """,nativeQuery = true)
    List<Map<String, Object>> findAllCaste();
}
