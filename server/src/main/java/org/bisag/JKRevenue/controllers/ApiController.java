package org.bisag.JKRevenue.controllers;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.models.DistrictMasters;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.services.DistrictMasterService;
import org.bisag.JKRevenue.services.TehsilMasterService;
import org.bisag.JKRevenue.services.UserService;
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

			System.out.println("state " + states.size());
			return ResponseEntity.ok(Json.serialize(states));
		} catch (Exception ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	// @PostMapping("/get-jamabandi")
	// public ResponseEntity<String> getJamabandi(Principal p) throws Exception {
	// 	try {
	// 		User user = userService.getCurrentUser(p.getName());
	// 		System.out.println("dsfddfdfd  " + user);
	// 		return ResponseEntity.ok(Json.serialize(user));
	// 	} catch (Exception ex) {
	// 		ex.printStackTrace();
	// 		return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
	// 	}
	// }

}
