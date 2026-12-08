package com.esd.placement.dto;

import com.esd.placement.entity.OfferStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OfferDetailResponse(
        Long id,
        String organisationName,
        String organisationAddress,
        String profile,
        String description,
        int intake,
        BigDecimal minimumGrade,
        LocalDate deadline,
        OfferStatus status,
        long selectedCount,
        List<String> allowedDomains,
        List<String> allowedSpecialisations
) {}
