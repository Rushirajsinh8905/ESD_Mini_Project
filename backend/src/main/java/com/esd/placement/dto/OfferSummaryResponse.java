package com.esd.placement.dto;

import com.esd.placement.entity.OfferStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OfferSummaryResponse(
        Long id,
        String organisationName,
        String profile,
        String description,
        int intake,
        BigDecimal minimumGrade,
        LocalDate deadline,
        OfferStatus status,
        long selectedCount
) {}
