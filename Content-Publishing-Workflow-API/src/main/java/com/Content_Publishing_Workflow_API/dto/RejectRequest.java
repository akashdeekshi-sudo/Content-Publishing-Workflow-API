package com.Content_Publishing_Workflow_API.dto;

import jakarta.validation.constraints.NotBlank;

public record RejectRequest(
    @NotBlank String reason
) {}
