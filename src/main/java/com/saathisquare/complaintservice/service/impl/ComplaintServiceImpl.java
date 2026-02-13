package com.saathisquare.complaintservice.service.impl;

import com.saathisquare.complaintservice.dto.request.CreateCommentRequest;
import com.saathisquare.complaintservice.dto.request.CreateComplaintRequest;
import com.saathisquare.complaintservice.dto.request.ComplaintFilterRequest;
import com.saathisquare.complaintservice.dto.request.UpdateComplaintRequest;
import com.saathisquare.complaintservice.dto.response.*;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;
import com.saathisquare.complaintservice.exception.BusinessException;
import com.saathisquare.complaintservice.exception.ResourceNotFoundException;
import com.saathisquare.complaintservice.model.*;
import com.saathisquare.complaintservice.repository.*;
import com.saathisquare.complaintservice.service.ComplaintService;
import com.saathisquare.complaintservice.client.RbacClient;
import com.saathisquare.complaintservice.client.SocietyClient;
import com.saathisquare.complaintservice.dto.response.SocietyResponse;
import com.saathisquare.complaintservice.dto.response.UserDetailsResponse;
import org.springframework.http.ResponseEntity;
import com.saathisquare.complaintservice.util.Constants;
import com.saathisquare.complaintservice.util.Response;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

	private static final Logger LOGGER = LoggerFactory.getLogger(ComplaintServiceImpl.class);
	private final ComplaintRepository complaintRepository;
	private final ComplaintAttachmentRepository attachmentRepository;
	private final ComplaintCommentRepository commentRepository;
	private final ComplaintHistoryRepository historyRepository;
	private final RbacClient rbacClient;
	private final SocietyClient societyClient;

	@Override
	@Transactional
	public Response<ComplaintResponse> createComplaint(CreateComplaintRequest request, UUID raisedBy) {

		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Creating complaint: title={}, category={}, societyId={}, raisedBy={}", correlationId,
				request.title(), request.category(), request.societyId(), raisedBy);

		//  Validate society exists
		try {
			ResponseEntity<com.saathisquare.complaintservice.util.Response<SocietyResponse>> societyResponse = societyClient
					.getSocietyById(request.societyId().toString(), raisedBy.toString());

			if (societyResponse.getBody() == null || societyResponse.getBody().getData() == null) {
				throw new BusinessException("INVALID_SOCIETY", "Society not found or user does not have access");
			}
		} catch (Exception e) {
			LOGGER.warn("[{}] Society validation failed: {}", correlationId, e.getMessage());
			throw new BusinessException("INVALID_SOCIETY", "Society not found or user does not have access");
		}

		// Generate unique ticket number
		String ticketNumber = generateTicketNumber();

		// 3️⃣ Build complaint
		Complaint complaint = Complaint.builder().ticketNumber(ticketNumber).title(request.title())
				.description(request.description()).category(request.category()).priority(request.priority())
				.status(ComplaintStatus.OPEN).societyId(request.societyId()).flatId(request.flatId()).raisedBy(raisedBy)
				.location(request.location()).contactPhone(request.contactPhone())
				.estimatedResolutionDate(request.estimatedResolutionDate()).isDeleted(false).build();

		// FIX: save into a NEW variable
		Complaint savedComplaint = complaintRepository.save(complaint);

		// Save attachments if provided
		if (request.attachmentUrls() != null && !request.attachmentUrls().isEmpty()) {

			List<ComplaintAttachment> attachments = request.attachmentUrls().stream()
					.map(url -> ComplaintAttachment.builder().fileUrl(url).complaint(savedComplaint)
							.build())
					.collect(Collectors.toList());

			attachmentRepository.saveAll(attachments);
			savedComplaint.setAttachments(attachments);
		}

		//  Create history entry
		createHistoryEntry(savedComplaint, null, ComplaintStatus.OPEN, "COMPLAINT_CREATED", null, raisedBy);

		LOGGER.info("[{}] Complaint created successfully: complaintId={}, ticketNumber={}", correlationId,
				savedComplaint.getComplaintId(), ticketNumber);

		// Return response
		return buildComplaintResponse(savedComplaint);
	}

	@Override
	@Transactional
	public Response<ComplaintResponse> updateComplaint(UUID complaintId, UpdateComplaintRequest request,
			UUID updatedBy) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Updating complaint: complaintId={}", correlationId, complaintId);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		ComplaintStatus oldStatus = complaint.getStatus();

		// Update fields if provided
		if (request.title() != null)
			complaint.setTitle(request.title());
		if (request.description() != null)
			complaint.setDescription(request.description());
		if (request.category() != null)
			complaint.setCategory(request.category());
		if (request.priority() != null)
			complaint.setPriority(request.priority());
		if (request.status() != null)
			complaint.setStatus(request.status());
		if (request.assignedTo() != null)
			complaint.setAssignedTo(request.assignedTo());
		if (request.flatId() != null)
			complaint.setFlatId(request.flatId());
		if (request.location() != null)
			complaint.setLocation(request.location());
		if (request.contactPhone() != null)
			complaint.setContactPhone(request.contactPhone());
		if (request.resolutionNotes() != null)
			complaint.setResolutionNotes(request.resolutionNotes());
		if (request.estimatedResolutionDate() != null)
			complaint.setEstimatedResolutionDate(request.estimatedResolutionDate());
		if (request.resolvedAt() != null)
			complaint.setResolvedAt(request.resolvedAt());

		complaint = complaintRepository.save(complaint);

		// Create history entry if status changed
		if (request.status() != null && !request.status().equals(oldStatus)) {
			createHistoryEntry(complaint, oldStatus, request.status(), "STATUS_CHANGED", null, updatedBy);
		}

		LOGGER.info("[{}] Complaint updated successfully: complaintId={}", correlationId, complaintId);
		return buildComplaintResponse(complaint);
	}

	@Override
	@Transactional(readOnly = true)
	public Response<ComplaintResponse> getComplaintById(UUID complaintId) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Fetching complaint by ID: complaintId={}", correlationId, complaintId);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		if (complaint.getIsDeleted()) {
			throw new ResourceNotFoundException("Complaint not found with id: " + complaintId);
		}

		return buildComplaintResponse(complaint);
	}

	@Override
	@Transactional(readOnly = true)
	public Response<ComplaintResponse> getComplaintByTicketNumber(String ticketNumber) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Fetching complaint by ticket number: ticketNumber={}", correlationId, ticketNumber);

		Complaint complaint = complaintRepository.findByTicketNumber(ticketNumber).orElseThrow(
				() -> new ResourceNotFoundException("Complaint not found with ticket number: " + ticketNumber));

		if (complaint.getIsDeleted()) {
			throw new ResourceNotFoundException("Complaint not found with ticket number: " + ticketNumber);
		}

		return buildComplaintResponse(complaint);
	}

	@Override
	@Transactional(readOnly = true)
	public Response<PaginatedResponse<ComplaintResponse>> getComplaintsBySociety(UUID societyId, int pageNo,
			int pageSize) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Fetching complaints for society: societyId={}, pageNo={}, pageSize={}", correlationId,
				societyId, pageNo, pageSize);

		Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("createdAt").descending());
		Page<Complaint> complaints = complaintRepository.findBySocietyIdAndIsDeletedFalse(societyId, pageable);

		List<ComplaintResponse> complaintResponses = complaints.getContent().stream().map(this::toComplaintResponse)
				.collect(Collectors.toList());

		PaginatedResponse<ComplaintResponse> paginatedResponse = new PaginatedResponse<>(complaintResponses,
				complaints.getTotalElements(), complaints.getTotalPages(), complaints.getNumber() + 1,
				complaints.getSize());

		Response<PaginatedResponse<ComplaintResponse>> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
		response.setData(paginatedResponse);

		return response;
	}

	@Override
	@Transactional(readOnly = true)
	public Response<PaginatedResponse<ComplaintResponse>> getComplaintsByRaisedBy(UUID raisedBy, int pageNo,
			int pageSize) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Fetching complaints raised by user: raisedBy={}, pageNo={}, pageSize={}", correlationId,
				raisedBy, pageNo, pageSize);

		Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("createdAt").descending());
		Page<Complaint> complaints = complaintRepository.findByRaisedByAndIsDeletedFalse(raisedBy, pageable);

		List<ComplaintResponse> complaintResponses = complaints.getContent().stream().map(this::toComplaintResponse)
				.collect(Collectors.toList());

		PaginatedResponse<ComplaintResponse> paginatedResponse = new PaginatedResponse<>(complaintResponses,
				complaints.getTotalElements(), complaints.getTotalPages(), complaints.getNumber() + 1,
				complaints.getSize());

		Response<PaginatedResponse<ComplaintResponse>> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
		response.setData(paginatedResponse);

		return response;
	}

	@Override
	@Transactional(readOnly = true)
	public Response<PaginatedResponse<ComplaintResponse>> getComplaintsByAssignedTo(UUID assignedTo, int pageNo,
			int pageSize) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Fetching complaints assigned to user: assignedTo={}, pageNo={}, pageSize={}", correlationId,
				assignedTo, pageNo, pageSize);

		Pageable pageable = PageRequest.of(pageNo - 1, pageSize, Sort.by("createdAt").descending());
		Page<Complaint> complaints = complaintRepository.findByAssignedToAndIsDeletedFalse(assignedTo, pageable);

		List<ComplaintResponse> complaintResponses = complaints.getContent().stream().map(this::toComplaintResponse)
				.collect(Collectors.toList());

		PaginatedResponse<ComplaintResponse> paginatedResponse = new PaginatedResponse<>(complaintResponses,
				complaints.getTotalElements(), complaints.getTotalPages(), complaints.getNumber() + 1,
				complaints.getSize());

		Response<PaginatedResponse<ComplaintResponse>> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
		response.setData(paginatedResponse);

		return response;
	}

	@Override
	@Transactional(readOnly = true)
	public Response<PaginatedResponse<ComplaintResponse>> getFilteredComplaints(ComplaintFilterRequest request) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Fetching filtered complaints: societyId={}, status={}, category={}", correlationId,
				request.societyId(), request.status(), request.category());

		Pageable pageable = PageRequest.of(request.pageNo() - 1, request.pageSize(), Sort.by("createdAt").descending());

		Page<Complaint> complaints = complaintRepository.findBySocietyIdWithFilters(request.societyId(),
				request.status(), request.category(), request.priority(), request.assignedTo(), request.searchTerm(),
				pageable);

		// Filter by raisedBy if provided
		List<Complaint> filteredList = complaints.getContent();
		if (request.raisedBy() != null) {
			filteredList = filteredList.stream().filter(c -> c.getRaisedBy().equals(request.raisedBy()))
					.collect(Collectors.toList());
		}

		List<ComplaintResponse> complaintResponses = filteredList.stream().map(this::toComplaintResponse)
				.collect(Collectors.toList());

		PaginatedResponse<ComplaintResponse> paginatedResponse = new PaginatedResponse<>(complaintResponses,
				complaints.getTotalElements(), complaints.getTotalPages(), complaints.getNumber() + 1,
				complaints.getSize());

		Response<PaginatedResponse<ComplaintResponse>> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
		response.setData(paginatedResponse);

		return response;
	}

	@Override
	@Transactional
	public Response<String> assignComplaint(UUID complaintId, UUID assignedTo, UUID assignedBy) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Assigning complaint: complaintId={}, assignedTo={}, assignedBy={}", correlationId,
				complaintId, assignedTo, assignedBy);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		UUID oldAssignedTo = complaint.getAssignedTo();
		complaint.setAssignedTo(assignedTo);
		complaintRepository.save(complaint);

		createHistoryEntry(complaint, complaint.getStatus(), complaint.getStatus(), "ASSIGNED",
				"Assigned to user: " + assignedTo, assignedBy);

		Response<String> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage("Complaint assigned successfully");
		response.setData(complaintId.toString());

		LOGGER.info("[{}] Complaint assigned successfully: complaintId={}", correlationId, complaintId);
		return response;
	}

	@Override
	@Transactional
	public Response<String> updateStatus(UUID complaintId, String newStatus, String notes, UUID updatedBy) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Updating complaint status: complaintId={}, newStatus={}", correlationId, complaintId,
				newStatus);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		try {
			ComplaintStatus oldStatus = complaint.getStatus();
			ComplaintStatus status = ComplaintStatus.valueOf(newStatus.toUpperCase());
			complaint.setStatus(status);

			// If resolved, set resolvedAt
			if (status == ComplaintStatus.RESOLVED || status == ComplaintStatus.CLOSED) {
				complaint.setResolvedAt(LocalDateTime.now());
				if (notes != null) {
					complaint.setResolutionNotes(notes);
				}
			}

			complaintRepository.save(complaint);
			createHistoryEntry(complaint, oldStatus, status, "STATUS_CHANGED", notes, updatedBy);

			Response<String> response = new Response<>();
			response.setStatus(Constants.SUCCESS_CODE);
			response.setMessage("Complaint status updated successfully");
			response.setData(complaintId.toString());

			return response;
		} catch (IllegalArgumentException e) {
			throw new BusinessException("INVALID_STATUS", "Invalid status: " + newStatus);
		}
	}

	@Override
	@Transactional
	public Response<String> resolveComplaint(UUID complaintId, String resolutionNotes, UUID resolvedBy) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Resolving complaint: complaintId={}", correlationId, complaintId);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		ComplaintStatus oldStatus = complaint.getStatus();
		complaint.setStatus(ComplaintStatus.RESOLVED);
		complaint.setResolvedAt(LocalDateTime.now());
		complaint.setResolutionNotes(resolutionNotes);
		complaintRepository.save(complaint);

		createHistoryEntry(complaint, oldStatus, ComplaintStatus.RESOLVED, "RESOLVED", resolutionNotes, resolvedBy);

		Response<String> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage("Complaint resolved successfully");
		response.setData(complaintId.toString());

		LOGGER.info("[{}] Complaint resolved successfully: complaintId={}", correlationId, complaintId);
		return response;
	}

	@Override
	@Transactional
	public Response<CommentResponse> addComment(UUID complaintId, CreateCommentRequest request, UUID commentedBy) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Adding comment to complaint: complaintId={}, commentedBy={}", correlationId, complaintId,
				commentedBy);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		ComplaintComment comment = ComplaintComment.builder().content(request.content()).complaint(complaint)
				.commentedBy(commentedBy).isInternal(request.isInternal()).build();

		comment = commentRepository.save(comment);

		createHistoryEntry(complaint, complaint.getStatus(), complaint.getStatus(), "COMMENT_ADDED", "Comment added",
				commentedBy);

		CommentResponse commentResponse = new CommentResponse(comment.getCommentId(), comment.getContent(),
				comment.getCommentedBy(), "User", // TODO: Fetch from RBAC service
				comment.getIsInternal(), comment.getCreatedAt());

		Response<CommentResponse> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage("Comment added successfully");
		response.setData(commentResponse);

		LOGGER.info("[{}] Comment added successfully: commentId={}", correlationId, comment.getCommentId());
		return response;
	}

	@Override
	@Transactional
	public Response<String> deleteComplaint(UUID complaintId, UUID deletedBy) {
		String correlationId = MDC.get("correlationId");
		LOGGER.info("[{}] Deleting complaint: complaintId={}, deletedBy={}", correlationId, complaintId, deletedBy);

		Complaint complaint = complaintRepository.findById(complaintId)
				.orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

		complaint.setIsDeleted(true);
		complaintRepository.save(complaint);

		Response<String> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage("Complaint deleted successfully");
		response.setData(complaintId.toString());

		LOGGER.info("[{}] Complaint deleted successfully: complaintId={}", correlationId, complaintId);
		return response;
	}

	// Helper methods
	private String generateTicketNumber() {
		String prefix = "COMP";
		String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		return prefix + "-" + timestamp + "-" + random;
	}

	private void createHistoryEntry(Complaint complaint, ComplaintStatus oldStatus, ComplaintStatus newStatus,
			String action, String notes, UUID changedBy) {
		ComplaintHistory history = ComplaintHistory.builder().complaint(complaint).oldStatus(oldStatus)
				.newStatus(newStatus).action(action).notes(notes).changedBy(changedBy).build();
		historyRepository.save(history);
	}

	private Response<ComplaintResponse> buildComplaintResponse(Complaint complaint) {
		Response<ComplaintResponse> response = new Response<>();
		response.setStatus(Constants.SUCCESS_CODE);
		response.setMessage(Constants.RETRIVED_SUCCESS_MESSAGE);
		response.setData(toComplaintResponse(complaint));
		return response;
	}

	private ComplaintResponse toComplaintResponse(Complaint complaint) {
		List<AttachmentResponse> attachments = complaint.getAttachments() != null
				? complaint.getAttachments().stream()
						.map(att -> new AttachmentResponse(att.getAttachmentId(), att.getFileUrl(), att.getFileName(),
								att.getFileType(), att.getFileSize()))
						.collect(Collectors.toList())
				: Collections.emptyList();

		List<CommentResponse> comments = complaint.getComments() != null
				? complaint.getComments().stream().filter(c -> !c.getIsInternal()) // Only non-internal comments
						.map(com -> new CommentResponse(com.getCommentId(), com.getContent(), com.getCommentedBy(),
								"User", // TODO: Fetch from RBAC
								com.getIsInternal(), com.getCreatedAt()))
						.collect(Collectors.toList())
				: Collections.emptyList();

		return new ComplaintResponse(complaint.getComplaintId(), complaint.getTicketNumber(), complaint.getTitle(),
				complaint.getDescription(), complaint.getCategory(), complaint.getPriority(), complaint.getStatus(),
				complaint.getSocietyId(), complaint.getFlatId(), complaint.getRaisedBy(), "Resident", // TODO: Fetch
																										// from RBAC
				complaint.getAssignedTo(), complaint.getAssignedTo() != null ? "Admin" : null, // TODO: Fetch from RBAC
				complaint.getResolvedAt(), complaint.getResolutionNotes(), complaint.getEstimatedResolutionDate(),
				complaint.getLocation(), complaint.getContactPhone(), attachments, comments, complaint.getCreatedAt(),
				complaint.getUpdatedAt());
	}
}
