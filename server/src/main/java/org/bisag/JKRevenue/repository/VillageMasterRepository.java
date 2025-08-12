package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.VillageMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VillageMasterRepository extends JpaRepository<VillageMaster,Long> {

    List<VillageMaster> findByTehId(long tehsil);

    List<VillageMaster> findByTehIdOrderByVillNameEAsc(long tehsil);

}
