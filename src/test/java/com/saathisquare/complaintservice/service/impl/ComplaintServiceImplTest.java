//package com.saathisquare.complaintservice.service.impl;
//
//import com.saathisquare.complaintservice.client.RbacClient;
//import com.saathisquare.complaintservice.client.SocietyClient;
//import com.saathisquare.complaintservice.dto.request.CreateComplaintRequest;
//import com.saathisquare.complaintservice.dto.request.UpdateComplaintRequest;
//import com.saathisquare.complaintservice.dto.request.ComplaintFilterRequest;
//import com.saathisquare.complaintservice.dto.response.ComplaintResponse;
//import com.saathisquare.complaintservice.enums.ComplaintCategory;
//import com.saathisquare.complaintservice.enums.ComplaintPriority;
//import com.saathisquare.complaintservice.enums.ComplaintStatus;
//import com.saathisquare.complaintservice.exception.BusinessException;
//import com.saathisquare.complaintservice.exception.ResourceNotFoundException;
//import com.saathisquare.complaintservice.model.Complaint;
//import com.saathisquare.complaintservice.repository.ComplaintRepository;
//import com.saathisquare.complaintservice.repository.ComplaintAttachmentRepository;
//import com.saathisquare.complaintservice.repository.ComplaintCommentRepository;
//import com.saathisquare.complaintservice.repository.ComplaintHistoryRepository;
//import com.saathisquare.complaintservice.util.Constants;
//import com.saathisquare.complaintservice.util.Response;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageImpl;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDateTime;
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("Complaint Service Unit Tests")
//class ComplaintServiceImplTest {
//
//    @Mock
//    private ComplaintRepository complaintRepository;
//
//    @Mock
//    private ComplaintAttachmentRepository attachmentRepository;
//
//    @Mock
//    private ComplaintCommentRepository commentRepository;
//
//    @Mock
//    private ComplaintHistoryRepository historyRepository;
//
//    @Mock
//    private RbacClient rbacClient;
//
//    @Mock
//    private SocietyClient societyClient;
//
//    @InjectMocks
//    private ComplaintServiceImpl complaintService;
//
//    private UUID testUserId;
//    private UUID testSocietyId;
//    private UUID testComplaintId;
//    private UUID testFlatId;
//
//    @BeforeEach
//    void setUp() {
//        testUserId = UUID.randomUUID();
//        testSocietyId = UUID.randomUUID();
//        testComplaintId = UUID.randomUUID();
//        testFlatId = UUID.randomUUID();
//    }
//
//    @Test
//    @DisplayName("Should create complaint successfully")
//    void testCreateComplaint_Success() {
//        // Arrange
//        CreateComplaintRequest request = new CreateComplaintRequest(
//                "Water Leakage", "Water leaking from ceiling",
//                ComplaintCategory.WATER, ComplaintPriority.HIGH,
//                testSocietyId, testFlatId, "Flat 101", "1234567890",
//                null, null
//        );
//
//        Complaint savedComplaint = createTestComplaint();
//
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createSuccessResponse()));
//        when(complaintRepository.findByTicketNumber(anyString())).thenReturn(Optional.empty());
//        when(complaintRepository.save(any(Complaint.class))).thenReturn(savedComplaint);
//
//        // Act
//        Response<ComplaintResponse> response = complaintService.createComplaint(request, testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//        verify(complaintRepository, times(1)).save(any(Complaint.class));
//    }
//
//    @Test
//    @DisplayName("Should throw BusinessException when society validation fails")
//    void testCreateComplaint_InvalidSociety() {
//        // Arrange
//        CreateComplaintRequest request = new CreateComplaintRequest(
//                "Test Complaint", "Test Description",
//                ComplaintCategory.OTHER, ComplaintPriority.MEDIUM,
//                testSocietyId, null, null, null, null, null
//        );
//
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createErrorResponse()));
//
//        // Act & Assert
//        assertThrows(BusinessException.class, () -> {
//            complaintService.createComplaint(request, testUserId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should update complaint successfully")
//    void testUpdateComplaint_Success() {
//        // Arrange
//        UpdateComplaintRequest request = new UpdateComplaintRequest(
//                "Updated Title", "Updated Description",
//                null, ComplaintPriority.URGENT, null,
//                null, null, null, null
//        );
//
//        Complaint existingComplaint = createTestComplaint();
//        Complaint updatedComplaint = createTestComplaint();
//        updatedComplaint.setTitle("Updated Title");
//
//        when(complaintRepository.findById(testComplaintId)).thenReturn(Optional.of(existingComplaint));
//        when(complaintRepository.save(any(Complaint.class))).thenReturn(updatedComplaint);
//
//        // Act
//        Response<ComplaintResponse> response = complaintService.updateComplaint(testComplaintId, request, testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(complaintRepository, times(1)).save(any(Complaint.class));
//    }
//
//    @Test
//    @DisplayName("Should throw ResourceNotFoundException when complaint not found")
//    void testUpdateComplaint_NotFound() {
//        // Arrange
//        UpdateComplaintRequest request = new UpdateComplaintRequest(
//                "Updated Title", null, null, null, null, null, null, null, null
//        );
//
//        when(complaintRepository.findById(testComplaintId)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(ResourceNotFoundException.class, () -> {
//            complaintService.updateComplaint(testComplaintId, request, testUserId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should get complaint by ID successfully")
//    void testGetComplaintById_Success() {
//        // Arrange
//        Complaint complaint = createTestComplaint();
//        when(complaintRepository.findById(testComplaintId)).thenReturn(Optional.of(complaint));
//
//        // Act
//        Response<ComplaintResponse> response = complaintService.getComplaintById(testComplaintId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    @DisplayName("Should get filtered complaints successfully")
//    void testGetFilteredComplaints_Success() {
//        // Arrange
//        ComplaintFilterRequest filter = new ComplaintFilterRequest(
//                testSocietyId, null, null, null, null, null, null, 1, 20
//        );
//
//        List<Complaint> complaints = Arrays.asList(createTestComplaint());
//        Page<Complaint> page = new PageImpl<>(complaints, PageRequest.of(0, 20), 1);
//
//        when(complaintRepository.findBySocietyIdWithFilters(any(), any(), any(), any(), any(), any(), any(), any()))
//                .thenReturn(page);
//
//        // Act
//        Response<com.saathisquare.complaintservice.dto.response.PaginatedResponse<ComplaintResponse>> response =
//                complaintService.getFilteredComplaints(filter);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    @DisplayName("Should assign complaint successfully")
//    void testAssignComplaint_Success() {
//        // Arrange
//        Complaint complaint = createTestComplaint();
//        UUID assignToUserId = UUID.randomUUID();
//
//        when(complaintRepository.findById(testComplaintId)).thenReturn(Optional.of(complaint));
//        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);
//
//        // Act
//        Response<ComplaintResponse> response = complaintService.assignComplaint(testComplaintId, assignToUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(complaintRepository, times(1)).save(any(Complaint.class));
//    }
//
//    @Test
//    @DisplayName("Should resolve complaint successfully")
//    void testResolveComplaint_Success() {
//        // Arrange
//        Complaint complaint = createTestComplaint();
//
//        when(complaintRepository.findById(testComplaintId)).thenReturn(Optional.of(complaint));
//        when(complaintRepository.save(any(Complaint.class))).thenReturn(complaint);
//
//        // Act
//        Response<ComplaintResponse> response = complaintService.resolveComplaint(testComplaintId, "Resolved", testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(complaintRepository, times(1)).save(any(Complaint.class));
//    }
//
//    // Helper methods
//    private Complaint createTestComplaint() {
//        Complaint complaint = new Complaint();
//        complaint.setComplaintId(testComplaintId);
//        complaint.setTicketNumber("TKT-" + System.currentTimeMillis());
//        complaint.setTitle("Water Leakage");
//        complaint.setDescription("Water leaking from ceiling");
//        complaint.setCategory(ComplaintCategory.WATER);
//        complaint.setPriority(ComplaintPriority.HIGH);
//        complaint.setStatus(ComplaintStatus.OPEN);
//        complaint.setSocietyId(testSocietyId);
//        complaint.setFlatId(testFlatId);
//        complaint.setRaisedBy(testUserId);
//        complaint.setIsDeleted(false);
//        complaint.setCreatedAt(LocalDateTime.now());
//        return complaint;
//    }
//
//    private Response<com.saathisquare.complaintservice.dto.response.SocietyResponse> createSuccessResponse() {
//        Response<com.saathisquare.complaintservice.dto.response.SocietyResponse> response = new Response<>();
//        response.setStatus(Constants.SUCCESS_CODE);
//        response.setMessage("Success");
//        response.setData(new com.saathisquare.complaintservice.dto.response.SocietyResponse(
//                testSocietyId, "Test Society", "123 Main St", "City", "State", "123456", "India"));
//        return response;
//    }
//
//    private Response<com.saathisquare.complaintservice.dto.response.SocietyResponse> createErrorResponse() {
//        Response<com.saathisquare.complaintservice.dto.response.SocietyResponse> response = new Response<>();
//        response.setStatus(Constants.VALIDATION_ERROR_API_CODE);
//        response.setMessage("Society not found");
//        response.setData(null);
//        return response;
//    }
//}
//
