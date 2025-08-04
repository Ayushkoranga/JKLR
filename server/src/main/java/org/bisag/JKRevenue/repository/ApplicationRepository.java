package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.Application;
import org.bisag.JKRevenue.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Application findByUser(User user);
}
