package com.saathisquare.residentservice.controller;

import com.saathisquare.residentservice.dto.request.CreateResidentRequest;
import com.saathisquare.residentservice.dto.request.ResidentFilterRequest;
import com.saathisquare.residentservice.dto.request.UpdateResidentRequest;
import com.saathisquare.residentservice.dto.response.PaginatedResponse;
import com.saathisquare.residentservice.dto.response.ResidentResponse;
import com.saathisquare.residentservice.service.ResidentService;
import com.saathisquare.residentservice.util.Response;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/residents")
@RequiredArgsConstructor
public class ResidentController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ResidentController.class);
    private final ResidentService residentService;

    @PostMapping
    public ResponseEntity<Response<ResidentResponse>> createResident(
            @RequestBody @Valid CreateResidentRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/residents - userId={}", correlationId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<ResidentResponse> response = residentService.createResident(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{residentId}")
    public ResponseEntity<Response<ResidentResponse>> updateResident(
            @PathVariable UUID residentId,
            @RequestBody @Valid UpdateResidentRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/residents/{} - userId={}", correlationId, residentId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<ResidentResponse> response = residentService.updateResident(residentId, request, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{residentId}")
    public ResponseEntity<Response<ResidentResponse>> getResidentById(@PathVariable UUID residentId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/residents/{}", correlationId, residentId);
        
        Response<ResidentResponse> response = residentService.getResidentById(residentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Response<ResidentResponse>> getResidentByUserId(@PathVariable UUID userId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/residents/user/{}", correlationId, userId);
        
        Response<ResidentResponse> response = residentService.getResidentByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/society/{societyId}")
    public ResponseEntity<Response<PaginatedResponse<ResidentResponse>>> getResidentsBySociety(
            @PathVariable UUID societyId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/residents/society/{} - pageNo={}, pageSize={}", 
                   correlationId, societyId, pageNo, pageSize);
        
        Response<PaginatedResponse<ResidentResponse>> response = 
                residentService.getResidentsBySociety(societyId, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/filter")
    public ResponseEntity<Response<PaginatedResponse<ResidentResponse>>> getFilteredResidents(
            @RequestBody ResidentFilterRequest request) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/residents/filter - societyId={}", correlationId, request.societyId());
        
        Response<PaginatedResponse<ResidentResponse>> response = 
                residentService.getFilteredResidents(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/flat/{flatId}")
    public ResponseEntity<Response<PaginatedResponse<ResidentResponse>>> getResidentsByFlat(
            @PathVariable UUID flatId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/residents/flat/{} - pageNo={}, pageSize={}", 
                   correlationId, flatId, pageNo, pageSize);
        
        Response<PaginatedResponse<ResidentResponse>> response = 
                residentService.getResidentsByFlat(flatId, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{residentId}")
    public ResponseEntity<Response<String>> deleteResident(
            @PathVariable UUID residentId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] DELETE /api/residents/{} - userId={}", correlationId, residentId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = residentService.deleteResident(residentId, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{residentId}/verify")
    public ResponseEntity<Response<String>> verifyResident(
            @PathVariable UUID residentId,
            @RequestParam String verificationStatus,
            @RequestParam(required = false) String notes,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/residents/{}/verify - status={}, userId={}", 
                   correlationId, residentId, verificationStatus, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = residentService.verifyResident(residentId, verificationStatus, notes, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{residentId}/move-out")
    public ResponseEntity<Response<String>> moveOutResident(
            @PathVariable UUID residentId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/residents/{}/move-out - userId={}", correlationId, residentId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = residentService.moveOutResident(residentId, userId);
        return ResponseEntity.ok(response);
    }
}

