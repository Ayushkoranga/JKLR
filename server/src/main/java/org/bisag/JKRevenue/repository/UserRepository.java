package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.bisag.JKRevenue.DTO.UserDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByUuid(UUID uuid);

    Boolean existsByUsername(String username);

    Boolean existsByEmail(String email);

    Boolean existsByMobile(String mobile);

    Optional<User> findByMobile(String mobile);

    @Query(value = """
            SELECT ur.name, ur.username, ur.email, ur.mobile, ur.district, ur.tehsil, ur.village, ur.role, ur.createdon, ur.updatedon
            FROM registrations ur
            WHERE (
                :searchText IS NULL OR :searchText = '' OR
                LOWER(CAST(ur.name AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.username AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.email AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.district AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.tehsil AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.village AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.role AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.mobile AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))
            )
            """, countQuery = """
            SELECT COUNT(*)
            FROM registrations ur
            WHERE (
                :searchText IS NULL OR :searchText = '' OR
                LOWER(CAST(ur.name AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.username AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.email AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.district AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.tehsil AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.village AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.role AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                LOWER(CAST(ur.mobile AS TEXT)) LIKE LOWER(CONCAT('%', :searchText, '%'))
            )
            """, nativeQuery = true)
    Page<UserDto> findAllUsers(
            @Param("searchText") String searchText,
            @Param("checkEmpty") boolean checkEmpty,
            Pageable pageable);

    boolean existsByDistrictIdAndTehsilIdAndVillageId(Long districtId, Long tehsilId, Long villageId);

    boolean existsByDistrictIdAndTehsilId(Long districtId, Long tehsilId);

    @Query("""
                SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
                FROM User u
                JOIN u.roles r
                WHERE u.districtId = :districtId
                  AND u.tehsilId = :tehsilId
                  AND r.name = :roleName
            """)
    boolean existsByDistrictIdAndTehsilIdAndRole(
            @Param("districtId") Long districtId,
            @Param("tehsilId") Long tehsilId,
            @Param("roleName") ERole roleName);

    boolean existsByDistrictId(Long district);

}
