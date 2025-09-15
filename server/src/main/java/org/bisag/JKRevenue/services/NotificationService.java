package org.bisag.JKRevenue.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.bisag.JKRevenue.models.Attachment;
import org.bisag.JKRevenue.models.Notification;
import org.bisag.JKRevenue.models.enums.Attachment.AttachmentReferenceType;
import org.bisag.JKRevenue.payload.request.NotificationRequest;
import org.bisag.JKRevenue.repository.AttachmentRepository;
import org.bisag.JKRevenue.repository.NotificationRepository;
import org.bisag.JKRevenue.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AttachmentRepository attachmentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FileUtil fileUtil;

    @SuppressWarnings("null")
    public Map<String, Object> createNotifications(JsonNode req, MultipartFile file, Long creatorId, UUID uuid)
            throws Exception {
        Map<String, Object> response = new HashMap<>();

        int successCount = 0;
        String savedPath = null;

        Map<String, Object> uploadResult = new HashMap<>();

        // Upload the file once, before looping
        if (file != null && !file.isEmpty()) {
            uploadResult = fileUtil.uploadSecureFile(file, uuid);

            if (!(Boolean) uploadResult.get("success")) {
                // Merge upload result and return immediately
                response.putAll(uploadResult);
                response.put("notificationStatus", "Notification creation skipped due to file upload failure.");
                return response;
            }

            savedPath = (String) uploadResult.get("filePath");
        }

        for (JsonNode node : req) {
            try {
                NotificationRequest request = objectMapper.treeToValue(node, NotificationRequest.class);

                Notification notification = new Notification();
                notification.setTitle(request.getTitle());
                notification.setMessage(request.getMessage());
                notification.setRecipientId(request.getRecipientId());
                notification.setAudience(request.getAudienceType());
                notification.setNotificationType(request.getNotificationType());
                notification.setCategory(request.getCategory());
                notification.setChannel(request.getChannel());
                notification.setExpiryAt(request.getExpiryAt());
                notification.setScheduledAt(request.getScheduledAt());

                notification.setCreatorId(creatorId);
                notification.setCreatedAt(LocalDateTime.now());

                Notification savedNotification = notificationRepository.save(notification);
                successCount++;

                // Attach the uploaded file to each notification
                if (savedPath != null) {
                    Attachment attachment = new Attachment();
                    attachment.setFileName(file.getOriginalFilename());
                    attachment.setFileType(file.getContentType());
                    attachment.setFileSize(file.getSize());
                    attachment.setCreatorId(creatorId);
                    attachment.setReferenceId(savedNotification.getId());
                    attachment.setReferenceType(AttachmentReferenceType.NOTIFICATION);
                    attachment.setFileUrl(savedPath);

                    attachmentRepository.save(attachment);
                }

            } catch (Exception e) {
                System.err.println("Failed to process entry: " + node);
                e.printStackTrace();
            }
        }

        // Add notification result to response
        uploadResult.remove("filePath");
        response.putAll(uploadResult); // in case it’s empty, still works
        response.put("notificationStatus", successCount + " notification(s) created successfully.");

        return response;

    }

}
