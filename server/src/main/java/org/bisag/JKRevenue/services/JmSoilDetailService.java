package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JmSoilDetailService {

    @Autowired
    JmSoilDetailRepository jmSoilDetailRepository;

    @Autowired
    JmKhasraDetailRepository jmKhasraDetailRepository;

    public Map<String, String> insertSoilRecord(JsonNode json, User user, String khasraId) {
        Map<String, String> khasraMap = new HashMap<>();

        try {
            JsonNode soilNode = json.path("mutation");

            BigDecimal kanal = new BigDecimal(soilNode.path("area_kanal").asText("0"));
            BigDecimal marla = new BigDecimal(soilNode.path("area_marla").asText("0"));

            // Convert everything to Marla first (1 Kanal = 20 Marla)
            BigDecimal kanalToMarla = kanal.multiply(new BigDecimal("20")).add(marla);

            // Convert Marla to Sq Ft (1 Marla = 272.25 sq ft)
            BigDecimal marlaToSqFt = new BigDecimal("272.25");
            BigDecimal totalSqFt = kanalToMarla.multiply(marlaToSqFt);

            JmSoilDetail jmKhasraDetail = JmSoilDetail.builder()
                    .soilTypId(soilNode.path("soil_type_id").asText())
                    .areaKanal(kanal)
                    .areaMarla(marla)
                    .villId(new BigDecimal(soilNode.path("village_id").asText("0")))
                    .khasraId(khasraId)
                    .areaSqft(totalSqFt)
                    .build();

        jmSoilDetailRepository.save(jmKhasraDetail);

        JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
         // Recalculate totals
        List<JmSoilDetail> jmSoDet = jmSoilDetailRepository.findByKhasraId(khasraId);
                   
        BigDecimal finalKanal = jmSoDet.stream().map(JmSoilDetail::getAreaKanal).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal finalMarla = jmSoDet.stream().map(JmSoilDetail::getAreaMarla).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
                   
        jmKhasra.setAreaKanal(finalKanal);
        jmKhasra.setAreaMarla(finalMarla);
        jmKhasraDetailRepository.save(jmKhasra);

        // List<JmSoilDetail> origSoilDet=jmSoilDetailRepository.findByKhasraId(khasraId);

        //update old soil
        JsonNode  soilJson= soilNode.path("soil_wise_deductions");
        // System.out.println("soilJson  "+soilJson);

        List<JmSoilDetail> updatedSoilDet = new ArrayList<>();


BigDecimal totalKanal = BigDecimal.ZERO;
BigDecimal totalMarla = BigDecimal.ZERO;


for (JsonNode slDt : soilJson) {

    String dynamicSoilId = slDt.path("soilId").asText();


    String soilId = slDt.path("soilId").asText("");

    // Only sum entries for the selected soilId
    if (!soilId.equals(dynamicSoilId)) continue;

    BigDecimal dedKanal = new BigDecimal(slDt.path("kanal").asText("0"));
    BigDecimal dedMarla = new BigDecimal(slDt.path("marla").asText("0"));

    totalKanal = totalKanal.add(dedKanal);
    totalMarla = totalMarla.add(dedMarla);
}

System.out.println("Total Kanal = " + totalKanal);
System.out.println("Total Marla = " + totalMarla);


        //   for (JsonNode slDt : soilJson) {



        //             Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository.findById(slDt.get("soilId").asText());
        //             if (jmSoilDet.isPresent()) {
        //                 BigDecimal dKanal = new BigDecimal(slDt.path("ded_kanal").asText("0"));
        //                 BigDecimal dMarla = new BigDecimal(slDt.path("ded_marla").asText("0"));

        //                 BigDecimal origKanal=jmSoilDet.get().getAreaKanal();
        //                 BigDecimal origMarla=jmSoilDet.get().getAreaMarla();


        //                 BigDecimal afterDeductKanal = origKanal.subtract(dKanal);
        //                 BigDecimal afterDeductMarla =origMarla.subtract(dMarla);

        //                 BigDecimal dTotalSqFt = afterDeductKanal.multiply(new BigDecimal("20")).add(afterDeductMarla).multiply(new BigDecimal("272.25"));


        //                // jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
        //                 jmSoilDet.get().setAreaKanal(afterDeductKanal);
        //                 jmSoilDet.get().setAreaMarla(afterDeductMarla);
        //                 jmSoilDet.get().setAreaSqft(dTotalSqFt);

        //                 updatedSoilDet.add(jmSoilDet.get());

        //                 // Optional<JkSoilTyp> jkSoilTyp = jkSoilTypRepository.findById(slDt.get("soil_id").asText());
        //                 // soilTypes.add(jkSoilTyp.get().getSoilNameE());
        //             }
        //         }

                jmSoilDetailRepository.saveAll(updatedSoilDet);

              JmKhasraDetail updateJmKhasra = jmKhasraDetailRepository.findByKhasraId(soilNode.path("old_khasra_id").asText());
              // Recalculate totals
                         List<JmSoilDetail> updateJmSoDet = jmSoilDetailRepository.findByKhasraId(soilNode.path("old_khasra_id").asText());
                         BigDecimal updatFinalKanal = updateJmSoDet.stream().map(JmSoilDetail::getAreaKanal).filter(Objects::nonNull)
                                 .reduce(BigDecimal.ZERO, BigDecimal::add);
                         BigDecimal updateFinalMarla = updateJmSoDet.stream().map(JmSoilDetail::getAreaMarla).filter(Objects::nonNull)
                                 .reduce(BigDecimal.ZERO, BigDecimal::add);
                                 updateJmKhasra.setAreaKanal(updatFinalKanal);
                                 updateJmKhasra.setAreaMarla(updateFinalMarla);
                                 jmKhasraDetailRepository.save(updateJmKhasra);

           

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
