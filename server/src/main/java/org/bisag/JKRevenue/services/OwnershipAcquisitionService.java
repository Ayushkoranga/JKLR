package org.bisag.JKRevenue.services;
import java.util.List;

import org.bisag.JKRevenue.models.AcquisitionType;
import org.bisag.JKRevenue.models.OwnershipType;
import org.bisag.JKRevenue.repository.AcquisitionTypeRepository;
import org.bisag.JKRevenue.repository.OwnershipTypeRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OwnershipAcquisitionService {

    private final OwnershipTypeRepository ownershipTypeRepository;
    private final AcquisitionTypeRepository acquisitionTypeRepository;

    public List<OwnershipType> getAllOwnershipTypes() {
        return ownershipTypeRepository.findAll();
    }

    public List<AcquisitionType> getAllAcquisitionTypes() {
        return acquisitionTypeRepository.findAll();
    }
}
