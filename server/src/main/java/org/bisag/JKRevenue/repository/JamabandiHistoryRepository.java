package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JamabandiHistoryRepository extends JpaRepository<JamabandiHistory, Long> {

    List<JamabandiHistory> findByKhasraId(String khasraId);

    @Query(value = """
            select
            jh.remark as remark,
            u.name as name,
            jh.status
            from jamabandi_history jh
            left join users u on u.id=jh.updated_by
            where khasra_id=:khasraId and status in ('Jamabandi_Clarification_Required','Jamabandi_Resubmitted','Jamabandi_Clarification_Resubmitted')
              """, nativeQuery = true)
    List<JamabandiHistoryDto> getClarificationByKhasraId(String khasraId);

    @Query(value="""
        select * from jamabandi_history where khasra-id=:khasraId order by id
        """,
        nativeQuery = true)
    List<JamabandiHistory> findFirstEntryByKhasrId(String khasraId);

 

}
