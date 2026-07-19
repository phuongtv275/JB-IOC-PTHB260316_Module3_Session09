package com.example.departmentmanagement.dto;

import com.example.departmentmanagement.model.Employee;

public record EmployeeResponse(
    Long id,
    String fullName,
    String email,
    String phone,
    Long salary,
    Long departmentId,
    String avatarUrl
) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
            employee.getId(),
            employee.getFullName(),
            employee.getEmail(),
            employee.getPhone(),
            employee.getSalary(),
            employee.getDepartment().getId(),
            employee.getAvatarUrl()
        );
    }
}
