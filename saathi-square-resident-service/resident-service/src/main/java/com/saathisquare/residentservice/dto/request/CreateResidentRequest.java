package com.saathisquare.residentservice.dto.request;

import com.saathisquare.residentservice.enums.RelationshipType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateResidentRequest(
        @NotNull(message = "User ID is required")
        UUID userId,

        @NotNull(message = "Society ID is required")
        UUID societyId,

        UUID flatId,

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phoneNumber,

        String alternatePhone,

        LocalDate dateOfBirth,

        @NotNull(message = "Relationship type is required")
        RelationshipType relationshipType,

        String emergencyContactName,
        String emergencyContactPhone,
        String profileImageUrl,
        String occupation,
        String vehicleDetails,
        LocalDate moveInDate,
        Boolean isPrimaryResident
) {
    public CreateResidentRequest {
        if (isPrimaryResident == null) {
            isPrimaryResident = false;
        }
    }
}

