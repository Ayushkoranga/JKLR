package org.bisag.JKRevenue.controllers;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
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
import org.bisag.JKRevenue.DTO.SsoTokenRequest;
import org.bisag.JKRevenue.audit.AuditEvent;
import org.bisag.JKRevenue.audit.Auditable;
import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.models.AdministratorDetails;
import org.bisag.JKRevenue.models.AssignedVillage;
import org.bisag.JKRevenue.models.RefreshToken;
import org.bisag.JKRevenue.models.Role;
import org.bisag.JKRevenue.models.SsoClient;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.models.Visitors;
import org.bisag.JKRevenue.models.enums.AuditAction;
import org.bisag.JKRevenue.models.enums.ERole;
import org.bisag.JKRevenue.payload.request.LoginRequest;
import org.bisag.JKRevenue.payload.request.SignupRequest;
import org.bisag.JKRevenue.payload.response.LoginResponse;
import org.bisag.JKRevenue.payload.response.MessageResponse;
import org.bisag.JKRevenue.payload.response.UserInfoResponse;
import org.bisag.JKRevenue.repository.AdministratorDetailsRepository;
import org.bisag.JKRevenue.repository.AssignedVillageRepository;
import org.bisag.JKRevenue.repository.RoleRepository;
import org.bisag.JKRevenue.repository.SsoClientRepository;
import org.bisag.JKRevenue.repository.TokenBlacklistRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.repository.VisitorRepository;
import org.bisag.JKRevenue.security.jwt.JwtUtils;
import org.bisag.JKRevenue.security.ratelimit.RateLimited;
import org.bisag.JKRevenue.security.services.UserDetailsImpl;
import org.bisag.JKRevenue.services.AuditService;
import org.bisag.JKRevenue.services.ElasticService;
import org.bisag.JKRevenue.services.JsonToExcelService;
import org.bisag.JKRevenue.services.RedisService;
import org.bisag.JKRevenue.services.RefreshTokenService;
import org.bisag.JKRevenue.services.UploadExcelService;
import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.CaptchaUtil;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import org.springframework.security.core.AuthenticationException;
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
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.JsonNode;

