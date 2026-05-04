package org.bisag.JKRevenue.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.models.enums.VillageStatus;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.JkVillageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JkVillageService {

 @Autowired
 JkVillageRepository jkVillageRepository;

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

  public Map<String, Object> lockVillage(Long villageId) {
    Map<String, Object> response = new HashMap<>();
    try {
        JkVillage jkVillage = jkVillageRepository.findById(villageId)
                .orElseThrow(() -> new RuntimeException("Village not found"));

        jkVillage.setStatus(String.valueOf(VillageStatus.READY_FOR_LOCK));
        jkVillageRepository.save(jkVillage);

        response.put("statusCode", 1);
        response.put("message", "Village locked successfully");
        response.put("villageId", villageId);

    } catch (Exception ex) {
        response.put("status", "ERROR");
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


}
