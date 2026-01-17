package com.edulib.gosogois.service.impl;
import com.edulib.gosogois.config.JwtUtils;
import com.edulib.gosogois.constant.LoginResponse;
import com.edulib.gosogois.dto.request.Auth.ForgotPasswordRequest;
import com.edulib.gosogois.dto.request.Auth.LoginRequest;
import com.edulib.gosogois.dto.request.Auth.ResetPasswordRequest;
import com.edulib.gosogois.exception.BusinessException;
import com.edulib.gosogois.model.Account;
import com.edulib.gosogois.repository.AccountRepository;
import com.edulib.gosogois.repository.AuthRepository;
import com.edulib.gosogois.service.AuthService;
import com.edulib.gosogois.service.EmailService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthRepository authRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final Random random = new Random();
        private final EmailService emailService; // Inject email service
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request, HttpServletResponse response) {
        var account = authRepository.findByUsername(request.getUsername());

        // Nếu account không tồn tại hoặc password sai -> ném BusinessException
        if (account == null || !passwordEncoder.matches(request.getPassword(), account.getPassword())) {
            throw new BusinessException("Sai tài khoản hoặc mật khẩu");
        }

        // Tạo token JWT
        String accessToken = jwtUtils.generateAccessToken(account.getUsername(), account.getId(),
                account.getRole().name());
        String refreshToken = jwtUtils.generateRefreshToken(account.getUsername());

        // Lưu refreshToken vào DB
        account.setRefreshToken(refreshToken);
        authRepository.save(account);

        // Tạo cookie chứa refreshToken
        Cookie refreshTokenCookie = new Cookie("refreshToken", refreshToken);
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true); // true nếu HTTPS
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(refreshTokenCookie);

        // Trả LoginResponse
        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setAccessToken(accessToken);
        loginResponse.setRefreshToken(refreshToken); // JsonIgnore nên client không thấy
        return loginResponse;
    }

    @Override
    public void logout(HttpServletResponse response) {
        // 1. Lấy thông tin user hiện tại đang đăng nhập
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String username = auth.getName();
            var account = authRepository.findByUsername(username);
            if (account != null) {
                // Xóa refresh token trong DB
                account.setRefreshToken(null);
                authRepository.save(account);
            }
        }
        // 2. Xóa Cookie
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0); // Thời gian sống = 0 để xóa cookie ngay lập tức
        response.addCookie(cookie);
    }


    @Override
    public LoginResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {

        // 1. Lấy refreshToken từ cookie
        String refreshToken = null;
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshToken == null) {
            throw new RuntimeException("Refresh Token is missing");
        }

        // 2. Giải mã refresh token lấy username
        String username;
        try {
            username = jwtUtils.extractUsername(refreshToken);
        } catch (Exception e) {
            throw new RuntimeException("Invalid Refresh Token");
        }

        // 3. Đối chiếu DB
        var account = authRepository.findByUsername(username);
        if (account == null || !refreshToken.equals(account.getRefreshToken())) {
            throw new RuntimeException("Refresh Token not match");
        }

        // 4. Sinh token mới
        String newAccessToken = jwtUtils.generateAccessToken(
                account.getUsername(),
                account.getId(),
                account.getRole().name()
        );

        String newRefreshToken = jwtUtils.generateRefreshToken(account.getUsername());

        // 5. Lưu refresh token mới
        account.setRefreshToken(newRefreshToken);
        authRepository.save(account);

        // 6. Set lại cookie
        Cookie refreshTokenCookie = new Cookie("refreshToken", newRefreshToken);
        refreshTokenCookie.setHttpOnly(true);
        refreshTokenCookie.setSecure(true);
        refreshTokenCookie.setPath("/");
        refreshTokenCookie.setMaxAge(7 * 24 * 60 * 60);
        response.addCookie(refreshTokenCookie);
        // 7. Trả response
        return LoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }


    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        Account account = authRepository.findByEmail(request.getEmail());
        if (account == null) {
            throw new BusinessException("Email không tồn tại");
        }
        // Tạo OTP 6 chữ số
        String otp = String.format("%06d", random.nextInt(1000000));
        // Lưu OTP và thời hạn 5 phút
        account.setOtpCode(otp);
        account.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        authRepository.save(account);
        // Gửi OTP qua email
        emailService.sendOtp(account.getEmail(), otp);
    }


    @Override
    public void resetPassword(ResetPasswordRequest request) {

    }
}