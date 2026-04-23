package org.bisag.JKRevenue.controllers;

import java.util.List;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.DTO.OwnerDetailsDto;
import org.bisag.JKRevenue.services.CultivatorService;
import org.bisag.JKRevenue.services.LandTypeService;
import org.bisag.JKRevenue.services.OwnerDetailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/khewatModification")
@RequiredArgsConstructor
public class KhewatModificationController {

    private final OwnerDetailService ownerDetailService;
    private final CultivatorService cultivatorService;
    private final LandTypeService landTypeService;

    @PostMapping("/saveOwnerCultivatorAndLandType")
    public ResponseEntity<?> saveOwnerCultivatorAndLandType(@RequestBody KhewatModificationSaveRequest request) {
        try {
            ownerDetailService.saveOwners(request);
            cultivatorService.saveCultivators(request);
            landTypeService.saveLandTypes(request);
            return ResponseEntity.ok("All data saved successfully");

        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }






    
}
