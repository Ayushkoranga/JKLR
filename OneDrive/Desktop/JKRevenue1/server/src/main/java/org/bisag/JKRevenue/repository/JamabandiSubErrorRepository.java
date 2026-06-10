package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.JamabandiSubError;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JamabandiSubErrorRepository extends JpaRepository<JamabandiSubError,Long>{

    @Query(value="""
            select se.id,se.sub_error as "errorType" from error_mapper em
inner join jamabandi_sub_error se on se.id=em.sub_error_id 
where error_master_id=:masterErrorId
            """,
        nativeQuery = true)
    List<Map<String, Object>> findSubErrorByMasterError(long masterErrorId);

}
