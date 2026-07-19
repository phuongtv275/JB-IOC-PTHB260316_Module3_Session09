package com.example.departmentmanagement.integration;

import com.example.departmentmanagement.config.TestcontainersConfiguration;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.model.Employee;
import com.example.departmentmanagement.repository.DepartmentRepository;
import com.example.departmentmanagement.repository.EmployeeRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(TestcontainersConfiguration.class)
@Transactional
class EmployeePersistenceIntegrationTests {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveEmployee_shouldPersistDepartmentForeignKey() {
        Department department = departmentRepository.saveAndFlush(
            Department.create("Engineering", "Software development")
        );
        Employee employee = employeeRepository.saveAndFlush(Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            department
        ));
        Long employeeId = employee.getId();
        Long departmentId = department.getId();
        entityManager.clear();

        Employee reloaded = employeeRepository.findById(employeeId).orElseThrow();

        assertThat(reloaded.getDepartment().getId()).isEqualTo(departmentId);
        assertThat(reloaded.getDepartment().getName()).isEqualTo("Engineering");
    }
}
