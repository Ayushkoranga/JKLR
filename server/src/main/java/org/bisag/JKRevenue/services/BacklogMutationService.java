package org.bisag.JKRevenue.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.repository.BacklogMutationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BacklogMutationService {

    @Autowired
    BacklogMutationRepository backlogMutationRepository;

     @Autowired
    JkVillageService jkVillageService;

   public Map<String, Object> getMutationCount(User user) {
        try {
            Set<Role> roles = user.getRoles();
            ERole userRole = null;
            List<Long> villages = new ArrayList<>();

            for (Role r : roles) {
                userRole = r.getName();
                if (userRole.equals(ERole.ROLE_TEHSILDAR) || userRole.equals(ERole.ROLE_NAIB_TEHSILDAR)) {
                    villages = jkVillageService.getVillageListByTehsil(user.getTehsilId());
                } else if (userRole.equals(ERole.ROLE_PATWARI)) {
                    villages = Collections.singletonList(user.getVillageId());
                }
            }
            Map<String, Object> jamabandiCount = backlogMutationRepository.getMutationCount(villages);
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

   public BacklogMutation getMutationById(Long mutationId) {
    try {
          
            BacklogMutation jamabandiCount = backlogMutationRepository.findById(mutationId).get();
            return jamabandiCount;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
   }

}
