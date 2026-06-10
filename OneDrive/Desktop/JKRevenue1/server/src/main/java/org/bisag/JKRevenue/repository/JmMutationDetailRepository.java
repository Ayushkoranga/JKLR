package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmMutationDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface JmMutationDetailRepository extends JpaRepository<JmMutationDetail,String> {

    List<JmMutationDetail> findByKhasraId(String khasraId);

    @Query(value = """          
            select jmm.mut_no,jmm.mut_type,jmm.mutdtl_id,jkm.mut_type_e from jk_mutation jkm
            inner join jm_mutation_detail jmm 
            on jkm.mut_id=jmm.mut_type
            where khasra_id=:khasraId
            """,
            nativeQuery = true)
    List<Map<String, Object>> getDataByKhasraId(String khasraId);

    JmMutationDetail findByMutdtlId(String mutDtlId);

    @Transactional
    void deleteByKhasraId(String khasraId);

}
