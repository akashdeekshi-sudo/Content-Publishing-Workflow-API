package com.Content_Publishing_Workflow_API.workflow;

import com.Content_Publishing_Workflow_API.dto.AuthResponse;
import com.Content_Publishing_Workflow_API.dto.ContentRequest;
import com.Content_Publishing_Workflow_API.dto.ContentResponse;
import com.Content_Publishing_Workflow_API.dto.LoginRequest;
import com.Content_Publishing_Workflow_API.dto.RegisterRequest;
import com.Content_Publishing_Workflow_API.dto.RejectRequest;
import com.Content_Publishing_Workflow_API.model.Content;
import com.Content_Publishing_Workflow_API.model.ContentStatus;
import com.Content_Publishing_Workflow_API.model.Role;
import com.Content_Publishing_Workflow_API.repository.ContentRepository;
import com.Content_Publishing_Workflow_API.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LiveHttpEndToEndTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContentRepository contentRepository;

    @BeforeEach
    void cleanDatabase() {
        contentRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void fullHttpWorkflowAndPublishedImmutabilityOverRealTomcat() {
        // 1. Unauthenticated request returns 401
        ResponseEntity<String> unauth = restTemplate.getForEntity("/api/author/contents/my", String.class);
        assertThat(unauth.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        // 2. Register AUTHOR and EDITOR
        ResponseEntity<AuthResponse> authorReg = restTemplate.postForEntity(
            "/api/auth/register",
            new RegisterRequest("Asha", "asha.http@example.com", "StrongPassword123", Role.AUTHOR),
            AuthResponse.class
        );
        assertThat(authorReg.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<AuthResponse> editorReg = restTemplate.postForEntity(
            "/api/auth/register",
            new RegisterRequest("Meera", "meera.http@example.com", "StrongPassword123", Role.EDITOR),
            AuthResponse.class
        );
        assertThat(editorReg.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // 3. Log in as AUTHOR and EDITOR
        AuthResponse authorLogin = restTemplate.postForEntity(
            "/api/auth/login",
            new LoginRequest("asha.http@example.com", "StrongPassword123"),
            AuthResponse.class
        ).getBody();
        assertThat(authorLogin).isNotNull();

        AuthResponse editorLogin = restTemplate.postForEntity(
            "/api/auth/login",
            new LoginRequest("meera.http@example.com", "StrongPassword123"),
            AuthResponse.class
        ).getBody();
        assertThat(editorLogin).isNotNull();

        HttpHeaders authorHeaders = bearerHeaders(authorLogin.token());
        HttpHeaders editorHeaders = bearerHeaders(editorLogin.token());

        // 4. Create two drafts
        ContentResponse draft1 = restTemplate.exchange(
            "/api/author/contents",
            HttpMethod.POST,
            new HttpEntity<>(new ContentRequest("Technology Trends", "Initial article body"), authorHeaders),
            ContentResponse.class
        ).getBody();
        assertThat(draft1).isNotNull();
        assertThat(draft1.status()).isEqualTo(ContentStatus.DRAFT);

        ContentResponse draft2 = restTemplate.exchange(
            "/api/author/contents",
            HttpMethod.POST,
            new HttpEntity<>(new ContentRequest("Second Article", "Second body"), authorHeaders),
            ContentResponse.class
        ).getBody();
        assertThat(draft2).isNotNull();

        // 5. Submit both drafts
        ContentResponse sub1 = restTemplate.exchange(
            "/api/author/contents/" + draft1.id() + "/submit",
            HttpMethod.POST,
            new HttpEntity<>(authorHeaders),
            ContentResponse.class
        ).getBody();
        assertThat(sub1).isNotNull();
        assertThat(sub1.status()).isEqualTo(ContentStatus.SUBMITTED);

        ContentResponse sub2 = restTemplate.exchange(
            "/api/author/contents/" + draft2.id() + "/submit",
            HttpMethod.POST,
            new HttpEntity<>(authorHeaders),
            ContentResponse.class
        ).getBody();
        assertThat(sub2).isNotNull();
        assertThat(sub2.status()).isEqualTo(ContentStatus.SUBMITTED);

        // 6. Editor views submissions queue
        ContentResponse[] queue = restTemplate.exchange(
            "/api/editor/submissions",
            HttpMethod.GET,
            new HttpEntity<>(editorHeaders),
            ContentResponse[].class
        ).getBody();
        assertThat(queue).hasSize(2);

        // 7. Editor publishes first and rejects second
        ContentResponse published = restTemplate.exchange(
            "/api/editor/contents/" + draft1.id() + "/publish",
            HttpMethod.POST,
            new HttpEntity<>(editorHeaders),
            ContentResponse.class
        ).getBody();
        assertThat(published).isNotNull();
        assertThat(published.status()).isEqualTo(ContentStatus.PUBLISHED);

        ContentResponse rejected = restTemplate.exchange(
            "/api/editor/contents/" + draft2.id() + "/reject",
            HttpMethod.POST,
            new HttpEntity<>(new RejectRequest("Please revise the supporting details."), editorHeaders),
            ContentResponse.class
        ).getBody();
        assertThat(rejected).isNotNull();
        assertThat(rejected.status()).isEqualTo(ContentStatus.REJECTED);

        // 8. Author sees updated statuses dynamically
        ContentResponse[] myContents = restTemplate.exchange(
            "/api/author/contents/my",
            HttpMethod.GET,
            new HttpEntity<>(authorHeaders),
            ContentResponse[].class
        ).getBody();
        assertThat(myContents).hasSize(2);

        // 9. Direct PUT on PUBLISHED content is rejected with 409 Conflict and MongoDB remains unchanged
        ResponseEntity<String> editPublished = restTemplate.exchange(
            "/api/author/contents/" + draft1.id(),
            HttpMethod.PUT,
            new HttpEntity<>(new ContentRequest("Tampered Title", "Tampered Body"), authorHeaders),
            String.class
        );
        assertThat(editPublished.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        Content persisted = contentRepository.findById(draft1.id()).orElseThrow();
        assertThat(persisted.getTitle()).isEqualTo("Technology Trends");
        assertThat(persisted.getBody()).isEqualTo("Initial article body");
        assertThat(persisted.getStatus()).isEqualTo(ContentStatus.PUBLISHED);
    }

    private HttpHeaders bearerHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
