package com.saathisquare.complaintservice.service;

import com.saathisquare.complaintservice.dto.request.CreateCommentRequest;
import com.saathisquare.complaintservice.dto.request.CreateComplaintRequest;
import com.saathisquare.complaintservice.dto.request.ComplaintFilterRequest;
import com.saathisquare.complaintservice.dto.request.UpdateComplaintRequest;
import com.saathisquare.complaintservice.dto.response.CommentResponse;
import com.saathisquare.complaintservice.dto.response.ComplaintResponse;
import com.saathisquare.complaintservice.dto.response.PaginatedResponse;
import com.saathisquare.complaintservice.util.Response;

import java.util.UUID;

public interface ComplaintService {
    Response<ComplaintResponse> createComplaint(CreateComplaintRequest request, UUID raisedBy);
    Response<ComplaintResponse> updateComplaint(UUID complaintId, UpdateComplaintRequest request, UUID updatedBy);
    Response<ComplaintResponse> getComplaintById(UUID complaintId);
    Response<ComplaintResponse> getComplaintByTicketNumber(String ticketNumber);
    Response<PaginatedResponse<ComplaintResponse>> getComplaintsBySociety(UUID societyId, int pageNo, int pageSize);
    Response<PaginatedResponse<ComplaintResponse>> getComplaintsByRaisedBy(UUID raisedBy, int pageNo, int pageSize);
    Response<PaginatedResponse<ComplaintResponse>> getComplaintsByAssignedTo(UUID assignedTo, int pageNo, int pageSize);
    Response<PaginatedResponse<ComplaintResponse>> getFilteredComplaints(ComplaintFilterRequest request);
    Response<String> assignComplaint(UUID complaintId, UUID assignedTo, UUID assignedBy);
    Response<String> updateStatus(UUID complaintId, String newStatus, String notes, UUID updatedBy);
    Response<String> resolveComplaint(UUID complaintId, String resolutionNotes, UUID resolvedBy);
    Response<CommentResponse> addComment(UUID complaintId, CreateCommentRequest request, UUID commentedBy);
    Response<String> deleteComplaint(UUID complaintId, UUID deletedBy);
}

