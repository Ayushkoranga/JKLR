package org.bisag.JKRevenue.controllers;

import java.util.List;
import java.util.Map;

import org.bisag.JKRevenue.DTO.FileItem;
import org.bisag.JKRevenue.services.FileExplorerService;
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
@RequestMapping("/api/file/v1")
public class FileExplorerController {

    @Autowired
    Console console;

    @Autowired
    FileExplorerService fileExplorerService;

    @GetMapping
    public List<FileItem> getRootContents() {
        return fileExplorerService.getDirectoryContents("");
    }

    @GetMapping("/path")
    public List<FileItem> getContents(@RequestParam String path) {
        return fileExplorerService.getDirectoryContents(path);
    }

    @PostMapping("/path")
    public ResponseEntity<String> getContentsByPath(@RequestBody String req) throws Exception {
        try {
            JsonNode json = Json.deserialize(JsonNode.class, req);

            // System.out.println("CBP: " + json);

            // Map<String, Object> res = fileExplorerService.getDirectoryContents(json);
            Map<String, Object> res = null;
            return ResponseEntity.ok(Json.serialize(res));
        } catch (Exception ex) {
            return ResponseEntity.badRequest().body(Json.serialize("Error getting contents"));
        }
    }

}
