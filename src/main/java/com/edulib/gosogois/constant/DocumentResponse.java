package com.edulib.gosogois.constant;

import com.edulib.gosogois.model.Status;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentResponse {
    private Integer id;
    private String title;
    private String author;
    private Integer majorId;
    private Integer accountId;
    private String fileUrl;
    private Status status;
}