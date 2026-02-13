package com.saathisquare.residentservice.dto.response;

import com.saathisquare.residentservice.enums.RelationshipType;
import com.saathisquare.residentservice.enums.ResidentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ResidentResponse(
        UUID residentId,
        UUID userId,
        UUID societyId,
        UUID flatId,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phoneNumber,
        String alternatePhone,
        LocalDate dateOfBirth,
        RelationshipType relationshipType,
        ResidentStatus status,
        String emergencyContactName,
        String emergencyContactPhone,
        String profileImageUrl,
        String occupation,
        String vehicleDetails,
        LocalDate moveInDate,
        LocalDate moveOutDate,
        Boolean isPrimaryResident,
        String verificationStatus,
        String verificationNotes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

