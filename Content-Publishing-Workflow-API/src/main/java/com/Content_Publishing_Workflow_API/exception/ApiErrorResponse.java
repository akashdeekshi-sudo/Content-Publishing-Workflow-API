package com.Content_Publishing_Workflow_API.exception;

import java.time.Instant;

public record ApiErrorResponse(
    Instant timestamp,
    int status,
    String error,
    String message
) {}
