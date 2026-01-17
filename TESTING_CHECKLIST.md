# ✅ Checklist - Kiểm tra hệ thống lưu trữ PDF

## Trước khi test

- [ ] Khởi động lại Spring Boot application
- [ ] Kiểm tra thư mục `uploads/documents/` đã được tạo tự động

## Test Upload Document

### 1. Upload document mới
```bash
POST http://localhost:8080/api/v1/document
Content-Type: multipart/form-data
Authorization: Bearer {your-token}

Body:
- title: "Test Document"
- author: "Test Author"
- academic_year: 2024
- major_id: 1
- file: [chọn file PDF]
```

**Kết quả mong đợi:**
- [ ] Status: 200 OK
- [ ] Response có `fileUrl` dạng: `http://localhost:8080/api/v1/document/files/{uuid}.pdf`
- [ ] File được lưu trong thư mục `uploads/documents/`

### 2. Kiểm tra file đã lưu
- [ ] Mở thư mục `d:\GoSoGois\uploads\documents\`
- [ ] Thấy file PDF với tên dạng UUID (vd: `123e4567-e89b-12d3-a456-426614174000.pdf`)

### 3. Xem PDF trong trình duyệt
- [ ] Copy URL từ `fileUrl` trong response
- [ ] Paste vào trình duyệt
- [ ] **KHÔNG cần login** (đã fix lỗi 401)
- [ ] PDF hiển thị trực tiếp trong trình duyệt (inline)

### 4. Test Update Document
```bash
PUT http://localhost:8080/api/v1/document/{id}
Content-Type: multipart/form-data
Authorization: Bearer {your-token}

Body:
- title: "Updated Title"
- author: "Updated Author"
- academic_year: 2024
- major_id: 1
- file: [chọn file PDF mới - optional]
```

**Kết quả mong đợi:**
- [ ] Nếu upload file mới: `fileUrl` được cập nhật với tên file mới
- [ ] Nếu không upload file: `fileUrl` giữ nguyên

## Kiểm tra Security

### Test truy cập file KHÔNG cần authentication
```bash
GET http://localhost:8080/api/v1/document/files/{fileName}.pdf
# KHÔNG cần header Authorization
```

**Kết quả mong đợi:**
- [ ] Status: 200 OK (KHÔNG phải 401)
- [ ] Content-Type: application/pdf
- [ ] File PDF hiển thị

## Kiểm tra lỗi

### 1. File không tồn tại
```bash
GET http://localhost:8080/api/v1/document/files/nonexistent.pdf
```
**Kết quả mong đợi:**
- [ ] Status: 404 Not Found

### 2. Upload file không phải PDF
```bash
POST http://localhost:8080/api/v1/document
# Upload file .txt hoặc .jpg
```
**Kết quả mong đợi:**
- [ ] Status: 400 Bad Request
- [ ] Message: "Không đúng định dạng PDF"

### 3. Upload file quá lớn (>10MB)
**Kết quả mong đợi:**
- [ ] Status: 400 Bad Request
- [ ] Message về kích thước file

## Kiểm tra Database

- [ ] Mở database và xem bảng `document`
- [ ] Cột `file_url` chứa URL hoàn chỉnh dạng:
  ```
  http://localhost:8080/api/v1/document/files/{uuid}.pdf
  ```

## Kiểm tra Frontend (nếu có)

- [ ] Sau khi upload thành công, hiển thị link PDF
- [ ] Click vào link PDF mở được trong tab mới
- [ ] PDF hiển thị inline (không tải xuống)

## Troubleshooting

### Nếu gặp lỗi 401 khi xem PDF:
1. Kiểm tra `SecurityConfig.java`
2. Đảm bảo có dòng: `"/api/v1/document/files/**"` trong `permitAll()`
3. Khởi động lại application

### Nếu không tìm thấy file:
1. Kiểm tra thư mục `uploads/documents/` có tồn tại không
2. Kiểm tra file có được tạo trong thư mục không
3. Kiểm tra `application.yml` có cấu hình `file.upload-dir` đúng không

### Nếu file không hiển thị inline:
1. Kiểm tra header `Content-Disposition: inline`
2. Kiểm tra `Content-Type: application/pdf`
3. Thử với trình duyệt khác

## ✨ Hoàn thành!

Nếu tất cả các bước trên đều PASS, hệ thống đã hoạt động hoàn hảo! 🎉
