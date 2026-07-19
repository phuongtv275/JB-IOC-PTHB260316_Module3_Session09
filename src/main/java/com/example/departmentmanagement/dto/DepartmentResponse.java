package com.example.departmentmanagement.dto;

import com.example.departmentmanagement.model.Department;

public record DepartmentResponse(Long id, String name, String description) {

    public static DepartmentResponse from(Department department) {
        return new DepartmentResponse(
            department.getId(),
            department.getName(),
            department.getDescription()
        );
    }
}
