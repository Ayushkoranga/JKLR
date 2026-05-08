package org.bisag.JKRevenue.services;

import java.security.Principal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bisag.JKRevenue.DTO.BacklogMutationDto;
import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.JamabandiCertification;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.enums.VillageStatus;
import org.bisag.JKRevenue.models.jamabandi.JkVillage;
import org.bisag.JKRevenue.repository.DistrictMasterRepository;
import org.bisag.JKRevenue.repository.JamabandiCertificationRepository;
import org.bisag.JKRevenue.repository.JkVillageRepository;
import org.bisag.JKRevenue.repository.TehsilMasterRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.json.Json;

@Service
public class JkVillageService {

 @Autowired
 JkVillageRepository jkVillageRepository;

 @Autowired
 TehsilMasterRepository jkTehsilRepository;

 @Autowired
 DistrictMasterRepository jkDistrictRepository;

  @Autowired 
 UserRepository userRepository;

  @Autowired
JamabandiCertificationRepository jamabandiCertificationRepository;

        public List<Long> getVillageListByTehsil(Long tehsilId) {
        try {
            // get all districts from the database
            List<Long> villages =jkVillageRepository.getVillageListByTehsil(tehsilId);
            return villages;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<Long> getVillageListByDistrict(Long districtId) {
        try {
            return jkVillageRepository.getVillageListByDistrict(districtId);
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages by district", ex);
        }
    }

//   public Map<String, Object> lockVillage(Long villageId) {
//     Map<String, Object> response = new HashMap<>();
//     try {
//         JkVillage jkVillage = jkVillageRepository.findById(villageId).orElseThrow(() -> new RuntimeException("Village not found"));

//         jkVillage.setStatus(String.valueOf(VillageStatus.READY_FOR_LOCK));
//         jkVillageRepository.save(jkVillage);

//         response.put("statusCode", 1);
//         response.put("message", "Village locked successfully");
//         response.put("villageId", villageId);

//     } catch (Exception ex) {
//         response.put("status", "ERROR");
//         response.put("statusCode", 0);
//         response.put("message", ex.getMessage());
//     }
//     return response;
// }

public Map<String, Object> lockEntity(JsonNode jsonData,Principal p) {
    Map<String, Object> response = new HashMap<>();

    String level=jsonData.path("level").asText();
    Long villageId=jsonData.path("villageId").asLong();
    Long tehsilId=jsonData.path("tehsilId").asLong();
    Long districtId=jsonData.path("districtId").asLong();
    String status=jsonData.path("status").asText();
    boolean isLocked=jsonData.path("isLocked").asBoolean();

    Map<String, Object> user = userRepository.findFromRegsitrations(p.getName());
    Long userId = Long.parseLong(user.get("id").toString());
    JamabandiCertification jmCert = new JamabandiCertification();

    try {
        switch (level) {

            case "VILLAGE" -> {
                JkVillage village = jkVillageRepository.findById(villageId)
                        .orElseThrow(() -> new RuntimeException("Village not found"));

                status=status.equals("LOCKED")?VillageStatus.READY_FOR_LOCK.name():VillageStatus.UNLOCKED.name();
                village.setStatus(status);
                jkVillageRepository.save(village);

                jmCert.setVillageId(villageId);
                response.put("message", "Lock Request Sent To Tehsildar");
                response.put("villageId", villageId);
            }

            case "TEHSIL" -> {
                TehsilMaster tehsil = jkTehsilRepository.findById(tehsilId)
                        .orElseThrow(() -> new RuntimeException("Tehsil not found"));

                tehsil.setLocked(isLocked);;
                jkTehsilRepository.save(tehsil);

                jmCert.setTehsilId(tehsilId);
                response.put("message", "Tehsil "+ status +" successfully");
                response.put("tehsilId", tehsilId);
            }

            case "DISTRICT" -> {
                DistrictMasters district = jkDistrictRepository.findById(districtId)
                        .orElseThrow(() -> new RuntimeException("District not found"));

                // district.setLocked(isLocked);
                district.setLockedStatus(1);
                jkDistrictRepository.save(district);

                jmCert.setDistrictId(districtId);
                response.put("message", "District "+ status +" successfully");
                response.put("districtId", districtId);
            }
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        String eSign = "updatedBy: " + user.get("name")
        + ", email: " + user.get("email")
        + ", mobile: " + user.get("mobile")
        + ", role: " + user.get("role_code")
        + ", updatedDate: " + sdf.format(Calendar.getInstance().getTime())
        + ", village: " + user.get("village")
        + ", tehsil: " + user.get("tehsil")
        + ", district: " + user.get("district");

        jmCert.setCertifiedBy(userId);
        jmCert.setCreatedAt(Calendar.getInstance().getTime());
        jmCert.setEsign(eSign);
        jmCert.setType(status);
        jmCert.setCertificate("NA");

        jamabandiCertificationRepository.save(jmCert);


        response.put("statusCode", 1);

    } catch (Exception ex) {
        response.put("statusCode", 0);
        response.put("message", ex.getMessage());
    }

    return response;
}

  public Map<String,Object> getLockedVillages(JsonNode json) {
    try {

        System.out.println("jsonData  "+json);
        Map<String, Object> response = new HashMap<>();

         int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
          
                    //   Set<Role> roles = user.getRoles();

                     //   ERole userRole = roles.stream().findFirst().orElse(null).getName();

           //  System.out.println("json "+json);
             Long requestedDistrictId = json.get("selectedData").has("district") ? json.path("selectedData").path("district").asLong() : 0;
             Long requestedTehsilId = json.get("selectedData").has("tehsil") ? json.path("selectedData").path("tehsil").asLong() : 0;
             Long requestedVillageId = json.get("selectedData").has("village") ? json.path("selectedData").path("village").asLong() : 0;
  

            //   System.out.println("villages: " + villages);
            //   System.out.println("userRole: " + userRole);
            // //   System.out.println("requestedVillageId: " + requestedVillageId);
            //   System.out.println("requestedTehsilId: " + requestedTehsilId);
            //   System.out.println("requestedDistrictId:"+requestedDistrictId);

            // System.out.println("villId "+villId+" requestedDistrictId "+requestedDistrictId+" tehsil "+tehsil);

         

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

          // System.out.println("requestedDistrictId "+requestedDistrictId+" requestedTehsilId "+requestedTehsilId+" villages "+villages+"statusesSize "+statusesSize);

            // Page<BacklogMutationDto> result =
            // jmMutationBacklogRepository.findAllBacklogMutation(search, villId,pageable);
            Page<Map<String, Object>> result = jkVillageRepository.getLockedVillagesByTehsil(
                    search,
                    requestedDistrictId,
                    requestedTehsilId,
                    requestedVillageId,
                    pageable);

                    response.put("draw", draw);
                    response.put("data", result.getContent());
                    response.put("recordsTotal", result.getTotalElements());
                    response.put("recordsFiltered", result.getTotalElements());
                    response.put("statusCode", "1");
            return response;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting villages by Tehsil", ex);
        }
  }

  public VillageMaster isVillageLocked(Long villageId) {
    try {
            return jkVillageRepository.isVillageLocked(villageId);
        } catch (Exception ex) {
            throw new RuntimeException("getting error", ex);
        }
  }

  public boolean isAllVillageLockedinTehsil(Long tehsilId) {
     try {
        System.out.println("tehsilId    "+tehsilId);
            return jkVillageRepository.isAllVillagesFinalized(tehsilId);
        } catch (Exception ex) {
            throw new RuntimeException("getting error", ex);
        }
  }


}
