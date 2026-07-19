package com.example.departmentmanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String email;

    @Column(name = "cv_url")
    private String cvUrl;

    protected Candidate() {
    }

    public static Candidate startApplication(String name, String email) {
        Candidate candidate = new Candidate();
        candidate.name = name;
        candidate.email = email;
        return candidate;
    }

    public void attachCv(String cvUrl) {
        this.cvUrl = cvUrl;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCvUrl() {
        return cvUrl;
    }
}
