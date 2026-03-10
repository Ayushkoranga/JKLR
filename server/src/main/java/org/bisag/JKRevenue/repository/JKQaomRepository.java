package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JKQaom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JKQaomRepository extends JpaRepository<JKQaom, String> {
    List<JKQaom> findAll();

    @Query(value = """
        SELECT qaom_id as casteid, qaom_name_e as castename FROM jk_qaom  order by qaom_name_e
        """,nativeQuery = true)
    List<Map<String, Object>> findAllCaste();

    @Query(value = "SELECT qaom_id FROM jk_qaom ORDER BY qaom_id::int DESC LIMIT 1", nativeQuery = true)
    String findLastQaomId();

    @Query(value = "SELECT MAX(qaom_id::int) FROM jk_qaom", nativeQuery = true)
    String findMaxQaomId();
    
    @Query(value = """
        SELECT *
        FROM jk_qaom
        WHERE (:search IS NULL 
            OR LOWER(qaom_name_e) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY qaom_name_e
        LIMIT :size OFFSET :offset
        """,
        nativeQuery = true)
    List<JKQaom> findAllPaged(
        @Param("search") String search,
        @Param("size") int size,
        @Param("offset") int offset
    );

    @Query(value = """
        SELECT COUNT(*)
        FROM jk_qaom
        WHERE (:search IS NULL 
            OR LOWER(qaom_name_e) LIKE LOWER(CONCAT('%', :search, '%')))
        """,
        nativeQuery = true)
    int countAll(@Param("search") String search);

    @Query(value = """
        SELECT EXISTS(
        SELECT 1 FROM jk_qaom 
        WHERE LOWER(qaom_name_e) = :name
        )
        """,
    nativeQuery = true)
    boolean existsByQaomNameELower(@Param("name") String name);

    @Query(value = "SELECT LOWER(qaom_name_e) FROM jk_qaom", nativeQuery = true)
    List<String> findAllEnglishLower();

    JKQaom findByQaomId(String qaomId);




}
