package org.bisag.JKRevenue.utils;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.Timestamp;
import java.time.YearMonth;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Component
public class FileUtil {

    @Value("${mediaPath}")
    private String mediaPath;

    @Value("${file.upload.max-size}")
    private long MAX_FILE_SIZE;

    @Value("${file.upload.max-zip-size}")
    private long MAX_ZIP_TOTAL_SIZE;

    @Value("${file.upload.max-zip-entry-count}")
    private int MAX_ZIP_ENTRY_COUNT;

    private static final Set<String> EXTENSION_WHITELIST = Set.of("pdf", "docx", "doc", "jpg", "jpeg", "png", "xlsx",
            "csv");
    private static final Set<String> EXTENSION_BLACKLIST = Set.of("exe", "sh", "bat", "js", "php");

    private static final Tika tika = new Tika();

    private static final Map<String, byte[]> MAGIC_NUMBERS = Map.ofEntries(
            Map.entry("pdf", new byte[] { 0x25, 0x50, 0x44, 0x46 }), // %PDF
            Map.entry("jpg", new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF }), // JPEG
            Map.entry("jpeg", new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF }),
            Map.entry("png", new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47 }), // PNG
            Map.entry("docx", new byte[] { 0x50, 0x4B, 0x03, 0x04 }), // ZIP-based format
            Map.entry("doc", new byte[] { (byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0 }), // Legacy DOC
            Map.entry("zip", new byte[] { 0x50, 0x4B, 0x03, 0x04 }) // ZIP
    );

    private boolean validateMagicNumber(MultipartFile file, String extension) throws IOException {
        byte[] fileBytes = file.getBytes();
        byte[] expectedMagic = MAGIC_NUMBERS.get(extension.toLowerCase());

        if (expectedMagic == null || fileBytes.length < expectedMagic.length) {
            return false;
        }

        for (int i = 0; i < expectedMagic.length; i++) {
            if (fileBytes[i] != expectedMagic[i]) {
                return false;
            }
        }

        return true;
    }

    private boolean validateMimeType(MultipartFile file, String expectedExt) throws IOException {

        String detectedMime = tika.detect(file.getBytes());

        Map<String, String> mimeMap = Map.of(
                "pdf", "application/pdf",
                "jpg", "image/jpeg",
                "jpeg", "image/jpeg",
                "png", "image/png",
                "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                "doc", "application/msword",
                "zip", "application/zip");

        String expectedMime = mimeMap.get(expectedExt.toLowerCase());
        return expectedMime != null && detectedMime.equals(expectedMime);
    }

    private boolean containsMaliciousPatterns(MultipartFile file) throws IOException {

        String content = new String(file.getBytes(), StandardCharsets.ISO_8859_1);

        List<Pattern> suspiciousPatterns = List.of(
                Pattern.compile("<\\s*script.*?>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL),
                Pattern.compile("<\\s*/\\s*script\\s*>", Pattern.CASE_INSENSITIVE),
                Pattern.compile("eval\\s*\\(", Pattern.CASE_INSENSITIVE),
                Pattern.compile("base64\\s*,?", Pattern.CASE_INSENSITIVE),
                Pattern.compile("data:[^;]+;base64,", Pattern.CASE_INSENSITIVE),
                Pattern.compile("<\\?php", Pattern.CASE_INSENSITIVE),
                Pattern.compile("shell_exec\\s*\\(", Pattern.CASE_INSENSITIVE),
                Pattern.compile("exec\\s*\\(", Pattern.CASE_INSENSITIVE),
                Pattern.compile("passthru\\s*\\(", Pattern.CASE_INSENSITIVE),
                Pattern.compile("system\\s*\\(", Pattern.CASE_INSENSITIVE),
                Pattern.compile("cmd\\.exe", Pattern.CASE_INSENSITIVE),
                Pattern.compile("powershell\\s+", Pattern.CASE_INSENSITIVE),
                Pattern.compile("onerror\\s*=", Pattern.CASE_INSENSITIVE),
                Pattern.compile("onload\\s*=", Pattern.CASE_INSENSITIVE),
                Pattern.compile("document\\.cookie", Pattern.CASE_INSENSITIVE),
                Pattern.compile("document\\.write", Pattern.CASE_INSENSITIVE),
                Pattern.compile("innerHTML\\s*=", Pattern.CASE_INSENSITIVE),
                Pattern.compile("new\\s+Function\\s*\\(", Pattern.CASE_INSENSITIVE),
                Pattern.compile("wget\\s+", Pattern.CASE_INSENSITIVE),
                Pattern.compile("curl\\s+", Pattern.CASE_INSENSITIVE),
                Pattern.compile("netcat\\s+", Pattern.CASE_INSENSITIVE),
                Pattern.compile("ncat\\s+", Pattern.CASE_INSENSITIVE),
                Pattern.compile("nc\\s+", Pattern.CASE_INSENSITIVE));

        for (Pattern pattern : suspiciousPatterns) {
            if (pattern.matcher(content).find()) {
                return true;
            }
        }

        return false;
    }

    private boolean isZipBomb(MultipartFile file) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry;
            int entryCount = 0;
            long totalSize = 0;

            while ((entry = zip.getNextEntry()) != null) {
                if (++entryCount > MAX_ZIP_ENTRY_COUNT)
                    return true;
                long size = entry.getSize();
                if (size > 100 * 1024 * 1024)
                    return true;
                totalSize += size;
                if (totalSize > MAX_ZIP_TOTAL_SIZE)
                    return true;
            }

            return false;
        } catch (IOException e) {
            return true;
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null)
            return "unnamed";
        return filename.replaceAll("[^a-zA-Z0-9\\.\\-\\_]", "_");
    }

    private boolean isDocument(String extension) {
        return Set.of("pdf", "doc", "docx").contains(extension.toLowerCase());
    }

    private String getExtension(String filename) {
        int i = filename.lastIndexOf('.');
        return (i >= 0) ? filename.substring(i + 1).toLowerCase() : "";
    }

    /**
     * Main entry to securely upload and store a file after multi-level validations.
     */

    public Map<String, Object> uploadSecureFile(MultipartFile file, Long creatorId) throws Exception {

        Map<String, Object> response = new HashMap<>();

        try {

            if (file == null || file.isEmpty()) {
                response.put("success", false);
                response.put("error", "File is empty.");
                return response;
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                response.put("success", false);
                response.put("error", "File exceeds maximum allowed size.");
                return response;
            }

            String originalFileName = sanitizeFilename(file.getOriginalFilename());
            String extension = getExtension(originalFileName);

            if (EXTENSION_BLACKLIST.contains(extension.toLowerCase())) {
                alertAdmin(originalFileName, creatorId, "Blacklisted extension");
                response.put("success", false);
                response.put("error", "Prohibited file type.");
                return response;
            }

            if (!EXTENSION_WHITELIST.contains(extension.toLowerCase())) {
                alertAdmin(originalFileName, creatorId, "Extension not in whitelist");
                response.put("success", false);
                response.put("error", "Unsupported file extension.");
                return response;
            }

            if (!validateMimeType(file, extension)) {
                alertAdmin(originalFileName, creatorId, "MIME mismatch");
                response.put("success", false);
                response.put("error", "MIME type doesn't match the file extension.");
                return response;
            }

            if (!validateMagicNumber(file, extension)) {
                alertAdmin(originalFileName, creatorId, "Magic number mismatch");
                response.put("success", false);
                response.put("error", "File content doesn't match expected signature.");
                return response;
            }

            if (containsMaliciousPatterns(file)) {
                alertAdmin(originalFileName, creatorId, "Malicious content pattern");
                response.put("success", false);
                response.put("error", "Malicious content detected.");
                return response;
            }

            if (extension.equalsIgnoreCase("zip") && isZipBomb(file)) {
                alertAdmin(originalFileName, creatorId, "ZIP bomb detected");
                response.put("success", false);
                response.put("error", "Compressed file structure unsafe.");
                return response;
            }

            String savedPath = saveFile(file, creatorId, extension, originalFileName);
            response.put("success", true);
            response.put("filePath", savedPath);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }

        return response;

    }

    private String saveFile(MultipartFile file, Long creatorId, String extension, String originalName)
            throws IOException {
        String yearMonthDir = YearMonth.now().toString();
        String suffix = isDocument(extension) ? "documents" : "images";

        Path dir = Paths.get(mediaPath, "uploads", yearMonthDir, String.valueOf(creatorId), suffix);
        Files.createDirectories(dir);

        String timestamp = new Timestamp(System.currentTimeMillis()).toString().replaceAll("[-:.\\s]", "_");
        String uniqueName = timestamp + "_" + UUID.randomUUID() + "." + extension;

        Path fullPath = dir.resolve(uniqueName);

        try (BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(fullPath.toFile()))) {
            stream.write(file.getBytes());
        }

        return fullPath.toString();
    }

    public void alertAdmin(String fileName, Long userId, String reason) {
        System.err.println(
                "[ALERT] Suspicious file from user: " + userId + " | File: " + fileName + " | Reason: " + reason);
        // Extend this to send email/log to DB/SMS/Slack/etc.
    }

}
