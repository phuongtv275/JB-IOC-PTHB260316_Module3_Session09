package com.example.departmentmanagement.service.impl;

import com.example.departmentmanagement.dto.DepartmentDTO;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.repository.DepartmentRepository;
import com.example.departmentmanagement.service.DepartmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public Department createDepartment(DepartmentDTO request) {
        return departmentRepository.save(Department.create(request.name(), request.description()));
    }
}
