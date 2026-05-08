package org.bisag.JKRevenue.services;
import java.util.List;

import org.bisag.JKRevenue.models.OwnershipType;
import org.bisag.JKRevenue.repository.OwnershipTypeRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OwnershipAcquisitionService {

    private final OwnershipTypeRepository ownershipTypeRepository;

    public List<OwnershipType> getAllOwnershipTypes() {
        return ownershipTypeRepository.findAll();
    }

}
