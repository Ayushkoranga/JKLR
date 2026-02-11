package org.bisag.JKRevenue.controllers;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.CreateKhasraRequest;
import org.bisag.JKRevenue.DTO.CreateKhataRequest;
import org.bisag.JKRevenue.DTO.CreateKhewatRequest;
import org.bisag.JKRevenue.DTO.LineChartPoint;
import org.bisag.JKRevenue.DTO.MapKhasraToKhataRequest;
import org.bisag.JKRevenue.DTO.MapKhataToKhewatRequest;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.payload.request.DeleteKhasraRequest;
import org.bisag.JKRevenue.services.JkMutationService;
import org.bisag.JKRevenue.services.JmKhasraDetailService;
import org.bisag.JKRevenue.services.KhasraDetailDashboardService;
import org.bisag.JKRevenue.services.KhewatAmendmentService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    UserService userService;
    JmKhasraDetailService jmKhasraDetailService;

    @Autowired
    KhewatAmendmentService khewatAmendmentService;


    @Autowired
	KhasraDetailDashboardService khasraDetailDashboardService;

    @Autowired
    JkMutationService jkMutationService;

    public AnalyticsController(UserService userService, JmKhasraDetailService jmKhasraDetailService) {
        this.userService = userService;
        this.jmKhasraDetailService = jmKhasraDetailService;
    }


    @GetMapping("/line-views")
    public List<LineChartPoint> getLineChartData() {
        return List.of(
                new LineChartPoint("2024-04-01", 222, 150),
                new LineChartPoint("2024-04-02", 97, 180)
        // fetch from DB in real use
        );
    }

    @PostMapping("/get-district-level-counts")
	public ResponseEntity<String> getDistrictLevelCounts() throws Exception {
		try {
			Map<String, Object> res = jmKhasraDetailService.getDistrictLevelCounts();
            // System.out.println("District Level Counts: " + res);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			 ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting district data"));
		}
	}

    @PostMapping("/get-tehsil-level-counts")
    public ResponseEntity<String> getTehsilLevelCounts(@RequestBody String d) {
        try {
            Long districtId = null;
            if (d != null && !d.isBlank()) {
                JsonNode jsonData = Json.deserialize(JsonNode.class, d);

                if (jsonData.has("districtId") && !jsonData.get("districtId").isNull()) {
                    districtId = jsonData.get("districtId").asLong();
                }
            }
            Map<String, Object> res = jmKhasraDetailService.getTehsilLevelCounts(districtId);
            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Error getting tehsil data");
        }
    }


    @PostMapping("/get-village-level-counts")
    public ResponseEntity<String> getVillageLevelCounts(@RequestBody String d) {
        try {
            Long districtId = null;
            Long tehsilId = null;
            if (d != null && !d.isBlank()) {
                JsonNode jsonData = Json.deserialize(JsonNode.class, d);
                if (jsonData.has("districtId") && !jsonData.get("districtId").isNull()) {
                    districtId = jsonData.get("districtId").asLong();
                }
                if (jsonData.has("tehsilId") && !jsonData.get("tehsilId").isNull()) {
                    tehsilId = jsonData.get("tehsilId").asLong();
                }
            }
            Map<String, Object> res =  jmKhasraDetailService.getVillageLevelCounts(districtId, tehsilId);
            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Error getting village data");
        }
    }


    // @PostMapping("/mis")
    // public ResponseEntity<String> getMISReport(@RequestBody String d) {
    //     try {
    //         JsonNode json = Json.deserialize(JsonNode.class, d);
    //         String reportType = json.get("reportType").asText();
    //         JsonNode filters = json.get("filters");
    //         Long districtId = (filters != null && filters.has("districtId") && !filters.get("districtId").isNull())
    //                 ? filters.get("districtId").asLong()
    //                 : null;
    //         Long tehsilId = (filters != null && filters.has("tehsilId") && !filters.get("tehsilId").isNull())
    //                 ? filters.get("tehsilId").asLong()
    //                 : null;

    //         JsonNode pagination = json.get("pagination");
    //         int pageIndex = pagination.get("pageIndex").asInt();
    //         int pageSize  = pagination.get("pageSize").asInt();

    //         Map<String, Object> res = jmKhasraDetailService.getMISReport(reportType, districtId, tehsilId, pageIndex, pageSize);
    //         return ResponseEntity.ok(Json.serialize(res));
    //     } catch (Exception ex) {
    //         ex.printStackTrace();
    //         return ResponseEntity.badRequest().body("Error fetching MIS report");
    //     }
    // }

    @PostMapping("/get-dist-teh-vill-report-count")
	public ResponseEntity<String> getDistTehVillCountReport(@RequestBody(required = false) String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			List<Map<String, Object>> data = khasraDetailDashboardService.getDistTehVillCountReport(jsonData);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

    @PostMapping("/get-detailed-analytic-report")
	public ResponseEntity<String> getDetailedAnalyticReport(@RequestBody(required = false) String d,HttpServletResponse response) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			Map<String, Object> data = khasraDetailDashboardService.getDetailedAnalyticReport(jsonData,response);
            if (response.isCommitted()) {
                // Excel already written → DO NOT return JSON
                return null;
            }
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

    @PostMapping("/get-mutation-analytics-report")
    public ResponseEntity<String> getMutationAnalyticsReport(
            @RequestBody(required = false) String d,
            HttpServletResponse response) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, d);
          //  System.out.println("Received request for Mutation Analytics Report with data: " + jsonData);
            Map<String, Object> data = jkMutationService.getMutationAnalyticsReport(jsonData, response);
            if (response.isCommitted()) {
                return null; // for excel later
            }
            return ResponseEntity.ok(Json.serialize(data));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
        }
    }


    @PostMapping("/get-error-report")
	public ResponseEntity<String> getErrorReport(@RequestBody(required = false) String d,HttpServletResponse response) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSONData: " + jsonData);
			Map<String, Object> data = khasraDetailDashboardService.getErrorReport(jsonData,response);
            if (response.isCommitted()) {
                // Excel already written → DO NOT return JSON
                return null;
            }
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

    @PostMapping("/get-progress-overview-report")
	public ResponseEntity<String> getProgressOverViewReport(@RequestBody(required = false) String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
		//	System.out.println("JSON: " + jsonData);
			Map<String, Object> data = khasraDetailDashboardService.getProgressOverViewReport(jsonData);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}


    // nikhil code for khewat amendment 14012026
    // @PostMapping("/create-khewat")
    // public ResponseEntity<?> createKhewat(@RequestBody String request, Principal principal) throws Exception {
    //     CreateKhewatRequest req = Json.deserialize(CreateKhewatRequest.class, request);
    //     System.out.println("CreateKhewatRequest: " + req);
    //     User user = userService.getCurrentUser(principal.getName());
    //     System.out.println("Logged in user: " + user);
    //     khewatAmendmentService.createKhewat(req, user);
    //     return ResponseEntity.ok(new MessageResponse("New Khewat created successfully!"));
    // }

    // @PostMapping("/create-khewat")
    // public ResponseEntity<String> createKhewat(@RequestBody String request, Principal principal) {
    //     try {
    //         CreateKhewatRequest req = Json.deserialize(CreateKhewatRequest.class, request);
    //         User user = userService.getCurrentUser(principal.getName());

    //         khewatAmendmentService.createKhewat(req, user);

    //         Map<String, Object> res = new HashMap<>();
    //         res.put("statusCode", "1");
    //         res.put("message", "New Khewat created successfully!");

    //         return ResponseEntity.ok(Json.serialize(res));

    //     } catch (RuntimeException ex) {
    //         Map<String, Object> res = new HashMap<>();
    //         res.put("statusCode", "2");
    //         res.put("message", ex.getMessage());  

    //         return ResponseEntity.ok(Json.serialize(res));
    //     } catch (Exception ex) {
    //         ex.printStackTrace();
    //         Map<String, Object> res = new HashMap<>();
    //         res.put("statusCode", "0");
    //         res.put("message", "Internal Server Error");

    //         return ResponseEntity.badRequest().body(Json.serialize(res));
    //     }
    // }

    @PostMapping("/create-khewat")
    public ResponseEntity<String> createKhewat(@RequestBody String request, Principal principal) throws Exception {
        try {
            CreateKhewatRequest req = Json.deserialize(CreateKhewatRequest.class, request);
            User user = userService.getCurrentUser(principal.getName());

            khewatAmendmentService.createKhewat(req, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "New Khewat created successfully!");

            return ResponseEntity.ok(Json.serialize(res));
        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());

            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            ex.printStackTrace();
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");

            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }

    @PostMapping("/create-khata")
    public ResponseEntity<String> createKhata(@RequestBody String request, Principal principal) throws Exception {
        try {
            CreateKhataRequest req = Json.deserialize(CreateKhataRequest.class, request);
            User user = userService.getCurrentUser(principal.getName());

            khewatAmendmentService.createKhata(req, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "New Khata created successfully!");

            return ResponseEntity.ok(Json.serialize(res));

        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());

            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");

            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }

    @PostMapping("/create-khasra")
    public ResponseEntity<String> createKhasra(@RequestBody String request, Principal principal) throws Exception {
        try {
            CreateKhasraRequest req = Json.deserialize(CreateKhasraRequest.class, request);
            User user = userService.getCurrentUser(principal.getName());

            khewatAmendmentService.createKhasra(req, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "New Khasra created successfully!");

            return ResponseEntity.ok(Json.serialize(res));

        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());

            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");

            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }


    @PostMapping("/get-khewat-by-village")
    public ResponseEntity<String> getKhewat(@RequestBody String d) throws Exception {   
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, d);
            Long villageId = jsonData.get("villageId").asLong();
            int pageIndex = jsonData.has("pageIndex") ? jsonData.get("pageIndex").asInt() : 0;
            int pageSize  = jsonData.has("pageSize") ? jsonData.get("pageSize").asInt() : 10;
            Map<String, Object> response = khewatAmendmentService.getKhewatByVillagePaginated(villageId, pageIndex, pageSize);
            return ResponseEntity.ok(Json.serialize(response));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
        }
    }
    

    @PostMapping("/get-khata-by-khewat")
    public ResponseEntity<String> getKhataByKhewat(@RequestBody String d) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, d);
            Long villageId = jsonData.get("villageId").asLong();
            String khewatId = jsonData.get("khewatId").asText();
            int pageIndex = jsonData.get("pageIndex").asInt();
            int pageSize = jsonData.get("pageSize").asInt();
            Map<String, Object> result = khewatAmendmentService.getKhataByKhewatPaginated(
                    villageId, khewatId, pageIndex, pageSize
            );
            return ResponseEntity.ok(Json.serialize(result));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
        }
    }


    @PostMapping("/get-khasra-by-khata")
    public ResponseEntity<String> getKhasraByKhata(@RequestBody String d) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, d);
            Long villageId = jsonData.get("villageId").asLong();
            String khewatId = jsonData.get("khewatId").asText();
            String khataId = jsonData.get("khataId").asText();
            int pageIndex = jsonData.get("pageIndex").asInt();
            int pageSize = jsonData.get("pageSize").asInt();
            Map<String, Object> result = khewatAmendmentService.getKhasraByKhataPaginated(
                    villageId, khewatId, khataId, pageIndex, pageSize
            );
            return ResponseEntity.ok(Json.serialize(result));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
        }
    }

    // deleted apis for khewat, khata and khasra
    @PostMapping("/delete-khewat")
    public ResponseEntity<String> deleteKhewat(@RequestBody String request, Principal principal) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, request);

            BigDecimal villageId = new BigDecimal(jsonData.get("villageId").asText());
            String khewatId = jsonData.get("khewatId").asText();

            User user = userService.getCurrentUser(principal.getName());

            khewatAmendmentService.deleteKhewat(villageId, khewatId, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "Khewat deleted successfully!");

            return ResponseEntity.ok(Json.serialize(res));

        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());

            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");

            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }

    @PostMapping("/delete-khata")
    public ResponseEntity<String> deleteKhata(@RequestBody String request, Principal principal) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, request);

            BigDecimal villageId = new BigDecimal(jsonData.get("villageId").asText());
            String khewatId = jsonData.get("khewatId").asText();
            String khataId = jsonData.get("khataId").asText();

            User user = userService.getCurrentUser(principal.getName());

            khewatAmendmentService.deleteKhata(villageId, khewatId, khataId, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "Khata deleted successfully!");

            return ResponseEntity.ok(Json.serialize(res));

        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());

            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");

            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }

    @PostMapping("/delete-khasra")
    public ResponseEntity<String> deleteKhasra(@RequestBody String request, Principal principal) throws Exception {
        try {
            DeleteKhasraRequest req = Json.deserialize(DeleteKhasraRequest.class, request);
            User user = userService.getCurrentUser(principal.getName());
            khewatAmendmentService.deleteKhasra(req, user);
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "Khasra deleted successfully!");
            return ResponseEntity.ok(Json.serialize(res));
        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());
            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            ex.printStackTrace();
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");
            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }

    @PostMapping("/get-khasra-by-village-and-khewat")
    public ResponseEntity<String> getKhasraByVillageandKhewat(@RequestBody String d) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, d);
            Long villageId = jsonData.get("villageId").asLong();
            String khewatId = jsonData.get("khewatId").asText();
            Map<String, Object> result = khewatAmendmentService.getKhasraByVillageandKhewat(villageId, khewatId);
            return ResponseEntity.ok(Json.serialize(result));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
        }
    }


    @PostMapping("/map-khasra-to-khata")
    public ResponseEntity<String> mapKhasraToKhata(@RequestBody String request, Principal principal) throws Exception {
        try {
            MapKhasraToKhataRequest req = Json.deserialize(MapKhasraToKhataRequest.class, request);

            if (req.getVillageId() == null || req.getKhewatId() == null || req.getKhataId() == null) {
                Map<String, Object> res = new HashMap<>();
                res.put("statusCode", "2");
                res.put("message", "VillageId, KhewatId and KhataId are required.");
                return ResponseEntity.ok(Json.serialize(res));
            }

            if (req.getKhasraIds() == null || req.getKhasraIds().isEmpty()) {
                Map<String, Object> res = new HashMap<>();
                res.put("statusCode", "2");
                res.put("message", "Please select at least 1 khasra.");
                return ResponseEntity.ok(Json.serialize(res));
            }

            User user = userService.getCurrentUser(principal.getName());

            khewatAmendmentService.mapKhasraToKhata(req, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "Mapping updated successfully!");

            return ResponseEntity.ok(Json.serialize(res));

        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());
            return ResponseEntity.ok(Json.serialize(res));

        } catch (Exception ex) {
            ex.printStackTrace();
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");
            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }

    @PostMapping("/get-khata-by-village-where-khewat-missing")
    public ResponseEntity<String> getKhataByVillageWhereKhewatMissing(@RequestBody String d) throws Exception {
        try {
            JsonNode jsonData = Json.deserialize(JsonNode.class, d);
            Long villageId = jsonData.get("villageId").asLong();

            Map<String, Object> result = khewatAmendmentService.getKhataByVillageWhereKhewatMissing(villageId);

            return ResponseEntity.ok(Json.serialize(result));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
        }
    }

    @PostMapping("/map-khata-to-khewat")
    public ResponseEntity<String> mapKhataToKhewat(@RequestBody String request, Principal principal) throws Exception {
        try {
            MapKhataToKhewatRequest req = Json.deserialize(MapKhataToKhewatRequest.class, request);

            if (req.getVillageId() == null || req.getKhewatId() == null) {
                Map<String, Object> res = new HashMap<>();
                res.put("statusCode", "2");
                res.put("message", "VillageId and KhewatId are required.");
                return ResponseEntity.ok(Json.serialize(res));
            }

            if (req.getKhataIds() == null || req.getKhataIds().isEmpty()) {
                Map<String, Object> res = new HashMap<>();
                res.put("statusCode", "2");
                res.put("message", "Please select at least 1 khata.");
                return ResponseEntity.ok(Json.serialize(res));
            }

            User user = userService.getCurrentUser(principal.getName());
            khewatAmendmentService.mapKhataToKhewat(req, user);

            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "1");
            res.put("message", "Mapping updated successfully!");
            return ResponseEntity.ok(Json.serialize(res));

        } catch (RuntimeException ex) {
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "2");
            res.put("message", ex.getMessage());
            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            ex.printStackTrace();
            Map<String, Object> res = new HashMap<>();
            res.put("statusCode", "0");
            res.put("message", "Internal Server Error");
            return ResponseEntity.badRequest().body(Json.serialize(res));
        }
    }


    






}
