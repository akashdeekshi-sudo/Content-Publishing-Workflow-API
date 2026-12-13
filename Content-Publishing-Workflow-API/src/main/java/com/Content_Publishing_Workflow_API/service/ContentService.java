package com.Content_Publishing_Workflow_API.service;

import com.Content_Publishing_Workflow_API.dto.ContentRequest;
import com.Content_Publishing_Workflow_API.dto.ContentResponse;
import com.Content_Publishing_Workflow_API.exception.ConflictException;
import com.Content_Publishing_Workflow_API.exception.NotFoundException;
import com.Content_Publishing_Workflow_API.model.Content;
import com.Content_Publishing_Workflow_API.model.ContentStatus;
import com.Content_Publishing_Workflow_API.model.Role;
import com.Content_Publishing_Workflow_API.model.User;
import com.Content_Publishing_Workflow_API.repository.ContentRepository;
import com.Content_Publishing_Workflow_API.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ContentService {

    private final ContentRepository contentRepository;
    private final UserRepository userRepository;

    public ContentService(ContentRepository contentRepository, UserRepository userRepository) {
        this.contentRepository = contentRepository;
        this.userRepository = userRepository;
    }

    public ContentResponse createDraft(ContentRequest request) {
        User author = requireCurrentUser(Role.AUTHOR);
        Instant now = Instant.now();

        Content content = new Content();
        content.setTitle(request.title().trim());
        content.setBody(request.body());
        content.setAuthorId(author.getId());
        content.setStatus(ContentStatus.DRAFT);
        content.setCreatedAt(now);
        content.setUpdatedAt(now);

        return toResponse(contentRepository.save(content));
    }

    public List<ContentResponse> getMyContents() {
        User author = requireCurrentUser(Role.AUTHOR);
        return contentRepository.findByAuthorId(author.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ContentResponse getMyContent(String id) {
        User author = requireCurrentUser(Role.AUTHOR);
        return toResponse(findOwnedContent(id, author.getId()));
    }

    public ContentResponse editDraft(String id, ContentRequest request) {
        User author = requireCurrentUser(Role.AUTHOR);
        Content content = findOwnedContent(id, author.getId());

        if (content.getStatus() == ContentStatus.PUBLISHED) {
            throw new ConflictException("Published content cannot be edited");
        }
        if (content.getStatus() != ContentStatus.DRAFT) {
            throw new ConflictException("Only draft content can be edited");
        }

        content.setTitle(request.title().trim());
        content.setBody(request.body());
        content.setUpdatedAt(Instant.now());

        return toResponse(contentRepository.save(content));
    }

    public ContentResponse submit(String id) {
        User author = requireCurrentUser(Role.AUTHOR);
        Content content = findOwnedContent(id, author.getId());

        if (content.getStatus() != ContentStatus.DRAFT) {
            throw new ConflictException("Only draft content can be submitted");
        }

        content.setStatus(ContentStatus.SUBMITTED);
        content.setUpdatedAt(Instant.now());

        return toResponse(contentRepository.save(content));
    }

    public List<ContentResponse> getSubmittedContents() {
        requireCurrentUser(Role.EDITOR);
        return contentRepository.findByStatus(ContentStatus.SUBMITTED)
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ContentResponse publish(String id) {
        User editor = requireCurrentUser(Role.EDITOR);
        Content content = contentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Content not found"));

        if (content.getStatus() != ContentStatus.SUBMITTED) {
            throw new ConflictException("Only submitted content can be published");
        }

        Instant now = Instant.now();
        content.setStatus(ContentStatus.PUBLISHED);
        content.setEditorId(editor.getId());
        content.setPublishedAt(now);
        content.setUpdatedAt(now);

        return toResponse(contentRepository.save(content));
    }

    public ContentResponse reject(String id, String reason) {
        User editor = requireCurrentUser(Role.EDITOR);
        Content content = contentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Content not found"));

        if (content.getStatus() != ContentStatus.SUBMITTED) {
            throw new ConflictException("Only submitted content can be rejected");
        }

        content.setStatus(ContentStatus.REJECTED);
        content.setEditorId(editor.getId());
        content.setRejectionReason(reason.trim());
        content.setUpdatedAt(Instant.now());

        return toResponse(contentRepository.save(content));
    }

    private Content findOwnedContent(String contentId, String authorId) {
        return contentRepository.findByIdAndAuthorId(contentId, authorId)
            .orElseThrow(() -> new NotFoundException("Content not found"));
    }

    private User requireCurrentUser(Role expectedRole) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        User currentUser = userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new NotFoundException("User not found"));
        if (currentUser.getRole() != expectedRole) {
            throw new AccessDeniedException("Insufficient permissions");
        }
        return currentUser;
    }

    private ContentResponse toResponse(Content content) {
        return new ContentResponse(
            content.getId(),
            content.getTitle(),
            content.getBody(),
            content.getAuthorId(),
            content.getStatus(),
            content.getEditorId(),
            content.getCreatedAt(),
            content.getUpdatedAt(),
            content.getPublishedAt(),
            content.getRejectionReason()
        );
    }
}
