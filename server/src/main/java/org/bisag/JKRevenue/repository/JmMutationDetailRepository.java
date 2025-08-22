package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmMutationDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.fasterxml.jackson.databind.JsonNode;

public interface JmMutationDetailRepository extends JpaRepository<JmMutationDetail,String> {

    List<JmMutationDetail> findByKhasraId(String khasraId);

    @Query(value = """
            select mutdtl_id, mut_no,mut_type from jm_mutation_detail where khasra_id=:khasraId
            """,
            nativeQuery = true)
    List<Map<String, Object>> getDataByKhasraId(String khasraId);

    JmMutationDetail findByMutdtlId(String path);

}
