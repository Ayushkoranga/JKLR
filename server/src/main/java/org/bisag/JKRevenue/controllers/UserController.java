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
import org.bisag.JKRevenue.models.Application;
import org.bisag.JKRevenue.models.EducationDetail;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.repository.ApplicationRepository;
import org.bisag.JKRevenue.repository.EducationDetailRepository;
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

	@Autowired
	ApplicationRepository applicationRepository;

	@Autowired
	EducationDetailRepository educationDetailRepository;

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

	@GetMapping("/get-states")
	public ResponseEntity<String> getStates() throws Exception {
		try {
			List<String> states = userService.getStates();
			return ResponseEntity.ok(Json.serialize(states));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error getting states"));
		}
	}

	@PostMapping("/get-districts")
	public ResponseEntity<String> getDistricts(@RequestBody String request) throws Exception {
		try {
			JsonNode json = Json.deserialize(JsonNode.class, request);
			List<String> districts = userService.getDistricts(json.get("state").asText());
			return ResponseEntity.ok(Json.serialize(districts));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Error getting districts"));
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

	@PostMapping("/apply-form")
	public ResponseEntity<String> submitApplication(
			@RequestParam String data,
			@RequestParam MultipartFile photo,
			@RequestParam MultipartFile signature,
			@RequestParam MultipartFile marksheet,
			@RequestParam(value = "experienceDoc", required = false) MultipartFile experienceDoc,
			@RequestParam(value = "departmentNoc", required = false) MultipartFile departmentNoc,
			@RequestParam(value = "strengthOrder", required = false) MultipartFile strengthOrder,
			@RequestParam Map<String, MultipartFile> filesMap, Principal principal) throws Exception {

		if (principal == null) {
			throw new Exception("User not logged in.");
		}

		// 1. Decrypt data
		ApplicationDto applicationDto = Json.deserialize(ApplicationDto.class, data); // your decrypt method here

		User user = userService.getCurrentUser(principal.getName());

		// 3. Save files and return file paths
		String photoPath = mediaPath + File.separator + user.getMobile() + File.separator
				+ utility.generateUniqueNumber()
				+ photo.getOriginalFilename().substring(photo.getOriginalFilename().lastIndexOf("."));

		fileService
				.uploadFile(mediaPath + File.separator + user.getMobile(),
						utility.generateUniqueNumber()
								+ photo.getOriginalFilename().substring(photo.getOriginalFilename().lastIndexOf(".")),
						photo);

		String signaturePath = mediaPath + File.separator + user.getMobile() + File.separator
				+ utility.generateUniqueNumber()
				+ signature.getOriginalFilename().substring(signature.getOriginalFilename().lastIndexOf("."));

		fileService
				.uploadFile(mediaPath + File.separator + user.getMobile(),
						utility.generateUniqueNumber()
								+ signature.getOriginalFilename()
										.substring(signature.getOriginalFilename().lastIndexOf(".")),
						signature);

		String marksheetPath = mediaPath + File.separator + user.getMobile() + File.separator
				+ utility.generateUniqueNumber()
				+ marksheet.getOriginalFilename().substring(marksheet.getOriginalFilename().lastIndexOf("."));

		fileService
				.uploadFile(mediaPath + File.separator + user.getMobile(),
						utility.generateUniqueNumber()
								+ marksheet.getOriginalFilename()
										.substring(marksheet.getOriginalFilename().lastIndexOf(".")),
						marksheet);

		String experienceDocPath = "";
		String departmentNocPath = "";
		String strengthOrderPath = "";

		if (experienceDoc != null) {

			experienceDocPath = mediaPath + File.separator + user.getMobile() + File.separator
					+ utility.generateUniqueNumber()
					+ experienceDoc.getOriginalFilename()
							.substring(experienceDoc.getOriginalFilename().lastIndexOf("."));
		}

		if (departmentNoc != null) {

			departmentNocPath = mediaPath + File.separator + user.getMobile() + File.separator
					+ utility.generateUniqueNumber()
					+ departmentNoc.getOriginalFilename()
							.substring(departmentNoc.getOriginalFilename().lastIndexOf("."));
		}

		if (strengthOrder != null) {

			strengthOrderPath = mediaPath + File.separator + user.getMobile() + File.separator
					+ utility.generateUniqueNumber()
					+ strengthOrder.getOriginalFilename()
							.substring(strengthOrder.getOriginalFilename().lastIndexOf("."));
		}

		boolean isExperienceDocSaved = experienceDoc != null ? fileService
				.uploadFile(mediaPath + File.separator + user.getMobile(),
						utility.generateUniqueNumber()
								+ experienceDoc.getOriginalFilename()
										.substring(experienceDoc.getOriginalFilename().lastIndexOf(".")),
						experienceDoc)
				: false;
		boolean isDepartmentNocSaved = departmentNoc != null ? fileService
				.uploadFile(mediaPath + File.separator + user.getMobile(),
						utility.generateUniqueNumber()
								+ departmentNoc.getOriginalFilename()
										.substring(departmentNoc.getOriginalFilename().lastIndexOf(".")),
						departmentNoc)
				: false;
		boolean isStrengthOrderSaved = strengthOrder != null ? fileService
				.uploadFile(mediaPath + File.separator + user.getMobile(),
						utility.generateUniqueNumber()
								+ strengthOrder.getOriginalFilename()
										.substring(strengthOrder.getOriginalFilename().lastIndexOf(".")),
						strengthOrder)
				: false;

		// 4. Map to Entity
		Application application = Application.builder()
				.candidateType(applicationDto.getCandidateType())
				.name(applicationDto.getName())
				.email(applicationDto.getEmail())
				.mobile(applicationDto.getMobile())
				.dob(applicationDto.getDob())
				.parentName(applicationDto.getParentName())
				.photoPath(photoPath)
				.signaturePath(signaturePath)
				.marksheetPath(marksheetPath)
				.experience(applicationDto.getExperience())
				.experienceDocPath(isExperienceDocSaved ? experienceDocPath : null)
				.departmentNocPath(isDepartmentNocSaved ? departmentNocPath : null)
				.strengthOrderPath(isStrengthOrderSaved ? strengthOrderPath : null)
				.category(applicationDto.getCategory())
				.ews(applicationDto.getEws())
				.ph(applicationDto.getPh())
				.address(applicationDto.getAddress())
				.state(applicationDto.getState())
				.district(applicationDto.getDistrict())
				.city(applicationDto.getCity())
				.pincode(applicationDto.getPincode())
				.permanentAddress(applicationDto.getPermanentAddress())
				.permanentState(applicationDto.getPermanentState())
				.permanentDistrict(applicationDto.getPermanentDistrict())
				.permanentCity(applicationDto.getPermanentCity())
				.permanentPincode(applicationDto.getPermanentPincode())
				.altMobile(applicationDto.getAltMobile())
				.sameAsCurrent(applicationDto.getSameAsCurrent())
				.declaration(applicationDto.getDeclaration())
				.createdAt(LocalDateTime.now())
				.user(user)
				.build();

		// 5. Map and attach education details
		List<EducationDetail> details = new ArrayList<>();
		for (int i = 0; i < applicationDto.getEducation().size(); i++) {
			EducationDetailDto dto = applicationDto.getEducation().get(i);
			MultipartFile eduFile = filesMap.get("educationDocument_" + i);

			String eduDocPath = mediaPath + File.separator + user.getMobile() + File.separator
					+ utility.generateUniqueNumber()
					+ eduFile.getOriginalFilename().substring(eduFile.getOriginalFilename().lastIndexOf("."));

			fileService
					.uploadFile(mediaPath + File.separator + user.getMobile(),
							utility.generateUniqueNumber()
									+ eduFile.getOriginalFilename()
											.substring(eduFile.getOriginalFilename().lastIndexOf(".")),
							eduFile);

			EducationDetail detail = EducationDetail.builder()
					.level(dto.getLevel())
					.examination(dto.getExamination())
					.board(dto.getBoard())
					.yearOfPassing(dto.getYearOfPassing())
					.subjects(dto.getSubjects())
					.percentage(dto.getPercentage())
					.grade(dto.getGrade())
					.documentPath(eduDocPath)
					.application(application)
					.build();

			details.add(detail);
		}
		application.setEducation(details);

		// 6. Save
		applicationRepository.save(application);

		return ResponseEntity.ok("Application submitted successfully");
	}

	@PostMapping("/post-applied")
	public ResponseEntity<String> checkPostApplied(Principal principal) throws Exception {
		try {
			return ResponseEntity.ok().body(Json.serialize(userService.postApplied(principal.getName())));
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Json.serialize(e.getMessage()));
		}
	}
}
