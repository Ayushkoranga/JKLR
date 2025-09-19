package org.bisag.JKRevenue.services;

import java.util.List;
import org.bisag.JKRevenue.models.jamabandi.JamabandiHistory;
import org.bisag.JKRevenue.repository.JamabandiHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ActionHistoryService {
    
    @Autowired
    JamabandiHistoryRepository jamabandiHistoryRepository;

      public Object[] fetchActionHistoryByKhasra(String khasraId) {
        try {
            Object[] khataDtls = jamabandiHistoryRepository.findLatestWithNameByKhasraId(khasraId);
            // List<Map<String, Object>> khataDtls = null;
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Action history.");
        }
    }


}
