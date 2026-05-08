package org.bisag.JKRevenue.controllers;

import java.util.Map;

import org.bisag.JKRevenue.DTO.KhewatModificationSaveRequest;
import org.bisag.JKRevenue.services.KhataQuantumService;
import org.bisag.JKRevenue.services.KhewatQuantumService;
import org.bisag.JKRevenue.services.OwnershipAcquisitionService;
import org.bisag.JKRevenue.services.SoilMutationTypeService;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
    private final KhewatQuantumService khewatQuantumService;
    private final KhataQuantumService khataQuantumService;
    private final SoilMutationTypeService soilMutationTypeService;
    private final OwnershipAcquisitionService ownershipAcquisitionService;

    @PostMapping("/saveOwnerCultivatorAndLandType")
    public ResponseEntity<String> saveOwnerCultivatorAndLandType(@RequestBody String req) {
        try {

            KhewatModificationSaveRequest request = Json.deserialize(KhewatModificationSaveRequest.class, req);
            khewatQuantumService.saveOwners(request);
            khataQuantumService.saveCultivators(request);
            soilMutationTypeService.saveSoilAndMutationTypes(request);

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
            //String khewatId = json.get("khewatId").asText();
            String khewatId = json.has("khewatId") && !json.get("khewatId").isNull()
                        ? json.get("khewatId").asText()
                        : null;

            if ("null".equalsIgnoreCase(khewatId) || khewatId != null && khewatId.trim().isEmpty()) {
                khewatId = null;
            }

            return ResponseEntity.ok(
                    Json.serialize(khewatQuantumService.getOwners(villageId, khewatId))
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
            String khewatId = json.has("khewatId") && !json.get("khewatId").isNull()
                    ? json.get("khewatId").asText()
                    : null;

            if ("null".equalsIgnoreCase(khewatId) || (khewatId != null && khewatId.trim().isEmpty())) {
                khewatId = null;
            }

            String khataId = json.has("khataId") && !json.get("khataId").isNull()
                    ? json.get("khataId").asText()
                    : null;

            if ("null".equalsIgnoreCase(khataId) || (khataId != null && khataId.trim().isEmpty())) {
                khataId = null;
            }

            return ResponseEntity.ok(
                    Json.serialize(
                            khataQuantumService.getCultivators(villageId, khewatId, khataId)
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
                            soilMutationTypeService.getLandTypes(villageId, khewatId, khataId, khasraId)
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

    @PostMapping("/getLandTypesFlat")
    public ResponseEntity<String> getLandTypesFlat(@RequestBody String req) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, req);
            Long villageId = json.get("villageId").asLong();
            String khewatId = json.get("khewatId").asText();
            String khataId = json.get("khataId").asText();
            String khasraId = json.get("khasraId").asText();

            return ResponseEntity.ok(
                Json.serialize(
                    soilMutationTypeService.getLandTypesFlat(villageId, khewatId, khataId, khasraId)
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
				soilMutationTypeService.getKhasraSoilMutationDetails(khasraId);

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

    @GetMapping("/get-all-ownership-types")
    public ResponseEntity<String> getAllOwnershipTypes() {
        try {

            return ResponseEntity.ok(
                Json.serialize(
                    ownershipAcquisitionService.getAllOwnershipTypes()
                )
            );

        } catch (Exception ex) {
            ex.printStackTrace();

            try {
                return ResponseEntity.badRequest()
                        .body(Json.serialize("Internal Server Error"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error");
            }
        }
    }

    // @GetMapping("/get-all-acquisition-types")
    // public ResponseEntity<String> getAllAcquisitionTypes() {
    //     try {

    //         return ResponseEntity.ok(
    //             Json.serialize(
    //                 ownershipAcquisitionService.getAllAcquisitionTypes()
    //             )
    //         );

    //     } catch (Exception ex) {
    //         ex.printStackTrace();

    //         try {
    //             return ResponseEntity.badRequest()
    //                     .body(Json.serialize("Internal Server Error"));
    //         } catch (Exception e) {
    //             return ResponseEntity.badRequest().body("Error");
    //         }
    //     }
    // }

    @PostMapping("/getAgristackData")
    public ResponseEntity<String> getAgristackData(@RequestBody String req) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, req);
            Long villageId =
                    json.has("villageId") &&
                    !json.get("villageId").isNull()
                            ? json.get("villageId").asLong()
                            : null;
            String khewatId =
                    json.has("khewatId") &&
                    !json.get("khewatId").isNull()
                            ? json.get("khewatId").asText()
                            : null;
            String khataId =
                    json.has("khataId") &&
                    !json.get("khataId").isNull()
                            ? json.get("khataId").asText()
                            : null;
            String khasraId =
                    json.has("khasraId") &&
                    !json.get("khasraId").isNull()
                            ? json.get("khasraId").asText()
                            : null;
            return ResponseEntity.ok(
                    Json.serialize(
                            soilMutationTypeService.getAgristackData(
                                    villageId,
                                    khewatId,
                                    khataId,
                                    khasraId
                            )
                    )
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            try {
                return ResponseEntity.badRequest()
                        .body(Json.serialize("Internal Server Error"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body("Error");
            }
        }
    }




    
}
