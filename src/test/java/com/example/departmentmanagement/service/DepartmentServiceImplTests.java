package com.example.departmentmanagement.service;

import com.example.departmentmanagement.dto.DepartmentDTO;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.repository.DepartmentRepository;
import com.example.departmentmanagement.service.impl.DepartmentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceImplTests {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentServiceImpl departmentService;

    @Test
    void createDepartment_whenRequestIsValid_shouldSaveDepartment() {
        var request = new DepartmentDTO("Human Resources", "People operations");
        when(departmentRepository.save(any(Department.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Department result = departmentService.createDepartment(request);

        assertThat(result.getName()).isEqualTo("Human Resources");
        assertThat(result.getDescription()).isEqualTo("People operations");
        verify(departmentRepository).save(any(Department.class));
    }
}
