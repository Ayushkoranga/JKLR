package org.bisag.JKRevenue.controllers;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.VillageMaster;
import org.bisag.JKRevenue.models.jamabandi.JkMutation;
import org.bisag.JKRevenue.models.jamabandi.JkSoilTyp;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.services.DistrictMasterService;
import org.bisag.JKRevenue.services.JkMutationService;
import org.bisag.JKRevenue.services.JkSoilTypService;
import org.bisag.JKRevenue.services.JmKhasraDetailService;
import org.bisag.JKRevenue.services.JmKhewatDetailService;
import org.bisag.JKRevenue.services.JmKhewatKhataService;
import org.bisag.JKRevenue.services.JmMutationDetailService;
import org.bisag.JKRevenue.services.TehsilMasterService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.services.VillageMasterService;
import org.bisag.JKRevenue.utils.Console;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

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

	@PostMapping("/get-all-users")
	public ResponseEntity<String> getAllUsers(@RequestBody String req) throws Exception {
		try {
			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = userService.getRegisteredUsers(json);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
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
	public ResponseEntity<String> getVillage(@RequestBody String d) throws Exception {
		try {

			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			List<VillageMaster> villages = villageMasterService.getVillageBytehsil(jsonData.get("tehsil").asLong());
			// System.out.println("villages "+villages.size());
			return ResponseEntity.ok(Json.serialize(villages));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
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
	public ResponseEntity<String> getJamabandi(@RequestBody String req, Principal p) throws Exception {
		try {
			// User user = userService.getCurrentUser(p.getName());
			// System.out.println("user "+user.getRoles());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmKhasraDetailService.getJamabandi(json);
			// System.out.println("dsfddfdfd " +
			// json.get("filter").get("village").asLong());
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	// @PostMapping("/get-jamabandi-as-khewat-object")
	// public ResponseEntity<String> getJamabandiAsKhewatObject(@RequestBody String
	// req,Principal p) throws Exception {
	// try {
	// //User user = userService.getCurrentUser(p.getName());
	// // System.out.println("user "+user.getRoles());

	// JsonNode json = Json.deserialize(JsonNode.class, req);
	// List<KhewatDto> res = jmKhewatDetailService.getPaginatedJamabandi(json);
	// // System.out.println("dsfddfdfd " +
	// json.get("filter").get("village").asLong());
	// return ResponseEntity.ok(Json.serialize(res));
	// } catch (Exception ex) {
	// ex.printStackTrace();
	// //System.out.println(ex);
	// return ResponseEntity.badRequest().body(Json.serialize("Error getting
	// data"));
	// }
	// }

	@PostMapping("/get-jamabandi-count")
	public ResponseEntity<String> getJamabandiCount(Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			// System.out.println("user "+user.getRoles());

			Map<String, Object> res = jmKhasraDetailService.getJamabandiCount(user);
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/update-jamabandi")
	public ResponseEntity<String> updateJamabandi(@RequestBody String req, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("user "+json);
			Map<String, String> res = jmKhasraDetailService.updateJamabandi(json, user);
			// Map<String, Object> res = null;

			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/get-history-by-khasra")
	public ResponseEntity<String> getHistoryByKhasra(@RequestBody String req) throws Exception {
		try {

			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("filtersrd "+json);
			Map<String, Object> res = jmKhasraDetailService.getHistoryByKhasra(json);
			// System.out.println("filtersrd "+res.get("recordsTotal"));
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
			return ResponseEntity.badRequest().body(Json.serialize("Error getting data"));
		}
	}

	@PostMapping("/get-jamabandi-by-khasra")
	public ResponseEntity<String> getJamabandiByKhasra(@RequestBody String req) throws Exception {
		try {

			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("filtersrd "+json);
			String khasraId = json.get("khasraId").asText();
			Map<String, Object> res = jmKhasraDetailService.getJamabandiByKhasra(khasraId);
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
	public ResponseEntity<String> backlogMutationEntry(@RequestBody String req, Principal p) throws Exception {
		try {
			User user = userService.getCurrentUser(p.getName());
			JsonNode json = Json.deserialize(JsonNode.class, req);
			// System.out.println("JSON: " + json);
			Map<String, String> res = jmMutationDetailService.insertBacklogMutation(json, user);
			if ("1".equals(res.get("statusCode"))) {
				System.out.println("Backlog Mutation Entry Success");
				// Also do insertion, based on backlogMutation data IN [jamabandi, khasra,
				// khewat, khata, etc...]

				// After successful insertion, then map the backlog mutation id's to the newly
				// created records [for khasra, khewat, khata, etc...] in the new table

				// LOGIC



			}
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

	@PostMapping("/get-backlog-mutation")
	public ResponseEntity<String> getBacklogMutation(@RequestBody String req, Principal p) throws Exception {
		try {
			// User user = userService.getCurrentUser(p.getName());
			// System.out.println("user "+user.getRoles());

			JsonNode json = Json.deserialize(JsonNode.class, req);
			Map<String, Object> res = jmMutationDetailService.getBacklogMutation(json);
			// System.out.println("dsfddfdfd " +
			// json.get("filter").get("village").asLong());
			return ResponseEntity.ok(Json.serialize(res));
		} catch (Exception ex) {
			// ex.printStackTrace();
			// System.out.println(ex);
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

	@PostMapping("/get-khasra-by-khata")
	public ResponseEntity<String> getKhasra(@RequestBody String d) throws Exception {
		try {
			JsonNode jsonData = Json.deserialize(JsonNode.class, d);
			System.out.println("JSON: " + jsonData);
			List<Map<String, Object>> khata = jmKhasraDetailService
					.getKhasraByKhataByVillage(jsonData.get("villageId").asLong(), jsonData.get("khataId").asText());
			return ResponseEntity.ok(Json.serialize(khata));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Internal Server Error"));
		}
	}

}
