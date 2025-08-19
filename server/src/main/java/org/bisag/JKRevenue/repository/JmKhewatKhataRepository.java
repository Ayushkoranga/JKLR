package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JmKhewatKhataRepository extends JpaRepository<JmKhewatKhata,String> {

    JmKhewatKhata findByKhKhataId(String khataId);

    List<JmKhewatKhata> findAllByKhewatId(String khewatId);

}
