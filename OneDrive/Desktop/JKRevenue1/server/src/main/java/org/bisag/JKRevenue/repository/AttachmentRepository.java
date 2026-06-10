package org.bisag.JKRevenue.repository;

import org.bisag.JKRevenue.models.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
}