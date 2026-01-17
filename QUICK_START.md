# ⚡ Quick Start - Xem PDF

## 🎯 Cách đơn giản nhất

### Xem PDF theo ID:
```
http://localhost:8080/api/v1/document/view/{id}
```

**Ví dụ:**
```
http://localhost:8080/api/v1/document/view/1
http://localhost:8080/api/v1/document/view/2
http://localhost:8080/api/v1/document/view/3
```

### Trong HTML:
```html
<a href="http://localhost:8080/api/v1/document/view/1" target="_blank">
    Xem tài liệu
</a>
```

### Trong JavaScript:
```javascript
// Mở PDF trong tab mới
window.open(`http://localhost:8080/api/v1/document/view/${documentId}`, '_blank');
```

### Trong React:
```jsx
<a 
  href={`http://localhost:8080/api/v1/document/view/${doc.id}`}
  target="_blank"
>
  📄 Xem PDF
</a>
```

## ✅ Đặc điểm

- ✅ **KHÔNG cần login**
- ✅ Chỉ cần biết ID của document
- ✅ Tự động redirect đến file PDF
- ✅ Hiển thị inline trong trình duyệt

## 🔧 Các file đã cấu hình

1. ✅ `WebConfig.java` - Public thư mục `/files/**`
2. ✅ `SecurityConfig.java` - Cho phép truy cập không cần authentication
3. ✅ `DocumentController.java` - Endpoint `/view/{id}`
4. ✅ `FileStorageServiceImpl.java` - Tạo URL `/files/{fileName}`

## 🚀 Test ngay

1. Khởi động lại Spring Boot
2. Upload 1 document (nhận ID, ví dụ: 1)
3. Mở trình duyệt: `http://localhost:8080/api/v1/document/view/1`
4. PDF sẽ hiển thị! 🎉

---

📖 Xem thêm chi tiết: `FILE_STORAGE_README.md`
