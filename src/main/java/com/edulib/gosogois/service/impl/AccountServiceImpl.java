package com.edulib.gosogois.service.impl;

import com.edulib.gosogois.constant.UserInfoResponse;
import com.edulib.gosogois.dto.request.Account.ChangePasswordRequest;
import com.edulib.gosogois.dto.request.Account.CreateTeacherRequest;
import com.edulib.gosogois.dto.request.Account.UpdateTeacherRequest;
import com.edulib.gosogois.exception.BusinessException;
import com.edulib.gosogois.model.Account;
import com.edulib.gosogois.model.Major;
import com.edulib.gosogois.model.Role;
import com.edulib.gosogois.repository.AccountRepository;
import com.edulib.gosogois.repository.MajorRepository;
import com.edulib.gosogois.service.AccountService;
import com.edulib.gosogois.service.CloudinaryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final MajorRepository majorRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    @Override
    public long countTeachers() {
        return accountRepository.countByRole(Role.TEACHER);
    }

    @Override
    public Account getAccountid(Integer id) {
        if (id == null || id <= 0) {
            throw new BusinessException("ID không hợp lệ: " + id);
        }
        return accountRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Tài khoản không tồn tại với id: " + id));
    }

    @Override
    public Account createTeacher(CreateTeacherRequest request) {
        // 1. Check trùng username
        if (accountRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username đã tồn tại");
        }
        // 2
        if (accountRepository.existsByTeacherCode(request.getTeacherCode())) {
            throw new BusinessException("Mã giáo viên đã tồn tại");
        }
        // 3. Check trùng email
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email đã tồn tại");
        }
        // 4. Check trùng số điện thoại
        if (accountRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BusinessException("Số điện thoại đã tồn tại");
        }
        // 5. Lấy ngành học
        Major major = majorRepository.findById(request.getMajorId())
                .orElseThrow(() -> new BusinessException("Ngành học không tồn tại"));

        // 5. Tạo account giáo viên
        Account teacher = new Account();
        teacher.setUsername(request.getUsername());
        teacher.setEmail(request.getEmail());

        // mật khẩu mặc định
        teacher.setPassword(passwordEncoder.encode("123456"));

        teacher.setFirstName(request.getFirstName());
        teacher.setLastName(request.getLastName());
        teacher.setDateOfBirth(request.getDateOfBirth());
        teacher.setPhoneNumber(request.getPhoneNumber());
        teacher.setPlaceOfBirth(request.getPlaceOfBirth());
        teacher.setAcademicYear(request.getAcademicYear());
        teacher.setTeacherCode(request.getTeacherCode());
        teacher.setMajor(major);
        teacher.setRole(Role.TEACHER);
        return accountRepository.save(teacher);
    }

    @Override
    public Account updateTeacher(Integer id, UpdateTeacherRequest request) {

        Account teacher = accountRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy giáo viên với ID: " + id));

        // ===== EMAIL =====
        if (!teacher.getEmail().equals(request.getEmail())) {
            if (accountRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException("Email đã tồn tại");
            }
            teacher.setEmail(request.getEmail());
        }

        // ===== PHONE =====
        if (!teacher.getPhoneNumber().equals(request.getPhoneNumber())) {
            if (accountRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new BusinessException("Số điện thoại đã tồn tại");
            }
            teacher.setPhoneNumber(request.getPhoneNumber());
        }

        // ===== FIRST NAME =====
        if (!teacher.getFirstName().equals(request.getFirstName())) {
            teacher.setFirstName(request.getFirstName());
        }

        // ===== LAST NAME =====
        if (!teacher.getLastName().equals(request.getLastName())) {
            teacher.setLastName(request.getLastName());
        }

        // ===== PLACE OF BIRTH =====
        if (!teacher.getPlaceOfBirth().equals(request.getPlaceOfBirth())) {
            teacher.setPlaceOfBirth(request.getPlaceOfBirth());
        }

        // ===== ACADEMIC YEAR =====
        if (!teacher.getAcademicYear().equals(request.getAcademicYear())) {
            teacher.setAcademicYear(request.getAcademicYear());
        }

        // ===== MAJOR =====
        if (!teacher.getMajor().getId().equals(request.getMajorId())) {
            Major major = majorRepository.findById(request.getMajorId())
                    .orElseThrow(
                            () -> new BusinessException("Ngành học không tồn tại với ID: " + request.getMajorId()));
            teacher.setMajor(major);
        }

        return accountRepository.save(teacher);
    }

    @Override
    public void deleteTeacher(Integer id) {
        if (!accountRepository.existsById(id)) {
            throw new BusinessException("Giáo viên không tồn tại với ID: " + id);
        }
        accountRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void changeMyPassword(Authentication authentication, ChangePasswordRequest request) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("Unauthorized");
        }
        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username);
        if (account == null) {
            throw new BusinessException("User không tồn tại");
        }
        // 1️⃣ Kiểm tra mật khẩu cũ
        if (!passwordEncoder.matches(request.getOldPassword(), account.getPassword())) {
            throw new BusinessException("Mật khẩu cũ không đúng");
        }
        // 2️⃣ Không cho đặt mật khẩu giống mật khẩu cũ (khuyến nghị)
        if (passwordEncoder.matches(request.getNewPassword(), account.getPassword())) {
            throw new BusinessException("Mật khẩu mới không được trùng mật khẩu cũ");
        }
        // 3️⃣ Cập nhật mật khẩu mới
        account.setPassword(passwordEncoder.encode(request.getNewPassword()));
        accountRepository.save(account);
    }

    @Override
    @Transactional
    public void updateMyInfo(Authentication authentication, UpdateTeacherRequest request) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("Unauthorized");
        }

        String username = authentication.getName();

        Account teacher = accountRepository.findByUsername(username);
        if (teacher == null) {
            throw new BusinessException("User không tồn tại");
        }

        // ===== EMAIL =====
        if (request.getEmail() != null &&
                !request.getEmail().equals(teacher.getEmail())) {

            if (accountRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException("Email đã tồn tại");
            }
            teacher.setEmail(request.getEmail());
        }

        // ===== PHONE =====
        if (request.getPhoneNumber() != null &&
                !request.getPhoneNumber().equals(teacher.getPhoneNumber())) {

            if (accountRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                throw new BusinessException("Số điện thoại đã tồn tại");
            }
            teacher.setPhoneNumber(request.getPhoneNumber());
        }

        // ===== FIRST NAME =====
        if (request.getFirstName() != null) {
            teacher.setFirstName(request.getFirstName());
        }

        // ===== LAST NAME =====
        if (request.getLastName() != null) {
            teacher.setLastName(request.getLastName());
        }

        // ===== PLACE OF BIRTH =====
        if (request.getPlaceOfBirth() != null) {
            teacher.setPlaceOfBirth(request.getPlaceOfBirth());
        }

        // ===== ACADEMIC YEAR =====
        if (request.getAcademicYear() != null) {
            teacher.setAcademicYear(request.getAcademicYear());
        }

        // ===== DATE OF BIRTH =====
        if (request.getDateOfBirth() != null) {
            teacher.setDateOfBirth(request.getDateOfBirth());
        }

        // ===== MAJOR =====
        if (request.getMajorId() != null &&
                (teacher.getMajor() == null ||
                        !teacher.getMajor().getId().equals(request.getMajorId()))) {

            Major major = majorRepository.findById(request.getMajorId())
                    .orElseThrow(
                            () -> new BusinessException("Ngành học không tồn tại với ID: " + request.getMajorId()));

            teacher.setMajor(major);
        }

        accountRepository.save(teacher);
    }

    @Override
    public UserInfoResponse getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("Unauthorized");
        }

        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username);

        if (account == null) {
            throw new BusinessException("User not found");
        }

        // Tạo trực tiếp UserInfoResponse mà không dùng accountMapper
        UserInfoResponse response = new UserInfoResponse();
        response.setId(account.getId());
        response.setFirstName(account.getFirstName());
        response.setLastName(account.getLastName());
        response.setEmail(account.getEmail());
        response.setDateOfBirth(account.getDateOfBirth());
        response.setPhoneNumber(account.getPhoneNumber());
        response.setPlaceOfBirth(account.getPlaceOfBirth());
        response.setAcademicYear(account.getAcademicYear());
        response.setTeacherCode(account.getTeacherCode());
        response.setMajorId(account.getMajor() != null ? account.getMajor().getId() : null);
        response.setAvatarUrl(account.getAvatarUrl());
        return response;
    }

    @Override
    public UserInfoResponse getMyInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return getCurrentUser(authentication);
    }

    @Override
    @Transactional
    public void updateMyAvatar(Authentication authentication, MultipartFile file) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("Unauthorized");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Vui lòng chọn ảnh để upload");
        }

        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username);
        if (account == null) {
            throw new BusinessException("User không tồn tại");
        }

        try {
            // 1. Nếu đã có avatar cũ, xóa ảnh cũ trên Cloudinary
            if (account.getAvatarId() != null) {
                cloudinaryService.delete(account.getAvatarId());
            }

            // 2. Upload ảnh mới
            var uploadResult = cloudinaryService.upload(file);
            String url = (String) uploadResult.get("url");
            String publicId = (String) uploadResult.get("public_id");

            // 3. Cập nhật vào DB
            account.setAvatarUrl(url);
            account.setAvatarId(publicId);
            accountRepository.save(account);

        } catch (Exception e) {
            throw new BusinessException("Lỗi khi upload ảnh lên Cloudinary: " + e.getMessage());
        }
    }
}