import io.jsonwebtoken.Claims;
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
	Crypto crypto;

	@Autowired
	AuthenticationManager authenticationManager;

	@Autowired
	UserRepository userRepository;

	@Autowired
	AssignedVillageRepository assignedVillageRepository;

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

	@Autowired
	private AuditService auditService;

	@Value("${logging.file.name}")
	private String logFilePath;

	@Autowired
	private ElasticService elasticService;

	@Autowired
	private AdministratorDetailsRepository administratorDetailsRepository;

	@Autowired
	private SsoClientRepository ssoClientRepository;

	@PostMapping("/sso/token")
	public ResponseEntity<?> ssoTokenExchange(@RequestBody SsoTokenRequest ssoRequest,
			HttpServletRequest httpRequest) {

		// 1. Validate request fields
		if (ssoRequest.getCode() == null || ssoRequest.getCode().isBlank())
			return ResponseEntity.badRequest().body(Map.of("error", "Code is required"));
		if (ssoRequest.getCodeVerifier() == null || ssoRequest.getCodeVerifier().isBlank())
			return ResponseEntity.badRequest().body(Map.of("error", "code_verifier is required (PKCE)"));
		if (ssoRequest.getClientId() == null || ssoRequest.getClientId().isBlank())
			return ResponseEntity.badRequest().body(Map.of("error", "client_id is required"));
		if (ssoRequest.getClientSecret() == null || ssoRequest.getClientSecret().isBlank())
			return ResponseEntity.badRequest().body(Map.of("error", "client_secret is required"));

		Long userId = 0L;

		try {
			// 2. Validate client exists
			SsoClient ssoClient = ssoClientRepository.findByClientId(ssoRequest.getClientId())
					.orElseThrow(() -> new RuntimeException("Invalid client_id"));

			// 3. Validate client is active
			if (!ssoClient.isActive()) {
				auditService.auditSsoTokenExchangeFailed(
						ssoRequest.getClientId(), "Client is inactive", null, httpRequest);
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Client is inactive"));
			}

			// 4. Validate client secret
			if (!encoder.matches(ssoRequest.getClientSecret(), ssoClient.getClientSecret())) {
				auditService.auditSsoTokenExchangeFailed(
						ssoRequest.getClientId(), "Invalid client_secret", null, httpRequest);
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Invalid client_secret"));
			}

			// 5. Validate code + PKCE (blacklist check happens inside here)
			Claims claims = jwtUtils.validateSsoCodeWithPKCE(
					ssoRequest.getCode(), ssoRequest.getCodeVerifier());

			// 6. Blacklist code — only after full validation passes
			tokenBlacklistRepository.addTokenToBlacklist(ssoRequest.getCode());

			// 7. Load user
			User user = userRepository.findByUuid(UUID.fromString(claims.getSubject()))
					.orElseThrow(() -> new UsernameNotFoundException("User not found"));

			// 8. Audit success
			auditService.auditSsoTokenExchange(
					ssoRequest.getClientId(), user.getUsername(), user.getId(), httpRequest);

			userId = user.getId();

			Map<String, Object> userData = new HashMap<>();
			userData.put("username", user.getUsername());
			userData.put("name", user.getName());
			userData.put("email", user.getEmail());
			userData.put("mobile", user.getMobile());
			userData.put("roles", user.getRoles().stream()
					.map(role -> role.getName().name())
					.collect(Collectors.toList()));
			userData.put("uuid", user.getUuid().toString());

			return ResponseEntity.ok(userData);

		} catch (RuntimeException e) {
			String msg = e.getMessage();
			auditService.auditSsoTokenExchangeFailed(
					ssoRequest.getClientId(), msg, userId, httpRequest);

			return switch (msg) {
				case "Expired" -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Code has expired"));
				case "Blacklisted" -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Code has already been used"));
				case "PKCE verification failed" -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "PKCE verification failed"));
				default -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Invalid client or code"));
			};

		} catch (Exception e) {
			auditService.auditSsoTokenExchangeFailed(
					ssoRequest.getClientId(), e.getMessage(), userId, httpRequest);
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("error", "Invalid code"));
		}
	}

	@PostMapping("/signin")
	@Auditable(action = AuditAction.LOGIN, entityType = "User")
	public ResponseEntity<?> authenticateUser(@Valid @RequestBody String encryptedRequest,
			HttpServletRequest request) throws Exception {

		LoginRequest loginRequest = Json.deserialize(LoginRequest.class, encryptedRequest);

		// OTP Verification
		String storedOtp = redisService.getValue("otp:" + loginRequest.getUsername());
		if (storedOtp == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("OTP expired or not found");
		}
		if (!storedOtp.equals(loginRequest.getOtp())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid OTP");
		}
		redisService.deleteKey("otp:" + loginRequest.getUsername());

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
				.httpOnly(true).secure(true).path("/").sameSite("Strict").maxAge(24 * 60 * 60).build();

		// ==================== SECURE SSO WITH PKCE ====================
		String ssoClientId = request.getParameter("sso_client_id");
		Boolean ssoUserConsent = Boolean.parseBoolean(request.getParameter("sso_user_consent"));
		String ssoState = request.getParameter("state");
		String codeChallenge = request.getParameter("code_challenge");
		String codeChallengeMethod = request.getParameter("code_challenge_method");

		if (ssoClientId != null) {

			if (ssoUserConsent == null || !ssoUserConsent) {
				auditService.auditSsoAuthFailed(ssoClientId, userDetails.getUsername(), userDetails.getId(),
						"User consent not granted", request);
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body(Map.of("error", "User consent is required"));
			}

			if (codeChallenge == null || codeChallenge.isBlank()) {
				auditService.auditSsoAuthFailed(ssoClientId, userDetails.getUsername(), userDetails.getId(),
						"Missing code_challenge", request);
				return ResponseEntity.badRequest()
						.body(Map.of("error", "code_challenge is required (PKCE mandatory)"));
			}

			if (!"S256".equals(codeChallengeMethod)) {
				auditService.auditSsoAuthFailed(ssoClientId, userDetails.getUsername(), userDetails.getId(),
						"Invalid code_challenge_method: " + codeChallengeMethod, request);
				return ResponseEntity.badRequest()
						.body(Map.of("error", "Only S256 code_challenge_method is supported"));
			}

			SsoClient ssoRegisteredClient = ssoClientRepository.findByClientId(ssoClientId)
					.orElseGet(() -> {
						auditService.auditSsoAuthFailed(ssoClientId, userDetails.getUsername(), userDetails.getId(),
								"Invalid client_id", request);
						return null;
					});

			if (ssoRegisteredClient == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "Invalid client_id: " + ssoClientId));
			}

			if (!ssoRegisteredClient.isActive()) {
				auditService.auditSsoAuthFailed(ssoClientId, userDetails.getUsername(), userDetails.getId(),
						"Client is inactive", request);
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body(Map.of("error", "Client is inactive"));
			}

			String ssoCode = jwtUtils.generateSsoCode(
					ssoClientId,
					userDetails.getUuid().toString(),
					ssoState,
					codeChallenge);

			UriComponentsBuilder builder = UriComponentsBuilder
					.fromUriString(ssoRegisteredClient.getRedirectUri())
					.queryParam("code", ssoCode);

			if (ssoState != null) {
				builder.queryParam("state", ssoState);
			}

			String redirectUrl = builder.build().toUriString();

			// ✅ Audit consent + success
			auditService.auditSsoUserConsent(ssoClientId, userDetails.getUsername(), userDetails.getId(),
					request.getRemoteAddr(), request.getHeader("User-Agent"), request);

			auditService.auditSsoAuthSuccess(ssoClientId, userDetails.getId(),
					userDetails.getUsername(), request);

			Map<String, Object> responseMap = new HashMap<>();
			responseMap.put("ssoRedirectUrl", redirectUrl);
			responseMap.put("isSsoLogin", true);

			return ResponseEntity.ok().body(Json.serialize(responseMap));
		}

		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString() + "; Priority=High")
				.body(Json.serialize(new UserInfoResponse(
						jwtToken,
						userDetails.getUsername(),
						userDetails.getEmail(),
						userDetails.getMaskedEmail(),
						name,
						user.getMobile(),
						roles,
						refreshToken.getToken(),
						userDetails.isDashboardVisible(),
						user.isProfileUpdated())));
	}

	@PostMapping("/signup")
	@RateLimited(key = "forms", perUser = true, perIp = true)
	@Auditable(action = AuditAction.CREATE, entityType = "User")
	public ResponseEntity<?> registerUser(@RequestBody String request) throws Exception {

		SignupRequest signUpRequest = Json.deserialize(SignupRequest.class, request);

		// Create Village Id array
		List<Long> villageIds = signUpRequest.getVillage() == null
				? Collections.emptyList()
				: signUpRequest.getVillage().stream()
						.distinct()
						.sorted()
						.toList();

		// System.out.println("villageIds: " + villageIds);

		if (userRepository.existsByUsername(signUpRequest.getUsername())) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(new MessageResponse("Error: Username is already in use!"));
		}

		// Check for specific role-based conflicts
		// Ensure no user exists with the same district_id for 'DISTRICT ADMIN'
		if (signUpRequest.getRole().contains("DISTRICT_ADMIN")) {
			if (userRepository.existsByDistrictIdAndRole(
					signUpRequest.getDistrict(),
					ERole.ROLE_DISTRICT_ADMIN)) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A DISTRICT ADMIN already exists for this district!"));
			}
		}

		// Ensure no user exists with the same district_id and tehsil_id for 'TEHSILDAR'
		if (signUpRequest.getRole().contains("TEHSILDAR")) {
			if (userRepository.existsByDistrictIdAndTehsilIdAndRole(
					signUpRequest.getDistrict(),
					signUpRequest.getTehsil(),
					ERole.ROLE_TEHSILDAR)) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A TEHSILDAR already exists for this tehsil!"));
			}
		}

		// Ensure no user exists with the same district_id and tehsil_id and role for
		// 'NAIB TEHSILDAR'
		if (signUpRequest.getRole().contains("NAIB_TEHSILDAR")) {
			if (!villageIds.isEmpty() &&
					assignedVillageRepository.existsAssignedVillageForRole(
							villageIds,
							ERole.ROLE_NAIB_TEHSILDAR.name())) {
				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A NAIB TEHSILDAR already exists for these villages!"));
			}
		}

		// Ensure no user exists with the same district_id, tehsil_id, and village_id
		// for 'PATWARI'
		if (signUpRequest.getRole().contains("PATWARI")) {
			if (!villageIds.isEmpty() &&
					assignedVillageRepository.existsAssignedVillageForRole(
							villageIds,
							ERole.ROLE_PATWARI.name())) {

				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A PATWARI already exists for this village!"));
			}

		}

		// Ensure no user exists with the same district_id, tehsil_id, and village_id
		// for 'GIRDAWAR'
		if (signUpRequest.getRole().contains("GIRDAWAR")) {
			if (!villageIds.isEmpty() &&
					assignedVillageRepository.existsAssignedVillageForRole(
							villageIds,
							ERole.ROLE_GIRDAWAR.name())) {

				return ResponseEntity.status(HttpStatus.CONFLICT)
						.body(new MessageResponse(
								"Error: A GIRDAWAR already exists for this village!"));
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
					case "BHUNAKSHA" -> {
						Role bhunakshaRole = roleRepository.findByName(ERole.ROLE_BHUNAKSHA)
								.orElse(null);

						if (bhunakshaRole == null) {
							bhunakshaRole = new Role();
							bhunakshaRole.setName(ERole.ROLE_BHUNAKSHA);
							roleRepository.save(bhunakshaRole);
						}
						roles.add(bhunakshaRole);
					}
					case "JKRP" -> {
						Role jkrpRole = roleRepository.findByName(ERole.ROLE_JKRP)
								.orElse(null);

						if (jkrpRole == null) {
							jkrpRole = new Role();
							jkrpRole.setName(ERole.ROLE_JKRP);
							roleRepository.save(jkrpRole);
						}
						roles.add(jkrpRole);
					}
					case "NGDRS" -> {
						Role ngdrsRole = roleRepository.findByName(ERole.ROLE_NGDRS)
								.orElse(null);

						if (ngdrsRole == null) {
							ngdrsRole = new Role();
							ngdrsRole.setName(ERole.ROLE_NGDRS);
							roleRepository.save(ngdrsRole);
						}
						roles.add(ngdrsRole);
					}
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

					// nikhil 24032026 - Adding STATE_ADMIN role
					case "STATE_ADMIN" -> {
						Role stateAdminRole = roleRepository.findByName(ERole.ROLE_STATE_ADMIN)
								.orElse(null);

						if (stateAdminRole == null) {
							stateAdminRole = new Role();
							stateAdminRole.setName(ERole.ROLE_STATE_ADMIN);
							roleRepository.save(stateAdminRole);
						}
						roles.add(stateAdminRole);
					}
					// nikhil 24032026 - End of STATE_ADMIN role addition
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
						// user.setVillageId(villageIds);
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
						// user.setVillageId(villageIds);

					}
					case "SDM" -> {
						Role sdmRole = roleRepository.findByName(ERole.ROLE_SDM)
								.orElse(null);

						if (sdmRole == null) {
							sdmRole = new Role();
							sdmRole.setName(ERole.ROLE_SDM);
							roleRepository.save(sdmRole);
						}
						roles.add(sdmRole);
						user.setDistrictId(signUpRequest.getDistrict());
						user.setTehsilId(signUpRequest.getTehsil());
					}
					case "GIRDAWAR" -> {
						Role girdawarRole = roleRepository.findByName(ERole.ROLE_GIRDAWAR)
								.orElse(null);

						if (girdawarRole == null) {
							girdawarRole = new Role();
							girdawarRole.setName(ERole.ROLE_GIRDAWAR);
							roleRepository.save(girdawarRole);
						}
						roles.add(girdawarRole);
						user.setDistrictId(signUpRequest.getDistrict());
						user.setTehsilId(signUpRequest.getTehsil());
						// user.setVillageId(villageIds);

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

		if (!villageIds.isEmpty()) {
			Set<AssignedVillage> assignedVillages = villageIds.stream()
					.map(villageId -> {
						AssignedVillage av = new AssignedVillage();
						av.setUserId(user.getId());
						av.setVillageId(villageId);
						return av;
					})
					.collect(Collectors.toSet());

			assignedVillageRepository.saveAll(assignedVillages);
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
					// Create Village Id array
					List<Long> villageIds = signUpRequest.getVillage() == null
							? Collections.emptyList()
							: signUpRequest.getVillage().stream()
									.distinct()
									.sorted()
									.toList();

					// === Duplicate checks ===
					if (userRepository.existsByUsername(signUpRequest.getUsername())) {
						errors.add("Username already in use: " + signUpRequest.getUsername());
						return;
					}

					if (signUpRequest.getRole().contains("DISTRICT_ADMIN") &&
							userRepository.existsByDistrictIdAndRole(signUpRequest.getDistrict(),
									ERole.ROLE_DISTRICT_ADMIN)) {
						errors.add("DISTRICT ADMIN already exists for district: " + signUpRequest.getDistrict());
						return;
					}

					// Ensure no user exists with the same district_id and tehsil_id for 'TEHSILDAR'
					if (signUpRequest.getRole().contains("TEHSILDAR")) {
						if (userRepository.existsByDistrictIdAndTehsilIdAndRole(
								signUpRequest.getDistrict(),
								signUpRequest.getTehsil(),
								ERole.ROLE_TEHSILDAR)) {
							errors.add("A TEHSILDAR already exists for this tehsil: " + signUpRequest.getDistrict());
							return;
						}
					}

					// Ensure no user exists with the same district_id and tehsil_id and role for
					// 'NAIB TEHSILDAR'
					if (signUpRequest.getRole().contains("NAIB_TEHSILDAR")) {
						if (!villageIds.isEmpty() &&
								assignedVillageRepository.existsAssignedVillageForRole(
										villageIds,
										ERole.ROLE_NAIB_TEHSILDAR.name())) {
							errors.add(
									"A NAIB TEHSILDAR already exists for these villages: " + villageIds);
							return;
						}
					}

					if (signUpRequest.getRole().contains("PATWARI")) {
						if (!villageIds.isEmpty() &&
								assignedVillageRepository.existsAssignedVillageForRole(
										villageIds,
										ERole.ROLE_PATWARI.name())) {
							errors.add("PATWARI already exists for village: " + villageIds);
							return;
						}

					}

					if (signUpRequest.getRole().contains("GIRDAWAR")) {
						if (!villageIds.isEmpty() &&
								assignedVillageRepository.existsAssignedVillageForRole(
										villageIds,
										ERole.ROLE_GIRDAWAR.name())) {
							errors.add("GIRDAWAR already exists for village: " + villageIds);
							return;
						}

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
								case "BHUNAKSHA" -> {
									Role bhunakshaRole = roleRepository.findByName(ERole.ROLE_BHUNAKSHA)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_BHUNAKSHA);
												return roleRepository.save(r);
											});
									roles.add(bhunakshaRole);
								}
								case "JKRP" -> {
									Role jkrpRole = roleRepository.findByName(ERole.ROLE_JKRP)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_JKRP);
												return roleRepository.save(r);
											});
									roles.add(jkrpRole);
								}
								case "NGDRS" -> {
									Role ngdrsRole = roleRepository.findByName(ERole.ROLE_NGDRS)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_NGDRS);
												return roleRepository.save(r);
											});
									roles.add(ngdrsRole);
								}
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
									// user.setVillageId(villageIds);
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
									// user.setVillageId(villageIds);
								}
								case "SDM" -> {
									Role sdmRole = roleRepository.findByName(ERole.ROLE_SDM)
											.orElseGet(() -> {
												Role r = new Role();
												r.setName(ERole.ROLE_SDM);
												return roleRepository.save(r);
											});
									roles.add(sdmRole);
									user.setDistrictId(signUpRequest.getDistrict());
									user.setTehsilId(signUpRequest.getTehsil());
								}
								case "GIRDAWAR" -> {
									Role girdawarRole = roleRepository.findByName(ERole.ROLE_GIRDAWAR)
											.orElse(null);

									if (girdawarRole == null) {
										girdawarRole = new Role();
										girdawarRole.setName(ERole.ROLE_GIRDAWAR);
										roleRepository.save(girdawarRole);
									}
									roles.add(girdawarRole);
									user.setDistrictId(signUpRequest.getDistrict());
									user.setTehsilId(signUpRequest.getTehsil());
									// user.setVillageId(villageIds);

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

					user = userRepository.save(user); // Now UUID and ID are populated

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
	@Auditable(action = AuditAction.LOGOUT, entityType = "User")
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
				user.isDashboardVisible(),
				user.isProfileUpdated()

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
	public ResponseEntity<?> verify(
			@RequestBody String encryptedJson,
			HttpServletRequest httpReq) throws Exception {

		LoginRequest loginRequest = Json.deserialize(LoginRequest.class, encryptedJson);

		try {
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							loginRequest.getUsername(),
							loginRequest.getPassword()));

			UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();

			// Block JKRP & NGDRS roles
			boolean isBlockedRole = authentication.getAuthorities().stream()
					.map(a -> a.getAuthority())
					.anyMatch(role -> role.equals(ERole.ROLE_JKRP.name()) ||
							role.equals(ERole.ROLE_NGDRS.name()) ||
							role.equals(ERole.ROLE_BHUNAKSHA.name()));

			if (isBlockedRole) {
				return ResponseEntity
						.status(HttpStatus.FORBIDDEN)
						.body("Your role is not permitted to login here.");
			}

			if (!user.isActive()) {
				AdministratorDetails admin = administratorDetailsRepository.findByIsActiveTrue()
						.orElseThrow(() -> new Exception("No active administrator found"));

				String adminDetails = String.format("Contact No: %s", admin.getContact());

				return ResponseEntity
						.status(HttpStatus.FORBIDDEN)
						.body(String.format("Your account is disabled. Please contact the administrator. %s",
								adminDetails));
			}

			return ResponseEntity.ok("Valid");

		} catch (BadCredentialsException e) {
			// Audit log for login failure
			AuditEvent auditEvent = auditService.loginFailureLog(httpReq);
			auditService.publish(auditEvent);

			return ResponseEntity
					.status(HttpStatus.UNAUTHORIZED)
					.body("Invalid credentials");
		}
	}

	@PostMapping("/verify-captcha")
	public ResponseEntity<?> verifyCaptcha(@RequestBody String req, HttpServletRequest httpReq) throws Exception {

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
		// System.out.println("[OTP] sent to user: " + otp);

		try {
			userService.sendOtp(username, otp);
			// Audit Log for OTP sent
			Optional<User> userOpt = userRepository.findByUsername(username);
			if (userOpt.isPresent()) {
				Long userId = userOpt.get().getId();
				auditService.publish(auditService.otpSentLog(userId, otp, httpReq));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return ResponseEntity.ok("CAPTCHA Verified");
	}

	@PostMapping("/resend-otp")
	public ResponseEntity<?> resendOtp(@RequestBody String req, HttpServletRequest httpReq) throws Exception {
		JsonNode json = Json.deserialize(JsonNode.class, req);
		String username = json.get("username").asText();

		// Check if user exists (optional safety)
		userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		String otp = ("dev".equals(activeProfile) || "staging".equals(activeProfile))
				? "123456"
				: String.format("%06d", new Random().nextInt(999999));

		redisService.setValue("otp:" + username, otp, 3, TimeUnit.MINUTES);
		// System.out.println("[OTP] resent to user: " + otp);

		try {
			userService.sendOtp(username, otp);
			// Audit Log for OTP sent
			Optional<User> userOpt = userRepository.findByUsername(username);
			if (userOpt.isPresent()) {
				Long userId = userOpt.get().getId();
				auditService.publish(auditService.otpResendLog(userId, otp, httpReq));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return ResponseEntity.ok("OTP resent");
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

	@GetMapping(value = "/download-logs", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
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

	@PostMapping("/get-all-documents")
	public ResponseEntity<List<Map>> getAllDocuments(@RequestBody Map<String, Object> body) throws Exception {
		try {
			String index = body.get("index").toString();
			int batchSize = body.getOrDefault("batchSize", 100) instanceof Number
					? ((Number) body.get("batchSize")).intValue()
					: 1000;

			List<Map> docs = elasticService.getAllDocumentsScroll(index, Map.class, batchSize);
			return ResponseEntity.ok(docs);

		} catch (IOException ex) {
			ex.printStackTrace();
			return ResponseEntity.badRequest().body(null);
		}
	}

	@PostMapping("/generate-token")
	@RateLimited(key = "generateToken", perUser = false, perIp = true)
	@Auditable(action = AuditAction.LOGIN, entityType = "User")
	public ResponseEntity<LoginResponse> generateToken(
			@Valid @RequestBody LoginRequest loginRequest,
			HttpServletRequest request) {

		// 1️⃣ Validate required headers
		String clientType = request.getHeader("X-Client-Type");
		String clientKey = request.getHeader("X-Client-Key");

		if (clientKey == null || clientType == null) {
			return ResponseEntity
					.status(HttpStatus.BAD_REQUEST)
					.body(new LoginResponse(null, "MISSING_CLIENT_HEADERS"));
		}

		UUID clientUuid = UUID.fromString(clientKey);

		// 2️⃣ Authenticate user
		Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							loginRequest.getUsername(),
							loginRequest.getPassword()));
		} catch (AuthenticationException ex) {
			auditService.publish(auditService.loginFailureLog(request));
			return ResponseEntity
					.status(HttpStatus.UNAUTHORIZED)
					.body(new LoginResponse(null, "INVALID_CREDENTIALS"));
		}

		// 3️⃣ Role check (ONLY JKRP & NGDRS & BHUNAKSHA)
		boolean isAllowed = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.anyMatch(role -> role.equals(ERole.ROLE_JKRP.name()) ||
						role.equals(ERole.ROLE_NGDRS.name()) ||
						role.equals(ERole.ROLE_BHUNAKSHA.name()));

		if (!isAllowed) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new LoginResponse(null, "ROLE_NOT_ALLOWED"));
		}

		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

		// 4️⃣ Validate client UUID against DB & authenticated user
		if (!userDetails.getUuid().equals(clientUuid)) {
			return ResponseEntity
					.status(HttpStatus.FORBIDDEN)
					.body(new LoginResponse(null, "CLIENT_ID_MISMATCH"));
		}

		SecurityContextHolder.getContext().setAuthentication(authentication);

		// 5️⃣ Generate JWT
		String jwtToken = jwtUtils.generateTokenFromUuid(
				userDetails.getUuid(),
				userDetails.getAuthorities());

		return ResponseEntity.ok(
				new LoginResponse(jwtToken, "SUCCESS"));
	}

}
