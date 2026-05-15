package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.SsoClient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SsoClientRepository extends JpaRepository<SsoClient, Long> {
    Optional<SsoClient> findByClientId(String clientId);
}
