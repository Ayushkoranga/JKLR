package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.repository.TehsilMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TehsilMasterService {

    @Autowired
    TehsilMasterRepository tehsilMasterRepository;

    public List<TehsilMaster> getTehsilByDistrict(long distId) {
       
    try {
           
            List<TehsilMaster> tehsil =tehsilMasterRepository.findByDistIdOrderByTehNameEAsc(distId);
            return tehsil;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
  }

    public TehsilMaster getTehsilBYTehsilId(Long tehsilId) {
        try {
           
            return tehsilMasterRepository.findById(tehsilId).get();
        
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
    }

    public List<Map<String,Object>> getAllTehsilByDistrictId(Long districtId) {
        try {
           
            return tehsilMasterRepository.getTehsilsByDistrictId(districtId);
        
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
    }

    public boolean isAllTehsilsLockedInDistrict(Long districtId) {
         try {
           
            return tehsilMasterRepository.isAllTehsilsLockedInDistrict(districtId);
        
        } catch (Exception ex) {
            throw new RuntimeException("Error getting Tehsil");
        }
    }

}
