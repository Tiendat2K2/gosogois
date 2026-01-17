package com.edulib.gosogois.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:uploads/documents}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lấy đường dẫn tuyệt đối của thư mục uploads
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String uploadPathString = uploadPath.toUri().toString();

        // Cấu hình để public thư mục uploads/documents
        // URL: /files/** sẽ map vào thư mục uploads/documents/
        registry.addResourceHandler("/files/**")
                .addResourceLocations(uploadPathString + "/")
                .setCachePeriod(3600); // Cache 1 giờ

        System.out.println("✅ Đã cấu hình public thư mục: " + uploadPathString);
    }
}
