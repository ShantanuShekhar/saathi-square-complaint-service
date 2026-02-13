package com.saathisquare.residentservice.repository;

import com.saathisquare.residentservice.enums.RelationshipType;
import com.saathisquare.residentservice.enums.ResidentStatus;
import com.saathisquare.residentservice.model.Resident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ResidentRepository extends JpaRepository<Resident, UUID> {

    /**
     * Find resident by user ID
     */
    Optional<Resident> findByUserIdAndIsDeletedFalse(UUID userId);

    /**
     * Find all residents for a society
     */
    Page<Resident> findBySocietyIdAndIsDeletedFalse(UUID societyId, Pageable pageable);

    /**
     * Find residents by flat
     */
    List<Resident> findByFlatIdAndIsDeletedFalse(UUID flatId);

    /**
     * Find primary resident for a flat
     */
    Optional<Resident> findByFlatIdAndIsPrimaryResidentTrueAndIsDeletedFalse(UUID flatId);

    /**
     * Find residents by status
     */
    Page<Resident> findBySocietyIdAndStatusAndIsDeletedFalse(UUID societyId, ResidentStatus status, Pageable pageable);

    /**
     * Find residents with filters
     */
    @Query("SELECT r FROM Resident r WHERE r.societyId = :societyId " +
           "AND r.isDeleted = false " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:relationshipType IS NULL OR r.relationshipType = :relationshipType) " +
           "AND (:flatId IS NULL OR r.flatId = :flatId) " +
           "AND (:searchTerm IS NULL OR LOWER(r.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(r.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(r.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Resident> findBySocietyIdWithFilters(
            @Param("societyId") UUID societyId,
            @Param("status") ResidentStatus status,
            @Param("relationshipType") RelationshipType relationshipType,
            @Param("flatId") UUID flatId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    /**
     * Count active residents by society
     */
    long countBySocietyIdAndStatusAndIsDeletedFalse(UUID societyId, ResidentStatus status);

    /**
     * Find residents by verification status
     */
    Page<Resident> findBySocietyIdAndVerificationStatusAndIsDeletedFalse(
            UUID societyId, String verificationStatus, Pageable pageable);
}

