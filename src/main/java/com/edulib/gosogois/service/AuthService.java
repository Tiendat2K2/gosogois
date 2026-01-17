package com.edulib.gosogois.service;

import com.edulib.gosogois.constant.LoginResponse;
import com.edulib.gosogois.dto.request.Auth.ForgotPasswordRequest;
import com.edulib.gosogois.dto.request.Auth.LoginRequest;
import com.edulib.gosogois.dto.request.Auth.ResetPasswordRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request, HttpServletResponse response);
    void logout(HttpServletResponse response);
    LoginResponse refreshToken(HttpServletRequest request, HttpServletResponse response);
    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);

}
