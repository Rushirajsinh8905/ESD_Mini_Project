package com.esd.placement.dto;

import com.esd.placement.entity.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationActionResponse(Long applicationId, ApplicationStatus status, LocalDateTime occurredAt, String message) {}
