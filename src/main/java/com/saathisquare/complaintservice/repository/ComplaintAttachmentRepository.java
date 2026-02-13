package com.saathisquare.complaintservice.repository;

import com.saathisquare.complaintservice.model.ComplaintAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ComplaintAttachmentRepository extends JpaRepository<ComplaintAttachment, UUID> {
    List<ComplaintAttachment> findByComplaintComplaintId(UUID complaintId);
    void deleteByComplaintComplaintId(UUID complaintId);
}

