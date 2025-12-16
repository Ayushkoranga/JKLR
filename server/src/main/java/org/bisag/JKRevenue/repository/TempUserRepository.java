package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.TempUser;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface TempUserRepository extends JpaRepository<TempUser, Integer> {

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE temp_users tu
            SET
                district  = vdtv.dist_name_e,
                tehsil    = vdtv.teh_name_e,
                village   = vdtv.vill_name_e,
                dist_id   = vdtv.dist_id,
                teh_id    = vdtv.teh_id,
                vill_id   = vdtv.vill_id,
                validated = TRUE,
                role_id = CASE
                             WHEN LOWER(tu.role) = 'superadmin' THEN 2
                             WHEN LOWER(tu.role) = 'districtadmin' THEN 3
                             WHEN LOWER(tu.role) = 'approver' THEN 4
                             WHEN LOWER(tu.role) = 'checker' THEN 5
                             WHEN LOWER(tu.role) = 'maker' THEN 6
                             ELSE tu.role_id
                          END,
                role = CASE
                          WHEN LOWER(tu.role) = 'superadmin' THEN 'SUPER_ADMIN'
                          WHEN LOWER(tu.role) = 'districtadmin' THEN 'DISTRICT_ADMIN'
                          WHEN LOWER(tu.role) = 'approver' THEN 'TEHSILDAR'
                          WHEN LOWER(tu.role) = 'checker' THEN 'NAIB_TEHSILDAR'
                          WHEN LOWER(tu.role) = 'maker' THEN 'PATWARI'
                          ELSE tu.role
                       END
            FROM (
                SELECT DISTINCT
                    dist_id,
                    dist_name_e,
                    teh_id,
                    teh_name_e,
                    vill_id,
                    vill_name_e
                FROM vw_jk_district_tehsil_village
            ) vdtv
            WHERE
                (
                    LOWER(tu.role) = 'maker'
                    AND tu.dist_id = vdtv.dist_id
                    AND tu.teh_id  = vdtv.teh_id
                    AND tu.vill_id = vdtv.vill_id
                )
                OR
                (
                    LOWER(tu.role) IN ('checker', 'approver')
                    AND tu.dist_id = vdtv.dist_id
                    AND tu.teh_id  = vdtv.teh_id
                )
                OR
                (
                    LOWER(tu.role) = 'districtadmin'
                    AND tu.dist_id = vdtv.dist_id
                )
                OR
                (
                    LOWER(tu.role) = 'superadmin'
                )
            """, nativeQuery = true)
    int updateFromMaster();

}
