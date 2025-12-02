package org.bisag.JKRevenue.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.models.mutation.DeductedSoilArea;
import org.bisag.JKRevenue.models.mutation.MutationSoilDetail;
import org.bisag.JKRevenue.models.mutation.NewOwners;
import org.bisag.JKRevenue.repository.BacklogMutationRepository;
import org.bisag.JKRevenue.repository.DeductedSoilAreaRepository;
import org.bisag.JKRevenue.repository.MutationSoilDetailRepository;
import org.bisag.JKRevenue.repository.NewOwnersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BacklogMutationService {

    @Autowired
    BacklogMutationRepository backlogMutationRepository;

    @Autowired
    JkVillageService jkVillageService;

    @Autowired
    NewOwnersRepository newOwnersRepository;

    @Autowired
    MutationSoilDetailRepository mutationSoilDetailRepository;

    @Autowired
    DeductedSoilAreaRepository deductedSoilAreaRepository;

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

    public Map<String, Object> getBacklogMutationById(Long mutationId) {
        try {

            Map<String, Object> mutationRecord = new HashMap<>();

            BacklogMutation mutData = backlogMutationRepository.findById(mutationId).get();
            List<Map<String,Object>> newOwner = newOwnersRepository.findNewOwnersByMutationId(mutationId);
            List<Map<String,Object>> mutSoilDet = mutationSoilDetailRepository.findMutationByMutationId(mutationId);
            List<DeductedSoilArea> dedSoilArea = deductedSoilAreaRepository.findByMutationId(mutationId);

            mutationRecord.put("mutData", mutData);
            mutationRecord.put("newOwner", newOwner);
            mutationRecord.put("mutSoilDet", mutSoilDet);
            mutationRecord.put("dedSoilArea", dedSoilArea);

            return mutationRecord;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
    }

}
