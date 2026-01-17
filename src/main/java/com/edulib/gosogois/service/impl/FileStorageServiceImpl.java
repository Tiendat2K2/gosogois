package com.edulib.gosogois.service.impl;

import com.edulib.gosogois.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload-dir:uploads/documents}")
    private String uploadDir;

    private Path getUploadPath() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String storeFile(MultipartFile file) throws Exception {
        // Validate file
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Create upload directory if it doesn't exist
        Path uploadPath = getUploadPath();
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
                log.info("Created upload directory: {}", uploadPath);
            } catch (IOException e) {
                throw new IOException("Could not create upload directory: " + uploadPath, e);
            }
        }

        // Generate unique filename
        String originalFileName = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }

        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = uploadPath.resolve(uniqueFileName);

        // Copy file to destination
        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("File stored successfully: {}", uniqueFileName);
        } catch (IOException e) {
            throw new IOException("Could not store file: " + uniqueFileName, e);
        }

        // Return the accessible URL
        return "http://localhost:8080/files/" + uniqueFileName;
    }

    @Override
    public Path loadFile(String fileName) throws Exception {
        Path uploadPath = getUploadPath();
        Path filePath = uploadPath.resolve(fileName).normalize();

        // Security check: ensure the file is within the upload directory
        if (!filePath.startsWith(uploadPath)) {
            throw new IllegalArgumentException("Invalid file path: " + fileName);
        }

        if (!Files.exists(filePath)) {
            throw new IllegalArgumentException("File not found: " + fileName);
        }

        return filePath;
    }
}
