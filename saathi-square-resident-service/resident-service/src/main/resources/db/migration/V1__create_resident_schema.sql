-- Resident Service Database Schema
-- Version: 1.0
-- Date: 2025-01-21

-- Create resident table
CREATE TABLE IF NOT EXISTS resident (
    resident_id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    society_id VARCHAR(36) NOT NULL,
    flat_id VARCHAR(36),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone_number VARCHAR(20),
    alternate_phone VARCHAR(20),
    date_of_birth DATE,
    relationship_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    profile_image_url TEXT,
    occupation VARCHAR(100),
    vehicle_details TEXT,
    move_in_date DATE,
    move_out_date DATE,
    is_primary_resident BOOLEAN NOT NULL DEFAULT FALSE,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(36),
    verification_status VARCHAR(50) DEFAULT 'PENDING',
    verification_notes TEXT,
    INDEX idx_resident_user_id (user_id),
    INDEX idx_resident_society_id (society_id),
    INDEX idx_resident_flat_id (flat_id),
    INDEX idx_resident_status (status),
    INDEX idx_resident_is_deleted (is_deleted),
    INDEX idx_resident_society_status_deleted (society_id, status, is_deleted),
    INDEX idx_resident_flat_primary (flat_id, is_primary_resident, is_deleted),
    INDEX idx_resident_created_at (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

