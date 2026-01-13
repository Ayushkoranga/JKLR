package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface JmSoilDetailRepository extends JpaRepository<JmSoilDetail,String> {

    List<JmSoilDetail> findByKhasraId(String khasraId);

    JmSoilDetail findBySoilId(String soildtid);

    @Transactional
    void deleteByKhasraId(String khasraId);

}
