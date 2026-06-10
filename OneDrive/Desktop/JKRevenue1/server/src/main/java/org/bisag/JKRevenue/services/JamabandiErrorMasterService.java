package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.JamabandiErrorMaster;
import org.bisag.JKRevenue.repository.JamabandiErrorMasterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JamabandiErrorMasterService {

    @Autowired
    JamabandiErrorMasterRepository jamabandiErrorMasterRepository;

    public List<JamabandiErrorMaster> getMasterErrorType() {
        try {

          List<JamabandiErrorMaster> data=  jamabandiErrorMasterRepository.findAll();
            
            return data;
        } catch (Exception e) {
            throw new RuntimeException("Error getting data");
        }
    }

    

}
