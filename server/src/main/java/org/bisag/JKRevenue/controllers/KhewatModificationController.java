package org.bisag.JKRevenue.controllers;

import java.util.Map;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.services.CultivatorService;
import org.bisag.JKRevenue.services.LandTypeService;
import org.bisag.JKRevenue.services.OwnerDetailService;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/khewatModification")
@RequiredArgsConstructor
public class KhewatModificationController {

    private final OwnerDetailService ownerDetailService;
    private final CultivatorService cultivatorService;
    private final LandTypeService landTypeService;

    @PostMapping("/saveOwnerCultivatorAndLandType")
    public ResponseEntity<String> saveOwnerCultivatorAndLandType(@RequestBody String req) {
        try {
            // ✅ Decrypt once and map directly to the request object
            KhewatModificationSaveRequest request = Json.deserialize(KhewatModificationSaveRequest.class, req);

            ownerDetailService.saveOwners(request);
            cultivatorService.saveCultivators(request);
            landTypeService.saveLandTypes(request);

            return ResponseEntity.ok(Json.serialize("All data saved successfully"));

        } catch (Exception ex) {
            ex.printStackTrace();
            try {
                return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error");
            }
        }
    }

    // @PostMapping("/getOwners")
    // public ResponseEntity<?> getOwners(@RequestBody Map<String, Object> req) {
    //     try {
    //         Long villageId = Long.valueOf(req.get("villageId").toString());
    //         String khewatId = req.get("khewatId").toString();

    //         return ResponseEntity.ok(ownerDetailService.getOwners(villageId, khewatId));

    //     } catch (Exception e) {
    //         return ResponseEntity.badRequest().body(e.getMessage());
    //     }
    // }

    @PostMapping("/getOwners")
    public ResponseEntity<?> getOwners(@RequestBody String req) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, req);
            Long villageId = json.get("villageId").asLong();
            String khewatId = json.get("khewatId").asText();

            return ResponseEntity.ok(
                    Json.serialize(ownerDetailService.getOwners(villageId, khewatId))
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            try {
                return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error");
            }
        }
    }

    // @PostMapping("/getCultivators")
    // public ResponseEntity<?> getCultivators(@RequestBody Map<String, Object> req) {
    //     try {
    //         Long villageId = Long.valueOf(req.get("villageId").toString());
    //         String khewatId = req.get("khewatId").toString();
    //         String khataId = req.get("khataId").toString();

    //         return ResponseEntity.ok(
    //             cultivatorService.getCultivators(villageId, khewatId, khataId)
    //         );

    //     } catch (Exception e) {
    //         return ResponseEntity.badRequest().body(e.getMessage());
    //     }
    // }


    @PostMapping("/getCultivators")
    public ResponseEntity<String> getCultivators(@RequestBody String req) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, req);

            Long villageId = json.get("villageId").asLong();
            String khewatId = json.get("khewatId").asText();
            String khataId = json.get("khataId").asText();

            return ResponseEntity.ok(
                    Json.serialize(
                            cultivatorService.getCultivators(villageId, khewatId, khataId)
                    )
            );

        } catch (Exception ex) {
            ex.printStackTrace();
            try {
                return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error");
            }
        }
    }

    // @PostMapping("/getLandTypes")
    // public ResponseEntity<?> getLandTypes(@RequestBody Map<String, Object> req) {
    //     try {
    //         Long villageId = Long.valueOf(req.get("villageId").toString());
    //         String khewatId = req.get("khewatId").toString();
    //         String khataId = req.get("khataId").toString();
    //         String khasraId = req.get("khasraId").toString();

    //         return ResponseEntity.ok(
    //             landTypeService.getLandTypes(villageId, khewatId, khataId, khasraId)
    //         );

    //     } catch (Exception e) {
    //         return ResponseEntity.badRequest().body(e.getMessage());
    //     }
    // }

    @PostMapping("/getLandTypes")
    public ResponseEntity<String> getLandTypes(@RequestBody String req) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, req);

            Long villageId = json.get("villageId").asLong();
            String khewatId = json.get("khewatId").asText();
            String khataId = json.get("khataId").asText();
            String khasraId = json.get("khasraId").asText();

            return ResponseEntity.ok(
                    Json.serialize(
                            landTypeService.getLandTypes(villageId, khewatId, khataId, khasraId)
                    )
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            try {
                return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error");
            }
        }
    }

    






    
}
