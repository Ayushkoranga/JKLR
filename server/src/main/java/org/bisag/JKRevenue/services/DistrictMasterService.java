package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DistrictMasterService {

    @Autowired
    DistrictMasterRepository districtMasterRepository;

 
  public List<DistrictMasters> getDsirticts() {
    try {
            // get all districts from the database
            List<DistrictMasters> districts =districtMasterRepository.findAllByOrderByDistNameEAsc();
            return districts;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts"+ex);
        }
  }


  public DistrictMasters getDistrictByDistrictId(Long districtId) {
   try {
           return districtMasterRepository.findById(districtId).get();
           
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts"+ex);
        }
  }

}
