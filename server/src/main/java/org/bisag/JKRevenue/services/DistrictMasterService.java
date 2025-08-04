package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.models.DistrictMaster;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DistrictMasterService {

    @Autowired
    DistrictMasterRepository districtMasterRepository;

 
  public List<DistrictMaster> getDsirticts() {
    try {
            // get all districts from the database
            List<DistrictMaster> districts =districtMasterRepository.findAll();
            return districts;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
  }

}
