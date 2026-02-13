package com.saathisquare.complaintservice.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record CommentResponse(
        UUID commentId,
        String content,
        UUID commentedBy,
        String commentedByName,
        Boolean isInternal,
        LocalDateTime createdAt
) {
}

