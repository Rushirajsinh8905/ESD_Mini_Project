package com.esd.placement.dto;

import com.esd.placement.entity.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CandidateResponse(
        Long studentId,
        String rollNumber,
        String fullName,
        String email,
        BigDecimal cgpa,
        Integer graduationYear,
        String domain,
        String specialisation,
        boolean eligible,
        List<String> eligibilityReasons,
        Long applicationId,
        ApplicationStatus applicationStatus,
        LocalDateTime appliedAt,
        String resumeUrl,
        String statement
) {}
