package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.LandSubType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LandStatusRepository extends JpaRepository<LandSubType, Long> {

}
