package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.Visitors;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitorRepository extends JpaRepository<Visitors, Long> {
    
}
