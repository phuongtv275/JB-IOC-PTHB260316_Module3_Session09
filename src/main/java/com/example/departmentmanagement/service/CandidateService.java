package com.example.departmentmanagement.service;

import com.example.departmentmanagement.dto.CandidateApplyDTO;
import com.example.departmentmanagement.model.Candidate;

public interface CandidateService {

    Candidate apply(CandidateApplyDTO request);
}
