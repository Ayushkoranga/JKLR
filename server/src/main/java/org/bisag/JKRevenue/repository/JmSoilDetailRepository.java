package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JmSoilDetailRepository extends JpaRepository<JmSoilDetail,String> {

    JmSoilDetail findByKhasraId(String khasraId);

}
