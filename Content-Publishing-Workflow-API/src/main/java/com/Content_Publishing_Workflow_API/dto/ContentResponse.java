package com.Content_Publishing_Workflow_API.dto;

import com.Content_Publishing_Workflow_API.model.ContentStatus;

import java.time.Instant;

public record ContentResponse(
    String id,
    String title,
    String body,
    String authorId,
    ContentStatus status,
    String editorId,
    Instant createdAt,
    Instant updatedAt,
    Instant publishedAt,
    String rejectionReason
) {}
