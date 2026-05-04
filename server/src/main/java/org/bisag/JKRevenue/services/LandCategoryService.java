package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.models.LandType;
import org.bisag.JKRevenue.repository.LandCategoryRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LandCategoryService {

    private final LandCategoryRepository landCategoryRepository;

    public List<LandType> getAllLandCategories() {
        return landCategoryRepository.findAll();
    }

}