//package com.saathisquare.residentservice.service.impl;
//
//import com.saathisquare.residentservice.client.RbacClient;
//import com.saathisquare.residentservice.client.SocietyClient;
//import com.saathisquare.residentservice.dto.request.CreateResidentRequest;
//import com.saathisquare.residentservice.dto.request.UpdateResidentRequest;
//import com.saathisquare.residentservice.dto.request.ResidentFilterRequest;
//import com.saathisquare.residentservice.dto.response.ResidentResponse;
//import com.saathisquare.residentservice.dto.response.SocietyResponse;
//import com.saathisquare.residentservice.dto.response.UserDetailsResponse;
//import com.saathisquare.residentservice.enums.RelationshipType;
//import com.saathisquare.residentservice.enums.ResidentStatus;
//import com.saathisquare.residentservice.exception.BusinessException;
//import com.saathisquare.residentservice.exception.ResourceNotFoundException;
//import com.saathisquare.residentservice.model.Resident;
//import com.saathisquare.residentservice.repository.ResidentRepository;
//import com.saathisquare.residentservice.util.Constants;
//import com.saathisquare.residentservice.util.Response;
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
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.ResponseEntity;
//
//import java.time.LocalDate;
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//@DisplayName("Resident Service Unit Tests")
//class ResidentServiceImplTest {
//
//    @Mock
//    private ResidentRepository residentRepository;
//
//    @Mock
//    private RbacClient rbacClient;
//
//    @Mock
//    private SocietyClient societyClient;
//
//    @InjectMocks
//    private ResidentServiceImpl residentService;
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
//    @DisplayName("Should create resident successfully")
//    void testCreateResident_Success() {
//        // Arrange
//        CreateResidentRequest request = new CreateResidentRequest(
//                testUserId, testSocietyId, testFlatId, "John", "Doe",
//                "john.doe@example.com", "1234567890", null, LocalDate.of(1990, 1, 1),
//                RelationshipType.OWNER, null, null, null, null, null, LocalDate.now(), true
//        );
//
//        Resident savedResident = createTestResident();
//        
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createSuccessResponse(createTestSocietyResponse())));
//        when(residentRepository.findByUserIdAndIsDeletedFalse(any()))
//                .thenReturn(Optional.empty());
//        when(residentRepository.save(any(Resident.class))).thenReturn(savedResident);
//
//        // Act
//        Response<ResidentResponse> response = residentService.createResident(request, testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//        assertEquals("John", response.getData().firstName());
//        verify(residentRepository, times(1)).save(any(Resident.class));
//    }
//
//    @Test
//    @DisplayName("Should throw BusinessException when society validation fails")
//    void testCreateResident_InvalidSociety() {
//        // Arrange
//        CreateResidentRequest request = new CreateResidentRequest(
//                testUserId, testSocietyId, testFlatId, "John", "Doe",
//                null, null, null, null, RelationshipType.OWNER,
//                null, null, null, null, null, null, false
//        );
//
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createErrorResponse()));
//
//        // Act & Assert
//        assertThrows(BusinessException.class, () -> {
//            residentService.createResident(request, testUserId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should throw BusinessException when resident already exists")
//    void testCreateResident_DuplicateResident() {
//        // Arrange
//        CreateResidentRequest request = new CreateResidentRequest(
//                testUserId, testSocietyId, testFlatId, "John", "Doe",
//                null, null, null, null, RelationshipType.OWNER,
//                null, null, null, null, null, null, false
//        );
//
//        Resident existingResident = createTestResident();
//        
//        when(societyClient.getSocietyById(anyString(), anyString()))
//                .thenReturn(ResponseEntity.ok(createSuccessResponse(createTestSocietyResponse())));
//        when(residentRepository.findByUserIdAndIsDeletedFalse(any()))
//                .thenReturn(Optional.of(existingResident));
//
//        // Act & Assert
//        assertThrows(BusinessException.class, () -> {
//            residentService.createResident(request, testUserId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should update resident successfully")
//    void testUpdateResident_Success() {
//        // Arrange
//        UpdateResidentRequest request = new UpdateResidentRequest(
//                "Jane", "Doe", "jane.doe@example.com", "9876543210",
//                null, null, null, null, null, null, null
//        );
//
//        Resident existingResident = createTestResident();
//        Resident updatedResident = createTestResident();
//        updatedResident.setFirstName("Jane");
//
//        when(residentRepository.findById(testResidentId)).thenReturn(Optional.of(existingResident));
//        when(residentRepository.save(any(Resident.class))).thenReturn(updatedResident);
//
//        // Act
//        Response<ResidentResponse> response = residentService.updateResident(testResidentId, request, testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(residentRepository, times(1)).save(any(Resident.class));
//    }
//
//    @Test
//    @DisplayName("Should throw ResourceNotFoundException when resident not found")
//    void testUpdateResident_NotFound() {
//        // Arrange
//        UpdateResidentRequest request = new UpdateResidentRequest(
//                "Jane", "Doe", null, null, null, null, null, null, null, null, null
//        );
//
//        when(residentRepository.findById(testResidentId)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(ResourceNotFoundException.class, () -> {
//            residentService.updateResident(testResidentId, request, testUserId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should get resident by ID successfully")
//    void testGetResidentById_Success() {
//        // Arrange
//        Resident resident = createTestResident();
//        when(residentRepository.findById(testResidentId)).thenReturn(Optional.of(resident));
//
//        // Act
//        Response<ResidentResponse> response = residentService.getResidentById(testResidentId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//    }
//
//    @Test
//    @DisplayName("Should throw ResourceNotFoundException when resident not found")
//    void testGetResidentById_NotFound() {
//        // Arrange
//        when(residentRepository.findById(testResidentId)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(ResourceNotFoundException.class, () -> {
//            residentService.getResidentById(testResidentId);
//        });
//    }
//
//    @Test
//    @DisplayName("Should get filtered residents successfully")
//    void testGetFilteredResidents_Success() {
//        // Arrange
//        ResidentFilterRequest filter = new ResidentFilterRequest(
//                testSocietyId, null, null, null, null, 1, 20
//        );
//
//        List<Resident> residents = Arrays.asList(createTestResident());
//        Page<Resident> page = new PageImpl<>(residents, PageRequest.of(0, 20), 1);
//
//        when(residentRepository.findBySocietyIdWithFilters(any(), any(), any(), any(), any(), any(Pageable.class)))
//                .thenReturn(page);
//
//        // Act
//        Response<com.saathisquare.residentservice.dto.response.PaginatedResponse<ResidentResponse>> response =
//                residentService.getFilteredResidents(filter);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        assertNotNull(response.getData());
//        assertEquals(1, response.getData().content().size());
//    }
//
//    @Test
//    @DisplayName("Should verify resident successfully")
//    void testVerifyResident_Success() {
//        // Arrange
//        Resident resident = createTestResident();
//        resident.setStatus(ResidentStatus.PENDING_VERIFICATION);
//
//        when(residentRepository.findById(testResidentId)).thenReturn(Optional.of(resident));
//        when(residentRepository.save(any(Resident.class))).thenReturn(resident);
//
//        // Act
//        Response<String> response = residentService.verifyResident(testResidentId, "VERIFIED", "Verified by admin", testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(residentRepository, times(1)).save(any(Resident.class));
//    }
//
//    @Test
//    @DisplayName("Should move out resident successfully")
//    void testMoveOutResident_Success() {
//        // Arrange
//        Resident resident = createTestResident();
//        resident.setStatus(ResidentStatus.ACTIVE);
//
//        when(residentRepository.findById(testResidentId)).thenReturn(Optional.of(resident));
//        when(residentRepository.save(any(Resident.class))).thenReturn(resident);
//
//        // Act
//        Response<String> response = residentService.moveOutResident(testResidentId, testUserId);
//
//        // Assert
//        assertNotNull(response);
//        assertEquals(Constants.SUCCESS_CODE, response.getStatus());
//        verify(residentRepository, times(1)).save(any(Resident.class));
//    }
//
//    // Helper methods
//    private Resident createTestResident() {
//        Resident resident = new Resident();
//        resident.setResidentId(testResidentId);
//        resident.setUserId(testUserId);
//        resident.setSocietyId(testSocietyId);
//        resident.setFlatId(testFlatId);
//        resident.setFirstName("John");
//        resident.setLastName("Doe");
//        resident.setEmail("john.doe@example.com");
//        resident.setPhoneNumber("1234567890");
//        resident.setRelationshipType(RelationshipType.OWNER);
//        resident.setStatus(ResidentStatus.ACTIVE);
//        resident.setIsPrimaryResident(true);
//        resident.setIsDeleted(false);
//        return resident;
//    }
//
//    private SocietyResponse createTestSocietyResponse() {
//        return new SocietyResponse(testSocietyId, "Test Society", "123 Main St", 
//                "City", "State", "123456", "India");
//    }
//
//    private Response<SocietyResponse> createSuccessResponse(SocietyResponse data) {
//        Response<SocietyResponse> response = new Response<>();
//        response.setStatus(Constants.SUCCESS_CODE);
//        response.setMessage("Success");
//        response.setData(data);
//        return response;
//    }
//
//    private Response<SocietyResponse> createErrorResponse() {
//        Response<SocietyResponse> response = new Response<>();
//        response.setStatus(Constants.VALIDATION_ERROR_API_CODE);
//        response.setMessage("Society not found");
//        response.setData(null);
//        return response;
//    }
//}
//
