package com.Content_Publishing_Workflow_API.dto;

import com.Content_Publishing_Workflow_API.model.Role;

public record AuthResponse(
    String token,
    String id,
    String name,
    String email,
    Role role
) {}
