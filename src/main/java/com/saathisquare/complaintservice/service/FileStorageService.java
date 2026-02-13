package com.saathisquare.complaintservice.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Service for handling file uploads and storage
 */
public interface FileStorageService {
    
    /**
     * Upload a single file
     * @param file The file to upload
     * @param folder Folder path for organization (e.g., "complaints", "visitors")
     * @return URL or path to the stored file
     */
    String uploadFile(MultipartFile file, String folder);
    
    /**
     * Upload multiple files
     * @param files List of files to upload
     * @param folder Folder path for organization
     * @return List of URLs or paths to the stored files
     */
    List<String> uploadFiles(List<MultipartFile> files, String folder);
    
    /**
     * Delete a file
     * @param fileUrl URL or path of the file to delete
     */
    void deleteFile(String fileUrl);
    
    /**
     * Get file URL for download
     * @param fileUrl URL or path of the file
     * @return File resource
     */
    byte[] getFile(String fileUrl);
}

