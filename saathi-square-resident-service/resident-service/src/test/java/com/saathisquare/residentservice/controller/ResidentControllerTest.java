//package com.saathisquare.residentservice.controller;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.saathisquare.residentservice.config.SecurityConfig;
//import com.saathisquare.residentservice.dto.request.CreateResidentRequest;
//import com.saathisquare.residentservice.dto.request.UpdateResidentRequest;
//import com.saathisquare.residentservice.dto.response.ResidentResponse;
//import com.saathisquare.residentservice.enums.RelationshipType;
//import com.saathisquare.residentservice.enums.ResidentStatus;
//import com.saathisquare.residentservice.exception.GlobalExceptionHandler;
//import com.saathisquare.residentservice.filter.JwtAuthenticationFilter;
//import com.saathisquare.residentservice.service.ResidentService;
//import com.saathisquare.residentservice.util.Constants;
//import com.saathisquare.residentservice.util.Response;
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
//import java.time.LocalDate;
//import java.util.UUID;
//
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.when;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@WebMvcTest(ResidentController.class)
//@ContextConfiguration(classes = {ResidentController.class, GlobalExceptionHandler.class})
//@DisplayName("Resident Controller Integration Tests")
//class ResidentControllerTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @MockBean
//    private ResidentService residentService;
//
//    @MockBean
//    private JwtAuthenticationFilter jwtAuthenticationFilter;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    private UUID testUserId;
//    private UUID testSocietyId;
//    private UUID testResidentId;
//    private UUID testFlatId;
//
//    @BeforeEach
//    void setUp() {
//        testUserId = UUID.randomUUID();
//        testSocietyId = UUID.randomUUID();
//        testResidentId = UUID.randomUUID();
//        testFlatId = UUID.randomUUID();
//    }
//
//    @Test
//    @DisplayName("Should create resident successfully - 201 Created")
//    @WithMockUser(roles = "USER")
//    void testCreateResident_Success() throws Exception {
//        // Arrange
//        CreateResidentRequest request = new CreateResidentRequest(
//                testUserId, testSocietyId, testFlatId, "John", "Doe",
//                "john.doe@example.com", "1234567890", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, null, null, null, null, null, LocalDate.now(), true
//        );
//
//        ResidentResponse residentResponse = new ResidentResponse(
//                testResidentId, testUserId, testSocietyId, testFlatId,
//                "John", "Doe", "John Doe", "john.doe@example.com",
//                "1234567890", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, ResidentStatus.ACTIVE,
//                null, null, null, null, null,
//                LocalDate.now(), null, true, "VERIFIED", null,
//                java.time.LocalDateTime.now(), java.time.LocalDateTime.now()
//        );
//
//        Response<ResidentResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Resident created successfully");
//        serviceResponse.setData(residentResponse);
//
//        when(residentService.createResident(any(CreateResidentRequest.class), eq(testUserId)))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(post("/api/residents")
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.firstName").value("John"))
//                .andExpect(jsonPath("$.data.lastName").value("Doe"));
//    }
//
//    @Test
//    @DisplayName("Should return 400 Bad Request for invalid request")
//    @WithMockUser(roles = "USER")
//    void testCreateResident_InvalidRequest() throws Exception {
//        // Arrange
//        CreateResidentRequest invalidRequest = new CreateResidentRequest(
//                null, null, null, "", "", // Missing required fields
//                null, null, null, null, null, null, null, null, null, null, null, false
//        );
//
//        // Act & Assert
//        mockMvc.perform(post("/api/residents")
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(invalidRequest)))
//                .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    @DisplayName("Should get resident by ID successfully - 200 OK")
//    @WithMockUser(roles = "USER")
//    void testGetResidentById_Success() throws Exception {
//        // Arrange
//        ResidentResponse residentResponse = new ResidentResponse(
//                testResidentId, testUserId, testSocietyId, testFlatId,
//                "John", "Doe", "John Doe", "john.doe@example.com",
//                "1234567890", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, ResidentStatus.ACTIVE,
//                null, null, null, null, null,
//                LocalDate.now(), null, true, "VERIFIED", null,
//                java.time.LocalDateTime.now(), java.time.LocalDateTime.now()
//        );
//
//        Response<ResidentResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Retrieved successfully");
//        serviceResponse.setData(residentResponse);
//
//        when(residentService.getResidentById(testResidentId)).thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(get("/api/residents/{residentId}", testResidentId))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.residentId").value(testResidentId.toString()))
//                .andExpect(jsonPath("$.data.firstName").value("John"));
//    }
//
//    @Test
//    @DisplayName("Should update resident successfully - 200 OK")
//    @WithMockUser(roles = "USER")
//    void testUpdateResident_Success() throws Exception {
//        // Arrange
//        UpdateResidentRequest request = new UpdateResidentRequest(
//                "Jane", "Doe", "jane.doe@example.com", "9876543210",
//                null, null, null, null, null, null, null
//        );
//
//        ResidentResponse updatedResponse = new ResidentResponse(
//                testResidentId, testUserId, testSocietyId, testFlatId,
//                "Jane", "Doe", "Jane Doe", "jane.doe@example.com",
//                "9876543210", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, ResidentStatus.ACTIVE,
//                null, null, null, null, null,
//                LocalDate.now(), null, true, "VERIFIED", null,
//                java.time.LocalDateTime.now(), java.time.LocalDateTime.now()
//        );
//
//        Response<ResidentResponse> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Resident updated successfully");
//        serviceResponse.setData(updatedResponse);
//
//        when(residentService.updateResident(eq(testResidentId), any(UpdateResidentRequest.class), eq(testUserId)))
//                .thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/residents/{residentId}", testResidentId)
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.firstName").value("Jane"));
//    }
//
//    @Test
//    @DisplayName("Should delete resident successfully - 200 OK")
//    @WithMockUser(roles = "ADMIN")
//    void testDeleteResident_Success() throws Exception {
//        // Arrange
//        Response<String> serviceResponse = new Response<>();
//        serviceResponse.setStatus(Constants.SUCCESS_CODE);
//        serviceResponse.setMessage("Resident deleted successfully");
//        serviceResponse.setData(testResidentId.toString());
//
//        when(residentService.deleteResident(testResidentId, testUserId)).thenReturn(serviceResponse);
//
//        // Act & Assert
//        mockMvc.perform(delete("/api/residents/{residentId}", testResidentId)
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString()))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE));
//    }
//
//    @Test
//    @DisplayName("Should verify resident successfully - 200 OK")
//    @WithMockUser(roles = "ADMIN")
//    void testVerifyResident_Success() throws Exception {
//        // Arrange
//        ResidentResponse residentResponse = new ResidentResponse(
//                testResidentId, testUserId, testSocietyId, testFlatId,
//                "John", "Doe", "John Doe", "john.doe@example.com",
//                "1234567890", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, ResidentStatus.ACTIVE,
//                null, null, null, null, null,
//                LocalDate.now(), null, true, "VERIFIED", null,
//                java.time.LocalDateTime.now(), java.time.LocalDateTime.now()
//        );
//
//        Response<String> verifyServiceResponse = new Response<>();
//        verifyServiceResponse.setStatus(Constants.SUCCESS_CODE);
//        verifyServiceResponse.setMessage("Resident verified successfully");
//        verifyServiceResponse.setData("VERIFIED");
//        
//        when(residentService.verifyResident(eq(testResidentId), eq("VERIFIED"), anyString(), eq(testUserId)))
//                .thenReturn(verifyServiceResponse);
//
//        // Act & Assert
//        mockMvc.perform(put("/api/residents/{residentId}/verify", testResidentId)
//                        .with(csrf())
//                        .header("X-User-Id", testUserId.toString())
//                        .param("verificationStatus", "VERIFIED")
//                        .param("notes", "Verified by admin"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE));
//    }
//}
