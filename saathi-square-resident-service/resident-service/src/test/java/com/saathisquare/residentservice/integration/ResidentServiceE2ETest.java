//package com.saathisquare.residentservice.integration;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.saathisquare.residentservice.ResidentServiceApplication;
//import com.saathisquare.residentservice.dto.request.CreateResidentRequest;
//import com.saathisquare.residentservice.dto.request.ResidentFilterRequest;
//import com.saathisquare.residentservice.enums.RelationshipType;
//import com.saathisquare.residentservice.model.Resident;
//import com.saathisquare.residentservice.repository.ResidentRepository;
//import com.saathisquare.residentservice.util.Constants;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.http.MediaType;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDate;
//import java.util.UUID;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
///**
// * End-to-End Integration Tests for Resident Service
// * Tests complete request flow from HTTP endpoint to database
// */
//@SpringBootTest(classes = ResidentServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@AutoConfigureMockMvc
//@ActiveProfiles("test")
//@Transactional
//@DisplayName("Resident Service E2E Integration Tests")
//class ResidentServiceE2ETest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ResidentRepository residentRepository;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    private UUID testUserId;
//    private UUID testSocietyId;
//    private UUID testFlatId;
//    private String testJwtToken;
//
//    @BeforeEach
//    void setUp() {
//        testUserId = UUID.randomUUID();
//        testSocietyId = UUID.randomUUID();
//        testFlatId = UUID.randomUUID();
//        testJwtToken = "mock-jwt-token"; // In real scenario, generate valid JWT
//        residentRepository.deleteAll();
//    }
//
//    @Test
//    @DisplayName("E2E: Create and retrieve resident successfully")
//    void testCreateAndRetrieveResident_E2E() throws Exception {
//        // Arrange
//        CreateResidentRequest request = new CreateResidentRequest(
//                testUserId, testSocietyId, testFlatId,
//                "John", "Doe", "john.doe@example.com",
//                "1234567890", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, null, null, null,
//                null, null, LocalDate.now(), true
//        );
//
//        // Act & Assert - Create
//        String createResponse = mockMvc.perform(post("/api/residents")
//                        .header("Authorization", "Bearer " + testJwtToken)
//                        .header("X-User-Id", testUserId.toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(request)))
//                .andExpect(status().isCreated())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.firstName").value("John"))
//                .andExpect(jsonPath("$.data.lastName").value("Doe"))
//                .andReturn()
//                .getResponse()
//                .getContentAsString();
//
//        // Extract resident ID from response (if needed)
//        // In a real scenario, parse JSON and get ID
//        
//        // Verify in database
//        Resident savedResident = residentRepository.findByUserIdAndIsDeletedFalse(testUserId)
//                .orElse(null);
//        assert savedResident != null;
//        assert savedResident.getFirstName().equals("John");
//        assert savedResident.getLastName().equals("Doe");
//    }
//
//    @Test
//    @DisplayName("E2E: Filter residents by status")
//    void testFilterResidentsByStatus_E2E() throws Exception {
//        // Arrange - Create test data
//        Resident resident1 = createTestResident("John", "Doe", RelationshipType.OWNER);
//        Resident resident2 = createTestResident("Jane", "Smith", RelationshipType.TENANT);
//        residentRepository.save(resident1);
//        residentRepository.save(resident2);
//
//        ResidentFilterRequest filter = new ResidentFilterRequest(
//                testSocietyId, null, null, null, null, 1, 20
//        );
//
//        // Act & Assert
//        mockMvc.perform(post("/api/residents/filter")
//                        .header("Authorization", "Bearer " + testJwtToken)
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(filter)))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.status").value(Constants.SUCCESS_CODE))
//                .andExpect(jsonPath("$.data.content").isArray());
//    }
//
//    // Helper methods
//    private Resident createTestResident(String firstName, String lastName, RelationshipType relationshipType) {
//        Resident resident = new Resident();
//        resident.setResidentId(UUID.randomUUID());
//        resident.setUserId(testUserId);
//        resident.setSocietyId(testSocietyId);
//        resident.setFlatId(testFlatId);
//        resident.setFirstName(firstName);
//        resident.setLastName(lastName);
//        resident.setRelationshipType(relationshipType);
//        resident.setIsDeleted(false);
//        return resident;
//    }
//}
//
