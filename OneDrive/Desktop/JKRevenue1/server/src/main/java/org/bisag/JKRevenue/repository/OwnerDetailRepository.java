package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.OwnerDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OwnerDetailRepository extends JpaRepository<OwnerDetail, Long> {

    List<OwnerDetail> findByVillageIdAndKhewatId(Long villageId, String khewatId);

    List<OwnerDetail> findByVillageId(Long villageId);


}
