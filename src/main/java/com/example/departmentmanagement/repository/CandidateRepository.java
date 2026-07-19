package com.example.departmentmanagement.repository;

import com.example.departmentmanagement.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}
