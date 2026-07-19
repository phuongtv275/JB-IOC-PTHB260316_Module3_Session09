package com.example.departmentmanagement.controller;

import com.example.departmentmanagement.dto.ApiResponse;
import com.example.departmentmanagement.dto.EmployeeCreateDTO;
import com.example.departmentmanagement.dto.EmployeeResponse;
import com.example.departmentmanagement.model.Employee;
import com.example.departmentmanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
        @Valid @RequestBody EmployeeCreateDTO request
    ) {
        Employee employee = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Tạo nhân viên thành công", EmployeeResponse.from(employee)));
    }

    @PutMapping(value = "/{id}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<EmployeeResponse> uploadAvatar(
        @PathVariable Long id,
        @RequestParam("file") MultipartFile file
    ) {
        Employee employee = employeeService.uploadAvatar(id, file);
        return ApiResponse.success("Cập nhật avatar thành công", EmployeeResponse.from(employee));
    }
}
