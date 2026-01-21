package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.logs.AdditionDeletionLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdditionDeletionLogsRepository extends JpaRepository<AdditionDeletionLogs, Long> {
}

