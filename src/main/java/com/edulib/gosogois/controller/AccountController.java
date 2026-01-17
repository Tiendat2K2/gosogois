package com.edulib.gosogois.controller;
import com.edulib.gosogois.constant.BaseResponse;
import com.edulib.gosogois.constant.UserInfoResponse;
import com.edulib.gosogois.dto.request.Account.ChangePasswordRequest;
import com.edulib.gosogois.dto.request.Account.CreateTeacherRequest;
import com.edulib.gosogois.dto.request.Account.UpdateTeacherRequest;
import com.edulib.gosogois.model.Account;
import com.edulib.gosogois.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController
@RequestMapping("/api/v1/account")
@RequiredArgsConstructor
public class AccountController {
        private final AccountService accountService;
        @PreAuthorize("hasRole('ADMIN')")

        // ========================= ADMIN =========================
        // 1️⃣ Thêm giáo viên mới (Chỉ Admin)
        @PostMapping("/teachers")
        public ResponseEntity<BaseResponse<Account>> createTeacher(
                        @RequestBody @Valid CreateTeacherRequest request) {
                Account teacher = accountService.createTeacher(request);
                return ResponseEntity.ok(
                                new BaseResponse<>(teacher, "Thêm giáo viên thành công"));
        }
        @PreAuthorize("hasRole('ADMIN')")

        // ========================= GIÁO VIÊN =========================
        // 2️⃣ Cập nhật thông tin cá nhân (Chỉ giáo viên đang đăng nhập)
        @PutMapping("/me")
        public ResponseEntity<BaseResponse<String>> updateMyInfo(
                        Authentication authentication,
                        @RequestBody @Valid UpdateTeacherRequest request) {
                accountService.updateMyInfo(authentication, request);
                return ResponseEntity.ok(
                                new BaseResponse<>(null, "Cập nhật thông tin cá nhân thành công"));
        }
        @PreAuthorize("hasAnyRole('TEACHER')")
        // 2.1️⃣ Cập nhật ảnh đại diện
        @PutMapping(value = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<BaseResponse<String>> uploadAvatar(
                        Authentication authentication,
                        @RequestParam("file") MultipartFile file) {
                accountService.updateMyAvatar(authentication, file);
                return ResponseEntity.ok(
                                new BaseResponse<>(null, "Upload ảnh đại diện thành công"));
        }
        @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
        // ========================= GIÁO VIÊN / ADMIN =========================
        // 3️⃣ Đổi mật khẩu
        @PostMapping("/change-password")
        public ResponseEntity<BaseResponse<String>> changePassword(
                        Authentication authentication,
                        ChangePasswordRequest request) {
                accountService.changeMyPassword(authentication, request);
                return ResponseEntity.ok(
                                new BaseResponse<>(null, "Đổi mật khẩu thành công"));
        }
        @PreAuthorize("hasAnyRole( 'TEACHER')")
        // ========================= GIÁO VIÊN / ADMIN =========================
        // 4️⃣ Lấy thông tin tài khoản cá nhân
        @GetMapping("/me")
        public ResponseEntity<BaseResponse<UserInfoResponse>> getMyInfo() {
                UserInfoResponse userInfoResponse = accountService.getMyInfo();
                return ResponseEntity.ok(
                                new BaseResponse<>(userInfoResponse, "Lấy thông tin tài khoản thành công"));
        }

        // ========================= ADMIN =========================
        // 5️⃣ Lấy thông tin tài khoản theo ID (Chỉ Admin)
        @GetMapping("/{id}")
        public ResponseEntity<BaseResponse<Account>> getAccountid(@PathVariable Integer id) {
                Account account = accountService.getAccountid(id);
                return ResponseEntity.ok(
                                new BaseResponse<>(account, "Lấy thông tin tài khoản thành công"));
        }

        // 6️⃣ Đếm số lượng giáo viên (Admin và giáo viên đều có thể xem)
        @GetMapping("/teachers/count")
        public ResponseEntity<BaseResponse<Long>> countTeachers() {
                long count = accountService.countTeachers();
                return ResponseEntity.ok(
                                new BaseResponse<>(count, "Đếm số lượng giáo viên thành công"));
        }

        // ========================= ADMIN =========================
        // 7️⃣ Sửa thông tin giáo viên (Chỉ Admin)
        @PutMapping("/teachers/{id}")
        public ResponseEntity<BaseResponse<Account>> updateTeacher(
                        @PathVariable Integer id,
                        @RequestBody @Valid UpdateTeacherRequest request) {
                Account teacher = accountService.updateTeacher(id, request);
                return ResponseEntity.ok(
                                new BaseResponse<>(teacher, "Cập nhật giáo viên thành công"));
        }

        // 8️⃣ Xóa giáo viên (Chỉ Admin)
        @DeleteMapping("/teachers/{id}")
        public ResponseEntity<BaseResponse<Void>> deleteTeacher(
                        @PathVariable Integer id) {
                accountService.deleteTeacher(id);
                return ResponseEntity.ok(
                                new BaseResponse<>(null, "Xóa giáo viên thành công"));
        }

}
