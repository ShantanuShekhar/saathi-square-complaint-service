package com.saathisquare.residentservice.dto.request;

import com.saathisquare.residentservice.enums.RelationshipType;
import com.saathisquare.residentservice.enums.ResidentStatus;

import java.util.UUID;

public record ResidentFilterRequest(
        UUID societyId,
        ResidentStatus status,
        RelationshipType relationshipType,
        UUID flatId,
        String searchTerm,
        String verificationStatus,
        int pageNo,
        int pageSize
) {
    public ResidentFilterRequest {
        if (pageNo < 1) pageNo = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;
    }
}

