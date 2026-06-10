package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.DTO.JamabandiHistoryDto;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JamabandiHistoryRepository extends JpaRepository<JamabandiHistory, Long> {

  List<JamabandiHistory> findTop1ByKhasraIdOrderByIdDesc(String khasraId);

  @Query(value = """
      select *
      from jamabandi_history
      where khasra_id=:khasraId and submission_type='JAMABANDI'
      """, nativeQuery = true)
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

   @Query(value = """
                    select jh.khasra_id as khasraId,
                    jh.khewat_no as khewat_no,
                    jh.owner_str as owner_str,
                    jh.taraf_patti_nm as patti,
                    jh.khata_no as khata_no,
                    jh.kast_str as kast_str,
                    jh.khasra_no as khasra_no,
                    jh.area_kanal as area_kanal,
                    jh.area_marla as area_marla,
                    jh.qism_zameen as qism_zameen,
                    jh.mutation_no_list as mutation_no_list,
                    jh.mutation_type_list as mutation_type_list,
                    jh.status as status,
                    jh.updated_date as updatedDate,
                    jh.remark as remark,
                    khasra.village_id as village_id,
					village.status as village_status,
                    COALESCE(jh.updated_by_name,'') as name
                    from jamabandi_history jh
                    left join users u on u.id=jh.updated_by
                    left join jm_khasra_detail khasra on khasra.khasra_id =jh.khasra_id
					left join jk_village village on village.vill_id =khasra.village_id
                    where jh.khasra_id=:khasraId
                    ORDER BY jh.updated_date ASC
                """, nativeQuery = true)
        Page<JamabandiHistoryDto> findHistoryByKhasraId(String search, String khasraId, PageRequest pageable);

   List<JamabandiHistory> findByKhasraIdAndSubmissionType(String khasraId, String string);

   void deleteByMutationId(Long mutationId);

}
