package com.saathisquare.residentservice.dto.request;

import com.saathisquare.residentservice.enums.RelationshipType;
import com.saathisquare.residentservice.enums.ResidentStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateResidentRequest(
        UUID flatId,
        String firstName,
        String lastName,
        @Email String email,
        @Size(max = 20) String phoneNumber,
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
        String verificationNotes
) {
}

