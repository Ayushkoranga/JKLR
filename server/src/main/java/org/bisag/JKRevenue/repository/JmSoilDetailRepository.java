package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JmSoilDetailRepository extends JpaRepository<JmSoilDetail,String> {

    List<JmSoilDetail> findByKhasraId(String khasraId);

    JmSoilDetail findBySoilId(String soildtid);

}
