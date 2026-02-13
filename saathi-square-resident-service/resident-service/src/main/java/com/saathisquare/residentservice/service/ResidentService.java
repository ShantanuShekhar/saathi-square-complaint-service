package com.saathisquare.residentservice.service;

import com.saathisquare.residentservice.dto.request.CreateResidentRequest;
import com.saathisquare.residentservice.dto.request.ResidentFilterRequest;
import com.saathisquare.residentservice.dto.request.UpdateResidentRequest;
import com.saathisquare.residentservice.dto.response.PaginatedResponse;
import com.saathisquare.residentservice.dto.response.ResidentResponse;
import com.saathisquare.residentservice.util.Response;

import java.util.UUID;

public interface ResidentService {
    Response<ResidentResponse> createResident(CreateResidentRequest request, UUID createdBy);
    Response<ResidentResponse> updateResident(UUID residentId, UpdateResidentRequest request, UUID updatedBy);
    Response<ResidentResponse> getResidentById(UUID residentId);
    Response<ResidentResponse> getResidentByUserId(UUID userId);
    Response<PaginatedResponse<ResidentResponse>> getResidentsBySociety(UUID societyId, int pageNo, int pageSize);
    Response<PaginatedResponse<ResidentResponse>> getFilteredResidents(ResidentFilterRequest request);
    Response<PaginatedResponse<ResidentResponse>> getResidentsByFlat(UUID flatId, int pageNo, int pageSize);
    Response<String> deleteResident(UUID residentId, UUID deletedBy);
    Response<String> verifyResident(UUID residentId, String verificationStatus, String notes, UUID verifiedBy);
    Response<String> moveOutResident(UUID residentId, UUID movedOutBy);
}

