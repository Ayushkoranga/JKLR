package org.bisag.JKRevenue.controllers;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.bisag.JKRevenue.DTO.VillageMultiSelectRequest;
import org.bisag.JKRevenue.DTO.VillageOption;
import org.bisag.JKRevenue.audit.Auditable;
import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.JamabandiErrorMaster;
import org.bisag.JKRevenue.models.LandType;
import org.bisag.JKRevenue.models.LandSubType;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.models.enums.AuditAction;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.jamabandi.JKQaom;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JmKhasraDetail;
import org.bisag.JKRevenue.models.mutation.BacklogMutation;
import org.bisag.JKRevenue.payload.request.UpdateProfileRequest;
import org.bisag.JKRevenue.payload.response.MessageResponse;
import org.bisag.JKRevenue.security.ratelimit.RateLimited;
import org.bisag.JKRevenue.services.ActionHistoryService;
import org.bisag.JKRevenue.services.BacklogMutationService;
import org.bisag.JKRevenue.services.DistrictMasterService;
import org.bisag.JKRevenue.services.ExportService;
import org.bisag.JKRevenue.services.JKQaomService;
import org.bisag.JKRevenue.services.JamabandiCertificationService;
import org.bisag.JKRevenue.services.JamabandiErrorMasterService;
import org.bisag.JKRevenue.services.JamabandiSubErrorService;
import org.bisag.JKRevenue.services.JkMutationService;
import org.bisag.JKRevenue.services.JkSoilTypService;
import org.bisag.JKRevenue.services.JkVillageService;
import org.bisag.JKRevenue.services.JmKhasraDetailService;
import org.bisag.JKRevenue.services.JmKhewatDetailService;
import org.bisag.JKRevenue.services.JmKhewatKhataService;
import org.bisag.JKRevenue.services.JmMutationDetailService;
import org.bisag.JKRevenue.services.JmSoilDetailService;
import org.bisag.JKRevenue.services.LandCategoryService;
import org.bisag.JKRevenue.services.LandStatusService;
import org.bisag.JKRevenue.services.NotificationService;
import org.bisag.JKRevenue.services.TehsilMasterService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.services.VillageMasterService;
import org.bisag.JKRevenue.utils.Console;
import org.bisag.JKRevenue.utils.Json;
import org.bisag.JKRevenue.utils.TransliterationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

	@Value("${spring.profiles.active}")
	private String activeProfile;

	@Value("${logging.file.name}")
	private String logFilePath;

	@Autowired
	Console console;

	@Autowired
	DistrictMasterService districtMasterService;

	@Autowired
	TehsilMasterService tehsilMasterService;

	@Autowired
	UserService userService;

	@Autowired
	JmKhasraDetailService jmKhasraDetailService;

	@Autowired
	JmMutationDetailService jmMutationDetailService;

	@Autowired
	VillageMasterService villageMasterService;

	@Autowired
	JmKhewatDetailService jmKhewatDetailService;

	@Autowired
	JmKhewatKhataService jmKhewatKhataService;

	@Autowired
	JkSoilTypService jkSoilTypService;

	@Autowired
	JkMutationService JkMutationService;

	@Autowired
	JmSoilDetailService jmSoilDetailService;

	@Autowired
	TransliterationUtil transliterationUtil;

	@Autowired
	private NotificationService notificationService;

	@Autowired
	ActionHistoryService actionHistoryService;

	@Autowired
	BacklogMutationService backlogMutationService;

	@Autowired
	JamabandiErrorMasterService jamabandiErrorMasterService;

	@Autowired
	JamabandiSubErrorService jamabandiSubErrorService;

	@Autowired
	ExportService exportService;

	@Autowired
	JKQaomService jkQaomService;

	@Autowired
	JkVillageService jkVillageService;

	@Autowired
	JamabandiCertificationService jamabandiCertificationService;

	@Autowired
	LandCategoryService landCategoryService;

	@Autowired
	LandStatusService landStatusService;

	@PostMapping("/get-all-users")
	@Auditable(action = AuditAction.READ, entityType = "User")
	public ResponseEntity<String> getAllUsers(@RequestBody String req) throws Exception {
		try {
			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = userService.getRegisteredUsers(json);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error getting users"));
		}
	}

	@PostMapping("/get-districts")
	public ResponseEntity<String> getStates() throws Exception {
		// console.log("hello");
		try {
			List<DistrictMasters> districts = districtMasterService.getDsirticts();
			return ResponseEntity.ok(Json.serialize(districts));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/get-tehsil-by-district")
	public ResponseEntity<String> getTehsil(@RequestBody String d) throws Exception {
		try {

			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			List<TehsilMaster> states = tehsilMasterService.getTehsilByDistrict(jsonData.get("district").asLong());
			return ResponseEntity.ok(Json.serialize(states));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/get-village-by-tehsil")
	public ResponseEntity<String> getVillage(@RequestBody String d, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			Set<Role> roles = user.getRoles();
			boolean isNaibORGirdawar = roles.stream()
					.map(Role::getName)
					.anyMatch(r -> r == ERole.ROLE_NAIB_TEHSILDAR || r == ERole.ROLE_GIRDAWAR);
			if (isNaibORGirdawar) {
				List<VillageOption> villages = villageMasterService.getAssignedVillages(
						user.getDistrictId(),
						user.getTehsilId(),
						user.getId());
				return ResponseEntity.ok(Json.serialize(villages));
			}

			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			List<VillageMaster> villages = villageMasterService.getVillageBytehsil(jsonData.get("tehsil").asLong());
			// System.out.println("villages "+villages.size());
			return ResponseEntity.ok(Json.serialize(villages));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/get-village-by-tehsil-multi")
	public ResponseEntity<String> getVillageByTehsilMulti(@RequestBody String d) throws Exception {
		try {

			VillageMultiSelectRequest request = Json.deserialize(VillageMultiSelectRequest.class, d);
			List<VillageOption> villages = villageMasterService.getVillageByTehsilMultiSelect(
					request.getDistrict(),
					request.getTehsil(),
					request.isEdit(),
					request.isEdit() ? request.getUserId() : null);
			// System.out.println("villages "+villages.size());
			return ResponseEntity.ok(Json.serialize(villages));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting villages"));
		}
	}

	@PostMapping("/get-isVillage-freezed")
	public ResponseEntity<String> getIsVillageFreezed(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			boolean data = jmKhasraDetailService.getIsVillageFreezed(jsonData.get("villageId").asLong());
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-loggedin-user")
	public ResponseEntity<String> getLoggedInUser(Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			return ResponseEntity.ok(Json.serialize(user));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/get-jamabandi")
	public ResponseEntity<String> getJamabandi(@RequestBody String req, Principal p, HttpServletResponse httpResponse)
			throws Exception {
		try {
			// System.out.println("Request for Jamabandi: " + req);
			User user = userService.getCurrentUser(p.getName());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmKhasraDetailService.getJamabandi(json, user, httpResponse);
			if (httpResponse.isCommitted()) {
				return null;
			}
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/get-audit-logs")
	public ResponseEntity<String> getAuditLogs(@RequestBody String req, Principal p,
			HttpServletResponse response) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmKhasraDetailService.getAuditLogs(json, user, response);

			if (response.isCommitted()) {
				return null;
			}

			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting change logs"));
		}
	}

	// @PostMapping("/get-jklr-transliteration")
	// public JSONArray transliteration(@RequestBody Map<String, Object> req) {

	// System.out.println("translateMapObj: " + req);
	// return (JSONArray) req;
	// }

	@PostMapping("/get-jamabandi-count")
	public ResponseEntity<String> getJamabandiCount(@RequestBody String d, Principal p) throws Exception {
		try {

			User user = userService.getCurrentUser(p.getName());

			JsonNode json = Json.deserialize(JsonNode.class, d);

			// System.out.println("json "+json);

			Map<String, Object> res = jmKhasraDetailService.getJamabandiCount(user, json);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/get-mutation-count")
	public ResponseEntity<String> getMutationCount(@RequestBody String d, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			JsonNode json = Json.deserialize(JsonNode.class, d);
			// System.out.println("user "+json);

			Map<String, Object> res = backlogMutationService.getMutationCount(user, json);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/update-jamabandi")
	@RateLimited(key = "forms", perUser = true, perIp = true)
	@Auditable(action = AuditAction.UPDATE, entityType = "Jamabandi")
	public ResponseEntity<String> updateJamabandi(@RequestBody String req, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("user "+json);
			Map<String, String> res = jmKhasraDetailService.updateOrRollbackJamabandi(json, user);
			// Map<String, Object> res = null;

			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/update-jamabandi-status")
	// @RateLimited(key = "forms", perUser = true, perIp = true)
	@Auditable(action = AuditAction.UPDATE, entityType = "Jamabandi")
	public ResponseEntity<String> updateJamabandiStatus(@RequestBody String req, Principal principal) throws Exception {
		try {
			User user = userService.getCurrentUser(principal.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			jmKhasraDetailService.updateJamabandiStatus(json, user);

			Map<String, String> res = new HashMap<>();
			res.put("statusCode", "1");
			res.put("message", "Jamabandi status updated successfully");
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Failed to update jamabandi status"));
		}
	}

	@PostMapping("/assign-land-type")
	public ResponseEntity<String> assignLandType(@RequestBody String req, Principal principal) throws Exception {
		try {
			User user = userService.getCurrentUser(principal.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			jmKhasraDetailService.assignLandType(json, user);

			Map<String, String> res = new HashMap<>();
			res.put("statusCode", "1");
			res.put("message", "Land type assigned successfully");
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Failed to assign land type"));
		}
	}

	// @PostMapping("/get-history-by-khasra")
	// public ResponseEntity<String> getHistoryByKhasra(@RequestBody String req)
	// throws Exception {
	// try {
	// JsonNode json = Json.deserialize(JsonNode.class, req);
	// Map<String, Object> res = jmKhasraDetailService.getHistoryByKhasra(json);
	// return ResponseEntity.ok(Json.serialize(res));
	// } catch (Exception ex) {

	// return ResponseEntity.badRequest().body(Json.serialize("Error getting
	// data"));
	// }
	// }

	@PostMapping("/get-history-by-khasra")
	public ResponseEntity<String> getHistoryByKhasra(@RequestBody String req, HttpServletResponse response)
			throws Exception {
		try {
			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmKhasraDetailService.getHistoryByKhasra(json, response);
			if (response.isCommitted()) {
				return null;
			}
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting history"));
		}
	}

	@PostMapping("/get-jamabandi-by-khasra")
	public ResponseEntity<String> getJamabandiByKhasra(@RequestBody String req) throws Exception {
		try {

			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("filtersrd "+json);
			Map<String, Object> res = jmKhasraDetailService.getJamabandiByKhasra(json);
			// System.out.println("filtersrd "+res.get("recordsTotal"));
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/get-soil-type")
	public ResponseEntity<String> getSoilType() throws Exception {
		// console.log("hello");
		try {
			List<JkSoilTyp> soilType = jkSoilTypService.getAllSoilType();
			return ResponseEntity.ok(Json.serialize(soilType));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/get-mutation-type")
	public ResponseEntity<String> getMutationType() throws Exception {
		// console.log("hello");
		try {
			List<Map<String, Object>> mutType = JkMutationService.getAllMutationType();
			return ResponseEntity.ok(Json.serialize(mutType));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/backlog-mutation-entry")
	@RateLimited(key = "forms", perUser = true, perIp = true)
	public ResponseEntity<String> backlogMutationEntry(@RequestBody String req, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("JSON: " + json);

			// Step 1: Insert new record in Backlog Mutation
			var backlogMutationInsertion = backlogMutationService.insertBacklogMutation(json, user);
			if (!"1".equals(backlogMutationInsertion.get("statusCode"))) {
				return ResponseEntity.badRequest()
						.body(Json.serialize("Something went wrong while inserting backlog mutation!"));
			}

			return ResponseEntity.ok(Json.serialize(backlogMutationInsertion));
		} catch (

		Exception ex) {
			return ResponseEntity.badRequest().body(ex.getMessage());
		}
	}

	@PostMapping("/edit-backlog-mutation")
	@RateLimited(key = "forms", perUser = true, perIp = true)
	public ResponseEntity<String> editBacklogMutation(@RequestBody String req, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("JSON: " + json);

			// Step 1: Insert new record in Backlog Mutation
			var backlogMutationUpdation = backlogMutationService.editMutation(json, user);
			if (!"1".equals(backlogMutationUpdation.get("statusCode"))) {
				return ResponseEntity.badRequest()
						.body(Json.serialize("Something went wrong while updating backlog mutation!"));
			}

			if ("MUTATION_APPROVED".equals(json.path("mutation").path("status").asText())) {
				// System.out.println("mut"+json.path("mutation").path("mutation_id").asLong());
				insertJamabandi(json.path("mutation").path("mutation_id").asLong(), p);
				backlogMutationService.processAndSaveJamabandiHistory(json, user);

			}

			return ResponseEntity.ok(Json.serialize(backlogMutationUpdation));
		} catch (

		Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	// @PostMapping("/insert-jamabandi")
	// @RateLimited(key = "forms", perUser = true, perIp = true)
	public ResponseEntity<String> insertJamabandi(Long mutationId, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			// JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("JSON: " + mutationId)

			// Step 1: Create new khewat khata record
			BacklogMutation mutData = backlogMutationService.getMutationById(mutationId);

			if (mutData.getMutationNature().equals("TRANSACTIONAL")) {

				var khataRes = jmKhewatKhataService.insertKhewatKhataRecord(mutData, user);
				if (!"1".equals(khataRes.get("statusCode"))) {
					return ResponseEntity.badRequest()
							.body(Json.serialize("Something went wrong while creating new khewat khata!"));
				}
				String khKhataId = khataRes.get("newKhKhataId");

				// Step 2: Create new khasra record
				var khasraRes = jmKhasraDetailService.insertKhasraRecord(mutData, user, khKhataId);
				if (!"1".equals(khasraRes.get("statusCode"))) {
					return ResponseEntity.badRequest()
							.body(Json.serialize("Something went wrong while creating new khasra!"));
				}

				String khasraId = khasraRes.get("newKhasraId");
				// Step 3: Create new soil record
				var soilRes = jmSoilDetailService.insertSoilRecord(mutData, user, khasraId);
				if (!"1".equals(soilRes.get("statusCode"))) {
					return ResponseEntity.badRequest()
							.body(Json.serialize("Something went wrong while creating new soil!"));
				}

				// Step 4: Create new mutation detail record
				// var mutationDtlRes = jmMutationDetailService.insertMutationDtlRecord(mutData,
				// user, khasraId);
				var mutationDtlRes = jmMutationDetailService.insertMutationDtlRecord(mutData.getMutationNumber(),
						mutData.getMutationTypeId(), khasraId);
				if (!"1".equals(mutationDtlRes.get("statusCode"))) {
					return ResponseEntity.badRequest()
							.body(Json.serialize("Something went wrong while creating new mutation detail!"));
				}
				// String mutDtlId = mutationDtlRes.get("mutDtlId");
				// Step 5: update owner_str

				if (!mutData.getUpdateString().equals("Kast_str")) {
					// System.out.println("khewat "+mutData.getId()+" khKhataId "+khKhataId+"
					// khasraId "+khasraId);
					var khewatRes = jmKhewatDetailService.updateOwnerInKhewat(mutData, user);
					// System.out.println("khewatRes "+khewatRes);
					if (!"1".equals(khewatRes.get("statusCode"))) {
						return ResponseEntity.badRequest()
								.body(Json.serialize("Something went wrong while creating new mutation detail!"));
					}
				}
				// System.out.println("mutation "+mutData.getId()+" khKhataId "+khKhataId+"
				// khasraId "+khasraId);
				// Step 6: update khasra and khata id in backlog mutation
				var backlogMutationRes = backlogMutationService.updateBacklogMutation(mutData, khKhataId, khasraId);
				if (!"1".equals(backlogMutationRes.get("statusCode"))) {
					return ResponseEntity.badRequest()
							.body(Json.serialize("Something went wrong while creating new mutation detail!"));
				}

			} else {

				// save when mutation nature is INHERITANCE
				String updatingString = mutData.getUpdateString();
				// boolean isCultivator = updatingString.equals("Owner_str") ? false : true;
				// if (isCultivator) {
				// if (updatingString.equals("Kast_str") || updatingString.equals("Both")) {
				if (!updatingString.equals("Owner_str")) {

					var khataRes = jmKhewatKhataService.updateKhata(mutData, user);
					if (!"1".equals(khataRes.get("statusCode"))) {
						return ResponseEntity.badRequest()
								.body(Json.serialize("Something went wrong while creating new khewat khata!"));
					}
				}

				// if (updatingString.equals("Owner_str") || updatingString.equals("Both")) {
				if (!updatingString.equals("Kast_str")) {

					var khewatRes = jmKhewatDetailService.updateKhewat(mutData, user);
					if (!"1".equals(khewatRes.get("statusCode"))) {
						return ResponseEntity.badRequest()
								.body(Json.serialize("Something went wrong while creating new khewat khata!"));
					}
				}

				String khewatId = mutData.getOldKhewatId();
				String khataId = mutData.getOldKhataId();

				if (khataId == null || khataId.equals("") || khataId.equals("NA")) {
					khataId = "";
				}
				// System.out.println("khewatId "+khewatId+" khataId "+khataId);
				// // Update mutation
				List<Map<String, Object>> khasraData = jmKhasraDetailService.getDataByKhewatId(khewatId, khataId);
				for (Map<String, Object> kh : khasraData) {
					// System.out.println("kh "+kh);
					var mutRes = jmMutationDetailService.getMutationByKhasra(mutData, user,
							kh.get("khasra_id").toString());
					if (!"1".equals(mutRes.get("statusCode"))) {
						return ResponseEntity.badRequest()
								.body(Json.serialize("Something went wrong while creating new khewat khata!"));
					}
				}

				// }
			}
			return ResponseEntity.ok(Json.serialize(mutData));
		} catch (

		Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	// @PostMapping("/inheritance-mutation-entry")
	// @RateLimited(key = "forms", perUser = true, perIp = true)
	// public ResponseEntity<String> inheritanceMutationEntry(@RequestBody String
	// req, Principal p) throws Exception {
	// try {
	// User user = userService.getCurrentUser(p.getName());
	// JsonNode json = Json.deserialize(JsonNode.class, req);

	// String updatingString=
	// json.path("mutation").path("updation_string").asText();
	// boolean isCultivator=updatingString.equals("Owner_str") ? false :true;
	// if(isCultivator){
	// var khataRes = jmKhewatKhataService.updateKhata(json, user);
	// if (!"1".equals(khataRes.get("statusCode"))) {
	// return ResponseEntity.badRequest()
	// .body(Json.serialize("Something went wrong while creating new khewat
	// khata!"));
	// }
	// } else {
	// var khewatRes = jmKhewatDetailService.updateKhewat(json, user);
	// if (!"1".equals(khewatRes.get("statusCode"))) {
	// return ResponseEntity.badRequest()
	// .body(Json.serialize("Something went wrong while creating new khewat
	// khata!"));
	// }
	// }

	// String khewatId=json.path("mutation").path("khewat_id").asText();
	// String khataId=json.path("mutation").path("khata_id").asText();
	// //System.out.println("khataId "+khataId);
	// List<Map<String, Object>> khasraData=
	// jmKhasraDetailService.getDataByKhewatId(khewatId,khataId);
	// for(Map<String, Object> kh:khasraData){
	// var mutRes=
	// jmMutationDetailService.getMutationByKhasra(json,user,kh.get("khasra_id").toString());
	// if (!"1".equals(mutRes.get("statusCode"))) {
	// return ResponseEntity.badRequest()
	// .body(Json.serialize("Something went wrong while creating new khewat
	// khata!"));
	// }
	// }

	// var backlogMutationInsertion =
	// jmMutationDetailService.insertInheritanceMutation(json, user);
	// if (!"1".equals(backlogMutationInsertion.get("statusCode"))) {
	// return ResponseEntity.badRequest()
	// .body(Json.serialize("Something went wrong while inserting backlog
	// mutation!"));
	// }
	// return ResponseEntity.ok(Json.serialize(backlogMutationInsertion));
	// } catch (Exception ex) {
	// return ResponseEntity.badRequest().body(Json.serialize("Internal Server
	// Error"));
	// }
	// }

	@PostMapping("/get-backlog-mutation")
	public ResponseEntity<String> getBacklogMutation(@RequestBody String req, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			// System.out.println("user "+user.getRoles());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = backlogMutationService.getBacklogMutation(json, user);
			// System.out.println("dsfddfdfd " +
			// json.get("filter").get("village").asLong());
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/get-khewat-by-village")
	public ResponseEntity<String> getKhewat(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			List<Map<String, Object>> khewat = jmKhewatDetailService
					.getKhewatByVillage(jsonData.get("villageId").asLong());
			return ResponseEntity.ok(Json.serialize(khewat));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khata-by-khewat")
	public ResponseEntity<String> getKhata(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			List<Map<String, Object>> khata = jmKhewatKhataService
					.getKhataByKhewatByVillage(jsonData.get("villageId").asLong(), jsonData.get("khewatId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khatas-by-multiple-khewat")
	public ResponseEntity<String> getkhatasOfMultipleKhewats(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			List<Map<String, Object>> khata = jmKhewatKhataService
					.getkhatasOfMultipleKhewats(jsonData.get("villageId").asLong(), jsonData.get("khewatId"));
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khasra-by-khata")
	public ResponseEntity<String> getKhasra(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			 //System.out.println("JSON: " + jsonData);
			List<Map<String, Object>> khata = jmKhasraDetailService
					.getKhasraByKhataByVillage(jsonData.get("villageId").asLong(), jsonData.get("khataId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/trasliterate-text")
	public ResponseEntity<String> trasliterateText(@RequestBody String req, Principal p, HttpServletResponse response)
			throws Exception {
		try {
			// System.out.println("user ");

			User user = userService.getCurrentUser(p.getName());
			// System.out.println("user "+user.getRoles());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmKhasraDetailService.getJamabandi(json, user, response);
			// transliteration(res);
			// Map<String, Object> res =transliterationUtil.transliterationText("غلام حسن 0
			// کنال 8 مرلہ 169 مربع فٹ , غلام رسول 0 کنال 8 مرلہ 169 مربع فٹ پسران نبہ ,
			// محمد امین 0 کنال 2 مرلہ 238 مربع فٹ , گلزار حسین 0 کنال 2 مرلہ 238 مربع فٹ
			// پسران حبیب قوم کھانڈ ے ساکناندھہ", "ur_in", true);
			// transliteration(res);
			// System.out.println("dsfddfdfd " +res);
			// json.get("filter").get("village").asLong());
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping(value = "/createNotification", consumes = { "multipart/form-data" })
	@RateLimited(key = "forms", perUser = true, perIp = true)
	public ResponseEntity<String> createNotification(
			@RequestPart("req") String req,
			@RequestPart(value = "file", required = false) MultipartFile file,
			Principal p) throws Exception {
		try {
			// Get creatorId from Principal
			Long creatorId = Optional.ofNullable(userService.getCurrentUser(p.getName()))
					.map(User::getId)
					.orElse(0L);

			UUID uuid = Optional.ofNullable(userService.getCurrentUser(p.getName()))
					.map(User::getUuid)
					.orElse(null);

			JsonNode json = Json.deserialize(JsonNode.class, req);

			// System.out.println("JSON " + json);
			// System.out.println("FILE " + file);

			Map<String, Object> result = notificationService.createNotifications(json, file, creatorId, uuid);
			return ResponseEntity.ok(Json.serialize(result));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-action-history-by-khasra")
	public ResponseEntity<String> actionHistoryByKhasra(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			Object[] khata = actionHistoryService
					.fetchActionHistoryByKhasra(jsonData.get("khasraId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khewat-data-by-khewat-id")
	public ResponseEntity<String> getKhewatdata(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("khewatId"));
			JsonNode khewatNode = jsonData.get("khewatId");

			List<Map<String, Object>> data = jmKhewatDetailService
					.getKhewatdataByKhewatId(jsonData.get("villageId").asLong(), khewatNode);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khewat-khata-data-by-khewat-id")
	public ResponseEntity<String> getKhewatKhatadata(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("khewatId").asText());
			List<Map<String, Object>> khata = jmKhewatKhataService.getKhewatKhatadataByKhewatId(
					jsonData.get("villageId").asLong(), jsonData.get("khewatId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khata-by-khata-id")
	public ResponseEntity<String> getKhataByKhataId(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("khataId").asText());
			List<Map<String, Object>> khata = jmKhewatKhataService.getKhataByKhataId(jsonData.get("villageId").asLong(),
					jsonData.get("khataId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-max-khata-of-village")
	public ResponseEntity<String> getMaxKhata(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			Long khata = jmKhewatKhataService.getMaxKhata(jsonData.asLong());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-max-khasra-of-village")
	public ResponseEntity<String> getMaxKhasra(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("villageId").asText());
			Long khata = jmKhasraDetailService.getMaxKhasra(jsonData.asLong());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-soil-by-khasra-id")
	public ResponseEntity<String> getSoilKhasraId(@RequestBody String d) throws Exception {
		try {

			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("khasra: " + jsonData.get("khasraId").asText());
			List<Map<String, Object>> khata = jkSoilTypService.getSoilKhasraId(jsonData.get("khasraId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-khasra-by-khasra-id")
	public ResponseEntity<String> getKhasraKhasraId(@RequestBody String d) throws Exception {
		try {

			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("khasra: " + jsonData.get("khasraId").asText());
			JmKhasraDetail khata = jmKhasraDetailService.getKhasraKhasraId(jsonData.get("khasraId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping(value = "/download-logs", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
	public ResponseEntity<Resource> downloadFile()
			throws Exception {
		String logPath = "dev".equals(activeProfile) ? logFilePath
				: "/opt/tomcat/logs/catalina.out";

		Path path = Paths.get(logPath);

		if (!Files.exists(path)) {
			throw new FileNotFoundException("File not found");
		}

		Resource resource = new FileSystemResource(path.toFile());

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"catalina.out\"")
				.contentLength(resource.contentLength())
				.contentType(MediaType.APPLICATION_OCTET_STREAM)
				.body(resource);
	}

	@PostMapping("/get-backlog-mutation-by-mutation-id")
	public ResponseEntity<String> getBacklogMutationById(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("khasra: " + jsonData.get("khasraId").asText());
			System.out.println("mutationId: " + jsonData.get("mutationId").asLong());
			Map<String, Object> data = backlogMutationService
					.getBacklogMutationById(jsonData.get("mutationId").asLong());
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/delete-backlog-mutation-by-mutation-id")
	public ResponseEntity<String> deleteBacklogMutationById(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			Map<String, Object> data = backlogMutationService
					.deleteBacklogMutationById(jsonData.get("mutationId").asLong());
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-jamabandi-by-status")
	public ResponseEntity<String> getJamabandiByStatus(@RequestBody String req, Principal p,
			HttpServletResponse httpResponse) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmKhasraDetailService.getJamabandiByStatus(json, user, httpResponse);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			System.out.println("Exception " + ex);
			// ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	// @PostMapping("/export-jamabandi-by-status")
	// public ResponseEntity<byte[]> exportJamabandi(@RequestBody String req,
	// Principal p ) {
	// try {
	// User user = userService.getCurrentUser(p.getName());
	// JsonNode json = Json.deserialize(JsonNode.class, req);

	// ExportType exportType =
	// ExportType.valueOf(json.get("exportType").asText().toUpperCase());

	// byte[] fileBytes;

	// switch (exportType) {
	// case EXCEL:
	// fileBytes = jmKhasraDetailService.exportJamabandiExcel(json, user);
	// break;

	// case PDF:
	// fileBytes = jmKhasraDetailService.exportJamabandiPdf(json, user);
	// break;

	// default:
	// return ResponseEntity.badRequest().build();
	// }

	// HttpHeaders headers = new HttpHeaders();
	// headers.setContentDisposition(
	// ContentDisposition.attachment()
	// .filename("Jamabandi_" + exportType.name().toLowerCase() +
	// (exportType == ExportType.EXCEL ? ".xlsx" : ".pdf"))
	// .build()
	// );

	// headers.setContentType(
	// exportType == ExportType.EXCEL
	// ? MediaType.APPLICATION_OCTET_STREAM
	// : MediaType.APPLICATION_PDF
	// );
	// return new ResponseEntity<>(fileBytes, headers, HttpStatus.OK);
	// } catch (IllegalArgumentException e) {
	// return ResponseEntity.badRequest().build();
	// } catch (Exception e) {
	// e.printStackTrace();
	// return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	// }
	// }

	@PostMapping("/get-master-error-type")
	public ResponseEntity<String> getMasterErrorType() throws Exception {
		try {
			List<JamabandiErrorMaster> data = jamabandiErrorMasterService.getMasterErrorType();
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-sub-error-by-master-error")
	public ResponseEntity<String> getSubErrorByMasterError(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("masterErrorId").asText());
			List<Map<String, Object>> data = jamabandiSubErrorService
					.getSubErrorByMasterError(Long.parseLong(jsonData.path("masterErrorId").asText()));
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/update-profile")
	@RateLimited(key = "forms", perUser = true, perIp = true)
	public ResponseEntity<?> updateUserProfile(@RequestBody String request, HttpServletRequest httpRequest)
			throws Exception {

		UpdateProfileRequest updateProfileRequest = Json.deserialize(UpdateProfileRequest.class, request);

		if (updateProfileRequest.getPassword() != null &&
				!updateProfileRequest.getPassword().equals(updateProfileRequest.getConfirmpassword())) {
			return ResponseEntity.badRequest()
					.body(new MessageResponse("Passwords do not match"));
		}

		userService.updateUserProfile(updateProfileRequest, httpRequest);

		return ResponseEntity.ok(
				new MessageResponse("User profile updated successfully!"));
	}

	// @PostMapping("/export")
	// public void export(@RequestBody String req,HttpServletResponse response)
	// throws Exception {
	// JsonNode json = Json.deserialize(JsonNode.class, req);
	// ObjectMapper objectMapper = new ObjectMapper();

	// ExportRequest exportRequest =objectMapper.treeToValue(json,
	// ExportRequest.class);

	// //System.out.println("exportttttt "+exportRequest);
	// if ("EXCEL".equals(exportRequest.getFormat())) {
	// response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
	// response.setHeader("Content-Disposition","attachment; filename=" +
	// exportRequest.getReportKey() + ".xlsx");
	// exportService.exportExcel(exportRequest, response.getOutputStream());
	// } else {
	// response.setContentType("application/pdf");
	// response.setHeader( "Content-Disposition","attachment; filename=" +
	// exportRequest.getReportKey() + ".pdf" );
	// exportService.exportPdf(exportRequest, response.getOutputStream());
	// }
	// }

	@PostMapping("/get-caste")
	public ResponseEntity<String> getCaste() throws Exception {
		// console.log("hello");
		try {
			List<Map<String, Object>> data = jkQaomService.getAllQaoms();
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/qaom/bulk")
	public ResponseEntity<?> createQaomBulk(@RequestBody List<Map<String, String>> reqList, Principal p)
			throws Exception {
		try {
			List<JKQaom> savedList = jkQaomService.createBulkQaom(reqList);
			return ResponseEntity.ok(savedList);

		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error saving Qaom"));
		}
	}

	@GetMapping("/qaom")
	public ResponseEntity<?> getQaomPaged(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(required = false) String search) throws Exception {
		try {
			Map<String, Object> res = jkQaomService.getPagedQaoms(page, size, search);
			return ResponseEntity.ok(res);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error fetching Qaom list"));
		}
	}

	@PostMapping("/get-approved-mutation-by-khewat-id")
	public ResponseEntity<String> getApprovedMutationByKhewatId(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			String khewatId = jsonData.get("khewatId").asText();
			boolean data = backlogMutationService.getApprovedMutationByKhewatId(khewatId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/lock-entity")
	public ResponseEntity<String> lockVillage(@RequestBody String d,Principal p) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// Long villageId = jsonData.get("villageId").asLong();
			// System.out.println("JSON: " + villageId);

			Map<String, Object> data = jkVillageService.lockEntity(jsonData,p);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-locked-villages")
	public ResponseEntity<String> getLockedVillages(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("khewatId").asText());
			// Long tehsilId = jsonData.get("tehsilId").asLong();

			Map<String,Object> data = jkVillageService.getLockedVillages(jsonData);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/lock-action")
	public ResponseEntity<String> villageLockByTehsildar(@RequestBody String d, Principal p) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// Long villageId = jsonData.get("villageId").asLong();
			// System.out.println("JSON: " + villageId);

			Map<String, Object> data = jamabandiCertificationService.locking(jsonData, p);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/is-village-locked")
	public ResponseEntity<String> isVillageLocked(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			Long villageId = jsonData.get("villageId").asLong();

			VillageMaster data = jkVillageService.isVillageLocked(villageId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-approved-mutation-by-village-id")
	public ResponseEntity<String> isAllMutationApprovedInVillage(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("villageId").asText());
			Long villageId = jsonData.get("villageId").asLong();

			boolean data = backlogMutationService.isAllMutationApprovedInVillage(villageId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/is-all-village-locked-in-tehsil")
	public ResponseEntity<String> isAllVillageLockedinTehsil(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			Long tehsilId = jsonData.get("tehsilId").asLong();

			boolean data = jkVillageService.isAllVillageLockedinTehsil(tehsilId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-tehsil-by-tehsil-id")
	public ResponseEntity<String> getTehsilBYTehsilId(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("villageId").asText());
			Long tehsilId = jsonData.get("tehsilId").asLong();

			TehsilMaster data = tehsilMasterService.getTehsilBYTehsilId(tehsilId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}
	

	@PostMapping("/get-All-tehsils-by-district-id")
	public ResponseEntity<String> getAllTehsilByDistrictId(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("villageId").asText());
		//	Long districtId = jsonData.get("districtId").asLong();

			Map<String, Object> data = tehsilMasterService.getAllTehsilByDistrictId(jsonData);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

		@PostMapping("/is-all-tehsils-locked-in-district")
	public ResponseEntity<String> isAllTehsilsLockedInDistrict(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData);
			Long districtId = jsonData.get("districtId").asLong();

			boolean data = tehsilMasterService.isAllTehsilsLockedInDistrict(districtId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-district-by-district-id")
	public ResponseEntity<String> getDistrictByDistrictId(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			// System.out.println("JSON: " + jsonData.get("districtId").asText());
			Long districtId = jsonData.get("districtId").asLong();

			DistrictMasters data = districtMasterService.getDistrictByDistrictId(districtId);
			return ResponseEntity.ok(Json.serialize(data));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-district-list")
	public ResponseEntity<String> getDsitrictList(@RequestBody String d) throws Exception {
		// console.log("hello");
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			Map<String,Object> districts = districtMasterService.getDsitrictList(jsonData);
			return ResponseEntity.ok(Json.serialize(districts));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}
	

	@PostMapping("/get-kast-by-khata")
	public ResponseEntity<String> getKastByKhata(@RequestBody String d) throws Exception {
		try {
			JsonNode json = Json.deserialize(JsonNode.class, d);

			Long villageId = json.get("villageId").asLong();
			String khewatId = json.get("khewatId").asText();
			String khataId = json.get("khataId").asText();

			List<Map<String, Object>> data =
				jmKhewatKhataService.getKastStrByKhata(villageId, khewatId, khataId);

			return ResponseEntity.ok(Json.serialize(data));

		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error fetching kast_str"));
		}
	}

	@GetMapping("/get-all-land-categories")
	public ResponseEntity<String> getAllLandCategories() {
		try {
			List<LandType> data = landCategoryService.getAllLandCategories();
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

	@GetMapping("/get-all-land-status")
	public ResponseEntity<String> getAllLandStatus() {
		try {
			List<LandSubType> data = landStatusService.getAllLandStatus();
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
