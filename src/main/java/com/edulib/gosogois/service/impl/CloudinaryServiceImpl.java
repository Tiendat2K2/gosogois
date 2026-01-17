package com.edulib.gosogois.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.edulib.gosogois.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    private final Cloudinary cloudinary;

    /**
     * Upload file PDF (hoặc các loại file raw) lên Cloudinary
     * Trả về Map bao gồm secure_url, public_id, và các thông tin khác
     */
    @Override
    public Map<?, ?> upload(MultipartFile file) throws IOException {
        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap(
                        "resource_type", "raw",      // bắt buộc cho PDF
                        "type", "upload",            // public, tránh lỗi 401
                        "folder", "documents",       // lưu vào folder documents
                        "use_filename", true,        // giữ tên file gốc
                        "unique_filename", false,    // không tạo tên ngẫu nhiên
                        "overwrite", true            // nếu upload lại cùng tên, ghi đè
                ));

        return uploadResult;
    }

    /**
     * Upload file PDF và trả về luôn link mở trực tiếp
     */
    public String uploadAndGetUrl(MultipartFile file) throws IOException {
        Map<?, ?> uploadResult = upload(file);
        return (String) uploadResult.get("secure_url"); // link public mở trực tiếp PDF
    }

    /**
     * Xóa file khỏi Cloudinary theo public_id
     */
    @Override
    public Map<?, ?> delete(String publicId) throws IOException {
        return cloudinary.uploader().destroy(publicId, ObjectUtils.asMap(
                "resource_type", "raw" // bắt buộc xóa file raw
        ));
    }
}
