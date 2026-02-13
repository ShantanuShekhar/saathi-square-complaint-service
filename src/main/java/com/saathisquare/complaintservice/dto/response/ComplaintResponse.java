package com.saathisquare.complaintservice.dto.response;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ComplaintResponse(
        UUID complaintId,
        String ticketNumber,
        String title,
        String description,
        ComplaintCategory category,
        ComplaintPriority priority,
        ComplaintStatus status,
        UUID societyId,
        UUID flatId,
        UUID raisedBy,
        String raisedByName,
        UUID assignedTo,
        String assignedToName,
        LocalDateTime resolvedAt,
        String resolutionNotes,
        LocalDateTime estimatedResolutionDate,
        String location,
        String contactPhone,
        List<AttachmentResponse> attachments,
        List<CommentResponse> comments,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

