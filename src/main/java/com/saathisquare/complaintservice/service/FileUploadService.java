package com.saathisquare.complaintservice.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service for handling file uploads
 */
public interface FileUploadService {
    
    /**
     * Upload a single file
     * @param file The file to upload
     * @param uploadDirectory Directory where file should be stored (e.g., "complaints", "visitors")
     * @return URL of the uploaded file
     */
    String uploadFile(MultipartFile file, String uploadDirectory);
    
    /**
     * Upload multiple files
     * @param files List of files to upload
     * @param uploadDirectory Directory where files should be stored
     * @return List of URLs of uploaded files
     */
    List<String> uploadFiles(List<MultipartFile> files, String uploadDirectory);
    
    /**
     * Delete a file by URL
     * @param fileUrl URL of the file to delete
     */
    void deleteFile(String fileUrl);
    
    /**
     * Validate file
     * @param file File to validate
     * @return true if valid, false otherwise
     */
    boolean isValidFile(MultipartFile file);
}

