package com.edulib.gosogois.service.impl;

import com.edulib.gosogois.constant.DocumentResponse;
import com.edulib.gosogois.dto.request.Document.CreateDocumentRequest;
import com.edulib.gosogois.dto.request.Document.UpdateDocumentRequest;
import com.edulib.gosogois.dto.request.Document.UpdateDocumentStatusRequest;
import com.edulib.gosogois.exception.BusinessException;
import com.edulib.gosogois.model.*;
import com.edulib.gosogois.repository.AccountRepository;
import com.edulib.gosogois.repository.DocumentRepository;
import com.edulib.gosogois.repository.MajorRepository;
import com.edulib.gosogois.service.DocumentService;
import com.edulib.gosogois.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final AccountRepository accountRepository;
    private final DocumentRepository documentRepository;
    private final MajorRepository majorRepository;
    private final FileStorageService fileStorageService;

    // ===== Mapper =====

    public DocumentResponse mapToResponse(Document document) {
        DocumentResponse response = new DocumentResponse();
        response.setId(document.getId());
        response.setTitle(document.getTitle());
        response.setAuthor(document.getAuthor());
        response.setMajorId(document.getMajor() != null ? document.getMajor().getId() : null);
        response.setAccountId(document.getAccount() != null ? document.getAccount().getId() : null);
        response.setFileUrl(document.getFileUrl());
        response.setStatus(document.getStatus());
        return response;
    }

    // ===== Auth helper =====
    private Account getAccountFromAuth(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("Unauthorized");
        }

        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username);

        if (account == null) {
            throw new BusinessException("User không tồn tại");
        }
        return account;
    }

    @Override
    public long countdocument() {
        return documentRepository.count();
    }

    @Override
    public long countMyDocuments(Authentication authentication) {
        Account account = getAccountFromAuth(authentication);
        return documentRepository.countByAccount(account);
    }

    @Override
    public Document createDocument(CreateDocumentRequest request, MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Vui lòng upload file tài liệu");
        }

        if (!"application/pdf".equals(file.getContentType())) {
            throw new BusinessException("Không đúng định dạng PDF");
        }

        String fileUrl;
        try {
            fileUrl = fileStorageService.storeFile(file);
        } catch (Exception e) {
            throw new BusinessException("Lỗi khi lưu file: " + e.getMessage());
        }

        Account account = accountRepository.findByUsername(username);
        if (account == null) {
            throw new BusinessException("User không tồn tại");
        }

        Major major = majorRepository.findById(request.getMajor_id())
                .orElseThrow(() -> new BusinessException("Major không tồn tại"));

        Document document = new Document();
        document.setTitle(request.getTitle());
        document.setAuthor(request.getAuthor());
        document.setAcademicYear(request.getAcademic_year());
        document.setFileUrl(fileUrl); // URL local file
        document.setMajor(major);
        document.setAccount(account);
        document.setStatus(Status.PENDING);

        return documentRepository.save(document);
    }

    @Override
    public Document updateDocument(Integer id, UpdateDocumentRequest request, MultipartFile file, String username) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Document không tồn tại"));

        Account account = accountRepository.findByUsername(username);
        if (!document.getAccount().getId().equals(account.getId())) {
            throw new BusinessException("Không có quyền sửa bài viết");
        }

        Major major = majorRepository.findById(request.getMajor_id())
                .orElseThrow(() -> new BusinessException("Major không tồn tại"));

        document.setTitle(request.getTitle());
        document.setAuthor(request.getAuthor());
        document.setAcademicYear(request.getAcademic_year());
        document.setMajor(major);

        if (file != null && !file.isEmpty()) {
            if (!"application/pdf".equals(file.getContentType())) {
                throw new BusinessException("Không đúng định dạng PDF");
            }
            try {
                String newFileUrl = fileStorageService.storeFile(file);
                document.setFileUrl(newFileUrl);
            } catch (Exception e) {
                throw new BusinessException("Lỗi khi lưu file mới: " + e.getMessage());
            }
        }

        return documentRepository.save(document);
    }

    // ===================== DELETE =====================
    @Override
    public void deleteDocument(Integer id, String username) {

        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Document không tồn tại"));

        Account account = accountRepository.findByUsername(username);
        if (account == null || !document.getAccount().getId().equals(account.getId())) {
            throw new BusinessException("Không có quyền xóa bài viết");
        }

        documentRepository.delete(document);
    }

    @Override
    public Document getDocumentById(Integer id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy bài viết"));
    }

    // ===================== LIST =====================

    // 👨‍🏫 Giáo viên xem bài của mình (mọi trạng thái)
    @Override
    public List<DocumentResponse> getMyDocuments(Authentication authentication) {
        Account account = getAccountFromAuth(authentication);

        return documentRepository.findByAccount(account)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 👨‍🏫 Giáo viên khác xem bài đã duyệt
    @Override
    public List<DocumentResponse> getApprovedDocuments() {
        return documentRepository.findByStatus(Status.APPROVED)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 👮 Admin xem tất cả
    @Override
    public List<DocumentResponse> getDocumentsForAdmin() {
        return documentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public Document updateDocumentStatus(Integer id, UpdateDocumentStatusRequest request) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Document không tồn tại với ID: " + id));
        // 2️⃣ Cập nhật trạng thái
        document.setStatus(request.getStatus());
        // 3️⃣ Lưu
        return documentRepository.save(document);
    }
}
