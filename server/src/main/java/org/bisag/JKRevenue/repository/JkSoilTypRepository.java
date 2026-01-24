package org.bisag.JKRevenue.repository;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JkSoilTypRepository extends JpaRepository<JkSoilTyp, String> {

        JkSoilTyp findBySoilId(String soilTypId);

        @Query(value = """
                        select soil_id,soil_name_u from jk_soil_typ where soil_id=:soilTypId
                        """, nativeQuery = true)
        Map<String, Object> getDataBySoilId(String soilTypId);

        @Query(value = """
                       select sd.soil_id as soilDetId, st.soil_id ,st.soil_name_e,st.soil_name_u,st.soil_name_h,sd.area_kanal, sd.area_marla,sd.area_sqft_marabba,area_sqft_marabba as "area_marabba" from  jk_soil_typ st
                        left join jm_soil_detail sd on sd.soil_typ_id=st.soil_id
                        where sd.khasra_id=:khasraId
                                    """, nativeQuery = true)
        List<Map<String, Object>> getSoilType(String khasraId);

}
