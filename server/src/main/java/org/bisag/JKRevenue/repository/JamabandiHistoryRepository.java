package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JamabandiHistoryRepository extends JpaRepository<JamabandiHistory, Long> {

  List<JamabandiHistory> findTop1ByKhasraIdOrderByIdDesc(String khasraId);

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


  @Query("SELECT u.name, jh.status FROM JamabandiHistory jh " +
      "JOIN User u ON jh.updatedBy = u.id " +
      "WHERE jh.khasraId = :khasraId AND jh.status IN ('JAMABANDI_EDITED', 'JAMABANDI_RESUBMITTED') " +
      "ORDER BY jh.id DESC LIMIT 1")
  Object[] findLatestWithNameByKhasraId(String khasraId);

    @Query(value="""
        select * from jamabandi_history where khasra_id=:khasraId order by id
        """,
        nativeQuery = true)
    List<JamabandiHistory> findFirstEntryByKhasrId(String khasraId);

 

}
