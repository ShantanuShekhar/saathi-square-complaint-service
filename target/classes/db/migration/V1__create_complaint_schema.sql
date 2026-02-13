-- Complaint Service Database Schema
-- Version: 1.0
-- Date: 2025-01-21

-- Create complaint table
CREATE TABLE IF NOT EXISTS complaint (
    complaint_id VARCHAR(36) PRIMARY KEY,
    ticket_number VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(50) NOT NULL,
    priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    society_id VARCHAR(36) NOT NULL,
    flat_id VARCHAR(36),
    raised_by VARCHAR(36) NOT NULL,
    assigned_to VARCHAR(36),
    resolved_at TIMESTAMP NULL,
    resolution_notes TEXT,
    estimated_resolution_date TIMESTAMP NULL,
    location VARCHAR(200),
    contact_phone VARCHAR(20),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_complaint_society_id (society_id),
    INDEX idx_complaint_ticket_number (ticket_number),
    INDEX idx_complaint_raised_by (raised_by),
    INDEX idx_complaint_assigned_to (assigned_to),
    INDEX idx_complaint_status (status),
    INDEX idx_complaint_category (category),
    INDEX idx_complaint_priority (priority),
    INDEX idx_complaint_society_status_deleted (society_id, status, is_deleted),
    INDEX idx_complaint_created_at (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create complaint_attachment table
CREATE TABLE IF NOT EXISTS complaint_attachment (
    attachment_id VARCHAR(36) PRIMARY KEY,
    complaint_id VARCHAR(36) NOT NULL,
    file_url TEXT NOT NULL,
    file_name VARCHAR(255),
    file_type VARCHAR(50),
    file_size BIGINT,
    FOREIGN KEY (complaint_id) REFERENCES complaint(complaint_id) ON DELETE CASCADE,
    INDEX idx_complaint_attachment_complaint_id (complaint_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create complaint_comment table
CREATE TABLE IF NOT EXISTS complaint_comment (
    comment_id VARCHAR(36) PRIMARY KEY,
    complaint_id VARCHAR(36) NOT NULL,
    content TEXT NOT NULL,
    commented_by VARCHAR(36) NOT NULL,
    is_internal BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaint(complaint_id) ON DELETE CASCADE,
    INDEX idx_complaint_comment_complaint_id (complaint_id),
    INDEX idx_complaint_comment_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create complaint_history table
CREATE TABLE IF NOT EXISTS complaint_history (
    history_id VARCHAR(36) PRIMARY KEY,
    complaint_id VARCHAR(36) NOT NULL,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    action VARCHAR(100),
    notes TEXT,
    changed_by VARCHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaint(complaint_id) ON DELETE CASCADE,
    INDEX idx_complaint_history_complaint_id (complaint_id),
    INDEX idx_complaint_history_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

