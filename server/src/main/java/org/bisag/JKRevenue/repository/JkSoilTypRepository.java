package org.bisag.JKRevenue.repository;

import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JkSoilTypRepository extends JpaRepository<JkSoilTyp,String>{

    JkSoilTyp findBySoilId(String soilTypId);

    @Query(value = """
            select soil_id,soil_name_u from jk_soil_typ where soil_id=:soilTypId
            """,
            nativeQuery = true)
    Map<String, Object> getDataBySoilId(String soilTypId);

}
