package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.repository.JkSoilTypRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JkSoilTypService {

    @Autowired
    JkSoilTypRepository jkSoilTypRepository;

    public List<JkSoilTyp> getAllSoilType() {
        
        try {

            List<JkSoilTyp> soilType = jkSoilTypRepository.findAll();
            return soilType;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
   
    }

    public List<Map<String, Object>> getSoilKhasraId(String khasraId) {
        try {
            List<Map<String, Object>> khataDtls = jkSoilTypRepository.getSoilType(khasraId);
            return khataDtls;
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error getting Khasra");
        }
    }

}
