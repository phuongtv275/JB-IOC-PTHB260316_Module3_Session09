package com.example.departmentmanagement.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.example.departmentmanagement.exception.FileStorageException;
import com.example.departmentmanagement.service.impl.CloudinaryFileStorageService;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CloudinaryFileStorageServiceTests {

    @Mock
    private Cloudinary cloudinary;

    @Mock
    private Uploader uploader;

    @InjectMocks
    private CloudinaryFileStorageService fileStorageService;

    @BeforeEach
    void setUp() {
        when(cloudinary.uploader()).thenReturn(uploader);
    }

    @Test
    void upload_whenCloudinarySucceeds_shouldReturnSecureUrl() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(uploader.upload(any(byte[].class), argThat(options ->
            "department-management/avatars".equals(options.get("folder"))
        ))).thenReturn(Map.of("secure_url", "https://cdn.example.com/avatar.jpg"));

        String result = fileStorageService.upload(file, "department-management/avatars");

        assertThat(result).isEqualTo("https://cdn.example.com/avatar.jpg");
    }

    @Test
    void upload_whenCloudinaryRejectsRequest_shouldWrapFailure() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(uploader.upload(any(byte[].class), anyMap()))
            .thenThrow(new RuntimeException("Cloudinary rejected request"));

        assertThatThrownBy(() -> fileStorageService.upload(file, "department-management/avatars"))
            .isInstanceOf(FileStorageException.class)
            .hasMessage("Không thể lưu file")
            .hasCauseInstanceOf(RuntimeException.class);
    }
}
