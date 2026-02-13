package com.saathisquare.complaintservice.repository;

import com.saathisquare.complaintservice.model.ComplaintHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplaintHistoryRepository extends JpaRepository<ComplaintHistory, UUID> {
    List<ComplaintHistory> findByComplaintComplaintIdOrderByCreatedAtAsc(UUID complaintId);
}

