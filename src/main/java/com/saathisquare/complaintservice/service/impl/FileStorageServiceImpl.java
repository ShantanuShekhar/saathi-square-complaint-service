package com.saathisquare.complaintservice.service.impl;

import com.saathisquare.complaintservice.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of file storage service using local file system
 * TODO: For production, consider using cloud storage (AWS S3, Azure Blob, Google Cloud Storage)
 */
@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload.directory:./uploads}")
    private String uploadDirectory;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "txt", "mp4", "avi"
    );

    @Override
    public String uploadFile(MultipartFile file, String folder) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        validateFile(file);

        try {
            // Create directory structure: uploads/{folder}/{year}/{month}/
            Path folderPath = createFolderStructure(folder);
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = getFileExtension(originalFilename);
            String uniqueFilename = UUID.randomUUID().toString() + "." + extension;
            
            Path filePath = folderPath.resolve(uniqueFilename);
            
            // Save file
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Return relative path or URL
            String fileUrl = folder + "/" + uniqueFilename;
            log.info("File uploaded successfully: {}", fileUrl);
            
            return fileUrl;
            
        } catch (IOException e) {
            log.error("Error uploading file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
    }

    @Override
    public List<String> uploadFiles(List<MultipartFile> files, String folder) {
        List<String> uploadedUrls = new ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                String fileUrl = uploadFile(file, folder);
                uploadedUrls.add(fileUrl);
            } catch (Exception e) {
                log.error("Error uploading file: {}", e.getMessage());
                // Continue with other files
            }
        }
        
        return uploadedUrls;
    }

    @Override
    public void deleteFile(String fileUrl) {
        try {
            Path filePath = Paths.get(uploadDirectory, fileUrl);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("File deleted successfully: {}", fileUrl);
            } else {
                log.warn("File not found for deletion: {}", fileUrl);
            }
        } catch (IOException e) {
            log.error("Error deleting file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to delete file: " + e.getMessage());
        }
    }

    @Override
    public byte[] getFile(String fileUrl) {
        try {
            Path filePath = Paths.get(uploadDirectory, fileUrl);
            if (!Files.exists(filePath)) {
                throw new RuntimeException("File not found: " + fileUrl);
            }
            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            log.error("Error reading file: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to read file: " + e.getMessage());
        }
    }

    private Path createFolderStructure(String folder) throws IOException {
        Path basePath = Paths.get(uploadDirectory, folder);
        
        // Create year/month subdirectories for better organization
        java.time.YearMonth currentMonth = java.time.YearMonth.now();
        Path fullPath = basePath.resolve(String.valueOf(currentMonth.getYear()))
                                .resolve(String.format("%02d", currentMonth.getMonthValue()));
        
        Files.createDirectories(fullPath);
        return fullPath;
    }

    private void validateFile(MultipartFile file) {
        // Check file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size of 10MB");
        }

        // Check file extension
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("File name is null");
        }

        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("File type not allowed. Allowed types: " + ALLOWED_EXTENSIONS);
        }

        // Check content type
        String contentType = file.getContentType();
        if (contentType == null || !isAllowedContentType(contentType)) {
            throw new IllegalArgumentException("Invalid file content type: " + contentType);
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    private boolean isAllowedContentType(String contentType) {
        return contentType != null && (
                contentType.startsWith("image/") ||
                contentType.startsWith("application/pdf") ||
                contentType.startsWith("application/msword") ||
                contentType.startsWith("application/vnd.openxmlformats-officedocument") ||
                contentType.startsWith("text/") ||
                contentType.startsWith("video/")
        );
    }
}

