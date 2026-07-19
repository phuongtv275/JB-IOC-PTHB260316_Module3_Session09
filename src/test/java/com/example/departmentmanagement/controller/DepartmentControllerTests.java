package com.example.departmentmanagement.controller;

import com.example.departmentmanagement.model.Department;
import com.example.departmentmanagement.service.DepartmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @Test
    void createDepartment_whenRequestIsValid_shouldReturn201() throws Exception {
        when(departmentService.createDepartment(any()))
            .thenReturn(Department.create("Human Resources", "People operations"));

        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Human Resources",
                      "description": "People operations"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("SUCCESS"))
            .andExpect(jsonPath("$.message").value("Tạo phòng ban thành công"))
            .andExpect(jsonPath("$.data.name").value("Human Resources"));
    }

    @Test
    void createDepartment_whenNameIsMissing_shouldReturnValidationEnvelope() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "description": "People operations"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Dữ liệu không hợp lệ"))
            .andExpect(jsonPath("$.data.name").value("Tên phòng ban không được để trống"));
    }

    @Test
    void createDepartment_whenJsonIsMalformed_shouldReturnValidationEnvelope() throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Nội dung yêu cầu không hợp lệ"));
    }

    @Test
    void createDepartment_whenUnexpectedFailureOccurs_shouldReturnSafe500Envelope() throws Exception {
        when(departmentService.createDepartment(any()))
            .thenThrow(new IllegalStateException("internal detail"));

        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Engineering\"}"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Đã xảy ra lỗi hệ thống"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidDepartmentRequests")
    void createDepartment_whenFieldIsInvalid_shouldReturnFieldError(
        String scenario,
        String content,
        String field,
        String message
    ) throws Exception {
        mockMvc.perform(post("/api/v1/departments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.data." + field).value(message));
    }

    private static Stream<Arguments> invalidDepartmentRequests() {
        return Stream.of(
            Arguments.of(
                "name too short",
                "{\"name\":\"HR\"}",
                "name",
                "Tên phòng ban phải từ 5-50 ký tự"
            ),
            Arguments.of(
                "name too long",
                "{\"name\":\"%s\"}".formatted("a".repeat(51)),
                "name",
                "Tên phòng ban phải từ 5-50 ký tự"
            ),
            Arguments.of(
                "description too long",
                "{\"name\":\"Engineering\",\"description\":\"%s\"}".formatted("a".repeat(101)),
                "description",
                "Mô tả không được vượt quá 100 ký tự"
            )
        );
    }
}
