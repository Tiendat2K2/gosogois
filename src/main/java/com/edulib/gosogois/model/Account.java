package com.edulib.gosogois.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Setter
@Getter
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false, unique = true)
    @JsonIgnore
    private String username;
    @Column(nullable = false)
    @JsonIgnore
    private String password;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    @Column(name = "place_of_birth")
    private String placeOfBirth;
    @Column(name = "academic_year")
    private Integer academicYear;
    @Column(name = "phone_number", nullable = false, unique = true)
    private String phoneNumber;
    @Column(name = "teacher_code")
    private String teacherCode;
    @ManyToOne
    @JoinColumn(name = "major_id")
    private Major major;
    @Column(name = "avatar_id")
    private String avatarId;
    @Column(name = "avatar_url")
    private String avatarUrl;
    @Column(nullable = false)
    private Role role;
    @Column(name = "reset_token")
    private String resetToken;
    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;
    @Column(name = "otp_code")
    private String otpCode;
    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;
    @JsonIgnore
    @Column(name = "refresh_token")
    private String refreshToken;
}
