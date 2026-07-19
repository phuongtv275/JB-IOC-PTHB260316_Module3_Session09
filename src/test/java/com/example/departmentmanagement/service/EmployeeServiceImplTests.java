package com.example.departmentmanagement.service;

import com.example.departmentmanagement.dto.EmployeeCreateDTO;
import com.example.departmentmanagement.exception.DuplicateResourceException;
import com.example.departmentmanagement.exception.InvalidFileException;
import com.example.departmentmanagement.exception.ResourceNotFoundException;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.model.Employee;
import com.example.departmentmanagement.repository.DepartmentRepository;
import com.example.departmentmanagement.repository.EmployeeRepository;
import com.example.departmentmanagement.service.impl.EmployeeServiceImpl;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTests {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void createEmployee_whenRequestIsValid_shouldSaveLinkedEmployee() {
        var request = new EmployeeCreateDTO(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            1L
        );
        Department department = Department.create("Engineering", "Software development");
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
        when(employeeRepository.existsByEmail("an@example.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.createEmployee(request);

        assertThat(result.getFullName()).isEqualTo("Nguyễn Văn An");
        assertThat(result.getDepartment()).isSameAs(department);
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_whenDepartmentDoesNotExist_shouldThrowResourceNotFound() {
        var request = new EmployeeCreateDTO(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            999L
        );
        when(departmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.createEmployee(request))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Phòng ban không tồn tại");
    }

    @Test
    void createEmployee_whenEmailAlreadyExists_shouldThrowDuplicateResource() {
        var request = new EmployeeCreateDTO(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            1L
        );
        when(departmentRepository.findById(1L))
            .thenReturn(Optional.of(Department.create("Engineering", null)));
        when(employeeRepository.existsByEmail("an@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(request))
            .isInstanceOf(DuplicateResourceException.class)
            .hasMessage("Email đã được sử dụng");
    }

    @Test
    void uploadAvatar_whenFileIsValid_shouldStoreUrlOnEmployee() {
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            Department.create("Engineering", null)
        );
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(fileStorageService.upload(file, "department-management/avatars"))
            .thenReturn("https://cdn.example.com/avatar.jpg");

        Employee result = employeeService.uploadAvatar(1L, file);

        assertThat(result.getAvatarUrl()).isEqualTo("https://cdn.example.com/avatar.jpg");
        verify(fileStorageService).upload(file, "department-management/avatars");
    }

    @Test
    void uploadAvatar_whenEmployeeDoesNotExist_shouldThrowResourceNotFound() {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.uploadAvatar(999L, file))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Nhân viên không tồn tại");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void uploadAvatar_whenExtensionIsNotAnImage_shouldRejectFile() {
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            Department.create("Engineering", null)
        );
        var file = new MockMultipartFile(
            "file",
            "resume.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> employeeService.uploadAvatar(1L, file))
            .isInstanceOf(InvalidFileException.class)
            .hasMessage("Định dạng file không hợp lệ");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void uploadAvatar_whenFileIsTwoMegabytes_shouldRejectFile() {
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            Department.create("Engineering", null)
        );
        var file = new MockMultipartFile(
            "file",
            "avatar.png",
            "image/png",
            new byte[2 * 1024 * 1024]
        );
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> employeeService.uploadAvatar(1L, file))
            .isInstanceOf(InvalidFileException.class)
            .hasMessage("Kích thước file phải nhỏ hơn 2MB");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void uploadAvatar_whenFileIsEmpty_shouldRejectFile() {
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            Department.create("Engineering", null)
        );
        var file = new MockMultipartFile("file", "avatar.png", "image/png", new byte[0]);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> employeeService.uploadAvatar(1L, file))
            .isInstanceOf(InvalidFileException.class)
            .hasMessage("File ảnh không được để trống");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void uploadAvatar_whenFileIsNull_shouldRejectFile() {
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            Department.create("Engineering", null)
        );
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> employeeService.uploadAvatar(1L, null))
            .isInstanceOf(InvalidFileException.class)
            .hasMessage("File ảnh không được để trống");
        verifyNoInteractions(fileStorageService);
    }

    @Test
    void uploadAvatar_whenMimeTypeDoesNotMatchImage_shouldRejectFile() {
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            Department.create("Engineering", null)
        );
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "application/pdf",
            "not-an-image".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> employeeService.uploadAvatar(1L, file))
            .isInstanceOf(InvalidFileException.class)
            .hasMessage("Định dạng file không hợp lệ");
        verifyNoInteractions(fileStorageService);
    }
}
