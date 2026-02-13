package com.saathisquare.residentservice.service.impl;

import com.saathisquare.residentservice.client.RbacClient;
import com.saathisquare.residentservice.client.SocietyClient;
import com.saathisquare.residentservice.dto.request.CreateResidentRequest;
import com.saathisquare.residentservice.dto.request.ResidentFilterRequest;
import com.saathisquare.residentservice.dto.request.UpdateResidentRequest;
import com.saathisquare.residentservice.dto.response.PaginatedResponse;
import com.saathisquare.residentservice.dto.response.ResidentResponse;
import com.saathisquare.residentservice.dto.response.SocietyResponse;
import com.saathisquare.residentservice.dto.response.UserDetailsResponse;
import com.saathisquare.residentservice.enums.RelationshipType;
import com.saathisquare.residentservice.enums.ResidentStatus;
import com.saathisquare.residentservice.exception.BusinessException;
import com.saathisquare.residentservice.exception.ResourceNotFoundException;
import com.saathisquare.residentservice.model.Resident;
import com.saathisquare.residentservice.repository.ResidentRepository;
import com.saathisquare.residentservice.service.ResidentService;
import com.saathisquare.residentservice.util.Constants;
import com.saathisquare.residentservice.util.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResidentServiceImpl implements ResidentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResidentServiceImpl.class);
    private final ResidentRepository residentRepository;
    private final RbacClient rbacClient;
    private final SocietyClient societyClient;

    @Override
    @Transactional
    public Response<ResidentResponse> createResident(CreateResidentRequest request, UUID createdBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Creating resident: userId={}, societyId={}, firstName={}, lastName={}",
                   correlationId, request.userId(), request.societyId(), request.firstName(), request.lastName());

        // Validate society exists
        try {
            ResponseEntity<com.saathisquare.residentservice.util.Response<SocietyResponse>> societyResponse = 
                    societyClient.getSocietyById(request.societyId().toString(), request.userId().toString());
            if (societyResponse.getBody() == null || societyResponse.getBody().getData() == null) {
                throw new BusinessException("INVALID_SOCIETY", "Society not found or user does not have access");
            }
        } catch (Exception e) {
            LOGGER.warn("[{}] Society validation failed: {}", correlationId, e.getMessage());
            throw new BusinessException("INVALID_SOCIETY", "Society not found or user does not have access");
        }

        // Check if resident already exists for this user
        residentRepository.findByUserIdAndIsDeletedFalse(request.userId())
                .ifPresent(existing -> {
                    throw new BusinessException("RESIDENT_EXISTS", 
                            "Resident already exists for user ID: " + request.userId());
                });

        // If this is a primary resident, check if flat already has a primary resident
        if (request.isPrimaryResident() != null && request.isPrimaryResident() && request.flatId() != null) {
            residentRepository.findByFlatIdAndIsPrimaryResidentTrueAndIsDeletedFalse(request.flatId())
                    .ifPresent(existing -> {
                        throw new BusinessException("PRIMARY_RESIDENT_EXISTS",
                                "Flat already has a primary resident");
                    });
        }

        Resident resident = Resident.builder()
                .userId(request.userId())
                .societyId(request.societyId())
                .flatId(request.flatId())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .alternatePhone(request.alternatePhone())
                .dateOfBirth(request.dateOfBirth())
                .relationshipType(request.relationshipType())
                .status(ResidentStatus.PENDING_VERIFICATION)
                .emergencyContactName(request.emergencyContactName())
                .emergencyContactPhone(request.emergencyContactPhone())
                .profileImageUrl(request.profileImageUrl())
                .occupation(request.occupation())
                .vehicleDetails(request.vehicleDetails())
                .moveInDate(request.moveInDate() != null ? request.moveInDate() : LocalDate.now())
                .isPrimaryResident(request.isPrimaryResident())
                .isDeleted(false)
                .verificationStatus("PENDING")
                .createdBy(createdBy)
                .build();

        resident = residentRepository.save(resident);
        LOGGER.info("[{}] Resident created successfully: residentId={}", correlationId, resident.getResidentId());

        return buildResidentResponse(resident);
    }

    @Override
    @Transactional
    public Response<ResidentResponse> updateResident(UUID residentId, UpdateResidentRequest request, UUID updatedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Updating resident: residentId={}", correlationId, residentId);

        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found with id: " + residentId));

        if (resident.getIsDeleted()) {
            throw new ResourceNotFoundException("Resident not found with id: " + residentId);
        }

        // Update fields if provided
        if (request.flatId() != null) resident.setFlatId(request.flatId());
        if (request.firstName() != null) resident.setFirstName(request.firstName());
        if (request.lastName() != null) resident.setLastName(request.lastName());
        if (request.email() != null) resident.setEmail(request.email());
        if (request.phoneNumber() != null) resident.setPhoneNumber(request.phoneNumber());
        if (request.alternatePhone() != null) resident.setAlternatePhone(request.alternatePhone());
        if (request.dateOfBirth() != null) resident.setDateOfBirth(request.dateOfBirth());
        if (request.relationshipType() != null) resident.setRelationshipType(request.relationshipType());
        if (request.status() != null) resident.setStatus(request.status());
        if (request.emergencyContactName() != null) resident.setEmergencyContactName(request.emergencyContactName());
        if (request.emergencyContactPhone() != null) resident.setEmergencyContactPhone(request.emergencyContactPhone());
        if (request.profileImageUrl() != null) resident.setProfileImageUrl(request.profileImageUrl());
        if (request.occupation() != null) resident.setOccupation(request.occupation());
        if (request.vehicleDetails() != null) resident.setVehicleDetails(request.vehicleDetails());
        if (request.moveInDate() != null) resident.setMoveInDate(request.moveInDate());
        if (request.moveOutDate() != null) resident.setMoveOutDate(request.moveOutDate());
        if (request.isPrimaryResident() != null) resident.setIsPrimaryResident(request.isPrimaryResident());
        if (request.verificationStatus() != null) resident.setVerificationStatus(request.verificationStatus());
        if (request.verificationNotes() != null) resident.setVerificationNotes(request.verificationNotes());

        // If setting as primary resident, ensure no other primary exists for the flat
        if (Boolean.TRUE.equals(request.isPrimaryResident()) && resident.getFlatId() != null) {
            residentRepository.findByFlatIdAndIsPrimaryResidentTrueAndIsDeletedFalse(resident.getFlatId())
                    .filter(r -> !r.getResidentId().equals(residentId))
                    .ifPresent(existing -> {
                        throw new BusinessException("PRIMARY_RESIDENT_EXISTS",
                                "Flat already has a primary resident");
                    });
        }

        resident = residentRepository.save(resident);
        LOGGER.info("[{}] Resident updated successfully: residentId={}", correlationId, residentId);

        return buildResidentResponse(resident);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<ResidentResponse> getResidentById(UUID residentId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching resident by ID: residentId={}", correlationId, residentId);

        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found with id: " + residentId));

        if (resident.getIsDeleted()) {
            throw new ResourceNotFoundException("Resident not found with id: " + residentId);
        }

        return buildResidentResponse(resident);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<ResidentResponse> getResidentByUserId(UUID userId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching resident by user ID: userId={}", correlationId, userId);

        Resident resident = residentRepository.findByUserIdAndIsDeletedFalse(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found for user ID: " + userId));

        return buildResidentResponse(resident);
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<ResidentResponse>> getResidentsBySociety(UUID societyId, int pageNo, int pageSize) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching residents for society: societyId={}, pageNo={}, pageSize={}",
                   correlationId, societyId, pageNo, pageSize);

        Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("createdAt").descending());
        Page<Resident> residents = residentRepository.findBySocietyIdAndIsDeletedFalse(societyId, pageable);

        List<ResidentResponse> residentResponses = residents.getContent().stream()
                .map(this::toResidentResponse)
                .collect(Collectors.toList());

        PaginatedResponse<ResidentResponse> paginatedResponse = new PaginatedResponse<>(
                residentResponses,
                residents.getTotalElements(),
                residents.getTotalPages(),
                residents.getNumber() + 1,
                residents.getSize()
        );

        Response<PaginatedResponse<ResidentResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<ResidentResponse>> getFilteredResidents(ResidentFilterRequest request) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching filtered residents: societyId={}, status={}, relationshipType={}",
                   correlationId, request.societyId(), request.status(), request.relationshipType());

        Pageable pageable = PageRequest.of(request.pageNo() - 1, request.pageSize(), Sort.by("createdAt").descending());

        Page<Resident> residents = residentRepository.findBySocietyIdWithFilters(
                request.societyId(),
                request.status(),
                request.relationshipType(),
                request.flatId(),
                request.searchTerm(),
                pageable);

        // Filter by verification status if provided
        List<Resident> filteredList = residents.getContent();
        if (request.verificationStatus() != null && !request.verificationStatus().isEmpty()) {
            filteredList = filteredList.stream()
                    .filter(r -> request.verificationStatus().equalsIgnoreCase(r.getVerificationStatus()))
                    .collect(Collectors.toList());
        }

        List<ResidentResponse> residentResponses = filteredList.stream()
                .map(this::toResidentResponse)
                .collect(Collectors.toList());

        PaginatedResponse<ResidentResponse> paginatedResponse = new PaginatedResponse<>(
                residentResponses,
                residents.getTotalElements(),
                residents.getTotalPages(),
                residents.getNumber() + 1,
                residents.getSize()
        );

        Response<PaginatedResponse<ResidentResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Response<PaginatedResponse<ResidentResponse>> getResidentsByFlat(UUID flatId, int pageNo, int pageSize) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Fetching residents for flat: flatId={}, pageNo={}, pageSize={}",
                   correlationId, flatId, pageNo, pageSize);

        List<Resident> residents = residentRepository.findByFlatIdAndIsDeletedFalse(flatId);

        // Manual pagination
        int start = (pageNo - 1) * pageSize;
        int end = Math.min(start + pageSize, residents.size());
        List<Resident> paginatedResidents = start < residents.size() 
                ? residents.subList(start, end) 
                : List.of();

        List<ResidentResponse> residentResponses = paginatedResidents.stream()
                .map(this::toResidentResponse)
                .collect(Collectors.toList());

        PaginatedResponse<ResidentResponse> paginatedResponse = new PaginatedResponse<>(
                residentResponses,
                residents.size(),
                (int) Math.ceil((double) residents.size() / pageSize),
                pageNo,
                pageSize
        );

        Response<PaginatedResponse<ResidentResponse>> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(paginatedResponse);

        return response;
    }

    @Override
    @Transactional
    public Response<String> deleteResident(UUID residentId, UUID deletedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Deleting resident: residentId={}, deletedBy={}", correlationId, residentId, deletedBy);

        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found with id: " + residentId));

        resident.setIsDeleted(true);
        resident.setStatus(ResidentStatus.MOVED_OUT);
        resident.setMoveOutDate(LocalDate.now());
        residentRepository.save(resident);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Resident deleted successfully");
        response.setData(residentId.toString());

        LOGGER.info("[{}] Resident deleted successfully: residentId={}", correlationId, residentId);
        return response;
    }

    @Override
    @Transactional
    public Response<String> verifyResident(UUID residentId, String verificationStatus, String notes, UUID verifiedBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Verifying resident: residentId={}, status={}", correlationId, residentId, verificationStatus);

        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found with id: " + residentId));

        if (!verificationStatus.equalsIgnoreCase("PENDING") && 
            !verificationStatus.equalsIgnoreCase("VERIFIED") && 
            !verificationStatus.equalsIgnoreCase("REJECTED")) {
            throw new BusinessException("INVALID_STATUS", "Verification status must be PENDING, VERIFIED, or REJECTED");
        }

        resident.setVerificationStatus(verificationStatus.toUpperCase());
        resident.setVerificationNotes(notes);

        // Update resident status based on verification
        if ("VERIFIED".equalsIgnoreCase(verificationStatus)) {
            resident.setStatus(ResidentStatus.ACTIVE);
        } else if ("REJECTED".equalsIgnoreCase(verificationStatus)) {
            resident.setStatus(ResidentStatus.INACTIVE);
        }

        residentRepository.save(resident);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Resident verification updated successfully");
        response.setData(residentId.toString());

        LOGGER.info("[{}] Resident verification updated: residentId={}, status={}", correlationId, residentId, verificationStatus);
        return response;
    }

    @Override
    @Transactional
    public Response<String> moveOutResident(UUID residentId, UUID movedOutBy) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] Moving out resident: residentId={}, movedOutBy={}", correlationId, residentId, movedOutBy);

        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Resident not found with id: " + residentId));

        resident.setStatus(ResidentStatus.MOVED_OUT);
        resident.setMoveOutDate(LocalDate.now());
        resident.setFlatId(null); // Clear flat association
        resident.setIsPrimaryResident(false);
        residentRepository.save(resident);

        Response<String> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage("Resident moved out successfully");
        response.setData(residentId.toString());

        LOGGER.info("[{}] Resident moved out successfully: residentId={}", correlationId, residentId);
        return response;
    }

    // Helper methods
    private Response<ResidentResponse> buildResidentResponse(Resident resident) {
        Response<ResidentResponse> response = new Response<>();
        response.setStatus(Constants.SUCCESS_CODE);
        response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
        response.setData(toResidentResponse(resident));
        return response;
    }

    private ResidentResponse toResidentResponse(Resident resident) {
        String fullName = resident.getFirstName() + " " + resident.getLastName();
        return new ResidentResponse(
                resident.getResidentId(),
                resident.getUserId(),
                resident.getSocietyId(),
                resident.getFlatId(),
                resident.getFirstName(),
                resident.getLastName(),
                fullName,
                resident.getEmail(),
                resident.getPhoneNumber(),
                resident.getAlternatePhone(),
                resident.getDateOfBirth(),
                resident.getRelationshipType(),
                resident.getStatus(),
                resident.getEmergencyContactName(),
                resident.getEmergencyContactPhone(),
                resident.getProfileImageUrl(),
                resident.getOccupation(),
                resident.getVehicleDetails(),
                resident.getMoveInDate(),
                resident.getMoveOutDate(),
                resident.getIsPrimaryResident(),
                resident.getVerificationStatus(),
                resident.getVerificationNotes(),
                resident.getCreatedAt(),
                resident.getUpdatedAt()
        );
    }
    
    private String getUserName(UUID userId) {
        try {
            ResponseEntity<com.saathisquare.residentservice.util.Response<UserDetailsResponse>> userResponse = 
                    rbacClient.getLoginDetailsByUsername(userId.toString());
            if (userResponse.getBody() != null && userResponse.getBody().getData() != null) {
                UserDetailsResponse user = userResponse.getBody().getData();
                return user.fullName() != null && !user.fullName().isEmpty() 
                        ? user.fullName() 
                        : user.username();
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to fetch user name for userId: {}, error: {}", userId, e.getMessage());
        }
        return "Resident";
    }
}

