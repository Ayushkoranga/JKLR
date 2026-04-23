package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.CultivatorDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CultivatorDetailRepository extends JpaRepository<CultivatorDetail, Long>{
    
}