package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.bisag.JKRevenue.models.SoilType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SoilTypeRepository extends JpaRepository<SoilType, Long> {

    List<SoilType> findByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    );



    void deleteByVillageIdAndKhewatIdAndKhataIdAndKhasraId(
            Long villageId,
            String khewatId,
            String khataId,
            String khasraId
    );

    // @Query(value = """
    //     SELECT
    //         khasra.khasra_no AS khasra_no,
    //         khasra.khasra_no AS survey_no,
    //         khasra.farm_id AS farm_plot_id,
    //         khasra.village_id AS land_village_code,
    //         village.vill_name_e,
    //         --khasra.acquisition_type AS acquisition_type,
    //         --at.acquisition_type_name,
    //         --mut.acquisition_type AS acquisition_type,
    //         mut.acquisition_type AS acquisition_type_name,
    //         khasra.ownership_type AS ownership_type,
    //         ot.ownership_type_name,
    //         khata.khata_no AS khata_no,
    //         ocm.id AS main_owner_number,
    //         ocm.id AS owner_number,
    //         ocm.name AS owner_name,
    //         ocm.parentage AS identifier_name_raw_ii,
    //         (
    //             COALESCE(CAST(kq.area_kanal AS TEXT), '0') || ' Kanal ' ||
    //             COALESCE(CAST(kq.area_marla AS TEXT), '0') || ' Marla ' ||
    //             COALESCE(CAST(kq.marabba_foot AS TEXT), '0') || ' Sqft'
    //         ) AS owner_extent,

    //         (
    //             FLOOR(total_sqft / 5440) || ' Kanal ' ||
    //             FLOOR(MOD(total_sqft, 5440) / 272) || ' Marla ' ||
    //             MOD(total_sqft, 272) || ' Sqft'
    //         ) AS total_plot_area
    //     FROM jm_khasra_detail khasra
    //     LEFT JOIN jm_khewat_khata khata ON khata.kh_khata_id = khasra.kh_khata_id
    //     LEFT JOIN (
    //         SELECT
    //             khasra_id,
    //             CAST(
    //                 SUM(
    //                     COALESCE(area_kanal, 0) * 5440 +
    //                     COALESCE(area_marla, 0) * 272 +
    //                     COALESCE(marabba_foot, 0)
    //                 ) AS BIGINT
    //             ) AS total_sqft
    //         FROM soil_type
    //         GROUP BY khasra_id
    //     ) soil ON soil.khasra_id = khasra.khasra_id
    //     LEFT JOIN khewat_quantum kq ON kq.khewat_id = khasra.khewat_id
    //     LEFT JOIN owner_cultivator_master ocm ON ocm.id = kq.owner_cultivator_id
    //     LEFT JOIN ownership_type ot ON ot.id = khasra.ownership_type
    //     --LEFT JOIN acquisition_type at ON at.id = khasra.acquisition_type
    //     LEFT JOIN mutation_type mt ON mt.khasra_id = khasra.khasra_id
	// 	LEFT JOIN jk_mutation mut ON mut.mut_id = mt.mutation_type_id
    //     LEFT JOIN jk_village village ON village.vill_id = khasra.village_id
    //     WHERE (:villageId IS NULL OR khasra.village_id = :villageId)
    //     AND (:khewatId IS NULL OR khasra.khewat_id = :khewatId)
    //     AND (:khataId IS NULL OR khasra.kh_khata_id = :khataId)
    //     AND (:khasraId IS NULL OR khasra.khasra_id = :khasraId)
    //     """, nativeQuery = true)
    // List<Map<String, Object>> getAgristackData(
    //         @Param("villageId") Long villageId,
    //         @Param("khewatId") String khewatId,
    //         @Param("khataId") String khataId,
    //         @Param("khasraId") String khasraId
    // );
    @Query(value = """
        SELECT
            khasra.khasra_no AS khasra_no,
            khasra.khasra_no AS survey_no,
            khasra.farm_id AS farm_plot_id,
            st.village_id AS land_village_code,
            village.vill_name_e,
            mut.acquisition_type AS acquisition_type_name,
            khasra.ownership_type AS ownership_type,
            ot.ownership_type_name,
            khata.khata_no AS khata_no,
            ocm.id AS main_owner_number,
            ocm.id AS owner_number,
            ocm.name AS owner_name,
            ocm.parentage AS identifier_name_raw_ii,
            (
                COALESCE(CAST(kq.area_kanal AS TEXT), '0') || ' Kanal ' ||
                COALESCE(CAST(kq.area_marla AS TEXT), '0') || ' Marla ' ||
                COALESCE(CAST(kq.marabba_foot AS TEXT), '0') || ' Sqft'
            ) AS owner_extent,
            (
                FLOOR(total_sqft.total_sqft / 5440) || ' Kanal ' ||
                FLOOR(MOD(total_sqft.total_sqft, 5440) / 272) || ' Marla ' ||
                MOD(total_sqft.total_sqft, 272) || ' Sqft'
            ) AS total_plot_area
        FROM soil_type st
        LEFT JOIN jm_khasra_detail khasra ON khasra.khasra_id = st.khasra_id
        LEFT JOIN jm_khewat_khata khata ON khata.kh_khata_id = khasra.kh_khata_id
        LEFT JOIN (
            SELECT
                khasra_id,
                CAST(
                    SUM(
                        COALESCE(area_kanal, 0) * 5440 +
                        COALESCE(area_marla, 0) * 272 +
                        COALESCE(marabba_foot, 0)
                    ) AS BIGINT
                ) AS total_sqft
            FROM soil_type
            WHERE (status = 'SUBMITTED' OR status IS NULL)
            GROUP BY khasra_id
        ) total_sqft ON total_sqft.khasra_id = st.khasra_id
        LEFT JOIN khewat_quantum kq ON kq.khewat_id = st.khewat_id
        LEFT JOIN owner_cultivator_master ocm ON ocm.id = kq.owner_cultivator_id
        LEFT JOIN ownership_type ot ON ot.id = khasra.ownership_type
        LEFT JOIN mutation_type mt ON mt.khasra_id = khasra.khasra_id AND (mt.status = 'SUBMITTED' OR mt.status IS NULL)
        LEFT JOIN jk_mutation mut ON mut.mut_id = mt.mutation_type_id
        LEFT JOIN jk_village village ON village.vill_id = st.village_id
        WHERE (:villageId IS NULL OR st.village_id = :villageId)
        AND (:khewatId IS NULL OR st.khewat_id = :khewatId)
        AND (:khataId IS NULL OR st.khata_id = :khataId)
        AND (:khasraId IS NULL OR st.khasra_id = :khasraId)
        AND (st.status = 'SUBMITTED' OR st.status IS NULL)
        AND (khasra.modification_status = 'SUBMITTED' OR khasra.modification_status IS NULL)
        """, nativeQuery = true)
    List<Map<String, Object>> getAgristackData(
            @Param("villageId") Long villageId,
            @Param("khewatId") String khewatId,
            @Param("khataId") String khataId,
            @Param("khasraId") String khasraId
    );


    @Query(value = """
        SELECT
            khewat.khewat_no,
            khata.khata_no,
            khasra.khasra_no,
            jst.soil_name_e,
            st.area_kanal,
            st.area_marla,
            st.marabba_foot,
            mut.mut_type_e,
            mt.mutation_no
        FROM soil_type st
        LEFT JOIN jk_soil_typ jst ON jst.soil_id = st.soil_type_id
        LEFT JOIN jm_khewat_detail khewat ON khewat.khewat_id = st.khewat_id
        LEFT JOIN jm_khewat_khata khata ON khata.kh_khata_id = st.khata_id
        LEFT JOIN jm_khasra_detail khasra ON khasra.khasra_id = st.khasra_id
        LEFT JOIN mutation_type mt ON mt.khasra_id = st.khasra_id AND (mt.status = 'SUBMITTED' OR mt.status IS NULL)
        LEFT JOIN jk_mutation mut ON mut.mut_id = mt.mutation_type_id
        WHERE (:villageId IS NULL OR st.village_id = :villageId)
        AND (:khewatId IS NULL OR st.khewat_id = :khewatId)
        AND (:khataId IS NULL OR st.khata_id = :khataId)
        AND (:khasraId IS NULL OR st.khasra_id = :khasraId)
        AND (st.status = 'SUBMITTED' OR st.status IS NULL)
        ORDER BY jst.soil_name_e, mut.mut_type_e
        """, nativeQuery = true)
    List<Map<String, Object>> getSoilMutationCrossJoin(
        @Param("villageId") Long villageId,
        @Param("khewatId") String khewatId,
        @Param("khataId") String khataId,
        @Param("khasraId") String khasraId,
        @Param("currentUser") String currentUser
    );
}
