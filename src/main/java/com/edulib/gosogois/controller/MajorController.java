package com.edulib.gosogois.controller;
import com.edulib.gosogois.constant.BaseResponse;
import com.edulib.gosogois.dto.request.Major.CreateMajorRequest;
import com.edulib.gosogois.dto.request.Major.UpdateMajorRequest;
import com.edulib.gosogois.model.Major;
import com.edulib.gosogois.service.MajorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/major")
@RequiredArgsConstructor
public class MajorController {
    private final MajorService majorService;
    // ========================= ADMIN =========================
    // 1️⃣ Lấy thông tin ngành theo ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<Major>> getbyMajor(@PathVariable Integer id) {
        Major major = majorService.getbyMajor(id);
        return ResponseEntity.ok(
                new BaseResponse<>(major, "Lấy ngành thành công")
        );
    }
    // ========================= ADMIN / GIÁO VIÊN =========================
    // 2️⃣ Đếm tổng số ngành trong hệ thống
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @GetMapping("/count")
    public ResponseEntity<BaseResponse<Long>> countMajor() {
        long count = majorService.countMajor();
        return ResponseEntity.ok(
                new BaseResponse<>(count, "Đếm số lượng ngành thành công")
        );
    }
    // ========================= ADMIN =========================
    // 3️⃣ Thêm ngành mới
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<BaseResponse<Major>> createMajor(
            @RequestBody @Valid CreateMajorRequest request) {
        Major major = majorService.createMajor(request);
        return ResponseEntity.ok(
                new BaseResponse<>(major, "Thêm ngành thành công")
        );
    }
    @PreAuthorize("hasRole('ADMIN')")
    // ========================= ADMIN =========================
    // 4️⃣ Cập nhật thông tin ngành theo ID
    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<Major>> updateMajor(
            @PathVariable Integer id,
            @RequestBody @Valid UpdateMajorRequest request
    ) {
        Major major = majorService.updateMajor(id, request);
        return ResponseEntity.ok(
                new BaseResponse<>(major, "Cập nhật ngành thành công")
        );
    }
    // ========================= ADMIN =========================
    // 5️⃣ Xóa ngành theo ID
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteMajor(@PathVariable Integer id) {
        majorService.deleteMajor(id);
        return ResponseEntity.ok(
                new BaseResponse<>(null, "Xóa ngành thành công")
        );
    }
    // ========================= ADMIN / GIÁO VIÊN =========================
    // 6️⃣ Lấy danh sách ngành học (có phân trang + tìm kiếm theo tên)
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @GetMapping
    public ResponseEntity<BaseResponse<Page<Major>>> getAllMajors(
            @RequestParam(defaultValue = "0") int page,  // Trang hiện tại
            @RequestParam(defaultValue = "5") int size,  // Số lượng ngành mỗi trang
            @RequestParam(required = false) String name  // Tìm kiếm theo tên ngành (tuỳ chọn)
    ) {
        Page<Major> majorsPage = majorService.getAllMajors(page, size, name);
        return ResponseEntity.ok(
                new BaseResponse<>(majorsPage, "Lấy danh sách ngành thành công")
        );
    }
}
