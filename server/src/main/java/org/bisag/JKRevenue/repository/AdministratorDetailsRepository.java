package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.AdministratorDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdministratorDetailsRepository extends JpaRepository<AdministratorDetails, Long> {
    Optional<AdministratorDetails> findByIsActiveTrue();
}
