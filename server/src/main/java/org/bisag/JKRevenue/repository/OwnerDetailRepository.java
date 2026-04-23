package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.OwnerDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnerDetailRepository extends JpaRepository<OwnerDetail, Long> {

}
