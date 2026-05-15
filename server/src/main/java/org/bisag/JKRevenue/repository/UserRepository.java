package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.bisag.JKRevenue.DTO.UserDto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    @SuppressWarnings("null")
    Optional<User> findById(Long id);

    @Query("""
                SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
                FROM User u
                JOIN u.roles r
                WHERE u.id = :userId
                  AND r.name = org.bisag.JKRevenue.models.enums.ERole.ROLE_NAIB_TEHSILDAR
            """)
    boolean isNaibTehsildar(@Param("userId") Long userId);

    Optional<User> findByUsername(String username);

    Optional<User> findByUuid(UUID uuid);

    Boolean existsByUsername(String username);

    Boolean existsByEmail(String email);

    Boolean existsByMobile(String mobile);

    Optional<User> findByMobile(String mobile);

    @Query(value = """
                SELECT
                    ur.id, ur.name, ur.firstname, ur.middlename, ur.lastname,
                    ur.username, ur.email, ur.mobile, ur.role,
                    ur.district, ur.district_id AS districtId,
                    ur.tehsil, ur.tehsil_id AS tehsilId,
                    ur.village, ur.village_id AS villageId,
                    ur.createdon, ur.updatedon, ur.isactive
                FROM registrations ur
                WHERE (
                    :searchText IS NULL OR :searchText = '' OR
                    LOWER(ur.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    LOWER(ur.username) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    LOWER(ur.email) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    LOWER(ur.mobile) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    ur.isactive::text ILIKE CONCAT('%', :searchText, '%')
                )
                AND (:roles IS NULL OR ur.role IN (:roles))
                AND (:isActive IS NULL OR ur.isactive IN (:isActive))
                AND (
                    :isMasterAdmin = TRUE
                    OR (:isSuperAdmin = TRUE AND ur.role_code NOT IN ('ROLE_MASTER_ADMIN', 'ROLE_JKRP', 'ROLE_NGDRS', 'ROLE_BHUNAKSHA'))
                    OR (:isDistrictAdmin = TRUE AND ur.district_id = :districtId)
                )
                AND (id <> :id)
            """, countQuery = """
                SELECT COUNT(*)
                FROM registrations ur
                WHERE (
                    :searchText IS NULL OR :searchText = '' OR
                    LOWER(ur.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    LOWER(ur.username) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    LOWER(ur.email) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    LOWER(ur.mobile) LIKE LOWER(CONCAT('%', :searchText, '%')) OR
                    ur.isactive::text ILIKE CONCAT('%', :searchText, '%')
                )
                AND (:roles IS NULL OR ur.role IN (:roles))
                AND (:isActive IS NULL OR ur.isactive IN (:isActive))
                AND (
                    :isMasterAdmin = TRUE
                    OR (:isSuperAdmin = TRUE AND ur.role_code NOT IN ('ROLE_MASTER_ADMIN', 'ROLE_JKRP', 'ROLE_NGDRS', 'ROLE_BHUNAKSHA'))
                    OR (:isStateAdmin = TRUE AND ur.role_code NOT IN ('ROLE_MASTER_ADMIN', 'ROLE_JKRP', 'ROLE_NGDRS', 'ROLE_BHUNAKSHA'))
                    OR (:isDistrictAdmin = TRUE AND ur.district_id = :districtId)
                )
                AND (id <> :id)
            """, nativeQuery = true)
    Page<UserDto> findAllUsers(
            @Param("searchText") String searchText,
            @Param("roles") List<String> roles,
            @Param("isActive") List<Boolean> isActive,
            @Param("isMasterAdmin") boolean isMasterAdmin,
            @Param("isSuperAdmin") boolean isSuperAdmin,
            @Param("isStateAdmin") boolean isStateAdmin,
            @Param("isDistrictAdmin") boolean isDistrictAdmin,
            @Param("districtId") Long districtId,
            @Param("id") Long id,
            Pageable pageable);

    // For role based check - District Admin
    @Query("""
                SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
                FROM User u
                JOIN u.roles r
                WHERE u.districtId = :districtId
                  AND r.name = :roleName
            """)
    boolean existsByDistrictIdAndRole(
            @Param("districtId") Long districtId,
            @Param("roleName") ERole roleName);

    // For role based check - Tehsildar & Naib Tehsildar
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

    Optional<JkVillage> getUserdataByUsername(String name);

    @Query(value="""
            select * from registrations where username=:username
            """,
        nativeQuery = true)
    Map<String, Object> findFromRegsitrations(String username);

    // For role based check - Patwari & Girdawar
    // @Query("""
    // SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END
    // FROM User u
    // JOIN u.roles r
    // WHERE u.districtId = :districtId
    // AND u.tehsilId = :tehsilId
    // AND u.villageId && CAST(:villageIds AS bigint[])
    // AND r.name = :roleName
    // """)
    // boolean existsByDistrictIdAndTehsilIdAndVillageIdsAndRole(
    // @Param("districtId") Long districtId,
    // @Param("tehsilId") Long tehsilId,
    // @Param("villageIds") Long[] villageIds,
    // @Param("roleName") ERole roleName);

    // @Query(value = """
    // SELECT EXISTS (
    // SELECT 1
    // FROM users u
    // JOIN user_roles ur ON u.id = ur.user_id
    // JOIN roles r ON r.id = ur.role_id
    // WHERE u.district_id = :districtId
    // AND u.tehsil_id = :tehsilId
    // AND u.village_id && CAST(:villageIds AS bigint[])
    // AND r.name = :roleName
    // )
    // """, nativeQuery = true)
    // boolean existsByDistrictIdAndTehsilIdAndVillageIdsAndRole(
    // @Param("districtId") Long districtId,
    // @Param("tehsilId") Long tehsilId,
    // @Param("villageIds") Long[] villageIds,
    // @Param("roleName") String roleName
    // );

}
