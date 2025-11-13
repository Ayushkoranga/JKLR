package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JmSoilDetailService {

    @Autowired
    JmSoilDetailRepository jmSoilDetailRepository;

    public Map<String, String> insertSoilRecord(JsonNode json, User user, String khasraId) {
        Map<String, String> khasraMap = new HashMap<>();

        try {
            JsonNode soilNode = json.path("mutation");

            BigDecimal kanal = new BigDecimal(soilNode.path("area_kanal").asText("0"));
            BigDecimal marla = new BigDecimal(soilNode.path("area_marla").asText("0"));

            // Convert everything to Marla first (1 Kanal = 20 Marla)
            BigDecimal totalMarla = kanal.multiply(new BigDecimal("20")).add(marla);

            // Convert Marla to Sq Ft (1 Marla = 272.25 sq ft)
            BigDecimal marlaToSqFt = new BigDecimal("272.25");
            BigDecimal totalSqFt = totalMarla.multiply(marlaToSqFt);

            JmSoilDetail jmKhasraDetail = JmSoilDetail.builder()
                    .soilTypId(soilNode.path("soil_type_id").asText())
                    .areaKanal(new BigDecimal(soilNode.path("area_kanal").asText("0")))
                    .areaMarla(new BigDecimal(soilNode.path("area_marla").asText("0")))
                    .villId(new BigDecimal(soilNode.path("village_id").asText("0")))
                    .khasraId(khasraId)
                    .areaSqft(totalSqFt)
                    .build();

         //   jmSoilDetailRepository.save(jmKhasraDetail);

         //JmSoilDetail origSoilDet=jmSoilDetailRepository.findByKhasraId(khasraId)

            khasraMap.put("message", "Soil Created Successfully!");
            khasraMap.put("soilId", jmKhasraDetail.getSoilId());
            khasraMap.put("statusCode", "1");

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error saving soil: " + ex.getMessage(), ex);
        }

        return khasraMap;
    }

}
