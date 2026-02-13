package com.saathisquare.complaintservice.controller;

import com.saathisquare.complaintservice.service.FileStorageService;
import com.saathisquare.complaintservice.util.Response;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Controller for file upload and download operations
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileUploadController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileUploadController.class);
    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<Response<String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "general") String folder) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/files/upload - folder={}, filename={}, size={}",
                   correlationId, folder, file.getOriginalFilename(), file.getSize());
        
        try {
            String fileUrl = fileStorageService.uploadFile(file, folder);
            
            Response<String> response = new Response<>();
            response.setStatus("SUCX001");
            response.setMessage("File uploaded successfully");
            response.setData(fileUrl);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            LOGGER.error("[{}] Error uploading file: {}", correlationId, e.getMessage());
            Response<String> response = new Response<>();
            response.setStatus("ERR001");
            response.setMessage("Failed to upload file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PostMapping("/upload/multiple")
    public ResponseEntity<Response<List<String>>> uploadFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "folder", defaultValue = "general") String folder) {
        
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] POST /api/files/upload/multiple - folder={}, fileCount={}",
                   correlationId, folder, files.size());
        
        try {
            List<String> fileUrls = fileStorageService.uploadFiles(files, folder);
            
            Response<List<String>> response = new Response<>();
            response.setStatus("SUCX001");
            response.setMessage("Files uploaded successfully");
            response.setData(fileUrls);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            LOGGER.error("[{}] Error uploading files: {}", correlationId, e.getMessage());
            Response<List<String>> response = new Response<>();
            response.setStatus("ERR001");
            response.setMessage("Failed to upload files: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("url") String fileUrl) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] GET /api/files/download - url={}", correlationId, fileUrl);
        
        try {
            byte[] fileData = fileStorageService.getFile(fileUrl);
            ByteArrayResource resource = new ByteArrayResource(fileData);
            
            String filename = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(fileData.length)
                    .body(resource);
        } catch (Exception e) {
            LOGGER.error("[{}] Error downloading file: {}", correlationId, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Response<String>> deleteFile(@RequestParam("url") String fileUrl) {
        String correlationId = MDC.get("correlationId");
        LOGGER.info("[{}] DELETE /api/files/delete - url={}", correlationId, fileUrl);
        
        try {
            fileStorageService.deleteFile(fileUrl);
            
            Response<String> response = new Response<>();
            response.setStatus("SUCX001");
            response.setMessage("File deleted successfully");
            response.setData(fileUrl);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            LOGGER.error("[{}] Error deleting file: {}", correlationId, e.getMessage());
            Response<String> response = new Response<>();
            response.setStatus("ERR001");
            response.setMessage("Failed to delete file: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}

