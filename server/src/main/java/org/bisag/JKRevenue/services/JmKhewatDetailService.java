package org.bisag.JKRevenue.services;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.repository.JmKhewatDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JmKhewatDetailService {

    @Autowired JmKhewatDetailRepository  jmKhewatDetailRepository;

    public JmKhewatDetail findByKhewatId(String khewatId) {
         try {
            // get all districts from the database
            JmKhewatDetail khewatData =jmKhewatDetailRepository.findByKhewatId(khewatId);
            return khewatData;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

}
