package org.bisag.JKRevenue.controllers;

import java.io.File;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.ApplicationDto;
import org.bisag.JKRevenue.DTO.EducationDetailDto;
import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.services.FileService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.Json;
import org.bisag.JKRevenue.utils.Utility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/user")
public class UserController {

	@Value("${mediaPath}")
	private String mediaPath;

	@Autowired
	Crypto crypto;

	@Autowired
	UserService userService;

	@Autowired
	FileService fileService;

	@Autowired
	Utility utility;


	@PostMapping("/upload-profile-image")
	public ResponseEntity<String> postMethodName(@RequestParam MultipartFile file, @RequestParam String data)
			throws Exception {
		try {
			String imagePath = userService.uploadProfileImage(file, data);
			return ResponseEntity.ok(Json.serialize(imagePath));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error uploading image"));
		}
	}

	@PostMapping("/change-password")
	public ResponseEntity<String> changePassword(@RequestBody String request) throws Exception {
		try {
			userService.changePassword(request);
			return ResponseEntity.ok(Json.serialize("Password changed successfully"));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error changing password"));
		}
	}



	@PostMapping("/get-cities")
	public ResponseEntity<String> getCities(@RequestBody String request) throws Exception {
		try {
			JsonNode json = Json.deserialize(JsonNode.class, request);
			List<String> cities = userService.getCities(json.get("state").asText(), json.get("district").asText());
			return ResponseEntity.ok(Json.serialize(cities));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error getting cities"));
		}
	}
}