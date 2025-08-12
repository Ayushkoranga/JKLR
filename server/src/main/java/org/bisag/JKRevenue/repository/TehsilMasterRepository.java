package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.TehsilMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TehsilMasterRepository extends JpaRepository<TehsilMaster,Long> {

  //  List<TehsilMaster> findByDistId(long distId);

    List<TehsilMaster> findByDistIdOrderByTehNameEAsc(long distId);

}
