# 🎯 Hướng dẫn xem PDF theo ID

## Tổng quan

Hệ thống hiện có **3 cách** để truy cập file PDF:

### 1️⃣ Xem PDF theo Document ID (Đơn giản nhất - KHUYÊN DÙNG)
```
GET http://localhost:8080/api/v1/document/view/{id}
```

**Ví dụ:**
```
http://localhost:8080/api/v1/document/view/1
```

**Cách hoạt động:**
- Tự động redirect (302) đến URL của file PDF
- Không cần biết tên file
- Chỉ cần biết ID của document
- **KHÔNG cần login**

**Use case:**
- Click vào link từ danh sách document
- Share link document cho người khác
- Embed vào iframe

---

### 2️⃣ Truy cập trực tiếp qua ResourceHandler (Public folder)
```
GET http://localhost:8080/files/{fileName}
```

**Ví dụ:**
```
http://localhost:8080/files/123e4567-e89b-12d3-a456-426614174000.pdf
```

**Cách hoạt động:**
- Truy cập trực tiếp vào thư mục `uploads/documents/`
- Được cấu hình trong `WebConfig.java`
- **KHÔNG cần login**

**Use case:**
- Khi bạn đã có URL đầy đủ từ database
- Truy cập nhanh không qua API

---

### 3️⃣ Truy cập qua API endpoint (Backup)
```
GET http://localhost:8080/api/v1/document/files/{fileName}
```

**Ví dụ:**
```
http://localhost:8080/api/v1/document/files/123e4567-e89b-12d3-a456-426614174000.pdf
```

**Cách hoạt động:**
- Đọc file từ disk và trả về
- Được xử lý bởi `DocumentController`
- **KHÔNG cần login**

**Use case:**
- Backup khi ResourceHandler không hoạt động
- Cần thêm logic xử lý trước khi serve file

---

## 🚀 Cách sử dụng trong Frontend

### HTML - Click để xem PDF
```html
<!-- Cách 1: Dùng ID (Khuyên dùng) -->
<a href="http://localhost:8080/api/v1/document/view/1" target="_blank">
    Xem tài liệu #1
</a>

<!-- Cách 2: Dùng URL đầy đủ -->
<a href="http://localhost:8080/files/abc123.pdf" target="_blank">
    Xem PDF
</a>
```

### JavaScript - Fetch document và mở PDF
```javascript
// Lấy thông tin document
fetch('http://localhost:8080/api/v1/document/1')
  .then(res => res.json())
  .then(data => {
    const fileUrl = data.data.fileUrl;
    // Mở PDF trong tab mới
    window.open(fileUrl, '_blank');
  });

// HOẶC đơn giản hơn - dùng ID trực tiếp
window.open('http://localhost:8080/api/v1/document/view/1', '_blank');
```

### React - Hiển thị danh sách document
```jsx
function DocumentList({ documents }) {
  return (
    <div>
      {documents.map(doc => (
        <div key={doc.id}>
          <h3>{doc.title}</h3>
          <p>Tác giả: {doc.author}</p>
          
          {/* Cách 1: Dùng ID */}
          <a 
            href={`http://localhost:8080/api/v1/document/view/${doc.id}`}
            target="_blank"
            rel="noopener noreferrer"
          >
            📄 Xem PDF
          </a>
          
          {/* Cách 2: Dùng fileUrl từ database */}
          <a 
            href={doc.fileUrl}
            target="_blank"
            rel="noopener noreferrer"
          >
            📄 Xem PDF (Direct)
          </a>
        </div>
      ))}
    </div>
  );
}
```

### Embed PDF trong iframe
```html
<!-- Dùng ID -->
<iframe 
  src="http://localhost:8080/api/v1/document/view/1" 
  width="100%" 
  height="600px"
  frameborder="0">
</iframe>

<!-- Dùng URL trực tiếp -->
<iframe 
  src="http://localhost:8080/files/abc123.pdf" 
  width="100%" 
  height="600px"
  frameborder="0">
</iframe>
```

---

## 📊 So sánh các cách

| Cách | URL | Cần biết | Ưu điểm | Nhược điểm |
|------|-----|----------|---------|------------|
| **View by ID** | `/api/v1/document/view/{id}` | Chỉ cần ID | Đơn giản nhất, dễ share | Thêm 1 redirect |
| **ResourceHandler** | `/files/{fileName}` | Tên file | Nhanh nhất, direct access | Phải biết tên file |
| **API Endpoint** | `/api/v1/document/files/{fileName}` | Tên file | Có thể thêm logic | Chậm hơn ResourceHandler |

---

## ✅ Khuyến nghị

### Cho Frontend Developer:
**Dùng cách 1 - View by ID**
```javascript
const viewPdfUrl = `http://localhost:8080/api/v1/document/view/${documentId}`;
```

**Lý do:**
- ✅ Đơn giản nhất
- ✅ Chỉ cần biết ID
- ✅ Dễ share link
- ✅ Không cần parse URL từ database

### Cho Backend Developer:
**Lưu URL đầy đủ vào database**
```java
// URL được tạo tự động: http://localhost:8080/files/abc123.pdf
document.setFileUrl(fileUrl);
```

**Lý do:**
- ✅ Có thể dùng cả 2 cách (by ID hoặc direct URL)
- ✅ Linh hoạt cho nhiều use case

---

## 🔧 Cấu hình đã thực hiện

### 1. WebConfig.java
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:uploads/documents/");
    }
}
```

### 2. SecurityConfig.java
```java
.requestMatchers(
    "/api/v1/document/view/**",  // View by ID
    "/api/v1/document/files/**", // API endpoint
    "/files/**"                   // ResourceHandler
).permitAll()
```

### 3. DocumentController.java
```java
@GetMapping("/view/{id}")
public ResponseEntity<?> viewDocumentPdf(@PathVariable Integer id) {
    Document document = documentService.getDocumentById(id);
    return ResponseEntity.status(302)
            .header("Location", document.getFileUrl())
            .build();
}
```

---

## 🎉 Kết luận

Bây giờ bạn có thể:
1. ✅ **Click vào link với ID** để xem PDF
2. ✅ **Share link** cho người khác (không cần login)
3. ✅ **Embed PDF** vào trang web
4. ✅ **Truy cập trực tiếp** vào file

**URL đơn giản nhất:**
```
http://localhost:8080/api/v1/document/view/1
```

Chỉ cần thay `1` bằng ID của document bạn muốn xem! 🚀
