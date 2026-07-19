package com.example.departmentmanagement.service.impl;

import com.example.departmentmanagement.dto.CandidateApplyDTO;
import com.example.departmentmanagement.exception.InvalidFileException;
import com.example.departmentmanagement.model.Candidate;
import com.example.departmentmanagement.repository.CandidateRepository;
import com.example.departmentmanagement.service.CandidateService;
import com.example.departmentmanagement.service.FileStorageService;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final FileStorageService fileStorageService;

    public CandidateServiceImpl(
        CandidateRepository candidateRepository,
        FileStorageService fileStorageService
    ) {
        this.candidateRepository = candidateRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    @Transactional
    public Candidate apply(CandidateApplyDTO request) {
        MultipartFile cvFile = request.cvFile();
        if (cvFile == null || cvFile.isEmpty()) {
            throw new InvalidFileException("CV không được để trống");
        }
        String filename = cvFile.getOriginalFilename();
        if (filename == null
            || !filename.toLowerCase(Locale.ROOT).endsWith(".pdf")
            || !"application/pdf".equals(cvFile.getContentType())) {
            throw new InvalidFileException("CV phải là file PDF");
        }
        Candidate candidate = candidateRepository.saveAndFlush(
            Candidate.startApplication(request.name(), request.email())
        );
        String cvUrl = fileStorageService.upload(
            cvFile,
            "department-management/candidates"
        );
        candidate.attachCv(cvUrl);
        return candidate;
    }
}
