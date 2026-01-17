package com.edulib.gosogois.constant;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class UserInfoResponse {
    private Integer id;
    private String firstName;
    private String lastName;
    private String teacherCode;
    private String email;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String placeOfBirth;
    private Integer academicYear;
    private Integer majorId;
    private String avatarUrl;
    // Tên Ngành / Khoa
}
