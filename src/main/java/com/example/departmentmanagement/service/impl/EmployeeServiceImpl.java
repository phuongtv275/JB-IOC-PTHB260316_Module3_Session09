package com.example.departmentmanagement.service.impl;

import com.example.departmentmanagement.dto.EmployeeCreateDTO;
import com.example.departmentmanagement.exception.DuplicateResourceException;
import com.example.departmentmanagement.exception.InvalidFileException;
import com.example.departmentmanagement.exception.ResourceNotFoundException;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.model.Employee;
import com.example.departmentmanagement.repository.DepartmentRepository;
import com.example.departmentmanagement.repository.EmployeeRepository;
import com.example.departmentmanagement.service.EmployeeService;
import com.example.departmentmanagement.service.FileStorageService;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final long MAX_AVATAR_SIZE = 2L * 1024 * 1024;
    private static final Set<String> AVATAR_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final FileStorageService fileStorageService;

    public EmployeeServiceImpl(
        EmployeeRepository employeeRepository,
        DepartmentRepository departmentRepository,
        FileStorageService fileStorageService
    ) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public Employee createEmployee(EmployeeCreateDTO request) {
        Department department = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Phòng ban không tồn tại"));
        if (employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email đã được sử dụng");
        }
        Employee employee = Employee.create(
            request.fullName(),
            request.email(),
            request.phone(),
            request.salary(),
            department
        );
        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public Employee uploadAvatar(Long employeeId, MultipartFile file) {
        Employee employee = employeeRepository.findById(employeeId)
            .orElseThrow(() -> new ResourceNotFoundException("Nhân viên không tồn tại"));
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File ảnh không được để trống");
        }
        if (file.getSize() >= MAX_AVATAR_SIZE) {
            throw new InvalidFileException("Kích thước file phải nhỏ hơn 2MB");
        }
        String filename = file.getOriginalFilename();
        String lowercaseName = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        if (!lowercaseName.endsWith(".jpg")
            && !lowercaseName.endsWith(".jpeg")
            && !lowercaseName.endsWith(".png")) {
            throw new InvalidFileException("Định dạng file không hợp lệ");
        }
        if (!AVATAR_CONTENT_TYPES.contains(file.getContentType())) {
            throw new InvalidFileException("Định dạng file không hợp lệ");
        }
        String avatarUrl = fileStorageService.upload(file, "department-management/avatars");
        employee.updateAvatar(avatarUrl);
        return employee;
    }
}
