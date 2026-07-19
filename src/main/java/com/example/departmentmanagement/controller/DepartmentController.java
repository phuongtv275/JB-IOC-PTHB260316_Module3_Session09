package com.example.departmentmanagement.controller;

import com.example.departmentmanagement.dto.ApiResponse;
import com.example.departmentmanagement.dto.DepartmentDTO;
import com.example.departmentmanagement.dto.DepartmentResponse;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
        @Valid @RequestBody DepartmentDTO request
    ) {
        Department department = departmentService.createDepartment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo phòng ban thành công", DepartmentResponse.from(department)));
    }
}
