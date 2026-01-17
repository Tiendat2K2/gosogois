package com.edulib.gosogois.dto.request.Major;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
public class UpdateMajorRequest {
    @NotBlank(message = "name must not be empty")
    private String name;
}
