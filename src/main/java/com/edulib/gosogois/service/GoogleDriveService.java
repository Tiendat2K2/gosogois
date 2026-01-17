package com.edulib.gosogois.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
public interface GoogleDriveService {
    String uploadFile(MultipartFile file, String folderId) throws IOException;
}
