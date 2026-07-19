package com.example.departmentmanagement.service;

import com.example.departmentmanagement.dto.CandidateApplyDTO;
import com.example.departmentmanagement.model.Candidate;
import com.example.departmentmanagement.repository.CandidateRepository;
import com.example.departmentmanagement.service.impl.CandidateServiceImpl;
import java.nio.charset.StandardCharsets;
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
class CandidateServiceImplTests {

    @Mock
    private CandidateRepository candidateRepository;

    @Mock
    private FileStorageService fileStorageService;

    @InjectMocks
    private CandidateServiceImpl candidateService;

    @Test
    void apply_whenRequestIsValid_shouldSaveCandidateWithCvUrl() {
        var cvFile = new MockMultipartFile(
            "cvFile",
            "nguyen-van-an.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );
        var request = new CandidateApplyDTO("Nguyễn Văn An", "an@example.com", cvFile);
        when(candidateRepository.saveAndFlush(any(Candidate.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        when(fileStorageService.upload(cvFile, "department-management/candidates"))
            .thenReturn("https://cdn.example.com/nguyen-van-an.pdf");

        Candidate result = candidateService.apply(request);

        assertThat(result.getName()).isEqualTo("Nguyễn Văn An");
        assertThat(result.getCvUrl()).isEqualTo("https://cdn.example.com/nguyen-van-an.pdf");
        verify(candidateRepository).saveAndFlush(any(Candidate.class));
    }

    @Test
    void apply_whenCvIsMissing_shouldRejectRequestBeforeSaving() {
        var request = new CandidateApplyDTO("Nguyễn Văn An", "an@example.com", null);

        assertThatThrownBy(() -> candidateService.apply(request))
            .isInstanceOf(com.example.departmentmanagement.exception.InvalidFileException.class)
            .hasMessage("CV không được để trống");
        verifyNoInteractions(candidateRepository, fileStorageService);
    }

    @Test
    void apply_whenCvIsEmpty_shouldRejectRequestBeforeSaving() {
        var cvFile = new MockMultipartFile("cvFile", "cv.pdf", "application/pdf", new byte[0]);
        var request = new CandidateApplyDTO("Nguyễn Văn An", "an@example.com", cvFile);

        assertThatThrownBy(() -> candidateService.apply(request))
            .isInstanceOf(com.example.departmentmanagement.exception.InvalidFileException.class)
            .hasMessage("CV không được để trống");
        verifyNoInteractions(candidateRepository, fileStorageService);
    }

    @Test
    void apply_whenCvExtensionIsNotPdf_shouldRejectRequestBeforeSaving() {
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.png",
            "image/png",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        var request = new CandidateApplyDTO("Nguyễn Văn An", "an@example.com", cvFile);

        assertThatThrownBy(() -> candidateService.apply(request))
            .isInstanceOf(com.example.departmentmanagement.exception.InvalidFileException.class)
            .hasMessage("CV phải là file PDF");
        verifyNoInteractions(candidateRepository, fileStorageService);
    }

    @Test
    void apply_whenCvMimeTypeIsNotPdf_shouldRejectRequestBeforeSaving() {
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.pdf",
            "image/png",
            "image-content".getBytes(StandardCharsets.UTF_8)
        );
        var request = new CandidateApplyDTO("Nguyễn Văn An", "an@example.com", cvFile);

        assertThatThrownBy(() -> candidateService.apply(request))
            .isInstanceOf(com.example.departmentmanagement.exception.InvalidFileException.class)
            .hasMessage("CV phải là file PDF");
        verifyNoInteractions(candidateRepository, fileStorageService);
    }
}
