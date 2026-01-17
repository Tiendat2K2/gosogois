package com.edulib.gosogois.dto.request.Document;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDocumentRequest {
    @NotBlank(message = "title không được để trống")
    @Schema(description = "Title of the document")
    private String title;

    @NotBlank(message = "author không được để trống")
    @Schema(description = "Author name")
    private String author;

    @NotNull(message = "academic_year không được để trống")
    @Schema(description = "Academic year (e.g., 2024)")
    private Integer academic_year;

    @NotNull(message = "major_id không được để trống")
    @Schema(description = "ID of the major")
    private Integer major_id;
}
