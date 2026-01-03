package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.JkVillageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JkVillageService {

 @Autowired
 JkVillageRepository jkJkVillageRepository;

        public List<Long> getVillageListByTehsil(Long tehsilId) {
        try {
            // get all districts from the database
            List<Long> villages =jkJkVillageRepository.getVillageListByTehsil(tehsilId);
            return villages;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<Long> getVillageListByDistrict(Long districtId) {
        try {
            return jkJkVillageRepository.getVillageListByDistrict(districtId);
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages by district", ex);
        }
    }


}
