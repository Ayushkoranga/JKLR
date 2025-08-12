package org.bisag.JKRevenue.services;

import java.util.List;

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

}
