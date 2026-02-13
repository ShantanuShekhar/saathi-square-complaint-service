package com.saathisquare.complaintservice.repository;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;
import com.saathisquare.complaintservice.model.Complaint;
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
public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    Optional<Complaint> findByTicketNumber(String ticketNumber);

    Page<Complaint> findBySocietyIdAndIsDeletedFalse(UUID societyId, Pageable pageable);

    Page<Complaint> findByRaisedByAndIsDeletedFalse(UUID raisedBy, Pageable pageable);

    Page<Complaint> findByAssignedToAndIsDeletedFalse(UUID assignedTo, Pageable pageable);

    Page<Complaint> findBySocietyIdAndStatusAndIsDeletedFalse(UUID societyId, ComplaintStatus status, Pageable pageable);

    @Query("SELECT c FROM Complaint c WHERE c.societyId = :societyId " +
           "AND c.isDeleted = false " +
           "AND (:status IS NULL OR c.status = :status) " +
           "AND (:category IS NULL OR c.category = :category) " +
           "AND (:priority IS NULL OR c.priority = :priority) " +
           "AND (:assignedTo IS NULL OR c.assignedTo = :assignedTo) " +
           "AND (:searchTerm IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY c.createdAt DESC")
    Page<Complaint> findBySocietyIdWithFilters(
            @Param("societyId") UUID societyId,
            @Param("status") ComplaintStatus status,
            @Param("category") ComplaintCategory category,
            @Param("priority") ComplaintPriority priority,
            @Param("assignedTo") UUID assignedTo,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    long countBySocietyIdAndStatusAndIsDeletedFalse(UUID societyId, ComplaintStatus status);
}

