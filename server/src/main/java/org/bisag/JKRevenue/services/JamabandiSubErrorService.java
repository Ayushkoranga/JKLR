package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.JamabandiErrorMaster;
import org.bisag.JKRevenue.models.JamabandiSubError;
import org.bisag.JKRevenue.repository.JamabandiSubErrorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JamabandiSubErrorService {

    @Autowired
    JamabandiSubErrorRepository jamabandiSubErrorRepository;

    public List<Map<String,Object>> getSubErrorByMasterError(long masterErrorId) {

        try {

          List<Map<String,Object>> data=  jamabandiSubErrorRepository.findSubErrorByMasterError(masterErrorId);
            
            return data;
        } catch (Exception e) {
            throw new RuntimeException("Error getting data");
        }
    }

}
