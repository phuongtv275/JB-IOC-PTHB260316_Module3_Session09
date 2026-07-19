package com.example.departmentmanagement.integration;

import com.example.departmentmanagement.config.TestcontainersConfiguration;
import com.example.departmentmanagement.dto.CandidateApplyDTO;
import com.example.departmentmanagement.exception.FileStorageException;
import com.example.departmentmanagement.repository.CandidateRepository;
import com.example.departmentmanagement.service.CandidateService;
import com.example.departmentmanagement.service.FileStorageService;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import(TestcontainersConfiguration.class)
class CandidateTransactionIntegrationTests {

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private CandidateRepository candidateRepository;

    @MockitoBean
    private FileStorageService fileStorageService;

    @BeforeEach
    void clearCandidates() {
        candidateRepository.deleteAll();
    }

    @Test
    void apply_whenFileStorageFails_shouldRollbackCandidateInsert() {
        var cvFile = new MockMultipartFile(
            "cvFile",
            "cv.pdf",
            "application/pdf",
            "pdf-content".getBytes(StandardCharsets.UTF_8)
        );
        var request = new CandidateApplyDTO("Nguyễn Văn An", "an@example.com", cvFile);
        when(fileStorageService.upload(any(), anyString()))
            .thenThrow(new FileStorageException("Không thể lưu file"));

        assertThatThrownBy(() -> candidateService.apply(request))
            .isInstanceOf(FileStorageException.class);

        assertThat(candidateRepository.count()).isZero();
    }
}
