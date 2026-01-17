package com.edulib.gosogois.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface FileStorageService {

    /**
     * Store a file and return its accessible URL
     * @param file the multipart file to store
     * @return the URL to access the stored file
     * @throws Exception if file storage fails
     */
    String storeFile(MultipartFile file) throws Exception;

    /**
     * Load a file by its filename
     * @param fileName the name of the file
     * @return the Path to the file
     * @throws Exception if file loading fails
     */
    Path loadFile(String fileName) throws Exception;
}
