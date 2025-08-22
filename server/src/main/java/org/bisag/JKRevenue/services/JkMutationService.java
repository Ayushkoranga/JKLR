package org.bisag.JKRevenue.services;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.bisag.JKRevenue.repository.JkMutationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class JkMutationService {

    @Autowired
    JkMutationRepository jkMutationRepository;

    public  List<Map<String,Object>> getAllMutationType() {
        try {

            List<Map<String,Object>> mutType = jkMutationRepository.getAllMutations();
            return mutType;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting data");
        }
   
    }
    }


