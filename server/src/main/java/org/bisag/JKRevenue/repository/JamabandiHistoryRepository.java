package org.bisag.JKRevenue.repository;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JamabandiHistoryRepository  extends JpaRepository<JamabandiHistory,Long>{

    List<JamabandiHistory> findByKhasraId(String khasraId);

}
