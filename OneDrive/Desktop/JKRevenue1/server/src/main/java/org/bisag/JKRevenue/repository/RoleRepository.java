package org.bisag.JKRevenue.repository;

import java.util.Optional;

import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.enums.ERole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByName(ERole name);
}
