package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.jamabandi.JmSoilDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.DeductedSoilArea;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.bisag.JKRevenue.repository.DeductedSoilAreaRepository;
import org.bisag.JKRevenue.repository.JmKhasraDetailRepository;
import org.bisag.JKRevenue.repository.JmSoilDetailRepository;
import org.bisag.JKRevenue.repository.MutationSoilDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JmSoilDetailService {

        @Autowired
        JmSoilDetailRepository jmSoilDetailRepository;

        @Autowired
        JmKhasraDetailRepository jmKhasraDetailRepository;

        
     @Autowired
    MutationSoilDetailRepository mutationSoilDetailRepository;

    @Autowired
    DeductedSoilAreaRepository deductedSoilAreaRepository;

        // public Map<String, String> insertSoilRecord(JsonNode json, User user, String
        // khasraId) {
        // Map<String, String> khasraMap = new HashMap<>();

        // try {
        // JsonNode soilNode = json.path("mutation");
        // JsonNode NewSoilArea = soilNode.path("new_soil_area");

        // List<JmSoilDetail> newSoilDet = new ArrayList<>();
        // JmSoilDetail saveSoilDetail=new JmSoilDetail();

        // for (JsonNode newSlDt : NewSoilArea) {

        // if (!newSlDt.isEmpty()) {
        // BigDecimal newKanal = new BigDecimal(newSlDt.path("kanal").asText("0"));
        // BigDecimal newMarla = new BigDecimal(newSlDt.path("marla").asText("0"));
        // BigDecimal newMarabba = new
        // BigDecimal(newSlDt.path("marabbaFoot").asText("0"));

        // BigDecimal newTotalSqFt = newKanal.multiply(new BigDecimal("20"))
        // .add(newMarla)
        // .multiply(new BigDecimal("272"));

        // JmSoilDetail newSoilAreaData = JmSoilDetail.builder()
        // .soilTypId(newSlDt.path("soilId").asText())
        // .areaKanal(newKanal)
        // .areaMarla(newMarla)
        // .areaSqft(newTotalSqFt)
        // .areaSqftMarabba(newMarabba)
        // .villId(new BigDecimal(soilNode.path("village_id").asText("0")))
        // .khasraId(khasraId)
        // .build();

        // saveSoilDetail = jmSoilDetailRepository.save(newSoilAreaData);
        // // newSoilDet.add(newSoilAreaData);

        // }
        // }

        // // System.out.println("newSoilDet "+newSoilDet);

        // // List<JmSoilDetail> saveSoilDetail =
        // jmSoilDetailRepository.saveAll(newSoilDet);

        // // BigDecimal kanal = new
        // BigDecimal(soilNode.path("area_kanal").asText("0"));
        // // BigDecimal marla = new
        // BigDecimal(soilNode.path("area_marla").asText("0"));

        // // // Convert everything to Marla first (1 Kanal = 20 Marla)
        // // BigDecimal kanalToMarla = kanal.multiply(new BigDecimal("20")).add(marla);

        // // // Convert Marla to Sq Ft (1 Marla = 272 sq ft)
        // // BigDecimal marlaToSqFt = new BigDecimal("272");
        // // BigDecimal totalSqFt = kanalToMarla.multiply(marlaToSqFt);

        // // JmSoilDetail jmKhasraDetail = JmSoilDetail.builder()
        // // .soilTypId(soilNode.path("soil_type_id").asText())
        // // .areaKanal(kanal)
        // // .areaMarla(marla)
        // // .villId(new BigDecimal(soilNode.path("village_id").asText("0")))
        // // .khasraId(khasraId)
        // // .areaSqft(totalSqFt)
        // // .build();

        // // JmSoilDetail saveSoilDetail = jmSoilDetailRepository.save(jmKhasraDetail);
        // BigDecimal finalKanal = new BigDecimal(0);
        // BigDecimal finalMarla = new BigDecimal(0);
        // BigDecimal finalMarabba = new BigDecimal(0);

        // // Map<String, Object> totalSoilArea = new HashMap<>();
        // // if (saveSoilDetail.size() > 0) {
        // if (saveSoilDetail!=null) {

        // // Recalculate totals
        // List<JmSoilDetail> jmSoDet = jmSoilDetailRepository.findByKhasraId(khasraId);

        // finalKanal =
        // jmSoDet.stream().map(JmSoilDetail::getAreaKanal).filter(Objects::nonNull)
        // .reduce(BigDecimal.ZERO, BigDecimal::add);
        // finalMarla =
        // jmSoDet.stream().map(JmSoilDetail::getAreaMarla).filter(Objects::nonNull)
        // .reduce(BigDecimal.ZERO, BigDecimal::add);
        // finalMarabba = jmSoDet.stream().map(JmSoilDetail::getAreaSqftMarabba)
        // .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

        // JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
        // jmKhasra.setAreaKanal(finalKanal);
        // jmKhasra.setAreaMarla(finalMarla);
        // jmKhasra.setAreaSqftMarabba(finalMarabba);

        // JmKhasraDetail saveKhasra = jmKhasraDetailRepository.save(jmKhasra);

        // // totalSoilArea.put("newKanal", finalKanal);
        // // totalSoilArea.put("newMarla", finalMarla);
        // // totalSoilArea.put("newMarabba", finalMarabba);

        // // update old soil
        // if (saveKhasra != null &&
        // !soilNode.path("updation_string").asText().equals("Kast_str")) {

        // JsonNode soilJson = soilNode.path("consolidate_deductions");
        // List<JmSoilDetail> updatedSoilDet = new ArrayList<>();

        // for (JsonNode slDt : soilJson) {

        // Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository
        // .findById(slDt.get("soilId").asText());
        // if (jmSoilDet.isPresent()) {
        // BigDecimal dKanal = new BigDecimal(
        // slDt.path("deducted_Kanal").asText("0"));
        // BigDecimal dMarla = new BigDecimal(
        // slDt.path("deducted_Marla").asText("0"));
        // BigDecimal dMarabba = new BigDecimal(
        // slDt.path("deducted_Marabba").asText("0"));

        // BigDecimal origKanal = jmSoilDet.get().getAreaKanal();
        // BigDecimal origMarla = jmSoilDet.get().getAreaMarla();
        // BigDecimal origMarabba = jmSoilDet.get().getAreaSqftMarabba();

        // BigDecimal afterDeductKanal = origKanal.subtract(dKanal);
        // BigDecimal afterDeductMarla = origMarla.subtract(dMarla);
        // BigDecimal afterDeductMarabba = origMarabba
        // .compareTo(BigDecimal.ZERO) != 0
        // ? origMarabba.subtract(dMarabba)
        // : dMarabba;

        // BigDecimal dTotalSqFt = afterDeductKanal
        // .multiply(new BigDecimal("20"))
        // .add(afterDeductMarla)
        // .multiply(new BigDecimal("272"));

        // // jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
        // jmSoilDet.get().setAreaKanal(afterDeductKanal);
        // jmSoilDet.get().setAreaMarla(afterDeductMarla);
        // jmSoilDet.get().setAreaSqft(dTotalSqFt);
        // jmSoilDet.get().setAreaSqftMarabba(afterDeductMarabba);

        // updatedSoilDet.add(jmSoilDet.get());

        // }
        // }

        // jmSoilDetailRepository.saveAll(updatedSoilDet);

        // String first = soilNode.path("new_khasra_no").asText().split("/")[0];
        // String newKhasra = String.valueOf(Integer.parseInt(first) + 1);
        // String updatedKhasra = newKhasra.trim() + "/"
        // + soilNode.path("old_khasra_no").asText().trim();

        // JmKhasraDetail updateJmKhasra = jmKhasraDetailRepository
        // .findByKhasraId(soilNode.path("old_khasra_id").asText());
        // // Recalculate totals
        // List<JmSoilDetail> updateJmSoDet = jmSoilDetailRepository
        // .findByKhasraId(soilNode.path("old_khasra_id").asText());
        // BigDecimal updatFinalKanal = updateJmSoDet.stream()
        // .map(JmSoilDetail::getAreaKanal)
        // .filter(Objects::nonNull)
        // .reduce(BigDecimal.ZERO, BigDecimal::add);
        // BigDecimal updateFinalMarla = updateJmSoDet.stream()
        // .map(JmSoilDetail::getAreaMarla)
        // .filter(Objects::nonNull)
        // .reduce(BigDecimal.ZERO, BigDecimal::add);
        // BigDecimal updateFinalMarabba = updateJmSoDet.stream()
        // .map(JmSoilDetail::getAreaSqftMarabba)
        // .filter(Objects::nonNull)
        // .reduce(BigDecimal.ZERO, BigDecimal::add);
        // updateJmKhasra.setAreaKanal(updatFinalKanal);
        // updateJmKhasra.setAreaMarla(updateFinalMarla);
        // updateJmKhasra.setAreaSqftMarabba(updateFinalMarabba);
        // updateJmKhasra.setKhasraNo(updatedKhasra);
        // updateJmKhasra.setUpdateDate(Calendar.getInstance().getTime());
        // updateJmKhasra.setUpdateBy(user.getId().toString());
        // jmKhasraDetailRepository.save(updateJmKhasra);

        // }
        // }

        // // System.out.println("totalSoilArea "+totalSoilArea);

        // khasraMap.put("message", "Soil Created Successfully!");
        // khasraMap.put("finalKanal", finalKanal.toString());
        // khasraMap.put("finalMarla", finalMarla.toString());
        // khasraMap.put("finalMarabba", finalMarabba.toString());
        // khasraMap.put("statusCode", "1");

        // } catch (Exception ex) {
        // ex.printStackTrace();
        // throw new RuntimeException("Error saving soil: " + ex.getMessage(), ex);
        // }

        // return khasraMap;
        // }

        public Map<String, String> insertSoilRecord(BacklogMutation mutation, User user, String khasraId) {
                Map<String, String> khasraMap = new HashMap<>();

                try {
                        // JsonNode soilNode = json.path("mutation");
                        Long villId = mutation.getVillageId();

                        List<JmSoilDetail> newSoilDet = new ArrayList<>();
                        JmSoilDetail saveSoilDetail = new JmSoilDetail();

                       List<MutationSoilDetail> mutSilDet=mutationSoilDetailRepository.findByMutationId(mutation.getId());
            for (MutationSoilDetail newSlDt : mutSilDet) {

                if (newSlDt!=null) {
                    BigDecimal newKanal = newSlDt.getAreaKanal();
                    BigDecimal newMarla = newSlDt.getAreaMarla();
                    BigDecimal newMarabba = newSlDt.getAreaSqftMarabba();

                    BigDecimal newTotalSqFt = newKanal.multiply(new BigDecimal("20"))
                            .add(newMarla)
                            .multiply(new BigDecimal("272"));

                    JmSoilDetail newSoilAreaData = JmSoilDetail.builder()
                            .soilTypId(newSlDt.getSoilTypeId())
                            .areaKanal(newKanal)
                            .areaMarla(newMarla)
                            .areaSqft(newTotalSqFt)
                            .areaSqftMarabba(newMarabba)
                            .villId(new BigDecimal(villId))
                            .khasraId(khasraId)
                            .build();

                   saveSoilDetail =  jmSoilDetailRepository.save(newSoilAreaData);
                    //newSoilDet.add(newSoilAreaData);

                }
            }
                        // System.out.println("newSoilDet "+newSoilDet);

                        // List<JmSoilDetail> saveSoilDetail =
                        // jmSoilDetailRepository.saveAll(newSoilDet);

                        // BigDecimal kanal = new BigDecimal(soilNode.path("area_kanal").asText("0"));
                        // BigDecimal marla = new BigDecimal(soilNode.path("area_marla").asText("0"));

                        // // Convert everything to Marla first (1 Kanal = 20 Marla)
                        // BigDecimal kanalToMarla = kanal.multiply(new BigDecimal("20")).add(marla);

                        // // Convert Marla to Sq Ft (1 Marla = 272 sq ft)
                        // BigDecimal marlaToSqFt = new BigDecimal("272");
                        // BigDecimal totalSqFt = kanalToMarla.multiply(marlaToSqFt);

                        // JmSoilDetail jmKhasraDetail = JmSoilDetail.builder()
                        // .soilTypId(soilNode.path("soil_type_id").asText())
                        // .areaKanal(kanal)
                        // .areaMarla(marla)
                        // .villId(new BigDecimal(soilNode.path("village_id").asText("0")))
                        // .khasraId(khasraId)
                        // .areaSqft(totalSqFt)
                        // .build();

                        // JmSoilDetail saveSoilDetail = jmSoilDetailRepository.save(jmKhasraDetail);
                        BigDecimal finalKanal = new BigDecimal(0);
                        BigDecimal finalMarla = new BigDecimal(0);
                        BigDecimal finalMarabba = new BigDecimal(0);

                        // Map<String, Object> totalSoilArea = new HashMap<>();
                        // if (saveSoilDetail.size() > 0) {
                        if (saveSoilDetail != null) {

                                // Recalculate totals
                                List<JmSoilDetail> jmSoDet = jmSoilDetailRepository.findByKhasraId(khasraId);

                                finalKanal = jmSoDet.stream().map(JmSoilDetail::getAreaKanal).filter(Objects::nonNull)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                                finalMarla = jmSoDet.stream().map(JmSoilDetail::getAreaMarla).filter(Objects::nonNull)
                                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                                finalMarabba = jmSoDet.stream().map(JmSoilDetail::getAreaSqftMarabba)
                                                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);

                                JmKhasraDetail jmKhasra = jmKhasraDetailRepository.findByKhasraId(khasraId);
                                jmKhasra.setAreaKanal(finalKanal);
                                jmKhasra.setAreaMarla(finalMarla);
                                jmKhasra.setAreaSqftMarabba(finalMarabba);

                                JmKhasraDetail saveKhasra = jmKhasraDetailRepository.save(jmKhasra);

                                // totalSoilArea.put("newKanal", finalKanal);
                                // totalSoilArea.put("newMarla", finalMarla);
                                // totalSoilArea.put("newMarabba", finalMarabba);

                                // update old soil
                                if (saveKhasra != null && !mutation.getUpdateString().equals("Kast_str")) {

                                        List<DeductedSoilArea> dedSoilArea=deductedSoilAreaRepository.findByMutationId(mutation.getId());
                                        List<JmSoilDetail> updatedSoilDet = new ArrayList<>();

                                        for (DeductedSoilArea slDt : dedSoilArea) {

                                                Optional<JmSoilDetail> jmSoilDet = jmSoilDetailRepository.findById(slDt.getJmSoilDetailId());
                                                if (jmSoilDet.isPresent()) {
                                                        BigDecimal dKanal = slDt.getAreaKanal();
                                                        BigDecimal dMarla = slDt.getAreaMarla();
                                                        BigDecimal dMarabba = slDt.getAreaSqftMarabba();

                                                        BigDecimal origKanal = jmSoilDet.get().getAreaKanal();
                                                        BigDecimal origMarla = jmSoilDet.get().getAreaMarla();
                                                        BigDecimal origMarabba = jmSoilDet.get().getAreaSqftMarabba();

                                                        BigDecimal afterDeductKanal = origKanal.subtract(dKanal);
                                                        BigDecimal afterDeductMarla = origMarla.subtract(dMarla);
                                                        BigDecimal afterDeductMarabba = origMarabba
                                                                        .compareTo(BigDecimal.ZERO) != 0
                                                                                        ? origMarabba.subtract(dMarabba)
                                                                                        : dMarabba;

                                                        BigDecimal dTotalSqFt = afterDeductKanal
                                                                        .multiply(new BigDecimal("20"))
                                                                        .add(afterDeductMarla)
                                                                        .multiply(new BigDecimal("272"));

                                                        // jmSoilDet.get().setSoilTypId(slDt.get("soil_id").asText());
                                                        jmSoilDet.get().setAreaKanal(afterDeductKanal);
                                                        jmSoilDet.get().setAreaMarla(afterDeductMarla);
                                                        jmSoilDet.get().setAreaSqft(dTotalSqFt);
                                                        jmSoilDet.get().setAreaSqftMarabba(afterDeductMarabba);

                                                        updatedSoilDet.add(jmSoilDet.get());

                                                }
                                        }

                                        jmSoilDetailRepository.saveAll(updatedSoilDet);

                                        String oldKhasraId=mutation.getOldKhasraId();
                                        String first = mutation.getNewKhasraNo().split("/")[0];
                                        String newKhasra = String.valueOf(Integer.parseInt(first) + 1);
                                        String updatedKhasra = newKhasra.trim() + "/"
                                                        + mutation.getOldKhasraNo().trim();

                                        JmKhasraDetail updateJmKhasra = jmKhasraDetailRepository.findByKhasraId(oldKhasraId);
                                        // Recalculate totals
                                        List<JmSoilDetail> updateJmSoDet = jmSoilDetailRepository.findByKhasraId(oldKhasraId);
                                        BigDecimal updatFinalKanal = updateJmSoDet.stream()
                                                        .map(JmSoilDetail::getAreaKanal)
                                                        .filter(Objects::nonNull)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                                        BigDecimal updateFinalMarla = updateJmSoDet.stream()
                                                        .map(JmSoilDetail::getAreaMarla)
                                                        .filter(Objects::nonNull)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                                        BigDecimal updateFinalMarabba = updateJmSoDet.stream()
                                                        .map(JmSoilDetail::getAreaSqftMarabba)
                                                        .filter(Objects::nonNull)
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                                        updateJmKhasra.setAreaKanal(updatFinalKanal);
                                        updateJmKhasra.setAreaMarla(updateFinalMarla);
                                        updateJmKhasra.setAreaSqftMarabba(updateFinalMarabba);
                                        updateJmKhasra.setKhasraNo(updatedKhasra);
                                        updateJmKhasra.setUpdateDate(Calendar.getInstance().getTime());
                                        updateJmKhasra.setUpdateBy(user.getId().toString());
                                        jmKhasraDetailRepository.save(updateJmKhasra);

                                }
                        }

                        // System.out.println("totalSoilArea "+totalSoilArea);

                        khasraMap.put("message", "Soil Created Successfully!");
                        khasraMap.put("finalKanal", finalKanal.toString());
                        khasraMap.put("finalMarla", finalMarla.toString());
                        khasraMap.put("finalMarabba", finalMarabba.toString());
                        khasraMap.put("statusCode", "1");

                } catch (Exception ex) {
                        ex.printStackTrace();
                        throw new RuntimeException("Error saving soil: " + ex.getMessage(), ex);
                }

                return khasraMap;
        }

}
