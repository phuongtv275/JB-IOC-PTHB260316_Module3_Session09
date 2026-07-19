package com.example.departmentmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

public record CandidateApplyDTO(
    @NotBlank(message = "Tên ứng viên không được để trống")
    String name,

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    String email,

    MultipartFile cvFile
) {
}
