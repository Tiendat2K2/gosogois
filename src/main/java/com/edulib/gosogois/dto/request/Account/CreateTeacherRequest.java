package com.edulib.gosogois.dto.request.Account;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
@Getter
@Setter
public class CreateTeacherRequest {

    @NotBlank(message = "Username không được để trống")
    private String username;

    @NotBlank(message = "Password không được để trống")
    @NotBlank(message = "Mã giáo viên không được để trống")
    private String teacherCode;
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;
    @NotBlank(message = "Họ không được để trống")
    private String lastName;  // họ (Nguyễn)
    @NotBlank(message = "Tên không được để trống")
    private String firstName; // tên chính (An)

    @NotNull(message = "Ngày sinh không được để trống")
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate dateOfBirth;
    @NotBlank(message = "Số điện thoại không được để trống")
    private String phoneNumber;
    @NotBlank(message = "Nơi sinh không được để trống")
    private String placeOfBirth;
    @NotNull(message = "Ngành học không được để trống")
    private Integer majorId;
    @NotNull(message = "Niên khóa không được để trống")
    private Integer academicYear;
}
