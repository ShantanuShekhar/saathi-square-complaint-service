package com.saathisquare.complaintservice.dto.request;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateCommentRequest(
        @NotBlank(message = "Content is required")
        String content,
        Boolean isInternal
) {
    public CreateCommentRequest {
        if (isInternal == null) {
            isInternal = false;
        }
    }
}

