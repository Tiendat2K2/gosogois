package com.edulib.gosogois.exception;

import com.edulib.gosogois.constant.BaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Business / Custom validation exception → 400
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<BaseResponse<Void>> handleBusinessException(BusinessException ex) {
        BaseResponse<Void> response = new BaseResponse<>(null, ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 2. Spring validation exception → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse<Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        List<String> fullMessages = new ArrayList<>();
        for (FieldError error : fieldErrors) {
            String combinedMessage = error.getField() + ": " + error.getDefaultMessage();
            fullMessages.add(combinedMessage);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new BaseResponse<>(null, "Validation Failed: " + fullMessages));
    }
    // 3. AccessDenied → 403
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<BaseResponse<Void>> handleAccessDenied(org.springframework.security.access.AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new BaseResponse<>(null, "Bạn không có quyền truy cập"));
    }

    // 4. Exception khác (server error) → 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<Object>> handleAllOtherExceptions(Exception ex) {
        ex.printStackTrace(); // log ra console cho debug
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new BaseResponse<>(null, "Lỗi hệ thống, vui lòng thử lại sau"));
    }
}
