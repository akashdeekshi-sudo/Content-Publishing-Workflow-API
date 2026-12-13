package com.Content_Publishing_Workflow_API.controller;

import com.Content_Publishing_Workflow_API.dto.ContentResponse;
import com.Content_Publishing_Workflow_API.dto.RejectRequest;
import com.Content_Publishing_Workflow_API.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/editor")
@PreAuthorize("hasRole('EDITOR')")
public class EditorController {

    private final ContentService contentService;

    public EditorController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping("/submissions")
    public List<ContentResponse> submissions() {
        return contentService.getSubmittedContents();
    }

    @PostMapping("/contents/{id}/publish")
    public ContentResponse publish(@PathVariable String id) {
        return contentService.publish(id);
    }

    @PostMapping("/contents/{id}/reject")
    public ContentResponse reject(@PathVariable String id, @Valid @RequestBody RejectRequest request) {
        return contentService.reject(id, request.reason());
    }
}
