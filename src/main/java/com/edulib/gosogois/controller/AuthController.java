package com.edulib.gosogois.controller;

import com.edulib.gosogois.constant.BaseResponse;
import com.edulib.gosogois.constant.LoginResponse;
import com.edulib.gosogois.dto.request.Auth.ForgotPasswordRequest;
import com.edulib.gosogois.dto.request.Auth.LoginRequest;
import com.edulib.gosogois.dto.request.Auth.ResetPasswordRequest;
import com.edulib.gosogois.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // ========================= LOGIN =========================
    // 1️⃣ Đăng nhập
    // - Nhận username + password (LoginRequest)
    // - Trả về thông tin đăng nhập + token (LoginResponse)
    @PostMapping("/login")
    public ResponseEntity<BaseResponse<LoginResponse>> login(
            @RequestBody LoginRequest request,
            HttpServletResponse response) {
        LoginResponse loginResponse = authService.login(request, response);
        return ResponseEntity.ok(new BaseResponse<>(loginResponse, "Login successful"));
    }

    // ========================= LOGOUT =========================
    // 2️⃣ Đăng xuất
    // - Xóa token / cookie đăng nhập
    @PostMapping("/logout")
    public ResponseEntity<BaseResponse<String>> logout(HttpServletResponse response) {
        authService.logout(response);
        return ResponseEntity.ok(new BaseResponse<>(null, "Logout successful"));
    }

    // ========================= REFRESH TOKEN =========================
    // 3️⃣ Làm mới token
    // - Nhận refresh token từ request
    // - Trả về token mới nếu hợp lệ
    @PostMapping("/refresh-token")
    public ResponseEntity<BaseResponse<LoginResponse>> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        LoginResponse loginResponse = authService.refreshToken(request, response);
        return ResponseEntity.ok(new BaseResponse<>(loginResponse, "Refresh token successful"));
    }

    // ========================= FORGOT PASSWORD =========================
    // 4️⃣ Quên mật khẩu
    // - Nhận email (ForgotPasswordRequest)
    // - Gửi OTP về email để xác thực
    @PostMapping("/forgot-password")
    public ResponseEntity<BaseResponse<String>> forgotPassword(
            @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok(new BaseResponse<>(null, "OTP has been sent to your email"));
    }

    // ========================= RESET PASSWORD =========================
    // 5️⃣ Đặt lại mật khẩu
    // - Nhận OTP + mật khẩu mới (ResetPasswordRequest)
    // - Cập nhật mật khẩu mới nếu OTP hợp lệ
    @PostMapping("/reset-password")
    public ResponseEntity<BaseResponse<String>> resetPassword(
            @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(new BaseResponse<>(null, "Password has been reset"));
    }
}
