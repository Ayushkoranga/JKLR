package org.bisag.JKRevenue.controllers;

import java.io.InputStream;

import org.apache.commons.io.IOUtils;
import org.bisag.JKRevenue.crypto.Crypto;
import org.bisag.JKRevenue.services.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/files")
public class FilesController {

  @Value("${mediaPath}")
  String fileServerPath;

  @Autowired
  FileService fileService;

  @Autowired Crypto crypto;

  @GetMapping("/load-file-by-path")
  public void getPhotoByPath(@RequestParam String path, HttpServletResponse response)
      throws Exception {
    if (StringUtils.isBlank(path)) {
      throw new Exception("Invalid path.");
    }
    try {
      String newPath = path.replaceAll("-", "/").replaceAll(" ", "+");
      String decryptedPath = crypto.decrypt(newPath);
      if (StringUtils.isBlank(decryptedPath)
          || !decryptedPath.startsWith(fileServerPath)) {
        throw new Exception("Invalid path.");
      }
      String extension = decryptedPath.substring(decryptedPath.lastIndexOf(".") + 1);
      String contentType = null;
      if (extension.equals("mp4")) {
        contentType = "video/" + extension;
      } else if (extension.equals("png") || extension.equals("jpg")
          || extension.equals("jpeg")) {
        contentType = "image/" + extension;
      } else if (extension.equals("pdf")) {
        contentType = "application/" + extension;
      }
      response.setStatus(200);
      response.setContentType(contentType);
      try (InputStream inputStream = fileService.downloadFile(decryptedPath)) {
        IOUtils.copy(inputStream, response.getOutputStream());
      }
    } catch (Exception ex) {
      System.err.println("Caught error in load-file-by-path: " + ex.getMessage());
      // ex.printStackTrace();
      // System.err.println("--- x ---");
      throw new Exception("Requested resource not found.");
    }
  }


}
