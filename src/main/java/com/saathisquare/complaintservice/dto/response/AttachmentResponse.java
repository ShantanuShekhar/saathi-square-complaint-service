package com.saathisquare.complaintservice.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record AttachmentResponse(
        UUID attachmentId,
        String fileUrl,
        String fileName,
        String fileType,
        Long fileSize
) {
}

