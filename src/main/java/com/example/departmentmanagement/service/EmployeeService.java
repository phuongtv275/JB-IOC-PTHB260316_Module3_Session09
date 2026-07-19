package com.example.departmentmanagement.service;

import com.example.departmentmanagement.dto.EmployeeCreateDTO;
import com.example.departmentmanagement.model.Employee;
import org.springframework.web.multipart.MultipartFile;

public interface EmployeeService {

    Employee createEmployee(EmployeeCreateDTO request);

    Employee uploadAvatar(Long employeeId, MultipartFile file);
}
