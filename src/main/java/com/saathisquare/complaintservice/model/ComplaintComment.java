package com.saathisquare.complaintservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "complaint_comment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintComment {

    @Id
    @GeneratedValue
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "comment_id", nullable = false, updatable = false, columnDefinition = "VARCHAR(36)")
    private UUID commentId;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "commented_by", nullable = false, columnDefinition = "VARCHAR(36)")
    private UUID commentedBy; // User ID

    @Column(name = "is_internal", nullable = false)
    @Builder.Default
    private Boolean isInternal = false; // Internal notes visible only to admins

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}

