package org.bisag.JKRevenue.utils;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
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

    // private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB
    private static final long MAX_FILE_SIZE = 2L * 1024 * 1024 * 1024; // 2 GB
    private static final long MAX_ZIP_TOTAL_SIZE = 500 * 1024 * 1024; // 500 MB
    private static final int MAX_ZIP_ENTRY_COUNT = 1000;

    private static final Set<String> EXTENSION_WHITELIST = Set.of("pdf", "docx", "doc", "jpg", "jpeg", "png", "zip");
    private static final Set<String> EXTENSION_BLACKLIST = Set.of("exe", "sh", "bat", "js", "php");

    private static final Set<String> SAFE_HASHES = Set.of(
            "9e107d9d372bb6826bd81d3542a419d6" // Example
    );

    private static final Tika tika = new Tika();

    /**
     * Main entry to securely upload and store a file after multi-level validations.
     */
    public String uploadSecureFile(MultipartFile file, Long creatorId) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File exceeds maximum size (10 MB).");
        }

        String originalFileName = sanitizeFilename(file.getOriginalFilename());
        String extension = getExtension(originalFileName);

        if (EXTENSION_BLACKLIST.contains(extension.toLowerCase())) {
            quarantineFile(file, creatorId);
            alertAdmin(originalFileName, creatorId, "Blacklisted extension");
            throw new SecurityException("Prohibited file type.");
        }

        if (!EXTENSION_WHITELIST.contains(extension.toLowerCase())) {
            quarantineFile(file, creatorId);
            alertAdmin(originalFileName, creatorId, "Extension not in whitelist");
            throw new SecurityException("Unsupported file extension.");
        }

        if (!validateMimeType(file, extension)) {
            quarantineFile(file, creatorId);
            alertAdmin(originalFileName, creatorId, "MIME mismatch");
            throw new SecurityException("MIME type doesn't match the extension.");
        }

        if (containsMaliciousPatterns(file)) {
            quarantineFile(file, creatorId);
            alertAdmin(originalFileName, creatorId, "Malicious content pattern");
            throw new SecurityException("Malicious content detected.");
        }

        if (extension.equalsIgnoreCase("zip") && isZipBomb(file)) {
            quarantineFile(file, creatorId);
            alertAdmin(originalFileName, creatorId, "ZIP bomb detected");
            throw new SecurityException("Compressed file structure unsafe.");
        }

        // if (!isFileSafeByHash(file)) {
        //     alertAdmin(originalFileName, creatorId, "File hash not whitelisted");
        // }

        return saveFile(file, creatorId, extension, originalFileName);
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

    @SuppressWarnings("unused")
    private boolean isFileSafeByHash(MultipartFile file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(file.getBytes());
        String md5 = HexFormat.of().formatHex(digest);
        return SAFE_HASHES.contains(md5);
    }

    private boolean containsMaliciousPatterns(MultipartFile file) throws IOException {
        String content = new String(file.getBytes());

        // Very basic malicious content check
        return Pattern.compile("<script>|eval\\(|base64,", Pattern.CASE_INSENSITIVE).matcher(content).find();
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

    public String quarantineFile(MultipartFile file, Long creatorId) throws Exception {
        Path quarantineDir = Paths.get(mediaPath, "quarantine", String.valueOf(creatorId));
        Files.createDirectories(quarantineDir);

        String fileName = "quarantine_" + UUID.randomUUID() + "_" + sanitizeFilename(file.getOriginalFilename());
        Path path = quarantineDir.resolve(fileName);

        try (BufferedOutputStream stream = new BufferedOutputStream(new FileOutputStream(path.toFile()))) {
            stream.write(file.getBytes());
        }

        return path.toString();
    }

    public void alertAdmin(String fileName, Long userId, String reason) {
        System.err.println(
                "[ALERT] Suspicious file from user: " + userId + " | File: " + fileName + " | Reason: " + reason);
        // Extend this to send email/log to DB/SMS/Slack/etc.
    }
}
