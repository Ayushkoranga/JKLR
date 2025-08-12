package org.bisag.JKRevenue.repository;


import java.util.List;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistrictMasterRepository extends JpaRepository<DistrictMasters, Long> {

    List<DistrictMasters> findAllByOrderByDistNameEAsc();

}
