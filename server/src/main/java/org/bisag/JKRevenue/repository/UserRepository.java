package org.bisag.JKRevenue.repository;

import java.util.Optional;

import org.bisag.JKRevenue.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByUsername(String username);

  Boolean existsByUsername(String username);

  Boolean existsByEmail(String email);
  Boolean existsByMobile(String mobile);

  Optional<User> findByMobile(String mobile);

}
