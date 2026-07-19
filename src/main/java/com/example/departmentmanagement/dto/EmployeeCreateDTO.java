package com.example.departmentmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record EmployeeCreateDTO(
    @NotBlank(message = "Họ tên không được để trống")
    String fullName,

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không hợp lệ")
    String email,

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "Số điện thoại không hợp lệ")
    String phone,

    @NotNull(message = "Lương không được để trống")
    @Min(value = 5_000_000, message = "Lương phải từ 5000000")
    Long salary,

    @NotNull(message = "Phòng ban không được để trống")
    Long departmentId
) {
}
