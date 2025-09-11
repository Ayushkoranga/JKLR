package org.bisag.JKRevenue.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.bisag.JKRevenue.models.Attachment;
import org.bisag.JKRevenue.models.Notification;
import org.bisag.JKRevenue.payload.request.NotificationRequest;
import org.bisag.JKRevenue.repository.AttachmentRepository;
import org.bisag.JKRevenue.repository.NotificationRepository;
import org.bisag.JKRevenue.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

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
    public String createNotifications(JsonNode req, MultipartFile file, Long creatorId) throws Exception {
        int successCount = 0;
        String savedPath = null;

        // Upload the file once, before looping
        if (file != null && !file.isEmpty()) {
            savedPath = fileUtil.uploadSecureFile(file, creatorId);
        }

        for (JsonNode node : req) {
            try {
                NotificationRequest request = objectMapper.treeToValue(node, NotificationRequest.class);

                Notification notification = new Notification();
                notification.setTitle(request.getTitle());
                notification.setMessage(request.getMessage());
                notification.setType(request.getType());
                notification.setCategory(request.getCategory());
                notification.setChannel(request.getChannel());
                notification.setCreatorId(creatorId);
                notification.setRecipientId(request.getRecipientId());
                notification.setExpiryAt(request.getExpiryAt());
                notification.setScheduledAt(request.getScheduledAt());
                notification.setCreatedAt(LocalDateTime.now());

                Notification savedNotification = notificationRepository.save(notification);
                successCount++;

                // Attach the uploaded file to each notification
                if (savedPath != null) {
                    Attachment attachment = new Attachment();
                    attachment.setFileName(file.getOriginalFilename());
                    attachment.setFileType(file.getContentType());
                    attachment.setFileSize(file.getSize());
                    attachment.setUploadedAt(LocalDateTime.now());
                    attachment.setCreatorId(creatorId);
                    attachment.setReferenceId(savedNotification.getId());
                    attachment.setReferenceType("NOTIFICATION");
                    attachment.setFileUrl(savedPath);

                    attachmentRepository.save(attachment);
                }

            } catch (Exception e) {
                System.err.println("Failed to process entry: " + node);
                e.printStackTrace();
            }
        }

        return successCount + " notification(s) created successfully.";
    }

}
