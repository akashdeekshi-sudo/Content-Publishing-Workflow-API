package com.Content_Publishing_Workflow_API.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContentRequest(
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 50000) String body
) {}
