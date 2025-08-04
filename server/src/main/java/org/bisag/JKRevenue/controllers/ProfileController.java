package org.bisag.JKRevenue.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.bisag.JKRevenue.payload.response.MessageResponse;
import org.bisag.JKRevenue.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired
    UserService userService;

    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(@RequestBody String request) throws Exception {
        try {
            userService.changePassword(request);
            return ResponseEntity.ok().body(new MessageResponse("Password changed successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/delete-account")
    public ResponseEntity<MessageResponse> deleteAccount(@RequestBody String request) throws Exception {
        try {
            userService.deleteAccount();
            return ResponseEntity.ok().body(new MessageResponse("Account deleted successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

}
