package com.saathisquare.complaintservice.dto.request;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UpdateComplaintRequest(
        String title,
        String description,
        ComplaintCategory category,
        ComplaintPriority priority,
        ComplaintStatus status,
        UUID assignedTo,
        UUID flatId,
        String location,
        String contactPhone,
        String resolutionNotes,
        LocalDateTime estimatedResolutionDate,
        LocalDateTime resolvedAt,
        List<String> attachmentUrls
) {
}

