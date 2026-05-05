package org.bisag.JKRevenue.services;

import java.security.Principal;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.bisag.JKRevenue.models.JamabandiCertification;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.VillageStatus;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.JamabandiCertificationRepository;
import org.bisag.JKRevenue.repository.JkVillageRepository;
import org.bisag.JKRevenue.repository.TehsilMasterRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

@Service
public class JamabandiCertificationService {

    @Autowired
    JamabandiCertificationRepository jamabandiCertificationRepository;

    @Autowired
    JkVillageRepository jkVillageRepository;

    @Autowired 
    UserRepository userRepository;

    @Autowired
    TehsilMasterRepository tehsilMasterRepository;

   public Map<String, Object> villageLocking(JsonNode jsonData, Principal p) {

    Map<String, Object> response = new HashMap<>();

    try {
        System.out.println(jsonData);

        Map<String, Object> user = userRepository.findFromRegsitrations(p.getName());

        Long villageId = jsonData.path("villageId").asLong();
        String action = jsonData.path("action").asText(); // 🔥 NEW

        JkVillage jkVillage = jkVillageRepository.findById(villageId)
                .orElseThrow(() -> new RuntimeException("Village not found"));

        VillageStatus status = VillageStatus.valueOf(action);

        // 🔥 UPDATE STATUS DYNAMICALLY
        jkVillage.setStatus(status.name());
        JkVillage savedVillage = jkVillageRepository.save(jkVillage);

        // 🔥 COMMON ESIGN
        String eSign = "updatedBy: " + user.get("name")
                + ", email: " + user.get("email")
                + ", mobile: " + user.get("mobile")
                + ", role: " + user.get("role_code")
                + ", updatedDate: " + Calendar.getInstance().getTime()
                + ", village: " + user.get("village")
                + ", tehsil: " + user.get("tehsil");

        // 🔥 DECLARATIONS (works for both LOCK + FINAL)
        JsonNode declarationsNode = jsonData.path("declarations");

        Long userId=Long.parseLong(user.get("id").toString());
        Long tehsilId=Long.parseLong(user.get("tehsil_id").toString());
        if (savedVillage != null) {

            JamabandiCertification jmCert = new JamabandiCertification();

            jmCert.setCertificate(declarationsNode.toString());
            jmCert.setCertifiedBy(userId);
            jmCert.setCreatedAt(Calendar.getInstance().getTime());
            jmCert.setEsign(eSign);
            jmCert.setVillageId(villageId);
            jmCert.setType(status.name());

            jamabandiCertificationRepository.save(jmCert);

            // if(action.equals(String.valueOf(VillageStatus.FINALIZED))){
            //   boolean isVillagesFinalized = jkVillageRepository.isAllVillagesFinalized(tehsilId);
            //   if(isVillagesFinalized){
            //     TehsilMaster jkteh=tehsilMasterRepository.findById(tehsilId).get();
            //     jkteh.setLocked(true);
            //     tehsilMasterRepository.save(jkteh);
            //   }
            // }
        }

        response.put("statusCode", 1);
        response.put("message",
                status == VillageStatus.LOCKED
                        ? "Village locked successfully"
                        : "Village finalized successfully"
        );
        response.put("villageId", villageId);
        response.put("status", status.name());

    } catch (Exception ex) {
        response.put("status", "ERROR");
        response.put("statusCode", 0);
        response.put("message", ex.getMessage());
    }

    return response;
}
    
}
