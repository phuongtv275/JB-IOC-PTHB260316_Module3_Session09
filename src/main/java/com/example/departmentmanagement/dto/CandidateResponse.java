package com.example.departmentmanagement.dto;

import com.example.departmentmanagement.model.Candidate;

public record CandidateResponse(Long id, String name, String email, String cvUrl) {

    public static CandidateResponse from(Candidate candidate) {
        return new CandidateResponse(
            candidate.getId(),
            candidate.getName(),
            candidate.getEmail(),
            candidate.getCvUrl()
        );
    }
}
