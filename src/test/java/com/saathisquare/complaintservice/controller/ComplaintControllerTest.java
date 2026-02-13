//package com.saathisquare.complaintservice.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.saathisquare.complaintservice.dto.request.CreateComplaintRequest;
//import com.saathisquare.complaintservice.dto.request.UpdateComplaintRequest;
//import com.saathisquare.complaintservice.dto.response.ComplaintResponse;
//import com.saathisquare.complaintservice.enums.ComplaintCategory;
//import com.saathisquare.complaintservice.enums.ComplaintPriority;
//import com.saathisquare.complaintservice.enums.ComplaintStatus;
//import com.saathisquare.complaintservice.exception.GlobalExceptionHandler;
//import com.saathisquare.complaintservice.filter.JwtAuthenticationFilter;
//import com.saathisquare.complaintservice.service.ComplaintService;
//import com.saathisquare.complaintservice.util.Constants;
//import com.saathisquare.complaintservice.util.Response;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.http.MediaType;
//import org.springframework.security.test.context.support.WithMockUser;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.web.servlet.MockMvc;
//
//import java.time.LocalDateTime;
//import java.util.UUID;
//
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.when;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(ComplaintController.class)
//@ContextConfiguration(classes = {ComplaintController.class, GlobalExceptionHandler.class})
//@DisplayName("Complaint Controller Integration Tests")
//class ComplaintControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private ComplaintService complaintService;
//
//    @MockBean
//    private JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    @Autowired
//    private ObjectMapper objectMapper;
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
//    @DisplayName("Should create complaint successfully - 201 Created")
//    @WithMockUser(roles = "USER")
//    void testCreateComplaint_Success() throws Exception {
//        // Arrange
//        CreateComplaintRequest request = new CreateComplaintRequest(
//                "Water Leakage", "Water leaking from ceiling",
//                ComplaintCategory.WATER, ComplaintPriority.HIGH,
//                testSocietyId, testFlatId, "Flat 101", "1234567890",
//                null, null
//        );
//
//        ComplaintResponse complaintResponse = new ComplaintResponse(
//                testComplaintId, "TKT-123456", "Water Leakage",
//                "Water leaking from ceiling", ComplaintCategory.WATER,
//                ComplaintPriority.HIGH, ComplaintStatus.OPEN,
//                testSocietyId, testFlatId, testUserId, null,
//                null, null, null, null, null,
//                null, null, null, 0,
//                LocalDateTime.now(), null
//        );
//
//        Response<ComplaintResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Complaint created successfully");
//        serviceResponse.setData(complaintResponse);
//
//        when(complaintService.createComplaint(any(CreateComplaintRequest.class), eq(testUserId)))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(post("/api/complaints")
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.title").value("Water Leakage"))
//                .andExpect(jsonPath("$.data.ticketNumber").value("TKT-123456"));
//    }
//
//    @Test
//    @DisplayName("Should get complaint by ID successfully - 200 OK")
//    @WithMockUser(roles = "USER")
//    void testGetComplaintById_Success() throws Exception {
//        // Arrange
//        ComplaintResponse complaintResponse = new ComplaintResponse(
//                testComplaintId, "TKT-123456", "Water Leakage",
//                "Water leaking from ceiling", ComplaintCategory.WATER,
//                ComplaintPriority.HIGH, ComplaintStatus.OPEN,
//                testSocietyId, testFlatId, testUserId, null,
//                null, null, null, null, null,
//                null, null, null, 0,
//                LocalDateTime.now(), null
//        );
//
//        Response<ComplaintResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Retrieved successfully");
//        serviceResponse.setData(complaintResponse);
//
//        when(complaintService.getComplaintById(testComplaintId)).thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/complaints/{complaintId}", testComplaintId))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.complaintId").value(testComplaintId.toString()))
//                .andExpect(jsonPath("$.data.title").value("Water Leakage"));
//    }
//
//    @Test
//    @DisplayName("Should update complaint successfully - 200 OK")
//    @WithMockUser(roles = "USER")
//    void testUpdateComplaint_Success() throws Exception {
//        // Arrange
//        UpdateComplaintRequest request = new UpdateComplaintRequest(
//                "Updated Title", "Updated Description",
//                null, ComplaintPriority.URGENT, null,
//                null, null, null, null
//        );
//
//        ComplaintResponse updatedResponse = new ComplaintResponse(
//                testComplaintId, "TKT-123456", "Updated Title",
//                "Updated Description", ComplaintCategory.WATER,
//                ComplaintPriority.URGENT, ComplaintStatus.IN_PROGRESS,
//                testSocietyId, testFlatId, testUserId, null,
//                null, null, null, null, null,
//                null, null, null, 0,
//                LocalDateTime.now(), LocalDateTime.now()
//        );
//
//        Response<ComplaintResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Complaint updated successfully");
//        serviceResponse.setData(updatedResponse);
//
//        when(complaintService.updateComplaint(eq(testComplaintId), any(UpdateComplaintRequest.class), eq(testUserId)))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/complaints/{complaintId}", testComplaintId)
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.title").value("Updated Title"));
//    }
//
//    @Test
//    @DisplayName("Should assign complaint successfully - 200 OK")
//    @WithMockUser(roles = "ADMIN")
//    void testAssignComplaint_Success() throws Exception {
//        // Arrange
//        UUID assignToUserId = UUID.randomUUID();
//        ComplaintResponse complaintResponse = new ComplaintResponse(
//                testComplaintId, "TKT-123456", "Water Leakage",
//                "Water leaking from ceiling", ComplaintCategory.WATER,
//                ComplaintPriority.HIGH, ComplaintStatus.IN_PROGRESS,
//                testSocietyId, testFlatId, testUserId, assignToUserId,
//                null, null, null, null, null,
//                null, null, null, 0,
//                LocalDateTime.now(), null
//        );
//
//        Response<ComplaintResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Complaint assigned successfully");
//        serviceResponse.setData(complaintResponse);
//
//        when(complaintService.assignComplaint(testComplaintId, assignToUserId))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/complaints/{complaintId}/assign", testComplaintId)
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"assignedTo\": \"" + assignToUserId + "\"}"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE));
//    }
//
//    @Test
//    @DisplayName("Should resolve complaint successfully - 200 OK")
//    @WithMockUser(roles = "ADMIN")
//    void testResolveComplaint_Success() throws Exception {
//        // Arrange
//        ComplaintResponse complaintResponse = new ComplaintResponse(
//                testComplaintId, "TKT-123456", "Water Leakage",
//                "Water leaking from ceiling", ComplaintCategory.WATER,
//                ComplaintPriority.HIGH, ComplaintStatus.RESOLVED,
//                testSocietyId, testFlatId, testUserId, null,
//                LocalDateTime.now(), "Fixed the leak", null, null, null,
//                null, null, null, 0,
//                LocalDateTime.now(), LocalDateTime.now()
//        );
//
//        Response<ComplaintResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Complaint resolved successfully");
//        serviceResponse.setData(complaintResponse);
//
//        when(complaintService.resolveComplaint(testComplaintId, "Fixed the leak", testUserId))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/complaints/{complaintId}/resolve", testComplaintId)
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("{\"resolutionNotes\": \"Fixed the leak\"}"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE));
//    }
//}
//
