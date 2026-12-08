package com.esd.placement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ApplyRequest(
        @NotBlank(message = "resumeUrl is required")
        @Size(max = 600, message = "resumeUrl must be at most 600 characters")
        @Pattern(regexp = "https?://.+", message = "resumeUrl must start with http:// or https://")
        String resumeUrl,

        @NotBlank(message = "statement is required")
        @Size(max = 2000, message = "statement must be at most 2000 characters")
        String statement
) {}
