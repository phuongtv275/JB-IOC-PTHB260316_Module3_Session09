package com.example.departmentmanagement.controller;

import com.example.departmentmanagement.exception.DuplicateResourceException;
import com.example.departmentmanagement.exception.FileStorageException;
import com.example.departmentmanagement.exception.InvalidFileException;
import com.example.departmentmanagement.exception.ResourceNotFoundException;
import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.model.Employee;
import com.example.departmentmanagement.service.EmployeeService;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @Test
    void createEmployee_whenRequestIsValid_shouldReturn201() throws Exception {
        Department department = Department.create("Engineering", null);
        when(employeeService.createEmployee(any())).thenReturn(Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            department
        ));

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Nguyễn Văn An",
                      "email": "an@example.com",
                      "phone": "0912345678",
                      "salary": 8000000,
                      "departmentId": 1
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("SUCCESS"))
            .andExpect(jsonPath("$.message").value("Tạo nhân viên thành công"))
            .andExpect(jsonPath("$.data.email").value("an@example.com"));
    }

    @Test
    void createEmployee_whenPhoneIsInvalid_shouldReturnVietnameseValidationMessage() throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Nguyễn Văn An",
                      "email": "an@example.com",
                      "phone": "12345",
                      "salary": 8000000,
                      "departmentId": 1
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.data.phone").value("Số điện thoại không hợp lệ"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidEmployeeRequests")
    void createEmployee_whenFieldIsInvalid_shouldReturnFieldError(
        String scenario,
        String content,
        String field,
        String message
    ) throws Exception {
        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.data." + field).value(message));
    }

    @Test
    void createEmployee_whenDepartmentDoesNotExist_shouldReturn404() throws Exception {
        when(employeeService.createEmployee(any()))
            .thenThrow(new ResourceNotFoundException("Phòng ban không tồn tại"));

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeJson()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Phòng ban không tồn tại"));
    }

    @Test
    void createEmployee_whenEmailAlreadyExists_shouldReturn409() throws Exception {
        when(employeeService.createEmployee(any()))
            .thenThrow(new DuplicateResourceException("Email đã được sử dụng"));

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validEmployeeJson()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Email đã được sử dụng"));
    }

    @Test
    void uploadAvatar_whenFileIsValid_shouldReturn200() throws Exception {
        Department department = Department.create("Engineering", null);
        Employee employee = Employee.create(
            "Nguyễn Văn An",
            "an@example.com",
            "0912345678",
            8_000_000L,
            department
        );
        employee.updateAvatar("https://cdn.example.com/avatar.jpg");
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeService.uploadAvatar(eq(1L), any())).thenReturn(employee);

        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", 1L)
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUCCESS"))
            .andExpect(jsonPath("$.message").value("Cập nhật avatar thành công"))
            .andExpect(jsonPath("$.data.avatarUrl").value("https://cdn.example.com/avatar.jpg"));
    }

    @Test
    void uploadAvatar_whenFileIsInvalid_shouldReturn400() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "resume.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeService.uploadAvatar(eq(1L), any()))
            .thenThrow(new InvalidFileException("Định dạng file không hợp lệ"));

        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", 1L)
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Định dạng file không hợp lệ"));
    }

    @Test
    void uploadAvatar_whenEmployeeDoesNotExist_shouldReturn404() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeService.uploadAvatar(eq(999L), any()))
            .thenThrow(new ResourceNotFoundException("Nhân viên không tồn tại"));

        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", 999L)
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Nhân viên không tồn tại"));
    }

    @Test
    void uploadAvatar_whenFileIsMissing_shouldReturn400() throws Exception {
        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", 1L)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Thiếu file tải lên"));
    }

    @Test
    void uploadAvatar_whenFileStorageFails_shouldReturn500() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeService.uploadAvatar(eq(1L), any()))
            .thenThrow(new FileStorageException("Không thể lưu file"));

        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", 1L)
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Không thể lưu file"));
    }

    @Test
    void uploadAvatar_whenRequestExceedsUploadLimit_shouldReturn400() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        when(employeeService.uploadAvatar(eq(1L), any()))
            .thenThrow(new MaxUploadSizeExceededException(10L * 1024 * 1024));

        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", 1L)
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("File vượt quá giới hạn 10MB"));
    }

    @Test
    void uploadAvatar_whenEmployeeIdIsNotNumeric_shouldReturn400() throws Exception {
        var file = new MockMultipartFile(
            "file",
            "avatar.jpg",
            "image/jpeg",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/employees/{id}/avatar", "abc")
                .file(file)
                .with(request -> {
                    request.setMethod("PUT");
                    return request;
                }))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Tham số không hợp lệ"));
    }

    private static Stream<Arguments> invalidEmployeeRequests() {
        return Stream.of(
            Arguments.of(
                "blank full name",
                validEmployeeJson().replace("Nguyễn Văn An", ""),
                "fullName",
                "Họ tên không được để trống"
            ),
            Arguments.of(
                "invalid email",
                validEmployeeJson().replace("an@example.com", "invalid-email"),
                "email",
                "Email không hợp lệ"
            ),
            Arguments.of(
                "missing phone",
                validEmployeeJson().replace("\"phone\":\"0912345678\",", ""),
                "phone",
                "Số điện thoại không được để trống"
            ),
            Arguments.of(
                "salary below minimum",
                validEmployeeJson().replace("8000000", "4999999"),
                "salary",
                "Lương phải từ 5000000"
            ),
            Arguments.of(
                "missing department",
                validEmployeeJson().replace(",\"departmentId\":1", ""),
                "departmentId",
                "Phòng ban không được để trống"
            )
        );
    }

    private static String validEmployeeJson() {
        return """
            {"fullName":"Nguyễn Văn An","email":"an@example.com","phone":"0912345678","salary":8000000,"departmentId":1}
            """;
    }
}
