package org.bisag.JKRevenue.repository;

import java.util.Collection;
import java.util.List;

import org.bisag.JKRevenue.models.AssignedVillage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface AssignedVillageRepository extends JpaRepository<AssignedVillage, Long> {

        @Modifying
        @Transactional
        @Query("DELETE FROM AssignedVillage av WHERE av.userId = :userId")
        void deleteByUserId(@Param("userId") Long userId);

        List<AssignedVillage> findAllByUserId(Long userId);

        @Query(value = """
                        SELECT EXISTS (
                            SELECT 1
                            FROM assigned_villages av
                            JOIN users u ON u.id = av.user_id
                            JOIN user_roles ur ON ur.user_id = u.id
                            JOIN roles r ON r.id = ur.role_id
                            WHERE av.village_id IN (:villageIds)
                              AND r.name = :roleName
                        )
                        """, nativeQuery = true)
        boolean existsAssignedVillageForRole(
                        @Param("villageIds") Collection<Long> villageIds,
                        @Param("roleName") String roleName);

}
