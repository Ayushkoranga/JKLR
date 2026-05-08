package org.bisag.JKRevenue.services;

import java.math.BigDecimal;
import java.security.Principal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.JamabandiCertification;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.VillageStatus;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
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

    @Autowired
    DistrictMasterRepository districtMasterRepository;

    // public Map<String, Object> villageLocking(JsonNode jsonData, Principal p) {

    // Map<String, Object> response = new HashMap<>();

    // try {
    // System.out.println(jsonData);

    // Map<String, Object> user = userRepository.findFromRegsitrations(p.getName());

    // Long villageId = jsonData.path("villageId").asLong();
    // Long tehsilId = jsonData.path("tehsilId").asLong();
    // String action = jsonData.path("action").asText();

    // JkVillage jkVillage = jkVillageRepository.findById(villageId)
    // .orElseThrow(() -> new RuntimeException("Village not found"));

    // VillageStatus status = VillageStatus.valueOf(action);

    // // 🔥 UPDATE STATUS DYNAMICALLY
    // jkVillage.setStatus(status.name());
    // JkVillage savedVillage = jkVillageRepository.save(jkVillage);

    // // 🔥 COMMON ESIGN
    // String eSign = "updatedBy: " + user.get("name")
    // + ", email: " + user.get("email")
    // + ", mobile: " + user.get("mobile")
    // + ", role: " + user.get("role_code")
    // + ", updatedDate: " + Calendar.getInstance().getTime()
    // + ", village: " + user.get("village")
    // + ", tehsil: " + user.get("tehsil");

    // // 🔥 DECLARATIONS (works for both LOCK + FINAL)
    // JsonNode declarationsNode = jsonData.path("declarations");

    // Long userId=Long.parseLong(user.get("id").toString());
    // if (savedVillage != null) {

    // JamabandiCertification jmCert = new JamabandiCertification();

    // jmCert.setCertificate(declarationsNode.toString());
    // jmCert.setCertifiedBy(userId);
    // jmCert.setCreatedAt(Calendar.getInstance().getTime());
    // jmCert.setEsign(eSign);
    // jmCert.setVillageId(villageId);
    // jmCert.setType(status.name());

    // jamabandiCertificationRepository.save(jmCert);
    // }

    // response.put("statusCode", 1);
    // response.put("message",
    // status == VillageStatus.LOCKED
    // ? "Village locked successfully"
    // : "Village finalized successfully"
    // );
    // response.put("villageId", villageId);
    // response.put("status", status.name());

    // } catch (Exception ex) {
    // response.put("status", "ERROR");
    // response.put("statusCode", 0);
    // response.put("message", ex.getMessage());
    // }

    // return response;
    // }

    public Map<String, Object> locking(JsonNode jsonData, Principal p) {

        Map<String, Object> response = new HashMap<>();

        try {
            System.out.println(jsonData);

            Map<String, Object> user = userRepository.findFromRegsitrations(p.getName());
            Long userId = Long.parseLong(user.get("id").toString());

            Long villageId = jsonData.has("villageId") && !jsonData.path("villageId").isNull()
                    ? jsonData.path("villageId").asLong()
                    : null;
            Long tehsilId = jsonData.has("tehsilId") && !jsonData.path("tehsilId").isNull()
                    ? jsonData.path("tehsilId").asLong()
                    : null;
            Long districtId = jsonData.has("districtId") && !jsonData.path("districtId").isNull()
                    ? jsonData.path("districtId").asLong()
                    : null;        

            String action = jsonData.path("action").asText();
            VillageStatus status = VillageStatus.valueOf(action);

            // Validate at least one entity is provided
            if (villageId == null && tehsilId == null &&  districtId == null) {
                throw new RuntimeException("Either villageId or tehsilId must be provided");
            }

            // Common eSign
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            String eSign = "updatedBy: " + user.get("name")
                    + ", email: " + user.get("email")
                    + ", mobile: " + user.get("mobile")
                    + ", role: " + user.get("role_code")
                    + ", updatedDate: " + sdf.format(Calendar.getInstance().getTime())
                    + ", village: " + user.get("village")
                    + ", tehsil: " + user.get("tehsil")
                    + ", district: " + user.get("district");

            JamabandiCertification jmCert = new JamabandiCertification();
            jmCert.setCertifiedBy(userId);
            jmCert.setCreatedAt(Calendar.getInstance().getTime());
            jmCert.setEsign(eSign);
            jmCert.setType(status.name());

            String entityLabel;

            if (villageId != null) {

                JsonNode declarationsNode = jsonData.path("declarations");
                String dec="NA";
                if(!declarationsNode.asText().equals("NA")){
                    dec= declarationsNode.toString();
                }

                JkVillage jkVillage = jkVillageRepository.findById(villageId)
                        .orElseThrow(() -> new RuntimeException("Village not found"));

                jkVillage.setStatus(status.name());
                jkVillageRepository.save(jkVillage);

                 BigDecimal tehIdDecimal = (BigDecimal) jkVillage.getTehId();

                 Long tehId = tehIdDecimal.longValue();
                 TehsilMaster jkTehsil = tehsilMasterRepository.findById(tehId).orElseThrow(() -> new RuntimeException("Tehsil not found"));

                jkTehsil.setLocked(false);
                tehsilMasterRepository.save(jkTehsil);

                jmCert.setVillageId(villageId);
                jmCert.setCertificate(dec);

                // System.out.println("tehId    "+Long.parseLong(user.get("tehsil_id").toString()));
                // boolean isAllVillagesFinalized = jkVillageRepository.isAllVillagesFinalized(Long.parseLong(user.get("tehsil_id").toString()));

                // if (isAllVillagesFinalized) {
                //     TehsilMaster tehMas = tehsilMasterRepository.findById(Long.parseLong(user.get("tehsil_id").toString())).get();
                //     tehMas.setLocked(true);
                //     tehsilMasterRepository.save(tehMas);
                // }
                entityLabel = "Village";

            } else  if (tehsilId != null) {
                TehsilMaster jkTehsil = tehsilMasterRepository.findById(tehsilId).orElseThrow(() -> new RuntimeException("Tehsil not found"));

                jkTehsil.setLocked(false);
                jkTehsil.setStatus(status.name());
                tehsilMasterRepository.save(jkTehsil);

                jmCert.setCertificate("NA");
                jmCert.setTehsilId(tehsilId);

                entityLabel = "Tehsil";
            }else{

                if(action.equals("UNLOCKED")){ 
                DistrictMasters distMast=districtMasterRepository.findById(districtId).orElseThrow(() -> new RuntimeException("Tehsil not found"));
                distMast.setLockedStatus(2);;
                districtMasterRepository.save(distMast);
                 jmCert.setCertificate("NA");
                jmCert.setDistrictId(districtId);
                }

                entityLabel = "District";
            }

            jamabandiCertificationRepository.save(jmCert);

            response.put("statusCode", 1);
            // response.put("message",
            //         status == VillageStatus.LOCKED
            //                 ? entityLabel + " locked successfully"
            //                 : entityLabel + " finalized successfully");
             response.put("message",entityLabel +" "+ status +" successfully");
            response.put("villageId", villageId);
            response.put("tehsilId", tehsilId);
            response.put("status", status.name());

        } catch (Exception ex) {
            response.put("status", "ERROR");
            response.put("statusCode", 0);
            response.put("message", ex.getMessage());
            ex.printStackTrace();
        }

        return response;
    }
}
