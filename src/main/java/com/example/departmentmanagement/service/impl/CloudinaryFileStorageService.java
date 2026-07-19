package com.example.departmentmanagement.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.departmentmanagement.exception.FileStorageException;
import com.example.departmentmanagement.service.FileStorageService;
import java.io.IOException;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CloudinaryFileStorageService implements FileStorageService {

    private final Cloudinary cloudinary;

    public CloudinaryFileStorageService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @Override
    public String upload(MultipartFile file, String folder) {
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                file.getBytes(),
                ObjectUtils.asMap("folder", folder, "resource_type", "auto")
            );
            Object secureUrl = result.get("secure_url");
            if (!(secureUrl instanceof String url) || url.isBlank()) {
                throw new FileStorageException("Cloudinary không trả về URL của file");
            }
            return url;
        } catch (FileStorageException exception) {
            throw exception;
        } catch (IOException | RuntimeException exception) {
            throw new FileStorageException("Không thể lưu file", exception);
        }
    }
}
