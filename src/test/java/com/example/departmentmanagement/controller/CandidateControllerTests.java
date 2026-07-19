package com.example.departmentmanagement.controller;

import com.example.departmentmanagement.exception.FileStorageException;
import com.example.departmentmanagement.exception.InvalidFileException;
import com.example.departmentmanagement.model.Candidate;
import com.example.departmentmanagement.service.CandidateService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidateController.class)
class CandidateControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateService candidateService;

    @Test
    void apply_whenMultipartRequestIsValid_shouldReturn201() throws Exception {
        Candidate candidate = Candidate.startApplication("Nguyễn Văn An", "an@example.com");
        candidate.attachCv("https://cdn.example.com/nguyen-van-an.pdf");
        when(candidateService.apply(any())).thenReturn(candidate);
        var cvFile = new MockMultipartFile(
            "cvFile",
            "nguyen-van-an.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/candidates/apply")
                .file(cvFile)
                .param("name", "Nguyễn Văn An")
                .param("email", "an@example.com"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("SUCCESS"))
            .andExpect(jsonPath("$.message").value("Nộp hồ sơ thành công"))
            .andExpect(jsonPath("$.data.email").value("an@example.com"))
            .andExpect(jsonPath("$.data.cvUrl").value("https://cdn.example.com/nguyen-van-an.pdf"));
    }

    @Test
    void apply_whenNameIsBlank_shouldReturn400() throws Exception {
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/candidates/apply")
                .file(cvFile)
                .param("name", "")
                .param("email", "an@example.com"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.data.name").value("Tên ứng viên không được để trống"));
    }

    @Test
    void apply_whenEmailIsInvalid_shouldReturn400() throws Exception {
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/candidates/apply")
                .file(cvFile)
                .param("name", "Nguyễn Văn An")
                .param("email", "invalid-email"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.data.email").value("Email không hợp lệ"));
    }

    @Test
    void apply_whenFileStorageFails_shouldReturn500() throws Exception {
        when(candidateService.apply(any()))
            .thenThrow(new FileStorageException("Không thể lưu file"));
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/candidates/apply")
                .file(cvFile)
                .param("name", "Nguyễn Văn An")
                .param("email", "an@example.com"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("Không thể lưu file"));
    }

    @Test
    void apply_whenCvIsInvalid_shouldReturn400() throws Exception {
        when(candidateService.apply(any()))
            .thenThrow(new InvalidFileException("CV phải là file PDF"));
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.txt",
            "text/plain",
            "not-a-pdf".getBytes(StandardCharsets.UTF_8)
        );

        mockMvc.perform(multipart("/api/v1/candidates/apply")
                .file(cvFile)
                .param("name", "Nguyễn Văn An")
                .param("email", "an@example.com"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value("FAIL"))
            .andExpect(jsonPath("$.message").value("CV phải là file PDF"));
    }
}
