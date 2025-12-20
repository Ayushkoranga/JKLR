package org.bisag.JKRevenue.controllers;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import org.bisag.JKRevenue.DTO.LineChartPoint;
import org.bisag.JKRevenue.common.InputStreamMultipartFile;
import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.models.Attachment;
import org.bisag.JKRevenue.models.RefreshToken;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.Visitors;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.models.enums.Attachment.AttachmentReferenceType;
import org.bisag.JKRevenue.payload.request.LoginRequest;
import org.bisag.JKRevenue.payload.request.ProfileUpdateRequest;
import org.bisag.JKRevenue.payload.request.SignupRequest;
import org.bisag.JKRevenue.payload.response.MessageResponse;
import org.bisag.JKRevenue.payload.response.UserInfoResponse;
import org.bisag.JKRevenue.repository.AttachmentRepository;
import org.bisag.JKRevenue.repository.RoleRepository;
import org.bisag.JKRevenue.repository.TokenBlacklistRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.repository.VisitorRepository;
import org.bisag.JKRevenue.security.jwt.JwtUtils;
import org.bisag.JKRevenue.security.ratelimit.RateLimited;
import org.bisag.JKRevenue.security.services.UserDetailsImpl;
import org.bisag.JKRevenue.services.JsonToExcelService;
import org.bisag.JKRevenue.services.RedisService;
import org.bisag.JKRevenue.services.RefreshTokenService;
import org.bisag.JKRevenue.services.UploadExcelService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.CaptchaUtil;
import org.bisag.JKRevenue.utils.FileUtil;
import org.bisag.JKRevenue.utils.Json;
import org.bisag.JKRevenue.utils.NullPropertyUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	@Value("${mediaPath}")
	String mediaPath;

	@Value("${spring.profiles.active}")
	String activeProfile;

	@Autowired
	private AttachmentRepository attachmentRepository;

	@Autowired
	private FileUtil fileUtil;

	@Autowired
	Crypto crypto;

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	UserRepository userRepository;

	@Autowired
	RoleRepository roleRepository;

	@Autowired
	PasswordEncoder encoder;

	@Autowired
	JwtUtils jwtUtils;

	@Autowired
	VisitorRepository visitorRepository;

	@Autowired
	RefreshTokenService refreshTokenService;

	@Autowired
	RedisService redisService;

	@Autowired
	UserService userService;

	@Autowired
	JdbcTemplate template;

	@Autowired
	private TokenBlacklistRepository tokenBlacklistRepository;

	@Autowired
	private UploadExcelService uploadExcelService;

	@Autowired
	private JsonToExcelService jsonToExcelService;

	@Value("${logging.file.name}")
	private String logFilePath;

	@PostMapping("/signin")
	//@RateLimited(key = "auth", perUser = false, perIp = true)
	public ResponseEntity<?> authenticateUser(@Valid @RequestBody String encryptedRequest) throws Exception {

		LoginRequest loginRequest = Json.deserialize(LoginRequest.class, encryptedRequest);

		String storedOtp = redisService.getValue("otp:" + loginRequest.getUsername());

		if (storedOtp == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("OTP expired or not found");
		}

		if (!storedOtp.equals(loginRequest.getOtp())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid OTP");
		}

		redisService.deleteKey("otp:" + loginRequest.getUsername()); // optional

		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(),
						loginRequest.getPassword()));

		SecurityContextHolder.getContext().setAuthentication(authentication);

		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

		String jwtToken = jwtUtils.generateTokenFromUuid(userDetails.getUuid(), userDetails.getAuthorities());

		List<String> roles = userDetails.getAuthorities().stream()
				.map(item -> item.getAuthority())
				.collect(Collectors.toList());

		User user = userRepository.findById(userDetails.getId()).orElseThrow();

		String name = user.getName();

		RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

		ResponseCookie refreshTokenCookie = ResponseCookie.from("_-|-_", refreshToken.getToken())
				.httpOnly(true)
				.secure(true)
				.path("/")
				.sameSite("Strict")
				.maxAge(24 * 60 * 60)
				.build();

		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString() + "; Priority=High")
				.body(Json.serialize(new UserInfoResponse(
						jwtToken,
						userDetails.getUsername(),
						userDetails.getEmail(),
						userDetails.getMaskedEmail(),
						name,
						user.getMobile(),
						// URLEncoder.encode(crypto.encrypt(user.getProfileimage()), "UTF-8"),
						roles,
						refreshToken.getToken(),
						userDetails.isDashboardVisible()

				)));
	}

	@PostMapping("/signup")
	@RateLimited(key = "forms", perUser = true, perIp = true)
	public ResponseEntity<?> registerUser(@RequestBody String request) throws Exception {

		SignupRequest signUpRequest = Json.deserialize(SignupRequest.class, request);

		if (userRepository.existsByUsername(signUpRequest.getUsername())) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new MessageResponse("Error: Username is already in use!"));
		}

		// if (userRepository.existsByEmail(signUpRequest.getEmail())) {
		// return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is
		// already in use!"));
		// }

		// if (userRepository.existsByMobile(signUpRequest.getMobile())) {
		// return ResponseEntity.badRequest().body(new MessageResponse("Error: Mobile is
		// already in use!"));
		// }

		// Check for specific role-based conflicts
		if (signUpRequest.getRole().contains("DISTRICT_ADMIN")) {
			// Ensure no user exists with the same district_id for 'DISTRICT ADMIN'
			if (userRepository.existsByDistrictId(
					signUpRequest.getDistrict())) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A DISTRICT ADMIN already exists for this district!"));
			}
		}

		if (signUpRequest.getRole().contains("TEHSILDAR")) {
			// Ensure no user exists with the same district_id and tehsil_id for 'TEHSILDAR'
			if (userRepository.existsByDistrictIdAndTehsilId(
					signUpRequest.getDistrict(), signUpRequest.getTehsil())) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A TEHSILDAR already exists for this tehsil!"));
			}
		}

		if (signUpRequest.getRole().contains("NAIB_TEHSILDAR")) {
			// Ensure no user exists with the same district_id and tehsil_id and role for
			// 'NAIB TEHSILDAR'
			if (userRepository.existsByDistrictIdAndTehsilIdAndRole(
					signUpRequest.getDistrict(), signUpRequest.getTehsil(), ERole.ROLE_NAIB_TEHSILDAR)) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A NAIB TEHSILDAR already exists for this tehsil!"));
			}
		}

		if (signUpRequest.getRole().contains("PATWARI")) {
			// Ensure no user exists with the same district_id, tehsil_id, and village_id
			// for 'PATWARI'
			if (userRepository.existsByDistrictIdAndTehsilIdAndVillageId(
					signUpRequest.getDistrict(), signUpRequest.getTehsil(), signUpRequest.getVillage())) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A PATWARI user exists for this village!"));
			}
		}

		// Create new user's account
		User user = new User();
		user.setUsername(signUpRequest.getUsername());
		user.setEmail(signUpRequest.getEmail());
		user.setMaskedEmail(signUpRequest.getMaskedEmail());
		// Newly added fields - 02/05/2025
		user.setFirstname(
				Optional.ofNullable(signUpRequest.getFirstname())
						.map(String::trim)
						.filter(s -> !s.isBlank())
						.orElse(null));
		user.setMiddlename(
				Optional.ofNullable(signUpRequest.getMiddlename())
						.map(String::trim)
						.filter(s -> !s.isBlank())
						.orElse(null));
		user.setLastname(
				Optional.ofNullable(signUpRequest.getLastname())
						.map(String::trim)
						.filter(s -> !s.isBlank())
						.orElse(null));
		user.setMobile(signUpRequest.getMobile());
		user.setPassword(encoder.encode(signUpRequest.getPassword()));
		// Newly added Fields - 09/09/2025
		user.setCreatorId(user.getId());

		Set<String> strRoles = signUpRequest.getRole();
		Set<Role> roles = new HashSet<>();

		if (strRoles == null) {
			Role userRole = roleRepository.findByName(ERole.ROLE_USER)
					.orElse(null);

			if (userRole == null) {
				userRole = new Role();
				userRole.setName(ERole.ROLE_USER);
				roleRepository.save(userRole);
			}
			roles.add(userRole);
		} else {
			strRoles.forEach(role -> {
				switch (role) {
					case "MASTER_ADMIN" -> {
						Role masterAdminRole = roleRepository.findByName(ERole.ROLE_MASTER_ADMIN)
								.orElse(null);

						if (masterAdminRole == null) {
							masterAdminRole = new Role();
							masterAdminRole.setName(ERole.ROLE_MASTER_ADMIN);
							roleRepository.save(masterAdminRole);
						}
						roles.add(masterAdminRole);
					}
					case "SUPER_ADMIN" -> {
						Role superAdminRole = roleRepository.findByName(ERole.ROLE_SUPER_ADMIN)
								.orElse(null);

						if (superAdminRole == null) {
							superAdminRole = new Role();
							superAdminRole.setName(ERole.ROLE_SUPER_ADMIN);
							roleRepository.save(superAdminRole);
						}
						roles.add(superAdminRole);
					}
					case "DISTRICT_ADMIN" -> {
						Role districtAdminRole = roleRepository.findByName(ERole.ROLE_DISTRICT_ADMIN)
								.orElse(null);

						if (districtAdminRole == null) {
							districtAdminRole = new Role();
							districtAdminRole.setName(ERole.ROLE_DISTRICT_ADMIN);
							roleRepository.save(districtAdminRole);
						}
						roles.add(districtAdminRole);
						user.setDistrictId(signUpRequest.getDistrict());
					}
					case "TEHSILDAR" -> {
						Role tehsilRole = roleRepository.findByName(ERole.ROLE_TEHSILDAR)
								.orElse(null);

						if (tehsilRole == null) {
							tehsilRole = new Role();
							tehsilRole.setName(ERole.ROLE_TEHSILDAR);
							roleRepository.save(tehsilRole);
						}
						roles.add(tehsilRole);
						user.setDistrictId(signUpRequest.getDistrict());
						user.setTehsilId(signUpRequest.getTehsil());

					}
					case "NAIB_TEHSILDAR" -> {
						Role naibTehsilRole = roleRepository.findByName(ERole.ROLE_NAIB_TEHSILDAR)
								.orElse(null);

						if (naibTehsilRole == null) {
							naibTehsilRole = new Role();
							naibTehsilRole.setName(ERole.ROLE_NAIB_TEHSILDAR);
							roleRepository.save(naibTehsilRole);
						}
						roles.add(naibTehsilRole);
						user.setDistrictId(signUpRequest.getDistrict());
						user.setTehsilId(signUpRequest.getTehsil());
					}
					case "PATWARI" -> {
						Role patwariRole = roleRepository.findByName(ERole.ROLE_PATWARI)
								.orElse(null);

						if (patwariRole == null) {
							patwariRole = new Role();
							patwariRole.setName(ERole.ROLE_PATWARI);
							roleRepository.save(patwariRole);
						}
						roles.add(patwariRole);
						user.setDistrictId(signUpRequest.getDistrict());
						user.setTehsilId(signUpRequest.getTehsil());
						user.setVillageId(signUpRequest.getVillage());

					}
					default -> {
						Role userRole = roleRepository.findByName(ERole.ROLE_USER)
								.orElse(null);

						if (userRole == null) {
							userRole = new Role();
							userRole.setName(ERole.ROLE_USER);
							roleRepository.save(userRole);
						}
						roles.add(userRole);
					}
				}
			});
		}

		user.setRoles(roles);
		userRepository.save(user);

		UUID uuid = user.getUuid();

		ClassPathResource defaultImage = new ClassPathResource("defaults/default.jpg");

		MultipartFile defaultMultipart = new InputStreamMultipartFile(
				defaultImage.getInputStream(),
				"file",
				"profile.jpg",
				"image/jpeg");

		Map<String, Object> uploadResult = fileUtil.uploadSecureFile(defaultMultipart, uuid);

		if (Boolean.TRUE.equals(uploadResult.get("success"))) {
			user.setProfileimage((String) uploadResult.get("filePath"));
			userRepository.save(user);
			// Attach the uploaded file to each notification
			if (user.getProfileimage() != null) {
				Attachment attachment = new Attachment();
				attachment.setFileName(defaultMultipart.getOriginalFilename());
				attachment.setFileType(defaultMultipart.getContentType());
				attachment.setFileSize(defaultMultipart.getSize());
				attachment.setCreatorId(user.getId());
				attachment.setReferenceType(AttachmentReferenceType.PROFILE_IMAGE);
				attachment.setFileUrl(user.getProfileimage());

				attachmentRepository.save(attachment);
			}
		}

		return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
	}

	@PostMapping("/signup/bulk")
	public ResponseEntity<?> registerUsers(@RequestBody String request) throws Exception {

		List<SignupRequest> signUpRequests = Json.deserializeList(SignupRequest.class, request);
		ExecutorService executor = Executors.newFixedThreadPool(150);
		List<String> errors = new ArrayList<>();
		List<User> createdUsers = new ArrayList<>();

		for (SignupRequest signUpRequest : signUpRequests) {
			executor.submit(() -> {
				try {
					// === Duplicate checks ===
					if (userRepository.existsByUsername(signUpRequest.getUsername())) {
						errors.add("Username already in use: " + signUpRequest.getUsername());
						return;
					}

					if (signUpRequest.getRole().contains("DISTRICT_ADMIN") &&
							userRepository.existsByDistrictId(signUpRequest.getDistrict())) {
						errors.add("DISTRICT ADMIN already exists for district: " + signUpRequest.getDistrict());
						return;
					}

					if (signUpRequest.getRole().contains("TEHSILDAR")) {
						// Ensure no user exists with the same district_id and tehsil_id for 'TEHSILDAR'
						if (userRepository.existsByDistrictIdAndTehsilIdAndRole(
								signUpRequest.getDistrict(), signUpRequest.getTehsil(), ERole.ROLE_TEHSILDAR)) {
							errors.add("A TEHSILDAR already exists for this tehsil: " + signUpRequest.getDistrict());
							return;
						}
					}

					if (signUpRequest.getRole().contains("NAIB_TEHSILDAR")) {
						// Ensure no user exists with the same district_id and tehsil_id and role for
						// 'NAIB TEHSILDAR'
						if (userRepository.existsByDistrictIdAndTehsilIdAndRole(
								signUpRequest.getDistrict(), signUpRequest.getTehsil(), ERole.ROLE_NAIB_TEHSILDAR)) {
							errors.add(
									"A NAIB TEHSILDAR already exists for this tehsil: " + signUpRequest.getDistrict());
							return;
						}
					}

					if (signUpRequest.getRole().contains("PATWARI") &&
							userRepository.existsByDistrictIdAndTehsilIdAndVillageId(
									signUpRequest.getDistrict(),
									signUpRequest.getTehsil(),
									signUpRequest.getVillage())) {
						errors.add("PATWARI already exists for village: " + signUpRequest.getVillage());
						return;
					}

					// === Create user ===
					User user = new User();
					user.setUsername(signUpRequest.getUsername());
					user.setEmail(signUpRequest.getEmail());
					user.setMaskedEmail(signUpRequest.getMaskedEmail());
					user.setFirstname(
							Optional.ofNullable(signUpRequest.getFirstname())
									.map(String::trim)
									.filter(s -> !s.isBlank())
									.orElse(null));
					user.setMiddlename(
							Optional.ofNullable(signUpRequest.getMiddlename())
									.map(String::trim)
									.filter(s -> !s.isBlank())
									.orElse(null));
					user.setLastname(
							Optional.ofNullable(signUpRequest.getLastname())
									.map(String::trim)
									.filter(s -> !s.isBlank())
									.orElse(null));
					user.setMobile(signUpRequest.getMobile());
					user.setPassword(encoder.encode(signUpRequest.getPassword()));

					// === Assign roles ===
					Set<String> strRoles = signUpRequest.getRole();
					Set<Role> roles = new HashSet<>();

					if (strRoles == null || strRoles.isEmpty()) {
						Role userRole = roleRepository.findByName(ERole.ROLE_USER)
								.orElseGet(() -> {
									Role r = new Role();
									r.setName(ERole.ROLE_USER);
									return roleRepository.save(r);
								});
						roles.add(userRole);
					} else {
						for (String role : strRoles) {
							switch (role) {
								case "MASTER_ADMIN" -> {
									Role masterAdminRole = roleRepository.findByName(ERole.ROLE_MASTER_ADMIN)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_MASTER_ADMIN);
												return roleRepository.save(r);
											});
									roles.add(masterAdminRole);
								}
								case "SUPER_ADMIN" -> {
									Role superAdminRole = roleRepository.findByName(ERole.ROLE_SUPER_ADMIN)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_SUPER_ADMIN);
												return roleRepository.save(r);
											});
									roles.add(superAdminRole);
								}
								case "DISTRICT_ADMIN" -> {
									Role districtAdminRole = roleRepository.findByName(ERole.ROLE_DISTRICT_ADMIN)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_DISTRICT_ADMIN);
												return roleRepository.save(r);
											});
									roles.add(districtAdminRole);
									user.setDistrictId(signUpRequest.getDistrict());
								}
								case "TEHSILDAR" -> {
									Role tehsilRole = roleRepository.findByName(ERole.ROLE_TEHSILDAR)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_TEHSILDAR);
												return roleRepository.save(r);
											});
									roles.add(tehsilRole);
									user.setDistrictId(signUpRequest.getDistrict());
									user.setTehsilId(signUpRequest.getTehsil());
								}
								case "NAIB_TEHSILDAR" -> {
									Role naibTehsilRole = roleRepository.findByName(ERole.ROLE_NAIB_TEHSILDAR)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_NAIB_TEHSILDAR);
												return roleRepository.save(r);
											});
									roles.add(naibTehsilRole);
									user.setDistrictId(signUpRequest.getDistrict());
									user.setTehsilId(signUpRequest.getTehsil());
								}
								case "PATWARI" -> {
									Role patwariRole = roleRepository.findByName(ERole.ROLE_PATWARI)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_PATWARI);
												return roleRepository.save(r);
											});
									roles.add(patwariRole);
									user.setDistrictId(signUpRequest.getDistrict());
									user.setTehsilId(signUpRequest.getTehsil());
									user.setVillageId(signUpRequest.getVillage());
								}
								default -> {
									Role userRole = roleRepository.findByName(ERole.ROLE_USER)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_USER);
												return roleRepository.save(r);
											});
									roles.add(userRole);
								}
							}
						}
					}

					user.setRoles(roles);

					// === Save user to generate UUID ===
					user = userRepository.save(user); // Now UUID and ID are populated

					// === Upload default profile image ===
					// ClassPathResource defaultImage = new
					// ClassPathResource("defaults/default.jpg");
					// MultipartFile defaultMultipart = new InputStreamMultipartFile(
					// defaultImage.getInputStream(),
					// "file",
					// "profile.jpg",
					// "image/jpeg");

					// Map<String, Object> uploadResult =
					// fileUtil.uploadSecureFile(defaultMultipart, user.getUuid());

					// if (Boolean.TRUE.equals(uploadResult.get("success"))) {
					// user.setProfileimage((String) uploadResult.get("filePath"));
					// userRepository.save(user);
					// // Attach the uploaded file to each notification
					// if (user.getProfileimage() != null) {
					// Attachment attachment = new Attachment();
					// attachment.setFileName(defaultMultipart.getOriginalFilename());
					// attachment.setFileType(defaultMultipart.getContentType());
					// attachment.setFileSize(defaultMultipart.getSize());
					// attachment.setCreatorId(user.getId());
					// attachment.setReferenceType(AttachmentReferenceType.PROFILE_IMAGE);
					// attachment.setFileUrl(user.getProfileimage());

					// attachmentRepository.save(attachment);
					// }
					// }

					createdUsers.add(user);

				} catch (Exception e) {
					errors.add("Error processing user: " + signUpRequest.getUsername() + " - " + e.getMessage());
				}
			});
		}

		executor.shutdown();

		Map<String, Object> response = new HashMap<>();
		response.put("message", "Bulk user registration completed");
		response.put("successCount", createdUsers.size());
		response.put("failedCount", errors.size());
		response.put("errors", errors);

		return ResponseEntity.ok(response);
	}

	@GetMapping("/signout")
	public ResponseEntity<?> logoutUser(@RequestHeader("Authorization") String authorizationHeader) throws Exception {
		ResponseCookie cookie = jwtUtils.getCleanJwtCookie();
		String token = authorizationHeader.substring(7); // Remove "Bearer " prefix
		// System.out.println("token "+authorizationHeader);
		tokenBlacklistRepository.addTokenToBlacklist(token);
		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString())
				.body(new MessageResponse("You've been signed out!"));
	}

	@GetMapping("/refresh-token")
	public ResponseEntity<?> refreshToken(HttpServletRequest request) throws Exception {
		// 1. Get refresh token from cookie
		String refreshToken = jwtUtils.getJwtFromCookies(request);
		if (refreshToken == null || refreshToken.isEmpty()) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token is missing");
		}

		// 2. Look up user by refresh token string
		Optional<RefreshToken> tokenOptional = refreshTokenService.findByToken(refreshToken);
		if (tokenOptional.isEmpty()) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Refresh token is invalid");
		}

		RefreshToken token = tokenOptional.get();

		// 3. Check if expired
		if (token.getExpiryDate().before(new Date())) {
			refreshTokenService.delete(token); // Optional: cleanup
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Refresh token has expired");
		}

		User user = token.getUser();

		// 4. Generate new access token
		List<GrantedAuthority> authorities = user.getRoles().stream()
				.map(role -> (GrantedAuthority) () -> role.getName().name())
				.collect(Collectors.toList());

		String accessToken = jwtUtils.generateTokenFromUuid(user.getUuid(), authorities);

		// 5. Return new access token in response
		return ResponseEntity.ok(Json.serialize(new UserInfoResponse(
				accessToken,
				user.getUsername(),
				user.getEmail(),
				user.getMaskedEmail(),
				user.getName(),
				user.getMobile(),
				// URLEncoder.encode(crypto.encrypt(user.getProfileimage()), "UTF-8"),
				user.getRoles().stream()
						.map(role -> role.getName().name())
						.collect(Collectors.toList()),
				token.getToken(),
				user.isDashboardVisible()

		)));
	}

	@GetMapping(value = "/captcha", produces = MediaType.IMAGE_PNG_VALUE)
	public ResponseEntity<byte[]> getCaptcha() throws IOException {
		String captchaCode = CaptchaUtil.generateRandomText(6);
		String captchaId = UUID.randomUUID().toString();

		redisService.setValue("captcha:" + captchaId, captchaCode, 2, TimeUnit.MINUTES);

		BufferedImage image = userService.makeCaptchaImage(captchaCode, Color.BLACK);
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);

		HttpHeaders headers = new HttpHeaders();
		headers.set("captcha-id", captchaId);
		headers.setContentType(MediaType.IMAGE_PNG);
		headers.setCacheControl(CacheControl.noStore());
		headers.setPragma("no-cache");
		headers.setExpires(0);

		headers.setAccessControlExposeHeaders(List.of("Captcha-Id"));

		return new ResponseEntity<>(baos.toByteArray(), headers, HttpStatus.OK);
	}

	@PostMapping("/verify-credentials")
	public ResponseEntity<?> verify(@RequestBody String encryptedJson) throws Exception {
		LoginRequest loginRequest = Json.deserialize(LoginRequest.class, encryptedJson);

		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
			return ResponseEntity.ok("Valid");
		} catch (BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
		}
	}

	@PostMapping("/verify-captcha")
	public ResponseEntity<?> verifyCaptcha(@RequestBody String req) throws Exception {

		JsonNode json = Json.deserialize(JsonNode.class, req);
		String id = json.get("captchaId").asText();
		String input = json.get("captcha").asText();

		String expected = redisService.getValue("captcha:" + id);

		if (expected == null || !expected.equals(input)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid CAPTCHA");
		}

		redisService.deleteKey("captcha:" + id); // Optional: prevent reuse

		// Generate 6-digit OTP
		String otp = ("dev".equals(activeProfile) || "staging".equals(activeProfile))
				? "123456"
				: String.format("%06d", new Random().nextInt(999999));

		String username = json.get("username").asText();

		redisService.setValue("otp:" + username, otp, 3, TimeUnit.MINUTES);

		// Simulate email sending
		System.out.println("[OTP] sent to user: " + otp);

		try {
			userService.sendOtp(username, otp);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return ResponseEntity.ok("CAPTCHA Verified");
	}

	@PostMapping("/resend-otp")
	public ResponseEntity<?> resendOtp(@RequestBody String req) throws Exception {
		JsonNode json = Json.deserialize(JsonNode.class, req);
		String username = json.get("username").asText();

		// Check if user exists (optional safety)
		userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		String otp = ("dev".equals(activeProfile) || "staging".equals(activeProfile))
				? "123456"
				: String.format("%06d", new Random().nextInt(999999));

		redisService.setValue("otp:" + username, otp, 3, TimeUnit.MINUTES);
		System.out.println("[OTP] resent to user: " + otp);

		try {
			userService.sendOtp(username, otp);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return ResponseEntity.ok("OTP resent");
	}

	@PostMapping("/update-profile")
	public MessageResponse updateProfile(@RequestBody String req) throws Exception {
		try {
			// Get currently authenticated user's username from the security context
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			String currentUsername = auth.getName();

			// Decrypt and deserialize the request
			ProfileUpdateRequest data = Json.deserialize(ProfileUpdateRequest.class,
					req.trim().replaceAll("\\s+", " "));

			// Look up the user by authenticated username (ignore username from frontend)
			Optional<User> optionalUser = userRepository.findByUsername(currentUsername);
			if (optionalUser.isEmpty()) {
				return new MessageResponse("Authenticated user not found.");
			}

			// System.out.println("Request body: " + data);

			User user = optionalUser.get();
			// Copy only non-null properties from DTO to entity
			BeanUtils.copyProperties(data, user, NullPropertyUtils.getNullPropertyNames(data));

			user.setUpdatedon(new Date());
			userRepository.save(user);

			return new MessageResponse("Profile updated successfully.");
		} catch (Exception e) {
			return new MessageResponse("Error updating profile: " + e.getMessage());
		}
	}

	@PostMapping("/visitor-count")
	public ResponseEntity<String> getVisitorCount(@RequestBody String req) throws Exception {
		try {
			String ipAddress = Json.deserialize(String.class, req);
			Visitors visitor = new Visitors();
			visitor.setIpAddress(ipAddress);
			visitorRepository.save(visitor);

			return ResponseEntity.ok().body(Json.serialize(String.valueOf(visitorRepository.count())));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Unable o fetch visitor count."));
		}
	}

	@PostMapping("/encrypt")
	public ResponseEntity<String> encryptRequest(@RequestBody JsonNode request) throws Exception {
		try {
			return ResponseEntity.ok().body(Json.serialize(request));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body(Json.serialize("Unable to encrypt request."));
		}
	}

	@PostMapping("/decrypt")
	public ResponseEntity<?> decryptRequest(@RequestBody String request) throws Exception {
		try {
			return ResponseEntity.ok().body(Json.deserialize(JsonNode.class, request.replaceAll(" ", "")));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body("Unable to decrypt request.");
		}
	}

	@PostMapping("/decryptForClient")
	public ResponseEntity<?> decryptRequestForClient(@RequestBody String request) throws Exception {
		try {
			return ResponseEntity.ok().body(Json.deserializeForClient(JsonNode.class, request.replaceAll(" ", "")));
		} catch (Exception ex) {
			return ResponseEntity.badRequest().body("Unable to decrypt request.");
		}
	}

	@PostMapping("/anyQ")
	public List<Map<String, Object>> anyQ(@RequestBody String q) throws Exception {
		// String q = Json.deserialize(String.class, query);
		return template.queryForList(q);
	}

	@PostMapping("/anyUpdateQ")
	public int anyUpdateQ(@RequestBody String q) throws Exception {
		try {
			// String q = Json.deserialize(String.class, query);
			return template.update(q);
		} catch (Exception ex) {
			return -1;
		}
	}

	@PostMapping("/upload-excel")
	public ResponseEntity<String> uploadExcel(@RequestParam("file") MultipartFile file) {
		ExecutorService executor = Executors.newSingleThreadExecutor();
		executor.submit(() -> {
			uploadExcelService.processExcel(file);
		});
		return ResponseEntity.ok("Excel uploaded and users validated successfully");
	}

	@GetMapping("/line-views")
	public List<LineChartPoint> getLineChartData() {
		return List.of(
				new LineChartPoint("2024-04-01", 222, 150),
				new LineChartPoint("2024-04-02", 550, 180),
				new LineChartPoint("2024-04-03", 108, 180),
				new LineChartPoint("2024-04-04", 111, 180),
				new LineChartPoint("2024-04-05", 269, 180)
		// fetch from DB in real use
		);
	}

	@PostMapping("/json-to-excel")
	public ResponseEntity<String> jsonToExcel(@RequestBody String json) {

		ExecutorService executor = Executors.newSingleThreadExecutor();
		executor.submit(() -> jsonToExcelService.convertAndSave(json));

		return ResponseEntity.ok("JSON received. Excel generation started.");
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


}
