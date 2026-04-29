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

            KhewatModificationSaveRequest request = Json.deserialize(KhewatModificationSaveRequest.class, req);
            ownerDetailService.saveOwners(request);
            cultivatorService.saveCultivators(request);
            landTypeService.saveSoilAndMutationTypes(request);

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

    @PostMapping("/get-khasra-soil-mutation-details")
	public ResponseEntity<String> getKhasraSoilMutationDetails(@RequestBody String d) {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			String khasraId = jsonData.get("khasraId").asText();

			Map<String, Object> data =
				landTypeService.getKhasraSoilMutationDetails(khasraId);

			return ResponseEntity.ok(Json.serialize(data));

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
