package com.edulib.gosogois.controller;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.edulib.gosogois.constant.BaseResponse;
import com.edulib.gosogois.constant.DocumentResponse;
import com.edulib.gosogois.dto.request.Document.CreateDocumentRequest;
import com.edulib.gosogois.dto.request.Document.UpdateDocumentRequest;
import com.edulib.gosogois.dto.request.Document.UpdateDocumentStatusRequest;
import com.edulib.gosogois.model.Document;
import com.edulib.gosogois.service.DocumentService;
import com.edulib.gosogois.service.impl.FileStorageServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
@RestController
@RequestMapping("/api/v1/document")
@RequiredArgsConstructor
public class DocumentController {
        private final DocumentService documentService;
        // ========================= ADMIN / GIÁO VIÊN =========================
        @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
        @GetMapping("/count")
        public ResponseEntity<BaseResponse<Long>> countdocument() {
                long count = documentService.countdocument();
                return ResponseEntity.ok(new BaseResponse<>(count, "Đếm số lượng bài viết thành công"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")

        @GetMapping("/teachers/count")
        public ResponseEntity<BaseResponse<Long>> countMyDocuments(Authentication authentication) {
                long count = documentService.countMyDocuments(authentication);
                return ResponseEntity.ok(new BaseResponse<>(count, "Đếm bài viết của tôi"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        @GetMapping("/{id}")
        public ResponseEntity<BaseResponse<Document>> getDocumentById(@PathVariable Integer id) {
                Document document = documentService.getDocumentById(id);
                return ResponseEntity.ok(new BaseResponse<>(document, "Lấy chi tiết bài viết thành công"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        // ========================= VIEW PDF BY ID =========================
        @GetMapping("/view/{id}")
        public ResponseEntity<?> viewDocumentPdf(@PathVariable Integer id) {
                try {
                        Document document = documentService.getDocumentById(id);
                        String fileUrl = document.getFileUrl();

                        if (fileUrl == null || fileUrl.isEmpty()) {
                                return ResponseEntity.badRequest()
                                                .body(new BaseResponse<>(null, "Document không có file PDF"));
                        }

                        // Redirect đến URL của file PDF
                        return ResponseEntity.status(302)
                                        .header("Location", fileUrl)
                                        .build();
                } catch (Exception e) {
                        return ResponseEntity.badRequest()
                                        .body(new BaseResponse<>(null, "Không tìm thấy document: " + e.getMessage()));
                }
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        // ========================= GIÁO VIÊN =========================
        @PostMapping(consumes = { "multipart/form-data" })
        public ResponseEntity<BaseResponse<Document>> createDocument(
                        @ParameterObject @ModelAttribute @Valid CreateDocumentRequest request,
                        @RequestParam("file") MultipartFile file) {

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String username = authentication.getName();

                Document document = documentService.createDocument(request, file, username);
                return ResponseEntity.ok(new BaseResponse<>(document, "Thêm bài viết thành công"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        @PutMapping(value = "/{id}", consumes = { "multipart/form-data" })
        public ResponseEntity<BaseResponse<Document>> updateDocument(
                        @PathVariable Integer id,
                        @ParameterObject @ModelAttribute @Valid UpdateDocumentRequest request,
                        @RequestParam(value = "file", required = false) MultipartFile file) {

                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String username = authentication.getName();

                Document document = documentService.updateDocument(id, request, file, username);
                return ResponseEntity.ok(new BaseResponse<>(document, "Cập nhật bài viết thành công"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        @DeleteMapping("/{id}")
        public ResponseEntity<BaseResponse<Void>> deleteDocument(@PathVariable Integer id) {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String username = authentication.getName();
                documentService.deleteDocument(id, username);
                return ResponseEntity.ok(new BaseResponse<>(null, "Xóa bài viết thành công"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        @GetMapping("/me")
        public ResponseEntity<BaseResponse<List<DocumentResponse>>> getMyDocuments(Authentication authentication) {
                List<DocumentResponse> documents = documentService.getMyDocuments(authentication);
                return ResponseEntity.ok(new BaseResponse<>(documents, "Lấy danh sách bài viết của tôi"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        @GetMapping("/approved")
        public ResponseEntity<BaseResponse<List<DocumentResponse>>> getApprovedDocuments() {
                List<DocumentResponse> documents = documentService.getApprovedDocuments();
                return ResponseEntity.ok(new BaseResponse<>(documents, "Lấy danh sách bài viết đã duyệt"));
        }

        @GetMapping
        public ResponseEntity<BaseResponse<List<DocumentResponse>>> getAllDocumentsForAdmin() {
                List<DocumentResponse> documents = documentService.getDocumentsForAdmin();
                return ResponseEntity.ok(new BaseResponse<>(documents, "Lấy tất cả bài viết"));
        }

        @PreAuthorize("hasRole('ADMIN')")
        @PutMapping("/{id}/status")
        public ResponseEntity<BaseResponse<DocumentResponse>> updateDocumentStatus(
                        @PathVariable Integer id,
                        @RequestBody @Valid UpdateDocumentStatusRequest request) {
                Document document = documentService.updateDocumentStatus(id, request);
                DocumentResponse response = documentService.mapToResponse(document);
                return ResponseEntity.ok(new BaseResponse<>(response, "Cập nhật trạng thái bài viết thành công"));
        }
}
