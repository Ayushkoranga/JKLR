package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatKhata;
import org.bisag.JKRevenue.repository.JmKhewatKhataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JmKhewatKhataService {

    @Autowired
    JmKhewatKhataRepository khewatKhataRepository;

    @Autowired
    JmKhewatKhataRepository jmKhewatKhataRepository;

    public JmKhewatKhata findByKhKhataId(String khataId) {
        try {
            // get all districts from the database
            JmKhewatKhata khewatKhata = khewatKhataRepository.findByKhKhataId(khataId);
            return khewatKhata;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<JmKhewatKhata> findAllByKhewatId(String khewatId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAllByKhewatId'");
    }

    public List<Map<String, Object>> getKhataByKhewatByVillage(Long villageID, String khewatId) {
        try {
            List<Map<String, Object>> khataDtls = jmKhewatKhataRepository.getKhewatByVillage(villageID, khewatId);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khata");
        }
    }

}
