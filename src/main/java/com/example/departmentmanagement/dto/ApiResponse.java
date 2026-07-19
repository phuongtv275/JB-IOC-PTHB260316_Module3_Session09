package com.example.departmentmanagement.dto;

public record ApiResponse<T>(String status, String message, T data) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>("SUCCESS", message, data);
    }

    public static <T> ApiResponse<T> fail(String message, T data) {
        return new ApiResponse<>("FAIL", message, data);
    }
}
