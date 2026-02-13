package com.saathisquare.complaintservice.controller;

import com.saathisquare.complaintservice.dto.request.CreateCommentRequest;
import com.saathisquare.complaintservice.dto.request.CreateComplaintRequest;
import com.saathisquare.complaintservice.dto.request.ComplaintFilterRequest;
import com.saathisquare.complaintservice.dto.request.UpdateComplaintRequest;
import com.saathisquare.complaintservice.dto.response.CommentResponse;
import com.saathisquare.complaintservice.dto.response.ComplaintResponse;
import com.saathisquare.complaintservice.dto.response.PaginatedResponse;
import com.saathisquare.complaintservice.service.ComplaintService;
import com.saathisquare.complaintservice.util.Response;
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
@RequestMapping("/api/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ComplaintController.class);
    private final ComplaintService complaintService;

    @PostMapping
    public ResponseEntity<Response<ComplaintResponse>> createComplaint(
            @RequestBody @Valid CreateComplaintRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/complaints - userId={}", correlationId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<ComplaintResponse> response = complaintService.createComplaint(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{complaintId}")
    public ResponseEntity<Response<ComplaintResponse>> updateComplaint(
            @PathVariable UUID complaintId,
            @RequestBody @Valid UpdateComplaintRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/complaints/{} - userId={}", correlationId, complaintId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<ComplaintResponse> response = complaintService.updateComplaint(complaintId, request, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{complaintId}")
    public ResponseEntity<Response<ComplaintResponse>> getComplaintById(@PathVariable UUID complaintId) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/complaints/{}", correlationId, complaintId);
        
        Response<ComplaintResponse> response = complaintService.getComplaintById(complaintId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/ticket/{ticketNumber}")
    public ResponseEntity<Response<ComplaintResponse>> getComplaintByTicketNumber(@PathVariable String ticketNumber) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/complaints/ticket/{}", correlationId, ticketNumber);
        
        Response<ComplaintResponse> response = complaintService.getComplaintByTicketNumber(ticketNumber);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/society/{societyId}")
    public ResponseEntity<Response<PaginatedResponse<ComplaintResponse>>> getComplaintsBySociety(
            @PathVariable UUID societyId,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/complaints/society/{} - pageNo={}, pageSize={}", 
                   correlationId, societyId, pageNo, pageSize);
        
        Response<PaginatedResponse<ComplaintResponse>> response = 
                complaintService.getComplaintsBySociety(societyId, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/raised-by/{raisedBy}")
    public ResponseEntity<Response<PaginatedResponse<ComplaintResponse>>> getComplaintsByRaisedBy(
            @PathVariable UUID raisedBy,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/complaints/raised-by/{} - pageNo={}, pageSize={}", 
                   correlationId, raisedBy, pageNo, pageSize);
        
        Response<PaginatedResponse<ComplaintResponse>> response = 
                complaintService.getComplaintsByRaisedBy(raisedBy, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/assigned-to/{assignedTo}")
    public ResponseEntity<Response<PaginatedResponse<ComplaintResponse>>> getComplaintsByAssignedTo(
            @PathVariable UUID assignedTo,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/complaints/assigned-to/{} - pageNo={}, pageSize={}", 
                   correlationId, assignedTo, pageNo, pageSize);
        
        Response<PaginatedResponse<ComplaintResponse>> response = 
                complaintService.getComplaintsByAssignedTo(assignedTo, pageNo, pageSize);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/filter")
    public ResponseEntity<Response<PaginatedResponse<ComplaintResponse>>> getFilteredComplaints(
            @RequestBody ComplaintFilterRequest request) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/complaints/filter - societyId={}", correlationId, request.societyId());
        
        Response<PaginatedResponse<ComplaintResponse>> response = 
                complaintService.getFilteredComplaints(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{complaintId}/assign")
    public ResponseEntity<Response<String>> assignComplaint(
            @PathVariable UUID complaintId,
            @RequestParam UUID assignedTo,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/complaints/{}/assign - assignedTo={}, userId={}", 
                   correlationId, complaintId, assignedTo, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = complaintService.assignComplaint(complaintId, assignedTo, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{complaintId}/status")
    public ResponseEntity<Response<String>> updateStatus(
            @PathVariable UUID complaintId,
            @RequestParam String newStatus,
            @RequestParam(required = false) String notes,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/complaints/{}/status - newStatus={}, userId={}", 
                   correlationId, complaintId, newStatus, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = complaintService.updateStatus(complaintId, newStatus, notes, userId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{complaintId}/resolve")
    public ResponseEntity<Response<String>> resolveComplaint(
            @PathVariable UUID complaintId,
            @RequestParam(required = false) String resolutionNotes,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] PUT /api/complaints/{}/resolve - userId={}", correlationId, complaintId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = complaintService.resolveComplaint(complaintId, resolutionNotes, userId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{complaintId}/comments")
    public ResponseEntity<Response<CommentResponse>> addComment(
            @PathVariable UUID complaintId,
            @RequestBody @Valid CreateCommentRequest request,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/complaints/{}/comments - userId={}", correlationId, complaintId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<CommentResponse> response = complaintService.addComment(complaintId, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{complaintId}")
    public ResponseEntity<Response<String>> deleteComplaint(
            @PathVariable UUID complaintId,
            @RequestHeader("X-User-Id") String userIdHeader) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] DELETE /api/complaints/{} - userId={}", correlationId, complaintId, userIdHeader);
        
        UUID userId = UUID.fromString(userIdHeader);
        Response<String> response = complaintService.deleteComplaint(complaintId, userId);
        return ResponseEntity.ok(response);
    }
}

