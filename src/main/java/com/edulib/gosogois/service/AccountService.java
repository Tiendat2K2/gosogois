package com.edulib.gosogois.service;
import com.edulib.gosogois.constant.UserInfoResponse;
import com.edulib.gosogois.dto.request.Account.ChangePasswordRequest;
import com.edulib.gosogois.dto.request.Account.CreateTeacherRequest;
import com.edulib.gosogois.dto.request.Account.UpdateTeacherRequest;
import com.edulib.gosogois.model.Account;
import org.springframework.security.core.Authentication; // <-- sửa ở đây
import org.springframework.web.multipart.MultipartFile;
public interface AccountService {
    long countTeachers();
    Account getAccountid(Integer id);

    Account createTeacher(CreateTeacherRequest request);

    Account updateTeacher(Integer id, UpdateTeacherRequest request);

    void deleteTeacher(Integer id);

    void changeMyPassword(Authentication authentication, ChangePasswordRequest request);

    void updateMyInfo(Authentication authentication, UpdateTeacherRequest request);

    // tìm kiếm theo id
    UserInfoResponse getCurrentUser(Authentication authentication);

    UserInfoResponse getMyInfo();

    void updateMyAvatar(Authentication authentication, MultipartFile file);

}
