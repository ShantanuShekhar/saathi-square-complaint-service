package com.saathisquare.complaintservice.dto.request;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;

import java.util.UUID;

public record ComplaintFilterRequest(
        UUID societyId,
        ComplaintStatus status,
        ComplaintCategory category,
        ComplaintPriority priority,
        UUID assignedTo,
        UUID raisedBy,
        String searchTerm,
        int pageNo,
        int pageSize
) {
    public ComplaintFilterRequest {
        if (pageNo < 1) pageNo = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
    }
}

