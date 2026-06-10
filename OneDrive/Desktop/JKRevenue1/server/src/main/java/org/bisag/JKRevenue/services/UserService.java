package org.bisag.JKRevenue.services;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.DTO.UserDto;
import org.bisag.JKRevenue.DTO.UserFilterDTO;
import org.bisag.JKRevenue.audit.AuditEvent;
import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.models.AssignedVillage;
import org.bisag.JKRevenue.models.RegOTP;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.payload.request.UpdateProfileRequest;
import org.bisag.JKRevenue.payload.response.MessageResponse;
import org.bisag.JKRevenue.repository.AssignedVillageRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.security.services.UserDetailsImpl;
import org.bisag.JKRevenue.services.FileValidation.ImageValidationService;
import org.bisag.JKRevenue.utils.Json;
import org.bisag.JKRevenue.utils.SendMail;
import org.bisag.JKRevenue.utils.Utility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.mail.internet.InternetAddress;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

@Service
public class UserService {

    @Value("${mediaPath}")
    private String mediaPath;

    @Autowired
    UserRepository userRepository;

    @Autowired
    ImageValidationService imageValidationService;

    @Autowired
    FileService fileService;

    @Autowired
    Utility utility;

    @Autowired
    Crypto crypto;

    @Autowired
    JdbcTemplate template;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    private SendMail sendMail;

    @Autowired
    private AuditService auditService;

    @Autowired
    AssignedVillageRepository assignedVillageRepository;

    private static final Random RANDOM = new Random();
    private static int IMAGE_WIDTH = 0;
    private static int IMAGE_HEIGHT = 0;
    private static final Font FONT = new Font("JetBrains Mono", Font.BOLD | Font.ITALIC, 48);
    public static final Color TEXT_COLOR_LIGHT = new Color(255, 255, 255);
    public static final Color TEXT_COLOR_DARK = new Color(54, 64, 79);

    public BufferedImage makeCaptchaImage(String captcha, Color textColor) {
        var image = new BufferedImage(IMAGE_WIDTH, IMAGE_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_GASP);
        graphics.setComposite(AlphaComposite.Clear);
        graphics.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
        graphics.setComposite(AlphaComposite.Src);
        graphics.setFont(FONT);
        graphics.setColor(textColor);
        FontMetrics metrics = graphics.getFontMetrics(FONT);
        int totalTextWidth = 0;
        for (int i = 0; i < captcha.length(); ++i) {
            totalTextWidth += metrics.charWidth(captcha.charAt(i)) + 4;
        }
        int x = (IMAGE_WIDTH - totalTextWidth) / 2;
        int y = (IMAGE_HEIGHT - 20) / 3 + metrics.getHeight() / 2;
        for (int i = 0; i < captcha.length(); ++i) {
            char c = captcha.charAt(i);
            double theta = RANDOM.nextDouble() * 0.6 - 0.2;
            graphics.rotate(theta, x + metrics.charWidth(c) / 2.0, y);
            graphics.setColor(textColor);
            graphics.drawString(String.valueOf(c), x, y);
            x += metrics.charWidth(c) + 5;
            graphics.rotate(-theta, x - metrics.charWidth(c) / 2.0, y);
        }
        graphics.dispose();
        return image;
    }

    static {
        var image = new BufferedImage(400, 400, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_GASP);
        graphics.setFont(FONT);
        graphics.setColor(TEXT_COLOR_LIGHT);
        FontMetrics metrics = graphics.getFontMetrics(FONT);
        var width = metrics.stringWidth("WWWWWW");
        IMAGE_WIDTH = (width) + ((int) Math.ceil(width / 3d));
        IMAGE_HEIGHT = metrics.getHeight() + 12;
        graphics.dispose();
        image.flush();
    }

