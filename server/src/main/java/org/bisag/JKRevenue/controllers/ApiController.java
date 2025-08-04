package org.bisag.JKRevenue.controllers;

import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.bisag.JKRevenue.services.UserService;
import org.bisag.JKRevenue.utils.Json;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

    @Autowired
    private UserService userService;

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

}
