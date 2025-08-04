package org.bisag.JKRevenue.services;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.models.Application;
import org.bisag.JKRevenue.models.User;
import org.bisag.JKRevenue.repository.ApplicationRepository;
import org.bisag.JKRevenue.repository.UserRepository;
import org.bisag.JKRevenue.services.FileValidation.ImageValidationService;
import org.bisag.JKRevenue.utils.Json;
import org.bisag.JKRevenue.utils.Utility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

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
    ApplicationRepository applicationRepository;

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

    private static final Random RANDOM = new Random();
    private static int IMAGE_WIDTH = 0;
    private static int IMAGE_HEIGHT = 0;
    private static final Font FONT = new Font("JetBrains Mono", Font.BOLD | Font.ITALIC, 48);
    public static final Color TEXT_COLOR_LIGHT = new Color(255, 255, 255);
    public static final Color TEXT_COLOR_DARK = new Color(54, 64, 79);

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

    public List<String> getStates() {
        try {
            // get all states from the database
            List<String> states = template.queryForList("select distinct state from state_master order by state ASC",
                    String.class);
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

    public Map<String, Object> postApplied(String username) throws Exception {

        User user = getCurrentUser(username);

        if (user == null) {
            throw new Exception("User not found.");
        }

        Application application = applicationRepository.findByUser(user);

        Map<String, Object> res = new HashMap<>();

        res.put("hasApplied", application != null ? true : false);
        res.put("status", application.getStatus());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM, yyyy");
        res.put("applicationDate", application.getCreatedAt().format(formatter));

        return res;

    }

    public Map<String, Object> getRegisteredUsers(JsonNode json) {
        Map<String, Object> response = new HashMap<>();
        try {
            int page = json.has("page") ? json.get("page").asInt() : 0;
            int size = json.has("size") ? json.get("size").asInt() : 10;
            int draw = json.has("draw") ? json.get("draw").asInt() : 1;
            String search = json.has("search") ? json.get("search").asText() : "";
            String status = json.has("status") ? json.get("status").asText() : "";

            List<String> statusList = Arrays.stream(status.split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());

            String sortDirection = json.get("sortDirection").asText();
            String sortField = json.get("sortField").asText();
            PageRequest pageable = PageRequest.of(page, size,
                    Sort.by(Sort.Direction.fromString(sortDirection), sortField));
            boolean checkEmpty = status.isBlank();
            Page<User> result = userRepository.findAllUsers(search, checkEmpty, pageable);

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


}
