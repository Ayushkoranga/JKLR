package org.bisag.JKRevenue.repository;

import java.math.BigDecimal;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistrictMasterRepository extends JpaRepository<DistrictMasters,BigDecimal> {

}