    public String uploadProfileImage(MultipartFile file, String data) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, data);

            String username = json.get("username").asText();

            imageValidationService.validateImage(file);
            String uniqueNumber = utility.generateUniqueNumber();

            String imagePath = mediaPath + File.separator + "ProfileImages" + File.separator + uniqueNumber
                    + File.separator;

            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));

            fileService.uploadFile(imagePath, uniqueNumber + extension, file);
            String imagePathForUser = imagePath + File.separator + uniqueNumber + extension;
            // save this image path for the username
            User user = userRepository.findByUsername(username).orElse(null);

            if (user != null) {
                user.setProfileimage(imagePathForUser);
                userRepository.save(user);
            }

            return crypto.encrypt(imagePathForUser);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Error uploading image");
        }
    }

    public String changePassword(String request) {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, request);
            String username = json.get("username").asText();
            String password = json.get("currentPassword").asText();
            String newPassword = json.get("newPassword").asText();
            String confirmPassword = json.get("confirmPassword").asText();
            if (!newPassword.equals(confirmPassword)) {
                throw new RuntimeException("New password and confirm password do not match");
            }
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                throw new RuntimeException("User not found");
            }
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new RuntimeException("Incorrect current password");
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return "Password changed successfully";
        } catch (Exception ex) {
            throw new RuntimeException("Error changing password");
        }

    }

    public void deleteAccount() {

    }

    public List<User> getDsirticts() {
        try {
            // get all states from the database

            List<User> states = userRepository.findAll();
            return states;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting states");
        }
    }

    public List<String> getDistricts(String state) {
        try {
            // get all districts from the database
            List<String> districts = template.queryForList(
                    "select distinct district from state_master where state = ? order by district ASC", String.class,
                    state);
            return districts;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public List<String> getCities(String state, String district) {
        try {
            // get all districts from the database
            List<String> cities = template.queryForList(
                    "select distinct subdistrict from state_master where state = ? and district = ? order by subdistrict ASC",
                    String.class,
                    state, district);
            return cities;
        } catch (Exception ex) {
            throw new RuntimeException("Error getting districts");
        }
    }

    public User getCurrentUser(String username) throws Exception {

        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            throw new Exception("User not found.");
        }
        return user;
    }

    public Map<String, Object> getRegisteredUsers(JsonNode json) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            JsonNode filterNode = json.has("filter") ? json.get("filter") : null;
            UserFilterDTO filter = new ObjectMapper().treeToValue(filterNode, UserFilterDTO.class);

            // Roles Filter
            List<String> roles = (filter == null || filter.getRole() == null)
                    ? Collections.emptyList()
                    : filter.getRole();

            // isActive Filter
            List<Boolean> isActive = (filter == null || filter.getIsactive() == null)
                    ? Collections.emptyList()
                    : filter.getIsactive();


            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));

            boolean isMasterAdmin = false;
            boolean isSuperAdmin = false;
            boolean isDistrictAdmin = false;
            boolean isStateAdmin = false;
            Long districtId = null;
            // Long tehsilId = null;

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            UserDetailsImpl user = (UserDetailsImpl) auth.getPrincipal();

            for (GrantedAuthority authority : auth.getAuthorities()) {
                switch (authority.getAuthority()) {
                    case "ROLE_MASTER_ADMIN":
                        isMasterAdmin = true;
                        break;

                    case "ROLE_SUPER_ADMIN":
                        isSuperAdmin = true;
                        break;

                    case "ROLE_STATE_ADMIN":
                        isStateAdmin = true;
                        break;

                    case "ROLE_DISTRICT_ADMIN":
                        isDistrictAdmin = true;
                        districtId = userRepository.findById(user.getId()).get().getDistrictId();
                        break;

                    // case "ROLE_TEHSILDAR":
                    // tehsilId = userRepository.findById(user.getId()).get().getTehsilId();
                    // break;

                    default:
                        break;
                }
            }

            Page<UserDto> result = userRepository.findAllUsers(
                    search,
                    roles,
                    isActive,
                    isMasterAdmin,
                    isSuperAdmin,
                    isStateAdmin,
                    isDistrictAdmin,
                    districtId,
                    user.getId(),
                    pageable);

            response.put("draw", draw);
            response.put("data", result.getContent());
            response.put("recordsTotal", result.getTotalElements());
            response.put("recordsFiltered", result.getTotalElements());
            response.put("statusCode", "1");

        } catch (Exception e) {
            response.put("statusCode", "0");
            response.put("result", response);
            e.printStackTrace();
        }
        return response;
    }

    // public void sendOtp(JsonNode json) throws Exception {
    public void sendOtp(String username, String otp) throws Exception {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            throw new Exception("User not found");
        }

        String messageContent = """
                                <p>Dear %s,</p>

                                <p>Your <strong>One-Time Password (OTP)</strong> for verification is:</p>

                                <h2 style="color: #074557;">%s</h2>

                                <p>This OTP is valid for the next 3 minutes.</p>

                                <p>If you did not request this, please ignore this email.</p>

                                <p>Thank you,<br/>
                                <em>JKRevenue Department</em></p>
                """;

        String subject = "Your One-Time Password (OTP) for Verification";

        sendMail.sendMail(subject, new InternetAddress[] { new InternetAddress(user.getEmail()) },
                String.format(messageContent, user.getName().toString(), otp), null);

        // System.out.println(user.getEmail());
        // System.out.println(String.format(messageContent, user.getName().toString(),
        // otp));

        // if user exists in regotp
        // RegOTP regOtp = regOtpRepository.findByContact(username).orElse(null);

        // if (regOtp == null) {
        // regOtp = new RegOTP();
        // regOtp.setContact(username);
        // regOtp.setOtp(otp);
        // regOtp.setMode("EMAIL");
        // regOtpRepository.save(regOtp);
        // System.out.println("[OTP] OTP :: " + otp);

        // sendMail.sendMail(subject, new InternetAddress[] { new
        // InternetAddress(username) },
        // String.format(messageContent, otp), null);
        // } else {
        // // check if it is blocked
        // if (regOtp.isCurrentlyBlocked()) {

        // // check if it is past blockeduntil
        // if (regOtp.getBlockedUntil().isBefore(LocalDateTime.now())) {
        // // unblock he user and set the user otp
        // regOtp.resetAttempts();

        // // send the otp
        // regOtp.setOtp(otp);
        // regOtp.setOtpGeneratedOn(LocalDateTime.now());
        // regOtpRepository.save(regOtp);
        // System.out.println("[OTP] OTP :: " + otp);
        // sendMail.sendMail(subject, new InternetAddress[] { new
        // InternetAddress(username) },
        // String.format(messageContent, otp), null);
        // } else {
        // throw new Exception("Too many attempts. Try again after 15 minutes.");
        // }
        // } else if (regOtp.isMaxAttemptsReached()) {
        // // block the user
        // regOtp.setBlocked(true);
        // // add 15 minutes to LocalDate.now()
        // regOtp.setBlockedUntil(LocalDateTime.now().plusMinutes(15));
        // regOtpRepository.save(regOtp);
        // throw new Exception("Too many attempts. Try again after 15 minutes.");
        // } else {
        // // increase the attempts
        // regOtp.incrementAttempts();
        // // send the otp
        // regOtp.setOtp(otp);
        // regOtpRepository.save(regOtp);
        // System.out.println("[OTP] OTP :: " + otp);
        // sendMail.sendMail(subject, new InternetAddress[] { new
        // InternetAddress(username) },
        // String.format(messageContent, otp), null);
        // }
        // }

    }

    @Transactional
    public void updateUserProfile(UpdateProfileRequest dto, HttpServletRequest httpRequest)
            throws JsonProcessingException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        Optional<User> optionalUser = Optional.ofNullable(userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found.")));

        User user = userRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        boolean isNT = userRepository.isNaibTehsildar(user.getId());

        User beforeUser = new User();
        User afterUser = new User();

        // System.out.println("update profile villageIds :: " + villageIds);

        // Only update fields that are present (PATCH-style)
        if (dto.getFirstname() != null) {
            beforeUser.setFirstname(user.getFirstname());
            user.setFirstname(dto.getFirstname().trim());
            afterUser.setFirstname(dto.getFirstname().trim());
        }

        if (dto.getMiddlename() != null) {
            beforeUser.setMiddlename(user.getMiddlename());
            user.setMiddlename(dto.getMiddlename().trim());
            afterUser.setMiddlename(dto.getMiddlename().trim());
        }

        if (dto.getLastname() != null) {
            beforeUser.setLastname(user.getLastname());
            user.setLastname(dto.getLastname().trim());
            afterUser.setLastname(dto.getLastname().trim());
        }

        if (dto.getEmail() != null) {
            beforeUser.setEmail(user.getEmail());
            user.setEmail(dto.getEmail().trim().toLowerCase());
            afterUser.setEmail(dto.getEmail().trim().toLowerCase());
        }

        if (dto.getMobile() != null) {
            beforeUser.setMobile(user.getMobile());
            user.setMobile(dto.getMobile().trim());
            afterUser.setMobile(dto.getMobile().trim());
        }

        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            beforeUser.setPassword("********");
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            afterUser.setPassword("PASSWORD_CHANGED");
        }

        String beforeVillages = null;
        String afterVillages = null;
        if (isNT && dto.getVillage() != null && !dto.getVillage().isEmpty()) {

            // Create Village Id array
            List<Long> villageIds = dto.getVillage() == null
                    ? Collections.emptyList()
                    : dto.getVillage().stream()
                            .distinct()
                            .sorted()
                            .toList();

            // Get before villages
            beforeVillages = assignedVillageRepository.findAllByUserId(user.getId()).stream()
                    .map(av -> av.getVillageId().toString())
                    .sorted()
                    .collect(Collectors.joining(","));

            // Delete old villages
            assignedVillageRepository.deleteByUserId(user.getId());

            // Create new villages
            Set<AssignedVillage> assignedVillages = villageIds.stream()
                    .map(villageId -> {
                        AssignedVillage av = new AssignedVillage();
                        av.setUserId(user.getId());
                        av.setVillageId(villageId);
                        return av;
                    })
                    .collect(Collectors.toSet());
            assignedVillageRepository.saveAll(assignedVillages);

            // Get after villages
            afterVillages = villageIds.stream()
                    .map(String::valueOf)
                    .sorted()
                    .collect(Collectors.joining(","));
        }

        // isActive
        if (dto.getIsactive() != null) {
            beforeUser.setIsactive(user.getIsactive());
            user.setIsactive(dto.getIsactive());
            afterUser.setIsactive(dto.getIsactive());
        }

        user.setUpdaterId(optionalUser.get().getId());
        user.setProfileUpdated(true);

        userRepository.save(user);

        // Capture the before/after diff and create the audit event
        AuditEvent auditEvent = auditService.captureBeforeAfterDiff(beforeUser, afterUser, beforeVillages,
                afterVillages, httpRequest);

        // Optionally, publish the audit event (asynchronously or synchronously)
        auditService.publish(auditEvent);
    }

}
