package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.models.LandCategory;
import org.bisag.JKRevenue.models.LandSubType;
import org.bisag.JKRevenue.repository.LandStatusRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LandStatusService {

    private final LandStatusRepository landStatusRepository;

    public List<LandSubType> getAllLandStatus() {
        return landStatusRepository.findAll();
    }
    
}
