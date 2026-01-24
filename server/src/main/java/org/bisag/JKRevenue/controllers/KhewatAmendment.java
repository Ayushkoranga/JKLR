package org.bisag.JKRevenue.controllers;

import java.security.Principal;

import org.bisag.JKRevenue.DTO.CreateKhewatRequest;
import org.bisag.JKRevenue.models.jamabandi.JmKhewatDetail;
import org.bisag.JKRevenue.services.KhewatAmendmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/api/khewat-amendment")
@AllArgsConstructor
public class KhewatAmendment {

    KhewatAmendmentService khewatAmendmentService;

    // @PostMapping("/create-khewat")
    // public ResponseEntity<?> createKhewat(@RequestBody CreateKhewatRequest request, Principal principal) {
    //     JmKhewatDetail saved = khewatAmendmentService.createKhewat(request);
    //     return ResponseEntity.ok(saved);
    // }




    
}
