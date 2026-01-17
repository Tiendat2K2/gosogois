package com.edulib.gosogois.service;

import com.edulib.gosogois.constant.DocumentResponse;
import com.edulib.gosogois.dto.request.Document.CreateDocumentRequest;
import com.edulib.gosogois.dto.request.Document.UpdateDocumentRequest;
import com.edulib.gosogois.dto.request.Document.UpdateDocumentStatusRequest;
import com.edulib.gosogois.model.Document;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {
    long countdocument();

    long countMyDocuments(Authentication authentication);

    Document createDocument(CreateDocumentRequest request, MultipartFile file, String username);
    Document updateDocument(Integer id, UpdateDocumentRequest request, MultipartFile file, String username);

    void deleteDocument(Integer id, String username);

    Document getDocumentById(Integer id);

    // 🔥 SỬA KIỂU TRẢ VỀ
    List<DocumentResponse> getMyDocuments(Authentication authentication);

    List<DocumentResponse> getApprovedDocuments();

    List<DocumentResponse> getDocumentsForAdmin();

    Document updateDocumentStatus(Integer id, UpdateDocumentStatusRequest request);

    DocumentResponse mapToResponse(Document document);

}
