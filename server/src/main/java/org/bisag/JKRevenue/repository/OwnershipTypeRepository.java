package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.OwnershipType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnershipTypeRepository extends JpaRepository<OwnershipType, Integer> {

}