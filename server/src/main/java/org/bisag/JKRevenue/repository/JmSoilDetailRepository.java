package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface JmSoilDetailRepository extends JpaRepository<JmSoilDetail,String> {

    List<JmSoilDetail> findByKhasraId(String khasraId);

    JmSoilDetail findBySoilId(String soildtid);

    @Transactional
    void deleteByKhasraId(String khasraId);
    
    @Query(value = """
        SELECT
            sd.soil_typ_id AS "soilTypeId",
            st.soil_name_e AS "soilName",
            CASE
                WHEN st.is_cultivable = 'T' THEN 'Cultivable'
                ELSE 'Non-Cultivable'
            END AS "cultivableType",
            CASE
                WHEN st.irrigable = 1 THEN 'Irrigable'
                ELSE 'Non-Irrigable'
            END AS "irrigableType",
            (
                SUM(COALESCE(sd.area_kanal,0))
                + FLOOR(SUM(COALESCE(sd.area_marla,0)) / 20)
            ) AS "totalKanal",
            MOD(SUM(COALESCE(sd.area_marla,0)),20) AS "totalMarla"
        FROM jm_soil_detail sd
        LEFT JOIN jk_soil_typ st
            ON st.soil_id = sd.soil_typ_id
        WHERE sd.vill_id = :villageId
        GROUP BY
            sd.soil_typ_id,
            st.soil_name_e,
            st.is_cultivable,
            st.irrigable
        ORDER BY "cultivableType" DESC, st.soil_name_e
    """, nativeQuery = true)
    List<Map<String, Object>> getSoilSummaryByVillage(
        @Param("villageId") Long villageId
    );


    @Query(value = """
        select * from jm_soil_detail where soil_typ_id=:soilTypeId and khasra_id=:khasraId
    """, nativeQuery = true)
    List<JmSoilDetail> getSoilByKhasraAndSoilTypeId(
        @Param("khasraId") String khasraId,
        @Param("soilTypeId") String soilTypeId
    );

    @Query(value = """
        SELECT 
            sd.soil_typ_id,
            st.soil_name_e,
            sd.area_kanal,
            sd.area_marla,
            sd.area_sqft_marabba
        FROM jm_soil_detail sd
        LEFT JOIN jk_soil_typ st 
            ON st.soil_id = sd.soil_typ_id
        WHERE sd.khasra_id = :khasraId
    """, nativeQuery = true)
    List<Map<String, Object>> getSoilDataByKhasraId(@Param("khasraId") String khasraId);



}
