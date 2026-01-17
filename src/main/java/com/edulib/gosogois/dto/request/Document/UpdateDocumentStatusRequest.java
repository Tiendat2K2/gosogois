package com.edulib.gosogois.dto.request.Document;

import com.edulib.gosogois.model.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDocumentStatusRequest {
    @NotNull(message = "status không được để trống")
    private Status status;
}
