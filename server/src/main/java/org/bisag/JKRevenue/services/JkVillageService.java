package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.models.enums.VillageStatus;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
import org.bisag.JKRevenue.repository.JkVillageRepository;
import org.bisag.JKRevenue.repository.TehsilMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.json.Json;

@Service
public class JkVillageService {

 @Autowired
 JkVillageRepository jkVillageRepository;

 @Autowired
 TehsilMasterRepository jkTehsilRepository;

 @Autowired
 DistrictMasterRepository jkDistrictRepository;

        public List<Long> getVillageListByTehsil(Long tehsilId) {
        try {
            // get all districts from the database
            List<Long> villages =jkVillageRepository.getVillageListByTehsil(tehsilId);
            return villages;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<Long> getVillageListByDistrict(Long districtId) {
        try {
            return jkVillageRepository.getVillageListByDistrict(districtId);
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages by district", ex);
        }
    }

//   public Map<String, Object> lockVillage(Long villageId) {
//     Map<String, Object> response = new HashMap<>();
//     try {
//         JkVillage jkVillage = jkVillageRepository.findById(villageId).orElseThrow(() -> new RuntimeException("Village not found"));

//         jkVillage.setStatus(String.valueOf(VillageStatus.READY_FOR_LOCK));
//         jkVillageRepository.save(jkVillage);

//         response.put("statusCode", 1);
//         response.put("message", "Village locked successfully");
//         response.put("villageId", villageId);

//     } catch (Exception ex) {
//         response.put("status", "ERROR");
//         response.put("statusCode", 0);
//         response.put("message", ex.getMessage());
//     }
//     return response;
// }

public Map<String, Object> lockEntity(JsonNode jsonData) {
    Map<String, Object> response = new HashMap<>();

    String level=jsonData.path("level").asText();
    Long villageId=jsonData.path("villageId").asLong();
    Long tehsilId=jsonData.path("tehsilId").asLong();
    Long districtId=jsonData.path("districtId").asLong();
    String status=jsonData.path("status").asText();
    boolean isLocked=jsonData.path("isLocked").asBoolean();

    try {
        switch (level) {

            case "VILLAGE" -> {
                JkVillage village = jkVillageRepository.findById(villageId)
                        .orElseThrow(() -> new RuntimeException("Village not found"));

                status=status.equals("LOCKED")?VillageStatus.READY_FOR_LOCK.name():VillageStatus.UNLOCKED.name();
                village.setStatus(status);
                jkVillageRepository.save(village);

                response.put("message", "Lock Request Sent To Tehsildar");
                response.put("villageId", villageId);
            }

            case "TEHSIL" -> {
                TehsilMaster tehsil = jkTehsilRepository.findById(tehsilId)
                        .orElseThrow(() -> new RuntimeException("Tehsil not found"));

                tehsil.setLocked(isLocked);;
                jkTehsilRepository.save(tehsil);

                response.put("message", "Tehsil "+ status +" successfully");
                response.put("tehsilId", tehsilId);
            }

            case "DISTRICT" -> {
                DistrictMasters district = jkDistrictRepository.findById(districtId)
                        .orElseThrow(() -> new RuntimeException("District not found"));

                district.setLocked(isLocked);;
                jkDistrictRepository.save(district);

                response.put("message", "District "+ status +" successfully");
                response.put("districtId", districtId);
            }
        }

        response.put("statusCode", 1);

    } catch (Exception ex) {
        response.put("statusCode", 0);
        response.put("message", ex.getMessage());
    }

    return response;
}

  public List<Map<String,Object>> getLockedVillages(Long tesilId) {
    try {
            return jkVillageRepository.getLockedVillagesByTehsil(tesilId);
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages by Tehsil", ex);
        }
  }

  public VillageMaster isVillageLocked(Long villageId) {
    try {
            return jkVillageRepository.isVillageLocked(villageId);
        } catch (Exception ex) {
            throw new RuntimeException("getting error", ex);
        }
  }

  public boolean isAllVillageLockedinTehsil(Long tehsilId) {
     try {
            return jkVillageRepository.isAllVillagesFinalized(tehsilId);
        } catch (Exception ex) {
            throw new RuntimeException("getting error", ex);
        }
  }


}
