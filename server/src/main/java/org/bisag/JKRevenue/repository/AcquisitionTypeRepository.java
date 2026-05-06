package org.bisag.JKRevenue.repository;


import org.bisag.JKRevenue.models.AcquisitionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AcquisitionTypeRepository extends JpaRepository<AcquisitionType, Integer> {

}