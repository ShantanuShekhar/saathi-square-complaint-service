package com.saathisquare.complaintservice.dto.request;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CreateComplaintRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must not exceed 200 characters")
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Category is required")
        ComplaintCategory category,

        ComplaintPriority priority,

        @NotNull(message = "Society ID is required")
        UUID societyId,

        UUID flatId,

        String location,

        String contactPhone,

        LocalDateTime estimatedResolutionDate,

        List<String> attachmentUrls // URLs of uploaded files
) {
    public CreateComplaintRequest {
        if (priority == null) {
            priority = ComplaintPriority.MEDIUM;
        }
    }
}

