package org.bisag.JKRevenue.services;

import java.util.List;

import org.bisag.JKRevenue.models.LandCategory;
import org.bisag.JKRevenue.repository.LandCategoryRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LandCategoryService {

    private final LandCategoryRepository landCategoryRepository;

    public List<LandCategory> getAllLandCategories() {
        return landCategoryRepository.findAll();
    }

}