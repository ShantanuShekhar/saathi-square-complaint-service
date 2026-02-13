package com.saathisquare.complaintservice.model;

import com.saathisquare.complaintservice.enums.ComplaintCategory;
import com.saathisquare.complaintservice.enums.ComplaintPriority;
import com.saathisquare.complaintservice.enums.ComplaintStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "complaint")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complaint {

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "complaint_id", nullable = false, updatable = false, columnDefinition = "VARCHAR(36)")
    private UUID complaintId;

    @Column(name = "ticket_number", unique = true, nullable = false, length = 50)
    private String ticketNumber; // Auto-generated unique ticket number

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private ComplaintCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private ComplaintPriority priority = ComplaintPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private ComplaintStatus status = ComplaintStatus.OPEN;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "society_id", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID societyId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "flat_id", columnDefinition = "VARCHAR(36)")
    private UUID flatId;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "raised_by", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID raisedBy; // User ID of the resident who raised the complaint

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "assigned_to", columnDefinition = "VARCHAR(36)")
    private UUID assignedTo; // User ID of admin/staff assigned to handle

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @Column(name = "estimated_resolution_date")
    private LocalDateTime estimatedResolutionDate;

    @Column(name = "location", length = 200)
    private String location; // Where the issue is located (e.g., "Block A, Floor 2")

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ComplaintAttachment> attachments = new ArrayList<>();

    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ComplaintComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ComplaintHistory> history = new ArrayList<>();

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

