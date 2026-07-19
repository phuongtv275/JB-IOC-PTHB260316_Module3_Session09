package com.example.departmentmanagement.controller;

import com.example.departmentmanagement.dto.ApiResponse;
import com.example.departmentmanagement.dto.CandidateApplyDTO;
import com.example.departmentmanagement.dto.CandidateResponse;
import com.example.departmentmanagement.model.Candidate;
import com.example.departmentmanagement.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @PostMapping(value = "/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<CandidateResponse>> apply(
        @Valid @ModelAttribute CandidateApplyDTO request
    ) {
        Candidate candidate = candidateService.apply(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Nộp hồ sơ thành công", CandidateResponse.from(candidate)));
    }
}
