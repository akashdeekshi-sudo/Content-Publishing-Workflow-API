package com.Content_Publishing_Workflow_API.repository;

import com.Content_Publishing_Workflow_API.model.Content;
import com.Content_Publishing_Workflow_API.model.ContentStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ContentRepository extends MongoRepository<Content, String> {
    List<Content> findByAuthorId(String authorId);
    List<Content> findByStatus(ContentStatus status);
    Optional<Content> findByIdAndAuthorId(String id, String authorId);
}
