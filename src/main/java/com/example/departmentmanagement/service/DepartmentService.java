package com.example.departmentmanagement.service;

import com.example.departmentmanagement.dto.DepartmentDTO;
import com.example.departmentmanagement.model.Department;

public interface DepartmentService {

    Department createDepartment(DepartmentDTO request);
}
