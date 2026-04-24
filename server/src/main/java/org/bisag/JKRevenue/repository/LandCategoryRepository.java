package org.bisag.JKRevenue.repository;


import org.bisag.JKRevenue.models.LandCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LandCategoryRepository extends JpaRepository<LandCategory, Integer> {

}