package com.Content_Publishing_Workflow_API.controller;

import com.Content_Publishing_Workflow_API.dto.ContentRequest;
import com.Content_Publishing_Workflow_API.dto.ContentResponse;
import com.Content_Publishing_Workflow_API.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/author/contents")
@PreAuthorize("hasRole('AUTHOR')")
public class AuthorContentController {

    private final ContentService contentService;

    public AuthorContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @PostMapping
    public ResponseEntity<ContentResponse> create(@Valid @RequestBody ContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contentService.createDraft(request));
    }

    @GetMapping("/my")
    public List<ContentResponse> myContents() {
        return contentService.getMyContents();
    }

    @GetMapping("/{id}")
    public ContentResponse getOne(@PathVariable String id) {
        return contentService.getMyContent(id);
    }

    @PutMapping("/{id}")
    public ContentResponse edit(@PathVariable String id, @Valid @RequestBody ContentRequest request) {
        return contentService.editDraft(id, request);
    }

    @PostMapping("/{id}/submit")
    public ContentResponse submit(@PathVariable String id) {
        return contentService.submit(id);
    }
}
