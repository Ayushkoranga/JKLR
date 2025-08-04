package org.bisag.JKRevenue.controllers;

import java.util.List;

import org.bisag.JKRevenue.models.DistrictMaster;
import org.bisag.JKRevenue.models.TehsilMaster;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.services.DistrictMasterService;
import org.bisag.JKRevenue.services.TehsilMasterService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.Console;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

	@PostMapping("/get-districts")
	public ResponseEntity<String> getStates() throws Exception {
		try {
			List<DistrictMaster> states = districtMasterService.getDsirticts();
          //  console.log(states.size());
          System.out.println("state "+states.size());
			return ResponseEntity.ok(Json.serialize(states));
		} catch (Exception ex) {
            ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

    @PostMapping("/get-tehsil-by-district")
	public ResponseEntity<String> getTehsil(@RequestBody String d) throws Exception {
		try {

            System.out.println("ddd  "+d);
            JsonNode jsonData= Json.deserialize(JsonNode.class, d);
			List<TehsilMaster> states = tehsilMasterService.getTehsilByDistrict(jsonData.get("district").asLong());
          //  console.log(states.size());
          System.out.println("state "+states.size());
			return ResponseEntity.ok(Json.serialize(states));
		} catch (Exception ex) {
            ex.printStackTrace();
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	// @PostMapping("/get-districts")
	// public ResponseEntity<String> getDistricts(@RequestBody String request) throws Exception {
	// 	try {
	// 		JsonNode json = Json.deserialize(JsonNode.class, request);
	// 		List<String> districts = userService.getDistricts(json.get("state").asText());
	// 		return ResponseEntity.ok(Json.serialize(districts));
	// 	} catch (Exception ex) {
	// 		return ResponseEntity.badRequest().body(Json.serialize("Error getting districts"));
	// 	}
	// }

}
