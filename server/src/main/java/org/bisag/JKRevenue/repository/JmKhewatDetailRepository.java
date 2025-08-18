package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JmKhewatDetailRepository extends JpaRepository<JmKhewatDetail,String>{

    JmKhewatDetail findByKhewatId(String khewatId);

}
